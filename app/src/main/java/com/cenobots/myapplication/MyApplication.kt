package com.cenobots.myapplication

import android.app.Application
import android.util.Log
import com.cenobots.myapplication.MyPushManager.Callback
import com.cenobots.myapplication.MyPushManager.Companion.addPushEventListener
import com.cenobots.myapplication.MyPushManager.Companion.init
import com.cenobots.myapplication.MyPushManager.Companion.register
import com.cenobots.myapplication.MyPushManager.PushEventListener
import com.cenobots.myapplication.MyPushManager.PushEventParams
import com.cenobots.myapplication.MyPushManager.PushEventType
import com.cenobots.myapplication.MyPushManager.RegisterResult

class MyApplication : Application() {
    private val TAG = "MyApplication"
    override fun onCreate() {
        super.onCreate()
        // 应用初始化的逻辑f
        println("应用启动")

        // 初始化推送管理器
        init(this)
        class AddNotificationClickedListener : PushEventListener {
            override fun onEvent(eventType: PushEventType, params: PushEventParams) {
                Log.d(TAG, "AddNotificationClickedListener____1")
                if(eventType == PushEventType.NOTIFICATION_CLICKED) {
                    val data = params as? PushEventParams.OnNotificationClicked
                    Log.d(TAG, "AddNotificationClickedListener: title=${data?.title} description=${data?.description} customContentString=${data?.customContentString}")
                }
            }
        }
        addPushEventListener(AddNotificationClickedListener())
    }
}