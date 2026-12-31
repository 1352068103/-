package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.BossType
import com.example.game.MapObstacle
import com.example.game.Monster
import com.example.game.MonsterKind
import com.example.game.MapTheme
import com.example.game.ObstacleKind
import com.example.game.SunOrb
import com.example.game.TowerInstance
import com.example.game.TowerSkinId
import com.example.game.TowerType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal val CartoonOutline = Color(0xFF42281D)
internal val GrassOutline = Color(0xFF3E7027)
internal val SoftShadow = Color(0x381D2B16)

private val towerBadgePaint = android.graphics.Paint().apply {
    isAntiAlias = true
    textAlign = android.graphics.Paint.Align.CENTER
    isFakeBoldText = true
}

internal enum class EmojiMood {
    SPARKLE_HAPPY, // 🥺✨ Big sparkling eyes & sweet smile
    BEAMING_SUN,   // 😄 Happy arched eyes & wide cheerful grin
    COOL_SHADES,   // 😎 Glossy sunglasses & confident smirk
    CHEEKY_WINK,   // 😜 Playful wink & cute pink tongue
    FIERCE_CUTE,   // 😤 Angled brows & cute determined grin/fangs
    FROSTY_CHILL,  // 🥶 Sparkly icy eyes & wavy shiver mouth
    KITTY_JOY,     // 😺 Happy cat eyes, pink nose & kitty smile
    WINCE_HIT,     // >< Squished wince when taking a hit
    STUNNED        // @_@ Dizzy stars when stunned
}

// Precomputed normalized unit Paths (zero per-frame allocations!)
private val UNIT_PUFFY_STAR_5: Path = makeRoundedStarPath(5, 0.39f, 0.23f)
private val UNIT_PUFFY_STAR_6: Path = makeRoundedStarPath(6, 0.39f, 0.21f)
private val UNIT_LIGHTNING_BOLT: Path = Path().apply {
    moveTo(0.04f, -0.39f)
    lineTo(-0.08f, -0.22f)
    lineTo(0.01f, -0.22f)
    lineTo(-0.05f, -0.09f)
    lineTo(0.09f, -0.25f)
    lineTo(0.0f, -0.25f)
    close()
}
private val UNIT_INGOT_BOAT: Path = Path().apply {
    moveTo(-0.36f, 0.03f)
    cubicTo(-0.32f, 0.29f, -0.14f, 0.35f, 0f, 0.35f)
    cubicTo(0.14f, 0.35f, 0.32f, 0.29f, 0.36f, 0.03f)
    quadraticTo(0.35f, -0.08f, 0.22f, -0.08f)
    lineTo(-0.22f, -0.08f)
    quadraticTo(-0.35f, -0.08f, -0.36f, 0.03f)
    close()
}
private val UNIT_ROCKET_BODY: Path = Path().apply {
    moveTo(0.40f, 0f)
    cubicTo(0.26f, -0.22f, -0.02f, -0.23f, -0.22f, -0.17f)
    quadraticTo(-0.27f, 0f, -0.22f, 0.17f)
    cubicTo(-0.02f, 0.23f, 0.26f, 0.22f, 0.40f, 0f)
    close()
}
private val UNIT_FLAME_CROWN: Path = Path().apply {
    moveTo(0f, -0.46f)
    cubicTo(0.12f, -0.36f, 0.17f, -0.24f, 0.11f, -0.15f)
    cubicTo(0.20f, -0.24f, 0.26f, -0.21f, 0.20f, -0.08f)
    lineTo(-0.20f, -0.08f)
    cubicTo(-0.26f, -0.21f, -0.19f, -0.26f, -0.11f, -0.16f)
    cubicTo(-0.16f, -0.27f, -0.10f, -0.38f, 0f, -0.46f)
    close()
}
private val UNIT_SPEAR_TIP: Path = Path().apply {
    moveTo(0.40f, 0f)
    quadraticTo(0.22f, -0.16f, 0.15f, -0.13f)
    lineTo(0.15f, 0.13f)
    quadraticTo(0.22f, 0.16f, 0.40f, 0f)
    close()
}
private val UNIT_NEEDLE_TIP: Path = Path().apply {
    moveTo(0.41f, 0f)
    quadraticTo(0.18f, -0.13f, 0.08f, -0.11f)
    lineTo(0.08f, 0.11f)
    quadraticTo(0.18f, 0.13f, 0.41f, 0f)
    close()
}
private val UNIT_SOLAR_CONE: Path = Path().apply {
    moveTo(0.06f, -0.12f)
    lineTo(0.35f, -0.24f)
    quadraticTo(0.41f, 0f, 0.35f, 0.24f)
    lineTo(0.06f, 0.12f)
    close()
}
private val UNIT_CRYSTAL_MAIN: Path = Path().apply {
    moveTo(0f, -0.42f)
    lineTo(0.14f, -0.04f)
    lineTo(0.08f, 0.24f)
    lineTo(-0.08f, 0.24f)
    lineTo(-0.14f, -0.04f)
    close()
}

private inline fun DrawScope.atUnitOrigin(cx: Float, cy: Float, scale: Float, block: DrawScope.() -> Unit) {
    withTransform({
        translate(left = cx, top = cy)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }, block)
}

internal fun DrawScope.drawGrassDetails(left: Float, top: Float, tilePx: Float, gx: Int, gy: Int, theme: MapTheme) {
    // Stable tile hash: details never flicker or move when the battle frame advances.
    val hash = (gx * 73 + gy * 151) and 0xFF
    val x = left + tilePx * (0.22f + (hash % 5) * 0.12f)
    val y = top + tilePx * (0.24f + (hash % 7) * 0.085f)
    val thin = (tilePx * 0.025f).coerceAtLeast(1f)
    when (theme) {
        MapTheme.ORCHARD -> when {
            hash % 17 == 0 -> {
                val r = tilePx * 0.045f
                for (i in 0 until 5) {
                    val angle = i * (2f * PI.toFloat() / 5f)
                    drawCircle(Color(0xFFFFFDF7), r, Offset(x + cos(angle) * r * 1.1f, y + sin(angle) * r * 1.1f))
                }
                drawCircle(Color(0xFFFFC93C), r * 0.72f, Offset(x, y))
            }
            hash % 13 == 0 -> {
                val tx = left + tilePx * 0.68f
                val ty = top + tilePx * 0.76f
                drawLine(Color(0xFF6BB240), Offset(tx, ty), Offset(tx - tilePx * 0.06f, ty - tilePx * 0.14f), thin * 1.8f, StrokeCap.Round)
                drawLine(Color(0xFF6BB240), Offset(tx, ty), Offset(tx, ty - tilePx * 0.17f), thin * 1.8f, StrokeCap.Round)
                drawLine(Color(0xFF6BB240), Offset(tx, ty), Offset(tx + tilePx * 0.07f, ty - tilePx * 0.12f), thin * 1.8f, StrokeCap.Round)
            }
            hash % 23 == 0 -> {
                drawCircle(Color(0xFFE94355), tilePx * 0.045f, Offset(x, y))
                drawLine(Color(0xFF477B36), Offset(x, y - tilePx * 0.04f), Offset(x + tilePx * 0.035f, y - tilePx * 0.09f), thin, StrokeCap.Round)
            }
        }
        MapTheme.DESERT -> when {
            hash % 5 == 0 -> {
                // Wind-carved sand ripples.
                for (i in 0 until 2) {
                    val yy = top + tilePx * (0.34f + i * 0.12f)
                    drawLine(Color(0xFFD9A85F).copy(alpha = 0.70f), Offset(left + tilePx * 0.16f, yy), Offset(left + tilePx * 0.48f, yy - tilePx * 0.035f), thin, StrokeCap.Round)
                }
            }
            hash % 7 == 0 -> {
                // Tiny three-armed desert succulent.
                val bx = left + tilePx * 0.70f
                val by = top + tilePx * 0.76f
                val c = Color(0xFF77934C)
                drawLine(c, Offset(bx, by), Offset(bx, by - tilePx * 0.19f), thin * 2f, StrokeCap.Round)
                drawLine(c, Offset(bx, by - tilePx * 0.07f), Offset(bx - tilePx * 0.09f, by - tilePx * 0.15f), thin * 1.6f, StrokeCap.Round)
                drawLine(c, Offset(bx, by - tilePx * 0.11f), Offset(bx + tilePx * 0.09f, by - tilePx * 0.19f), thin * 1.6f, StrokeCap.Round)
            }
            hash % 11 == 0 -> {
                drawCircle(Color(0xFFB77D43), tilePx * 0.045f, Offset(x, y))
                drawCircle(Color(0xFFE6BD7C), tilePx * 0.025f, Offset(x - tilePx * 0.012f, y - tilePx * 0.012f))
            }
        }
        MapTheme.SNOW -> when {
            hash % 5 == 0 -> {
                // Four-point ice glint.
                val r = tilePx * 0.105f
                drawLine(Color(0xFFEAFBFF).copy(alpha = 0.9f), Offset(x - r, y), Offset(x + r, y), thin * 1.5f, StrokeCap.Round)
                drawLine(Color(0xFFEAFBFF).copy(alpha = 0.9f), Offset(x, y - r), Offset(x, y + r), thin * 1.5f, StrokeCap.Round)
                drawCircle(Color.White, thin * 1.8f, Offset(x, y))
            }
            hash % 7 == 0 -> {
                // Small faceted crystal.
                val cx = left + tilePx * 0.70f
                val cy = top + tilePx * 0.66f
                val tip = Offset(cx, cy - tilePx * 0.15f)
                val bottom = Offset(cx, cy + tilePx * 0.11f)
                drawLine(Color(0xFF75C9E5), tip, bottom, thin * 1.5f, StrokeCap.Round)
                drawLine(Color(0xFFBDF3FF), Offset(cx, cy), Offset(cx - tilePx * 0.09f, cy - tilePx * 0.045f), thin * 1.5f, StrokeCap.Round)
                drawLine(Color(0xFFBDF3FF), Offset(cx, cy), Offset(cx + tilePx * 0.09f, cy - tilePx * 0.045f), thin * 1.5f, StrokeCap.Round)
            }
            hash % 11 == 0 -> {
                drawOval(Color(0xFFEAFBFF).copy(alpha = 0.72f), Offset(x - tilePx * 0.12f, y), Size(tilePx * 0.24f, tilePx * 0.07f))
            }
        }
        MapTheme.SAKURA -> when {
            hash % 5 == 0 -> {
                // Fallen petals in a small drifting cluster.
                for (i in 0 until 3) {
                    val px = x + (i - 1) * tilePx * 0.075f
                    val py = y + (i % 2) * tilePx * 0.045f
                    drawOval(Color(0xFFFFA9C8), Offset(px, py), Size(tilePx * 0.09f, tilePx * 0.045f))
                }
            }
            hash % 7 == 0 -> {
                val r = tilePx * 0.038f
                for (i in 0 until 4) {
                    val angle = i * PI.toFloat() / 2f
                    drawCircle(Color(0xFFFFC4D8), r, Offset(x + cos(angle) * r * 1.35f, y + sin(angle) * r * 1.35f))
                }
                drawCircle(Color(0xFFFFE7A6), r * 0.55f, Offset(x, y))
            }
            hash % 11 == 0 -> {
                drawLine(Color(0xFF78AFA0), Offset(x, y + tilePx * 0.08f), Offset(x - tilePx * 0.04f, y - tilePx * 0.06f), thin * 1.5f, StrokeCap.Round)
                drawLine(Color(0xFF78AFA0), Offset(x, y + tilePx * 0.08f), Offset(x + tilePx * 0.06f, y - tilePx * 0.02f), thin * 1.5f, StrokeCap.Round)
            }
        }
        MapTheme.VOLCANO -> when {
            hash % 5 == 0 -> {
                // Hairline lava seam with a subdued hot core.
                val sx = left + tilePx * 0.22f
                val sy = top + tilePx * 0.70f
                val ex = left + tilePx * 0.48f
                val ey = top + tilePx * 0.54f
                drawLine(Color(0xFF4C3028), Offset(sx, sy), Offset(ex, ey), thin * 3f, StrokeCap.Round)
                drawLine(Color(0xFFFF9855).copy(alpha = 0.86f), Offset(sx, sy), Offset(ex, ey), thin, StrokeCap.Round)
            }
            hash % 7 == 0 -> {
                // Rounded basalt chips.
                drawRoundRect(Color(0xFF66504A), Offset(x, y), Size(tilePx * 0.13f, tilePx * 0.075f), CornerRadius(tilePx * 0.025f))
                drawLine(Color(0xFF9A6A50), Offset(x + tilePx * 0.025f, y + tilePx * 0.012f), Offset(x + tilePx * 0.09f, y + tilePx * 0.012f), thin, StrokeCap.Round)
            }
            hash % 11 == 0 -> {
                drawCircle(Color(0xFFFF7A42).copy(alpha = 0.38f), tilePx * 0.09f, Offset(x, y))
                drawCircle(Color(0xFFFFC16B), tilePx * 0.035f, Offset(x, y))
            }
        }
    }
}

