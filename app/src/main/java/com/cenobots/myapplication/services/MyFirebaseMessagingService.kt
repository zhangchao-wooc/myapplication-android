package com.cenobots.myapplication.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.cenobots.myapplication.FcmPushServiceReceiver
import com.cenobots.myapplication.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.json.JSONObject
import java.util.Objects

class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "初始化 MyFirebaseMessagingService")
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 当FCM Token刷新时，获取到最新的Token并上报
        Log.d("FCM", "Refreshed token: " + token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        var data: MutableMap<String?, String?>? = null
        Log.d(TAG, "这里处理收到的消息: ")

        if (remoteMessage.getData().size > 0) {
            // 处理携带数据的消息
            data = remoteMessage.getData()
            Log.d(TAG, "Message data payload: " + data)

            printMapAsJson(data)
        }

        // 处理收到的推送消息
        if (remoteMessage.getNotification() != null) {
//            Map<String, String> notification = null;
//            notification.put("title", remoteMessage.getNotification().getTitle());
//            notification.put("body", remoteMessage.getNotification().getBody());
//            notification.put("channelId", remoteMessage.getNotification().getChannelId());
//            notification.put("icon", remoteMessage.getNotification().getIcon());

            val notification = remoteMessage.getNotification()

            // 这里可以自行处理，比如存储数据、弹通知等
            Log.d(TAG, "Message Notification Body: " + notification + "data:" + data)
            showNotification(notification!!, data!!)
        }
    }

    private fun showNotification(
        notification: RemoteMessage.Notification,
        data: MutableMap<String?, String?>
    ) {
        // 创建跳转到 MainActivity 的 Intent
        val intent = Intent(this, FcmPushServiceReceiver::class.java)

        // 将data数据添加到intent中
        val dataJsonString = JSONObject(data).toString()
        intent.putExtra("data", dataJsonString)

        // 设置标志，确保每次点击都启动新的 MainActivity
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // 创建 PendingIntent
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val CHANNEL_ID =
            Objects.requireNonNullElse<String>(notification.getChannelId(), "default_channel")
        val NotificationPriority = Objects.requireNonNullElse<Int>(
            notification.getNotificationPriority(),
            NotificationCompat.PRIORITY_HIGH
        )

        // Android 8.0开始，所有通知都必须通过通知渠道发送，否则通知将不会显示。
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(CHANNEL_ID, "通知渠道", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.cenobots_icon)
            .setContentTitle(notification.getTitle())
            .setContentText(notification.getBody())
            .setPriority(NotificationPriority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(1, builder.build())
    }

    fun printMapAsJson(map: MutableMap<*, *>) {
        try {
            val jsonObject = JSONObject(map)
            val jsonString = jsonObject.toString(2) // 缩进2个空格
            Log.d("MAP_JSON", jsonString)
        } catch (e: Exception) {
            Log.e("MAP_JSON", "Error converting map to JSON", e)
            // 如果 JSON 转换失败，回退到基本打印
//            printMap(map);
        }
    }

    companion object {
        private const val TAG = "MyFirebaseMessagingService"
    }
}