package com.example.sokakhikayesi

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.view.View

class SceneView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.65f,
            intArrayOf(Color.rgb(27, 42, 74), Color.rgb(245, 158, 91)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        paint.color = Color.rgb(255, 214, 140)
        canvas.drawCircle(w * 0.72f, h * 0.45f, h * 0.09f, paint)

        paint.color = Color.rgb(60, 50, 80)
        canvas.drawRect(w * 0.55f, h * 0.28f, w * 0.62f, h * 0.62f, paint)
        canvas.drawRect(w * 0.62f, h * 0.2f, w * 0.7f, h * 0.62f, paint)

        paint.color = Color.rgb(70, 70, 78)
        canvas.drawRect(0f, h * 0.78f, w, h, paint)
        paint.color = Color.rgb(230, 200, 60)
        canvas.drawRect(0f, h * 0.9f, w, h * 0.92f, paint)

        drawPalm(canvas, w * 0.12f, h * 0.62f, h * 0.35f)
        drawPalm(canvas, w * 0.88f, h * 0.6f, h * 0.38f)

        paint.color = Color.rgb(20, 20, 28)
        canvas.drawRoundRect(w * 0.55f, h * 0.7f, w * 0.92f, h * 0.8f, 20f, 20f, paint)
        paint.color = Color.rgb(255, 80, 60)
        canvas.drawRect(w * 0.6f, h * 0.72f, w * 0.64f, h * 0.75f, paint)
        paint.color = Color.BLACK
        canvas.drawCircle(w * 0.63f, h * 0.8f, h * 0.03f, paint)
        canvas.drawCircle(w * 0.84f, h * 0.8f, h * 0.03f, paint)

        paint.color = Color.rgb(40, 45, 60)
        canvas.drawRoundRect(w * 0.3f, h * 0.42f, w * 0.48f, h * 0.8f, 30f, 30f, paint)
        paint.color = Color.rgb(230, 190, 150)
        canvas.drawCircle(w * 0.39f, h * 0.36f, h * 0.07f, paint)
    }

    private fun drawPalm(canvas: Canvas, x: Float, baseY: Float, treeHeight: Float) {
        paint.color = Color.rgb(90, 60, 40)
        canvas.drawRect(x - 6f, baseY - treeHeight, x + 6f, baseY, paint)

        paint.color = Color.rgb(40, 90, 50)
        val leaf = Path()
        val top = baseY - treeHeight
        for (angle in listOf(-160f, -120f, -60f, -20f, 20f, 60f, 120f, 160f)) {
            val rad = Math.toRadians(angle.toDouble())
            val len = treeHeight * 0.45f
            val ex = x + (Math.cos(rad) * len).toFloat()
            val ey = top + (Math.sin(rad) * len).toFloat() + len * 0.3f
            leaf.reset()
            leaf.moveTo(x, top)
            leaf.lineTo(ex, ey)
            leaf.lineTo(x + 8f, top + 6f)
            leaf.close()
            canvas.drawPath(leaf, paint)
        }
    }
}