internal fun DrawScope.drawGardenTreeFancy(cx: Float, cy: Float, tilePx: Float, tick: Long, theme: MapTheme) {
    val sway = sin(tick * 0.04 + cx * 0.02).toFloat() * tilePx * 0.025f
    val canopyY = cy - tilePx * 0.08f
    val canopyDark = when (theme) {
        MapTheme.ORCHARD -> Color(0xFF258A43)
        MapTheme.DESERT -> Color(0xFF8E9B55)
        MapTheme.SNOW -> Color(0xFF4D8FA0)
        MapTheme.SAKURA -> Color(0xFFD875A0)
        MapTheme.VOLCANO -> Color(0xFF557C48)
    }
    val canopyLight = when (theme) {
        MapTheme.ORCHARD -> Color(0xFF7DD66A)
        MapTheme.DESERT -> Color(0xFFC2B96B)
        MapTheme.SNOW -> Color(0xFFB6EAF0)
        MapTheme.SAKURA -> Color(0xFFFFC4D8)
        MapTheme.VOLCANO -> Color(0xFF9BC66A)
    }
    val fruitColors = when (theme) {
        MapTheme.ORCHARD -> listOf(Color(0xFFE94355), Color(0xFFF05258), Color(0xFFFFC43D), Color(0xFFFFC43D))
        MapTheme.DESERT -> listOf(Color(0xFFFFC45C), Color(0xFFE9A64C), Color(0xFFFFD77A), Color(0xFFE9A64C))
        MapTheme.SNOW -> listOf(Color(0xFF8DE5F2), Color(0xFFB7F4FA), Color(0xFF70CBE8), Color(0xFFD9FBFF))
        MapTheme.SAKURA -> listOf(Color(0xFFFF8FB8), Color(0xFFFFB7CC), Color(0xFFFFD5E2), Color(0xFFFF8FB8))
        MapTheme.VOLCANO -> listOf(Color(0xFFFF824D), Color(0xFFE85B42), Color(0xFFFFC05A), Color(0xFFE85B42))
    }

    // Soft layered ground shadow and a little grass skirt anchor the tree to the terrain.
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x553C542C), Color(0x223C542C), Color.Transparent),
            center = Offset(cx, cy + tilePx * 0.20f),
            radius = tilePx * 0.58f
        ),
        topLeft = Offset(cx - tilePx * 0.48f, cy - tilePx * 0.12f),
        size = Size(tilePx * 0.96f, tilePx * 0.62f)
    )
    val grassColor = when (theme) { MapTheme.ORCHARD -> Color(0xFF5FAD4B); MapTheme.DESERT -> Color(0xFFC49B58); MapTheme.SNOW -> Color(0xFFB7EAF2); MapTheme.SAKURA -> Color(0xFF78B59D); MapTheme.VOLCANO -> Color(0xFF9B7549) }
    for (i in 0 until 5) {
        val dx = (i - 2) * tilePx * 0.13f
        val lean = if (i % 2 == 0) -1f else 1f
        drawLine(
            color = grassColor.copy(alpha = 0.82f),
            start = Offset(cx + dx, cy + tilePx * 0.22f),
            end = Offset(cx + dx + lean * tilePx * 0.035f, cy + tilePx * (0.12f + (i % 3) * 0.025f)),
            strokeWidth = (tilePx * 0.035f).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )
    }

    // Slightly tapered-looking trunk with bark grooves and a warm lit edge.
    drawEmojiCapsule(
        topLeft = Offset(cx - tilePx * 0.105f, cy + tilePx * 0.015f),
        size = Size(tilePx * 0.21f, tilePx * 0.34f),
        cornerR = tilePx * 0.08f,
        baseColor = Color(0xFF895333),
        lightColor = Color(0xFFD9A36C),
        rimTint = Color(0xFF5C361E)
    )
    drawLine(
        color = Color(0xFF704329).copy(alpha = 0.62f),
        start = Offset(cx + tilePx * 0.015f, cy + tilePx * 0.10f),
        end = Offset(cx + tilePx * 0.015f, cy + tilePx * 0.28f),
        strokeWidth = (tilePx * 0.022f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFFFD7A0).copy(alpha = 0.72f),
        start = Offset(cx - tilePx * 0.055f, cy + tilePx * 0.08f),
        end = Offset(cx - tilePx * 0.055f, cy + tilePx * 0.24f),
        strokeWidth = (tilePx * 0.018f).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )

    // Three overlapping foliage tiers create a round, toy-like crown with clear light direction.
    drawEmojiSphere(cx - tilePx * 0.20f + sway, canopyY + tilePx * 0.04f, tilePx * 0.225f, canopyDark, canopyLight, glossAlpha = 0.42f)
    drawEmojiSphere(cx + tilePx * 0.20f + sway, canopyY + tilePx * 0.04f, tilePx * 0.225f, canopyDark, canopyLight, glossAlpha = 0.42f)
    drawEmojiSphere(cx + sway, canopyY - tilePx * 0.08f, tilePx * 0.36f, lerp(canopyDark, canopyLight, 0.22f), lerp(canopyLight, Color.White, 0.16f), glossAlpha = 0.68f)
    drawEmojiSphere(cx - tilePx * 0.07f + sway, canopyY - tilePx * 0.23f, tilePx * 0.19f, canopyLight, lerp(canopyLight, Color.White, 0.35f), glossAlpha = 0.72f)

    // Small leaf tips and glossy fruit make the orchard read as an orchard, not generic broccoli.
    drawLine(
        color = canopyDark,
        start = Offset(cx + sway, canopyY - tilePx * 0.36f),
        end = Offset(cx + sway + tilePx * 0.07f, canopyY - tilePx * 0.47f),
        strokeWidth = (tilePx * 0.035f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
    drawOval(
        color = canopyLight,
        topLeft = Offset(cx + sway + tilePx * 0.035f, canopyY - tilePx * 0.49f),
        size = Size(tilePx * 0.12f, tilePx * 0.065f)
    )
    val fruit = listOf(
        Triple(-0.19f, -0.035f, fruitColors[0]),
        Triple(0.18f, -0.12f, fruitColors[1]),
        Triple(0.045f, 0.095f, fruitColors[2]),
        Triple(-0.055f, -0.22f, fruitColors[3])
    )
    fruit.forEachIndexed { index, (ox, oy, col) ->
        val ax = cx + tilePx * ox + sway
        val ay = cy + tilePx * oy
        drawEmojiSphere(
            ax, ay, tilePx * if (index == 3) 0.060f else 0.073f,
            col, lerp(col, Color.White, 0.62f), glossAlpha = 0.92f
        )
        drawLine(
            color = Color(0xFF477B36),
            start = Offset(ax, ay - tilePx * 0.065f),
            end = Offset(ax + tilePx * 0.025f, ay - tilePx * 0.105f),
            strokeWidth = (tilePx * 0.018f).coerceAtLeast(0.9f),
            cap = StrokeCap.Round
        )
    }

    // Signature canopy details make the same decorative tree read differently in each region.
    when (theme) {
        MapTheme.ORCHARD -> Unit // The glossy apples above are the orchard signature.
        MapTheme.DESERT -> {
            for (i in 0 until 3) {
                val dx = (i - 1) * tilePx * 0.13f
                drawEmojiSphere(cx + dx + sway, canopyY + tilePx * 0.17f, tilePx * 0.045f, Color(0xFFFFD477), Color(0xFFFFF0B5), glossAlpha = 0.7f)
            }
        }
        MapTheme.SNOW -> {
            drawOval(Color(0xFFEAFBFF), Offset(cx - tilePx * 0.29f + sway, canopyY - tilePx * 0.13f), Size(tilePx * 0.24f, tilePx * 0.075f))
            drawOval(Color(0xFFF8FFFF), Offset(cx + tilePx * 0.08f + sway, canopyY - tilePx * 0.28f), Size(tilePx * 0.22f, tilePx * 0.07f))
            drawCircle(Color.White, tilePx * 0.035f, Offset(cx + tilePx * 0.27f + sway, canopyY + tilePx * 0.04f))
        }
        MapTheme.SAKURA -> {
            val blossoms = listOf(Offset(-0.27f, -0.08f), Offset(0.22f, -0.20f), Offset(0.02f, 0.10f), Offset(-0.08f, -0.30f))
            blossoms.forEach { p ->
                drawEmojiSphere(cx + tilePx * p.x + sway, canopyY + tilePx * p.y, tilePx * 0.065f, Color(0xFFFFD5E2), Color.White, glossAlpha = 0.9f)
            }
        }
        MapTheme.VOLCANO -> {
            listOf(Offset(-0.24f, 0.02f), Offset(0.19f, -0.12f), Offset(0.02f, 0.16f)).forEachIndexed { i, p ->
                val glow = if ((tick / 8L + i) % 2L == 0L) 0.95f else 0.55f
                drawCircle(Color(0xFFFF6B35).copy(alpha = 0.18f * glow), tilePx * 0.105f, Offset(cx + tilePx * p.x + sway, canopyY + tilePx * p.y))
                drawCircle(Color(0xFFFFC16B).copy(alpha = glow), tilePx * 0.035f, Offset(cx + tilePx * p.x + sway, canopyY + tilePx * p.y))
            }
        }
    }
}
internal fun DrawScope.drawGardenPortalFancy(
    cx: Float,
    cy: Float,
    tilePx: Float,
    tick: Long,
    vortexColor: Color = Color(0xFF9B5DE5),
    archTopColor: Color = Color(0xFFC98744),
    archBotColor: Color = Color(0xFF8D5524)
) {
    val w = tilePx * 0.90f
    val h = tilePx * 0.78f

    drawOval(
        color = SoftShadow,
        topLeft = Offset(cx - w * 0.52f, cy + h * 0.25f),
        size = Size(w * 1.04f, tilePx * 0.26f)
    )
    val mouthTL = Offset(cx - w * 0.34f, cy - h * 0.24f)
    val mouthSz = Size(w * 0.68f, h * 0.70f)
    drawRoundRect(color = Color(0xFF281833), topLeft = mouthTL, size = mouthSz, cornerRadius = CornerRadius(tilePx * 0.30f, tilePx * 0.30f))
    val p = (sin(tick * 0.12) * 0.5 + 0.5).toFloat()
    drawCircle(color = vortexColor.copy(alpha = 0.48f + 0.28f * p), radius = tilePx * (0.21f + 0.04f * p), center = Offset(cx, cy + h * 0.10f), style = Stroke(width = 3.2f))
    drawEmojiSphere(cx, cy + h * 0.10f, tilePx * 0.10f, vortexColor, Color(0xFFFFF3B0), glossAlpha = 0.85f)

    listOf(-w * 0.40f, w * 0.25f).forEach { dx ->
        drawEmojiCapsule(
            topLeft = Offset(cx + dx, cy - h * 0.30f),
            size = Size(w * 0.15f, h * 0.78f),
            cornerR = tilePx * 0.07f,
            baseColor = archBotColor,
            lightColor = archTopColor
        )
    }
    drawEmojiCapsule(
        topLeft = Offset(cx - w * 0.48f, cy - h * 0.46f),
        size = Size(w * 0.96f, tilePx * 0.22f),
        cornerR = tilePx * 0.10f,
        baseColor = archTopColor,
        lightColor = lerp(archTopColor, Color.White, 0.42f),
        rimTint = archBotColor
    )
    drawEmojiSphere(cx, cy - h * 0.42f, tilePx * 0.088f, vortexColor, Color.White)
    drawEmojiSphere(cx - tilePx * 0.20f, cy - h * 0.39f, tilePx * 0.064f, Color(0xFFFFD166), Color.White)
    drawEmojiSphere(cx + tilePx * 0.20f, cy - h * 0.39f, tilePx * 0.064f, Color(0xFFFF5C8A), Color.White)
}

internal fun DrawScope.drawCuteCarrotCore(
    cx: Float,
    cy: Float,
    tilePx: Float,
    hp: Int,
    maxHp: Int,
    tick: Long,
    carrotSprite: ImageBitmap? = null,
    activeOutfit: com.example.game.CarrotOutfit = com.example.game.CarrotOutfitCatalog.DEFAULT
) {
    val bob = sin(tick * 0.09).toFloat() * tilePx * 0.048f
    // Larger radiant sunny pedestal halo so the big Carrot Hero truly pops!
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x88FFE97D), Color(0x33FFD166), Color.Transparent),
            center = Offset(cx, cy - tilePx * 0.12f),
            radius = tilePx * 1.12f
        ),
        radius = tilePx * 1.12f,
        center = Offset(cx, cy - tilePx * 0.12f)
    )

    if (activeOutfit.id != com.example.game.CarrotOutfitCatalog.DEFAULT_ID) {
        drawDressedCarrot(
            cx = cx,
            cy = cy - tilePx * 0.22f,
            scalePx = tilePx * 1.82f,
            outfit = activeOutfit,
            tick = tick,
            showShadow = true,
            showPropBadge = true
        )
    } else if (carrotSprite != null) {
        drawOval(
            color = SoftShadow,
            topLeft = Offset(cx - tilePx * 0.50f, cy + tilePx * 0.28f),
            size = Size(tilePx * 1.00f, tilePx * 0.30f)
        )
        val breathe = 1f + sin(tick * 0.09).toFloat() * 0.045f
        val drawW = (tilePx * 1.86f * breathe).toInt().coerceAtLeast(24)
        val drawH = (tilePx * 1.86f / breathe).toInt().coerceAtLeast(24)
        drawImage(
            image = carrotSprite,
            dstOffset = IntOffset((cx - drawW / 2f).toInt(), (cy - drawH * 0.62f + bob).toInt()),
            dstSize = IntSize(drawW, drawH)
        )
        drawCandyGloss(cx - tilePx * 0.10f, cy - tilePx * 0.18f + bob, tilePx * 0.50f, alpha = 0.50f)
    } else {
        drawDressedCarrot(
            cx = cx,
            cy = cy - tilePx * 0.22f,
            scalePx = tilePx * 1.82f,
            outfit = activeOutfit,
            tick = tick,
            showShadow = true,
            showPropBadge = false
        )
    }

    val barW = tilePx * 1.24f
    val barH = (tilePx * 0.24f).coerceAtLeast(10f)
    val ratio = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val barTop = cy + tilePx * 0.52f
    drawGlossyHpBar(
        cx = cx,
        topY = barTop,
        width = barW,
        height = barH,
        ratio = ratio,
        isBoss = false,
        forceAmber = false
    )
    val hx = cx - barW / 2f - 1f
    val hy = barTop + barH * 0.5f
    val hr = barH * 0.48f
    drawEmojiSphere(hx, hy, hr, Color(0xFFFF4D5E), Color(0xFFFFB5B8))
}

