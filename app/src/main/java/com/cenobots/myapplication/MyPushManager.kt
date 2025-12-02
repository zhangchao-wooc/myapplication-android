package com.cenobots.myapplication

import android.content.Context
import android.util.Log
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.regions.Region
import com.amazonaws.services.sns.AmazonSNSClient
import com.amazonaws.services.sns.model.CreatePlatformEndpointRequest
import com.amazonaws.services.sns.model.DeleteEndpointRequest
import com.baidu.android.pushservice.PushConstants
import com.baidu.android.pushservice.PushManager
import com.baidu.android.pushservice.PushSettings
import com.cenobots.myapplication.models.BaiduPush.BindResult
import com.cenobots.myapplication.models.BaiduPush.UnBindResult
import com.cenobots.myapplication.utils.DeviceInfoUtil
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.Volatile


class MyPushManager private constructor(private val context: Context) {
    /**
     * 注册操作回调接口
     */
    interface Callback {
        /**
         * 操作成功时的回调。
         * @param data 操作成功的业务数据，如注册成功时的token信息等。
         */
        fun onSuccess(data: String)

        /**
         * 操作失败时的回调
         * @param errCode 操作失败的 code
         * @param errMsg 操作失败的信息
         */
        fun onFail(errCode: Int, errMsg: String)
    }

    class RegisterResult(data: String)

    // 定义所有事件类型
    enum class PushEventType {
        BIND,
        NOTIFICATION_CLICKED,
        UNBIND,
    }
    sealed class PushEventParams {
        data class OnBind(
            val errorCode: Int, val appId: String?,
            val userId: String?, val channelId: String?, val requestId: String?) : PushEventParams()
        data class OnUnBind(var data: UnBindResult) : PushEventParams()
        data class OnNotificationClicked(var title: String?, var description: String?, var customContentString: String?) : PushEventParams()
    }
    // 统一的回调接口
    interface PushEventListener {
        fun onEvent(eventType: PushEventType, params: PushEventParams)
    }

    /**
     * 监听 baidu push 绑定结果
     */
    interface NotificationClickedListener {
        fun complete(context: Context?, title: String?, description: String?,
                     customContentString: String?)
    }



