package my.sms.code.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 后端返回的验证码结构。
 * 字段名可以根据你的实际接口做调整，这里沿用你原来的设计。
 */
@Serializable
data class SmsCode(
    @SerialName("phone") val phone: String? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("content") val content: String? = null,
    @SerialName("time") val time: String? = null
)
