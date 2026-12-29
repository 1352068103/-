package com.example.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.CarrotAuraStyle
import com.example.game.CarrotDressStyle
import com.example.game.CarrotHatStyle
import com.example.game.CarrotOutfit
import kotlin.math.cos
import kotlin.math.sin

// Preallocated reusable Paint for prop emoji rendering (zero per-frame allocations)
private val outfitPropPaint = Paint().apply {
    isAntiAlias = true
    textAlign = Paint.Align.CENTER
}

/**
 * Draws an enlarged, adorable, glossy Carrot Fantasy 4 hero dressed in the given [outfit].
 * [scalePx] represents the visual height diameter (e.g. tilePx * 1.72f on battlefield).
 */
internal fun DrawScope.drawDressedCarrot(
    cx: Float,
    cy: Float,
    scalePx: Float,
    outfit: CarrotOutfit,
    tick: Long,
    showShadow: Boolean = true,
    showPropBadge: Boolean = true
) {
    val bob = sin(tick * 0.09).toFloat() * scalePx * 0.028f
    val breathe = 1f + sin(tick * 0.09).toFloat() * 0.032f
    val s = scalePx * 0.50f // half-size working radius
    val primary = Color(outfit.primaryHex)
    val secondary = Color(outfit.secondaryHex)
    val accent = Color(outfit.accentHex)

    // Dazzling Aura / Sparkle layer behind the carrot hero (Miracle Nikki style!)
    drawCarrotAuraLayer(
        cx = cx,
        cy = cy + bob,
        s = s,
        primary = primary,
        secondary = secondary,
        accent = accent,
        auraStyle = outfit.auraStyle,
        hasSparkle = outfit.hasSparkle,
        tick = tick
    )

    if (showShadow) {
        drawOval(
            color = SoftShadow,
            topLeft = Offset(cx - s * 0.58f, cy + s * 0.62f),
            size = Size(s * 1.16f, s * 0.30f)
        )
    }

    // 1. Lush leafy carrot sprout on top (slightly hidden behind tall hats)
    val leafBase = Offset(cx, cy - s * 0.50f + bob)
    listOf(-28f to 0.36f, 0f to 0.44f, 28f to 0.36f).forEach { (deg, len) ->
        rotate(deg, leafBase) {
            drawEmojiOval(
                cx = leafBase.x,
                cy = leafBase.y - s * len * 0.68f,
                rx = s * 0.16f,
                ry = s * len * 0.72f,
                baseColor = Color(0xFF32C25B),
                lightColor = Color(0xFFA8F588),
                rimTint = Color(0xFF1F7D3A)
            )
        }
    }

    // 2. Plump glossy Carrot Hero body
    val bodyCy = cy + s * 0.06f + bob
    val bodyRx = s * 0.56f * breathe
    val bodyRy = s * 0.62f / breathe
    drawEmojiOval(
        cx = cx,
        cy = bodyCy,
        rx = bodyRx,
        ry = bodyRy,
        baseColor = Color(0xFFFF881C),
        lightColor = Color(0xFFFFDC73),
        rimTint = Color(0xFF7A3000)
    )

    // 3. Cute Dress / Costume Body Layer (lower torso!)
    if (outfit.dressStyle != CarrotDressStyle.CLASSIC) {
        drawCarrotDressLayer(
            cx = cx,
            cy = bodyCy,
            rx = bodyRx,
            ry = bodyRy,
            style = outfit.dressStyle,
            primary = primary,
            secondary = secondary,
            accent = accent
        )
    }

    // 4. Sweet expressive Carrot eyes + rosy cheeks + smile
    drawEmojiFace(cx, bodyCy - bodyRy * 0.22f, s * 1.48f, EmojiMood.SPARKLE_HAPPY, tick)

    // 5. Adorable Outfit Hat / Headwear Layer
    drawCarrotHatLayer(
        cx = cx,
        topY = bodyCy - bodyRy * 0.90f,
        r = s,
        style = outfit.hatStyle,
        primary = primary,
        secondary = secondary,
        accent = accent
    )

    // 6. Crisp miniature prop emblem badge on the right side
    if (showPropBadge && outfit.id != "classic") {
        val bx = cx + s * 0.72f
        val by = bodyCy + s * 0.26f
        val br = s * 0.28f
        drawCircle(color = Color(0xF8FFFDF5), radius = br, center = Offset(bx, by))
        drawCircle(color = Color(0xFF5E341A), radius = br, center = Offset(bx, by), style = Stroke(width = (s * 0.05f).coerceAtLeast(1.6f)))
        outfitPropPaint.textSize = br * 1.25f
        drawContext.canvas.nativeCanvas.drawText(outfit.propEmoji, bx, by + br * 0.44f, outfitPropPaint)
    }
}

