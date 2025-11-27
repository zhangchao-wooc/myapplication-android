package com.cenobots.myapplication.models

class BaiduPush {
    private var errorCode = 0
    private var appId: String? = null
    private var userId: String? = null
    private var channelId: String? = null
    private var requestId: String? = null
    private var unBindErrorCode = 0
    private var unBindRequestId: String? = null

    fun setBindResult(
        errorCode: Int,
        appId: String?,
        userId: String?,
        channelId: String?,
        requestId: String?
    ) {
        this.errorCode = errorCode
        this.appId = appId
        this.userId = userId
        this.channelId = channelId
        this.requestId = requestId
    }

    fun setUnBindResult(errorCode: Int, requestId: String?) {
        this.unBindErrorCode = errorCode
        this.unBindRequestId = requestId
    }

    val bindResult: BindResult
        get() = BindResult(errorCode, appId, userId, channelId, requestId)

    val unBindResult: UnBindResult
        get() = UnBindResult(unBindErrorCode, unBindRequestId)

    // 绑定结果类
    class BindResult(
        val errorCode: Int,
        val appId: String?,
        val userId: String?,
        val channelId: String?,
        val requestId: String?
    )

    // 解绑结果类
    class UnBindResult(var errorCode: Int, var requestId: String?)
}

