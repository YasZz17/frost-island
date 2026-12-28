package com.xynn.island
import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
class IslandService : AccessibilityService() {
    private lateinit var wm: WindowManager
    private lateinit var pill: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val open = System.currentTimeMillis() < IslandState.expandedUntil
            pill.text = if (open) "${IslandState.title}\n${IslandState.text}" else "Frost"
            pill.layoutParams = (pill.layoutParams as WindowManager.LayoutParams).apply {
                width = if (open) 820 else 300
                height = if (open) 180 else 84
            }
            wm.updateViewLayout(pill, pill.layoutParams)
            handler.postDelayed(this, 500)
        }
    }
    override fun onServiceConnected() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        pill = TextView(this).apply {
            setTextColor(Color.WHITE); textSize = 14f; gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.BLACK); cornerRadius = 100f
            }
            setOnClickListener {
                IslandState.expandedUntil =
                    if (System.currentTimeMillis() < IslandState.expandedUntil) 0
                    else System.currentTimeMillis() + 5000
            }
        }
        val p = WindowManager.LayoutParams(300, 84,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 24
        }
        wm.addView(pill, p); handler.post(tick)
    }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { handler.removeCallbacks(tick); wm.removeView(pill) }
}
