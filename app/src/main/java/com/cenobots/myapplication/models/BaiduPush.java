package com.cenobots.myapplication.models;

public class BaiduPush {
    private int errorCode;
    private String appId;
    private String userId;
    private String channelId;
    private String requestId;
    private int unBindErrorCode;
    private String unBindRequestId;

    public void setBindResult(int errorCode, String appId, String userId, String channelId, String requestId) {
        this.errorCode = errorCode;
        this.appId = appId;
        this.userId = userId;
        this.channelId = channelId;
        this.requestId = requestId;
    }

    public void setUnBindResult(int errorCode, String requestId) {
        this.unBindErrorCode = errorCode;
        this.unBindRequestId = requestId;
    }

    public BindResult getBindResult() {
        return new BindResult(errorCode, appId, userId, channelId, requestId);
    }

    public UnBindResult getUnBindResult() {
        return new UnBindResult(unBindErrorCode, unBindRequestId);
    }

    // 绑定结果类
    public static class BindResult {
        public final int errorCode;
        public final String appId;
        public final String userId;
        public final String channelId;
        public final String requestId;

        public BindResult(int errorCode, String appId, String userId, String channelId, String requestId) {
            this.errorCode = errorCode;
            this.appId = appId;
            this.userId = userId;
            this.channelId = channelId;
            this.requestId = requestId;
        }
    }

    // 解绑结果类
    public static class UnBindResult {
        public int errorCode;
        public String requestId;

        public UnBindResult(int errorCode, String requestId) {
            this.errorCode = errorCode;
            this.requestId = requestId;
        }
    }
}

