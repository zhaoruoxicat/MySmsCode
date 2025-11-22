package my.sms.code

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.PixelFormat
import android.view.*
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import my.sms.code.model.SmsCode
import kotlin.math.roundToInt

/**
 * 管理单个悬浮验证码气泡 View：
 * - 负责创建 / 添加 / 移除悬浮窗
 * - 负责更新内容、复制、拖动、刷新、关闭等交互
 */
class OverlayViewManager(
    private val context: Context
) {

    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var rootView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var tvTitle: TextView? = null
    private var tvPhone: TextView? = null
    private var tvTime: TextView? = null
    private var tvCode: TextView? = null
    private var tvContent: TextView? = null
    private var btnCopyCode: Button? = null
    private var btnRefresh: Button? = null
    private var btnClose: Button? = null

    private var onRefresh: (() -> Unit)? = null

    fun setOnRefreshClickListener(block: (() -> Unit)?) {
        onRefresh = block
    }

    /**
     * 显示或更新内容：
     * - 第一次调用时创建并添加悬浮窗
     * - 之后调用只更新文本
     */
    fun showOrUpdate(data: SmsCode?) {
        if (rootView == null) {
            createAndAddView()
        }
        updateContent(data)
    }

    /**
     * 从窗口移除悬浮窗。
     */
    fun remove() {
        val view = rootView ?: return
        try {
            windowManager.removeView(view)
        } catch (_: Exception) {
        }
        rootView = null
        layoutParams = null
    }

    // ---------------- 内部实现 ----------------

    private fun createAndAddView() {
        if (rootView != null) return

        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.overlay_bubble, null)

        rootView = view

        tvTitle = view.findViewById(R.id.tvTitle)
        tvPhone = view.findViewById(R.id.tvPhone)
        tvTime = view.findViewById(R.id.tvTime)
        tvCode = view.findViewById(R.id.tvCode)
        tvContent = view.findViewById(R.id.tvContent)
        btnCopyCode = view.findViewById(R.id.btnCopyCode)
        btnRefresh = view.findViewById(R.id.btnRefresh)
        btnClose = view.findViewById(R.id.btnClose)

        // 点击复制验证码
        btnCopyCode?.setOnClickListener {
            val code = tvCode?.text?.toString()?.trim().orEmpty()
            if (code.isBlank() || code == "暂无验证码") {
                toast("当前没有可复制的验证码")
            } else {
                copyToClipboard(code)
            }
        }

        // 点击刷新
        btnRefresh?.setOnClickListener {
            onRefresh?.invoke()
        }

        // 点击关闭
        btnClose?.setOnClickListener {
            remove()
        }

        // 拖动逻辑：只在上半部分（drag_area）拖动，不影响按钮点击
        val dragArea = view.findViewById<View>(R.id.drag_area)
        setupDrag(dragArea)

        val lp = WindowManager.LayoutParams().apply {
            width = WindowManager.LayoutParams.WRAP_CONTENT
            height = WindowManager.LayoutParams.WRAP_CONTENT

            // 悬浮窗类型
            type = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            flags =
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.TOP or Gravity.START

            // 初始位置：右上角稍微往下一点
            val density = context.resources.displayMetrics.density
            x = (16 * density).roundToInt()
            y = (context.resources.displayMetrics.heightPixels * 0.15f).roundToInt()
        }

        layoutParams = lp
        windowManager.addView(view, lp)
    }

    private fun updateContent(data: SmsCode?) {
        if (data == null) {
            tvTitle?.text = "最新验证码"
            tvPhone?.text = ""
            tvTime?.text = ""
            tvCode?.text = "暂无验证码"
            tvContent?.text = "暂无内容"
            return
        }

        tvTitle?.text = "最新验证码"
        tvPhone?.text = data.phone.orEmpty()
        tvTime?.text = data.time.orEmpty()

        val code = data.code?.takeIf { it.isNotBlank() }
            ?: extractCodeFromText(data.content.orEmpty())
        tvCode?.text = code ?: "暂无验证码"

        tvContent?.text = data.content.orEmpty()
    }

    private fun extractCodeFromText(text: String): String? {
        // 简单的 4-8 位数字验证码匹配
        val regex = Regex("\\b(\\d{4,8})\\b")
        val match = regex.find(text)
        return match?.groupValues?.getOrNull(1)
    }

    private fun copyToClipboard(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("code", text)
        cm.setPrimaryClip(clip)
        toast("已复制：$text")
    }

    private fun toast(msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    /**
     * 把拖动事件只挂在 dragView 上，不影响下面的按钮。
     */
    private fun setupDrag(dragView: View) {
        var lastX = 0f
        var lastY = 0f
        var dragging = false

        dragView.setOnTouchListener { _, event ->
            val lp = layoutParams ?: return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dragging = true
                    lastX = event.rawX
                    lastY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    if (!dragging) return@setOnTouchListener false
                    val dx = event.rawX - lastX
                    val dy = event.rawY - lastY

                    lp.x += dx.roundToInt()
                    lp.y += dy.roundToInt()

                    try {
                        windowManager.updateViewLayout(rootView, lp)
                    } catch (_: Exception) {
                    }

                    lastX = event.rawX
                    lastY = event.rawY
                    true
                }

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> {
                    dragging = false
                    true
                }

                else -> false
            }
        }
    }
}
