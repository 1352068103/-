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
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(1.18f) }
    var panX by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(0f) }
    var panY by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(0f) }

    val map = snapshot.map
    val baseTilePx = remember(canvasSize, map.cols, map.rows) {
        if (canvasSize.width == 0 || canvasSize.height == 0) 48f
        else {
            val fitW = canvasSize.width.toFloat() / map.cols
            val fitH = canvasSize.height.toFloat() / map.rows
            maxOf(fitW, fitH) * 0.72f
        }
    }

    val tilePx = baseTilePx * zoom
    val worldW = map.cols * tilePx
    val worldH = map.rows * tilePx

    fun clampPan(x: Float, y: Float, tPx: Float): Pair<Float, Float> {
        val w = map.cols * tPx
        val h = map.rows * tPx
        val maxOffX = ((w - canvasSize.width).coerceAtLeast(0f)) * 0.5f + tPx * 1.5f
        val maxOffY = ((h - canvasSize.height).coerceAtLeast(0f)) * 0.5f + tPx * 2.2f
        return x.coerceIn(-maxOffX, maxOffX) to y.coerceIn(-maxOffY, maxOffY)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(map.id, resetSignal) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(0.62f, 2.35f)
                        val nextTile = baseTilePx * nextZoom
                        val (cx, cy) = clampPan(panX + pan.x, panY + pan.y, nextTile)
                        zoom = nextZoom
                        panX = cx
                        panY = cy
                    }
                }
                .pointerInput(map.id, resetSignal, selectedBuildType, selectedTowerId) {
                    detectTapGestures { offset ->
                        val originX = (canvasSize.width - worldW) * 0.5f + panX
                        val originY = (canvasSize.height - worldH) * 0.5f + panY
                        val gx = ((offset.x - originX) / tilePx).toInt()
                        val gy = ((offset.y - originY) / tilePx).toInt()
                        if (gx in 0 until map.cols && gy in 0 until map.rows) {
                            onTileTap(gx, gy)
                        }
                    }
                }
        ) {
            // Frame reference to keep animated canvas invalidating cleanly
            val frameTick = snapshot.frameVersion

            // Warm sunlit garden backdrop outside map edges
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF3E6B33), Color(0xFF4F7E3D), Color(0xFF355C2C))
                )
            )

            val originX = (size.width - worldW) * 0.5f + panX
            val originY = (size.height - worldH) * 0.5f + panY

            // 1. Grass checkerboard & subtle map border
            drawRoundRect(
                color = Color(0xFF2B4A23),
                topLeft = Offset(originX - 8f, originY - 8f),
                size = Size(worldW + 16f, worldH + 16f),
                cornerRadius = CornerRadius(18f, 18f)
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
                            color = Color.White.copy(alpha = 0.22f * ripple),
                            radius = tilePx * (0.20f + 0.14f * ripple),
                            center = Offset(left + tilePx * 0.5f, top + tilePx * 0.5f),
                            style = Stroke(width = 2f)
                        )
                    } else if ((gx to gy) !in map.path && (gx to gy) !in map.decorTrees && selectedBuildType != null) {
                        // Subtle buildable grid dot
                        drawCircle(
                            color = Color(0xFFFFFFFF).copy(alpha = 0.11f),
                            radius = tilePx * 0.055f,
                            center = Offset(left + tilePx * 0.5f, top + tilePx * 0.5f)
                        )
                    }
                }
            }

            // 2. Winding stone path with curb border & stepping stones
            val pathStroke = Path().apply {
                map.path.forEachIndexed { i, (px, py) ->
                    val cx = originX + (px + 0.5f) * tilePx
                    val cy = originY + (py + 0.5f) * tilePx
                    if (i == 0) moveTo(cx, cy) else lineTo(cx, cy)
                }
            }
            drawPath(
                path = pathStroke,
                color = PathBorder,
                style = Stroke(width = tilePx * 0.90f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = pathStroke,
                color = PathStone,
                style = Stroke(width = tilePx * 0.74f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Dashed center paving trail showing direction
            drawPath(
                path = pathStroke,
                color = Color(0xFFCBB082).copy(alpha = 0.55f),
                style = Stroke(
                    width = tilePx * 0.08f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(tilePx * 0.28f, tilePx * 0.34f), (frameTick * -0.9f))
                )
            )

            // 3. Decorative Cartoon Apple Trees
            map.decorTrees.forEach { (tx, ty) ->
                val cx = originX + (tx + 0.5f) * tilePx
                val cy = originY + (ty + 0.5f) * tilePx
                drawGardenTree(cx, cy, tilePx, frameTick)
            }

            // 4. Monster Entrance Wooden Archway
            val startTile = map.path.first()
            drawGardenPortal(
                originX + (startTile.first + 0.5f) * tilePx,
                originY + (startTile.second + 0.5f) * tilePx,
                tilePx
            )

            // 5. Sacred Spirit Radish Core (Goal)
            val endTile = map.path.last()
            drawSpiritRadishCore(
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
                drawObstacle(cx, cy, tilePx, obs, obs.id == snapshot.focusedObstacleId)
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
                drawTower(cx, cy, tilePx, tower, tower.id == selectedTowerId, stats.stackedAuraSources, soulCount, activeSkin, frameTick)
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
                drawMonster(cx, cy, tilePx, m, frameTick)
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

            // 14. Floating damage, gold & skill text
            val textPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
            }
            snapshot.floatingTexts.forEach { ft ->
                val alpha = ((ft.life / ft.maxLife).coerceIn(0f, 1f) * 255).toInt()
                textPaint.textSize = (if (ft.isLarge) 15f else 11.5f) * (tilePx / 38f).coerceIn(0.85f, 1.35f)
                textPaint.color = android.graphics.Color.argb(alpha, 25, 15, 10)
                val fx = originX + ft.x * tilePx
                val fy = originY + ft.y * tilePx
                drawContext.canvas.nativeCanvas.drawText(ft.text, fx + 1.5f, fy + 1.5f, textPaint)
                val c = Color(ft.colorHex)
                textPaint.color = android.graphics.Color.argb(
                    alpha,
                    (c.red * 255).toInt(),
                    (c.green * 255).toInt(),
                    (c.blue * 255).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(ft.text, fx, fy, textPaint)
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
                .padding(start = 10.dp, top = 64.dp)
                .size(width = 104.dp, height = 64.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC183629))
                .border(1.5.dp, Color(0xFFD99B26).copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                .clickable {
                    zoom = 0.80f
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

private fun DrawScope.drawGardenTree(cx: Float, cy: Float, tilePx: Float, tick: Long) {
    val sway = sin(tick * 0.04 + cx * 0.02).toFloat() * tilePx * 0.025f
    drawCircle(color = Color(0xFF1F3B1F).copy(alpha = 0.28f), radius = tilePx * 0.38f, center = Offset(cx + 3f, cy + 5f))
    drawRect(color = Color(0xFF795548), topLeft = Offset(cx - tilePx * 0.09f, cy + tilePx * 0.05f), size = Size(tilePx * 0.18f, tilePx * 0.28f))
    drawCircle(color = Color(0xFF2E8B57), radius = tilePx * 0.34f, center = Offset(cx + sway, cy - tilePx * 0.06f))
    drawCircle(color = Color(0xFF4CC96F), radius = tilePx * 0.24f, center = Offset(cx - tilePx * 0.10f + sway, cy - tilePx * 0.12f))
    // Tiny cheerful red apples
    drawCircle(color = Color(0xFFFF595E), radius = tilePx * 0.065f, center = Offset(cx - tilePx * 0.14f + sway, cy - tilePx * 0.04f))
    drawCircle(color = Color(0xFFFF595E), radius = tilePx * 0.065f, center = Offset(cx + tilePx * 0.15f + sway, cy - tilePx * 0.12f))
    drawCircle(color = Color(0xFFFFCA3A), radius = tilePx * 0.055f, center = Offset(cx + tilePx * 0.05f + sway, cy + tilePx * 0.08f))
}

private fun DrawScope.drawGardenPortal(cx: Float, cy: Float, tilePx: Float) {
    val w = tilePx * 0.86f
    val h = tilePx * 0.72f
    // Cozy wooden garden entrance arch
    drawRoundRect(
        color = Color(0xFF3E2C47),
        topLeft = Offset(cx - w * 0.34f, cy - h * 0.28f),
        size = Size(w * 0.68f, h * 0.72f),
        cornerRadius = CornerRadius(tilePx * 0.28f, tilePx * 0.28f)
    )
    drawRect(color = Color(0xFF8D5524), topLeft = Offset(cx - w * 0.38f, cy - h * 0.34f), size = Size(tilePx * 0.14f, h * 0.82f))
    drawRect(color = Color(0xFF8D5524), topLeft = Offset(cx + w * 0.24f, cy - h * 0.34f), size = Size(tilePx * 0.14f, h * 0.82f))
    drawRoundRect(
        color = Color(0xFFA46B39),
        topLeft = Offset(cx - w * 0.46f, cy - h * 0.44f),
        size = Size(w * 0.92f, tilePx * 0.18f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Little bright flowers on top of the arch
    drawCircle(color = Color(0xFFFFD166), radius = tilePx * 0.07f, center = Offset(cx - tilePx * 0.18f, cy - h * 0.38f))
    drawCircle(color = Color(0xFFFF5C8A), radius = tilePx * 0.07f, center = Offset(cx + tilePx * 0.16f, cy - h * 0.38f))
}

private fun DrawScope.drawSpiritRadishCore(
    cx: Float, cy: Float, tilePx: Float, hp: Int, maxHp: Int, tick: Long
) {
    val bob = sin(tick * 0.09).toFloat() * tilePx * 0.05f
    // Glowing sunny halo
    drawCircle(
        color = Color(0xFFFFD84D).copy(alpha = 0.28f),
        radius = tilePx * 0.58f,
        center = Offset(cx, cy)
    )
    // Bright leafy carrot sprout
    drawCircle(color = Color(0xFF26A65B), radius = tilePx * 0.16f, center = Offset(cx - tilePx * 0.13f, cy - tilePx * 0.36f + bob))
    drawCircle(color = Color(0xFF52C77E), radius = tilePx * 0.18f, center = Offset(cx + tilePx * 0.02f, cy - tilePx * 0.42f + bob))
    drawCircle(color = Color(0xFF26A65B), radius = tilePx * 0.15f, center = Offset(cx + tilePx * 0.15f, cy - tilePx * 0.34f + bob))
    // Plump cheerful orange carrot body
    drawOval(
        color = Color(0xFFFF8C24),
        topLeft = Offset(cx - tilePx * 0.31f, cy - tilePx * 0.27f + bob),
        size = Size(tilePx * 0.62f, tilePx * 0.64f)
    )
    drawOval(
        color = Color(0xFFFFB74D),
        topLeft = Offset(cx - tilePx * 0.22f, cy - tilePx * 0.20f + bob),
        size = Size(tilePx * 0.26f, tilePx * 0.22f)
    )
    drawOval(
        color = Color(0xFFC85A0A),
        topLeft = Offset(cx - tilePx * 0.31f, cy - tilePx * 0.27f + bob),
        size = Size(tilePx * 0.62f, tilePx * 0.64f),
        style = Stroke(width = 2.6f)
    )
    // Smiling cute eyes & blush
    drawCircle(color = InkDark, radius = tilePx * 0.05f, center = Offset(cx - tilePx * 0.11f, cy + bob))
    drawCircle(color = InkDark, radius = tilePx * 0.05f, center = Offset(cx + tilePx * 0.11f, cy + bob))
    drawCircle(color = Color(0xFFFF5C8A).copy(alpha = 0.65f), radius = tilePx * 0.055f, center = Offset(cx - tilePx * 0.20f, cy + tilePx * 0.08f + bob))
    drawCircle(color = Color(0xFFFF5C8A).copy(alpha = 0.65f), radius = tilePx * 0.055f, center = Offset(cx + tilePx * 0.20f, cy + tilePx * 0.08f + bob))
    // HP pill
    val barW = tilePx * 0.92f
    val ratio = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    drawRoundRect(
        color = Color(0xCC1D3326),
        topLeft = Offset(cx - barW / 2f, cy + tilePx * 0.42f),
        size = Size(barW, tilePx * 0.16f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = if (ratio > 0.4f) Color(0xFF52C77E) else Color(0xFFFF595E),
        topLeft = Offset(cx - barW / 2f + 1.5f, cy + tilePx * 0.42f + 1.5f),
        size = Size((barW - 3f) * ratio, (tilePx * 0.16f - 3f).coerceAtLeast(2f)),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawObstacle(
    cx: Float, cy: Float, tilePx: Float, obs: MapObstacle, focused: Boolean
) {
    val c = if (obs.hitFlash > 0.2f) Color.White else Color(obs.kind.colorHex)
    when (obs.kind) {
        ObstacleKind.MOSS_ROCK -> {
            drawOval(color = c, topLeft = Offset(cx - tilePx * 0.36f, cy - tilePx * 0.28f), size = Size(tilePx * 0.72f, tilePx * 0.58f))
        }
        ObstacleKind.BAMBOO_CLUMP -> {
            drawCircle(color = c, radius = tilePx * 0.22f, center = Offset(cx - tilePx * 0.12f, cy - tilePx * 0.06f))
            drawCircle(color = Color(0xFF5FA66B), radius = tilePx * 0.22f, center = Offset(cx + tilePx * 0.12f, cy + tilePx * 0.05f))
        }
        ObstacleKind.STONE_LANTERN -> {
            drawRect(color = c, topLeft = Offset(cx - tilePx * 0.24f, cy - tilePx * 0.26f), size = Size(tilePx * 0.48f, tilePx * 0.52f))
            drawCircle(color = Color(0xFFFFE066), radius = tilePx * 0.12f, center = Offset(cx, cy))
        }
        ObstacleKind.GOLDEN_CHEST -> {
            drawRoundRect(color = c, topLeft = Offset(cx - tilePx * 0.32f, cy - tilePx * 0.24f), size = Size(tilePx * 0.64f, tilePx * 0.48f), cornerRadius = CornerRadius(6f, 6f))
            drawRect(color = Color(0xFF8C2018), topLeft = Offset(cx - tilePx * 0.32f, cy - tilePx * 0.04f), size = Size(tilePx * 0.64f, tilePx * 0.10f))
        }
        ObstacleKind.SHRINE_SEAL -> {
            drawRoundRect(color = c, topLeft = Offset(cx - tilePx * 0.24f, cy - tilePx * 0.34f), size = Size(tilePx * 0.48f, tilePx * 0.68f), cornerRadius = CornerRadius(8f, 8f))
            drawCircle(color = Color(0xFFF5C542), radius = tilePx * 0.12f, center = Offset(cx, cy - tilePx * 0.06f))
        }
    }
    if (obs.hp < obs.maxHp) {
        val bw = tilePx * 0.72f
        val r = (obs.hp / obs.maxHp).toFloat().coerceIn(0f, 1f)
        drawRect(color = Color(0xCC000000), topLeft = Offset(cx - bw / 2f, cy + tilePx * 0.30f), size = Size(bw, 5f))
        drawRect(color = Color(0xFFF5C542), topLeft = Offset(cx - bw / 2f, cy + tilePx * 0.30f), size = Size(bw * r, 5f))
    }
    if (focused) {
        drawCircle(color = Color(0xFFFF3B30), radius = tilePx * 0.44f, center = Offset(cx, cy), style = Stroke(width = 3f))
    }
}

private fun DrawScope.drawTower(
    cx: Float, cy: Float, tilePx: Float, tower: TowerInstance,
    selected: Boolean, auraStacks: Int, soulCount: Int, skin: TowerSkinId, tick: Long
) {
    val type = tower.type
    val useSkin = skin != TowerSkinId.DEFAULT
    val baseColor = if (useSkin) Color(skin.plateHex) else Color(type.colorHex)
    val accent = if (useSkin) Color(skin.accentHex) else Color(type.accentHex)
    val plinthColor = if (selected) Color(0xFFF5C542) else Color(skin.baseHex)
    val pulse = 1f + tower.pulseAnim * 0.18f

    // Skin glowing rim & crown halo
    if (useSkin && skin.glowHex != 0L) {
        val gp = (sin(tick * 0.09 + tower.gx + tower.gy) * 0.5 + 0.5).toFloat()
        drawCircle(
            color = Color(skin.glowHex).copy(alpha = 0.22f + 0.16f * gp),
            radius = tilePx * (0.48f + (if (skin.hasCrownRim) 0.08f else 0.03f) * gp),
            center = Offset(cx, cy),
            style = Stroke(width = if (skin.hasCrownRim) 3.5f else 2f)
        )
    }

    // Aura pulsing ground halo for support aura towers
    if (type.category == TowerCategory.AURA) {
        val p = (sin(tick * 0.08 + tower.gx) * 0.5 + 0.5).toFloat()
        drawCircle(
            color = accent.copy(alpha = 0.24f + 0.14f * p),
            radius = tilePx * (0.49f + 0.10f * p),
            center = Offset(cx, cy),
            style = Stroke(width = 2.6f)
        )
    }

    // Shadow & plinth base
    drawCircle(color = Color(0x44000000), radius = tilePx * 0.42f, center = Offset(cx + 2f, cy + 4f))
    drawRoundRect(
        color = plinthColor,
        topLeft = Offset(cx - tilePx * 0.41f, cy - tilePx * 0.41f),
        size = Size(tilePx * 0.82f, tilePx * 0.82f),
        cornerRadius = CornerRadius(tilePx * (if (skin.hasCrownRim) 0.28f else 0.20f), tilePx * (if (skin.hasCrownRim) 0.28f else 0.20f))
    )
    if (skin.hasCrownRim) {
        drawRoundRect(
            color = accent,
            topLeft = Offset(cx - tilePx * 0.41f, cy - tilePx * 0.41f),
            size = Size(tilePx * 0.82f, tilePx * 0.82f),
            cornerRadius = CornerRadius(tilePx * 0.28f, tilePx * 0.28f),
            style = Stroke(width = 2.2f)
        )
    }
    drawRoundRect(
        color = baseColor,
        topLeft = Offset(cx - tilePx * 0.34f * pulse, cy - tilePx * 0.34f * pulse),
        size = Size(tilePx * 0.68f * pulse, tilePx * 0.68f * pulse),
        cornerRadius = CornerRadius(tilePx * 0.16f, tilePx * 0.16f)
    )

    // Orbiting sparkles/petals for Epic & Mythic skins
    if (skin.hasOrbitSparks) {
        for (i in 0 until 3) {
            val ang = tick * 0.06f + i * (2f * PI.toFloat() / 3f) + tower.gx
            val ox = cx + cos(ang) * tilePx * 0.45f
            val oy = cy + sin(ang) * tilePx * 0.45f
            drawCircle(color = accent, radius = tilePx * 0.075f, center = Offset(ox, oy))
        }
    }

    // Rotating turret silhouette
    rotate(degrees = (tower.angleRad * 180f / PI.toFloat()), pivot = Offset(cx, cy)) {
        when (type.category) {
            TowerCategory.AURA -> {
                // Star/lantern emblem
                for (i in 0 until 4) {
                    rotate(degrees = i * 45f, pivot = Offset(cx, cy)) {
                        drawRect(color = accent, topLeft = Offset(cx - tilePx * 0.09f, cy - tilePx * 0.24f), size = Size(tilePx * 0.18f, tilePx * 0.48f))
                    }
                }
            }
            TowerCategory.ECONOMY -> {
                drawCircle(color = accent, radius = tilePx * 0.22f, center = Offset(cx, cy))
                drawCircle(color = Vermilion, radius = tilePx * 0.10f, center = Offset(cx, cy))
            }
            TowerCategory.CONTROL -> {
                drawCircle(color = accent, radius = tilePx * 0.18f, center = Offset(cx, cy))
                drawCircle(color = Color.White.copy(alpha = 0.7f), radius = tilePx * 0.08f, center = Offset(cx + tilePx * 0.10f, cy))
            }
            TowerCategory.ATTACK -> {
                drawRect(color = accent, topLeft = Offset(cx, cy - tilePx * 0.08f), size = Size(tilePx * 0.34f, tilePx * 0.16f))
                drawCircle(color = accent, radius = tilePx * 0.16f, center = Offset(cx, cy))
            }
        }
    }

    // Sealed or Slowed visual overlay from Boss skills!
    if (tower.sealTimer > 0f) {
        drawRoundRect(
            color = Color(0xFF90E0EF).copy(alpha = 0.55f),
            topLeft = Offset(cx - tilePx * 0.40f, cy - tilePx * 0.40f),
            size = Size(tilePx * 0.80f, tilePx * 0.80f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 3.5f)
        )
    } else if (tower.slowAuraTimer > 0f) {
        drawCircle(color = Color(0xFFB5179E).copy(alpha = 0.55f), radius = tilePx * 0.43f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
    }

    // Level pill (unlimited!)
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (tilePx * 0.25f).coerceIn(9f, 15f)
        isFakeBoldText = true
        color = android.graphics.Color.WHITE
    }
    drawRoundRect(
        color = Color(0xDD183629),
        topLeft = Offset(cx - tilePx * 0.28f, cy + tilePx * 0.20f),
        size = Size(tilePx * 0.56f, tilePx * 0.24f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawContext.canvas.nativeCanvas.drawText("L${tower.level}", cx, cy + tilePx * 0.38f, paint)

    // Stackable aura count badge (top-right)
    if (auraStacks > 0) {
        drawCircle(color = Color(0xFFF5C542), radius = tilePx * 0.16f, center = Offset(cx + tilePx * 0.30f, cy - tilePx * 0.30f))
        paint.color = android.graphics.Color.BLACK
        paint.textSize = (tilePx * 0.20f).coerceIn(8f, 12f)
        drawContext.canvas.nativeCanvas.drawText("x$auraStacks", cx + tilePx * 0.30f, cy - tilePx * 0.24f, paint)
    }
    // Equipped Mitama dot indicator (top-left)
    if (soulCount > 0) {
        drawCircle(color = Color(0xFF9D4EDD), radius = tilePx * 0.14f, center = Offset(cx - tilePx * 0.30f, cy - tilePx * 0.30f))
        paint.color = android.graphics.Color.WHITE
        paint.textSize = (tilePx * 0.18f).coerceIn(7f, 11f)
        drawContext.canvas.nativeCanvas.drawText("$soulCount", cx - tilePx * 0.30f, cy - tilePx * 0.24f, paint)
    }
}

private fun DrawScope.drawMonster(cx: Float, cy: Float, tilePx: Float, m: Monster, tick: Long) {
    val boss = m.bossType
    val r = tilePx * (if (boss != null) 0.50f else m.kind.radiusRatio)
    val bodyColor = when {
        m.hitFlash > 0.2f -> Color.White
        m.freezeTimer > 0f -> Color(0xFF90E0EF)
        boss != null -> Color(boss.bodyHex)
        else -> Color(m.kind.bodyHex)
    }
    val accentColor = Color(boss?.accentHex ?: m.kind.accentHex)

    // Shadow
    drawOval(color = Color(0x44000000), topLeft = Offset(cx - r * 0.9f, cy + r * 0.5f), size = Size(r * 1.8f, r * 0.55f))

    // Boss menacing aura ring
    if (boss != null) {
        val pulse = (sin(tick * 0.14) * 0.5 + 0.5).toFloat()
        drawCircle(
            color = Color(boss.ringHex).copy(alpha = 0.55f),
            radius = r * (1.28f + 0.18f * pulse),
            center = Offset(cx, cy),
            style = Stroke(width = 3.2f)
        )
    }

    // Body
    drawCircle(color = bodyColor, radius = r, center = Offset(cx, cy))
    drawCircle(color = accentColor, radius = r, center = Offset(cx, cy), style = Stroke(width = if (boss != null) 3.5f else 2f))

    // Shield bubble
    if (m.shield > 0.0) {
        drawCircle(
            color = Color(0xFF48CAE4).copy(alpha = 0.65f),
            radius = r * 1.16f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5f)
        )
    }

    // Status dots (burn / poison / armor shred)
    if (m.burnTimer > 0f) drawCircle(color = Color(0xFFFF6B35), radius = 4f, center = Offset(cx - r * 0.55f, cy - r * 0.6f))
    if (m.poisonTimer > 0f) drawCircle(color = Color(0xFF8AC926), radius = 4f, center = Offset(cx + r * 0.55f, cy - r * 0.6f))
    if (m.armorShred > 0.05f) drawCircle(color = Color(0xFFFFB703), radius = 3.5f, center = Offset(cx, cy + r * 0.72f))

    // Cute/fierce eyes
    drawCircle(color = Color.White, radius = r * 0.18f, center = Offset(cx - r * 0.30f, cy - r * 0.08f))
    drawCircle(color = Color.White, radius = r * 0.18f, center = Offset(cx + r * 0.30f, cy - r * 0.08f))
    drawCircle(color = Color(0xFF1A1110), radius = r * 0.09f, center = Offset(cx - r * 0.30f, cy - r * 0.08f))
    drawCircle(color = Color(0xFF1A1110), radius = r * 0.09f, center = Offset(cx + r * 0.30f, cy - r * 0.08f))

    // HP & Shield bar
    val bw = r * 2.1f
    val bh = if (boss != null) 7f else 5f
    val hpRatio = (m.hp / m.maxHp).toFloat().coerceIn(0f, 1f)
    drawRect(color = Color(0xDD1A1110), topLeft = Offset(cx - bw / 2f, cy - r - bh - 4f), size = Size(bw, bh))
    drawRect(
        color = if (boss != null) Color(0xFFFF595E) else Color(0xFF52B788),
        topLeft = Offset(cx - bw / 2f, cy - r - bh - 4f),
        size = Size(bw * hpRatio, bh)
    )
    if (m.shield > 0.0 && m.maxShield > 0.0) {
        val sr = (m.shield / m.maxShield).toFloat().coerceIn(0f, 1f)
        drawRect(
            color = Color(0xFF48CAE4),
            topLeft = Offset(cx - bw / 2f, cy - r - bh - 7f),
            size = Size(bw * sr, 3f)
        )
    }

    // Affix dots below creep if it has any of the 20 affixes
    if (m.affixes.isNotEmpty() && boss == null) {
        val startX = cx - (m.affixes.size - 1) * 4.5f
        m.affixes.forEachIndexed { idx, af ->
            drawCircle(
                color = Color(af.colorHex),
                radius = 3.4f,
                center = Offset(startX + idx * 9f, cy + r + 5f)
            )
        }
    }
}
