package com.cenobots.myapplication.events;


public class GetBaiduPushTokenEvent {
    private final int errorCode;
    private final String appId;
    private final String channelId;
    private final String userId;
    private final String requestId;


    public GetBaiduPushTokenEvent (int errorCode, String appId,
                                   String userId, String channelId, String requestId) {
        this.errorCode = errorCode;
        this.appId = appId;
        this.channelId = channelId;
        this.userId = userId;
        this.requestId = requestId;
    }

    public int getErrorCode() {
        return this.errorCode;
    }

    public String getAppId() {
        return appId;
    }

    public String getUserId() {
        return userId;
    }

    public String getChannelId() {
        return channelId;
    }

    public String getRequestId() {
        return requestId;
    }
}
