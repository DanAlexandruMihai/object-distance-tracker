package com.example.sma35

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

// A green box is used to highlight the object
class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    //true - highlight the object box, false - don't
    private val ENABLE_DRAWING = true
    // ==========================================

    private val paint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }

    private var box: RectF? = null

    fun updateBox(newBox: RectF?) {
        box = newBox
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (ENABLE_DRAWING) {
            box?.let {
                canvas.drawRect(it, paint)
            }
        }
    }
}