private fun DrawScope.drawCarrotDressLayer(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    style: CarrotDressStyle,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val top = cy + ry * 0.05f
    val outlineW = (rx * 0.085f).coerceAtLeast(1.6f)
    val skirtPath = Path().apply {
        moveTo(cx - rx * 0.90f, top)
        quadraticTo(cx, top - ry * 0.06f, cx + rx * 0.90f, top)
        lineTo(cx + rx * 1.06f, cy + ry * 0.78f)
        quadraticTo(cx, cy + ry * 1.12f, cx - rx * 1.06f, cy + ry * 0.78f)
        close()
    }
    drawPath(skirtPath, color = primary)
    drawPath(skirtPath, color = Color(0xFF4E2A15), style = Stroke(width = outlineW))

    when (style) {
        CarrotDressStyle.MAID_APRON -> {
            // Crisp white frilly maid apron + cute chest bow!
            val apron = Path().apply {
                moveTo(cx - rx * 0.46f, top + ry * 0.04f)
                lineTo(cx + rx * 0.46f, top + ry * 0.04f)
                lineTo(cx + rx * 0.58f, cy + ry * 0.86f)
                quadraticTo(cx, cy + ry * 1.00f, cx - rx * 0.58f, cy + ry * 0.86f)
                close()
            }
            drawPath(apron, color = secondary)
            drawPath(apron, color = Color(0xFF4E2A15), style = Stroke(width = outlineW * 0.8f))
            drawBowAccent(cx, top + ry * 0.04f, rx * 0.28f, accent)
        }
        CarrotDressStyle.SWIMSUIT -> {
            // Bright wavy bikini / swim stripes + summer waistband!
            drawRoundRect(
                color = secondary,
                topLeft = Offset(cx - rx * 0.92f, top + ry * 0.22f),
                size = Size(rx * 1.84f, ry * 0.22f),
                cornerRadius = CornerRadius(ry * 0.10f, ry * 0.10f)
            )
            drawBowAccent(cx, top + ry * 0.30f, rx * 0.20f, accent)
        }
        CarrotDressStyle.TRENCH_COAT -> {
            // Classic detective double-breasted lapels + belt + gold buttons
            drawLine(secondary, Offset(cx, top), Offset(cx, cy + ry * 0.90f), strokeWidth = outlineW * 1.3f, cap = StrokeCap.Round)
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - rx * 0.96f, top + ry * 0.28f),
                size = Size(rx * 1.92f, ry * 0.18f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(secondary, radius = rx * 0.09f, center = Offset(cx - rx * 0.30f, top + ry * 0.16f))
            drawCircle(secondary, radius = rx * 0.09f, center = Offset(cx + rx * 0.30f, top + ry * 0.16f))
            drawCircle(secondary, radius = rx * 0.09f, center = Offset(cx - rx * 0.32f, top + ry * 0.62f))
            drawCircle(secondary, radius = rx * 0.09f, center = Offset(cx + rx * 0.32f, top + ry * 0.62f))
        }
        CarrotDressStyle.HANFU -> {
            // Diagonal cross collar + flowing sash ribbon
            drawLine(secondary, Offset(cx - rx * 0.65f, top), Offset(cx + rx * 0.35f, top + ry * 0.44f), strokeWidth = rx * 0.18f, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx + rx * 0.65f, top), Offset(cx - rx * 0.15f, top + ry * 0.36f), strokeWidth = rx * 0.14f, cap = StrokeCap.Round)
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - rx * 0.94f, top + ry * 0.30f),
                size = Size(rx * 1.88f, ry * 0.16f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
        CarrotDressStyle.BALLGOWN -> {
            // Fluffy layered princess trim + gem centerpiece
            for (i in -2..2) {
                drawCircle(secondary, radius = rx * 0.22f, center = Offset(cx + i * rx * 0.38f, cy + ry * 0.78f))
            }
            drawCircle(accent, radius = rx * 0.16f, center = Offset(cx, top + ry * 0.18f))
        }
        else -> {
            // Clean collar + waistband + accent star/badge
            drawRoundRect(
                color = secondary,
                topLeft = Offset(cx - rx * 0.92f, top + ry * 0.26f),
                size = Size(rx * 1.84f, ry * 0.17f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(accent, radius = rx * 0.16f, center = Offset(cx, top + ry * 0.34f))
            drawCircle(Color(0xFFFFFFFF), radius = rx * 0.06f, center = Offset(cx - rx * 0.04f, top + ry * 0.30f))
        }
    }
}

private fun DrawScope.drawCarrotHatLayer(
    cx: Float,
    topY: Float,
    r: Float,
    style: CarrotHatStyle,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val outline = Color(0xFF4E2A15)
    val sw = (r * 0.065f).coerceAtLeast(1.5f)
    when (style) {
        CarrotHatStyle.NONE -> Unit
        CarrotHatStyle.MAID_FRILL -> {
            // Cute curved white lace headband with side bows!
            val bandW = r * 0.96f
            val bandH = r * 0.28f
            for (i in -3..3) {
                drawCircle(
                    color = secondary,
                    radius = r * 0.12f,
                    center = Offset(cx + i * r * 0.135f, topY - r * 0.04f)
                )
            }
            drawRoundRect(
                color = secondary,
                topLeft = Offset(cx - bandW / 2f, topY - r * 0.02f),
                size = Size(bandW, bandH * 0.65f),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(cx - bandW / 2f, topY - r * 0.02f),
                size = Size(bandW, bandH * 0.65f),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f),
                style = Stroke(width = sw * 0.8f)
            )
            drawBowAccent(cx, topY + r * 0.02f, r * 0.20f, accent)
        }
        CarrotHatStyle.BOW -> {
            drawBowAccent(cx + r * 0.18f, topY - r * 0.05f, r * 0.34f, primary)
        }
        CarrotHatStyle.SUN_HAT -> {
            drawOval(color = Color(0xFFF6D28B), topLeft = Offset(cx - r * 0.78f, topY - r * 0.08f), size = Size(r * 1.56f, r * 0.30f))
            drawOval(color = outline, topLeft = Offset(cx - r * 0.78f, topY - r * 0.08f), size = Size(r * 1.56f, r * 0.30f), style = Stroke(sw))
            drawOval(color = Color(0xFFFFE599), topLeft = Offset(cx - r * 0.44f, topY - r * 0.34f), size = Size(r * 0.88f, r * 0.42f))
            drawOval(color = outline, topLeft = Offset(cx - r * 0.44f, topY - r * 0.34f), size = Size(r * 0.88f, r * 0.42f), style = Stroke(sw))
            drawRoundRect(color = accent, topLeft = Offset(cx - r * 0.44f, topY - r * 0.09f), size = Size(r * 0.88f, r * 0.11f), cornerRadius = CornerRadius(4f, 4f))
        }
        CarrotHatStyle.FLOWER_CROWN -> {
            val cols = listOf(accent, Color(0xFFFFC8DD), Color(0xFFFFE66D), secondary, primary)
            for (i in -2..2) {
                val fx = cx + i * r * 0.20f
                val fy = topY - r * 0.04f + kotlin.math.abs(i) * r * 0.04f
                drawCircle(color = cols[i + 2], radius = r * 0.13f, center = Offset(fx, fy))
                drawCircle(color = Color.White, radius = r * 0.05f, center = Offset(fx, fy))
            }
        }
        CarrotHatStyle.DEERSTALKER, CarrotHatStyle.FEDORA -> {
            drawOval(color = primary, topLeft = Offset(cx - r * 0.68f, topY - r * 0.05f), size = Size(r * 1.36f, r * 0.24f))
            drawOval(color = outline, topLeft = Offset(cx - r * 0.68f, topY - r * 0.05f), size = Size(r * 1.36f, r * 0.24f), style = Stroke(sw))
            drawRoundRect(color = primary, topLeft = Offset(cx - r * 0.44f, topY - r * 0.42f), size = Size(r * 0.88f, r * 0.46f), cornerRadius = CornerRadius(r * 0.18f, r * 0.18f))
            drawRoundRect(color = outline, topLeft = Offset(cx - r * 0.44f, topY - r * 0.42f), size = Size(r * 0.88f, r * 0.46f), cornerRadius = CornerRadius(r * 0.18f, r * 0.18f), style = Stroke(sw))
            drawRoundRect(color = accent, topLeft = Offset(cx - r * 0.44f, topY - r * 0.09f), size = Size(r * 0.88f, r * 0.12f), cornerRadius = CornerRadius(4f, 4f))
        }
        CarrotHatStyle.WITCH_HAT -> {
            drawOval(color = primary, topLeft = Offset(cx - r * 0.72f, topY - r * 0.04f), size = Size(r * 1.44f, r * 0.24f))
            drawOval(color = outline, topLeft = Offset(cx - r * 0.72f, topY - r * 0.04f), size = Size(r * 1.44f, r * 0.24f), style = Stroke(sw))
            val cone = Path().apply {
                moveTo(cx - r * 0.42f, topY + r * 0.04f)
                lineTo(cx + r * 0.14f, topY - r * 0.78f)
                lineTo(cx + r * 0.42f, topY + r * 0.04f)
                close()
            }
            drawPath(cone, color = primary)
            drawPath(cone, color = outline, style = Stroke(sw))
            drawRoundRect(color = accent, topLeft = Offset(cx - r * 0.40f, topY - r * 0.08f), size = Size(r * 0.80f, r * 0.11f), cornerRadius = CornerRadius(4f, 4f))
        }
        CarrotHatStyle.CROWN -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.42f, topY + r * 0.06f)
                lineTo(cx - r * 0.50f, topY - r * 0.34f)
                lineTo(cx - r * 0.18f, topY - r * 0.14f)
                lineTo(cx, topY - r * 0.46f)
                lineTo(cx + r * 0.18f, topY - r * 0.14f)
                lineTo(cx + r * 0.50f, topY - r * 0.34f)
                lineTo(cx + r * 0.42f, topY + r * 0.06f)
                close()
            }
            drawPath(crown, color = Color(0xFFFFD83B))
            drawPath(crown, color = outline, style = Stroke(sw))
            drawCircle(color = accent, radius = r * 0.08f, center = Offset(cx, topY - r * 0.10f))
        }
        CarrotHatStyle.HALO -> {
            drawOval(color = Color(0xFFFFF399), topLeft = Offset(cx - r * 0.44f, topY - r * 0.40f), size = Size(r * 0.88f, r * 0.22f), style = Stroke(width = sw * 1.9f))
            drawOval(color = Color(0xFFFFA800), topLeft = Offset(cx - r * 0.44f, topY - r * 0.40f), size = Size(r * 0.88f, r * 0.22f), style = Stroke(width = sw * 0.7f))
        }
        CarrotHatStyle.CHEF_HAT -> {
            drawCircle(Color.White, radius = r * 0.26f, center = Offset(cx - r * 0.24f, topY - r * 0.24f))
            drawCircle(Color.White, radius = r * 0.30f, center = Offset(cx, topY - r * 0.34f))
            drawCircle(Color.White, radius = r * 0.26f, center = Offset(cx + r * 0.24f, topY - r * 0.24f))
            drawRoundRect(Color.White, topLeft = Offset(cx - r * 0.38f, topY - r * 0.16f), size = Size(r * 0.76f, r * 0.26f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(outline, topLeft = Offset(cx - r * 0.38f, topY - r * 0.16f), size = Size(r * 0.76f, r * 0.26f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(sw))
        }
        CarrotHatStyle.BUNNY_EARS -> {
            listOf(-0.26f, 0.26f).forEach { ox ->
                drawOval(primary, topLeft = Offset(cx + ox * r - r * 0.14f, topY - r * 0.66f), size = Size(r * 0.28f, r * 0.72f))
                drawOval(outline, topLeft = Offset(cx + ox * r - r * 0.14f, topY - r * 0.66f), size = Size(r * 0.28f, r * 0.72f), style = Stroke(sw))
                drawOval(Color(0xFFFFC8DD), topLeft = Offset(cx + ox * r - r * 0.07f, topY - r * 0.56f), size = Size(r * 0.14f, r * 0.48f))
            }
        }
        CarrotHatStyle.CAT_EARS -> {
            listOf(-1f, 1f).forEach { side ->
                val ear = Path().apply {
                    moveTo(cx + side * r * 0.14f, topY + r * 0.02f)
                    lineTo(cx + side * r * 0.46f, topY - r * 0.42f)
                    lineTo(cx + side * r * 0.52f, topY + r * 0.08f)
                    close()
                }
                drawPath(ear, color = primary)
                drawPath(ear, color = outline, style = Stroke(sw))
            }
        }
        CarrotHatStyle.ASTRONAUT -> {
            drawCircle(
                color = Color(0x55A5F3FC),
                radius = r * 0.76f,
                center = Offset(cx, topY + r * 0.52f)
            )
            drawCircle(
                color = Color(0xFFFFFFFF),
                radius = r * 0.76f,
                center = Offset(cx, topY + r * 0.52f),
                style = Stroke(width = sw * 1.6f)
            )
        }
        CarrotHatStyle.SANTA_HAT -> {
            val hat = Path().apply {
                moveTo(cx - r * 0.46f, topY + r * 0.02f)
                quadraticTo(cx, topY - r * 0.68f, cx + r * 0.54f, topY - r * 0.28f)
                lineTo(cx + r * 0.46f, topY + r * 0.02f)
                close()
            }
            drawPath(hat, color = primary)
            drawPath(hat, color = outline, style = Stroke(sw))
            drawRoundRect(Color.White, topLeft = Offset(cx - r * 0.52f, topY - r * 0.06f), size = Size(r * 1.04f, r * 0.18f), cornerRadius = CornerRadius(r * 0.09f, r * 0.09f))
            drawCircle(Color.White, radius = r * 0.14f, center = Offset(cx + r * 0.56f, topY - r * 0.28f))
        }
        CarrotHatStyle.HEADBAND -> {
            drawRoundRect(primary, topLeft = Offset(cx - r * 0.52f, topY - r * 0.02f), size = Size(r * 1.04f, r * 0.17f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
            drawRoundRect(outline, topLeft = Offset(cx - r * 0.52f, topY - r * 0.02f), size = Size(r * 1.04f, r * 0.17f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f), style = Stroke(sw * 0.8f))
            drawCircle(accent, radius = r * 0.09f, center = Offset(cx, topY + r * 0.065f))
        }
        else -> {
            // CAP / HARD_HAT / HELMET / HAIRPIN
            drawOval(primary, topLeft = Offset(cx - r * 0.50f, topY - r * 0.28f), size = Size(r * 1.00f, r * 0.42f))
            drawOval(outline, topLeft = Offset(cx - r * 0.50f, topY - r * 0.28f), size = Size(r * 1.00f, r * 0.42f), style = Stroke(sw))
            drawRoundRect(accent, topLeft = Offset(cx - r * 0.12f, topY - r * 0.06f), size = Size(r * 0.72f, r * 0.14f), cornerRadius = CornerRadius(6f, 6f))
        }
    }
}

private fun DrawScope.drawBowAccent(cx: Float, cy: Float, r: Float, color: Color) {
    val outline = Color(0xFF4E2A15)
    val left = Path().apply {
        moveTo(cx, cy)
        lineTo(cx - r, cy - r * 0.52f)
        lineTo(cx - r, cy + r * 0.52f)
        close()
    }
    val right = Path().apply {
        moveTo(cx, cy)
        lineTo(cx + r, cy - r * 0.52f)
        lineTo(cx + r, cy + r * 0.52f)
        close()
    }
    drawPath(left, color = color)
    drawPath(left, color = outline, style = Stroke(width = (r * 0.14f).coerceAtLeast(1.2f)))
    drawPath(right, color = color)
    drawPath(right, color = outline, style = Stroke(width = (r * 0.14f).coerceAtLeast(1.2f)))
    drawCircle(color = Color.White, radius = r * 0.24f, center = Offset(cx, cy))
    drawCircle(color = outline, radius = r * 0.24f, center = Offset(cx, cy), style = Stroke(width = (r * 0.14f).coerceAtLeast(1.2f)))
}

/**
 * Reusable live Canvas preview of a dressed Carrot Hero for the Wardrobe & Gacha Pool!
 */
@Composable
fun CarrotOutfitPreview(
    outfit: CarrotOutfit,
    modifier: Modifier = Modifier,
    tick: Long = 0L,
    showPropBadge: Boolean = true
) {
    Canvas(modifier = modifier) {
        val scalePx = size.minDimension * 0.88f
        drawDressedCarrot(
            cx = size.width * 0.5f,
            cy = size.height * 0.56f,
            scalePx = scalePx,
            outfit = outfit,
            tick = tick,
            showShadow = true,
            showPropBadge = showPropBadge
        )
    }
}

private fun DrawScope.drawCarrotAuraLayer(
    cx: Float,
    cy: Float,
    s: Float,
    primary: Color,
    secondary: Color,
    accent: Color,
    auraStyle: CarrotAuraStyle,
    hasSparkle: Boolean,
    tick: Long
) {
    if (auraStyle == CarrotAuraStyle.NONE && !hasSparkle) return

    val baseAlpha = 0.45f
    when (auraStyle) {
        CarrotAuraStyle.NONE -> {
            if (hasSparkle) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.50f), primary.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = s * 1.25f
                    ),
                    radius = s * 1.25f,
                    center = Offset(cx, cy)
                )
                for (i in 0 until 4) {
                    val ang = tick * 0.04 + i * (Math.PI / 2.0)
                    val sx = cx + cos(ang).toFloat() * s * 0.92f
                    val sy = cy + sin(ang).toFloat() * s * 0.62f
                    drawCircle(color = Color(0xFFFFF8B8), radius = s * 0.085f, center = Offset(sx, sy))
                    drawCircle(color = accent, radius = s * 0.045f, center = Offset(sx, sy))
                }
            }
        }
        CarrotAuraStyle.SPARKLE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFD700).copy(alpha = baseAlpha), Color(0xFFFF8C00).copy(alpha = 0.2f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 1.35f
                ),
                radius = s * 1.35f,
                center = Offset(cx, cy)
            )
            for (i in 0 until 5) {
                val ang = tick * 0.05 + i * (Math.PI * 2 / 5.0)
                val sx = cx + cos(ang).toFloat() * s * 0.95f
                val sy = cy + sin(ang).toFloat() * s * 0.65f
                drawCircle(color = Color.White, radius = s * 0.08f, center = Offset(sx, sy))
                drawCircle(color = Color(0xFFFFD83B), radius = s * 0.04f, center = Offset(sx, sy))
            }
        }
        CarrotAuraStyle.SAKURA -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFB7D5).copy(alpha = 0.55f), Color(0xFFFF75A0).copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 1.30f
                ),
                radius = s * 1.30f,
                center = Offset(cx, cy)
            )
            for (i in 0 until 6) {
                val ang = tick * 0.035 + i * (Math.PI * 2 / 6.0)
                val dist = s * (0.80f + (i % 2) * 0.25f)
                val sx = cx + cos(ang).toFloat() * dist
                val sy = cy + sin(ang).toFloat() * dist * 0.70f
                drawOval(
                    color = Color(0xFFFF85A1),
                    topLeft = Offset(sx - s * 0.07f, sy - s * 0.04f),
                    size = Size(s * 0.14f, s * 0.08f)
                )
                drawCircle(color = Color.White, radius = s * 0.03f, center = Offset(sx, sy))
            }
        }
        CarrotAuraStyle.STARS -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF80D0FF).copy(alpha = 0.45f), Color(0xFF3880FF).copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 1.35f
                ),
                radius = s * 1.35f,
                center = Offset(cx, cy)
            )
            for (i in 0 until 4) {
                val ang = tick * 0.045 + i * (Math.PI / 2.0)
                val sx = cx + cos(ang).toFloat() * s * 0.92f
                val sy = cy + sin(ang).toFloat() * s * 0.70f
                drawLine(Color(0xFFE0F7FF), Offset(sx - s * 0.09f, sy), Offset(sx + s * 0.09f, sy), strokeWidth = 2.5f)
                drawLine(Color(0xFFE0F7FF), Offset(sx, sy - s * 0.09f), Offset(sx, sy + s * 0.09f), strokeWidth = 2.5f)
                drawCircle(Color.White, radius = s * 0.04f, center = Offset(sx, sy))
            }
        }
        CarrotAuraStyle.HOLY_HALO -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFF9E6).copy(alpha = 0.65f), Color(0xFFFFD700).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 1.45f
                ),
                radius = s * 1.45f,
                center = Offset(cx, cy)
            )
            drawOval(
                color = Color(0xFFFFE066),
                topLeft = Offset(cx - s * 0.42f, cy - s * 0.85f),
                size = Size(s * 0.84f, s * 0.22f),
                style = Stroke(width = s * 0.07f)
            )
            drawOval(
                color = Color.White,
                topLeft = Offset(cx - s * 0.38f, cy - s * 0.83f),
                size = Size(s * 0.76f, s * 0.18f),
                style = Stroke(width = s * 0.035f)
            )
        }
        CarrotAuraStyle.NEON_CYBER -> {
            for (i in 1..2) {
                val pulse = (sin(tick * 0.08 + i).toFloat() * 0.12f + 1f)
                drawCircle(
                    color = if (i == 1) Color(0xFF00F5D4).copy(alpha = 0.35f) else Color(0xFFF72585).copy(alpha = 0.28f),
                    radius = s * 1.15f * pulse,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.5f)
                )
            }
        }
        CarrotAuraStyle.FLAME -> {
            for (i in 0 until 6) {
                val ph = (tick * 0.06f + i * 1.1f) % 6.28f
                val fx = cx + sin(ph).toFloat() * s * 0.75f
                val fy = cy + s * 0.30f - (ph / 6.28f) * s * 1.1f
                val r = s * 0.09f * (1f - (ph / 6.28f) * 0.5f)
                drawCircle(color = if (i % 2 == 0) Color(0xFFFF5400) else Color(0xFFFFD000), radius = r, center = Offset(fx, fy))
            }
        }
        CarrotAuraStyle.BUBBLE -> {
            for (i in 0 until 5) {
                val ph = (tick * 0.04f + i * 1.3f) % 6.28f
                val bx = cx + cos(ph * 1.2f).toFloat() * s * 0.88f
                val by = cy + sin(ph * 0.9f).toFloat() * s * 0.72f
                val br = s * 0.09f
                drawCircle(color = Color(0x33BEE3F8), radius = br, center = Offset(bx, by))
                drawCircle(color = Color(0xAAFFFFFF), radius = br, center = Offset(bx, by), style = Stroke(width = 1.8f))
                drawCircle(color = Color.White, radius = br * 0.35f, center = Offset(bx - br * 0.35f, by - br * 0.35f))
            }
        }
        CarrotAuraStyle.MAGIC -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF9D4EDD).copy(alpha = 0.50f), Color(0xFF5A189A).copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 1.38f
                ),
                radius = s * 1.38f,
                center = Offset(cx, cy)
            )
            for (i in 0 until 6) {
                val ang = tick * 0.03 + i * (Math.PI * 2 / 6.0)
                val mx = cx + cos(ang).toFloat() * s * 0.92f
                val my = cy + sin(ang).toFloat() * s * 0.68f
                drawCircle(color = Color(0xFFE0AAFF), radius = s * 0.065f, center = Offset(mx, my))
                drawCircle(color = Color.White, radius = s * 0.035f, center = Offset(mx, my))
            }
        }
        CarrotAuraStyle.FROST -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFE0FBFC).copy(alpha = 0.55f), Color(0xFF90E0EF).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = s * 1.35f
                ),
                radius = s * 1.35f,
                center = Offset(cx, cy)
            )
            for (i in 0 until 6) {
                val ang = tick * 0.025 + i * (Math.PI * 2 / 6.0)
                val ix = cx + cos(ang).toFloat() * s * 0.95f
                val iy = cy + sin(ang).toFloat() * s * 0.72f
                drawLine(Color.White, Offset(ix - s * 0.07f, iy), Offset(ix + s * 0.07f, iy), strokeWidth = 2f)
                drawLine(Color.White, Offset(ix, iy - s * 0.07f), Offset(ix, iy + s * 0.07f), strokeWidth = 2f)
                drawCircle(Color(0xFF72EFDD), radius = s * 0.03f, center = Offset(ix, iy))
            }
        }
    }
}
