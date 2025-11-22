package my.sms.code

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity

/**
 * 透明启动 Activity：
 * - 首先检查是否已配置 API 地址 & token
 * - 未配置：跳转到 SettingsActivity
 * - 已配置：检查悬浮窗权限 → 显示/刷新悬浮验证码气泡 → 自己 finish()
 */
class MainActivity : ComponentActivity() {

    private var overlay: OverlayViewManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1️⃣ 先检查是否已经配置 API
        if (!AppConfig.isConfigured(this)) {
            // 未配置：进入设置页面，让用户先填域名和 token
            startActivity(Intent(this, SettingsActivity::class.java))
            // 自己退出，等用户配置完再重新打开 App
            finish()
            return
        }

        // 2️⃣ 已经配置 API，接下来检查悬浮窗权限
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "请开启悬浮窗权限以显示验证码气泡", Toast.LENGTH_LONG).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            finish()
            return
        }

        // 3️⃣ 权限已开：创建悬浮窗管理器
        val mgr = OverlayViewManager(applicationContext)
        overlay = mgr

        // 设置刷新回调
        mgr.setOnRefreshClickListener {
            OverlayFetcher.refresh(this, mgr)
        }

        // 先占位显示一条“暂无验证码”
        mgr.showOrUpdate(null)

        // 异步拉取一次最新数据
        OverlayFetcher.refresh(this, mgr)

        // 立刻关闭透明 Activity，避免抢占触摸
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        // 悬浮窗继续留在屏幕上，不在这里 remove
    }
}
