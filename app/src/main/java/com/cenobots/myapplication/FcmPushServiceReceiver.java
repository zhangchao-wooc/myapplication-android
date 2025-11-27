package com.cenobots.myapplication;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

public class FcmPushServiceReceiver extends BroadcastReceiver {
    private static final String TAG = "FcmPushServiceReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle dataSet = intent.getExtras();
        String data = intent.getStringExtra("data");
        Log.d(TAG, "onReceive=" + dataSet + "data=" + data);
        // 调用SDK中的方法通知监听器
        MyPushManager.onNotificationClicked(context, "", "", data);
        // 这里可以根据需要启动某个Activity，例如打开详情页
        // 或者直接在这里处理
    }
}
