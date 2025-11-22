package my.sms.code

import android.content.Context
import android.content.SharedPreferences
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * 负责保存和读取 API 配置：
 * - baseUrl：你的后端接口基础地址，例如：https://sms.example.com/api/sms/latest
 * - token：访问用的 token 字符串
 *
 * 为了简单起见，这里约定：请求时会自动在 URL 上追加 ?token=xxx 或 &token=xxx。
 */
object AppConfig {

    private const val PREF_NAME = "sms_code_config"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_TOKEN = "token"

    private fun sp(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isConfigured(context: Context): Boolean {
        val url = getBaseUrl(context)
        val token = getToken(context)
        return url.isNotBlank() && token.isNotBlank()
    }

    fun getBaseUrl(context: Context): String =
        sp(context).getString(KEY_BASE_URL, "") ?: ""

    fun getToken(context: Context): String =
        sp(context).getString(KEY_TOKEN, "") ?: ""

    fun setBaseUrl(context: Context, url: String) {
        sp(context).edit()
            .putString(KEY_BASE_URL, url.trim())
            .apply()
    }

    fun setToken(context: Context, token: String) {
        sp(context).edit()
            .putString(KEY_TOKEN, token.trim())
            .apply()
    }

    /**
     * 根据当前配置拼出完整请求 URL。
     * 约定：token 参数名叫 token，作为 query 参数追加上去。
     *
     * 返回 null 表示配置不完整或 URL 非法。
     */
    fun buildFullUrl(context: Context): HttpUrl? {
        val base = getBaseUrl(context).trim()
        val token = getToken(context).trim()
        if (base.isBlank() || token.isBlank()) return null

        val httpUrl = base.toHttpUrlOrNull() ?: return null

        // 如果基础 URL 已经带有 token，就不重复追加
        if (httpUrl.queryParameter("token") != null) {
            return httpUrl
        }

        return httpUrl.newBuilder()
            .addQueryParameter("token", token)
            .build()
    }
}
