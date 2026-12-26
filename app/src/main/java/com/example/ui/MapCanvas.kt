package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.game.BossType
import com.example.game.GameEngine
import com.example.game.GameSnapshot
import com.example.game.MapObstacle
import com.example.game.MitamaSoul
import com.example.game.Monster
import com.example.game.MonsterAffix
import com.example.game.MonsterKind
import com.example.game.ObstacleKind
import com.example.game.TowerCategory
import com.example.game.TowerInstance
import com.example.game.TowerSkinId
import com.example.game.TowerType
import com.example.ui.theme.InkDark
import com.example.ui.theme.MossMeadow
import com.example.ui.theme.MossMeadowAlt
import com.example.ui.theme.PathBorder
import com.example.ui.theme.PathStone
import com.example.ui.theme.PondBlue
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.Vermilion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun GameMapCanvas(
    snapshot: GameSnapshot,
    engine: GameEngine,
    selectedTowerId: String?,
    selectedBuildType: TowerType?,
    equippedMap: Map<String, Map<Int, String>>,
    activeSkin: TowerSkinId,
    resetSignal: Int,
    onTileTap: (Int, Int) -> Unit,
    onTileLongPress: (Int, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(1.0f) }
    var panX by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(0f) }
    var panY by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(0f) }

    val map = snapshot.map
    val baseTilePx = remember(canvasSize, map.cols, map.rows) {
        if (canvasSize.width == 0 || canvasSize.height == 0) 36f
        else {
            val fitW = (canvasSize.width.toFloat() * 0.98f) / map.cols
            val fitH = (canvasSize.height.toFloat() * 0.96f) / map.rows
            min(fitW, fitH)
        }
    }

    val tilePx = baseTilePx * zoom
    val worldW = map.cols * tilePx
    val worldH = map.rows * tilePx

    fun clampPan(x: Float, y: Float, tPx: Float): Pair<Float, Float> {
        val w = map.cols * tPx
        val h = map.rows * tPx
        val maxOffX = ((w - canvasSize.width).coerceAtLeast(0f)) * 0.5f + tPx * 1.2f
        val maxOffY = ((h - canvasSize.height).coerceAtLeast(0f)) * 0.5f + tPx * 1.2f
        return x.coerceIn(-maxOffX, maxOffX) to y.coerceIn(-maxOffY, maxOffY)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(map.id, resetSignal) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(0.85f, 2.8f)
                        val nextTile = baseTilePx * nextZoom
                        val (cx, cy) = clampPan(panX + pan.x, panY + pan.y, nextTile)
                        zoom = nextZoom
                        panX = cx
                        panY = cy
                    }
                }
                .pointerInput(map.id, resetSignal, selectedBuildType, selectedTowerId) {
                    detectTapGestures(
                        onTap = { offset ->
                            val originX = (canvasSize.width - worldW) * 0.5f + panX
                            val originY = (canvasSize.height - worldH) * 0.5f + panY
                            val gx = ((offset.x - originX) / tilePx).toInt()
                            val gy = ((offset.y - originY) / tilePx).toInt()
                            if (gx in 0 until map.cols && gy in 0 until map.rows) {
                                onTileTap(gx, gy)
                            }
                        },
                        onLongPress = { offset ->
                            val originX = (canvasSize.width - worldW) * 0.5f + panX
                            val originY = (canvasSize.height - worldH) * 0.5f + panY
                            val gx = ((offset.x - originX) / tilePx).toInt()
                            val gy = ((offset.y - originY) / tilePx).toInt()
                            if (gx in 0 until map.cols && gy in 0 until map.rows) {
                                onTileLongPress(gx, gy)
                            }
                        }
                    )
                }
        ) {
            // Frame reference to keep animated canvas invalidating cleanly
            val frameTick = snapshot.frameVersion

            // Sunny warm garden backdrop outside map edges
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF4F8938), Color(0xFF63A244), Color(0xFF437A30))
                )
            )

            val originX = (size.width - worldW) * 0.5f + panX
            val originY = (size.height - worldH) * 0.5f + panY

            // 1. Cozy warm wooden garden frame + beveled rim
            drawRoundRect(
                color = Color(0xFF4F3017),
                topLeft = Offset(originX - 11f, originY - 11f),
                size = Size(worldW + 22f, worldH + 22f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFC88C52), Color(0xFF9C6634)),
                    originY - 8f, originY + worldH + 8f
                ),
                topLeft = Offset(originX - 8f, originY - 8f),
                size = Size(worldW + 16f, worldH + 16f),
                cornerRadius = CornerRadius(19f, 19f)
            )
            drawRoundRect(
                color = Color(0xFF5D3A1B),
                topLeft = Offset(originX - 3f, originY - 3f),
                size = Size(worldW + 6f, worldH + 6f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            for (gy in 0 until map.rows) {
                for (gx in 0 until map.cols) {
                    val left = originX + gx * tilePx
                    val top = originY + gy * tilePx
                    if (left + tilePx < -tilePx || left > size.width + tilePx || top + tilePx < -tilePx || top > size.height + tilePx) continue
                    val isWater = (gx to gy) in map.waterTiles
                    val tileColor = when {
                        isWater -> PondBlue
                        (gx + gy) % 2 == 0 -> MossMeadow
                        else -> MossMeadowAlt
                    }
                    drawRect(
                        color = tileColor,
                        topLeft = Offset(left, top),
                        size = Size(tilePx + 0.6f, tilePx + 0.6f)
                    )
                    if (isWater) {
                        val ripple = (sin(frameTick * 0.08 + gx + gy) * 0.5 + 0.5).toFloat()
                        drawCircle(
                            color = Color.White.copy(alpha = 0.34f * ripple),
                            radius = tilePx * (0.18f + 0.14f * ripple),
                            center = Offset(left + tilePx * 0.5f, top + tilePx * 0.5f),
                            style = Stroke(width = 2f)
                        )
                        drawRect(
                            color = Color(0xFF9CEBFC).copy(alpha = 0.25f),
                            topLeft = Offset(left + tilePx * 0.12f, top + tilePx * 0.14f),
                            size = Size(tilePx * 0.36f, tilePx * 0.09f)
                        )
                    } else if ((gx to gy) !in map.path && (gx to gy) !in map.decorTrees) {
                        drawGrassDetails(left, top, tilePx, gx, gy)
                        if (selectedBuildType != null) {
                            // Crisp buildable guide dot
                            drawCircle(
                                color = Color(0xFFFFFFFF).copy(alpha = 0.30f),
                                radius = tilePx * 0.075f,
                                center = Offset(left + tilePx * 0.5f, top + tilePx * 0.5f)
                            )
                        }
                    }
                }
            }

            // 2. Winding cookie-sand path with cartoon outline, curb & animated trail
            val pathStroke = Path().apply {
                map.path.forEachIndexed { i, (px, py) ->
                    val cx = originX + (px + 0.5f) * tilePx
                    val cy = originY + (py + 0.5f) * tilePx
                    if (i == 0) moveTo(cx, cy) else lineTo(cx, cy)
                }
            }
            drawPath(
                path = pathStroke,
                color = Color(0x403A5922),
                style = Stroke(width = tilePx * 1.00f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = pathStroke,
                color = Color(0xFF7D562E),
                style = Stroke(width = tilePx * 0.94f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = pathStroke,
                color = PathBorder,
                style = Stroke(width = tilePx * 0.86f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = pathStroke,
                color = PathStone,
                style = Stroke(width = tilePx * 0.72f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Soft sunny cream center trail with directional stepping dash
            drawPath(
                path = pathStroke,
                color = Color(0xFFD6B278).copy(alpha = 0.45f),
                style = Stroke(
                    width = tilePx * 0.08f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(tilePx * 0.24f, tilePx * 0.34f), (frameTick * -0.9f))
                )
            )

            // 3. Decorative Cartoon Apple Trees
            map.decorTrees.forEach { (tx, ty) ->
                val cx = originX + (tx + 0.5f) * tilePx
                val cy = originY + (ty + 0.5f) * tilePx
                drawGardenTreeFancy(cx, cy, tilePx, frameTick)
            }

            // 4. Monster Entrance Wooden Archway
            val startTile = map.path.first()
            drawGardenPortalFancy(
                originX + (startTile.first + 0.5f) * tilePx,
                originY + (startTile.second + 0.5f) * tilePx,
                tilePx,
                frameTick
            )

            // 5. Sacred Smiling Golden Carrot Core (Goal)
            val endTile = map.path.last()
            drawCuteCarrotCore(
                originX + (endTile.first + 0.5f) * tilePx,
                originY + (endTile.second + 0.5f) * tilePx,
                tilePx,
                snapshot.coreHp,
                snapshot.maxCoreHp,
                frameTick
            )

            // 6. Destructible Obstacles (Carrot Fantasy style!)
            snapshot.obstacles.forEach { obs ->
                val cx = originX + (obs.gx + 0.5f) * tilePx
                val cy = originY + (obs.gy + 0.5f) * tilePx
                drawObstacleFancy(cx, cy, tilePx, obs, obs.id == snapshot.focusedObstacleId)
            }

            // 7. Stackable Aura Connection Beams (behind towers)
            val auraLinks = engine.getAuraLinks()
            auraLinks.forEach { (aura, target, colorHex) ->
                val aPos = Offset(originX + (aura.gx + 0.5f) * tilePx, originY + (aura.gy + 0.5f) * tilePx)
                val tPos = Offset(originX + (target.gx + 0.5f) * tilePx, originY + (target.gy + 0.5f) * tilePx)
                drawLine(
                    color = Color(colorHex).copy(alpha = 0.42f),
                    start = aPos,
                    end = tPos,
                    strokeWidth = (tilePx * 0.065f).coerceAtLeast(2f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), -(frameTick * 1.4f))
                )
            }

            // 8. Selected Tower range ring
            val selectedTower = snapshot.towers.firstOrNull { it.id == selectedTowerId }
            if (selectedTower != null) {
                val stats = engine.computeTowerStats(selectedTower)
                val cx = originX + (selectedTower.gx + 0.5f) * tilePx
                val cy = originY + (selectedTower.gy + 0.5f) * tilePx
                val r = stats.rangeTiles * tilePx
                val ringColor = if (selectedTower.type.category == TowerCategory.AURA) Color(selectedTower.type.accentHex) else Color(0xFFFFF3B0)
                drawCircle(color = ringColor.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
                drawCircle(color = ringColor.copy(alpha = 0.78f), radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
            }

            // 9. Towers (all 20 unique silhouettes + equipped Tower Skin!)
            snapshot.towers.forEach { tower ->
                val cx = originX + (tower.gx + 0.5f) * tilePx
                val cy = originY + (tower.gy + 0.5f) * tilePx
                val stats = engine.computeTowerStats(tower)
                val soulCount = equippedMap[tower.id]?.size ?: 0
                drawTowerFancy(cx, cy, tilePx, tower, tower.id == selectedTowerId, stats.stackedAuraSources, soulCount, activeSkin, frameTick)
            }

            // 10. Ring effects (AoE / pulse / boss skills)
            snapshot.rings.forEach { ring ->
                val progress = 1f - (ring.life / ring.maxLife).coerceIn(0f, 1f)
                val cx = originX + ring.x * tilePx
                val cy = originY + ring.y * tilePx
                val rad = ring.maxRadius * tilePx * (0.25f + 0.75f * progress)
                drawCircle(
                    color = Color(ring.colorHex).copy(alpha = (1f - progress) * 0.75f),
                    radius = rad,
                    center = Offset(cx, cy),
                    style = Stroke(width = (tilePx * 0.14f * (1f - progress)).coerceAtLeast(2f))
                )
            }

            // 11. Monsters & 7 Bosses
            snapshot.monsters.sortedBy { it.y }.forEach { m ->
                val cx = originX + m.x * tilePx
                val cy = originY + m.y * tilePx
                drawMonsterFancy(cx, cy, tilePx, m, frameTick)
            }

            // 12. Beams & Chain Lightning
            snapshot.beams.forEach { beam ->
                val alpha = (beam.life / beam.maxLife).coerceIn(0f, 1f)
                for (i in 0 until beam.points.lastIndex) {
                    val p1 = beam.points[i]
                    val p2 = beam.points[i + 1]
                    drawLine(
                        color = Color(beam.colorHex).copy(alpha = alpha),
                        start = Offset(originX + p1.first * tilePx, originY + p1.second * tilePx),
                        end = Offset(originX + p2.first * tilePx, originY + p2.second * tilePx),
                        strokeWidth = beam.width * (tilePx / 42f).coerceAtLeast(0.8f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = alpha * 0.85f),
                        start = Offset(originX + p1.first * tilePx, originY + p1.second * tilePx),
                        end = Offset(originX + p2.first * tilePx, originY + p2.second * tilePx),
                        strokeWidth = (beam.width * 0.42f) * (tilePx / 42f).coerceAtLeast(0.6f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 13. Projectiles
            snapshot.projectiles.forEach { p ->
                val px = originX + p.x * tilePx
                val py = originY + p.y * tilePx
                val r = when (p.type) {
                    TowerType.METEOR_MORTAR -> tilePx * 0.22f
                    TowerType.FLAME_CANNON, TowerType.BLIZZARD -> tilePx * 0.16f
                    else -> tilePx * 0.12f
                }
                drawCircle(color = Color(p.type.accentHex), radius = r, center = Offset(px, py))
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.45f, center = Offset(px, py))
            }

            // 14. Floating damage, crit, gold & skill text (thick cartoon outline + juicy bounce pop!)
            val fillPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
                style = android.graphics.Paint.Style.FILL
            }
            val strokePaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = fillPaint.typeface
                style = android.graphics.Paint.Style.STROKE
                strokeJoin = android.graphics.Paint.Join.ROUND
                strokeCap = android.graphics.Paint.Cap.ROUND
            }
            val nc = drawContext.canvas.nativeCanvas
            snapshot.floatingTexts.forEach { ft ->
                val lifeFrac = (ft.life / ft.maxLife.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                val age = 1f - lifeFrac
                // Crisp elastic pop-in at spawn, settling cleanly
                val popScale = when {
                    age < 0.14f -> 0.85f + (age / 0.14f) * (if (ft.isLarge) 0.70f else 0.50f)
                    age < 0.30f -> (if (ft.isLarge) 1.55f else 1.35f) - ((age - 0.14f) / 0.16f) * (if (ft.isLarge) 0.42f else 0.32f)
                    else -> if (ft.isLarge) 1.13f else 1.03f
                }
                val alpha = (if (lifeFrac < 0.35f) lifeFrac / 0.35f else 1f).let { (it * 255).toInt() }
                val baseSize = (if (ft.isLarge) 17f else 13f) * (tilePx / 38f).coerceIn(0.85f, 1.38f) * popScale
                val fx = originX + ft.x * tilePx
                val fy = originY + ft.y * tilePx

                strokePaint.textSize = baseSize
                strokePaint.strokeWidth = (baseSize * 0.34f).coerceIn(4.2f, 8.5f)
                // Warm dark chocolate cartoon outline
                strokePaint.color = android.graphics.Color.argb(alpha, 56, 30, 18)
                nc.drawText(ft.text, fx, fy + 1.8f, strokePaint)
                nc.drawText(ft.text, fx, fy, strokePaint)

                fillPaint.textSize = baseSize
                val c = Color(ft.colorHex)
                fillPaint.color = android.graphics.Color.argb(
                    alpha,
                    (c.red * 255).toInt(),
                    (c.green * 255).toInt(),
                    (c.blue * 255).toInt()
                )
                nc.drawText(ft.text, fx, fy, fillPaint)
            }

            // 15. Subtle drifting sunny meadow sparkles
            for (i in 0 until 10) {
                val px = ((i * 197 + frameTick * 1.0f) % (size.width + 60f)) - 30f
                val py = ((i * 131 + frameTick * 0.55f + sin(frameTick * 0.04 + i) * 18).toFloat() % (size.height + 40f)) - 20f
                drawCircle(color = Color(0xFFFFF3A8).copy(alpha = 0.50f), radius = 3.6f, center = Offset(px, py))
            }
        }

        // Live Interactive Minimap (top-start)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 6.dp, top = 6.dp)
                .size(width = 84.dp, height = 52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xC2183629))
                .border(1.2.dp, Color(0xFFFFD84D).copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                .clickable {
                    zoom = 1.0f
                    panX = 0f
                    panY = 0f
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                val cw = size.width / map.cols
                val ch = size.height / map.rows
                val mp = Path().apply {
                    map.path.forEachIndexed { i, (x, y) ->
                        val px = (x + 0.5f) * cw
                        val py = (y + 0.5f) * ch
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                }
                drawPath(mp, color = PathStone.copy(alpha = 0.85f), style = Stroke(width = 2.4f))
                snapshot.towers.forEach { t ->
                    drawCircle(
                        color = Color(t.type.accentHex),
                        radius = 2.2f,
                        center = Offset((t.gx + 0.5f) * cw, (t.gy + 0.5f) * ch)
                    )
                }
                snapshot.monsters.forEach { m ->
                    drawCircle(
                        color = if (m.bossType != null) Color(0xFFFF3B30) else Color(0xFFFF8FAB),
                        radius = if (m.bossType != null) 3.8f else 1.8f,
                        center = Offset(m.x * cw, m.y * ch)
                    )
                }
                // Viewport rectangle
                if (canvasSize.width > 0 && tilePx > 0f) {
                    val originX = (canvasSize.width - worldW) * 0.5f + panX
                    val originY = (canvasSize.height - worldH) * 0.5f + panY
                    val vx = ((-originX) / tilePx).coerceIn(0f, map.cols.toFloat())
                    val vy = ((-originY) / tilePx).coerceIn(0f, map.rows.toFloat())
                    val vw = (canvasSize.width / tilePx).coerceAtMost(map.cols - vx)
                    val vh = (canvasSize.height / tilePx).coerceAtMost(map.rows - vy)
                    drawRect(
                        color = Color(0xFFF5C542),
                        topLeft = Offset(vx * cw, vy * ch),
                        size = Size(vw * cw, vh * ch),
                        style = Stroke(width = 1.4f)
                    )
                }
            }
        }
    }
}


