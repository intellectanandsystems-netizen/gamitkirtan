package com.example.campusconnect

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class WavyHeaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val startColor = ContextCompat.getColor(context, R.color.header_gradient_start)
    private val midColor = ContextCompat.getColor(context, R.color.header_gradient_mid)
    private val endColor = ContextCompat.getColor(context, R.color.header_gradient_end)

    private val primaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val shadowWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.navy_header_wave_shadow)
        style = Paint.Style.FILL
    }

    private val primaryPath = Path()
    private val shadowPath = Path()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            primaryPaint.shader = LinearGradient(
                0f,
                0f,
                w.toFloat(),
                h.toFloat(),
                intArrayOf(startColor, midColor, endColor),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if ((w <= 0f) || (h <= 0f)) return

        // Secondary subtle wave layer underneath the main gradient wave
        shadowPath.reset()
        shadowPath.moveTo(0f, 0f)
        shadowPath.lineTo(w, 0f)
        shadowPath.lineTo(w, h * 0.94f)
        shadowPath.cubicTo(
            w * 0.72f, h * 0.99f,
            w * 0.36f, h * 0.87f,
            0f, h * 0.95f
        )
        shadowPath.close()
        canvas.drawPath(shadowPath, shadowWavePaint)

        // Primary Indigo-to-Teal gradient wavy header
        primaryPath.reset()
        primaryPath.moveTo(0f, 0f)
        primaryPath.lineTo(w, 0f)
        primaryPath.lineTo(w, h * 0.88f)
        primaryPath.cubicTo(
            w * 0.70f, h * 0.82f,
            w * 0.36f, h * 0.96f,
            0f, h * 0.87f
        )
        primaryPath.close()
        canvas.drawPath(primaryPath, primaryPaint)
    }
}
