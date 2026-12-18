package com.example.sokakhikayesi

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.view.View

/**
 * Hikâye sahnesinin görseli. Başkahramanın portresi (res/drawable-nodpi/protagonist.jpg)
 * varsa tam ekran çizilir ve her sahnenin atmosferi (art) portrenin üstüne renk tonu olarak
 * uygulanır. Portre yoksa sokak sahnesi (gökyüzü, palmiyeler, araba, karakter) çizilir.
 */
class SceneView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val dst = RectF()
    private var art = "dusk"

    private val portrait: Bitmap? by lazy {
        val resId = resources.getIdentifier("protagonist", "drawable", context.packageName)
        if (resId != 0) BitmapFactory.decodeResource(resources, resId) else null
    }

    fun setArt(value: String) {
        if (value != art) {
            art = value
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        val bmp = portrait
        if (bmp != null) {
            drawPortrait(canvas, bmp, w, h)
            drawTint(canvas, w, h)
        } else {
            drawFallbackScene(canvas, w, h)
        }
    }

    private fun drawPortrait(canvas: Canvas, bmp: Bitmap, w: Float, h: Float) {
        // Ekranı dolduracak şekilde ölçekle (center-crop); kırpmayı biraz üstten yap ki yüz görünsün.
        val scale = maxOf(w / bmp.width, h / bmp.height)
        val dw = bmp.width * scale
        val dh = bmp.height * scale
        val dx = (w - dw) / 2f
        val dy = (h - dh) * 0.2f
        dst.set(dx, dy, dx + dw, dy + dh)
        canvas.drawBitmap(bmp, null, dst, bitmapPaint)
    }

    private fun drawTint(canvas: Canvas, w: Float, h: Float) {
        paint.shader = null
        paint.color = when (art) {
            "night" -> Color.argb(140, 8, 10, 28)
            "chase" -> Color.argb(110, 200, 30, 30)
            "cafe" -> Color.argb(60, 250, 170, 110)
            "car" -> Color.argb(90, 0, 0, 0)
            else -> Color.argb(35, 245, 158, 91)
        }
        canvas.drawRect(0f, 0f, w, h, paint)

        // Kovalamacada sirenler
        if (art == "chase") {
            paint.color = Color.rgb(255, 40, 40)
            canvas.drawRect(0f, 0f, w * 0.5f, h * 0.06f, paint)
            paint.color = Color.rgb(60, 120, 255)
            canvas.drawRect(w * 0.5f, 0f, w, h * 0.06f, paint)
        }
    }

    private fun drawFallbackScene(canvas: Canvas, w: Float, h: Float) {
        val (skyTop, skyBottom) = when (art) {
            "night" -> Color.rgb(8, 10, 28) to Color.rgb(60, 60, 100)
            "chase" -> Color.rgb(70, 10, 20) to Color.rgb(230, 90, 40)
            "cafe" -> Color.rgb(30, 40, 70) to Color.rgb(250, 170, 110)
            else -> Color.rgb(27, 42, 74) to Color.rgb(245, 158, 91)
        }

        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.65f,
            intArrayOf(skyTop, skyBottom),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        if (art == "night") {
            paint.color = Color.WHITE
            for (i in 0 until 12) {
                canvas.drawCircle(w * ((i * 37) % 100) / 100f, h * ((i * 23) % 35) / 100f, 2.5f, paint)
            }
        }

        paint.color = if (art == "night") Color.rgb(230, 230, 255) else Color.rgb(255, 214, 140)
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

        // Araba
        paint.color = Color.rgb(20, 20, 28)
        canvas.drawRoundRect(w * 0.55f, h * 0.7f, w * 0.92f, h * 0.8f, 20f, 20f, paint)
        paint.color = Color.rgb(255, 80, 60)
        canvas.drawRect(w * 0.6f, h * 0.72f, w * 0.64f, h * 0.75f, paint)
        paint.color = Color.BLACK
        canvas.drawCircle(w * 0.63f, h * 0.8f, h * 0.03f, paint)
        canvas.drawCircle(w * 0.84f, h * 0.8f, h * 0.03f, paint)

        // Karakter
        paint.color = Color.rgb(40, 45, 60)
        canvas.drawRoundRect(w * 0.3f, h * 0.42f, w * 0.48f, h * 0.8f, 30f, 30f, paint)
        paint.color = Color.rgb(230, 190, 150)
        canvas.drawCircle(w * 0.39f, h * 0.36f, h * 0.07f, paint)

        // Kovalamacada sirenler
        if (art == "chase") {
            paint.color = Color.rgb(255, 40, 40)
            canvas.drawRect(w * 0.08f, h * 0.12f, w * 0.3f, h * 0.18f, paint)
            paint.color = Color.rgb(60, 120, 255)
            canvas.drawRect(w * 0.7f, h * 0.12f, w * 0.92f, h * 0.18f, paint)
        }
    }

    private fun drawPalm(canvas: Canvas, x: Float, baseY: Float, palmH: Float) {
        paint.color = Color.rgb(90, 60, 40)
        canvas.drawRect(x - 6f, baseY - palmH, x + 6f, baseY, paint)

        paint.color = Color.rgb(40, 90, 50)
        val leaf = Path()
        val top = baseY - palmH
        for (angle in listOf(-160f, -120f, -60f, -20f, 20f, 60f, 120f, 160f)) {
            val rad = Math.toRadians(angle.toDouble())
            val len = palmH * 0.45f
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
