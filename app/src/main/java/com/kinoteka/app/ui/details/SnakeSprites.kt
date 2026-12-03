package com.kinoteka.app.ui.details

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.hypot

/**
 * Нарисованная змейка (картинки из ChatGPT): хвост + повторяющееся тело + голова.
 * Хвост и тело заранее склеены в одну длинную ленту, лента натягивается на волнистую линию
 * оценки (drawBitmapMesh), голова ставится на конец по направлению шеи.
 */
class SnakeSprite private constructor(
    /** Хвост и несколько кусков тела, склеенные в прямую ленту (кончается ровно на границе куска). */
    val strip: Bitmap,
    /** Лента только из тела: ей продолжаем змейку сколько нужно (куски тела зациклены без шва). */
    val bodyStrip: Bitmap,
    /** Середина толщины тела в лентах, px от верха. */
    val stripJoint: Float,
    val head: Bitmap,
    val headJoint: Float,
    val tailLength: Float,
) {
    companion object {
        private val cache = HashMap<Int, SnakeSprite>()

        /** Сколько кусков тела в каждой ленте. */
        private const val TILES = 4

        /** Картинки стадии [stage] (1–5) или ближайшей младшей, если для неё ещё нет картинок. */
        fun forStage(res: Resources, stage: Int): SnakeSprite? {
            val index = (stage.coerceIn(1, snakeSpriteSets.size) - 1 downTo 0).firstOrNull { snakeSpriteSets[it] != null } ?: return null
            return cache.getOrPut(index) { load(res, snakeSpriteSets[index]!!) }
        }

        private fun load(res: Resources, set: SnakeSpriteSet): SnakeSprite {
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val tail = BitmapFactory.decodeResource(res, set.tail, opts)
            val body = BitmapFactory.decodeResource(res, set.body, opts)
            val head = BitmapFactory.decodeResource(res, set.head, opts)
            val top = maxOf(set.tailJoint, set.bodyJoint)
            val bottom = maxOf(tail.height - set.tailJoint, body.height - set.bodyJoint)
            val height = ceil(top + bottom).toInt()
            val paint = Paint(Paint.FILTER_BITMAP_FLAG)
            // Лента с хвостом: тело от стыка с хвостом; хвост сверху, его правый край плавно гаснет на теле.
            val start = (tail.width - SNAKE_SPRITE_FADE).toInt()
            val strip = Bitmap.createBitmap(start + body.width * TILES, height, Bitmap.Config.ARGB_8888)
            AndroidCanvas(strip).apply {
                for (i in 0 until TILES) drawBitmap(body, (start + body.width * i).toFloat(), top - set.bodyJoint, paint)
                drawBitmap(tail, 0f, top - set.tailJoint, paint)
            }
            val bodyStrip = Bitmap.createBitmap(body.width * TILES, height, Bitmap.Config.ARGB_8888)
            AndroidCanvas(bodyStrip).apply {
                for (i in 0 until TILES) drawBitmap(body, (body.width * i).toFloat(), top - set.bodyJoint, paint)
            }
            val tailLength = tail.width.toFloat()
            tail.recycle()
            body.recycle()
            return SnakeSprite(strip, bodyStrip, top, head, set.headJoint, tailLength)
        }
    }
}

/**
 * Натягивает прямую ленту [bitmap] на линию начиная с длины [from]. [squeeze] сжимает по длине.
 * Столбцы сетки каждые ~6 px картинки; всё, что дальше [end], сжимается в точку (не рисуется).
 */
private fun DrawScope.drawStrip(bitmap: Bitmap, joint: Float, line: ArcPath, from: Float, s: Float, squeeze: Float, end: Float, paint: Paint) {
    val meshW = (bitmap.width / 6).coerceAtLeast(2)
    val verts = FloatArray((meshW + 1) * 2 * 2)
    val topOff = -joint * s
    val botOff = (bitmap.height - joint) * s
    for (j in 0..meshW) {
        val u = (from + bitmap.width.toFloat() * j / meshW * s * squeeze).coerceAtMost(end)
        val (p, d) = line.at(u)
        val nx = -d.y
        val ny = d.x
        verts[j * 2] = p.x + nx * topOff
        verts[j * 2 + 1] = p.y + ny * topOff
        val k = (meshW + 1 + j) * 2
        verts[k] = p.x + nx * botOff
        verts[k + 1] = p.y + ny * botOff
    }
    drawContext.canvas.nativeCanvas.drawBitmapMesh(bitmap, meshW, 1, verts, 0, null, 0, paint)
}