internal fun DrawScope.drawObstacleFancy(
    cx: Float, cy: Float, tilePx: Float, obs: MapObstacle, focused: Boolean
) {
    val flash = obs.hitFlash > 0.2f
    drawOval(color = SoftShadow, topLeft = Offset(cx - tilePx * 0.36f, cy + tilePx * 0.14f), size = Size(tilePx * 0.72f, tilePx * 0.24f))

    when (obs.kind) {
        ObstacleKind.MOSS_ROCK -> {
            drawEmojiOval(cx - tilePx * 0.07f, cy + tilePx * 0.02f, tilePx * 0.28f, tilePx * 0.23f, if (flash) Color.White else Color(0xFF94A39B), Color(0xFFDDE5DF))
            drawEmojiOval(cx + tilePx * 0.18f, cy + tilePx * 0.08f, tilePx * 0.17f, tilePx * 0.15f, if (flash) Color.White else Color(0xFFB4BFB9), Color(0xFFEDF2EE))
            drawEmojiOval(cx - tilePx * 0.08f, cy - tilePx * 0.14f, tilePx * 0.18f, tilePx * 0.08f, Color(0xFF6CD962), Color(0xFFC2F9A4), glossAlpha = 0.7f)
        }
        ObstacleKind.BAMBOO_CLUMP -> {
            val bushCol = if (flash) Color.White else Color(0xFF3CC25C)
            val bushLit = Color(0xFFA2F58C)
            drawEmojiSphere(cx - tilePx * 0.17f, cy + tilePx * 0.04f, tilePx * 0.20f, bushCol, bushLit, glossAlpha = 0.45f)
            drawEmojiSphere(cx + tilePx * 0.17f, cy + tilePx * 0.04f, tilePx * 0.20f, bushCol, bushLit, glossAlpha = 0.45f)
            drawEmojiSphere(cx, cy - tilePx * 0.10f, tilePx * 0.25f, bushCol, bushLit, glossAlpha = 0.75f)
            drawEmojiSphere(cx - tilePx * 0.14f, cy + tilePx * 0.02f, tilePx * 0.055f, Color(0xFFFF6B9E), Color.White)
            drawEmojiSphere(cx + tilePx * 0.12f, cy - tilePx * 0.06f, tilePx * 0.055f, Color(0xFFFFD166), Color.White)
            drawEmojiSphere(cx + tilePx * 0.08f, cy + tilePx * 0.11f, tilePx * 0.050f, Color(0xFFFF6B9E), Color.White)
        }
        ObstacleKind.STONE_LANTERN -> {
            drawEmojiCapsule(Offset(cx - tilePx * 0.12f, cy + tilePx * 0.08f), Size(tilePx * 0.24f, tilePx * 0.24f), tilePx * 0.06f, if (flash) Color.White else Color(0xFFD9C7A7), Color(0xFFFFF5E1))
            drawEmojiCapsule(Offset(cx - tilePx * 0.18f, cy - tilePx * 0.16f), Size(tilePx * 0.36f, tilePx * 0.26f), tilePx * 0.09f, Color(0xFFFFE46B), Color(0xFFFFFDF0))
            drawEmojiOval(cx, cy - tilePx * 0.19f, tilePx * 0.26f, tilePx * 0.11f, Color(0xFF9C7E63), Color(0xFFD4B597))
        }
        ObstacleKind.GOLDEN_CHEST -> {
            drawEmojiCapsule(
                Offset(cx - tilePx * 0.32f, cy - tilePx * 0.20f),
                Size(tilePx * 0.64f, tilePx * 0.46f),
                tilePx * 0.13f,
                if (flash) Color.White else Color(0xFFF5A623),
                Color(0xFFFFF099),
                Color(0xFF9B5508)
            )
            drawRoundRect(color = Color(0xFF8C4A1C), topLeft = Offset(cx - tilePx * 0.31f, cy - tilePx * 0.02f), size = Size(tilePx * 0.62f, tilePx * 0.08f), cornerRadius = CornerRadius(3f, 3f))
            drawEmojiCapsule(Offset(cx - tilePx * 0.09f, cy - tilePx * 0.08f), Size(tilePx * 0.18f, tilePx * 0.19f), tilePx * 0.06f, Color(0xFFFFF3B0), Color.White, Color(0xFFB37400))
        }
        ObstacleKind.SHRINE_SEAL -> {
            listOf(Triple(-0.17f, 0.05f, 0.72f) to Color(0xFF7C3AED), Triple(0.17f, 0.06f, 0.68f) to Color(0xFF0EA5E9), Triple(0f, -0.02f, 0.95f) to Color(0xFFA855F7)).forEach { (cfg, col) ->
                val (ox, oy, sc) = cfg
                val c = if (flash) Color.White else col
                atUnitOrigin(cx + tilePx * ox, cy + tilePx * oy, tilePx * sc) {
                    drawPath(UNIT_CRYSTAL_MAIN, color = lerp(c, Color(0xFF1D0B38), 0.32f))
                    atUnitOrigin(0f, -0.01f, 0.92f) {
                        drawPath(UNIT_CRYSTAL_MAIN, color = c)
                    }
                    atUnitOrigin(-0.02f, -0.03f, 0.62f) {
                        drawPath(UNIT_CRYSTAL_MAIN, color = lerp(c, Color.White, 0.52f))
                    }
                }
            }
            drawCandyGloss(cx - tilePx * 0.01f, cy - tilePx * 0.14f, tilePx * 0.16f)
        }
        ObstacleKind.BOSS_BLOCK -> {
            // 3D Glossy Crimson-Obsidian Boss Lock Block 🔒
            val boxTL = Offset(cx - tilePx * 0.36f, cy - tilePx * 0.32f)
            val boxSz = Size(tilePx * 0.72f, tilePx * 0.66f)
            drawEmojiCapsule(
                topLeft = boxTL,
                size = boxSz,
                cornerR = tilePx * 0.16f,
                baseColor = if (flash) Color.White else Color(0xFFB91C1C),
                lightColor = Color(0xFFFF8FA3),
                rimTint = Color(0xFF450A0A)
            )
            // Glowing warning X seal chains
            val arm = tilePx * 0.21f
            val chainSw = (tilePx * 0.07f).coerceAtLeast(2.4f)
            drawLine(Color(0xFFFFD166).copy(alpha = 0.85f), Offset(cx - arm, cy - arm), Offset(cx + arm, cy + arm), chainSw, StrokeCap.Round)
            drawLine(Color(0xFFFFD166).copy(alpha = 0.85f), Offset(cx + arm, cy - arm), Offset(cx - arm, cy + arm), chainSw, StrokeCap.Round)
            // Central 3D golden padlock emblem
            drawCircle(
                color = Color(0xFFFFE066),
                radius = tilePx * 0.11f,
                center = Offset(cx, cy - tilePx * 0.07f),
                style = Stroke(width = (tilePx * 0.045f).coerceAtLeast(2f))
            )
            drawEmojiCapsule(
                topLeft = Offset(cx - tilePx * 0.14f, cy - tilePx * 0.04f),
                size = Size(tilePx * 0.28f, tilePx * 0.21f),
                cornerR = tilePx * 0.07f,
                baseColor = Color(0xFFF59E0B),
                lightColor = Color(0xFFFFF59D),
                rimTint = Color(0xFF92400E)
            )
        }
    }

    if (obs.hp < obs.maxHp) {
        val bw = tilePx * 0.84f
        val bh = (tilePx * 0.16f).coerceAtLeast(6.5f)
        val r = (obs.hp / obs.maxHp).toFloat().coerceIn(0f, 1f)
        drawGlossyHpBar(cx = cx, topY = cy + tilePx * 0.30f, width = bw, height = bh, ratio = r, isBoss = false, forceAmber = true)
    }
    if (focused) {
        drawCircle(color = Color(0xFFFF4D4F), radius = tilePx * 0.45f, center = Offset(cx, cy), style = Stroke(width = 3.2f))
    }
}

internal fun DrawScope.drawTowerFancy(
    cx: Float, cy: Float, tilePx: Float, tower: TowerInstance,
    selected: Boolean, auraStacks: Int, soulCount: Int, skin: TowerSkinId, tick: Long
) {
    val type = tower.type
    val useSkin = skin != TowerSkinId.DEFAULT
    val baseColor = if (useSkin) Color(skin.plateHex) else Color(type.colorHex)
    val accent = if (useSkin) Color(skin.accentHex) else Color(type.accentHex)
    val pulse = 1f + tower.pulseAnim * 0.17f
    val turretCy = cy - tilePx * 0.05f

    // Skin glowing rim
    if (useSkin && skin.glowHex != 0L) {
        val gp = (sin(tick * 0.09 + tower.gx + tower.gy) * 0.5 + 0.5).toFloat()
        drawCircle(
            color = Color(skin.glowHex).copy(alpha = 0.28f + 0.18f * gp),
            radius = tilePx * (0.49f + (if (skin.hasCrownRim) 0.07f else 0.03f) * gp),
            center = Offset(cx, cy),
            style = Stroke(width = if (skin.hasCrownRim) 3.4f else 2.2f)
        )
    }

    // Aura pulsing floor ring for support aura towers
    if (type.emitsAura) {
        val p = (sin(tick * 0.08 + tower.gx) * 0.5 + 0.5).toFloat()
        drawCircle(color = accent.copy(alpha = 0.26f + 0.16f * p), radius = tilePx * (0.49f + 0.08f * p), center = Offset(cx, cy), style = Stroke(width = 2.8f))
    }

    // Plant Food Overdrive glowing emerald aura
    if (tower.overdriveTimer > 0f) {
        val gp = (sin(tick * 0.28 + tower.gx) * 0.5 + 0.5).toFloat()
        drawCircle(color = Color(0xFF4ADE80).copy(alpha = 0.28f + 0.22f * gp), radius = tilePx * (0.56f + 0.08f * gp), center = Offset(cx, cy))
        drawCircle(color = Color(0xFF22C55E), radius = tilePx * (0.56f + 0.08f * gp), center = Offset(cx, cy), style = Stroke(width = (tilePx * 0.065f).coerceAtLeast(2.6f)))
    }

    // Soft ground contact shadow + plump 3D Emoji Macaron Cushion Pedestal!
    drawOval(color = SoftShadow, topLeft = Offset(cx - tilePx * 0.45f, cy + tilePx * 0.17f), size = Size(tilePx * 0.90f, tilePx * 0.30f))
    val plinthBase = if (selected) Color(0xFFFFD84D) else if (tower.overdriveTimer > 0f) Color(0xFF9DF7C0) else if (useSkin) Color(skin.baseHex) else Color(0xFFFFF5DC)
    val plinthLight = if (selected) Color(0xFFFFF9C4) else if (tower.overdriveTimer > 0f) Color(0xFFE6FFEF) else Color(0xFFFFFFFF)
    val plinthRim = when {
        selected -> Color(0xFFFF8800)
        tower.overdriveTimer > 0f -> Color(0xFF16A34A)
        else -> lerp(plinthBase, accent, 0.28f)
    }
    val plinthTL = Offset(cx - tilePx * 0.42f, cy - tilePx * 0.34f)
    val plinthSz = Size(tilePx * 0.84f, tilePx * 0.75f)
    drawEmojiCapsule(
        topLeft = plinthTL,
        size = plinthSz,
        cornerR = tilePx * 0.28f,
        baseColor = plinthBase,
        lightColor = plinthLight,
        rimTint = plinthRim
    )

    // Orbiting sparks for Epic/Mythic skins
    if (skin.hasOrbitSparks) {
        for (i in 0 until 3) {
            val ang = tick * 0.06f + i * (2f * PI.toFloat() / 3f) + tower.gx
            drawEmojiSphere(cx + cos(ang) * tilePx * 0.45f, cy + sin(ang) * tilePx * 0.45f, tilePx * 0.072f, accent, Color.White)
        }
    }

    // Q弹 jelly squash-and-stretch breathing + firing/upgrade recoil
    val breathWave = sin(tick * 0.13 + tower.gx * 1.3 + tower.gy * 0.9).toFloat()
    val fireKick = if (tower.cooldown > 0f && type.attackRate > 0f) {
        (tower.cooldown * type.attackRate).coerceIn(0f, 1f).let { frac ->
            if (frac > 0.72f) sin((1f - frac) / 0.28f * PI.toFloat()) * 0.14f else 0f
        }
    } else 0f
    val jellyExpand = breathWave * 0.052f + tower.pulseAnim * 0.17f + fireKick
    val jScaleX = (1f + jellyExpand).coerceIn(0.83f, 1.25f)
    val jScaleY = (1f - jellyExpand * 0.82f).coerceIn(0.79f, 1.19f)

    // 3D Emoji Tower Body + Upright Expressive Emoji Face wrapped in Q-bounce jelly transform!
    scale(scaleX = jScaleX, scaleY = jScaleY, pivot = Offset(cx, cy + tilePx * 0.16f)) {
        rotate(degrees = (tower.angleRad * 180f / PI.toFloat()), pivot = Offset(cx, turretCy)) {
            drawTowerTurretArt(cx, turretCy, tilePx * 0.98f * pulse, type, baseColor, accent, tick, drawFace = false)
        }
        drawTowerKawaiiFace(cx, turretCy, tilePx * 0.98f * pulse, type, tick + tower.gx * 17L + tower.gy * 31L)
    }

    // Boss seal / slow overlay
    if (tower.sealTimer > 0f) {
        drawRoundRect(color = Color(0x6600B4D8), topLeft = plinthTL, size = plinthSz, cornerRadius = CornerRadius(tilePx * 0.28f, tilePx * 0.28f))
        drawRoundRect(color = Color(0xFF90E0EF), topLeft = plinthTL, size = plinthSz, cornerRadius = CornerRadius(tilePx * 0.28f, tilePx * 0.28f), style = Stroke(width = (tilePx * 0.075f).coerceAtLeast(3.2f)))
        val lockArm = tilePx * 0.28f
        val lockStroke = (tilePx * 0.075f).coerceAtLeast(2.8f)
        drawLine(Color(0xFFFFD166), Offset(cx - lockArm, cy - lockArm), Offset(cx + lockArm, cy + lockArm), lockStroke, StrokeCap.Round)
        drawLine(Color(0xFFFFD166), Offset(cx + lockArm, cy - lockArm), Offset(cx - lockArm, cy + lockArm), lockStroke, StrokeCap.Round)
        towerBadgePaint.color = android.graphics.Color.rgb(255, 240, 140)
        towerBadgePaint.textSize = (tilePx * 0.30f).coerceIn(18f, 44f)
        drawContext.canvas.nativeCanvas.drawText("封", cx, cy + tilePx * 0.10f, towerBadgePaint)
    } else if (tower.slowAuraTimer > 0f) {
        drawCircle(color = Color(0x44C77DFF), radius = tilePx * 0.45f, center = Offset(cx, cy))
        drawCircle(color = Color(0xFFD05CE3).copy(alpha = 0.85f), radius = tilePx * 0.45f, center = Offset(cx, cy), style = Stroke(width = (tilePx * 0.06f).coerceAtLeast(2.6f)))
    }

    // Crisp large Level badge tucked cleanly at pedestal bottom
    val lvText = "Lv${tower.level}"
    val lvTextSize = (tilePx * 0.31f).coerceIn(21f, 48f)
    val badgeW = tilePx * (if (tower.level >= 10) 0.78f else 0.68f)
    val badgeH = tilePx * 0.29f
    val badgeTop = cy + tilePx * 0.21f
    drawRoundRect(
        color = Color(0xE82D1B12),
        topLeft = Offset(cx - badgeW * 0.5f, badgeTop),
        size = Size(badgeW, badgeH),
        cornerRadius = CornerRadius(tilePx * 0.11f, tilePx * 0.11f)
    )
    drawRoundRect(
        color = Color(0xFFFFD84D).copy(alpha = 0.90f),
        topLeft = Offset(cx - badgeW * 0.5f, badgeTop),
        size = Size(badgeW, badgeH),
        cornerRadius = CornerRadius(tilePx * 0.11f, tilePx * 0.11f),
        style = Stroke(width = (tilePx * 0.028f).coerceAtLeast(1.4f))
    )
    towerBadgePaint.color = android.graphics.Color.rgb(255, 248, 224)
    towerBadgePaint.textSize = lvTextSize
    drawContext.canvas.nativeCanvas.drawText(lvText, cx, badgeTop + badgeH * 0.79f, towerBadgePaint)

    if (auraStacks > 0) {
        val badgeCx = cx + tilePx * 0.31f
        val badgeCy = cy - tilePx * 0.30f
        drawEmojiSphere(badgeCx, badgeCy, tilePx * 0.165f, Color(0xFFFFD84D), Color(0xFFFFF9C4))
        towerBadgePaint.color = android.graphics.Color.rgb(62, 41, 26)
        towerBadgePaint.textSize = (tilePx * 0.23f).coerceIn(14f, 32f)
        drawContext.canvas.nativeCanvas.drawText("×$auraStacks", badgeCx, badgeCy + tilePx * 0.075f, towerBadgePaint)
    }
    if (soulCount > 0) {
        val badgeCx = cx - tilePx * 0.31f
        val badgeCy = cy - tilePx * 0.30f
        drawEmojiSphere(badgeCx, badgeCy, tilePx * 0.155f, Color(0xFF9D4EDD), Color(0xFFE0B8FF))
        towerBadgePaint.color = android.graphics.Color.WHITE
        towerBadgePaint.textSize = (tilePx * 0.22f).coerceIn(13f, 30f)
        drawContext.canvas.nativeCanvas.drawText("$soulCount", badgeCx, badgeCy + tilePx * 0.07f, towerBadgePaint)
    }
    // Evolution star badge & pulsing "进化!" ring at Lv.5 / Lv.10
    if (tower.evolutions.isNotEmpty()) {
        val starStr = "★".repeat(tower.evolutions.size.coerceAtMost(2))
        towerBadgePaint.color = android.graphics.Color.rgb(255, 214, 51)
        towerBadgePaint.textSize = (tilePx * 0.25f).coerceIn(13f, 30f)
        drawContext.canvas.nativeCanvas.drawText(starStr, cx, cy - tilePx * 0.42f, towerBadgePaint)
    }
    if (tower.canEvolveNow()) {
        val evoPulse = (sin(tick * 0.22) * 0.5 + 0.5).toFloat()
        drawCircle(
            color = Color(0xFFFF7A00).copy(alpha = 0.45f + evoPulse * 0.45f),
            radius = tilePx * (0.48f + evoPulse * 0.08f),
            center = Offset(cx, cy),
            style = Stroke(width = 3.2f)
        )
    }
}

