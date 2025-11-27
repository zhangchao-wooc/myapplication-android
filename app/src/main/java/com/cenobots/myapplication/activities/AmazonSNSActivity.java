package com.cenobots.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;


import com.cenobots.myapplication.MyPushManager;
import com.cenobots.myapplication.R;
import com.cenobots.myapplication.models.BaiduPush;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.greenrobot.eventbus.EventBus;


public class AmazonSNSActivity extends AppCompatActivity {
    private static final String TAG = "AmazonSNSActivity";
    private TextView tokenTextView;
    private TextView progressTextView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amazon_sns);

        // 设置标题
        setTitle("Amazon SNS");

        // 获取 tokenTextView
        tokenTextView = findViewById(R.id.tokenTextView);
        progressTextView = findViewById(R.id.progressTextView);

        // 绑定按钮
        Button btn = findViewById(R.id.button_in_push);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressTextView.setText("开始注册！");
                // 可以在这里添加其他操作，比如跳转、网络请求等
                MyPushManager.enableDebug(true);
                MyPushManager.setAuthorizedState(true);
                MyPushManager.register(new MyPushManager.RegisterCallback() {
                    @Override
                    public void onSuccess(MyPushManager.RegisterResult data) {
                        Log.d(TAG, "addBaiduPushBindListener_onBind: " + data);
                        runOnUiThread(() -> {
                            progressTextView.setText("注册成功！");
                            tokenTextView.setText((String) data.getData());
                        });
                    }

                    @Override
                    public void onFail(MyPushManager.RegisterResult data) {
                        runOnUiThread(() -> progressTextView.setText("注册失败！"));
                    }
                });
            };
        });

        // unregister
        Button unregisterBtn = findViewById(R.id.button_unregister);
        unregisterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressTextView.setText("反注册开始！");
                MyPushManager.unregister();
            }
        });
    }
}