    companion object {
        private const val TAG = "MyPushManager"
        private var context: Context? = null
        @Volatile
        private var instance: MyPushManager? = null
        private var snsClient: AmazonSNSClient? = null
        var arnStorage: String? = null
        var isGoogleRom: Boolean = false
        var region: String? = null // SNS region
        var accessKeyId: String? = null // AWS accessKeyId
        var secretKey: String? = null // AWS secretKey
        var fcmPlatformArn: String? = null

        // Baidu
        var baiduApiKey: String? = null
        var baiduPlatformArn: String? = null
        private var baiduBindEventListener: PushEventListener? = null
        private val pushEventListeners: MutableList<PushEventListener> =
            CopyOnWriteArrayList<PushEventListener>()

        //  Other china mobile phone company
        var xmAppId: String? = null
        var xmAppKey: String? = null
        var mzAppId: String? = null
        var mzAppKey: String? = null
        var opAppKey: String? = null
        var opAppSecret: String? = null

        fun getInstance(appContext: Context): MyPushManager? {
            if (instance == null) {
                synchronized(MyPushManager::class.java) {
                    if (instance == null) {
                        instance = MyPushManager(appContext)
                        context = appContext
                    }
                }
            }
            return instance
        }

//        @JvmStatic
        fun init(appContext: Context) {
            getInstance(appContext)
            isGoogleRom = DeviceInfoUtil.isGoogleRom
            Log.d(TAG, "init", );
        }

        /**
         * 获取应用上下文
         * @return 应用上下文
         * @throws IllegalStateException 如果未初始化
         */
        private fun getContext(): Context {
            return requireNotNull(context) { "MyPushManager 未初始化，请先在 Application 中调用 init() 方法" }
        }

        @JvmStatic
        fun enableDebug(enable: Boolean) {
            PushSettings.enableDebugMode(enable)
        }

        // 设置授权状态，用户是否已授权
        @JvmStatic
        fun setAuthorizedState(state: Boolean) {
            PushManager.setAuthorizedState(state)
        }

        // 当用户同意隐私协议后再 setAuthorizedState 为 true
        // 未取得用户隐私协议授权 setAuthorizedState 为 false，此时 SDK 会出现初始化失败情况
        @JvmStatic
        fun register(callback: Callback) {
            Log.d(TAG, "initAmazonSNS: $isGoogleRom")
            try {
                if (isGoogleRom) {
                    FirebaseMessaging.getInstance().getToken()
                        .addOnCompleteListener(OnCompleteListener { task: Task<String?>? ->
                            if (!task!!.isSuccessful) {
                                callback.onFail(9010001, "Get Firebase Token Fail")
                                Log.w(TAG, "Get Firebase Token Fail", task.exception)
                            }
                            val token = task.getResult()
                            Log.d(TAG, "Get Firebase Token: $token")

                            // 将 token 注册到 Amazon SNS
                            registerDeviceWithSNS(token, callback)
                        }
                    )
                } else {
                    // 如果已经添加过监听器，则不重复添加和初始化
                    if (baiduBindEventListener == null) {
                        class MyPushEventListener : PushEventListener {
                            override fun onEvent(eventType: PushEventType, params: PushEventParams) {
                                if(eventType == PushEventType.BIND) {
                                    val data = params as? PushEventParams.OnBind
                                    if (data?.errorCode != 0) {
                                        Log.w(TAG, "获取 Baidu Token 失败, ErrorCode=" + data?.errorCode)
                                        callback.onFail(9010002, "获取 Baidu Token 失败, ErrorCode=" + data?.errorCode)
                                        return
                                    }
                                    registerDeviceWithSNS(data.channelId, data.userId, callback)
                                }
                            }
                        }
                        this.baiduBindEventListener = MyPushEventListener();
                        addPushEventListener(baiduBindEventListener)
                    }

                    PushManager.startWork(
                        context?.applicationContext,
                        PushConstants.LOGIN_TYPE_API_KEY,
                        baiduApiKey
                    )
                    Log.d(TAG, "PushManager.startWork")
                }
            } catch (e: Exception) {
                Log.e(TAG, "获取Firebase Token时发生异常", e)
            }
        }

        val sNSClient: AmazonSNSClient?
            get() {
                if (snsClient == null) {
                    // 创建基本凭证对象
                    val credentials = BasicAWSCredentials(
                        accessKeyId,
                        secretKey
                    )
                    // 创建 sns 实例
                    snsClient = AmazonSNSClient(credentials)
                    // 设置区域 默认为 us-east-1
                    snsClient!!.setRegion(
                        Region.getRegion(
                            region
                        )
                    )
                }
                return snsClient
            }

        fun registerDeviceWithSNS(token: String?, callback: Callback) {
            registerDeviceWithSNS(token, null, callback)
        }

        // 将设备注册到Amazon SNS的方法
        private fun registerDeviceWithSNS(
            token: String?,
            baiduUserId: String?,
            callback: Callback
        ) {
            if (token == null || token.isEmpty()) {
                Log.w(TAG, "无法注册到SNS：token为空")
                callback.onFail(9010003, "token 为空")
                return
            }

            // 在新线程中执行SNS注册，避免阻塞主线程
            Thread(Runnable {
                try {
                    // 获取MyApplication中的SNS客户端实例
                    val snsClient: AmazonSNSClient? = sNSClient
                    if (snsClient == null) {
                        Log.e(TAG, "SNS客户端初始化失败")
                        callback.onFail(9010004, "SNS客户端初始化失败")
                        return@Runnable
                    }

                    // 创建平台端点请求
                    val request = CreatePlatformEndpointRequest()
                    // 可选：添加自定义数据, 当注册百度平台时必传 UserId、ChannelId
                    val attributes: MutableMap<String?, String?> = HashMap<String?, String?>()
                    if (isGoogleRom) {
                        request.platformApplicationArn = fcmPlatformArn
                    } else {
                        if (baiduUserId == null || baiduUserId.isEmpty()) {
                            Log.w(TAG, "无法注册到SNS：baiduUserId 为空")
                            callback.onFail(9010005, "无法注册到SNS：baiduUserId 为空")
                            return@Runnable
                        }
                        request.platformApplicationArn = baiduPlatformArn
                        attributes["UserId"] = baiduUserId
                        attributes["ChannelId"] = token
                    }

                    //                attributes.put("CustomUserData", "Android 测试设备");
                    request.token = token
                    request.attributes = attributes

                    Log.d(
                        TAG,
                        "registerDeviceWithSNS 参数：token=" + token + "baiduUserId=" + baiduUserId
                    )
                    // 发送请求到SNS
                    val result = snsClient.createPlatformEndpoint(request)
                    arnStorage = result.endpointArn
                    callback.onSuccess(result.endpointArn)
                    Log.d(TAG, "成功注册到SNS，端点ARN：$arnStorage")
                } catch (e: Exception) {
                    Log.e(TAG, "注册到SNS失败: " + e.message, e)
                    callback.onFail(9010006, "注册到SNS失败: " + e.message)
                }
            }).start()
        }

        fun onNotificationClicked(
            context: Context?, title: String?, description: String?,
            customContentString: String?
        ) {
            Log.d(TAG, "onNotificationClicked title = $title description = $description customContentString = $customContentString")
        }

        @JvmStatic
        fun unregister() {
            Thread(Runnable {
                // 获取MyApplication中的SNS客户端实例
                val snsClient: AmazonSNSClient? = sNSClient
                if (snsClient == null) {
                    Log.e(TAG, "SNS客户端初始化失败")
                    return@Runnable
                }
                try {
                    // 删除平台端点请求
                    val request = DeleteEndpointRequest()
                    request.endpointArn = arnStorage
                    snsClient.deleteEndpoint(request)
                    Log.i(TAG, "unregister: 设备已成功反注册")
                } catch (e: Exception) {
                    Log.e(TAG, "unregister: 反注册失败", e)
                }
            }).start()
        }

        fun notifyPushEventListeners(pushEventType: PushEventType, data: PushEventParams) {
            Log.d(TAG, "Notifying baidu push bind listeners. size=${pushEventListeners.size}\"")
            for (listener in pushEventListeners) {
                listener.onEvent(pushEventType, data)
            }
        }

        fun addPushEventListener(listener: PushEventListener?) {
            Log.d(TAG, "addPushEventListener start")
            if (listener != null && !pushEventListeners.contains(listener)) {
                pushEventListeners.add(listener)
                Log.d(TAG, "addPushEventListener size=${pushEventListeners.size}")
            }
        }

        fun removePushEventListener(listener: PushEventListener?) {
            Log.d(TAG, "removePushEventListener")
            pushEventListeners.remove(listener)
        }
    }
}

