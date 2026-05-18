package com.kabaddi.arena.ui.match

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.data.model.MatchEvent

class KabaddiCourtView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var lastTouchX: Float = 0.5f
        private set
    var lastTouchY: Float = 0.5f
        private set

    private val events = mutableListOf<MatchEvent>()

    // Paints
    private val courtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B5E20")
        style = Paint.Style.FILL
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val midLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFEB3B")
        style = Paint.Style.STROKE
        strokeWidth = 5f
        pathEffect = DashPathEffect(floatArrayOf(20f, 10f), 0f)
    }
    private val raidDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val heatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 28f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val touchIndicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#80FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private var touchIndicatorX = -1f
    private var touchIndicatorY = -1f

    fun updateEvents(newEvents: List<MatchEvent>) {
        events.clear()
        events.addAll(newEvents)
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                lastTouchX = (event.x / width).coerceIn(0f, 1f)
                lastTouchY = (event.y / height).coerceIn(0f, 1f)
                touchIndicatorX = event.x
                touchIndicatorY = event.y
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                touchIndicatorX = -1f
                touchIndicatorY = -1f
                invalidate()
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val padding = 16f

        // Court background
        val courtRect = RectF(padding, padding, w - padding, h - padding)
        canvas.drawRoundRect(courtRect, 12f, 12f, courtPaint)

        // Court lines - outer boundary
        canvas.drawRoundRect(courtRect, 12f, 12f, linePaint)

        // Mid line
        canvas.drawLine(padding, h / 2, w - padding, h / 2, midLinePaint)

        // Baulk lines (1/3 and 2/3)
        val baulkY1 = padding + (h - 2 * padding) / 3f
        val baulkY2 = padding + (h - 2 * padding) * 2f / 3f
        canvas.drawLine(padding, baulkY1, w - padding, baulkY1, linePaint.apply { alpha = 120 })
        canvas.drawLine(padding, baulkY2, w - padding, baulkY2, linePaint.apply { alpha = 120 })
        linePaint.alpha = 255

        // Bonus lines (dashed, near ends)
        val bonusY1 = padding + (h - 2 * padding) * 0.15f
        val bonusY2 = padding + (h - 2 * padding) * 0.85f
        val bonusPaint = Paint(linePaint).apply {
            color = Color.parseColor("#FFA726")
            pathEffect = DashPathEffect(floatArrayOf(15f, 8f), 0f)
            alpha = 180
        }
        canvas.drawLine(padding, bonusY1, w - padding, bonusY1, bonusPaint)
        canvas.drawLine(padding, bonusY2, w - padding, bonusY2, bonusPaint)

        // Labels
        canvas.drawText("RAIDERS", w / 2, h * 0.1f, labelPaint.apply { textSize = 22f; alpha = 150 })
        canvas.drawText("DEFENDERS", w / 2, h * 0.93f, labelPaint.apply { textSize = 22f; alpha = 150 })
        labelPaint.alpha = 255

        // Draw heatmap dots for each event
        for (event in events) {
            val ex = padding + event.courtX * (w - 2 * padding)
            val ey = padding + event.courtY * (h - 2 * padding)

            // Glow effect
            val glowRadius = 28f
            val glowColor = when {
                event.eventType == EventType.SUPER_RAID || event.eventType == EventType.SUPER_TACKLE ->
                    Color.parseColor("#80FFD700")
                event.eventType == EventType.EMPTY_RAID || event.eventType == EventType.CAUGHT ->
                    Color.parseColor("#80FF1744")
                event.eventType.isRaid -> Color.parseColor("#8000E676")
                else -> Color.parseColor("#804FC3FF")
            }

            val shader = RadialGradient(ex, ey, glowRadius, glowColor, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            heatPaint.shader = shader
            canvas.drawCircle(ex, ey, glowRadius, heatPaint)
            heatPaint.shader = null

            // Core dot
            raidDotPaint.color = when {
                event.eventType == EventType.SUPER_RAID || event.eventType == EventType.SUPER_TACKLE ->
                    Color.parseColor("#FFD700")
                event.eventType == EventType.EMPTY_RAID || event.eventType == EventType.CAUGHT ->
                    Color.parseColor("#FF1744")
                event.eventType.isRaid -> Color.parseColor("#00E676")
                else -> Color.parseColor("#4FC3FF")
            }
            canvas.drawCircle(ex, ey, 7f, raidDotPaint)
        }

        // Touch indicator
        if (touchIndicatorX >= 0) {
            canvas.drawCircle(touchIndicatorX, touchIndicatorY, 20f, touchIndicatorPaint)
        }
    }
}