/** Shared by both the live Game Map AND HUD/Codex badges — Fluent/Apple 3D Glossy Emoji style! */
internal fun DrawScope.drawTowerTurretArt(
    cx: Float, cy: Float, s: Float, type: TowerType,
    baseColor: Color = Color(type.colorHex),
    accent: Color = Color(type.accentHex),
    tick: Long = 0L,
    drawFace: Boolean = true
) {
    when (type) {
        TowerType.KUNAI -> { // 瓶子炮: 🧪🫧 3D Mint Soda-Candy Blaster Emoji
            drawEmojiCapsule(
                Offset(cx + s * 0.01f, cy - s * 0.12f),
                Size(s * 0.35f, s * 0.24f),
                s * 0.12f,
                Color(0xFF34D399),
                Color(0xFFA7F3D0)
            )
            drawEmojiCapsule(
                Offset(cx + s * 0.27f, cy - s * 0.145f),
                Size(s * 0.12f, s * 0.29f),
                s * 0.06f,
                accent,
                Color(0xFFFFF9C4)
            )
            drawEmojiSphere(cx - s * 0.03f, cy, s * 0.28f, Color(0xFF10B981), Color(0xFF86EFAC))
        }
        TowerType.TALISMAN -> { // 星星塔: ⭐🌟 Puffy 3D Golden-Coral Star Emoji
            drawEmojiPathShape(cx, cy, s, UNIT_PUFFY_STAR_5, Color(0xFFFF6B9E), Color(0xFFFFD6E4), Color(0xFFB52B5E))
            drawCandyGloss(cx - s * 0.02f, cy - s * 0.03f, s * 0.25f, alpha = 0.90f)
            drawEmojiSphere(cx - s * 0.26f, cy - s * 0.23f, s * 0.056f, Color(0xFFFFE066), Color.White)
            drawEmojiSphere(cx + s * 0.27f, cy - s * 0.19f, s * 0.045f, Color(0xFFFFE066), Color.White)
        }
        TowerType.FLAME_CANNON -> { // 汽油瓶: 🔥🌶️ 3D Glossy Flame-Pepper Bomb Emoji
            drawEmojiPathShape(cx, cy - s * 0.03f, s, UNIT_FLAME_CROWN, Color(0xFFFF8800), Color(0xFFFFF066), Color(0xFFBF360C))
            drawEmojiCapsule(
                Offset(cx - s * 0.26f, cy - s * 0.22f),
                Size(s * 0.52f, s * 0.48f),
                s * 0.24f,
                Color(0xFFFF4D38),
                Color(0xFFFFAB91),
                Color(0xFF991B1B)
            )
            drawEmojiCapsule(
                Offset(cx - s * 0.13f, cy - s * 0.27f),
                Size(s * 0.26f, s * 0.11f),
                s * 0.055f,
                Color(0xFFFFD166),
                Color(0xFFFFF8C4),
                Color(0xFFB45309)
            )
            drawCandyGloss(cx, cy + s * 0.01f, s * 0.24f)
        }
        TowerType.FROST_ORB -> { // 便便塔: 💩 Iconic 3D Smiling Poop Emoji + cute sprout 🌱!
            drawEmojiOval(cx, cy + s * 0.16f, s * 0.31f, s * 0.14f, Color(0xFF7C4D2B), Color(0xFFC48B5C), Color(0xFF45240E), glossAlpha = 0.78f)
            drawEmojiOval(cx, cy + s * 0.02f, s * 0.25f, s * 0.13f, Color(0xFF8C5832), Color(0xFFD1996B), Color(0xFF4A2710), glossAlpha = 0.85f)
            drawEmojiOval(cx, cy - s * 0.11f, s * 0.17f, s * 0.11f, Color(0xFF9C663B), Color(0xFFE0AB7D), Color(0xFF522C13), glossAlpha = 0.90f)
            drawEmojiSphere(cx + s * 0.02f, cy - s * 0.24f, s * 0.075f, Color(0xFFA46E42), Color(0xFFE8B98D))
            // Tiny emerald sprout 🌱
            drawEmojiOval(cx + s * 0.10f, cy - s * 0.31f, s * 0.085f, s * 0.045f, Color(0xFF34D399), Color(0xFFA7F3D0))
        }
        TowerType.POISON_LANTERN -> { // 毒针塔: 🍏🧪 3D Candy-Apple Potion Orb Emoji
            drawEmojiPathShape(cx, cy, s, UNIT_NEEDLE_TIP, Color(0xFFBEF264), Color(0xFFF7FEE7), Color(0xFF3F6212))
            drawEmojiOval(cx - s * 0.14f, cy - s * 0.26f, s * 0.10f, s * 0.065f, Color(0xFF65A30D), Color(0xFFD9F99D))
            drawEmojiOval(cx - s * 0.14f, cy + s * 0.26f, s * 0.10f, s * 0.065f, Color(0xFF65A30D), Color(0xFFD9F99D))
            drawEmojiSphere(cx - s * 0.04f, cy, s * 0.27f, Color(0xFF65C431), Color(0xFFD9F99D), Color(0xFF2D5E16))
        }
        TowerType.ARMOR_BREAKER -> { // 鱼刺塔: 🐳🐟 3D Chubby Blue Whale-Lancer Emoji
            drawEmojiOval(cx - s * 0.08f, cy - s * 0.25f, s * 0.10f, s * 0.07f, Color(0xFF60A5FA), Color(0xFFDBEAFE))
            drawEmojiOval(cx - s * 0.08f, cy + s * 0.25f, s * 0.10f, s * 0.07f, Color(0xFF60A5FA), Color(0xFFDBEAFE))
            drawEmojiCapsule(Offset(cx - s * 0.26f, cy - s * 0.06f), Size(s * 0.50f, s * 0.12f), s * 0.06f, Color(0xFFF8FAFC), Color.White, Color(0xFF94A3B8))
            drawEmojiPathShape(cx, cy, s, UNIT_SPEAR_TIP, accent, Color(0xFFFFFDE7), Color(0xFFB45309))
            drawEmojiSphere(cx - s * 0.05f, cy, s * 0.23f, Color(0xFF38BDF8), Color(0xFFBAE6FD), Color(0xFF0369A1))
        }
        TowerType.GALE_FAN -> { // 太阳花: 🌻🌞 3D Smiling Sunflower Emoji!
            val sway = if (tick > 0L) sin(tick * 0.05).toFloat() * 6f else 0f
            for (i in 0 until 10) {
                rotate(i * 36f + sway, Offset(cx, cy)) {
                    val pBase = if (i % 2 == 0) Color(0xFFFF9500) else Color(0xFFFFBE0B)
                    val pLight = Color(0xFFFFF3B0)
                    drawEmojiOval(cx, cy - s * 0.28f, s * 0.095f, s * 0.135f, pBase, pLight, Color(0xFFCC6200), glossAlpha = 0.60f)
                }
            }
            drawEmojiSphere(cx, cy, s * 0.24f, Color(0xFFFFD633), Color(0xFFFFFBE0), Color(0xFFD97706))
        }
        TowerType.LIGHTNING_PILLAR -> { // 闪电球: 🌩️⚡ 3D Marshmallow Cloud + Electric Orb Emoji
            drawEmojiSphere(cx - s * 0.23f, cy + s * 0.07f, s * 0.15f, Color(0xFFEDE9FE), Color.White, Color(0xFFA78BFA), glossAlpha = 0.75f)
            drawEmojiSphere(cx + s * 0.23f, cy + s * 0.07f, s * 0.15f, Color(0xFFEDE9FE), Color.White, Color(0xFFA78BFA), glossAlpha = 0.75f)
            drawEmojiSphere(cx, cy, s * 0.27f, Color(0xFF7C3AED), Color(0xFFC4B5FD), Color(0xFF4C1D95))
            drawEmojiPathShape(cx, cy, s, UNIT_LIGHTNING_BOLT, Color(0xFFFFD84D), Color(0xFFFFFBE6), Color(0xFFB45309))
        }
        TowerType.FOXFIRE -> { // 多重箭: 🦊🏹 3D Mint Kitsune Archer Emoji
            listOf(-22f, 0f, 22f).forEach { deg ->
                rotate(deg, Offset(cx - s * 0.14f, cy)) {
                    drawLine(Color(0xFF34D399), Offset(cx - s * 0.14f, cy), Offset(cx + s * 0.30f, cy), strokeWidth = s * 0.075f, cap = StrokeCap.Round)
                    drawEmojiSphere(cx + s * 0.31f, cy, s * 0.068f, accent, Color.White)
                }
            }
            drawEmojiSphere(cx - s * 0.05f, cy, s * 0.23f, Color(0xFF14B8A6), Color(0xFF99F6E4), Color(0xFF0F766E))
        }
        TowerType.BLIZZARD -> { // 冰冻星: ❄️🥶 3D Frosted Crystal Snowflake Emoji
            drawEmojiPathShape(cx, cy, s, UNIT_PUFFY_STAR_6, Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF0284C7))
            drawEmojiSphere(cx, cy, s * 0.23f, Color(0xFF7DD3FC), Color(0xFFF0F9FF), Color(0xFF0369A1))
        }
        TowerType.SOLAR_BEAM -> { // 手电筒: 🔦💡 3D Honey-Gold Flashlight Emoji
            drawEmojiPathShape(cx, cy, s, UNIT_SOLAR_CONE, accent, Color.White, Color(0xFFD97706))
            drawEmojiCapsule(
                Offset(cx - s * 0.28f, cy - s * 0.20f),
                Size(s * 0.44f, s * 0.40f),
                s * 0.20f,
                Color(0xFFF59E0B),
                Color(0xFFFEF08A),
                Color(0xFFB45309)
            )
            drawCandyGloss(cx - s * 0.07f, cy, s * 0.22f)
        }
        TowerType.METEOR_MORTAR -> { // 火箭炮: 🚀 3D Chubby Toy Rocket Emoji
            drawEmojiOval(cx - s * 0.19f, cy - s * 0.21f, s * 0.11f, s * 0.075f, Color(0xFFEF4444), Color(0xFFFCA5A5))
            drawEmojiOval(cx - s * 0.19f, cy + s * 0.21f, s * 0.11f, s * 0.075f, Color(0xFFEF4444), Color(0xFFFCA5A5))
            drawEmojiSphere(cx - s * 0.28f, cy, s * 0.105f, Color(0xFFFF8800), Color(0xFFFFF59D))
            drawEmojiPathShape(cx, cy, s, UNIT_ROCKET_BODY, Color(0xFFF8FAFC), Color.White, Color(0xFF94A3B8))
            drawEmojiOval(cx + s * 0.23f, cy, s * 0.085f, s * 0.10f, Color(0xFFEF4444), Color(0xFFFCA5A5))
            drawCandyGloss(cx - s * 0.02f, cy, s * 0.24f)
        }
        TowerType.LUCKY_CAT -> { // 金元宝: 😺🪙 3D Maneki-Neko + Gold Ingot Emoji
            drawEmojiPathShape(cx, cy, s, UNIT_INGOT_BOAT, Color(0xFFF59E0B), Color(0xFFFFF7B2), Color(0xFFB45309))
            drawEmojiSphere(cx, cy - s * 0.06f, s * 0.22f, Color(0xFFFFF8EC), Color.White, Color(0xFFD6B89A))
            drawEmojiSphere(cx, cy + s * 0.12f, s * 0.068f, Color(0xFFFF4D5E), Color(0xFFFFB5B8))
        }
        TowerType.HEALER_BELL -> { // 铃兰医护塔: 🛎️🌿 restorative bell
            drawEmojiSphere(cx, cy + s * 0.04f, s * 0.27f, Color(0xFF65BFA5), Color(0xFFE1FFF2), Color(0xFF287A68))
            drawEmojiCapsule(Offset(cx, cy - s * 0.20f), Size(s * 0.12f, s * 0.30f), s * 0.06f, Color(0xFFFFD166), Color(0xFFFFF1B8), Color(0xFFB7791F))
            drawEmojiSphere(cx, cy + s * 0.30f, s * 0.075f, Color(0xFFFFD166), Color.White)
            drawCandyGloss(cx - s * 0.06f, cy - s * 0.02f, s * 0.19f)
        }
        TowerType.SUSANOO -> { // 超级炮: 🤖🛸 3D Cosmic Mecha-UFO Emoji
            listOf(-s * 0.14f, s * 0.14f).forEach { oy ->
                drawEmojiCapsule(Offset(cx - s * 0.02f, cy + oy - s * 0.075f), Size(s * 0.43f, s * 0.15f), s * 0.075f, accent, Color(0xFFE0F2FE), Color(0xFF0E7490))
            }
            drawEmojiSphere(cx - s * 0.03f, cy, s * 0.28f, Color(0xFF312E81), Color(0xFF818CF8), Color(0xFF1E1B4B))
            drawEmojiSphere(cx - s * 0.03f, cy - s * 0.23f, s * 0.072f, Color(0xFFFFD84D), Color.White)
        }
    }

    if (drawFace) {
        drawTowerKawaiiFace(cx, cy, s, type, tick)
    }
}

