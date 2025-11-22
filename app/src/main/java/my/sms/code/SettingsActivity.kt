package my.sms.code

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * 首次运行时的简单设置界面：
 * - 输入 API 基础地址（不包含 token）
 * - 输入 token 字符串
 *
 * 示例：
 *   API 地址: https://sms.example.com/api/sms/latest
 *   Token:    abc123456
 */
class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val etBaseUrl = findViewById<EditText>(R.id.et_base_url)
        val etToken = findViewById<EditText>(R.id.et_token)
        val btnSave = findViewById<Button>(R.id.btn_save)

        // 如果之前已经配置过，就显示在输入框里，方便修改
        val currentUrl = AppConfig.getBaseUrl(this)
        val currentToken = AppConfig.getToken(this)
        if (currentUrl.isNotBlank()) etBaseUrl.setText(currentUrl)
        if (currentToken.isNotBlank()) etToken.setText(currentToken)

        btnSave.setOnClickListener {
            val baseUrl = etBaseUrl.text.toString().trim()
            val token = etToken.text.toString().trim()

            if (baseUrl.isBlank()) {
                Toast.makeText(this, "API 地址不能为空", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (token.isBlank()) {
                Toast.makeText(this, "Token 不能为空", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AppConfig.setBaseUrl(this, baseUrl)
            AppConfig.setToken(this, token)

            Toast.makeText(this, "已保存 API 配置", Toast.LENGTH_SHORT).show()
            finish() // 返回 MainActivity；下次再打开 App 就会直接弹悬浮窗
        }
    }
}
