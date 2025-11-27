package com.cenobots.myapplication

import android.app.Application
import com.cenobots.myapplication.MyPushManager.Companion.init

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 应用初始化的逻辑f
        println("应用启动")

        // 初始化推送管理器
        init(this)
    }
}