private fun DrawScope.drawTowerKawaiiFace(
    cx: Float,
    cy: Float,
    s: Float,
    type: TowerType,
    tick: Long
) {
    // 3D Rounded Ears for animal/mascot towers!
    when (type) {
        TowerType.LUCKY_CAT -> {
            listOf(-0.15f, 0.15f).forEach { ox ->
                drawEmojiOval(cx + s * ox, cy - s * 0.24f, s * 0.085f, s * 0.11f, Color(0xFFFFF8EC), Color.White, Color(0xFFD6B89A), glossAlpha = 0.4f)
                drawCircle(Color(0xFFFF8FAB), s * 0.042f, Offset(cx + s * ox, cy - s * 0.23f))
            }
        }
        TowerType.FOXFIRE -> {
            listOf(-0.14f, 0.08f).forEach { ox ->
                drawEmojiOval(cx + s * ox, cy - s * 0.21f, s * 0.08f, s * 0.11f, Color(0xFF14B8A6), Color(0xFF99F6E4), Color(0xFF0F766E), glossAlpha = 0.4f)
                drawCircle(Color(0xFFFFB5C8), s * 0.038f, Offset(cx + s * ox, cy - s * 0.20f))
            }
        }
        else -> Unit
    }

    val faceCx = when (type) {
        TowerType.KUNAI, TowerType.POISON_LANTERN, TowerType.ARMOR_BREAKER, TowerType.FOXFIRE, TowerType.SUSANOO -> cx - s * 0.04f
        else -> cx
    }
    val eyeY = when (type) {
        TowerType.LUCKY_CAT -> cy - s * 0.08f
        TowerType.FROST_ORB -> cy - s * 0.01f
        else -> cy - s * 0.02f
    }
    val mood = when (type) {
        TowerType.KUNAI, TowerType.TALISMAN, TowerType.LIGHTNING_PILLAR, TowerType.SOLAR_BEAM -> EmojiMood.SPARKLE_HAPPY
        TowerType.GALE_FAN, TowerType.FROST_ORB -> EmojiMood.BEAMING_SUN
        TowerType.FLAME_CANNON, TowerType.METEOR_MORTAR, TowerType.SUSANOO -> EmojiMood.COOL_SHADES
        TowerType.POISON_LANTERN, TowerType.FOXFIRE -> EmojiMood.CHEEKY_WINK
        TowerType.ARMOR_BREAKER -> EmojiMood.FIERCE_CUTE
        TowerType.BLIZZARD -> EmojiMood.FROSTY_CHILL
        TowerType.LUCKY_CAT -> EmojiMood.KITTY_JOY
        TowerType.HEALER_BELL -> EmojiMood.BEAMING_SUN
    }
    drawEmojiFace(faceCx, eyeY, s, mood, tick, hasWhiteEyeSclera = (type == TowerType.FROST_ORB))
}

internal fun DrawScope.drawMonsterFancy(
    cx: Float,
    cy: Float,
    tilePx: Float,
    m: Monster,
    tick: Long,
    monsterSprite: ImageBitmap? = null,
    mutantSprite: ImageBitmap? = null,
    eliteSprite: ImageBitmap? = null,
    bossSprite: ImageBitmap? = null
) {
    val boss = m.bossType
    val r = tilePx * (if (boss != null) 0.60f else m.kind.radiusRatio * 1.18f)
    val bounceWave = sin(tick * 0.18 + m.id * 1.7).toFloat()
    val airArc = abs(bounceWave)
    val hop = airArc * tilePx * (if (boss != null) 0.08f else 0.16f)
    val cyHop = cy - hop

    val hitWobble = if (m.hitFlash > 0f) sin(m.hitFlash * 16f) * 0.17f * m.hitFlash else 0f
    val jellySquash = (if (airArc < 0.35f) 1.14f - airArc * 0.40f else 1.0f - (airArc - 0.35f) * 0.17f) + hitWobble
    val shadowScale = (1f - airArc * 0.24f).coerceIn(0.68f, 1.05f)

    // Dynamic contact shadow
    drawOval(
        color = SoftShadow,
        topLeft = Offset(cx - r * 0.88f * shadowScale, cy + r * 0.48f),
        size = Size(r * 1.76f * shadowScale, r * 0.42f * shadowScale)
    )

    // Boss menacing aura ring OR Golden Treasure Bunny aura!
    if (boss != null) {
        val pulse = (sin(tick * 0.14) * 0.5 + 0.5).toFloat()
        drawCircle(color = Color(boss.ringHex).copy(alpha = 0.68f), radius = r * (1.28f + 0.14f * pulse), center = Offset(cx, cyHop), style = Stroke(width = 3.2f))
    } else if (m.isTreasure) {
        val pulse = (sin(tick * 0.26) * 0.5 + 0.5).toFloat()
        drawCircle(color = Color(0xFFFFD84D).copy(alpha = 0.40f + 0.35f * pulse), radius = r * (1.36f + 0.20f * pulse), center = Offset(cx, cyHop))
        drawCircle(color = Color(0xFFEC4899).copy(alpha = 0.85f), radius = r * (1.22f + 0.12f * pulse), center = Offset(cx, cyHop), style = Stroke(width = 3.0f))
    }

    val isHit = m.hitFlash > 0.22f
    val isFrozen = m.freezeTimer > 0f
    val isStunned = m.stunTimer > 0f

    var usedCustomSprite = false
    scale(scaleX = jellySquash * 1.035f, scaleY = (1f / jellySquash) * 1.035f, pivot = Offset(cx, cyHop + r * 0.62f)) {
        val zombieIndex = when {
            m.isRottingBrute -> 7
            m.isZombieScreamer -> 6
            m.kind == MonsterKind.NORMAL -> 0
            m.kind == MonsterKind.FAST -> 1
            m.kind == MonsterKind.SHIELDED -> 2
            m.kind == MonsterKind.ELITE -> 3
            m.kind == MonsterKind.ARMORED -> 4
            m.kind == MonsterKind.SWARM -> 5
            else -> 6
        }
        val mutantColumn = when {
            m.isZombieExploder -> 0
            m.isZombieBroodmother -> 1
            m.isZombieArmoredKing -> 2
            else -> -1
        }
        val isZombieBoss = m.isZombieInfected && (boss != null || m.kind == MonsterKind.BOSS)
        val isZombieElite = m.isZombieInfected && m.kind == MonsterKind.ELITE && boss == null
        if (mutantSprite != null && mutantColumn >= 0 && m.isZombieInfected && boss == null) {
            // 3x3 atlas: columns are mutant types, rows are idle/walk animation frames.
            val frame = ((tick / 8L) % 3L).toInt()
            val drawW = r * 2.75f
            val drawH = r * 3.65f
            drawImage(
                image = mutantSprite,
                srcOffset = IntOffset(mutantColumn * 32, frame * 32),
                srcSize = IntSize(32, 32),
                dstOffset = IntOffset((cx - drawW / 2f).toInt(), (cyHop - drawH * 0.57f).toInt()),
                dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1))
            )
            usedCustomSprite = true
        } else if (isZombieBoss && bossSprite != null) {
            val drawW = r * 3.35f
            val drawH = r * 3.35f
            drawImage(
                image = bossSprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(bossSprite.width, bossSprite.height),
                dstOffset = IntOffset((cx - drawW / 2f).toInt(), (cyHop - drawH * 0.58f).toInt()),
                dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1))
            )
            usedCustomSprite = true
        } else if (isZombieElite && eliteSprite != null) {
            val drawW = r * 3.15f
            val drawH = r * 3.15f
            drawImage(
                image = eliteSprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(eliteSprite.width, eliteSprite.height),
                dstOffset = IntOffset((cx - drawW / 2f).toInt(), (cyHop - drawH * 0.58f).toInt()),
                dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1))
            )
            usedCustomSprite = true
        } else if (monsterSprite != null && m.isZombieInfected && boss == null) {
            val cellW = monsterSprite.width / 4
            val cellH = monsterSprite.height / 2
            val col = zombieIndex % 4
            val row = zombieIndex / 4
            val drawW = r * 2.75f
            val drawH = r * 3.65f
            drawImage(
                image = monsterSprite,
                srcOffset = IntOffset(col * cellW, row * cellH),
                srcSize = IntSize(cellW, cellH),
                dstOffset = IntOffset((cx - drawW / 2f).toInt(), (cyHop - drawH * 0.57f).toInt()),
                dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1))
            )
            usedCustomSprite = true
        } else if (boss != null) {
            drawBoss3dEmoji(cx, cyHop, r, boss, tick, isHit, isFrozen)
        } else {
            drawMonsterKind3dEmoji(cx, cyHop, r, m.kind, tick, isHit, isFrozen)
        }
        if (m.isTreasure) {
            towerBadgePaint.textSize = (tilePx * 0.42f).coerceIn(18f, 38f)
            drawContext.canvas.nativeCanvas.drawText("🎁", cx, cyHop - r * 0.88f, towerBadgePaint)
        }

        val mood = when {
            isHit -> EmojiMood.WINCE_HIT
            isStunned -> EmojiMood.STUNNED
            isFrozen -> EmojiMood.FROSTY_CHILL
            boss != null -> EmojiMood.FIERCE_CUTE
            else -> when (m.kind) {
                MonsterKind.NORMAL -> EmojiMood.SPARKLE_HAPPY
                MonsterKind.FAST -> EmojiMood.BEAMING_SUN
                MonsterKind.ARMORED -> EmojiMood.FIERCE_CUTE
                MonsterKind.SHIELDED -> EmojiMood.SPARKLE_HAPPY
                MonsterKind.SWARM -> EmojiMood.CHEEKY_WINK
                MonsterKind.ELITE -> EmojiMood.FIERCE_CUTE
                MonsterKind.BOSS -> EmojiMood.FIERCE_CUTE
            }
        }
        if (!usedCustomSprite) {
            val faceY = if (m.kind == MonsterKind.ARMORED && boss == null) cyHop + r * 0.10f else cyHop - r * 0.04f
            val faceScale = if (m.kind == MonsterKind.ARMORED && boss == null) r * 2.0f else r * 2.55f
            drawEmojiFace(cx, faceY, faceScale, mood, tick + m.id * 11L, hasWhiteEyeSclera = (boss != null || m.kind == MonsterKind.SHIELDED || m.kind == MonsterKind.ELITE))
        }
    }

    // Stunned spinning stars
    if (isStunned) {
        for (i in 0 until 3) {
            val ang = tick * 0.25f + i * (2f * PI.toFloat() / 3f)
            drawEmojiSphere(cx + cos(ang) * r * 0.62f, cyHop - r * 0.92f + sin(ang) * r * 0.18f, r * 0.14f, Color(0xFFFFD84D), Color.White)
        }
    }

    // Zombie elite telegraphs: each mutation has a distinct readable battlefield tell.
    if (m.isZombieExploder && boss == null) {
        val pulse = (sin(tick * 0.30) * 0.5 + 0.5).toFloat()
        val danger = Color(0xFFFF7043)
        drawCircle(color = danger.copy(alpha = 0.10f + pulse * 0.12f), radius = r * (1.42f + pulse * 0.10f), center = Offset(cx, cyHop))
        drawCircle(color = danger.copy(alpha = 0.55f + pulse * 0.35f), radius = r * (1.42f + pulse * 0.10f), center = Offset(cx, cyHop), style = Stroke(width = (2.0f + pulse * 1.8f).coerceAtLeast(1.5f)))
        towerBadgePaint.color = android.graphics.Color.rgb(255, 224, 180)
        towerBadgePaint.textSize = (r * 0.72f).coerceIn(16f, 30f)
        towerBadgePaint.textAlign = android.graphics.Paint.Align.CENTER
        drawContext.canvas.nativeCanvas.drawText("!", cx, cyHop - r * 1.30f, towerBadgePaint)
        towerBadgePaint.textAlign = android.graphics.Paint.Align.LEFT
    }
    if (m.isZombieBroodmother && boss == null) {
        val pulse = (sin(tick * 0.18) * 0.5 + 0.5).toFloat()
        drawCircle(color = Color(0xFFD8A4E8).copy(alpha = 0.10f + pulse * 0.10f), radius = r * 1.32f, center = Offset(cx, cyHop))
        drawCircle(color = Color(0xFFD8A4E8).copy(alpha = 0.45f + pulse * 0.30f), radius = r * 1.32f, center = Offset(cx, cyHop), style = Stroke(width = 2.4f))
        towerBadgePaint.color = android.graphics.Color.WHITE
        towerBadgePaint.textSize = (r * 0.52f).coerceIn(12f, 22f)
        towerBadgePaint.textAlign = android.graphics.Paint.Align.CENTER
        val hatchStatus = when {
            m.stunTimer > 0f || m.freezeTimer > 0f -> "打断中"
            m.zombieBroodHatches >= 3 -> "已孵化"
            else -> "孵化 " + String.format(java.util.Locale.ROOT, "%.1f", m.zombieBroodCooldown.coerceAtLeast(0f)) + "s"
        }
        drawContext.canvas.nativeCanvas.drawText("卵 " + m.zombieBroodHatches + "/3 · " + hatchStatus, cx, cyHop - r * 1.28f, towerBadgePaint)
        towerBadgePaint.textAlign = android.graphics.Paint.Align.LEFT
    }
    // The king's purple guard aura is also shown on every ally currently protected by it.
    if (m.damageReductionTimer > 0f && m.bossType == null && !m.isZombieArmoredKing) {
        val pulse = (sin(tick * 0.22) * 0.5 + 0.5).toFloat()
        val guardColor = Color(0xFFB8A6FF)
        drawCircle(color = guardColor.copy(alpha = 0.08f + pulse * 0.07f), radius = r * 1.22f, center = Offset(cx, cyHop))
        drawCircle(color = guardColor.copy(alpha = 0.38f + pulse * 0.25f), radius = r * 1.22f, center = Offset(cx, cyHop), style = Stroke(width = 2.0f))
    }
    if (m.isZombieArmoredKing && boss == null) {
        val kingColor = Color(0xFFB8A6FF)
        val active = m.damageReductionTimer > 0f
        val pulse = (sin(tick * 0.20) * 0.5 + 0.5).toFloat()
        drawCircle(color = kingColor.copy(alpha = if (active) 0.12f + pulse * 0.10f else 0.06f), radius = r * (if (active) 1.72f else 1.38f), center = Offset(cx, cyHop))
        drawCircle(color = kingColor.copy(alpha = if (active) 0.78f else 0.42f), radius = r * (if (active) 1.72f else 1.38f), center = Offset(cx, cyHop), style = Stroke(width = if (active) 4.0f else 2.0f))
        towerBadgePaint.color = android.graphics.Color.rgb(225, 215, 255)
        towerBadgePaint.textSize = (r * 0.62f).coerceIn(14f, 26f)
        towerBadgePaint.textAlign = android.graphics.Paint.Align.CENTER
        drawContext.canvas.nativeCanvas.drawText(if (active) "♛" else "👑", cx, cyHop - r * 1.34f, towerBadgePaint)
        towerBadgePaint.textAlign = android.graphics.Paint.Align.LEFT
    }

    // One clear shield outline only; the stacked bars below carry the exact shield types.
    val shieldOutline = when {
        m.trueShield > 0.0 -> Color(0xFFFDE68A)
        m.magicShield > 0.0 -> Color(0xFF7DD3FC)
        m.physShield > 0.0 -> Color(0xFFE2E8F0)
        else -> null
    }
    if (shieldOutline != null) {
        drawCircle(color = shieldOutline.copy(alpha = 0.12f), radius = r * 1.16f, center = Offset(cx, cyHop))
        drawCircle(color = shieldOutline, radius = r * 1.16f, center = Offset(cx, cyHop), style = Stroke(width = 2.6f))
    }
    if (m.hitShield > 0) {
        drawCircle(color = Color(0xFF9333EA).copy(alpha = 0.20f), radius = r * 1.34f, center = Offset(cx, cyHop))
        drawCircle(color = Color(0xFFE9D5FF), radius = r * 1.34f, center = Offset(cx, cyHop), style = Stroke(width = 3.0f))
        val hx = cx
        val hy = cyHop + r * 0.96f
        val hr = (r * 0.34f).coerceAtLeast(10f)
        drawCircle(color = Color(0xFF581C87), radius = hr, center = Offset(hx, hy))
        drawCircle(color = Color(0xFFE9D5FF), radius = hr, center = Offset(hx, hy), style = Stroke(width = 1.6f))
        towerBadgePaint.color = android.graphics.Color.WHITE
        towerBadgePaint.textSize = (hr * 1.15f).coerceIn(11f, 20f)
        drawContext.canvas.nativeCanvas.drawText("${m.hitShield}", hx, hy + hr * 0.40f, towerBadgePaint)
    }
    if (m.shield > 0.0) {
        drawCandyGloss(cx, cyHop, r * 1.14f, alpha = 0.45f)
    }

    // Status indicators (3D emoji-sized droplets with stack counts)
    if (m.burnTimer > 0f && m.burnStacks > 0) {
        val bx = cx - r * 0.58f
        val by = cyHop - r * 0.58f
        val sr = r * 0.22f
        drawEmojiSphere(bx, by, sr, Color(0xFFFF6B35), Color(0xFFFFE066))
        if (m.burnStacks > 1) {
            towerBadgePaint.color = android.graphics.Color.WHITE
            towerBadgePaint.textSize = (sr * 1.5f).coerceIn(11f, 22f)
            drawContext.canvas.nativeCanvas.drawText("${m.burnStacks}", bx, by + sr * 0.52f, towerBadgePaint)
        }
    }
    if (m.poisonTimer > 0f && m.poisonStacks > 0) {
        val px = cx + r * 0.58f
        val py = cyHop - r * 0.58f
        val sr = r * 0.22f
        drawEmojiSphere(px, py, sr, Color(0xFF65A30D), Color(0xFFD9F99D))
        if (m.poisonStacks > 1) {
            towerBadgePaint.color = android.graphics.Color.WHITE
            towerBadgePaint.textSize = (sr * 1.5f).coerceIn(11f, 22f)
            drawContext.canvas.nativeCanvas.drawText("${m.poisonStacks}", px, py + sr * 0.52f, towerBadgePaint)
        }
    }
    if (m.armorShred > 0.05f) drawEmojiSphere(cx, cyHop + r * 0.72f, r * 0.14f, Color(0xFFFFB703), Color.White)

    // Glossy cartoon HP & stacked typed Shield bars (Physical / Magic / True)
    val bw = r * (if (boss != null) 2.50f else 2.35f)
    val bh = if (boss != null) 13f else 10f
    val hpRatio = (m.hp / m.maxHp).toFloat().coerceIn(0f, 1f)
    val barTop = cyHop - r - bh - 7f
    drawGlossyHpBar(cx = cx, topY = barTop, width = bw, height = bh, ratio = hpRatio, isBoss = boss != null, forceAmber = false)

    var nextShieldTop = barTop
    val sbH = if (boss != null) 7f else 6f
    fun drawTypedShieldBar(cur: Double, maxVal: Double, c1: Color, c2: Color) {
        if (cur > 0.0 && maxVal > 0.0) {
            val sr = (cur / maxVal).toFloat().coerceIn(0f, 1f)
            nextShieldTop -= (sbH + 2.2f)
            drawRoundRect(color = Color(0xEE111827), topLeft = Offset(cx - bw / 2f - 1f, nextShieldTop - 1f), size = Size(bw + 2f, sbH + 2f), cornerRadius = CornerRadius((sbH + 2f) / 2f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - bw / 2f, nextShieldTop), size = Size(bw, sbH), cornerRadius = CornerRadius(sbH / 2f, sbH / 2f))
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(c1, c2)),
                topLeft = Offset(cx - bw / 2f + 1f, nextShieldTop + 1f),
                size = Size(((bw - 2f) * sr).coerceAtLeast(0f), (sbH - 2f).coerceAtLeast(1.5f)),
                cornerRadius = CornerRadius(sbH / 2f, sbH / 2f)
            )
        }
    }
    drawTypedShieldBar(m.physShield, m.maxPhysShield, Color(0xFF94A3B8), Color(0xFFF1F5F9))
    drawTypedShieldBar(m.magicShield, m.maxMagicShield, Color(0xFF0EA5E9), Color(0xFFBAE6FD))
    drawTypedShieldBar(m.trueShield, m.maxTrueShield, Color(0xFFF59E0B), Color(0xFFFEF08A))

    if (m.affixes.isNotEmpty() && boss == null) {
        val startX = cx - (m.affixes.size - 1) * 4.5f
        m.affixes.forEachIndexed { idx, af ->
            drawEmojiSphere(startX + idx * 9f, cyHop + r + 5.5f, 4.0f, Color(af.colorHex), Color.White)
        }
    }
}

