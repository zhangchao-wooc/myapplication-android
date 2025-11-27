package com.cenobots.myapplication.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.Navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI.navigateUp
import androidx.navigation.ui.NavigationUI.setupActionBarWithNavController
import com.cenobots.myapplication.R
import com.cenobots.myapplication.databinding.ActivityMainBinding
import com.cenobots.myapplication.utils.ConversionUtil
import com.google.android.material.snackbar.Snackbar
import org.json.JSONException


class MainActivity : AppCompatActivity() {
    private var appBarConfiguration: AppBarConfiguration? = null
    private var binding: ActivityMainBinding? = null
    private val webView: WebView? = null

    fun bundleToJson(bundle: Bundle): String? {
        try {
            return ConversionUtil.convertBundleToJson(bundle).toString()
        } catch (e: JSONException) {
            e.printStackTrace()
            return null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding!!.getRoot())

        initWebView()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    private fun initWebView() {
//        webView = findViewById(R.id.webview);
//        webView.getSettings().setJavaScriptEnabled(true);
//        webView.setWebViewClient(new WebViewClient() {
//            @Override
//            public void onPageFinished(WebView view, String url) {
//                super.onPageFinished(view, url);
//                JSONObject jsonData = new JSONObject();
//                JSONArray phoneNumbers = new JSONArray();
//                JSONArray emailAddresses = new JSONArray();
//                try {
//                    phoneNumbers.put("+1 123456789");
//                    phoneNumbers.put("13170027668");
//                    jsonData.put("phoneNumbers", phoneNumbers);
//                    emailAddresses.put("service@cenobots.com");
//                    emailAddresses.put("wooc@cz-robots.com");
//                    jsonData.put("emailAddresses", emailAddresses);
//
//                    JSONObject json = new JSONObject();
//                    json.put("action", "SERVICE_INFO");
//                    json.put("data", jsonData);
//                    String jsonString = json.toString();
//                    System.out.println(jsonString);
//                    webView.loadUrl("javascript:window.postMessage(JSON.stringify(" + jsonString + "), '*');");
//                } catch (JSONException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//  webView!!.loadUrl("http://192.168.111.90:3000/solutions/L50/201/zh_CN.html");
//
        setSupportActionBar(binding!!.toolbar)

        val navController = findNavController(this, R.id.nav_host_fragment_content_main)
        appBarConfiguration = AppBarConfiguration.Builder(navController.graph).build()
        setupActionBarWithNavController(this, navController, appBarConfiguration!!)

        binding!!.fab.setOnClickListener { view ->
            Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                .setAction("Action", null).show()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.

        if (item.itemId == R.id.push) {
            val navController = findNavController(this, R.id.nav_host_fragment_content_main)
            navController.navigate(R.id.action_LoginFragment_to_TPNSFragment)
            return true
        } else if (item.itemId == R.id.amazon_sns) {
            // 创建Intent跳转到目标Activity（比如 PushActivity）
            val amazonSnsIntent = Intent(this, AmazonSNSActivity::class.java)
            startActivity(amazonSnsIntent)
            return true
        } else {
            // 其他菜单项的处理（如果有）
            return super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(this, R.id.nav_host_fragment_content_main)
        return navigateUp(navController, appBarConfiguration!!)
                || super.onSupportNavigateUp()
    }

    companion object {
        private const val TAG = "MainActivity"

        // 定义常量
        private val MENU_PUSH = R.id.push
        private val MENU_AMAZON_SNS = R.id.amazon_sns
    }
}