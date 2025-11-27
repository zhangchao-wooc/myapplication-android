package com.cenobots.myapplication.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.text.TextUtils
import android.util.Log
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.Locale

/**
 * 获取系统设备信息的工具类
 */
object DeviceInfoUtil {
    val osVersion: String?
        /* 获取手机唯一序列号 */
        get() = Build.VERSION.RELEASE

    val model: String?
        /* 获取手机型号 */
        get() = Build.MODEL

    val manufacturers: String?
        /* 获取手机厂商 */
        get() = Build.MANUFACTURER

    /* 获取app的版本信息 */
    fun getVersionCode(context: Context): Int {
        val manager = context.packageManager
        try {
            val packageInfo = manager.getPackageInfo(context.packageName, 0)
            return packageInfo.versionCode // 系统版本号
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return 0
    }

    fun getVersionName(context: Context): String? {
        val manager = context.packageManager
        try {
            val packageInfo = manager.getPackageInfo(context.packageName, 0)
            return packageInfo.versionName // 系统版本名
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return ""
    }

    /**
     * getSystemProperty
     *
     * @param propName property name
     * @return result
     */
    fun getSystemProperty(propName: String?): String? {
        var line: String?
        var input: BufferedReader? = null
        try {
            val p = Runtime.getRuntime().exec("getprop $propName")
            input = BufferedReader(InputStreamReader(p.inputStream), 1024)
            line = input.readLine()
            input.close()
        } catch (ex: IOException) {
            return null
        } finally {
            if (input != null) {
                try {
                    input.close()
                } catch (e: IOException) {
                    Log.d("DeviceInfoUtil", "close bufferedReader error $e")
                }
            }
        }
        return line
    }

    val isGoogleRom: Boolean
        /**
         * 判断 google miui emui meizu oppo vivo 360 Rom
         *
         * @return result
         */
        get() {
            val property =
                getSystemProperty("ro.product.vendor.manufacturer")
            return !TextUtils.isEmpty(property) && property!!.lowercase(Locale.getDefault())
                .contains("google")
        }

    val isMiuiRom: Boolean
        get() {
            val property =
                getSystemProperty("ro.miui.ui.version.name")
            return !TextUtils.isEmpty(property)
        }

    val isEmuiRom: Boolean
        get() {
            val property =
                getSystemProperty("ro.build.version.emui")
            return !TextUtils.isEmpty(property)
        }

    val isMeizuRom: Boolean
        get() {
            val property = getSystemProperty("ro.build.display.id")
            return property != null && property.lowercase(Locale.getDefault())
                .contains("flyme")
        }

    val isOppoRom: Boolean
        get() {
            val property =
                getSystemProperty("ro.build.version.opporom")
            return !TextUtils.isEmpty(property)
        }

    val isVivoRom: Boolean
        get() {
            val property = getSystemProperty("ro.vivo.os.version")
            return !TextUtils.isEmpty(property)
        }

    fun is360Rom(): Boolean {
        return Build.MANUFACTURER != null
                && (Build.MANUFACTURER.lowercase(Locale.getDefault()).contains("qiku")
                || Build.MANUFACTURER.contains("360"))
    }
}