package com.cenobots.myapplication.utils

import android.os.Bundle
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object ConversionUtil {
    @Throws(JSONException::class)
    fun convertBundleToJson(bundle: Bundle): JSONObject {
        val jsonObject = JSONObject()

        for (key in bundle.keySet()) {
            val value = bundle.get(key)
            if (value is Bundle) {
                // 递归处理嵌套的Bundle
                jsonObject.put(key, convertBundleToJson(value))
            } else if (value is String) {
                jsonObject.put(key, value)
            } else if (value is Int || value is Boolean || value is Long ||
                value is Double || value is Float || value is Byte
            ) {
                jsonObject.put(key, value)
            } else if (value is Array<*> && value.isArrayOf<String>()) {
                val array = JSONArray()
                for (s in value) {
                    array.put(s)
                }
                jsonObject.put(key, array)
            } else if (value is IntArray) {
                val array = JSONArray()
                for (s in value) {
                    array.put(s)
                }
                jsonObject.put(key, array)
            } else if (value is BooleanArray) {
                val array = JSONArray()
                for (s in value) {
                    array.put(s)
                }
                jsonObject.put(key, array)
            } else if (value == null) {
                jsonObject.put(key, JSONObject.NULL)
            } else {
                // 其他类型，可以添加更多类型的处理
                jsonObject.put(key, value.toString())
            }
        }
        return jsonObject
    }
}
