package my.sms.code

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

/**
 * 复制桥接 Activity：
 * 解决某些设备上直接从悬浮窗复制可能出现的问题。
 * 打开后立即复制文本并自动关闭，界面为全透明。
 */
class CopyBridgeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 让窗口尽可能透明、小
        window.setLayout(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        val container = FrameLayout(this).apply {
            // 避免闪白，简单放一个透明 TextView 即可
            addView(TextView(this@CopyBridgeActivity).apply {
                text = ""
                alpha = 0f
            })
        }
        setContentView(container)

        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        if (text.isNotBlank()) {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("code", text))
            Toast.makeText(this, "已复制：$text", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "没有可复制的文本", Toast.LENGTH_SHORT).show()
        }

        // 去掉切换动画，尽量无感
        try {
            overridePendingTransition(0, 0)
        } catch (_: Exception) {
        }

        finish()
    }

    companion object {
        const val EXTRA_TEXT = "extra_text"
    }
}
