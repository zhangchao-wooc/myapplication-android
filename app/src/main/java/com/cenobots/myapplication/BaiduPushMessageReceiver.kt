package com.cenobots.myapplication

import android.content.Context
import android.content.Intent
import android.util.Log
import com.baidu.android.pushservice.PushManager
import com.baidu.android.pushservice.PushMessageReceiver
import com.cenobots.myapplication.MyPushManager.PushEventParams
import com.cenobots.myapplication.activities.MainActivity
import com.cenobots.myapplication.models.BaiduPush.BindResult
import com.cenobots.myapplication.models.BaiduPush.UnBindResult

class BaiduPushMessageReceiver : PushMessageReceiver() {
    override fun onBind(
        context: Context?, errorCode: Int, appId: String?,
        userId: String?, channelId: String?, requestId: String?
    ) {
        // 绑定成功的回调, 先绑定成功是接收push的前提
        val log = ("onBind: errorCode=" + errorCode + ", appId=" + appId
                + ", userId=" + userId + ", channelId=" + channelId + ", requestId=" + requestId)
        Log.d(TAG, log)
        PushManager.requestOppoNotification(context)
        MyPushManager.notifyPushEventListeners(
            MyPushManager.PushEventType.BIND,
            PushEventParams.OnBind(errorCode, appId, userId, channelId, requestId)
        )
        //        EventBus.getDefault().post(new GetBaiduPushTokenEvent(errorCode, appId, userId, channelId, requestId));
    }

    override fun onUnbind(context: Context?, errorCode: Int, requestId: String?) {
        // 解除绑定成功的回调, 先绑定成功是接收push的前提
        val log = "Unbind: errorCode=$errorCode, requestId=$requestId"
        Log.d(TAG, log)
        // 用户关闭push(即解绑)的回调
        MyPushManager.notifyPushEventListeners(MyPushManager.PushEventType.UNBIND, PushEventParams.OnUnBind(UnBindResult(errorCode, requestId)))
    }

    // onMessage 方法从v7.2.1版本开始新增notifyId参数
    // 若使用透传消息上通知栏，为了支持透传通知栏消息覆盖
    // ，接入方请使用 notifyId 作为 NotificationManager的notify方法中的 id 参数。
    override fun onMessage(
        context: Context?,
        message: String,
        customContent: String?,
        notifyId: Int
    ) {
        val responseString = ("onMessage message=\"" + message
                + "\" customContentString=" + customContent + "  notifyId=" + notifyId)
        Log.d(TAG, "透传消息到达 onMessage = $responseString")
    }

    override fun onNotificationClicked(
        context: Context, title: String?, description: String?,
        customContentString: String?
    ) {
        Log.d(TAG, "onNotificationClicked customContentString = $customContentString")
        // 在这里处理通知类型消息(含厂商代理)的落地页跳转
//        val intent = Intent(context, MainActivity::class.java)
//        intent.setPackage(context.packageName)
//        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//        context.startActivity(intent)
        // 调用SDK中的方法通知监听器
        MyPushManager.notifyPushEventListeners(MyPushManager.PushEventType.NOTIFICATION_CLICKED, PushEventParams.OnNotificationClicked(title, description, customContentString))
    }

    override fun onNotificationArrived(
        context: Context?, title: String?, description: String?,
        customContentString: String?
    ) {
        Log.d(TAG, "onNotificationArrived customContentString = $customContentString")
        // 仅长连接模式下的通知类型消息会回调。若接入代理推送，不回调。
    }

    override fun onSetTags(
        context: Context?, errorCode: Int,
        successTags: MutableList<String?>?, failTags: MutableList<String?>?,
        requestId: String?
    ) {
        val log = ("onSetTags: errorCode=" + errorCode +
                "  successTags = " + successTags + "  failTags= "
                + failTags + ", requestId=" + requestId)
        Log.d(TAG, log)
    }

    override fun onDelTags(
        context: Context?, errorCode: Int,
        successTags: MutableList<String?>?, failTags: MutableList<String?>?,
        requestId: String?
    ) {
        val log = ("onSetTags: errorCode=" + errorCode +
                ", successTags = " + successTags + ", failTags= "
                + failTags + ", requestId=" + requestId)
        Log.d(TAG, log)
    }

    override fun onListTags(
        context: Context?, errorCode: Int,
        tags: MutableList<String?>?, requestId: String?
    ) {
        val log = "onSetTags: errorCode=" + errorCode +
                ",tags = " + tags + ",requestId=" + requestId
        Log.d(TAG, log)
    }

    companion object {
        private const val TAG = "MyPushMessageReceiver"
    }
}