private fun DrawScope.drawMonsterKind3dEmoji(
    cx: Float,
    cy: Float,
    r: Float,
    kind: MonsterKind,
    tick: Long,
    isHit: Boolean,
    isFrozen: Boolean
) {
    fun tint(base: Color) = when {
        isHit -> Color.White
        isFrozen -> lerp(base, Color(0xFF72D5FF), 0.55f)
        else -> base
    }
    // Tiny jelly arms and rounded feet give every little enemy a readable toy silhouette.
    val limbBase = when (kind) {
        MonsterKind.NORMAL -> Color(0xFFFF6699)
        MonsterKind.FAST -> Color(0xFF2EC47A)
        MonsterKind.ARMORED -> Color(0xFF475569)
        MonsterKind.SHIELDED -> Color(0xFF0EA5E9)
        MonsterKind.SWARM -> Color(0xFFFF595E)
        MonsterKind.ELITE -> Color(0xFFEF233C)
        MonsterKind.BOSS -> Color(kind.bodyHex)
    }
    val limbLight = lerp(limbBase, Color.White, 0.58f)
    drawEmojiOval(cx - r * 0.86f, cy + r * 0.28f, r * 0.25f, r * 0.17f, tint(limbBase), limbLight)
    drawEmojiOval(cx + r * 0.86f, cy + r * 0.28f, r * 0.25f, r * 0.17f, tint(limbBase), limbLight)
    drawEmojiOval(cx - r * 0.38f, cy + r * 0.78f, r * 0.23f, r * 0.16f, tint(limbBase), limbLight)
    drawEmojiOval(cx + r * 0.38f, cy + r * 0.78f, r * 0.23f, r * 0.16f, tint(limbBase), limbLight)
    when (kind) {
        MonsterKind.NORMAL -> { // 🍡粉泥怪: Strawberry mochi dome emoji
            drawEmojiOval(cx, cy + r * 0.06f, r * 1.04f, r * 0.94f, tint(Color(0xFFFF6699)), Color(0xFFFFD6E5), Color(0xFFC92A63))
        }
        MonsterKind.FAST -> { // 🐰闪电兔: Mint turbo bunny emoji with floppy 3D ears
            val earWiggle = sin(tick * 0.25).toFloat() * 8f
            rotate(-14f + earWiggle, Offset(cx - r * 0.36f, cy - r * 0.65f)) {
                drawEmojiOval(cx - r * 0.36f, cy - r * 1.05f, r * 0.22f, r * 0.48f, tint(Color(0xFF34D399)), Color(0xFFA7F3D0), Color(0xFF047857))
                drawEmojiOval(cx - r * 0.36f, cy - r * 1.02f, r * 0.11f, r * 0.30f, Color(0xFFFF9EBB), Color(0xFFFFE5EE), glossAlpha = 0.2f)
            }
            rotate(14f - earWiggle, Offset(cx + r * 0.36f, cy - r * 0.65f)) {
                drawEmojiOval(cx + r * 0.36f, cy - r * 1.05f, r * 0.22f, r * 0.48f, tint(Color(0xFF34D399)), Color(0xFFA7F3D0), Color(0xFF047857))
                drawEmojiOval(cx + r * 0.36f, cy - r * 1.02f, r * 0.11f, r * 0.30f, Color(0xFFFF9EBB), Color(0xFFFFE5EE), glossAlpha = 0.2f)
            }
            drawEmojiSphere(cx, cy, r * 0.96f, tint(Color(0xFF2EC47A)), Color(0xFFA7F3D0), Color(0xFF065F46))
            drawEmojiSphere(cx + r * 0.64f, cy - r * 0.05f, r * 0.20f, Color(0xFFFFD84D), Color.White)
        }
        MonsterKind.ARMORED -> { // 🐢铁甲龟: Plump emerald-steel armored turtle emoji
            drawEmojiOval(cx, cy - r * 0.12f, r * 1.08f, r * 0.90f, tint(Color(0xFF475569)), Color(0xFFCBD5E1), Color(0xFF1E293B))
            // Golden shell spikes
            listOf(-0.62f to -0.62f, 0f to -0.92f, 0.62f to -0.62f).forEach { (ox, oy) ->
                drawEmojiSphere(cx + r * ox, cy + r * oy, r * 0.19f, Color(0xFFFFC300), Color(0xFFFFF59D))
            }
            drawEmojiOval(cx, cy + r * 0.22f, r * 0.78f, r * 0.62f, tint(Color(0xFF4ADE80)), Color(0xFFDCFCE7), Color(0xFF15803D))
        }
        MonsterKind.SHIELDED -> { // 🫧泡泡怪: Glossy aqua jelly inside iridescent soap bubble
            drawEmojiSphere(cx, cy + r * 0.04f, r * 0.74f, tint(Color(0xFF0EA5E9)), Color(0xFFBAE6FD), Color(0xFF0369A1))
            drawCircle(color = Color(0x3838BDF8), radius = r * 1.08f, center = Offset(cx, cy))
            drawCircle(color = Color(0xCCBAE6FD), radius = r * 1.08f, center = Offset(cx, cy), style = Stroke(width = (r * 0.10f).coerceAtLeast(2.0f)))
            drawCandyGloss(cx, cy, r * 1.04f, alpha = 0.85f)
        }
        MonsterKind.SWARM -> { // 🦇小飞鼠: Flapping golden-winged berry bat-squirrel emoji
            val flap = sin(tick * 0.45 + cx).toFloat() * 16f
            rotate(-18f + flap, Offset(cx - r * 0.62f, cy)) {
                drawEmojiOval(cx - r * 1.02f, cy, r * 0.48f, r * 0.25f, tint(Color(0xFFFFC300)), Color(0xFFFFF59D), Color(0xFFB45309))
            }
            rotate(18f - flap, Offset(cx + r * 0.62f, cy)) {
                drawEmojiOval(cx + r * 1.02f, cy, r * 0.48f, r * 0.25f, tint(Color(0xFFFFC300)), Color(0xFFFFF59D), Color(0xFFB45309))
            }
            drawEmojiOval(cx - r * 0.46f, cy - r * 0.72f, r * 0.24f, r * 0.30f, tint(Color(0xFFFF595E)), Color(0xFFFFB5B8))
            drawEmojiOval(cx + r * 0.46f, cy - r * 0.72f, r * 0.24f, r * 0.30f, tint(Color(0xFFFF595E)), Color(0xFFFFB5B8))
            drawEmojiSphere(cx, cy, r * 0.94f, tint(Color(0xFFFF595E)), Color(0xFFFFCAD4), Color(0xFF9F1239))
        }
        MonsterKind.ELITE -> { // 👹尖角王: Crimson oni-devil emoji with curved gold horns
            listOf(-0.48f, 0.48f).forEach { ox ->
                drawEmojiOval(cx + r * ox, cy - r * 0.85f, r * 0.21f, r * 0.34f, Color(0xFFFFC300), Color(0xFFFFF59D), Color(0xFFB45309))
            }
            drawEmojiSphere(cx, cy, r, tint(Color(0xFFEF233C)), Color(0xFFFF9EBB), Color(0xFF880D1E))
        }
        MonsterKind.BOSS -> {
            drawEmojiSphere(cx, cy, r, tint(Color(kind.bodyHex)), Color(0xFFD8B4FE))
        }
    }
    // Soft candy belly patch catches light and makes the round body feel extra squishy.
    val belly = when (kind) {
        MonsterKind.NORMAL -> Color(0xFFFFD6E5)
        MonsterKind.FAST -> Color(0xFFA7F3D0)
        MonsterKind.ARMORED -> Color(0xFFDCFCE7)
        MonsterKind.SHIELDED -> Color(0xFFBAE6FD)
        MonsterKind.SWARM -> Color(0xFFFFCAD4)
        MonsterKind.ELITE -> Color(0xFFFF9EBB)
        MonsterKind.BOSS -> Color(0xFFD8B4FE)
    }
    drawEmojiOval(cx, cy + r * 0.47f, r * 0.34f, r * 0.17f, belly.copy(alpha = 0.78f), Color.White.copy(alpha = 0.84f), glossAlpha = 0.42f)
}

