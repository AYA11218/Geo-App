package com.example.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.toArgb
import com.example.model.PlaceCategory
import kotlin.math.cos
import kotlin.math.sin

object MarkerDrawables {

    private val pinCache = mutableMapOf<String, Drawable>()

    fun getCategoryPin(
        context: Context,
        category: PlaceCategory,
        selected: Boolean = false
    ): Drawable {
        val key = "${category.name}_$selected"
        pinCache[key]?.let { return it }

        val density = context.resources.displayMetrics.density
        val widthPx = ((if (selected) 52f else 42f) * density).toInt()
        val heightPx = ((if (selected) 62f else 52f) * density).toInt()
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cx = widthPx / 2f
        val headRadius = if (selected) 19f * density else 15.5f * density
        val headCy = headRadius + 4f * density
        val tipY = heightPx - 3f * density

        // Ground shadow ellipse
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(if (selected) 80 else 60, 15, 25, 36)
        }
        canvas.drawOval(
            RectF(cx - 10f * density, tipY - 3.5f * density, cx + 10f * density, tipY + 2.5f * density),
            shadowPaint
        )

        // Outer teardrop pin path
        val pinPath = Path().apply {
            moveTo(cx, tipY)
            cubicTo(
                cx - headRadius * 0.45f,
                headCy + headRadius * 1.15f,
                cx - headRadius,
                headCy + headRadius * 0.65f,
                cx - headRadius,
                headCy
            )
            val oval = RectF(cx - headRadius, headCy - headRadius, cx + headRadius, headCy + headRadius)
            arcTo(oval, 180f, 180f, false)
            cubicTo(
                cx + headRadius,
                headCy + headRadius * 0.65f,
                cx + headRadius * 0.45f,
                headCy + headRadius * 1.15f,
                cx,
                tipY
            )
            close()
        }

        // White border frame for map contrast
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawPath(pinPath, borderPaint)

        // Inner colored teardrop
        val inset = 2.4f * density
        val innerRadius = headRadius - inset
        val innerTipY = tipY - inset * 1.6f
        val innerPath = Path().apply {
            moveTo(cx, innerTipY)
            cubicTo(
                cx - innerRadius * 0.44f,
                headCy + innerRadius * 1.1f,
                cx - innerRadius,
                headCy + innerRadius * 0.65f,
                cx - innerRadius,
                headCy
            )
            val oval = RectF(cx - innerRadius, headCy - innerRadius, cx + innerRadius, headCy + innerRadius)
            arcTo(oval, 180f, 180f, false)
            cubicTo(
                cx + innerRadius,
                headCy + innerRadius * 0.65f,
                cx + innerRadius * 0.44f,
                headCy + innerRadius * 1.1f,
                cx,
                innerTipY
            )
            close()
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = category.accentColor.toArgb()
            style = Paint.Style.FILL
        }
        canvas.drawPath(innerPath, fillPaint)

        // Draw crisp white category glyph inside head
        drawCategoryGlyph(canvas, category, cx, headCy, innerRadius * 0.52f)

