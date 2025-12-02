package com.cenobots.myapplication.activities

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.cenobots.myapplication.MyPushManager
import com.cenobots.myapplication.MyPushManager.Companion.enableDebug
import com.cenobots.myapplication.MyPushManager.Companion.register
import com.cenobots.myapplication.MyPushManager.Companion.setAuthorizedState
import com.cenobots.myapplication.MyPushManager.Companion.unregister
import com.cenobots.myapplication.MyPushManager.Callback
import com.cenobots.myapplication.MyPushManager.Companion.addPushEventListener
import com.cenobots.myapplication.MyPushManager.Companion.registerDeviceWithSNS
import com.cenobots.myapplication.MyPushManager.PushEventListener
import com.cenobots.myapplication.MyPushManager.PushEventParams
import com.cenobots.myapplication.MyPushManager.PushEventType
import com.cenobots.myapplication.MyPushManager.RegisterResult
import com.cenobots.myapplication.R

class AmazonSNSActivity : AppCompatActivity() {
    private var tokenTextView: TextView? = null
    private var progressTextView: TextView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_amazon_sns)

        // 设置标题
        title = "Amazon SNS"

        // 获取 tokenTextView
        tokenTextView = findViewById<TextView>(R.id.tokenTextView)
        progressTextView = findViewById<TextView>(R.id.progressTextView)

        // 绑定按钮
        val btn = findViewById<Button>(R.id.button_in_push)
        btn.setOnClickListener {
            progressTextView!!.text = "开始注册！"
            // 可以在这里添加其他操作，比如跳转、网络请求等
            enableDebug(true)
            setAuthorizedState(true)
//            MyPushManager.region = ""
//            MyPushManager.accessKeyId = ""
//            MyPushManager.secretKey = ""
//            MyPushManager.fcmPlatformArn = ""
//            MyPushManager.baiduApiKey = ""
//            MyPushManager.baiduPlatformArn = ""

            register(object : Callback {
                override fun onSuccess(data: String) {
                    Log.d(TAG, "addBaiduPushBindListener_onBind: $data")
                    runOnUiThread(Runnable {
                        progressTextView!!.text = "注册成功！"
                        tokenTextView!!.text = data
                    })
                }

                override fun onFail(errCode: Int, errMsg: String) {
                    runOnUiThread(Runnable { progressTextView!!.text = "注册失败！" })
                }
            })

        }



        // unregister
        val unregisterBtn = findViewById<Button>(R.id.button_unregister)
        unregisterBtn.setOnClickListener {
            progressTextView!!.text = "反注册开始！"
            unregister()
        }
    }

    companion object {
        private const val TAG = "AmazonSNSActivity"
    }
}
