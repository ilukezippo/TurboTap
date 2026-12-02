package com.ilukezippo.turbotap

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Taps the screen (dispatchGesture) at the targets the user places, and hosts the floating
 * controls. Its overlay windows are accessibility overlays, so no "draw over other apps"
 * permission is needed.
 */
class TapService : AccessibilityService() {

    companion object {
        /** The running service, or null when it's switched off in Accessibility settings. */
        var instance: TapService? = null
            private set

        /** Lets the main screen refresh when tapping starts/stops. */
        var onStateChanged: (() -> Unit)? = null
    }

    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())

    private var panel: LinearLayout? = null
    private var panelLp: WindowManager.LayoutParams? = null
    private var btnStart: TextView? = null
    private var tvCount: TextView? = null
    private val targets = mutableListOf<Target>()

    var running = false
        private set
    private var tapCount = 0L
    private var startedAt = 0L
    private var nextIndex = 0
    private var points: List<Pair<Float, Float>> = emptyList()
    private var settings = Prefs.Snapshot()

    private class Target(val view: TargetView, val lp: WindowManager.LayoutParams)

    // ------------------------------------------------------------------ lifecycle

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        onStateChanged?.invoke()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() = stopTapping()

    override fun onUnbind(intent: Intent?): Boolean {
        hideControls()
        instance = null
        onStateChanged?.invoke()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        hideControls()
        instance = null
        onStateChanged?.invoke()
        super.onDestroy()
    }

    /** Volume Down stops the tapping (when that option is on). */
    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (running && event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && Prefs.volumeStop(this)) {
            if (event.action == KeyEvent.ACTION_DOWN) stopTapping()
            return true
        }
        return false
    }

    // ------------------------------------------------------------------ floating controls

    val controlsShown get() = panel != null

    fun showControls() {
        if (panel != null) return
        buildPanel()
        val saved = Prefs.targets(this)
        if (saved.isEmpty()) addTarget() else saved.forEach { (x, y) -> addTarget(x, y) }
    }

    fun hideControls() {
        stopTapping()
        saveTargets()
        targets.forEach { runCatching { wm.removeView(it.view) } }
        targets.clear()
        panel?.let { runCatching { wm.removeView(it) } }
        panel = null
        onStateChanged?.invoke()
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
    private fun dpi(v: Float) = dp(v).toInt()

    private fun overlayParams(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun roundButton(label: String, color: Int, size: Float = 46f, onClick: () -> Unit) =
        TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = if (label.length > 1) 13f else 18f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
            layoutParams = LinearLayout.LayoutParams(dpi(size), dpi(size)).apply { topMargin = dpi(8f) }
            setOnClickListener { onClick() }
        }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildPanel() {
        val p = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dpi(8f), dpi(10f), dpi(8f), dpi(10f))
            background = GradientDrawable().apply {
                cornerRadius = dp(30f)
                setColor(0xE61E2027.toInt())
                setStroke(dpi(1f), 0xFF3A3E4A.toInt())
            }
            elevation = dp(8f)
        }
        val grip = ImageView(this).apply {
            setImageResource(R.drawable.logo)
            layoutParams = LinearLayout.LayoutParams(dpi(42f), dpi(42f))
            contentDescription = "Move"
        }
        p.addView(grip)
        btnStart = roundButton("▶", 0xFF2FB862.toInt(), 52f) { if (running) stopTapping() else startTapping() }
        p.addView(btnStart)
        p.addView(roundButton("+", 0xFF3A3E4A.toInt()) { if (!running) addTarget() })
        p.addView(roundButton("−", 0xFF3A3E4A.toInt()) { if (!running) removeTarget() })
        p.addView(roundButton("⚙", 0xFF3A3E4A.toInt()) { openApp() })
        p.addView(roundButton("✕", 0xFF3A3E4A.toInt()) { hideControls() })
        tvCount = TextView(this).apply {
            text = "0"
            setTextColor(0xFF9AA0AE.toInt())
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dpi(6f), 0, 0)
        }
        p.addView(tvCount)

        val lp = overlayParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT).apply {
            x = dpi(12f)
            y = resources.displayMetrics.heightPixels / 4
        }
        // drag the whole panel by the logo
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        grip.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = startX + (e.rawX - downX).toInt(); lp.y = startY + (e.rawY - downY).toInt()
                    runCatching { wm.updateViewLayout(p, lp) }
                }
            }
            true
        }
        wm.addView(p, lp)
        panel = p
        panelLp = lp
        onStateChanged?.invoke()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addTarget(x: Int? = null, y: Int? = null) {
        if (targets.size >= 9) return
        val size = dpi(TargetView.SIZE_DP)
        val dm = resources.displayMetrics
        val v = TargetView(this, targets.size + 1)
        val lp = overlayParams(size, size).apply {
            this.x = x ?: (dm.widthPixels / 2 - size / 2 + targets.size * dpi(24f))
            this.y = y ?: (dm.heightPixels / 2 - size / 2 + targets.size * dpi(24f))
        }
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        v.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = startX + (e.rawX - downX).toInt(); lp.y = startY + (e.rawY - downY).toInt()
                    runCatching { wm.updateViewLayout(v, lp) }
                }
                MotionEvent.ACTION_UP -> saveTargets()
            }
            true
        }
        wm.addView(v, lp)
        targets += Target(v, lp)
        saveTargets()
    }

    private fun removeTarget() {
        if (targets.size <= 1) return
        val t = targets.removeAt(targets.lastIndex)
        runCatching { wm.removeView(t.view) }
        saveTargets()
    }

    private fun saveTargets() {
        if (targets.isNotEmpty()) Prefs.saveTargets(this, targets.map { it.lp.x to it.lp.y })
    }

    private fun openApp() {
        stopTapping()
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    // ------------------------------------------------------------------ tapping

    fun startTapping() {
        if (running || panel == null) return
        if (targets.isEmpty()) addTarget()
        settings = Prefs.snapshot(this)
        // where each target's centre really is on screen
        points = targets.map { t ->
            val loc = IntArray(2)
            t.view.getLocationOnScreen(loc)
            (loc[0] + t.view.width / 2f) to (loc[1] + t.view.height / 2f)
        }
        // let the taps go through the targets to the app underneath
        targets.forEach { t ->
            t.lp.flags = t.lp.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            t.view.alpha = 0.35f
            runCatching { wm.updateViewLayout(t.view, t.lp) }
        }
        running = true
        tapCount = 0
        nextIndex = 0
        startedAt = SystemClock.uptimeMillis()
        btnStart?.apply { text = "■"; (background as GradientDrawable).setColor(0xFFE0474C.toInt()) }
        updateCount()
        handler.post(tick)
        onStateChanged?.invoke()
    }

    fun stopTapping() {
        if (!running) return
        running = false
        handler.removeCallbacks(tick)
        targets.forEach { t ->
            t.lp.flags = t.lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            t.view.alpha = 1f
            runCatching { wm.updateViewLayout(t.view, t.lp) }
        }
        btnStart?.apply { text = "▶"; (background as GradientDrawable).setColor(0xFF2FB862.toInt()) }
        onStateChanged?.invoke()
    }

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            val s = settings
            if (s.stopEnabled && s.stopValue > 0) {
                val done = if (s.stopUnitMinutes) SystemClock.uptimeMillis() - startedAt >= s.stopValue * 60_000L
                else tapCount >= s.stopValue
                if (done) { stopTapping(); return }
            }
            val (cx, cy) = points[nextIndex % points.size]
            nextIndex++
            var x = cx
            var y = cy
            if (s.spreadDp > 0) {                     // random spot inside a circle around the target
                val r = dp(s.spreadDp.toFloat()) * sqrt(Random.nextFloat())
                val a = Random.nextDouble(0.0, Math.PI * 2)
                x += (r * cos(a)).toFloat(); y += (r * sin(a)).toFloat()
            }
            val dm = resources.displayMetrics
            x = x.coerceIn(1f, dm.widthPixels - 2f)
            y = y.coerceIn(1f, dm.heightPixels - 2f)
            val path = Path().apply { moveTo(x, y) }
            val press = Prefs.PRESS_MS + if (s.randomTiming) Random.nextLong(0, 12) else 0
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, press))
                .build()
            dispatchGesture(gesture, null, null)
            tapCount++
            updateCount()

            var interval = 1000.0 / s.tapsPerSecond
            if (s.randomTiming) interval *= Random.nextDouble(0.75, 1.25)
            handler.postDelayed(this, interval.toLong().coerceAtLeast(press + 8))
        }
    }

    private fun updateCount() {
        tvCount?.text = when {
            tapCount >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", tapCount / 1_000_000.0)
            tapCount >= 10_000 -> "${tapCount / 1000}k"
            else -> tapCount.toString()
        }
    }

    // ------------------------------------------------------------------ target view

    /** Round crosshair with its number; taps land in its centre. */
    private class TargetView(ctx: Context, val number: Int) : View(ctx) {
        companion object { const val SIZE_DP = 64f }

        private val d = ctx.resources.displayMetrics.density
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x555B8CFF; style = Paint.Style.FILL }
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF5B8CFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3 * d
        }
        private val cross = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 2 * d }
        private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 12 * d; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }

        override fun onDraw(canvas: Canvas) {
            val c = width / 2f
            val r = c - 3 * d
            canvas.drawCircle(c, c, r, fill)
            canvas.drawCircle(c, c, r, ring)
            val g = 7 * d
            canvas.drawLine(c - r + 6 * d, c, c - g, c, cross)
            canvas.drawLine(c + g, c, c + r - 6 * d, c, cross)
            canvas.drawLine(c, c - r + 6 * d, c, c - g, cross)
            canvas.drawLine(c, c + g, c, c + r - 6 * d, cross)
            canvas.drawCircle(c, c, 2.5f * d, cross)
            canvas.drawText(number.toString(), c + r * 0.55f, c - r * 0.42f, label)
        }
    }
}