        val drawable = BitmapDrawable(context.resources, bitmap)
        pinCache[key] = drawable
        return drawable
    }

    fun getPendingDropPin(context: Context): Drawable {
        val key = "PENDING_DROP"
        pinCache[key]?.let { return it }

        val density = context.resources.displayMetrics.density
        val size = (56f * density).toInt()
        val height = (68f * density).toInt()
        val bitmap = Bitmap.createBitmap(size, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cx = size / 2f
        val tipY = height - 8f * density

        // Target ripple ring at exact coordinate point
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 217, 93, 57)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, tipY, 12f * density, ringPaint)

        val ringStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(217, 93, 57)
            style = Paint.Style.STROKE
            strokeWidth = 2f * density
        }
        canvas.drawCircle(cx, tipY, 6f * density, ringStroke)

        // Pin stem
        val headRadius = 15f * density
        val headCy = headRadius + 4f * density
        val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(217, 93, 57)
            strokeWidth = 3f * density
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx, headCy + headRadius - 2f * density, cx, tipY, stemPaint)

        // White outer circle
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(cx, headCy, headRadius, whitePaint)

        // Coral inner circle
        val coralPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(217, 93, 57) }
        canvas.drawCircle(cx, headCy, headRadius - 2.6f * density, coralPaint)

        // Plus glyph in center
        val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 2.6f * density
            strokeCap = Paint.Cap.ROUND
        }
        val arm = 6f * density
        canvas.drawLine(cx - arm, headCy, cx + arm, headCy, plusPaint)
        canvas.drawLine(cx, headCy - arm, cx, headCy + arm, plusPaint)

        val drawable = BitmapDrawable(context.resources, bitmap)
        pinCache[key] = drawable
        return drawable
    }

    fun getUserGpsMarker(context: Context): Drawable {
        val key = "USER_GPS"
        pinCache[key]?.let { return it }

        val density = context.resources.displayMetrics.density
        val size = (54f * density).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val c = size / 2f

        // Soft outer halo
        val outerHalo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(48, 12, 103, 160)
        }
        canvas.drawCircle(c, c, 24f * density, outerHalo)

        // Crisp mid halo ring
        val midRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 12, 103, 160)
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * density
        }
        canvas.drawCircle(c, c, 15.5f * density, midRing)

        // Subtle drop shadow behind dot
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 6, 30, 50)
        }
        canvas.drawCircle(c, c + 1.2f * density, 10.5f * density, shadow)

        // Crisp white ring
        val whiteRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        canvas.drawCircle(c, c, 10.5f * density, whiteRing)

        // Deep compass azure core
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(12, 103, 160)
        }
        canvas.drawCircle(c, c, 7.6f * density, core)

        // Tiny bright specular highlight for instrument feel
        val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 210, 238, 255)
        }
        canvas.drawCircle(c - 2.2f * density, c - 2.2f * density, 2.0f * density, highlight)

        val drawable = BitmapDrawable(context.resources, bitmap)
        pinCache[key] = drawable
        return drawable
    }

    private fun drawCategoryGlyph(
        canvas: Canvas,
        category: PlaceCategory,
        cx: Float,
        cy: Float,
        r: Float
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            strokeWidth = r * 0.28f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        when (category) {
            PlaceCategory.RIDE_GUIDE -> {
                // Taxi / ride silhouette with roof light
                canvas.drawRoundRect(
                    RectF(cx - r * 0.34f, cy - r * 0.88f, cx + r * 0.34f, cy - r * 0.56f),
                    r * 0.14f,
                    r * 0.14f,
                    paint
                )
                val body = Path().apply {
                    moveTo(cx - r * 0.55f, cy - r * 0.48f)
                    lineTo(cx + r * 0.55f, cy - r * 0.48f)
                    lineTo(cx + r * 0.78f, cy + r * 0.02f)
                    lineTo(cx + r * 0.78f, cy + r * 0.56f)
                    lineTo(cx - r * 0.78f, cy + r * 0.56f)
                    lineTo(cx - r * 0.78f, cy + r * 0.02f)
                    close()
                }
                canvas.drawPath(body, paint)
                paint.style = Paint.Style.FILL
                canvas.drawRect(
                    RectF(cx - r * 0.62f, cy + r * 0.56f, cx - r * 0.32f, cy + r * 0.84f),
                    paint
                )
                canvas.drawRect(
                    RectF(cx + r * 0.32f, cy + r * 0.56f, cx + r * 0.62f, cy + r * 0.84f),
                    paint
                )
            }
            PlaceCategory.GAS_STATION -> {
                // Fuel pump silhouette
                canvas.drawRoundRect(
                    RectF(cx - r * 0.62f, cy - r * 0.82f, cx + r * 0.28f, cy + r * 0.76f),
                    r * 0.18f,
                    r * 0.18f,
                    paint
                )
                paint.style = Paint.Style.STROKE
                canvas.drawLine(cx - r * 0.78f, cy + r * 0.78f, cx + r * 0.46f, cy + r * 0.78f, paint)
                // Hose
                val hose = Path().apply {
                    moveTo(cx + r * 0.28f, cy - r * 0.28f)
                    lineTo(cx + r * 0.68f, cy - r * 0.12f)
                    lineTo(cx + r * 0.68f, cy + r * 0.42f)
                    lineTo(cx + r * 0.48f, cy + r * 0.42f)
                    lineTo(cx + r * 0.48f, cy + r * 0.02f)
                }
                canvas.drawPath(hose, paint)
                // Clear screen cutout inside pump using subtle dark-tint stroke
                paint.color = category.accentColor.toArgb()
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(
                    RectF(cx - r * 0.44f, cy - r * 0.62f, cx + r * 0.1f, cy - r * 0.16f),
                    r * 0.08f,
                    r * 0.08f,
                    paint
                )
            }
            PlaceCategory.CAR_PARKING -> {
                // Crisp bold geometric "P"
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = r * 0.36f
                canvas.drawLine(cx - r * 0.38f, cy - r * 0.72f, cx - r * 0.38f, cy + r * 0.78f, paint)
                canvas.drawLine(cx - r * 0.38f, cy - r * 0.72f, cx + r * 0.14f, cy - r * 0.72f, paint)
                canvas.drawLine(cx - r * 0.38f, cy + r * 0.04f, cx + r * 0.14f, cy + r * 0.04f, paint)
                val bowl = RectF(cx - r * 0.28f, cy - r * 0.72f, cx + r * 0.56f, cy + r * 0.04f)
                canvas.drawArc(bowl, -90f, 180f, false, paint)
            }
            PlaceCategory.DELIVERY -> {
                // Isometric-inspired parcel box
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = r * 0.24f
                val boxRect = RectF(cx - r * 0.72f, cy - r * 0.48f, cx + r * 0.72f, cy + r * 0.78f)
                canvas.drawRoundRect(boxRect, r * 0.14f, r * 0.14f, paint)
                canvas.drawLine(cx - r * 0.72f, cy - r * 0.08f, cx + r * 0.72f, cy - r * 0.08f, paint)
                canvas.drawLine(cx, cy - r * 0.48f, cx, cy - r * 0.08f, paint)
                // Tape / flap accent at top
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(
                    RectF(cx - r * 0.22f, cy - r * 0.76f, cx + r * 0.22f, cy - r * 0.48f),
                    r * 0.1f,
                    r * 0.1f,
                    paint
                )
            }
            PlaceCategory.FAVORITE -> {
                val star = Path()
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 1.05f else r * 0.45f
                    val angle = Math.toRadians((i * 36 - 90).toDouble())
                    val x = cx + (cos(angle) * rad).toFloat()
                    val y = cy + (sin(angle) * rad).toFloat()
                    if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                canvas.drawPath(star, paint)
            }
            PlaceCategory.NATURE -> {
                val tree = Path().apply {
                    moveTo(cx, cy - r * 1.05f)
                    lineTo(cx + r * 0.78f, cy + r * 0.28f)
                    lineTo(cx - r * 0.78f, cy + r * 0.28f)
                    close()
                }
                canvas.drawPath(tree, paint)
                paint.style = Paint.Style.STROKE
                canvas.drawLine(cx, cy + r * 0.28f, cx, cy + r * 0.9f, paint)
            }
            PlaceCategory.FOOD -> {
                paint.style = Paint.Style.STROKE
                // Fork left
                val fx = cx - r * 0.36f
                canvas.drawLine(fx, cy - r * 0.85f, fx, cy + r * 0.85f, paint)
                canvas.drawLine(fx - r * 0.26f, cy - r * 0.85f, fx - r * 0.26f, cy - r * 0.15f, paint)
                canvas.drawLine(fx + r * 0.26f, cy - r * 0.85f, fx + r * 0.26f, cy - r * 0.15f, paint)
                canvas.drawLine(fx - r * 0.26f, cy - r * 0.15f, fx + r * 0.26f, cy - r * 0.15f, paint)
                // Knife right
                val kx = cx + r * 0.42f
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(
                    RectF(kx - r * 0.18f, cy - r * 0.85f, kx + r * 0.22f, cy + r * 0.1f),
                    r * 0.2f,
                    r * 0.2f,
                    paint
                )
                paint.style = Paint.Style.STROKE
                canvas.drawLine(kx, cy, kx, cy + r * 0.85f, paint)
            }
            PlaceCategory.SHOPPING -> {
                paint.style = Paint.Style.STROKE
                canvas.drawRoundRect(
                    RectF(cx - r * 0.72f, cy - r * 0.3f, cx + r * 0.72f, cy + r * 0.82f),
                    r * 0.18f,
                    r * 0.18f,
                    paint
                )
                val handle = RectF(cx - r * 0.4f, cy - r * 0.82f, cx + r * 0.4f, cy - r * 0.1f)
                canvas.drawArc(handle, 180f, 180f, false, paint)
            }
            PlaceCategory.TRANSIT -> {
                paint.style = Paint.Style.STROKE
                canvas.drawRoundRect(
                    RectF(cx - r * 0.65f, cy - r * 0.78f, cx + r * 0.65f, cy + r * 0.52f),
                    r * 0.28f,
                    r * 0.28f,
                    paint
                )
                canvas.drawLine(cx - r * 0.58f, cy + r * 0.02f, cx + r * 0.58f, cy + r * 0.02f, paint)
                canvas.drawLine(cx - r * 0.45f, cy + r * 0.55f, cx - r * 0.68f, cy + r * 0.9f, paint)
                canvas.drawLine(cx + r * 0.45f, cy + r * 0.55f, cx + r * 0.68f, cy + r * 0.9f, paint)
            }
            PlaceCategory.LANDMARK -> {
                val roof = Path().apply {
                    moveTo(cx, cy - r * 0.92f)
                    lineTo(cx + r * 0.88f, cy - r * 0.28f)
                    lineTo(cx - r * 0.88f, cy - r * 0.28f)
                    close()
                }
                canvas.drawPath(roof, paint)
                paint.style = Paint.Style.STROKE
                canvas.drawLine(cx - r * 0.52f, cy - r * 0.15f, cx - r * 0.52f, cy + r * 0.58f, paint)
                canvas.drawLine(cx, cy - r * 0.15f, cx, cy + r * 0.58f, paint)
                canvas.drawLine(cx + r * 0.52f, cy - r * 0.15f, cx + r * 0.52f, cy + r * 0.58f, paint)
                canvas.drawLine(cx - r * 0.86f, cy + r * 0.72f, cx + r * 0.86f, cy + r * 0.72f, paint)
            }
        }
    }
}
