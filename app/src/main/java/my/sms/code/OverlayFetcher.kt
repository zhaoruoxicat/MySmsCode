package my.sms.code

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 负责调用 ApiClient 拉取数据，并更新悬浮窗。
 */
object OverlayFetcher {

    /** 拉取最新并更新悬浮窗；失败时不崩溃，置空占位 */
    fun refresh(context: Context, overlay: OverlayViewManager) {
        // 先置为“暂无”，避免显示旧数据
        overlay.showOrUpdate(null)

        // 先构造 URL，如果配置不完整则直接返回
        val fullUrl = AppConfig.buildFullUrl(context)
        if (fullUrl == null) {
            // 配置不完整或 URL 非法，直接不请求
            return
        }

        AppScopes.io.launch {
            val data = try {
                ApiClient.fetchLatest(fullUrl)
            } catch (_: Exception) {
                null
            }

            withContext(Dispatchers.Main) {
                overlay.showOrUpdate(data)
            }
        }
    }
}
