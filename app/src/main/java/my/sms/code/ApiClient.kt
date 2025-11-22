package my.sms.code

import my.sms.code.model.SmsCode
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * 简单的网络客户端：
 * 接收一个完整的 HttpUrl，返回一条最新验证码。
 *
 * 协议约定：
 *   - 200 + JSON：返回一条验证码
 *   - 204：暂无新验证码，返回 null
 */
object ApiClient {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val client = OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    @Throws(Exception::class)
    fun fetchLatest(fullUrl: HttpUrl): SmsCode? {
        val req = Request.Builder()
            .url(fullUrl)
            .get()
            .header("Accept", "application/json")
            .build()

        client.newCall(req).execute().use { resp ->
            if (resp.code == 204) {
                // 无新验证码
                return null
            }
            val bodyStr = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw RuntimeException("HTTP ${resp.code}: $bodyStr")
            }
            if (bodyStr.isBlank()) {
                return null
            }
            return json.decodeFromString<SmsCode>(bodyStr)
        }
    }
}
