package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.BossType
import com.example.game.MapObstacle
import com.example.game.Monster
import com.example.game.MonsterKind
import com.example.game.ObstacleKind
import com.example.game.TowerCategory
import com.example.game.TowerInstance
import com.example.game.TowerSkinId
import com.example.game.TowerType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val CartoonOutline = Color(0xFF3E291A)
internal val GrassOutline = Color(0xFF426E27)
internal val SoftShadow = Color(0x361E3316)

internal fun DrawScope.drawGrassDetails(left: Float, top: Float, tilePx: Float, gx: Int, gy: Int) {
    val hash = (gx * 73 + gy * 151) and 0xFF
    when {
        hash % 17 == 0 -> {
            // Tiny white daisy
            val fx = left + tilePx * 0.28f
            val fy = top + tilePx * 0.32f
            val pr = tilePx * 0.055f
            for (i in 0 until 5) {
                val a = i * (2f * PI.toFloat() / 5f)
                drawCircle(
                    color = Color(0xFFFFFDF7),
                    radius = pr,
                    center = Offset(fx + cos(a) * pr * 1.1f, fy + sin(a) * pr * 1.1f)
                )
            }
            drawCircle(color = Color(0xFFFFC93C), radius = pr * 0.78f, center = Offset(fx, fy))
        }
        hash % 13 == 0 -> {
            // Cute 3-blade grass tuft
            val tx = left + tilePx * 0.68f
            val ty = top + tilePx * 0.74f
            val s = Stroke(width = (tilePx * 0.045f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            val tuftColor = Color(0xFF6BB240)
            drawLine(tuftColor, Offset(tx, ty), Offset(tx - tilePx * 0.06f, ty - tilePx * 0.14f), s.width, StrokeCap.Round)
            drawLine(tuftColor, Offset(tx, ty), Offset(tx, ty - tilePx * 0.17f), s.width, StrokeCap.Round)
            drawLine(tuftColor, Offset(tx, ty), Offset(tx + tilePx * 0.07f, ty - tilePx * 0.12f), s.width, StrokeCap.Round)
        }
        hash % 23 == 0 -> {
            // Tiny pink garden flower
            val fx = left + tilePx * 0.70f
            val fy = top + tilePx * 0.28f
            val pr = tilePx * 0.048f
            for (i in 0 until 4) {
                val a = i * (PI.toFloat() / 2f)
                drawCircle(
                    color = Color(0xFFFFB5C8),
                    radius = pr,
                    center = Offset(fx + cos(a) * pr, fy + sin(a) * pr)
                )
            }
            drawCircle(color = Color(0xFFFFE169), radius = pr * 0.65f, center = Offset(fx, fy))
        }
    }
}

internal fun DrawScope.drawGardenTreeFancy(cx: Float, cy: Float, tilePx: Float, tick: Long) {
    val sway = sin(tick * 0.04 + cx * 0.02).toFloat() * tilePx * 0.025f
    val outlineW = (tilePx * 0.045f).coerceIn(1.5f, 2.8f)

    // Soft elliptical ground shadow
    drawOval(
        color = SoftShadow,
        topLeft = Offset(cx - tilePx * 0.36f, cy + tilePx * 0.14f),
        size = Size(tilePx * 0.76f, tilePx * 0.30f)
    )
    // Rounded warm wooden trunk
    val trunkTop = Offset(cx - tilePx * 0.10f, cy + tilePx * 0.02f)
    val trunkSize = Size(tilePx * 0.20f, tilePx * 0.32f)
    drawRoundRect(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF9C6644), Color(0xFF7F4F24)),
            startX = trunkTop.x,
            endX = trunkTop.x + trunkSize.width
        ),
        topLeft = trunkTop,
        size = trunkSize,
        cornerRadius = CornerRadius(tilePx * 0.06f, tilePx * 0.06f)
    )
    drawRoundRect(
        color = CartoonOutline,
        topLeft = trunkTop,
        size = trunkSize,
        cornerRadius = CornerRadius(tilePx * 0.06f, tilePx * 0.06f),
        style = Stroke(width = outlineW)
    )

    // Layered fluffy sunlit canopy
    val canopyCenter = Offset(cx + sway, cy - tilePx * 0.08f)
    drawCircle(color = GrassOutline, radius = tilePx * 0.36f + outlineW * 0.6f, center = canopyCenter)
    drawCircle(
        color = GrassOutline,
        radius = tilePx * 0.22f + outlineW * 0.5f,
        center = Offset(cx - tilePx * 0.19f + sway, cy - tilePx * 0.02f)
    )
    drawCircle(
        color = GrassOutline,
        radius = tilePx * 0.22f + outlineW * 0.5f,
        center = Offset(cx + tilePx * 0.19f + sway, cy - tilePx * 0.02f)
    )
    drawCircle(color = Color(0xFF39A94F), radius = tilePx * 0.36f, center = canopyCenter)
    drawCircle(color = Color(0xFF39A94F), radius = tilePx * 0.21f, center = Offset(cx - tilePx * 0.19f + sway, cy - tilePx * 0.02f))
    drawCircle(color = Color(0xFF39A94F), radius = tilePx * 0.21f, center = Offset(cx + tilePx * 0.19f + sway, cy - tilePx * 0.02f))
    // Sunlit crown highlights
    drawCircle(color = Color(0xFF69D464), radius = tilePx * 0.25f, center = Offset(cx - tilePx * 0.06f + sway, cy - tilePx * 0.15f))
    drawCircle(color = Color(0xFFA0EE7B).copy(alpha = 0.72f), radius = tilePx * 0.13f, center = Offset(cx - tilePx * 0.12f + sway, cy - tilePx * 0.21f))

    // Glossy little apples
    val apples = listOf(
        Triple(-0.15f, -0.02f, Color(0xFFFF595E)),
        Triple(0.15f, -0.10f, Color(0xFFFF595E)),
        Triple(0.05f, 0.08f, Color(0xFFFFCA3A))
    )
    apples.forEach { (ox, oy, col) ->
        val ac = Offset(cx + tilePx * ox + sway, cy + tilePx * oy)
        drawCircle(color = CartoonOutline, radius = tilePx * 0.072f + 0.8f, center = ac)
        drawCircle(color = col, radius = tilePx * 0.072f, center = ac)
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = tilePx * 0.024f, center = Offset(ac.x - tilePx * 0.02f, ac.y - tilePx * 0.02f))
    }
}