private fun DrawScope.drawBoss3dEmoji(
    cx: Float,
    cy: Float,
    r: Float,
    boss: BossType,
    tick: Long,
    isHit: Boolean,
    isFrozen: Boolean
) {
    fun tint(base: Color) = when {
        isHit -> Color.White
        isFrozen -> lerp(base, Color(0xFF72D5FF), 0.55f)
        else -> base
    }
    val body = tint(Color(boss.bodyHex))
    val light = lerp(body, Color.White, 0.48f)
    val acc = Color(boss.accentHex)

    when (boss) {
        BossType.OROCHI -> { // 🐍👑 剧毒蟒王: Purple serpent + golden 3-prong crown
            listOf(-0.74f, 0.74f).forEach { ox ->
                drawEmojiSphere(cx + r * ox, cy + r * 0.14f, r * 0.36f, body, light)
            }
            drawEmojiSphere(cx, cy, r, body, light)
            listOf(-0.36f, 0f, 0.36f).forEach { ox ->
                drawEmojiSphere(cx + r * ox, cy - r * 0.98f, r * 0.18f, Color(0xFFFFD84D), Color.White)
            }
        }
        BossType.TENGU -> { // 🦅🌪️ 飓风鹰王: Sky eagle + spread teal-gold wings
            val flap = sin(tick * 0.25).toFloat() * 12f
            rotate(-15f + flap, Offset(cx - r * 0.75f, cy)) {
                drawEmojiOval(cx - r * 1.15f, cy, r * 0.55f, r * 0.30f, acc, Color.White)
            }
            rotate(15f - flap, Offset(cx + r * 0.75f, cy)) {
                drawEmojiOval(cx + r * 1.15f, cy, r * 0.55f, r * 0.30f, acc, Color.White)
            }
            drawEmojiSphere(cx, cy, r, body, light)
            drawEmojiOval(cx, cy + r * 0.22f, r * 0.22f, r * 0.16f, Color(0xFFFFC300), Color(0xFFFFF59D))
        }
        BossType.IBARAKI -> { // 🗿🔥 巨岩魔像: Craggy stone golem + lava horns
            listOf(-0.55f, 0.55f).forEach { ox ->
                drawEmojiOval(cx + r * ox, cy - r * 0.85f, r * 0.24f, r * 0.36f, Color(0xFFFF6B35), Color(0xFFFFE066))
            }
            drawEmojiCapsule(Offset(cx - r * 1.02f, cy - r * 0.96f), Size(r * 2.04f, r * 1.92f), r * 0.62f, body, light, Color(0xFF2B2118))
        }
        BossType.YUKI_ONNA -> { // ❄️👸 冰霜女王: Glacier ice queen + crystal crown
            atUnitOrigin(cx, cy, r * 3.1f) {
                drawPath(UNIT_PUFFY_STAR_6, color = Color(0xFF7DD3FC).copy(alpha = 0.65f))
            }
            drawEmojiSphere(cx, cy, r * 0.96f, body, Color(0xFFE0F7FA))
            drawEmojiSphere(cx, cy - r * 0.98f, r * 0.22f, Color(0xFFA5F3FC), Color.White)
        }
        BossType.SHUTEN -> { // 🦏🔥 烈焰犀王: Scarlet flame rhino + giant golden horn
            drawEmojiSphere(cx, cy, r, body, Color(0xFFFF9E9E))
            drawEmojiOval(cx, cy - r * 0.92f, r * 0.22f, r * 0.42f, Color(0xFFFFD84D), Color.White)
            drawEmojiSphere(cx - r * 0.65f, cy - r * 0.45f, r * 0.22f, Color(0xFFFF8800), Color(0xFFFFE066))
            drawEmojiSphere(cx + r * 0.65f, cy - r * 0.45f, r * 0.22f, Color(0xFFFF8800), Color(0xFFFFE066))
        }
        BossType.TAMAMO -> { // 🦊✨ 幻影狐王: Crimson nine-tail kitsune + puffy fox ears
            listOf(-0.56f, 0.56f).forEach { ox ->
                drawEmojiOval(cx + r * ox, cy - r * 0.88f, r * 0.26f, r * 0.40f, body, light)
                drawCircle(Color(0xFFFFD166), r * 0.12f, Offset(cx + r * ox, cy - r * 0.82f))
            }
            drawEmojiSphere(cx, cy, r, body, Color(0xFFFFB3C6))
        }
        BossType.ARAKAWA -> { // 🐋🌊 深海巨鲸: Ocean whale lord + water spout crown
            drawEmojiOval(cx - r * 0.26f, cy - r * 1.02f, r * 0.18f, r * 0.24f, Color(0xFF7DD3FC), Color.White)
            drawEmojiOval(cx + r * 0.26f, cy - r * 1.02f, r * 0.18f, r * 0.24f, Color(0xFF7DD3FC), Color.White)
            drawEmojiSphere(cx, cy, r, body, Color(0xFFBAE6FD))
            drawEmojiOval(cx, cy + r * 0.36f, r * 0.72f, r * 0.34f, Color(0xFFE0F7FA), Color.White)
        }
    }
}

private fun DrawScope.drawEmojiSphere(
    cx: Float,
    cy: Float,
    r: Float,
    baseColor: Color,
    lightColor: Color = lerp(baseColor, Color.White, 0.54f),
    rimTint: Color = lerp(baseColor, Color(0xFF1F122B), 0.38f),
    glossAlpha: Float = 0.90f
) {
    // Deep translucent jelly rim with a tiny downward weight.
    drawCircle(color = rimTint.copy(alpha = 0.92f), radius = r, center = Offset(cx, cy + r * 0.035f))
    // Radial light travels through the candy instead of sitting on a flat painted surface.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                lightColor.copy(alpha = 0.98f),
                lerp(baseColor, lightColor, 0.58f).copy(alpha = 0.98f),
                baseColor,
                lerp(baseColor, rimTint, 0.34f)
            ),
            center = Offset(cx - r * 0.28f, cy - r * 0.34f),
            radius = r * 1.42f
        ),
        radius = r * 0.965f,
        center = Offset(cx, cy)
    )
    // Internal lower refraction and a soft colored edge.
    drawOval(
        brush = Brush.verticalGradient(
            listOf(Color.Transparent, rimTint.copy(alpha = 0.24f), rimTint.copy(alpha = 0.48f))
        ),
        topLeft = Offset(cx - r * 0.72f, cy + r * 0.28f),
        size = Size(r * 1.44f, r * 0.58f)
    )
    drawCircle(
        color = lightColor.copy(alpha = 0.24f),
        radius = r * 0.90f,
        center = Offset(cx - r * 0.035f, cy - r * 0.055f),
        style = Stroke(width = (r * 0.045f).coerceIn(1f, 2.6f))
    )
    if (glossAlpha > 0.05f) drawCandyGloss(cx, cy, r, glossAlpha)
}

internal fun DrawScope.drawEmojiOval(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    baseColor: Color,
    lightColor: Color = lerp(baseColor, Color.White, 0.54f),
    rimTint: Color = lerp(baseColor, Color(0xFF1F122B), 0.36f),
    glossAlpha: Float = 0.72f
) {
    drawOval(color = rimTint.copy(alpha = 0.94f), topLeft = Offset(cx - rx, cy - ry + ry * 0.055f), size = Size(rx * 2f, ry * 2f))
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(lightColor.copy(alpha = 0.98f), lerp(baseColor, lightColor, 0.56f), baseColor, lerp(baseColor, rimTint, 0.30f)),
            center = Offset(cx - rx * 0.30f, cy - ry * 0.38f),
            radius = kotlin.math.max(rx, ry) * 1.42f
        ),
        topLeft = Offset(cx - rx * 0.96f, cy - ry * 0.96f),
        size = Size(rx * 1.92f, ry * 1.92f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(Color.Transparent, rimTint.copy(alpha = 0.20f), rimTint.copy(alpha = 0.40f))),
        topLeft = Offset(cx - rx * 0.70f, cy + ry * 0.34f),
        size = Size(rx * 1.40f, ry * 0.48f)
    )
    if (glossAlpha > 0.05f) drawCandyGloss(cx, cy, kotlin.math.min(rx, ry), glossAlpha)
}

private fun DrawScope.drawEmojiCapsule(
    topLeft: Offset,
    size: Size,
    cornerR: Float,
    baseColor: Color,
    lightColor: Color = lerp(baseColor, Color.White, 0.54f),
    rimTint: Color = lerp(baseColor, Color(0xFF1F122B), 0.35f)
) {
    val cr = CornerRadius(cornerR, cornerR)
    drawRoundRect(color = rimTint, topLeft = Offset(topLeft.x, topLeft.y + size.height * 0.055f), size = size, cornerRadius = cr)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(lightColor.copy(alpha = 0.98f), lerp(baseColor, lightColor, 0.55f), baseColor, lerp(baseColor, rimTint, 0.34f)),
            center = Offset(topLeft.x + size.width * 0.28f, topLeft.y + size.height * 0.18f),
            radius = kotlin.math.max(size.width, size.height) * 1.18f
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = cr
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, rimTint.copy(alpha = 0.20f), rimTint.copy(alpha = 0.38f))),
        topLeft = Offset(topLeft.x + size.width * 0.04f, topLeft.y + size.height * 0.56f),
        size = Size(size.width * 0.92f, size.height * 0.39f),
        cornerRadius = cr
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.54f),
        topLeft = Offset(topLeft.x + size.width * 0.14f, topLeft.y + size.height * 0.075f),
        size = Size(size.width * 0.52f, (size.height * 0.13f).coerceAtLeast(2.2f)),
        cornerRadius = CornerRadius(cornerR, cornerR)
    )
    drawRoundRect(color = lightColor.copy(alpha = 0.30f), topLeft = topLeft, size = size, cornerRadius = cr, style = Stroke(width = 1.2f))
}

private fun DrawScope.drawEmojiPathShape(
    cx: Float,
    cy: Float,
    s: Float,
    unitPath: Path,
    baseColor: Color,
    lightColor: Color,
    rimTint: Color
) {
    atUnitOrigin(cx, cy + s * 0.02f, s) {
        drawPath(unitPath, color = rimTint)
    }
    atUnitOrigin(cx, cy, s * 0.96f) {
        drawPath(unitPath, color = baseColor)
    }
    atUnitOrigin(cx - s * 0.02f, cy - s * 0.03f, s * 0.72f) {
        drawPath(unitPath, color = lerp(baseColor, lightColor, 0.62f))
    }
}

private fun DrawScope.drawCandyGloss(
    cx: Float,
    cy: Float,
    r: Float,
    alpha: Float = 0.90f
) {
    // Broad softbox reflection.
    rotate(degrees = -32f, pivot = Offset(cx - r * 0.34f, cy - r * 0.43f)) {
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = alpha * 0.96f), Color.White.copy(alpha = alpha * 0.42f), Color.Transparent)
            ),
            topLeft = Offset(cx - r * 0.61f, cy - r * 0.58f),
            size = Size(r * 0.58f, r * 0.30f)
        )
    }
    // A pair of tiny pin lights makes the surface read as wet, rounded gel.
    drawCircle(color = Color.White.copy(alpha = alpha * 0.92f), radius = (r * 0.095f).coerceAtLeast(1.8f), center = Offset(cx - r * 0.62f, cy - r * 0.18f))
    drawCircle(color = Color.White.copy(alpha = alpha * 0.58f), radius = (r * 0.045f).coerceAtLeast(1.1f), center = Offset(cx - r * 0.42f, cy - r * 0.02f))
    // Curved-looking lower bounce highlight.
    drawOval(
        color = Color.White.copy(alpha = alpha * 0.20f),
        topLeft = Offset(cx - r * 0.34f, cy + r * 0.56f),
        size = Size(r * 0.68f, r * 0.12f)
    )
}

