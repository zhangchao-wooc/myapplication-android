package com.cenobots.myapplication;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.regions.Region;
import com.amazonaws.services.sns.AmazonSNSClient;
import com.amazonaws.services.sns.model.CreatePlatformEndpointRequest;
import com.amazonaws.services.sns.model.CreatePlatformEndpointResult;
import com.amazonaws.services.sns.model.DeleteEndpointRequest;
import com.baidu.android.pushservice.PushConstants;
import com.baidu.android.pushservice.PushManager;
import com.baidu.android.pushservice.PushSettings;
import com.cenobots.myapplication.models.BaiduPush;
import com.cenobots.myapplication.utils.DeviceInfoUtil;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class MyPushManager {
    private static final String TAG = "MyPushManager";
    private static volatile MyPushManager instance;
    private static Context context;
    private static AmazonSNSClient snsClient;
    static String arnStorage = null;
    static Boolean isGoogleRom = false;
    static String region = ""; // SNS region
    static String accessKeyId = ""; // AWS accessKeyId
    static String secretKey = ""; // AWS secretKey
    private static String fcmPlatformArn = "";

    // Baidu
    static String baiduApiKey = "";
    private static String baiduPlatformArn = "";
    private static BaiduPushBindListener baiduListener;
    private static final List<BaiduPushBindListener> baiduPushBindListeners = new CopyOnWriteArrayList<>();

    //  Other china mobile phone company
    static String xmAppId = "";
    static String xmAppKey = "";
    static String mzAppId = "";
    static String mzAppKey = "";
    static String opAppKey = "";
    static String opAppSecret = "";

    private MyPushManager(Context appContext) {
        context = appContext;
    }

    public static MyPushManager getInstance(Context appContext) {
        if (instance == null) {
            synchronized (MyPushManager.class) {
                if (instance == null) {
                    instance = new MyPushManager(appContext);
                }
            }
        }
        return instance;
    }

    public static void init(Context appContext) {
        getInstance(appContext);
        isGoogleRom = DeviceInfoUtil.isGoogleRom();
    }

    /**
     * 获取应用上下文
     * @return 应用上下文
     * @throws IllegalStateException 如果未初始化
     */
    private static Context getContext() {
        if (context == null) {
            throw new IllegalStateException("MyPushManager 未初始化，请先在 Application 中调用 init() 方法");
        }
        return context;
    }

    public static void enableDebug (boolean enable) {
        PushSettings.enableDebugMode(enable);
    }

    // 设置授权状态，用户是否已授权
    public static void setAuthorizedState (boolean state) {
        PushManager.setAuthorizedState(state);
    }

    public static void setRegion(String region) {
        MyPushManager.region = region;
    }

    public static void setAccessKeyId(String accessKeyId) {
        MyPushManager.accessKeyId = accessKeyId;
    }

    public static void setSecretKey(String secretKey) {
        MyPushManager.secretKey = secretKey;
    }

    public static void setFcmPlatformArn(String fcmPlatformArn) {
        MyPushManager.fcmPlatformArn = fcmPlatformArn;
    }

    public static void setBaiduApiKey(String baiduApiKey) {
        MyPushManager.baiduApiKey = baiduApiKey;
    }

    public static void setBaiduPlatformArn(String baiduPlatformArn) {
        MyPushManager.baiduPlatformArn = baiduPlatformArn;
    }

    // 当用户同意隐私协议后再 setAuthorizedState 为 true
    // 未取得用户隐私协议授权 setAuthorizedState 为 false，此时 SDK 会出现初始化失败情况
    public static void register(RegisterCallback callback) {
        Log.d(TAG,"initAmazonSNS: " + isGoogleRom);
        try {
            if(isGoogleRom) {
                FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                   if (!task.isSuccessful()) {
                       callback.onFail(new RegisterResult(9010001, null, null));
                          Log.w(TAG, "Get Firebase Token Fail", task.getException());
                       }

                       String token = task.getResult();
                       Log.d(TAG, "Get Firebase Token: " + token);

                       // 将 token 注册到 Amazon SNS
                       registerDeviceWithSNS(token, callback);
                   }
                );
            } else {
                // 如果已经添加过监听器，则不重复添加和初始化
                if (baiduListener == null) {
                    baiduListener = new BaiduPushBindListener() {
                        @Override
                        public void onBind(BaiduPush.BindResult data) {
                            Log.d(TAG,"addBaiduPushBindListener_onBind: " + data);
                            if(data.errorCode != 0) {
                                Log.w(TAG, "获取 Baidu Token 失败, ErrorCode=" + data.errorCode);
                                callback.onFail(new RegisterResult(9010002, "获取 Baidu Token 失败, ErrorCode=" + data.errorCode, null));
                                return;
                            }
                            registerDeviceWithSNS(data.channelId, data.userId, callback);
                        }

                        @Override
                        public void onUnBind(BaiduPush.UnBindResult  data) {}
                    };
                    addBaiduPushBindListener(baiduListener);
                }
                PushManager.startWork(context.getApplicationContext(), PushConstants.LOGIN_TYPE_API_KEY, baiduApiKey);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取Firebase Token时发生异常", e);
        }
    }

    public static AmazonSNSClient getSNSClient() {
        if (snsClient == null) {
            // 创建基本凭证对象
            BasicAWSCredentials credentials = new BasicAWSCredentials(accessKeyId, secretKey);
            // 创建 sns 实例
            snsClient = new AmazonSNSClient(credentials);
            // 设置区域 默认为 us-east-1
            snsClient.setRegion(Region.getRegion(region));
        }
        return snsClient;
    }

    public static void registerDeviceWithSNS (String token, RegisterCallback callback) {
        registerDeviceWithSNS(token, null, callback);
    }

    // 将设备注册到Amazon SNS的方法
    private static void registerDeviceWithSNS(String token, @Nullable String baiduUserId, RegisterCallback callback) {
        if (token == null || token.isEmpty()) {
            Log.w(TAG, "无法注册到SNS：token为空");
            callback.onFail(new RegisterResult(9010003, "token 为空", null));
            return;
        }

        // 在新线程中执行SNS注册，避免阻塞主线程
        new Thread(() -> {
            try {
                // 获取MyApplication中的SNS客户端实例
                AmazonSNSClient snsClient = getSNSClient();
                if (snsClient == null) {
                    Log.e(TAG, "SNS客户端初始化失败");
                    callback.onFail(new RegisterResult(9010004, "SNS客户端初始化失败", null));
                    return;
                }

                // 创建平台端点请求
                CreatePlatformEndpointRequest request = new CreatePlatformEndpointRequest();
                // 可选：添加自定义数据, 当注册百度平台时必传 UserId、ChannelId
                Map<String, String> attributes = new HashMap<>();
                if(isGoogleRom) {
                    request.setPlatformApplicationArn(fcmPlatformArn);
                } else {
                    if (baiduUserId == null || baiduUserId.isEmpty()) {
                        Log.w(TAG, "无法注册到SNS：baiduUserId 为空");
                        callback.onFail(new RegisterResult(9010005, "无法注册到SNS：baiduUserId 为空", null));
                        return;
                    }
                    request.setPlatformApplicationArn(baiduPlatformArn);
                    attributes.put("UserId", baiduUserId);
                    attributes.put("ChannelId", token);
                }

//                attributes.put("CustomUserData", "Android 测试设备");
                request.setToken(token);
                request.setAttributes(attributes);

                Log.d(TAG, "registerDeviceWithSNS 参数：token=" + token + "baiduUserId=" + baiduUserId);
                // 发送请求到SNS
                CreatePlatformEndpointResult result = snsClient.createPlatformEndpoint(request);
                arnStorage = result.getEndpointArn();
                callback.onSuccess(new RegisterResult(0, "成功注册到SNS", arnStorage));
                Log.d(TAG, "成功注册到SNS，端点ARN：" + arnStorage);
            } catch (Exception e) {
                Log.e(TAG, "注册到SNS失败: " + e.getMessage(), e);
                callback.onFail(new RegisterResult(9010006, "注册到SNS失败: " + e.getMessage(), null));
            }
        }).start();
    }

    public static void onMessage () {
//        PushManager.onMessage();
    };

    public static void onNotificationClicked (Context context, String title, String description,
                                              String customContentString) {
        Log.d(TAG, "onNotificationClicked customContentString = " + customContentString);
    }

    public static void unregister () {
        new Thread(() -> {
            // 获取MyApplication中的SNS客户端实例
            AmazonSNSClient snsClient = getSNSClient();
            if (snsClient == null) {
                Log.e(TAG, "SNS客户端初始化失败");
                return;
            }
            try {
                // 删除平台端点请求
                DeleteEndpointRequest request = new DeleteEndpointRequest();
                request.setEndpointArn(arnStorage);
                snsClient.deleteEndpoint(request);
                Log.i(TAG, "unregister: 设备已成功反注册");
            } catch (Exception e) {
                Log.e(TAG, "unregister: 反注册失败", e);
            }
        }).start();
    }

    public static void notifyBaiduPushBindListeners(String type, Object data) {
        Log.d(TAG, "Notifying baidu push bind listeners.");
        for (BaiduPushBindListener listener : baiduPushBindListeners) {
            if(type.equals("onBind")) {
                listener.onBind((BaiduPush.BindResult) data);
            }
            if(type.equals("onUnBind")) {
                listener.onUnBind((BaiduPush.UnBindResult) data);
            }
        }
    }

    public static void addBaiduPushBindListener(BaiduPushBindListener listener) {
        if (listener != null && !baiduPushBindListeners.contains(listener)) {
            baiduPushBindListeners.add(listener);
        }
    }

    public static void removeBaiduPushBindListener(BaiduPushBindListener listener) {
        baiduPushBindListeners.remove(listener);
    }


    /**
     * 注册操作回调接口
     */
    public interface RegisterCallback {
        /**
         * 操作成功时的回调。
         * @param data 操作成功的业务数据，如注册成功时的token信息等。
         */
        public void onSuccess(RegisterResult data);
        /**
         * 操作失败时的回调
         * @param data 操作失败的业务数据
         */
        public void onFail(RegisterResult data);
    }

    public static class RegisterResult {
        private final int errorCode;
        private final String message;
        private final String data;

        public RegisterResult(int errorCode, String message, String data) {
            this.errorCode = errorCode;
            this.message = message;
            this.data = data;
        }

        public int getErrorCode() {
            return errorCode;
        }

        public String getMessage() {
            return message;
        }

        public String getData() {
            return data;
        }
    }

    /**
     * 监听 baidu push 绑定结果
     */
    public interface BaiduPushBindListener {
        /**
         * 绑定成功时的回调。
         * @param data 为业务参数 。 String appId, String userId, String channelId, String requestId
         */
        public void onBind(BaiduPush.BindResult data);
        /**
         * 解绑成功时的回调
         * @param data int errorCode 为 0 时正常 String requestId 请求 Id
         */
        public void onUnBind(BaiduPush.UnBindResult data);
    }
}