internal fun DrawScope.drawGardenPortalFancy(cx: Float, cy: Float, tilePx: Float, tick: Long) {
    val outlineW = (tilePx * 0.048f).coerceIn(1.6f, 2.8f)
    val w = tilePx * 0.90f
    val h = tilePx * 0.78f

    // Shadow
    drawOval(
        color = SoftShadow,
        topLeft = Offset(cx - w * 0.52f, cy + h * 0.25f),
        size = Size(w * 1.04f, tilePx * 0.26f)
    )
    // Dark burrow mouth
    val mouthTL = Offset(cx - w * 0.34f, cy - h * 0.24f)
    val mouthSz = Size(w * 0.68f, h * 0.70f)
    drawRoundRect(color = Color(0xFF2B1C30), topLeft = mouthTL, size = mouthSz, cornerRadius = CornerRadius(tilePx * 0.30f, tilePx * 0.30f))
    // Rotating mystic vortex ring
    val p = (sin(tick * 0.12) * 0.5 + 0.5).toFloat()
    drawCircle(color = Color(0xFF9B5DE5).copy(alpha = 0.45f + 0.25f * p), radius = tilePx * (0.20f + 0.04f * p), center = Offset(cx, cy + h * 0.10f), style = Stroke(width = 3f))
    drawCircle(color = Color(0xFFFF8FAB).copy(alpha = 0.7f), radius = tilePx * 0.09f, center = Offset(cx, cy + h * 0.10f))

    // Thick wooden side pillars
    listOf(-w * 0.40f, w * 0.25f).forEach { dx ->
        drawRoundRect(color = Color(0xFF9D612C), topLeft = Offset(cx + dx, cy - h * 0.30f), size = Size(w * 0.15f, h * 0.78f), cornerRadius = CornerRadius(6f, 6f))
        drawRoundRect(color = CartoonOutline, topLeft = Offset(cx + dx, cy - h * 0.30f), size = Size(w * 0.15f, h * 0.78f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(outlineW))
    }
    // Rounded arch roof beam
    val roofTL = Offset(cx - w * 0.48f, cy - h * 0.46f)
    val roofSz = Size(w * 0.96f, tilePx * 0.22f)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFC98744), Color(0xFF8D5524)), roofTL.y, roofTL.y + roofSz.height),
        topLeft = roofTL, size = roofSz, cornerRadius = CornerRadius(tilePx * 0.09f, tilePx * 0.09f)
    )
    drawRoundRect(color = CartoonOutline, topLeft = roofTL, size = roofSz, cornerRadius = CornerRadius(tilePx * 0.09f, tilePx * 0.09f), style = Stroke(outlineW))
    // Vine leaf accent + cheerful mini flowers
    drawCircle(color = Color(0xFF4CC96F), radius = tilePx * 0.09f, center = Offset(cx, cy - h * 0.44f))
    drawCircle(color = Color(0xFFFFD166), radius = tilePx * 0.068f, center = Offset(cx - tilePx * 0.20f, cy - h * 0.39f))
    drawCircle(color = Color(0xFFFF5C8A), radius = tilePx * 0.068f, center = Offset(cx + tilePx * 0.20f, cy - h * 0.39f))
}

internal fun DrawScope.drawCuteCarrotCore(
    cx: Float, cy: Float, tilePx: Float, hp: Int, maxHp: Int, tick: Long
) {
    val bob = sin(tick * 0.09).toFloat() * tilePx * 0.045f
    val outlineW = (tilePx * 0.052f).coerceIn(1.8f, 3.2f)
    val blinking = (tick % 140L) in 0L..5L

    // Sunny warm radial glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xAAFFE670), Color(0x44FFD166), Color.Transparent),
            center = Offset(cx, cy - tilePx * 0.02f),
            radius = tilePx * 0.72f
        ),
        radius = tilePx * 0.72f,
        center = Offset(cx, cy - tilePx * 0.02f)
    )
    // Contact shadow
    drawOval(
        color = SoftShadow,
        topLeft = Offset(cx - tilePx * 0.34f, cy + tilePx * 0.24f),
        size = Size(tilePx * 0.68f, tilePx * 0.22f)
    )

    // Cute scalloped leafy crown (3 rounded teardrop leaves)
    val leafBase = Offset(cx, cy - tilePx * 0.26f + bob)
    listOf(-28f to 0.16f, 0f to 0.21f, 28f to 0.16f).forEach { (deg, len) ->
        rotate(deg, leafBase) {
            drawOval(
                color = GrassOutline,
                topLeft = Offset(leafBase.x - tilePx * 0.105f - 1f, leafBase.y - tilePx * len * 1.6f - 1f),
                size = Size(tilePx * 0.21f + 2f, tilePx * len * 1.8f + 2f)
            )
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF69E072), Color(0xFF28A456))),
                topLeft = Offset(leafBase.x - tilePx * 0.095f, leafBase.y - tilePx * len * 1.55f),
                size = Size(tilePx * 0.19f, tilePx * len * 1.72f)
            )
        }
    }

    // Real plump tapered cartoon carrot body
    val carrotPath = Path().apply {
        moveTo(cx, cy - tilePx * 0.27f + bob)
        cubicTo(cx + tilePx * 0.36f, cy - tilePx * 0.26f + bob, cx + tilePx * 0.38f, cy + tilePx * 0.06f + bob, cx + tilePx * 0.18f, cy + tilePx * 0.28f + bob)
        quadraticTo(cx, cy + tilePx * 0.40f + bob, cx - tilePx * 0.18f, cy + tilePx * 0.28f + bob)
        cubicTo(cx - tilePx * 0.38f, cy + tilePx * 0.06f + bob, cx - tilePx * 0.36f, cy - tilePx * 0.26f + bob, cx, cy - tilePx * 0.27f + bob)
        close()
    }
    drawPath(
        path = carrotPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFB240), Color(0xFFFF7F1E), Color(0xFFE0590B)),
            start = Offset(cx - tilePx * 0.25f, cy - tilePx * 0.25f + bob),
            end = Offset(cx + tilePx * 0.25f, cy + tilePx * 0.32f + bob)
        )
    )
    // Glossy specular sheen crescent
    drawOval(
        color = Color(0xFFFFE09E).copy(alpha = 0.72f),
        topLeft = Offset(cx - tilePx * 0.20f, cy - tilePx * 0.17f + bob),
        size = Size(tilePx * 0.14f, tilePx * 0.22f)
    )
    drawPath(path = carrotPath, color = CartoonOutline, style = Stroke(width = outlineW, join = StrokeJoin.Round))

    // Expressive cute eyes, rosy cheeks & smile
    val eyeY = cy + tilePx * 0.02f + bob
    if (blinking) {
        drawLine(CartoonOutline, Offset(cx - tilePx * 0.16f, eyeY), Offset(cx - tilePx * 0.06f, eyeY), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(CartoonOutline, Offset(cx + tilePx * 0.06f, eyeY), Offset(cx + tilePx * 0.16f, eyeY), strokeWidth = 2.4f, cap = StrokeCap.Round)
    } else {
        listOf(-0.11f, 0.11f).forEach { ox ->
            val ec = Offset(cx + tilePx * ox, eyeY)
            drawCircle(color = CartoonOutline, radius = tilePx * 0.056f, center = ec)
            drawCircle(color = Color.White, radius = tilePx * 0.022f, center = Offset(ec.x - tilePx * 0.016f, ec.y - tilePx * 0.016f))
        }
    }
    drawCircle(color = Color(0xFFFF6699).copy(alpha = 0.65f), radius = tilePx * 0.055f, center = Offset(cx - tilePx * 0.20f, eyeY + tilePx * 0.08f))
    drawCircle(color = Color(0xFFFF6699).copy(alpha = 0.65f), radius = tilePx * 0.055f, center = Offset(cx + tilePx * 0.20f, eyeY + tilePx * 0.08f))
    val smile = Path().apply {
        moveTo(cx - tilePx * 0.055f, eyeY + tilePx * 0.08f)
        quadraticTo(cx, eyeY + tilePx * 0.14f, cx + tilePx * 0.055f, eyeY + tilePx * 0.08f)
    }
    drawPath(smile, color = CartoonOutline, style = Stroke(width = 2.0f, cap = StrokeCap.Round))

    // Glossy cartoon HP pill with heart badge
    val barW = tilePx * 1.00f
    val barH = (tilePx * 0.21f).coerceAtLeast(9f)
    val ratio = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    drawGlossyHpBar(
        cx = cx,
        topY = cy + tilePx * 0.42f,
        width = barW,
        height = barH,
        ratio = ratio,
        isBoss = false,
        forceAmber = false
    )
    // Cute tiny red heart badge on the left edge
    val hx = cx - barW / 2f - 1f
    val hy = cy + tilePx * 0.42f + barH * 0.5f
    val hr = barH * 0.42f
    drawCircle(color = CartoonOutline, radius = hr + 1.5f, center = Offset(hx, hy))
    drawCircle(color = Color(0xFFFF595E), radius = hr, center = Offset(hx, hy))
    drawCircle(color = Color(0xFFFFB5B8), radius = hr * 0.35f, center = Offset(hx - hr * 0.26f, hy - hr * 0.26f))
}

