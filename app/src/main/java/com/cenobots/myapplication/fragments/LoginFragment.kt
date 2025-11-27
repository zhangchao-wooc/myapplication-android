package com.cenobots.myapplication.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.cenobots.myapplication.R
import com.cenobots.myapplication.databinding.FragmentLoginBinding
import com.microsoft.identity.client.AuthenticationCallback
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.IPublicClientApplication
import com.microsoft.identity.client.IPublicClientApplication.ApplicationCreatedListener
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.exception.MsalException

class LoginFragment : Fragment() {
    private var binding: FragmentLoginBinding? = null
    private var msalClient: IPublicClientApplication? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //        initMsal(); // 初始化MSAL客户端
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding!!.getRoot()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding!!.buttonFirst.setOnClickListener {
            if (msalClient != null) {
                // 获取登录token
                msalClient!!.acquireToken(
                    activity!!,
                    arrayOf<String>("User.Read"),  // 请求的权限
                    object : AuthenticationCallback {
                        override fun onSuccess(authenticationResult: IAuthenticationResult) {
                            // 登录成功
                            val accessToken = authenticationResult.accessToken
                            val account = authenticationResult.account
                            showSuccessDialog(accessToken)
                            Log.d(TAG, account.username) // 添加调试日志
                            Log.d(TAG, account.id) // 添加调试日志
                            Log.d(TAG, accessToken) // 添加调试日志
                        }

                        override fun onError(exception: MsalException) {
                            // 登录失败
                            showErrorDialog(exception.message)
                        }

                        override fun onCancel() {
                            // 用户取消
                            showCancelDialog()
                        }
                    })
            } else {
                AlertDialog.Builder(requireContext())
                    .setTitle("提示")
                    .setMessage("msalClient is null")
                    .setPositiveButton("确定", null)
                    .show()
            }
        }
    }

    private fun initMsal() {
        Log.d(TAG, "初始化MSAL客户端")
        PublicClientApplication.create(
            activity!!,
            R.raw.auth_config,  // 配置文件，放在res/raw目录下
            object : ApplicationCreatedListener {
                override fun onCreated(application: IPublicClientApplication?) {
                    Log.d(TAG, "msalClient 初始化成功")
                    msalClient = application
                }

                override fun onError(exception: MsalException) {
                    // 处理错误
                    Log.d(TAG, "msalClient 初始化失败" + exception.message)
                }
            })
    }

    private fun showSuccessDialog(token: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("登录成功")
            .setMessage("Token: " + token.take(20) + "...")
            .setPositiveButton("确定", null)
            .show()
    }

    private fun showErrorDialog(message: String?) {
        AlertDialog.Builder(requireContext())
            .setTitle("登录失败")
            .setMessage(message)
            .setPositiveButton("确定", null)
            .show()
    }

    private fun showCancelDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("提示")
            .setMessage("您已取消登录")
            .setPositiveButton("确定", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    companion object {
        private const val TAG = "LoginFragment" // 定义日志标签
    }
}