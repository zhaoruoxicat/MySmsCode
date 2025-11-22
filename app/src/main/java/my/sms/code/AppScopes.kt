package my.sms.code

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * 全局协程作用域：一个主线程、一个 IO。
 */
object AppScopes {
    // 全局主线程作用域（更新 UI / 悬浮窗）
    val main = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // 全局 IO 作用域（网络请求等）
    val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)
}