internal fun DrawScope.drawObstacleFancy(
    cx: Float, cy: Float, tilePx: Float, obs: MapObstacle, focused: Boolean
) {
    val outlineW = (tilePx * 0.044f).coerceIn(1.5f, 2.5f)
    val flash = obs.hitFlash > 0.2f

    // Ground shadow
    drawOval(color = SoftShadow, topLeft = Offset(cx - tilePx * 0.36f, cy + tilePx * 0.14f), size = Size(tilePx * 0.72f, tilePx * 0.24f))

    when (obs.kind) {
        ObstacleKind.MOSS_ROCK -> {
            // Twin smooth garden pebbles + moss cap
            drawOval(color = if (flash) Color.White else Color(0xFF9EA6A0), topLeft = Offset(cx - tilePx * 0.35f, cy - tilePx * 0.20f), size = Size(tilePx * 0.56f, tilePx * 0.46f))
            drawOval(color = CartoonOutline, topLeft = Offset(cx - tilePx * 0.35f, cy - tilePx * 0.20f), size = Size(tilePx * 0.56f, tilePx * 0.46f), style = Stroke(outlineW))
            drawOval(color = if (flash) Color.White else Color(0xFFC2C9C2), topLeft = Offset(cx + tilePx * 0.02f, cy - tilePx * 0.06f), size = Size(tilePx * 0.34f, tilePx * 0.30f))
            drawOval(color = CartoonOutline, topLeft = Offset(cx + tilePx * 0.02f, cy - tilePx * 0.06f), size = Size(tilePx * 0.34f, tilePx * 0.30f), style = Stroke(outlineW))
            // Moss highlight & specular
            drawOval(color = Color(0xFF7CD362), topLeft = Offset(cx - tilePx * 0.26f, cy - tilePx * 0.22f), size = Size(tilePx * 0.34f, tilePx * 0.16f))
            drawCircle(color = Color.White.copy(alpha = 0.65f), radius = tilePx * 0.055f, center = Offset(cx - tilePx * 0.15f, cy - tilePx * 0.07f))
        }
        ObstacleKind.BAMBOO_CLUMP -> {
            // Fluffy flowering berry bush
            val bushCol = if (flash) Color.White else Color(0xFF42B85B)
            val puffs = listOf(Triple(-0.17f, 0.04f, 0.20f), Triple(0.17f, 0.04f, 0.20f), Triple(0f, -0.10f, 0.24f))
            puffs.forEach { (ox, oy, r) -> drawCircle(color = GrassOutline, radius = tilePx * r + outlineW * 0.6f, center = Offset(cx + tilePx * ox, cy + tilePx * oy)) }
            puffs.forEach { (ox, oy, r) -> drawCircle(color = bushCol, radius = tilePx * r, center = Offset(cx + tilePx * ox, cy + tilePx * oy)) }
            drawCircle(color = Color(0xFF8CEB7B), radius = tilePx * 0.12f, center = Offset(cx - tilePx * 0.06f, cy - tilePx * 0.16f))
            // Tiny pink berries
            drawCircle(color = Color(0xFFFF6B9E), radius = tilePx * 0.052f, center = Offset(cx - tilePx * 0.14f, cy + tilePx * 0.02f))
            drawCircle(color = Color(0xFFFFD166), radius = tilePx * 0.052f, center = Offset(cx + tilePx * 0.12f, cy - tilePx * 0.06f))
            drawCircle(color = Color(0xFFFF6B9E), radius = tilePx * 0.048f, center = Offset(cx + tilePx * 0.08f, cy + tilePx * 0.11f))
        }
        ObstacleKind.STONE_LANTERN -> {
            // Cute warm garden lantern post
            drawRoundRect(color = if (flash) Color.White else Color(0xFFD9C7A7), topLeft = Offset(cx - tilePx * 0.12f, cy + tilePx * 0.08f), size = Size(tilePx * 0.24f, tilePx * 0.24f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - tilePx * 0.12f, cy + tilePx * 0.08f), size = Size(tilePx * 0.24f, tilePx * 0.24f), cornerRadius = CornerRadius(4f, 4f), style = Stroke(outlineW))
            // Glowing glass box
            drawRoundRect(color = Color(0xFFFFEB85), topLeft = Offset(cx - tilePx * 0.18f, cy - tilePx * 0.16f), size = Size(tilePx * 0.36f, tilePx * 0.26f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - tilePx * 0.18f, cy - tilePx * 0.16f), size = Size(tilePx * 0.36f, tilePx * 0.26f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(outlineW))
            drawCircle(color = Color(0xFFFFFDF0), radius = tilePx * 0.08f, center = Offset(cx, cy - tilePx * 0.03f))
            // Peaked cozy roof hat
            val cap = Path().apply {
                moveTo(cx, cy - tilePx * 0.34f)
                lineTo(cx + tilePx * 0.28f, cy - tilePx * 0.14f)
                lineTo(cx - tilePx * 0.28f, cy - tilePx * 0.14f)
                close()
            }
            drawPath(cap, color = Color(0xFF9C7E63))
            drawPath(cap, color = CartoonOutline, style = Stroke(outlineW, join = StrokeJoin.Round))
        }
        ObstacleKind.GOLDEN_CHEST -> {
            // Plump cartoon treasure chest!
            val boxTL = Offset(cx - tilePx * 0.32f, cy - tilePx * 0.20f)
            val boxSz = Size(tilePx * 0.64f, tilePx * 0.46f)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(if (flash) Color.White else Color(0xFFFFD84D), Color(0xFFD98A1A))),
                topLeft = boxTL, size = boxSz, cornerRadius = CornerRadius(tilePx * 0.10f, tilePx * 0.10f)
            )
            // Wood belly trim
            drawRect(color = Color(0xFF8C4A1C), topLeft = Offset(boxTL.x, cy - tilePx * 0.02f), size = Size(boxSz.width, tilePx * 0.09f))
            drawRoundRect(color = CartoonOutline, topLeft = boxTL, size = boxSz, cornerRadius = CornerRadius(tilePx * 0.10f, tilePx * 0.10f), style = Stroke(outlineW))
            // Gold lock clasp
            drawRoundRect(color = Color(0xFFFFF3B0), topLeft = Offset(cx - tilePx * 0.08f, cy - tilePx * 0.07f), size = Size(tilePx * 0.16f, tilePx * 0.18f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - tilePx * 0.08f, cy - tilePx * 0.07f), size = Size(tilePx * 0.16f, tilePx * 0.18f), cornerRadius = CornerRadius(4f, 4f), style = Stroke(outlineW * 0.8f))
            // Glossy sparkle
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = tilePx * 0.055f, center = Offset(cx - tilePx * 0.18f, cy - tilePx * 0.11f))
        }
        ObstacleKind.SHRINE_SEAL -> {
            // Sparkling faceted purple-cyan crystal cluster (紫晶矿)
            val crystals = listOf(
                Triple(-0.18f, 0.04f, 0.30f) to Color(0xFF8B5CF6),
                Triple(0.18f, 0.06f, 0.27f) to Color(0xFF38BDF8),
                Triple(0f, -0.04f, 0.40f) to Color(0xFFA855F7)
            )
            crystals.forEach { (cfg, col) ->
                val (ox, oy, h) = cfg
                val p = Path().apply {
                    moveTo(cx + tilePx * ox, cy + tilePx * oy - tilePx * h)
                    lineTo(cx + tilePx * ox + tilePx * 0.13f, cy + tilePx * oy)
                    lineTo(cx + tilePx * ox + tilePx * 0.07f, cy + tilePx * 0.24f)
                    lineTo(cx + tilePx * ox - tilePx * 0.07f, cy + tilePx * 0.24f)
                    lineTo(cx + tilePx * ox - tilePx * 0.13f, cy + tilePx * oy)
                    close()
                }
                drawPath(p, color = if (flash) Color.White else col)
                drawPath(p, color = CartoonOutline, style = Stroke(outlineW, join = StrokeJoin.Round))
            }
            drawCircle(color = Color.White.copy(alpha = 0.9f), radius = tilePx * 0.05f, center = Offset(cx - tilePx * 0.03f, cy - tilePx * 0.22f))
        }
    }

    if (obs.hp < obs.maxHp) {
        val bw = tilePx * 0.84f
        val bh = (tilePx * 0.16f).coerceAtLeast(6.5f)
        val r = (obs.hp / obs.maxHp).toFloat().coerceIn(0f, 1f)
        drawGlossyHpBar(cx = cx, topY = cy + tilePx * 0.30f, width = bw, height = bh, ratio = r, isBoss = false, forceAmber = true)
    }
    if (focused) {
        drawCircle(color = Color(0xFFFF4D4F), radius = tilePx * 0.45f, center = Offset(cx, cy), style = Stroke(width = 3f))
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
    val outlineW = (tilePx * 0.044f).coerceIn(1.4f, 2.6f)
    val pulse = 1f + tower.pulseAnim * 0.16f

    // Skin glowing rim
    if (useSkin && skin.glowHex != 0L) {
        val gp = (sin(tick * 0.09 + tower.gx + tower.gy) * 0.5 + 0.5).toFloat()
        drawCircle(
            color = Color(skin.glowHex).copy(alpha = 0.25f + 0.16f * gp),
            radius = tilePx * (0.49f + (if (skin.hasCrownRim) 0.07f else 0.03f) * gp),
            center = Offset(cx, cy),
            style = Stroke(width = if (skin.hasCrownRim) 3.4f else 2f)
        )
    }

    // Aura pulsing floor ring
    if (type.category == TowerCategory.AURA) {
        val p = (sin(tick * 0.08 + tower.gx) * 0.5 + 0.5).toFloat()
        drawCircle(color = accent.copy(alpha = 0.22f + 0.15f * p), radius = tilePx * (0.49f + 0.08f * p), center = Offset(cx, cy), style = Stroke(width = 2.6f))
    }

    // Ground contact shadow + cute cream beveled pedestal
    drawOval(color = SoftShadow, topLeft = Offset(cx - tilePx * 0.42f, cy + tilePx * 0.16f), size = Size(tilePx * 0.84f, tilePx * 0.30f))
    val plinthColor = if (selected) Color(0xFFFFE066) else if (useSkin) Color(skin.baseHex) else Color(0xFFFFF6DE)
    val plinthTL = Offset(cx - tilePx * 0.40f, cy - tilePx * 0.34f)
    val plinthSz = Size(tilePx * 0.80f, tilePx * 0.72f)
    drawRoundRect(color = plinthColor, topLeft = plinthTL, size = plinthSz, cornerRadius = CornerRadius(tilePx * 0.24f, tilePx * 0.24f))
    drawRoundRect(color = if (selected) Color(0xFFFF7F2A) else CartoonOutline, topLeft = plinthTL, size = plinthSz, cornerRadius = CornerRadius(tilePx * 0.24f, tilePx * 0.24f), style = Stroke(width = outlineW))

    // Orbiting sparks for Epic/Mythic skins
    if (skin.hasOrbitSparks) {
        for (i in 0 until 3) {
            val ang = tick * 0.06f + i * (2f * PI.toFloat() / 3f) + tower.gx
            drawCircle(color = accent, radius = tilePx * 0.07f, center = Offset(cx + cos(ang) * tilePx * 0.45f, cy + sin(ang) * tilePx * 0.45f))
        }
    }

    // Unique cute silhouette for EVERY single one of the 20 towers!
    rotate(degrees = (tower.angleRad * 180f / PI.toFloat()), pivot = Offset(cx, cy)) {
        drawTowerTurretArt(cx, cy, tilePx * 0.90f * pulse, type, baseColor, accent, tick)
    }

    // Boss seal / slow overlay
    if (tower.sealTimer > 0f) {
        drawRoundRect(color = Color(0xFF90E0EF).copy(alpha = 0.65f), topLeft = plinthTL, size = plinthSz, cornerRadius = CornerRadius(tilePx * 0.24f, tilePx * 0.24f), style = Stroke(width = 3.5f))
    } else if (tower.slowAuraTimer > 0f) {
        drawCircle(color = Color(0xFFD05CE3).copy(alpha = 0.65f), radius = tilePx * 0.44f, center = Offset(cx, cy), style = Stroke(width = 2.6f))
    }

    // Crisp outlined Level badge
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (tilePx * 0.23f).coerceIn(8.5f, 14f)
        isFakeBoldText = true
        color = android.graphics.Color.WHITE
    }
    drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - tilePx * 0.26f, cy + tilePx * 0.22f), size = Size(tilePx * 0.52f, tilePx * 0.23f), cornerRadius = CornerRadius(6f, 6f))
    drawContext.canvas.nativeCanvas.drawText("L${tower.level}", cx, cy + tilePx * 0.39f, paint)

    // Stackable aura count badge (top-right)
    if (auraStacks > 0) {
        drawCircle(color = CartoonOutline, radius = tilePx * 0.165f, center = Offset(cx + tilePx * 0.31f, cy - tilePx * 0.30f))
        drawCircle(color = Color(0xFFFFD84D), radius = tilePx * 0.14f, center = Offset(cx + tilePx * 0.31f, cy - tilePx * 0.30f))
        paint.color = android.graphics.Color.rgb(62, 41, 26)
        paint.textSize = (tilePx * 0.19f).coerceIn(8f, 12f)
        drawContext.canvas.nativeCanvas.drawText("×$auraStacks", cx + tilePx * 0.31f, cy - tilePx * 0.24f, paint)
    }
    // Equipped chip count badge (top-left)
    if (soulCount > 0) {
        drawCircle(color = CartoonOutline, radius = tilePx * 0.145f, center = Offset(cx - tilePx * 0.31f, cy - tilePx * 0.30f))
        drawCircle(color = Color(0xFF9D4EDD), radius = tilePx * 0.12f, center = Offset(cx - tilePx * 0.31f, cy - tilePx * 0.30f))
        paint.color = android.graphics.Color.WHITE
        paint.textSize = (tilePx * 0.17f).coerceIn(7f, 11f)
        drawContext.canvas.nativeCanvas.drawText("$soulCount", cx - tilePx * 0.31f, cy - tilePx * 0.24f, paint)
    }
}

