package com.example.sokakhikayesi

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Serbest dolaşım ekranı. Sol altta joystick ile karakteri hareket ettirirsin;
 * bir inceleme noktasına yaklaşınca sağ altta "İNCELE" butonu çıkar.
 */
class GameView(context: Context) : View(context) {

    /** İncele butonuna basılınca sahne kimliği ile çağrılır. */
    var onInteract: ((String) -> Unit)? = null

    private val density = context.resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 16f * density
        isFakeBoldText = true
        setShadowLayer(6f, 0f, 2f, Color.BLACK)
    }
    private val buttonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(20, 20, 28)
        textAlign = Paint.Align.CENTER
        textSize = 14f * density
        isFakeBoldText = true
    }
    private val rect = RectF()

    // Oyuncu konumu (tile koordinatı)
    private var px = World.START_X
    private var py = World.START_Y

    // Joystick durumu
    private var joyPointer = -1
    private var joyX = 0f // -1..1
    private var joyY = 0f // -1..1

    private var nearby: Hotspot? = null
    private var time = 0f
    private var lastNanos = 0L

    private val speed = 3.2f // tile / saniye

    /** Harita tekrar görünür olduğunda eski dokunma durumunu temizler. */
    fun resetInput() {
        joyPointer = -1
        joyX = 0f
        joyY = 0f
    }

    // Ekran geometrisi
    private fun tileSize() = width / 8f
    private fun joyCenterX() = width * 0.18f
    private fun joyCenterY() = height * 0.82f
    private fun joyRadius() = width * 0.13f
    private fun buttonX() = width * 0.82f
    private fun buttonY() = height * 0.82f
    private fun buttonRadius() = width * 0.11f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.nanoTime()
        val dt = if (lastNanos == 0L) 0f else min((now - lastNanos) / 1_000_000_000f, 0.05f)
        lastNanos = now
        time += dt

        update(dt)
        drawWorld(canvas)
        drawHud(canvas)
        postInvalidateOnAnimation()
    }

    private fun update(dt: Float) {
        if (joyX != 0f || joyY != 0f) {
            moveBy(joyX * speed * dt, joyY * speed * dt)
        }
        nearby = World.hotspots
            .filter { dist(it.x, it.y, px, py) < 1.3f }
            .minByOrNull { dist(it.x, it.y, px, py) }
    }

    private fun moveBy(dx: Float, dy: Float) {
        if (!collides(px + dx, py)) px += dx
        if (!collides(px, py + dy)) py += dy
    }

    private fun collides(x: Float, y: Float): Boolean {
        val r = 0.3f
        return World.isSolid(x - r, y - r) ||
                World.isSolid(x + r, y - r) ||
                World.isSolid(x - r, y + r) ||
                World.isSolid(x + r, y + r)
    }

    private fun dist(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = ax - bx
        val dy = ay - by
        return sqrt(dx * dx + dy * dy)
    }

    private fun drawWorld(canvas: Canvas) {
        val t = tileSize()
        val camX = px * t - width / 2f
        val camY = py * t - height / 2f

        canvas.drawColor(Color.rgb(20, 22, 34))
        canvas.save()
        canvas.translate(-camX, -camY)

        for (y in 0 until World.height) {
            for (x in 0 until World.width) {
                drawTile(canvas, World.tileAt(x, y), x, y, t)
            }
        }
        for (h in World.hotspots) drawHotspot(canvas, h, t)
        drawPlayer(canvas, t)

        canvas.restore()

        // Gece karartması
        paint.color = Color.argb(70, 10, 12, 30)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun drawTile(c: Canvas, tile: Char, x: Int, y: Int, s: Float) {
        val l = x * s
        val tp = y * s
        when (tile) {
            'B' -> {
                paint.color = Color.rgb(48, 44, 66)
                c.drawRect(l, tp, l + s, tp + s, paint)
                paint.color = Color.rgb(255, 214, 140)
                if ((x + y) % 3 != 0) {
                    c.drawRect(l + s * 0.18f, tp + s * 0.18f, l + s * 0.42f, tp + s * 0.42f, paint)
                    c.drawRect(l + s * 0.58f, tp + s * 0.58f, l + s * 0.82f, tp + s * 0.82f, paint)
                }
            }
            'R' -> {
                paint.color = Color.rgb(58, 60, 68)
                c.drawRect(l, tp, l + s, tp + s, paint)
            }
            'S' -> {
                paint.color = Color.rgb(120, 118, 128)
                c.drawRect(l, tp, l + s, tp + s, paint)
            }
            'G' -> {
                paint.color = Color.rgb(40, 90, 50)
                c.drawRect(l, tp, l + s, tp + s, paint)
                paint.color = Color.rgb(90, 60, 40)
                c.drawRect(l + s * 0.46f, tp + s * 0.45f, l + s * 0.54f, tp + s * 0.85f, paint)
                paint.color = Color.rgb(30, 110, 60)
                c.drawCircle(l + s * 0.5f, tp + s * 0.38f, s * 0.28f, paint)
            }
        }
    }

    private fun drawHotspot(c: Canvas, h: Hotspot, s: Float) {
        val cx = h.x * s
        val cy = h.y * s
        val pulse = (sin(time * 4f) + 1f) * 0.5f // 0..1

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = s * 0.06f
        paint.color = Color.argb((120 + 120 * pulse).toInt(), 255, 214, 140)
        c.drawCircle(cx, cy, s * (0.35f + 0.08f * pulse), paint)
        paint.style = Paint.Style.FILL

        paint.color = when (h.scene) {
            "yola_cik" -> Color.rgb(20, 20, 28)
            "dolas" -> Color.rgb(245, 158, 91)
            else -> Color.WHITE
        }
        c.drawCircle(cx, cy, s * 0.22f, paint)

        c.drawText(h.label, cx, cy - s * 0.5f, labelPaint)
    }

    private fun drawPlayer(c: Canvas, s: Float) {
        val cx = px * s
        val cy = py * s
        val walking = joyX != 0f || joyY != 0f
        val bob = if (walking) sin(time * 14f) * s * 0.03f else 0f
        val step = if (walking) sin(time * 14f) * s * 0.05f else 0f

        paint.style = Paint.Style.FILL

        // Gölge
        paint.color = Color.argb(90, 0, 0, 0)
        c.drawOval(cx - s * 0.24f, cy + s * 0.36f, cx + s * 0.24f, cy + s * 0.44f, paint)

        // Pantolon (yürürken bacaklar sallanır)
        paint.color = Color.rgb(28, 28, 34)
        rect.set(cx - s * 0.15f, cy + s * 0.22f + step, cx - s * 0.02f, cy + s * 0.4f + step)
        c.drawRoundRect(rect, s * 0.03f, s * 0.03f, paint)
        rect.set(cx + s * 0.02f, cy + s * 0.22f - step, cx + s * 0.15f, cy + s * 0.4f - step)
        c.drawRoundRect(rect, s * 0.03f, s * 0.03f, paint)

        // Sırt çantası (sol arkada)
        paint.color = Color.rgb(30, 30, 38)
        rect.set(cx - s * 0.34f, cy - s * 0.06f + bob, cx - s * 0.12f, cy + s * 0.26f + bob)
        c.drawRoundRect(rect, s * 0.05f, s * 0.05f, paint)

        // Kabarık mont
        paint.color = Color.rgb(35, 40, 55)
        rect.set(cx - s * 0.26f, cy - s * 0.05f + bob, cx + s * 0.26f, cy + s * 0.3f + bob)
        c.drawRoundRect(rect, s * 0.12f, s * 0.12f, paint)

        // Mont dikişleri ve fermuar
        paint.color = Color.rgb(55, 62, 80)
        c.drawRect(cx - s * 0.24f, cy + s * 0.04f + bob, cx + s * 0.24f, cy + s * 0.06f + bob, paint)
        c.drawRect(cx - s * 0.24f, cy + s * 0.15f + bob, cx + s * 0.24f, cy + s * 0.17f + bob, paint)
        paint.color = Color.rgb(160, 160, 170)
        c.drawRect(cx - s * 0.01f, cy - s * 0.04f + bob, cx + s * 0.01f, cy + s * 0.3f + bob, paint)

        // Kapüşon
        val headY = cy - s * 0.15f + bob
        paint.color = Color.rgb(25, 28, 40)
        rect.set(cx - s * 0.17f, headY + s * 0.08f, cx + s * 0.17f, headY + s * 0.2f)
        c.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint)

        // Yüz ve kısa saç
        paint.color = Color.rgb(232, 192, 158)
        c.drawCircle(cx, headY, s * 0.13f, paint)
        paint.color = Color.rgb(40, 30, 26)
        rect.set(cx - s * 0.135f, headY - s * 0.135f, cx + s * 0.135f, headY + s * 0.135f)
        c.drawArc(rect, 180f, 180f, true, paint)

        // Yuvarlak gözlük
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = s * 0.014f
        paint.color = Color.rgb(200, 200, 210)
        c.drawCircle(cx - s * 0.05f, headY - s * 0.01f, s * 0.045f, paint)
        c.drawCircle(cx + s * 0.05f, headY - s * 0.01f, s * 0.045f, paint)
        c.drawLine(cx - s * 0.005f, headY - s * 0.01f, cx + s * 0.005f, headY - s * 0.01f, paint)
        paint.style = Paint.Style.FILL

        // Elinde telefon
        paint.color = Color.rgb(30, 40, 70)
        rect.set(cx + s * 0.2f, cy + s * 0.08f + bob, cx + s * 0.3f, cy + s * 0.2f + bob)
        c.drawRoundRect(rect, s * 0.02f, s * 0.02f, paint)
        paint.color = Color.rgb(120, 170, 255)
        rect.set(cx + s * 0.215f, cy + s * 0.095f + bob, cx + s * 0.285f, cy + s * 0.18f + bob)
        c.drawRect(rect, paint)
    }

    private fun drawHud(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()

        // Joystick
        val jx = joyCenterX()
        val jy = joyCenterY()
        val jr = joyRadius()
        paint.color = Color.argb(60, 255, 255, 255)
        c.drawCircle(jx, jy, jr, paint)
        paint.color = Color.argb(170, 255, 255, 255)
        c.drawCircle(jx + joyX * jr, jy + joyY * jr, jr * 0.42f, paint)

        // Yakındaki inceleme noktası
        val near = nearby
        if (near != null) {
            c.drawText(near.label, w / 2f, h * 0.08f, labelPaint)
            paint.color = Color.argb(220, 255, 214, 140)
            c.drawCircle(buttonX(), buttonY(), buttonRadius(), paint)
            c.drawText("İNCELE", buttonX(), buttonY() + buttonPaint.textSize * 0.35f, buttonPaint)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex
                val x = e.getX(i)
                val y = e.getY(i)
                val near = nearby
                if (near != null && dist(x, y, buttonX(), buttonY()) < buttonRadius()) {
                    resetInput()
                    onInteract?.invoke(near.scene)
                    return true
                }
                if (joyPointer == -1 && dist(x, y, joyCenterX(), joyCenterY()) < joyRadius() * 1.6f) {
                    joyPointer = e.getPointerId(i)
                    updateJoy(x, y)
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (joyPointer != -1) {
                    val idx = e.findPointerIndex(joyPointer)
                    if (idx != -1) updateJoy(e.getX(idx), e.getY(idx))
                }
                return true
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (e.getPointerId(e.actionIndex) == joyPointer) resetInput()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                resetInput()
                return true
            }
        }
        return super.onTouchEvent(e)
    }

    private fun updateJoy(tx: Float, ty: Float) {
        val r = joyRadius()
        var dx = tx - joyCenterX()
        var dy = ty - joyCenterY()
        val d = sqrt(dx * dx + dy * dy)
        if (d > r) {
            dx = dx / d * r
            dy = dy / d * r
        }
        joyX = dx / r
        joyY = dy / r
    }
}
