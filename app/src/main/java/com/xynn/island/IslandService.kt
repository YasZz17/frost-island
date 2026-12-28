package com.xynn.island

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView

class IslandService : AccessibilityService() {
    companion object { var instance: IslandService? = null }

    private lateinit var wm: WindowManager
    private lateinit var pill: TextView
    private lateinit var params: WindowManager.LayoutParams
    private val handler = Handler(Looper.getMainLooper())
    private var expanded = false

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun prefs() = getSharedPreferences("frost", MODE_PRIVATE)

    private val ticker = object : Runnable {
        override fun run() {
            val active = System.currentTimeMillis() < IslandState.expandedUntil
            if (active != expanded) {
                expanded = active
                pill.text = if (active) {
                    listOf(IslandState.title, IslandState.text)
                        .filter { it.isNotBlank() }.joinToString(": ")
                } else ""
                refresh()
            }
            handler.postDelayed(this, 300)
        }
    }

    override fun onServiceConnected() {
        instance = this
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        pill = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(dp(16), 0, dp(16), 0)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(40).toFloat()
            }
        }
        params = WindowManager.LayoutParams(
            dp(120), dp(32),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL }

        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        pill.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY
                    startX = params.x; startY = params.y; true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (e.rawX - downX).toInt()
                    params.y = (startY + (e.rawY - downY).toInt()).coerceAtLeast(0)
                    wm.updateViewLayout(pill, params); true
                }
                MotionEvent.ACTION_UP -> {
                    prefs().edit()
                        .putInt("x", params.x)
                        .putInt("y", (params.y / resources.displayMetrics.density).toInt())
                        .apply()
                    true
                }
                else -> false
            }
        }
        refresh()
        wm.addView(pill, params)
        handler.post(ticker)
    }

    fun refresh() {
        if (!::pill.isInitialized) return
        val p = prefs()
        params.width = dp(if (expanded) maxOf(p.getInt("width", 120), 260) else p.getInt("width", 120))
        params.height = dp(if (expanded) maxOf(p.getInt("height", 32), 44) else p.getInt("height", 32))
        params.x = p.getInt("x", 0)
        params.y = dp(p.getInt("y", 24))
        if (::wm.isInitialized && pill.parent != null) wm.updateViewLayout(pill, params)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() {
        instance = null
        handler.removeCallbacks(ticker)
        if (::pill.isInitialized && pill.parent != null) wm.removeView(pill)
        super.onDestroy()
    }
}