/** Expressive Apple/Fluent-Emoji-style face renderer used by both Towers and Monsters! */
internal fun DrawScope.drawEmojiFace(
    cx: Float,
    eyeY: Float,
    s: Float,
    mood: EmojiMood,
    tick: Long,
    hasWhiteEyeSclera: Boolean = false
) {
    val blinking = tick > 0L && (tick % 115L) in 0L..4L
    val eyeSpread = s * 0.105f
    val eyeR = (s * 0.056f).coerceAtLeast(2.0f)
    val ink = Color(0xFF331D15)
    val sw = (s * 0.028f).coerceAtLeast(1.3f)

    // Rosy 3D gradient-like blush cheeks
    val cheekY = eyeY + s * 0.070f
    drawOval(color = Color(0xFFFF6B9E).copy(alpha = 0.56f), topLeft = Offset(cx - eyeSpread - s * 0.082f, cheekY - s * 0.028f), size = Size(s * 0.102f, s * 0.056f))
    drawOval(color = Color(0xFFFF6B9E).copy(alpha = 0.56f), topLeft = Offset(cx + eyeSpread - s * 0.020f, cheekY - s * 0.028f), size = Size(s * 0.102f, s * 0.056f))

    when {
        mood == EmojiMood.WINCE_HIT -> {
            // Cute "> <" wince when hit!
            drawLine(ink, Offset(cx - eyeSpread - s * 0.035f, eyeY - s * 0.028f), Offset(cx - eyeSpread + s * 0.028f, eyeY), sw, StrokeCap.Round)
            drawLine(ink, Offset(cx - eyeSpread + s * 0.028f, eyeY), Offset(cx - eyeSpread - s * 0.035f, eyeY + s * 0.028f), sw, StrokeCap.Round)
            drawLine(ink, Offset(cx + eyeSpread + s * 0.035f, eyeY - s * 0.028f), Offset(cx + eyeSpread - s * 0.028f, eyeY), sw, StrokeCap.Round)
            drawLine(ink, Offset(cx + eyeSpread - s * 0.028f, eyeY), Offset(cx + eyeSpread + s * 0.035f, eyeY + s * 0.028f), sw, StrokeCap.Round)
            drawCircle(ink, s * 0.034f, Offset(cx, eyeY + s * 0.082f))
        }
        mood == EmojiMood.STUNNED -> {
            // Cute "x x" dizzy stunned emoji!
            listOf(-eyeSpread, eyeSpread).forEach { ox ->
                val d = s * 0.032f
                drawLine(ink, Offset(cx + ox - d, eyeY - d), Offset(cx + ox + d, eyeY + d), sw, StrokeCap.Round)
                drawLine(ink, Offset(cx + ox + d, eyeY - d), Offset(cx + ox - d, eyeY + d), sw, StrokeCap.Round)
            }
            drawOval(color = ink, topLeft = Offset(cx - s * 0.035f, eyeY + s * 0.068f), size = Size(s * 0.070f, s * 0.040f))
        }
        mood == EmojiMood.COOL_SHADES -> {
            // 😎 3D Glossy Sunglasses!
            drawLine(ink, Offset(cx - s * 0.17f, eyeY), Offset(cx + s * 0.17f, eyeY), sw * 1.1f, StrokeCap.Round)
            listOf(-eyeSpread, eyeSpread).forEach { ox ->
                val lx = cx + ox - s * 0.072f
                val ly = eyeY - s * 0.044f
                drawRoundRect(color = Color(0xFF1F1633), topLeft = Offset(lx, ly), size = Size(s * 0.144f, s * 0.092f), cornerRadius = CornerRadius(s * 0.038f, s * 0.038f))
                drawLine(Color.White.copy(alpha = 0.72f), Offset(lx + s * 0.025f, ly + s * 0.070f), Offset(lx + s * 0.065f, ly + s * 0.018f), sw * 0.7f, StrokeCap.Round)
            }
            drawLine(ink, Offset(cx - s * 0.05f, eyeY + s * 0.088f), Offset(cx + s * 0.05f, eyeY + s * 0.072f), sw, StrokeCap.Round)
        }
        blinking || mood == EmojiMood.BEAMING_SUN || mood == EmojiMood.KITTY_JOY -> {
            // 😄 / 😺 Happy arched crescent eyes!
            listOf(-eyeSpread, eyeSpread).forEach { ox ->
                drawLine(ink, Offset(cx + ox - s * 0.040f, eyeY + s * 0.012f), Offset(cx + ox, eyeY - s * 0.028f), sw * 1.1f, StrokeCap.Round)
                drawLine(ink, Offset(cx + ox, eyeY - s * 0.028f), Offset(cx + ox + s * 0.040f, eyeY + s * 0.012f), sw * 1.1f, StrokeCap.Round)
            }
            if (mood == EmojiMood.KITTY_JOY) {
                drawCircle(Color(0xFFFF6B9E), s * 0.024f, Offset(cx, eyeY + s * 0.048f))
                drawLine(ink, Offset(cx - s * 0.046f, eyeY + s * 0.075f), Offset(cx, eyeY + s * 0.102f), sw * 0.9f, StrokeCap.Round)
                drawLine(ink, Offset(cx, eyeY + s * 0.102f), Offset(cx + s * 0.046f, eyeY + s * 0.075f), sw * 0.9f, StrokeCap.Round)
            } else {
                // Big joyful D-grin with pink tongue!
                drawArc(color = ink, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - s * 0.068f, eyeY + s * 0.048f), size = Size(s * 0.136f, s * 0.092f))
                drawArc(color = Color(0xFFFF6B8B), startAngle = 20f, sweepAngle = 140f, useCenter = true, topLeft = Offset(cx - s * 0.042f, eyeY + s * 0.074f), size = Size(s * 0.084f, s * 0.056f))
            }
        }
        mood == EmojiMood.CHEEKY_WINK -> {
            // 😜 Left sparkling eye, right ">" wink, sticking out pink tongue!
            val lc = Offset(cx - eyeSpread, eyeY)
            drawCircle(ink, eyeR, lc)
            drawCircle(Color.White, eyeR * 0.45f, Offset(lc.x - eyeR * 0.28f, lc.y - eyeR * 0.28f))
            drawLine(ink, Offset(cx + eyeSpread + s * 0.036f, eyeY - s * 0.026f), Offset(cx + eyeSpread - s * 0.024f, eyeY), sw * 1.05f, StrokeCap.Round)
            drawLine(ink, Offset(cx + eyeSpread - s * 0.024f, eyeY), Offset(cx + eyeSpread + s * 0.036f, eyeY + s * 0.026f), sw * 1.05f, StrokeCap.Round)
            drawLine(ink, Offset(cx - s * 0.055f, eyeY + s * 0.078f), Offset(cx + s * 0.055f, eyeY + s * 0.078f), sw, StrokeCap.Round)
            drawOval(color = Color(0xFFFF5C8A), topLeft = Offset(cx - s * 0.01f, eyeY + s * 0.075f), size = Size(s * 0.062f, s * 0.066f))
        }
        else -> {
            // Sparkling anime/emoji eyes (with optional white sclera for 💩/Bosses!)
            listOf(-eyeSpread, eyeSpread).forEach { ox ->
                val ec = Offset(cx + ox, eyeY)
                if (hasWhiteEyeSclera) {
                    drawCircle(Color.White, eyeR * 1.25f, ec)
                    drawCircle(ink, eyeR * 0.78f, Offset(ec.x, ec.y + eyeR * 0.06f))
                    drawCircle(Color.White, eyeR * 0.34f, Offset(ec.x - eyeR * 0.24f, ec.y - eyeR * 0.24f))
                } else {
                    drawCircle(if (mood == EmojiMood.FROSTY_CHILL) Color(0xFF1D4E89) else ink, eyeR, ec)
                    drawCircle(Color.White, eyeR * 0.46f, Offset(ec.x - eyeR * 0.28f, ec.y - eyeR * 0.30f))
                    drawCircle(Color.White.copy(alpha = 0.80f), eyeR * 0.21f, Offset(ec.x + eyeR * 0.26f, ec.y + eyeR * 0.26f))
                }
            }
            if (mood == EmojiMood.FIERCE_CUTE) {
                // Cute angled determined brows 😤
                drawLine(ink, Offset(cx - eyeSpread - s * 0.045f, eyeY - s * 0.070f), Offset(cx - eyeSpread + s * 0.036f, eyeY - s * 0.044f), sw, StrokeCap.Round)
                drawLine(ink, Offset(cx + eyeSpread + s * 0.045f, eyeY - s * 0.070f), Offset(cx + eyeSpread - s * 0.036f, eyeY - s * 0.044f), sw, StrokeCap.Round)
                drawLine(ink, Offset(cx - s * 0.045f, eyeY + s * 0.088f), Offset(cx, eyeY + s * 0.068f), sw, StrokeCap.Round)
                drawLine(ink, Offset(cx, eyeY + s * 0.068f), Offset(cx + s * 0.045f, eyeY + s * 0.088f), sw, StrokeCap.Round)
            } else {
                // Sweet "w" / smile mouth
                val mY = eyeY + s * 0.076f
                val mW = s * 0.046f
                drawLine(ink, Offset(cx - mW, mY - s * 0.01f), Offset(cx, mY + s * 0.024f), sw * 0.9f, StrokeCap.Round)
                drawLine(ink, Offset(cx, mY + s * 0.024f), Offset(cx + mW, mY - s * 0.01f), sw * 0.9f, StrokeCap.Round)
            }
        }
    }
}

internal fun DrawScope.drawGlossyHpBar(
    cx: Float,
    topY: Float,
    width: Float,
    height: Float,
    ratio: Float,
    isBoss: Boolean,
    forceAmber: Boolean
) {
    val left = cx - width / 2f
    val r = height / 2f
    val pad = (height * 0.17f).coerceIn(1.3f, 2.2f)
    val clamped = ratio.coerceIn(0f, 1f)

    drawRoundRect(color = Color(0x452A1B12), topLeft = Offset(left, topY + 1.5f), size = Size(width, height), cornerRadius = CornerRadius(r, r))
    drawRoundRect(color = CartoonOutline, topLeft = Offset(left, topY), size = Size(width, height), cornerRadius = CornerRadius(r, r))
    drawRoundRect(
        color = Color(0xFF33221C),
        topLeft = Offset(left + pad, topY + pad),
        size = Size((width - pad * 2f).coerceAtLeast(0f), (height - pad * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(r, r)
    )
    val fillW = (width - pad * 2f) * clamped
    val fillH = (height - pad * 2f).coerceAtLeast(1.5f)
    if (fillW > 0.5f) {
        val colors = when {
            isBoss -> listOf(Color(0xFFFF3E55), Color(0xFFFF7849))
            forceAmber -> listOf(Color(0xFFFFAA00), Color(0xFFFFE066))
            clamped > 0.55f -> listOf(Color(0xFF2ECC71), Color(0xFF8FF06E))
            clamped > 0.25f -> listOf(Color(0xFFFF9F1C), Color(0xFFFFDD57))
            else -> listOf(Color(0xFFE63946), Color(0xFFFF758F))
        }
        drawRoundRect(
            brush = Brush.horizontalGradient(colors, startX = left + pad, endX = left + pad + fillW.coerceAtLeast(1f)),
            topLeft = Offset(left + pad, topY + pad),
            size = Size(fillW, fillH),
            cornerRadius = CornerRadius(r, r)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.52f),
            topLeft = Offset(left + pad + 1f, topY + pad + 0.5f),
            size = Size((fillW - 2f).coerceAtLeast(0f), (fillH * 0.36f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(r, r)
        )
    }
    if (isBoss) {
        for (i in 1..3) {
            val nx = left + width * (i / 4f)
            drawLine(color = CartoonOutline.copy(alpha = 0.65f), start = Offset(nx, topY + pad), end = Offset(nx, topY + height - pad), strokeWidth = 1.4f)
        }
    }
}

private fun makeRoundedStarPath(points: Int, outerR: Float, innerR: Float): Path = Path().apply {
    val total = points * 2
    val pts = Array(total) { i ->
        val rad = if (i % 2 == 0) outerR else innerR
        val ang = -PI.toFloat() / 2f + i * (PI.toFloat() / points)
        Offset(cos(ang) * rad, sin(ang) * rad)
    }
    for (i in 0 until total) {
        val prev = pts[(i - 1 + total) % total]
        val curr = pts[i]
        val next = pts[(i + 1) % total]
        val pIn = Offset(curr.x * 0.72f + prev.x * 0.28f, curr.y * 0.72f + prev.y * 0.28f)
        val pOut = Offset(curr.x * 0.72f + next.x * 0.28f, curr.y * 0.72f + next.y * 0.28f)
        if (i == 0) moveTo(pIn.x, pIn.y) else lineTo(pIn.x, pIn.y)
        quadraticTo(curr.x, curr.y, pOut.x, pOut.y)
    }
    close()
}

internal fun DrawScope.drawSunOrbFancy(
    cx: Float,
    cy: Float,
    tilePx: Float,
    orb: SunOrb,
    tick: Long
) {
    val bob = sin(tick * 0.14 + orb.id).toFloat() * tilePx * 0.06f
    val y = cy + bob
    val blinkAlpha = if (orb.life < 2.2f && ((tick / 4L) % 2L == 0L)) 0.48f else 1f
    val coreR = tilePx * 0.29f
    val rayR = tilePx * 0.43f

    drawCircle(color = Color(0xFFFFE066).copy(alpha = 0.36f * blinkAlpha), radius = tilePx * 0.52f, center = Offset(cx, y))
    val baseAngle = tick * 0.05f + orb.id
    for (i in 0 until 8) {
        val ang = baseAngle + i * (PI.toFloat() / 4f)
        drawEmojiSphere(cx + cos(ang) * rayR, y + sin(ang) * rayR, tilePx * 0.088f, Color(0xFFFFB703).copy(alpha = blinkAlpha), Color(0xFFFFF8D6), glossAlpha = 0.4f)
    }
    drawEmojiSphere(cx, y, coreR, Color(0xFFFFD84D).copy(alpha = blinkAlpha), Color(0xFFFFFBE6), Color(0xFFD97706), glossAlpha = 0.90f * blinkAlpha)

    towerBadgePaint.color = android.graphics.Color.argb((255 * blinkAlpha).toInt(), 62, 41, 26)
    towerBadgePaint.textSize = (tilePx * 0.24f).coerceIn(15f, 34f)
    drawContext.canvas.nativeCanvas.drawText("+${orb.goldValue}", cx, y + tilePx * 0.08f, towerBadgePaint)
}

internal fun DrawScope.drawLawnmowerFancy(
    cx: Float,
    cy: Float,
    tilePx: Float,
    tick: Long,
    isActive: Boolean
) {
    val jitter = if (isActive) sin(tick * 0.85).toFloat() * tilePx * 0.04f else 0f
    val y = cy + jitter
    val bw = tilePx * 0.62f
    val bh = tilePx * 0.42f

    drawOval(color = SoftShadow, topLeft = Offset(cx - bw * 0.55f, y + bh * 0.25f), size = Size(bw * 1.1f, tilePx * 0.20f))
    drawLine(Color(0xFFE2E8F0), Offset(cx + bw * 0.30f, y - bh * 0.20f), Offset(cx + bw * 0.56f, y - bh * 0.66f), (tilePx * 0.06f).coerceAtLeast(2.2f), StrokeCap.Round)
    drawEmojiCapsule(Offset(cx - bw * 0.48f, y - bh * 0.44f), Size(bw * 0.90f, bh * 0.82f), tilePx * 0.14f, Color(0xFFE63946), Color(0xFFFF9EBB), Color(0xFF9F1239))
    drawEmojiSphere(cx - bw * 0.06f, y - bh * 0.06f, tilePx * 0.11f, Color(0xFFF1F5F9), Color.White)
    listOf(-bw * 0.28f, bw * 0.26f).forEach { wx ->
        val wc = Offset(cx + wx, y + bh * 0.36f)
        drawEmojiSphere(wc.x, wc.y, tilePx * 0.11f, Color(0xFF1E293B), Color(0xFF94A3B8), glossAlpha = 0.5f)
        drawCircle(color = Color(0xFFCBD5E1), radius = tilePx * 0.045f, center = wc)
    }
    if (isActive) {
        drawEmojiSphere(cx + bw * 0.56f, y, tilePx * 0.12f, Color(0xFFFFD166), Color.White)
    }
}

/** Codex helper: renders any MonsterKind or BossType in 3D Glossy Emoji style! */
internal fun DrawScope.drawCodexMonsterBadgeArt(
    cx: Float,
    cy: Float,
    s: Float,
    kind: MonsterKind,
    boss: BossType? = null
) {
    val r = s * 0.34f
    if (boss != null) {
        drawBoss3dEmoji(cx, cy + s * 0.03f, r, boss, 0L, isHit = false, isFrozen = false)
        drawEmojiFace(cx, cy, r * 2.55f, EmojiMood.FIERCE_CUTE, 0L, hasWhiteEyeSclera = true)
    } else {
        drawMonsterKind3dEmoji(cx, cy + s * 0.03f, r, kind, 0L, isHit = false, isFrozen = false)
        val mood = when (kind) {
            MonsterKind.NORMAL, MonsterKind.SHIELDED -> EmojiMood.SPARKLE_HAPPY
            MonsterKind.FAST -> EmojiMood.BEAMING_SUN
            MonsterKind.SWARM -> EmojiMood.CHEEKY_WINK
            else -> EmojiMood.FIERCE_CUTE
        }
        drawEmojiFace(cx, cy, r * 2.4f, mood, 0L, hasWhiteEyeSclera = (kind == MonsterKind.SHIELDED || kind == MonsterKind.ELITE))
    }
}