/** Shared by both the live Game Map AND the tiny HUD build-bar icons! */
internal fun DrawScope.drawTowerTurretArt(
    cx: Float, cy: Float, s: Float, type: TowerType,
    baseColor: Color = Color(type.colorHex),
    accent: Color = Color(type.accentHex),
    tick: Long = 0L
) {
    val ow = (s * 0.052f).coerceIn(1.2f, 2.4f)
    when (type) {
        TowerType.KUNAI -> { // 瓶子炮
            drawRoundRect(color = baseColor, topLeft = Offset(cx - s * 0.02f, cy - s * 0.11f), size = Size(s * 0.40f, s * 0.22f), cornerRadius = CornerRadius(s * 0.07f, s * 0.07f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - s * 0.02f, cy - s * 0.11f), size = Size(s * 0.40f, s * 0.22f), cornerRadius = CornerRadius(s * 0.07f, s * 0.07f), style = Stroke(ow))
            drawCircle(color = baseColor, radius = s * 0.24f, center = Offset(cx - s * 0.04f, cy))
            drawCircle(color = accent, radius = s * 0.12f, center = Offset(cx - s * 0.04f, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.24f, center = Offset(cx - s * 0.04f, cy), style = Stroke(ow))
            drawCircle(color = Color.White.copy(alpha = 0.7f), radius = s * 0.05f, center = Offset(cx - s * 0.11f, cy - s * 0.09f))
        }
        TowerType.TALISMAN -> { // 星星塔
            val star = makeStarPath(cx, cy, 5, s * 0.34f, s * 0.16f)
            drawPath(star, color = baseColor)
            drawPath(star, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawCircle(color = Color.White, radius = s * 0.08f, center = Offset(cx - s * 0.04f, cy - s * 0.04f))
        }
        TowerType.FLAME_CANNON -> { // 汽油瓶
            drawRoundRect(color = baseColor, topLeft = Offset(cx - s * 0.20f, cy - s * 0.18f), size = Size(s * 0.40f, s * 0.40f), cornerRadius = CornerRadius(s * 0.12f, s * 0.12f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - s * 0.20f, cy - s * 0.18f), size = Size(s * 0.40f, s * 0.40f), cornerRadius = CornerRadius(s * 0.12f, s * 0.12f), style = Stroke(ow))
            drawRoundRect(color = Color(0xFFFFD166), topLeft = Offset(cx - s * 0.09f, cy - s * 0.30f), size = Size(s * 0.18f, s * 0.13f), cornerRadius = CornerRadius(4f, 4f))
            drawCircle(color = Color(0xFFFFCA3A), radius = s * 0.11f, center = Offset(cx, cy + s * 0.02f))
            drawCircle(color = Color(0xFFFFF3B0), radius = s * 0.055f, center = Offset(cx, cy + s * 0.04f))
        }
        TowerType.FROST_ORB -> { // 便便塔 (cute 3-tier swirl!)
            listOf(Triple(0.14f, 0.26f, 0.14f), Triple(0.01f, 0.20f, 0.13f), Triple(-0.12f, 0.12f, 0.11f)).forEach { (oy, w, h) ->
                drawOval(color = Color(0xFF8B5E3C), topLeft = Offset(cx - s * w, cy + s * oy - s * h * 0.5f), size = Size(s * w * 2f, s * h))
                drawOval(color = CartoonOutline, topLeft = Offset(cx - s * w, cy + s * oy - s * h * 0.5f), size = Size(s * w * 2f, s * h), style = Stroke(ow))
            }
            drawCircle(color = Color.White, radius = s * 0.055f, center = Offset(cx - s * 0.07f, cy + s * 0.04f))
            drawCircle(color = Color.White, radius = s * 0.055f, center = Offset(cx + s * 0.07f, cy + s * 0.04f))
            drawCircle(color = CartoonOutline, radius = s * 0.028f, center = Offset(cx - s * 0.07f, cy + s * 0.04f))
            drawCircle(color = CartoonOutline, radius = s * 0.028f, center = Offset(cx + s * 0.07f, cy + s * 0.04f))
        }
        TowerType.POISON_LANTERN -> { // 毒针塔
            val needle = Path().apply {
                moveTo(cx + s * 0.36f, cy)
                lineTo(cx + s * 0.04f, cy - s * 0.10f)
                lineTo(cx + s * 0.04f, cy + s * 0.10f)
                close()
            }
            drawPath(needle, color = Color(0xFFC5E1A5))
            drawPath(needle, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawCircle(color = baseColor, radius = s * 0.23f, center = Offset(cx - s * 0.08f, cy))
            drawCircle(color = accent, radius = s * 0.11f, center = Offset(cx - s * 0.08f, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.23f, center = Offset(cx - s * 0.08f, cy), style = Stroke(ow))
        }
        TowerType.ARMOR_BREAKER -> { // 鱼刺塔
            drawLine(Color(0xFFFFFDF7), Offset(cx - s * 0.28f, cy), Offset(cx + s * 0.28f, cy), strokeWidth = s * 0.11f, cap = StrokeCap.Round)
            drawLine(CartoonOutline, Offset(cx - s * 0.28f, cy), Offset(cx + s * 0.28f, cy), strokeWidth = ow, cap = StrokeCap.Round)
            listOf(-0.14f, 0f, 0.14f).forEach { ox ->
                drawLine(Color(0xFFFFFDF7), Offset(cx + s * ox, cy - s * 0.18f), Offset(cx + s * ox, cy + s * 0.18f), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
            }
            val tip = Path().apply {
                moveTo(cx + s * 0.36f, cy)
                lineTo(cx + s * 0.15f, cy - s * 0.16f)
                lineTo(cx + s * 0.15f, cy + s * 0.16f)
                close()
            }
            drawPath(tip, color = accent)
            drawPath(tip, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
        }
        TowerType.GALE_FAN -> { // 太阳花
            for (i in 0 until 8) {
                rotate(i * 45f, Offset(cx, cy)) {
                    drawOval(color = Color(0xFFFFB703), topLeft = Offset(cx - s * 0.09f, cy - s * 0.36f), size = Size(s * 0.18f, s * 0.24f))
                    drawOval(color = CartoonOutline, topLeft = Offset(cx - s * 0.09f, cy - s * 0.36f), size = Size(s * 0.18f, s * 0.24f), style = Stroke(ow * 0.8f))
                }
            }
            drawCircle(color = Color(0xFFFFF3A8), radius = s * 0.20f, center = Offset(cx, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.20f, center = Offset(cx, cy), style = Stroke(ow))
            drawCircle(color = CartoonOutline, radius = s * 0.032f, center = Offset(cx - s * 0.07f, cy - s * 0.03f))
            drawCircle(color = CartoonOutline, radius = s * 0.032f, center = Offset(cx + s * 0.07f, cy - s * 0.03f))
        }
        TowerType.LIGHTNING_PILLAR -> { // 闪电球
            drawCircle(color = baseColor, radius = s * 0.27f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF90E0EF), radius = s * 0.19f, center = Offset(cx, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.27f, center = Offset(cx, cy), style = Stroke(ow))
            val bolt = Path().apply {
                moveTo(cx + s * 0.04f, cy - s * 0.18f)
                lineTo(cx - s * 0.10f, cy + s * 0.01f)
                lineTo(cx + s * 0.02f, cy + s * 0.01f)
                lineTo(cx - s * 0.04f, cy + s * 0.18f)
                lineTo(cx + s * 0.10f, cy - s * 0.01f)
                lineTo(cx - s * 0.02f, cy - s * 0.01f)
                close()
            }
            drawPath(bolt, color = Color(0xFFFFE066))
        }
        TowerType.FOXFIRE -> { // 多重箭
            listOf(-22f, 0f, 22f).forEach { deg ->
                rotate(deg, Offset(cx - s * 0.18f, cy)) {
                    drawLine(baseColor, Offset(cx - s * 0.20f, cy), Offset(cx + s * 0.28f, cy), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
                    val head = Path().apply {
                        moveTo(cx + s * 0.36f, cy)
                        lineTo(cx + s * 0.20f, cy - s * 0.09f)
                        lineTo(cx + s * 0.20f, cy + s * 0.09f)
                        close()
                    }
                    drawPath(head, color = accent)
                }
            }
        }
        TowerType.SNIPER_SHRINE -> { // 飞机炮
            val wings = Path().apply {
                moveTo(cx + s * 0.04f, cy)
                lineTo(cx - s * 0.16f, cy - s * 0.34f)
                lineTo(cx - s * 0.26f, cy - s * 0.28f)
                lineTo(cx - s * 0.10f, cy)
                lineTo(cx - s * 0.26f, cy + s * 0.28f)
                lineTo(cx - s * 0.16f, cy + s * 0.34f)
                close()
            }
            drawPath(wings, color = accent)
            drawPath(wings, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawOval(color = baseColor, topLeft = Offset(cx - s * 0.28f, cy - s * 0.11f), size = Size(s * 0.62f, s * 0.22f))
            drawOval(color = CartoonOutline, topLeft = Offset(cx - s * 0.28f, cy - s * 0.11f), size = Size(s * 0.62f, s * 0.22f), style = Stroke(ow))
            drawCircle(color = Color(0xFF90E0EF), radius = s * 0.06f, center = Offset(cx + s * 0.12f, cy))
        }
        TowerType.BLIZZARD -> { // 冰冻星
            val flake = makeStarPath(cx, cy, 6, s * 0.34f, s * 0.14f)
            drawPath(flake, color = Color(0xFF72D5FF))
            drawPath(flake, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawCircle(color = Color.White, radius = s * 0.10f, center = Offset(cx, cy))
        }
        TowerType.QUAKE_DRUM -> { // 大摆锤
            drawLine(CartoonOutline, Offset(cx - s * 0.28f, cy), Offset(cx + s * 0.18f, cy), strokeWidth = s * 0.10f, cap = StrokeCap.Round)
            drawRoundRect(color = accent, topLeft = Offset(cx + s * 0.02f, cy - s * 0.26f), size = Size(s * 0.26f, s * 0.52f), cornerRadius = CornerRadius(s * 0.08f, s * 0.08f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx + s * 0.02f, cy - s * 0.26f), size = Size(s * 0.26f, s * 0.52f), cornerRadius = CornerRadius(s * 0.08f, s * 0.08f), style = Stroke(ow))
        }
        TowerType.SOLAR_BEAM -> { // 手电筒
            drawRoundRect(color = baseColor, topLeft = Offset(cx - s * 0.26f, cy - s * 0.12f), size = Size(s * 0.38f, s * 0.24f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - s * 0.26f, cy - s * 0.12f), size = Size(s * 0.38f, s * 0.24f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(ow))
            val cone = Path().apply {
                moveTo(cx + s * 0.08f, cy - s * 0.12f)
                lineTo(cx + s * 0.30f, cy - s * 0.22f)
                lineTo(cx + s * 0.30f, cy + s * 0.22f)
                lineTo(cx + s * 0.08f, cy + s * 0.12f)
                close()
            }
            drawPath(cone, color = accent)
            drawPath(cone, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
        }
        TowerType.METEOR_MORTAR -> { // 火箭炮
            val body = Path().apply {
                moveTo(cx + s * 0.36f, cy)
                quadraticTo(cx + s * 0.16f, cy - s * 0.20f, cx - s * 0.22f, cy - s * 0.16f)
                lineTo(cx - s * 0.22f, cy + s * 0.16f)
                quadraticTo(cx + s * 0.16f, cy + s * 0.20f, cx + s * 0.36f, cy)
                close()
            }
            drawPath(body, color = Color(0xFFFFFDF7))
            drawPath(body, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawCircle(color = baseColor, radius = s * 0.09f, center = Offset(cx + s * 0.04f, cy))
            drawOval(color = baseColor, topLeft = Offset(cx + s * 0.12f, cy - s * 0.12f), size = Size(s * 0.18f, s * 0.24f))
        }
        TowerType.LUCKY_CAT -> { // 金元宝
            val ingot = Path().apply {
                moveTo(cx - s * 0.32f, cy - s * 0.04f)
                quadraticTo(cx, cy + s * 0.32f, cx + s * 0.32f, cy - s * 0.04f)
                lineTo(cx + s * 0.16f, cy - s * 0.12f)
                quadraticTo(cx, cy - s * 0.28f, cx - s * 0.16f, cy - s * 0.12f)
                close()
            }
            drawPath(ingot, brush = Brush.verticalGradient(listOf(Color(0xFFFFEC70), Color(0xFFF5A623))))
            drawPath(ingot, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = s * 0.06f, center = Offset(cx - s * 0.08f, cy - s * 0.10f))
        }
        TowerType.WAR_DRUM_AURA -> { // 攻击鼓
            drawCircle(color = baseColor, radius = s * 0.28f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFFFFF3C4), radius = s * 0.19f, center = Offset(cx, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.28f, center = Offset(cx, cy), style = Stroke(ow))
            drawLine(CartoonOutline, Offset(cx - s * 0.22f, cy - s * 0.22f), Offset(cx + s * 0.22f, cy + s * 0.22f), s * 0.06f, StrokeCap.Round)
            drawLine(CartoonOutline, Offset(cx + s * 0.22f, cy - s * 0.22f), Offset(cx - s * 0.22f, cy + s * 0.22f), s * 0.06f, StrokeCap.Round)
        }
        TowerType.HASTE_BANNER_AURA -> { // 加速风 (spinning pinwheel)
            rotate((tick * 3f) % 360f, Offset(cx, cy)) {
                for (i in 0 until 4) {
                    rotate(i * 90f, Offset(cx, cy)) {
                        val blade = Path().apply {
                            moveTo(cx, cy)
                            quadraticTo(cx + s * 0.14f, cy - s * 0.34f, cx + s * 0.30f, cy - s * 0.10f)
                            close()
                        }
                        drawPath(blade, color = if (i % 2 == 0) accent else baseColor)
                        drawPath(blade, color = CartoonOutline, style = Stroke(ow * 0.85f, join = StrokeJoin.Round))
                    }
                }
            }
            drawCircle(color = Color.White, radius = s * 0.08f, center = Offset(cx, cy))
        }
        TowerType.CRIT_MIRROR_AURA -> { // 暴击镜
            val gem = Path().apply {
                moveTo(cx, cy - s * 0.32f)
                lineTo(cx + s * 0.26f, cy)
                lineTo(cx, cy + s * 0.32f)
                lineTo(cx - s * 0.26f, cy)
                close()
            }
            drawPath(gem, brush = Brush.linearGradient(listOf(Color(0xFFE9D8FD), baseColor)))
            drawPath(gem, color = CartoonOutline, style = Stroke(ow, join = StrokeJoin.Round))
            drawCircle(color = Color.White, radius = s * 0.06f, center = Offset(cx - s * 0.06f, cy - s * 0.10f))
        }
        TowerType.RANGE_LANTERN_AURA -> { // 全能灯
            drawCircle(color = accent, radius = s * 0.28f, center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = s * 0.14f, center = Offset(cx, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.28f, center = Offset(cx, cy), style = Stroke(ow))
            for (i in 0 until 4) {
                rotate(i * 90f, Offset(cx, cy)) {
                    drawLine(baseColor, Offset(cx + s * 0.30f, cy), Offset(cx + s * 0.40f, cy), s * 0.07f, StrokeCap.Round)
                }
            }
        }
        TowerType.SUSANOO -> { // 超级炮 (twin plasma cannon + gold crown)
            listOf(-s * 0.13f, s * 0.13f).forEach { oy ->
                drawRoundRect(color = accent, topLeft = Offset(cx - s * 0.02f, cy + oy - s * 0.06f), size = Size(s * 0.40f, s * 0.12f), cornerRadius = CornerRadius(4f, 4f))
                drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - s * 0.02f, cy + oy - s * 0.06f), size = Size(s * 0.40f, s * 0.12f), cornerRadius = CornerRadius(4f, 4f), style = Stroke(ow * 0.85f))
            }
            drawCircle(color = baseColor, radius = s * 0.26f, center = Offset(cx - s * 0.04f, cy))
            drawCircle(color = accent, radius = s * 0.13f, center = Offset(cx - s * 0.04f, cy))
            drawCircle(color = CartoonOutline, radius = s * 0.26f, center = Offset(cx - s * 0.04f, cy), style = Stroke(ow))
        }
    }
}

internal fun DrawScope.drawMonsterFancy(cx: Float, cy: Float, tilePx: Float, m: Monster, tick: Long) {
    val boss = m.bossType
    val r = tilePx * (if (boss != null) 0.50f else m.kind.radiusRatio)
    val hop = sin(tick * 0.16 + m.id).toFloat() * tilePx * (if (boss != null) 0.02f else 0.03f)
    val cyHop = cy - hop
    val outlineW = (tilePx * 0.048f).coerceIn(1.5f, 2.8f)

    val bodyColor = when {
        m.hitFlash > 0.2f -> Color.White
        m.freezeTimer > 0f -> Color(0xFF90E0EF)
        boss != null -> Color(boss.bodyHex)
        else -> Color(m.kind.bodyHex)
    }

    // Contact shadow
    drawOval(color = SoftShadow, topLeft = Offset(cx - r * 0.88f, cy + r * 0.55f), size = Size(r * 1.76f, r * 0.48f))

    // Boss menacing aura ring
    if (boss != null) {
        val pulse = (sin(tick * 0.14) * 0.5 + 0.5).toFloat()
        drawCircle(color = Color(boss.ringHex).copy(alpha = 0.58f), radius = r * (1.28f + 0.14f * pulse), center = Offset(cx, cyHop), style = Stroke(width = 3.2f))
    }

    // Cute creature ears/wings behind body
    when {
        boss != null -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.55f, cyHop - r * 0.65f)
                lineTo(cx - r * 0.42f, cyHop - r * 1.18f)
                lineTo(cx - r * 0.16f, cyHop - r * 0.88f)
                lineTo(cx, cyHop - r * 1.25f)
                lineTo(cx + r * 0.16f, cyHop - r * 0.88f)
                lineTo(cx + r * 0.42f, cyHop - r * 1.18f)
                lineTo(cx + r * 0.55f, cyHop - r * 0.65f)
                close()
            }
            drawPath(crown, color = Color(boss.accentHex))
            drawPath(crown, color = CartoonOutline, style = Stroke(outlineW, join = StrokeJoin.Round))
        }
        m.kind == MonsterKind.FAST -> { // 闪电兔 ears
            listOf(-0.36f, 0.36f).forEach { ox ->
                drawOval(color = bodyColor, topLeft = Offset(cx + r * (ox - 0.18f), cyHop - r * 1.38f), size = Size(r * 0.36f, r * 0.82f))
                drawOval(color = CartoonOutline, topLeft = Offset(cx + r * (ox - 0.18f), cyHop - r * 1.38f), size = Size(r * 0.36f, r * 0.82f), style = Stroke(outlineW))
            }
        }
        m.kind == MonsterKind.SWARM -> { // 小飞鼠 tiny wings
            val flap = sin(tick * 0.4 + m.id).toFloat() * r * 0.18f
            drawOval(color = Color(0xFFFFD166), topLeft = Offset(cx - r * 1.35f, cyHop - r * 0.35f + flap), size = Size(r * 0.68f, r * 0.48f))
            drawOval(color = Color(0xFFFFD166), topLeft = Offset(cx + r * 0.67f, cyHop - r * 0.35f + flap), size = Size(r * 0.68f, r * 0.48f))
        }
        m.kind == MonsterKind.ELITE -> { // 尖角王 horns
            listOf(-1f, 1f).forEach { dir ->
                val horn = Path().apply {
                    moveTo(cx + dir * r * 0.25f, cyHop - r * 0.72f)
                    lineTo(cx + dir * r * 0.68f, cyHop - r * 1.25f)
                    lineTo(cx + dir * r * 0.56f, cyHop - r * 0.55f)
                    close()
                }
                drawPath(horn, color = Color(0xFFFFBA08))
                drawPath(horn, color = CartoonOutline, style = Stroke(outlineW, join = StrokeJoin.Round))
            }
        }
    }

    // Glossy plump jelly body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.42f), bodyColor, bodyColor),
            center = Offset(cx - r * 0.30f, cyHop - r * 0.32f),
            radius = r * 1.35f
        ),
        radius = r,
        center = Offset(cx, cyHop)
    )
    drawCircle(color = CartoonOutline, radius = r, center = Offset(cx, cyHop), style = Stroke(width = if (boss != null) outlineW * 1.25f else outlineW))

    // Specular shine dot
    drawOval(color = Color.White.copy(alpha = 0.55f), topLeft = Offset(cx - r * 0.50f, cyHop - r * 0.62f), size = Size(r * 0.34f, r * 0.20f))

    // Shield bubble
    if (m.shield > 0.0) {
        drawCircle(color = Color(0xFF48CAE4).copy(alpha = 0.26f), radius = r * 1.18f, center = Offset(cx, cyHop))
        drawCircle(color = Color(0xFF90E0EF), radius = r * 1.18f, center = Offset(cx, cyHop), style = Stroke(width = 2.4f))
    }

    // Status dots
    if (m.burnTimer > 0f) drawCircle(color = Color(0xFFFF6B35), radius = 4f, center = Offset(cx - r * 0.55f, cyHop - r * 0.6f))
    if (m.poisonTimer > 0f) drawCircle(color = Color(0xFF8AC926), radius = 4f, center = Offset(cx + r * 0.55f, cyHop - r * 0.6f))
    if (m.armorShred > 0.05f) drawCircle(color = Color(0xFFFFB703), radius = 3.5f, center = Offset(cx, cyHop + r * 0.72f))

    // Expressive cartoon eyes
    listOf(-0.30f, 0.30f).forEach { ox ->
        drawCircle(color = Color.White, radius = r * 0.21f, center = Offset(cx + r * ox, cyHop - r * 0.08f))
        drawCircle(color = CartoonOutline, radius = r * 0.105f, center = Offset(cx + r * ox, cyHop - r * 0.06f))
        drawCircle(color = Color.White, radius = r * 0.04f, center = Offset(cx + r * (ox - 0.04f), cyHop - r * 0.10f))
    }
    if (boss != null || m.kind == MonsterKind.ELITE) {
        drawLine(CartoonOutline, Offset(cx - r * 0.52f, cyHop - r * 0.32f), Offset(cx - r * 0.12f, cyHop - r * 0.20f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawLine(CartoonOutline, Offset(cx + r * 0.52f, cyHop - r * 0.32f), Offset(cx + r * 0.12f, cyHop - r * 0.20f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    }

    // Glossy cartoon HP & Shield bar pill
    val bw = r * (if (boss != null) 2.50f else 2.25f)
    val bh = if (boss != null) 10.5f else 7.5f
    val hpRatio = (m.hp / m.maxHp).toFloat().coerceIn(0f, 1f)
    val barTop = cyHop - r - bh - 5f
    drawGlossyHpBar(
        cx = cx,
        topY = barTop,
        width = bw,
        height = bh,
        ratio = hpRatio,
        isBoss = boss != null,
        forceAmber = false
    )
    if (m.shield > 0.0 && m.maxShield > 0.0) {
        val sr = (m.shield / m.maxShield).toFloat().coerceIn(0f, 1f)
        val sbH = 4.6f
        val sbTop = barTop - sbH - 1.5f
        drawRoundRect(color = CartoonOutline, topLeft = Offset(cx - bw / 2f, sbTop), size = Size(bw, sbH), cornerRadius = CornerRadius(sbH / 2f, sbH / 2f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFA5F3FC))),
            topLeft = Offset(cx - bw / 2f + 1f, sbTop + 1f),
            size = Size(((bw - 2f) * sr).coerceAtLeast(0f), (sbH - 2f).coerceAtLeast(1.5f)),
            cornerRadius = CornerRadius(sbH / 2f, sbH / 2f)
        )
    }

    // Affix gems below creep
    if (m.affixes.isNotEmpty() && boss == null) {
        val startX = cx - (m.affixes.size - 1) * 4.5f
        m.affixes.forEachIndexed { idx, af ->
            drawCircle(color = CartoonOutline, radius = 4.2f, center = Offset(startX + idx * 9f, cyHop + r + 5.5f))
            drawCircle(color = Color(af.colorHex), radius = 3.2f, center = Offset(startX + idx * 9f, cyHop + r + 5.5f))
        }
    }
}

private fun DrawScope.drawGlossyHpBar(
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

    // Soft drop shadow
    drawRoundRect(
        color = Color(0x452A1B12),
        topLeft = Offset(left, topY + 1.5f),
        size = Size(width, height),
        cornerRadius = CornerRadius(r, r)
    )
    // Outer cartoon outline
    drawRoundRect(
        color = CartoonOutline,
        topLeft = Offset(left, topY),
        size = Size(width, height),
        cornerRadius = CornerRadius(r, r)
    )
    // Recessed dark track
    drawRoundRect(
        color = Color(0xFF33221C),
        topLeft = Offset(left + pad, topY + pad),
        size = Size((width - pad * 2f).coerceAtLeast(0f), (height - pad * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(r, r)
    )
    // Gradient fill shifting by HP%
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
        // Glossy top white reflection strip
        drawRoundRect(
            color = Color.White.copy(alpha = 0.52f),
            topLeft = Offset(left + pad + 1f, topY + pad + 0.5f),
            size = Size((fillW - 2f).coerceAtLeast(0f), (fillH * 0.36f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(r, r)
        )
    }
    // Subtle 4-segment notches on Boss HP bars
    if (isBoss) {
        for (i in 1..3) {
            val nx = left + width * (i / 4f)
            drawLine(
                color = CartoonOutline.copy(alpha = 0.65f),
                start = Offset(nx, topY + pad),
                end = Offset(nx, topY + height - pad),
                strokeWidth = 1.4f
            )
        }
    }
}

private fun makeStarPath(cx: Float, cy: Float, points: Int, outerR: Float, innerR: Float): Path = Path().apply {
    val step = PI.toFloat() / points
    for (i in 0 until points * 2) {
        val rad = if (i % 2 == 0) outerR else innerR
        val ang = -PI.toFloat() / 2f + i * step
        val x = cx + cos(ang) * rad
        val y = cy + sin(ang) * rad
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