/** Линия змейки с длиной дуги: точка и направление на расстоянии u от кончика хвоста. */
private class ArcPath(private val pts: List<Offset>) {
    private val arc = FloatArray(pts.size).also { a ->
        for (i in 1 until pts.size) a[i] = a[i - 1] + hypot(pts[i].x - pts[i - 1].x, pts[i].y - pts[i - 1].y)
    }
    val length get() = arc.last()

    /** Точка и единичное направление (dx, dy). */
    fun at(u: Float): Pair<Offset, Offset> {
        if (pts.size < 2) return pts.first() to Offset(1f, 0f)
        var i = 1
        while (i < arc.size - 1 && arc[i] < u) i++
        val seg = (arc[i] - arc[i - 1]).coerceAtLeast(1e-3f)
        val f = ((u - arc[i - 1]) / seg).coerceIn(0f, 1f)
        val a = pts[i - 1]
        val b = pts[i]
        val d = Offset((b.x - a.x) / seg, (b.y - a.y) / seg)
        return Offset(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f) to d
    }
}

/**
 * Оценка 1: линия почти нулевой длины, и от змейки осталась бы одна голова с обрезанной шеей.
 * Удлиняем линию до [minLength]: влево, пока есть место, остальное — вправо.
 */
private fun withRoomForTail(path: List<Offset>, minLength: Float): List<Offset> {
    val first = path.first()
    val last = path.last()
    val missing = minLength - ArcPath(path).length
    if (missing <= 0f) return path
    val left = missing.coerceAtMost(first.x.coerceAtLeast(0f))
    return listOf(first.copy(x = first.x - left)) + path + last.copy(x = last.x + missing - left)
}

/**
 * Рисует нарисованную змейку вдоль [path] (от кончика хвоста до места головы).
 * [thickness] — толщина тела на экране. Возвращает середину головы (для шляпы).
 */
fun DrawScope.drawSpriteSnake(sprite: SnakeSprite, path: List<Offset>, thickness: Float): Offset {
    val s = thickness / SNAKE_SPRITE_THICKNESS
    val headLen = sprite.head.width * s
    val line = ArcPath(withRoomForTail(path, headLen * 0.45f + thickness * 1.3f))
    // Середина головы — на конце линии (как у прежней нарисованной кодом головы).
    val joint = (line.length - headLen * 0.45f).coerceAtLeast(0f)
    val bodyEnd = joint + SNAKE_SPRITE_FADE * s
    // Очень короткая змейка: сжимаем хвост по длине, чтобы он поместился.
    val minLen = sprite.tailLength * s * 1.15f
    val squeeze = if (bodyEnd < minLen) (bodyEnd / minLen).coerceAtLeast(0.05f) else 1f

    val canvas = drawContext.canvas.nativeCanvas
    val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)

    // Лента с хвостом, потом лента тела — сколько раз нужно до головы.
    var from = 0f
    var bitmap = sprite.strip
    while (from < bodyEnd) {
        val k = if (bitmap === sprite.strip) squeeze else 1f
        drawStrip(bitmap, sprite.stripJoint, line, from, s, k, bodyEnd, paint)
        from += bitmap.width * s * k
        bitmap = sprite.bodyStrip
    }

    // Голова: жёсткая, повёрнута по направлению шеи.
    val (p, d) = line.at(joint)
    val angle = Math.toDegrees(atan2(d.y, d.x).toDouble()).toFloat()
    canvas.save()
    canvas.translate(p.x, p.y)
    canvas.rotate(angle)
    canvas.drawBitmap(
        sprite.head,
        null,
        RectF(0f, -sprite.headJoint * s, sprite.head.width * s, (sprite.head.height - sprite.headJoint) * s),
        paint,
    )
    canvas.restore()
    // Середина головы (для шляпы): чуть выше стыка, ближе к макушке.
    val hx = sprite.head.width * s * 0.6f
    val hy = -(sprite.headJoint - sprite.head.height * 0.3f) * s
    return Offset(p.x + d.x * hx - d.y * hy, p.y + d.y * hx + d.x * hy)
}
