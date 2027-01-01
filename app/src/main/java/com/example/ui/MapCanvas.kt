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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BossType
import com.example.game.ConveyorKind
import com.example.game.GroundZoneKind
import com.example.game.MapTheme
import com.example.game.GameEngine
import com.example.game.GameSnapshot
import com.example.game.MapObstacle
import com.example.game.MitamaSoul
import com.example.game.Monster
import com.example.game.MonsterAffix
import com.example.game.MonsterKind
import com.example.game.ObstacleKind
import com.example.game.TerrainTileKind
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun GameMapCanvas(
    snapshot: GameSnapshot,
    engine: GameEngine,
    selectedTowerId: String?,
    selectedBuildType: TowerType?,
    pendingBuildTile: Pair<Int, Int>? = null,
    equippedMap: Map<String, Map<Int, String>>,
    activeSkin: TowerSkinId,
    activeCarrotOutfit: com.example.game.CarrotOutfit = com.example.game.CarrotOutfitCatalog.DEFAULT,
    resetSignal: Int,
    showMiniMap: Boolean = false,
    onTileTap: (Int, Int, Offset) -> Unit,
    onSunTap: (Float, Float) -> Boolean = { _, _ -> false },
    modifier: Modifier = Modifier
) {
    val latestOnTileTap by rememberUpdatedState(onTileTap)
    val latestOnSunTap by rememberUpdatedState(onSunTap)
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(1.0f) }
    var panX by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(0f) }
    var panY by remember(resetSignal, snapshot.map.id) { mutableFloatStateOf(0f) }

    val context = LocalContext.current
    val map = snapshot.map
    val theme = map.theme

    val bgBitmap = remember(context, theme) {
        val resId = when (theme) {
            MapTheme.ORCHARD -> R.drawable.img_bg_orchard
            MapTheme.DESERT -> R.drawable.img_bg_desert
            MapTheme.SNOW -> R.drawable.img_bg_snow
            MapTheme.SAKURA -> R.drawable.img_bg_sakura
            MapTheme.VOLCANO -> R.drawable.img_bg_volcano
        }
        val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 }
        runCatching { BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap() }.getOrNull()
    }
    val carrotSprite = remember(context) {
        runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.img_core_carrot)?.asImageBitmap() }.getOrNull()
    }
    val zombieSpriteSheet = remember(context) {
        runCatching {
            val drawable = context.getDrawable(R.drawable.zombie_sprite_sheet) ?: return@runCatching null
            val bitmap = Bitmap.createBitmap(128, 86, Bitmap.Config.ARGB_8888)
            val spriteCanvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, 128, 86)
            drawable.draw(spriteCanvas)
            bitmap.asImageBitmap()
        }.getOrNull()
    }
    val zombieMutantAtlas = remember(context) {
        runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.zombie_mutants_atlas)?.asImageBitmap()
        }.getOrNull()
    }
    val zombieEliteSprite = remember(context) {
        runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_monster_elite)?.asImageBitmap()
        }.getOrNull()
    }
    val zombieBossSprite = remember(context) {
        runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_monster_boss)?.asImageBitmap()
        }.getOrNull()
    }
    val baseTile = remember(canvasSize, map.cols, map.rows) {
        if (canvasSize.width == 0 || canvasSize.height == 0) 48f
        else max(canvasSize.height.toFloat() / map.rows, canvasSize.width.toFloat() / map.cols)
    }
    val baseTileW = baseTile
    val baseTileH = baseTile

    val tileW = baseTileW * zoom
    val tileH = baseTileH * zoom
    val tilePx = min(tileW, tileH)
    val worldW = map.cols * tileW
    val worldH = map.rows * tileH

    var initializedCamKey by remember { mutableStateOf("") }
    val targetCamKey = "${map.id}_$resetSignal"
    LaunchedEffect(targetCamKey, canvasSize, baseTile) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && initializedCamKey != targetCamKey) {
            initializedCamKey = targetCamKey
            zoom = 1.0f
            val initW = map.cols * baseTileW
            val initH = map.rows * baseTileH
            panX = ((initW - canvasSize.width).coerceAtLeast(0f)) * 0.5f
            panY = ((initH - canvasSize.height).coerceAtLeast(0f)) * 0.5f
        }
    }

    fun clampPan(x: Float, y: Float, z: Float): Pair<Float, Float> {
        val w = map.cols * baseTileW * z
        val h = map.rows * baseTileH * z
        val maxOffX = ((w - canvasSize.width).coerceAtLeast(0f)) * 0.5f
        val maxOffY = ((h - canvasSize.height).coerceAtLeast(0f)) * 0.5f
        return x.coerceIn(-maxOffX, maxOffX) to y.coerceIn(-maxOffY, maxOffY)
    }

    val occupiedTiles = remember(snapshot.towers, snapshot.obstacles) {
        buildSet {
            snapshot.towers.forEach { add(it.gx to it.gy) }
            snapshot.obstacles.forEach { add(it.gx to it.gy) }
        }
    }

    val originXCam = (canvasSize.width - worldW) * 0.5f + panX
    val originYCam = (canvasSize.height - worldH) * 0.5f + panY

    val cachedPathStrokes = remember(map.id, originXCam, originYCam, tileW, tileH) {
        map.paths.map { route ->
            val corners = mutableListOf<Pair<Float, Float>>()
            route.forEachIndexed { idx, p ->
                val cx = originXCam + (p.first + 0.5f) * tileW
                val cy = originYCam + (p.second + 0.5f) * tileH
                if (idx == 0 || idx == route.lastIndex) {
                    corners.add(cx to cy)
                } else {
                    val prev = route[idx - 1]
                    val next = route[idx + 1]
                    val dx1 = p.first - prev.first
                    val dy1 = p.second - prev.second
                    val dx2 = next.first - p.first
                    val dy2 = next.second - p.second
                    if (dx1 != dx2 || dy1 != dy2) {
                        corners.add(cx to cy)
                    }
                }
            }
            Path().apply {
                if (corners.isNotEmpty()) {
                    moveTo(corners.first().first, corners.first().second)
                    val rX = tileW * 0.44f
                    val rY = tileH * 0.44f
                    for (i in 1 until corners.lastIndex) {
                        val pPrev = corners[i - 1]
                        val pCurr = corners[i]
                        val pNext = corners[i + 1]
                        val v1x = pCurr.first - pPrev.first
                        val v1y = pCurr.second - pPrev.second
                        val len1 = kotlin.math.hypot(v1x, v1y).coerceAtLeast(1f)
                        val v2x = pNext.first - pCurr.first
                        val v2y = pNext.second - pCurr.second
                        val len2 = kotlin.math.hypot(v2x, v2y).coerceAtLeast(1f)
                        val cut1 = min(min(rX, rY), len1 * 0.46f)
                        val cut2 = min(min(rX, rY), len2 * 0.46f)
                        val inX = pCurr.first - (v1x / len1) * cut1
                        val inY = pCurr.second - (v1y / len1) * cut1
                        val outX = pCurr.first + (v2x / len2) * cut2
                        val outY = pCurr.second + (v2y / len2) * cut2
                        lineTo(inX, inY)
                        quadraticTo(pCurr.first, pCurr.second, outX, outY)
                    }
                    if (corners.size > 1) {
                        lineTo(corners.last().first, corners.last().second)
                    }
                }
            }
        }
    }

    val towerStateSig = snapshot.towers.sumOf { it.level + it.evolutions.size * 31 }
    val auraLinks = remember(snapshot.towers.size, towerStateSig, equippedMap, snapshot.relics.size, snapshot.wave) {
        engine.getAuraLinks()
    }
    val auraCountByTowerId = remember(auraLinks) {
        auraLinks.groupingBy { it.second.id }.eachCount()
    }
    val selectedTowerStats = remember(selectedTowerId, snapshot.towers.size, towerStateSig, equippedMap, snapshot.relics.size, snapshot.gold / 100, snapshot.coreHp, snapshot.wave) {
        snapshot.towers.firstOrNull { it.id == selectedTowerId }?.let { engine.computeTowerStats(it) }
    }
    val backdropBrush = remember(theme) {
        Brush.linearGradient(listOf(Color(theme.backdropTopHex), Color(theme.backdropBottomHex)))
    }
    val pathDashIntervals = remember(tilePx) { floatArrayOf(tilePx * 0.24f, tilePx * 0.34f) }
    val auraDashIntervals = remember { floatArrayOf(10f, 8f) }
    val previewDashIntervals = remember { floatArrayOf(14f, 8f) }
    val boldTypeface = remember { Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
    val floatingFillPaint = remember(boldTypeface) {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = boldTypeface
            style = Paint.Style.FILL
        }
    }
    val floatingStrokePaint = remember(boldTypeface) {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = boldTypeface
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(map.id, resetSignal) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(1.0f, 2.4f)
                        val (cx, cy) = clampPan(panX + pan.x, panY + pan.y, nextZoom)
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
                            val wx = (offset.x - originX) / tileW
                            val wy = (offset.y - originY) / tileH
                            if (latestOnSunTap(wx, wy)) return@detectTapGestures
                            val gx = wx.toInt()
                            val gy = wy.toInt()
                            if (gx in 0 until map.cols && gy in 0 until map.rows) {
                                latestOnTileTap(gx, gy, offset)
                            }
                        }
                    )
                }
        ) {
            // Frame reference to keep animated canvas invalidating cleanly
            val frameTick = snapshot.frameVersion

            // Themed outer backdrop outside map frame
            drawRect(brush = backdropBrush)

            val originX = (size.width - worldW) * 0.5f + panX
            val originY = (size.height - worldH) * 0.5f + panY

            // Preserve the painted background's proportions across maps with different grid ratios.
            // Center-crop only the source bitmap; the destination still exactly matches the logical map.
            if (bgBitmap != null) {
                val sourceWidth = bgBitmap.width.coerceAtLeast(1)
                val sourceHeight = bgBitmap.height.coerceAtLeast(1)
                val targetAspect = (worldW / worldH.coerceAtLeast(1f)).coerceAtLeast(0.01f)
                val sourceAspect = sourceWidth.toFloat() / sourceHeight.toFloat()
                val srcOffset: IntOffset
                val srcSize: IntSize
                if (sourceAspect > targetAspect) {
                    val cropWidth = (sourceHeight * targetAspect).toInt().coerceIn(1, sourceWidth)
                    srcOffset = IntOffset((sourceWidth - cropWidth) / 2, 0)
                    srcSize = IntSize(cropWidth, sourceHeight)
                } else {
                    val cropHeight = (sourceWidth / targetAspect).toInt().coerceIn(1, sourceHeight)
                    srcOffset = IntOffset(0, (sourceHeight - cropHeight) / 2)
                    srcSize = IntSize(sourceWidth, cropHeight)
                }
                drawImage(
                    image = bgBitmap,
                    srcOffset = srcOffset,
                    srcSize = srcSize,
                    dstOffset = IntOffset(originX.toInt(), originY.toInt()),
                    dstSize = IntSize(worldW.toInt().coerceAtLeast(1), worldH.toInt().coerceAtLeast(1))
                )
            } else {
                drawRect(
                    color = MossMeadow,
                    topLeft = Offset(originX, originY),
                    size = Size(worldW, worldH)
                )
            }

            val allPathSet = map.allPathTiles
            val canAffordBuild = selectedBuildType != null && snapshot.gold >= selectedBuildType.cost
            for (gy in 0 until map.rows) {
                for (gx in 0 until map.cols) {
                    val left = originX + gx * tileW
                    val top = originY + gy * tileH
                    if (left + tileW < -tileW || left > size.width + tileW || top + tileH < -tileH || top > size.height + tileH) continue
                    val isWater = (gx to gy) in map.waterTiles
                    if (isWater) {
                        drawRect(
                            color = Color(theme.waterHex),
                            topLeft = Offset(left, top),
                            size = Size(tileW + 0.8f, tileH + 0.8f)
                        )
                        val ripple = (sin(frameTick * 0.08 + gx + gy) * 0.5 + 0.5).toFloat()
                        drawCircle(
                            color = Color(theme.waterHighlightHex).copy(alpha = 0.45f * ripple),
                            radius = tilePx * (0.18f + 0.14f * ripple),
                            center = Offset(left + tileW * 0.5f, top + tileH * 0.5f),
                            style = Stroke(width = 2f)
                        )
                        drawRect(
                            color = Color(theme.waterHighlightHex).copy(alpha = 0.30f),
                            topLeft = Offset(left + tileW * 0.12f, top + tileH * 0.14f),
                            size = Size(tileW * 0.36f, tileH * 0.09f)
                        )
                    } else if ((gx to gy) !in allPathSet && (gx to gy) !in map.decorTrees) {
                        // Subtle translucent grid sheen so build tiles stay crystal clear over painted art
                        if ((gx + gy) % 2 == 0) {
                            drawRect(
                                color = Color(theme.tileTintHex),
                                topLeft = Offset(left, top),
                                size = Size(tileW + 0.6f, tileH + 0.6f)
                            )
                        }
                        // Tactical terrain tile (High Ground / Mana Nexus / Gold Vein / Volcano Forge)
                        val terrain = snapshot.revealedTerrainTiles[gx to gy] ?: map.terrainTiles[gx to gy]
                        if (terrain == null && (gx to gy) !in occupiedTiles) {
                            // Tiny deterministic grass accents add hand-painted life without
                            // covering roads, obstacles, towers, or changing build legality.
                            drawGrassDetails(left, top, tilePx, gx, gy, theme)
                        }
                        if (terrain != null) {
                            val padX = tileW * 0.06f
                            val padY = tileH * 0.06f
                            val tFill = Color(terrain.colorHex)
                            val tBorder = Color(terrain.borderHex)
                            val pulse = (sin(frameTick * 0.09 + gx * 1.1 + gy) * 0.5 + 0.5).toFloat()
                            // Soft contact shadow gives tactical ground tiles a little painted thickness.
                            drawRoundRect(
                                color = Color(0xFF493B2C).copy(alpha = 0.20f),
                                topLeft = Offset(left + padX, top + padY + tilePx * 0.055f),
                                size = Size(tileW - padX * 2f, tileH - padY * 2f),
                                cornerRadius = CornerRadius(tilePx * 0.18f, tilePx * 0.18f)
                            )
                            drawRoundRect(
                                color = tFill.copy(alpha = 0.24f + 0.08f * pulse),
                                topLeft = Offset(left + padX, top + padY),
                                size = Size(tileW - padX * 2f, tileH - padY * 2f),
                                cornerRadius = CornerRadius(tilePx * 0.18f, tilePx * 0.18f)
                            )
                            // Upper-left sheen follows the shared light direction without hiding the terrain marker.
                            drawLine(
                                color = Color.White.copy(alpha = 0.22f),
                                start = Offset(left + padX + tilePx * 0.10f, top + padY + tilePx * 0.045f),
                                end = Offset(left + tileW - padX - tilePx * 0.10f, top + padY + tilePx * 0.045f),
                                strokeWidth = (tilePx * 0.035f).coerceAtLeast(1f),
                                cap = StrokeCap.Round
                            )
                            drawRoundRect(
                                color = tBorder.copy(alpha = 0.88f),
                                topLeft = Offset(left + padX, top + padY),
                                size = Size(tileW - padX * 2f, tileH - padY * 2f),
                                cornerRadius = CornerRadius(tilePx * 0.18f, tilePx * 0.18f),
                                style = Stroke(width = (tilePx * 0.055f).coerceAtLeast(1.8f))
                            )
                            val tagR = (tilePx * 0.17f).coerceAtLeast(5f)
                            val tagCx = left + tileW * 0.22f
                            val tagCy = top + tileH * 0.22f
                            drawCircle(color = tBorder, radius = tagR, center = Offset(tagCx, tagCy))
                            val tSz = (tilePx * 0.24f).coerceIn(10f, 24f)
                            floatingStrokePaint.textSize = tSz
                            floatingStrokePaint.strokeWidth = (tSz * 0.24f).coerceIn(1.8f, 4f)
                            floatingStrokePaint.color = android.graphics.Color.argb(230, 32, 18, 12)
                            drawContext.canvas.nativeCanvas.drawText(terrain.shortTag, tagCx, tagCy + tSz * 0.35f, floatingStrokePaint)
                            floatingFillPaint.textSize = tSz
                            floatingFillPaint.color = android.graphics.Color.WHITE
                            drawContext.canvas.nativeCanvas.drawText(terrain.shortTag, tagCx, tagCy + tSz * 0.35f, floatingFillPaint)
                        }
                        // Highlight ONLY truly empty buildable tiles during placement mode!
                        val isFree = (gx to gy) !in occupiedTiles
                        if (selectedBuildType != null && isFree) {
                            val padX = tileW * 0.05f
                            val padY = tileH * 0.05f
                            val slotColor = if (canAffordBuild) Color(0xFF4ADE80) else Color(0xFFFBBF24)
                            drawRoundRect(
                                color = slotColor.copy(alpha = 0.16f),
                                topLeft = Offset(left + padX, top + padY),
                                size = Size(tileW - padX * 2f, tileH - padY * 2f),
                                cornerRadius = CornerRadius(tilePx * 0.16f, tilePx * 0.16f)
                            )
                            drawRoundRect(
                                color = slotColor.copy(alpha = 0.58f),
                                topLeft = Offset(left + padX, top + padY),
                                size = Size(tileW - padX * 2f, tileH - padY * 2f),
                                cornerRadius = CornerRadius(tilePx * 0.16f, tilePx * 0.16f),
                                style = Stroke(width = (tilePx * 0.045f).coerceAtLeast(1.2f))
                            )
                            val cx = left + tileW * 0.5f
                            val cy = top + tileH * 0.5f
                            val arm = tilePx * 0.13f
                            val sw = (tilePx * 0.055f).coerceAtLeast(1.5f)
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = sw, cap = StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = sw, cap = StrokeCap.Round)
                        }
                    }
                }
            }

            // 2. Render EVERY monster route path with cached smooth rounded bends, beveled borders & animated dashes
            val pathStrokes = cachedPathStrokes
            pathStrokes.forEach { ps ->
                drawPath(ps, color = Color(theme.pathShadowHex), style = Stroke(width = tilePx * 0.96f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            pathStrokes.forEach { ps ->
                drawPath(ps, color = Color(theme.pathOutlineHex), style = Stroke(width = tilePx * 0.88f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            pathStrokes.forEach { ps ->
                drawPath(ps, color = Color(theme.pathBorderHex), style = Stroke(width = tilePx * 0.80f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            pathStrokes.forEach { ps ->
                drawPath(ps, color = Color(theme.pathFillHex), style = Stroke(width = tilePx * 0.68f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            // A restrained warm inner sheen makes the road read as a raised, softly lit surface.
            // Keep it narrow so moving enemies and the route silhouette remain fully legible.
            pathStrokes.forEach { ps ->
                drawPath(
                    ps,
                    color = Color(theme.pathDashHex).copy(alpha = 0.20f),
                    style = Stroke(width = (tilePx * 0.045f).coerceAtLeast(1.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            pathStrokes.forEach { ps ->
                drawPath(
                    path = ps,
                    color = Color(theme.pathDashHex).copy(alpha = 0.62f),
                    style = Stroke(
                        width = tilePx * 0.09f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(pathDashIntervals, (frameTick * -0.95f))
                    )
                )
            }

            // 2.5 Animated Route Conveyor Belts (顺风加速带 >>> & 逆流减速带 <<<)
            if (map.conveyorTiles.isNotEmpty()) {
                val drawnConveyors = HashSet<Pair<Int, Int>>()
                map.paths.forEach { route ->
                    route.forEachIndexed { idx, tile ->
                        val kind = map.conveyorTiles[tile] ?: return@forEachIndexed
                        if (!drawnConveyors.add(tile)) return@forEachIndexed
                        val cx = originX + (tile.first + 0.5f) * tileW
                        val cy = originY + (tile.second + 0.5f) * tileH
                        if (cx + tileW < 0f || cx - tileW > size.width || cy + tileH < 0f || cy - tileH > size.height) return@forEachIndexed

                        val dx: Int
                        val dy: Int
                        if (idx < route.lastIndex) {
                            dx = route[idx + 1].first - tile.first
                            dy = route[idx + 1].second - tile.second
                        } else if (idx > 0) {
                            dx = tile.first - route[idx - 1].first
                            dy = tile.second - route[idx - 1].second
                        } else {
                            dx = 1; dy = 0
                        }
                        val dirAngleDeg = atan2(dy.toFloat(), dx.toFloat()) * 180f / PI.toFloat()
                        val trackColor = Color(kind.trackHex)
                        val chevColor = Color(kind.chevronHex)
                        val isBoost = kind == ConveyorKind.BOOST
                        val phase = ((frameTick * (if (isBoost) 0.065f else 0.042f)) % 1f)

                        rotate(dirAngleDeg, Offset(cx, cy)) {
                            val beltW = tileW * 0.94f
                            val beltH = tilePx * 0.56f
                            val beltTL = Offset(cx - beltW * 0.5f, cy - beltH * 0.5f)
                            drawRoundRect(
                                color = Color(0xCC221E1C),
                                topLeft = beltTL,
                                size = Size(beltW, beltH),
                                cornerRadius = CornerRadius(tilePx * 0.10f, tilePx * 0.10f)
                            )
                            drawRoundRect(
                                color = trackColor.copy(alpha = 0.78f),
                                topLeft = Offset(beltTL.x + 2f, beltTL.y + 2f),
                                size = Size(beltW - 4f, beltH - 4f),
                                cornerRadius = CornerRadius(tilePx * 0.08f, tilePx * 0.08f),
                                style = Stroke(width = (tilePx * 0.055f).coerceAtLeast(1.8f))
                            )
                            // Scrolling chevrons (>>> along path for BOOST, <<< against path for REVERSE)
                            val chevSign = if (isBoost) 1f else -1f
                            for (cIdx in 0 until 2) {
                                val rawT = ((cIdx * 0.5f) + (if (isBoost) phase else 1f - phase)) % 1f
                                val ox = (rawT - 0.5f) * beltW * 0.78f
                                val tipX = cx + ox + chevSign * tilePx * 0.10f
                                val backX = cx + ox - chevSign * tilePx * 0.09f
                                val armY = beltH * 0.28f
                                val sw = (tilePx * 0.075f).coerceAtLeast(2.2f)
                                drawLine(chevColor, Offset(backX, cy - armY), Offset(tipX, cy), strokeWidth = sw, cap = StrokeCap.Round)
                                drawLine(chevColor, Offset(backX, cy + armY), Offset(tipX, cy), strokeWidth = sw, cap = StrokeCap.Round)
                            }
                        }
                    }
                }
            }

            // 2.7 Persistent Tactical Ground Zones (Napalm Fire Pools & Mud Slow Swamps)
            snapshot.groundZones.forEach { gz ->
                val cx = originX + gz.x * tileW
                val cy = originY + gz.y * tileH
                val rx = gz.radius * tileW
                val ry = gz.radius * tileH
                val lifeAlpha = (gz.life / gz.maxLife.coerceAtLeast(0.1f)).coerceIn(0.25f, 1f)
                val pulse = (sin(frameTick * 0.18 + gz.id) * 0.5 + 0.5).toFloat()
                when (gz.kind) {
                    GroundZoneKind.NAPALM -> {
                        drawOval(
                            color = Color(0xFFFF6B35).copy(alpha = 0.28f * lifeAlpha),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )
                        drawOval(
                            color = Color(0xFFFFD166).copy(alpha = (0.35f + 0.30f * pulse) * lifeAlpha),
                            topLeft = Offset(cx - rx * 0.72f, cy - ry * 0.72f),
                            size = Size(rx * 1.44f, ry * 1.44f),
                            style = Stroke(width = (tilePx * 0.06f).coerceAtLeast(2f))
                        )
                    }
                    GroundZoneKind.MUD -> {
                        drawOval(
                            color = Color(0xFF6F4523).copy(alpha = 0.42f * lifeAlpha),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )
                        drawOval(
                            color = Color(0xFFA67449).copy(alpha = 0.52f * lifeAlpha),
                            topLeft = Offset(cx - rx * 0.58f, cy - ry * 0.58f),
                            size = Size(rx * 1.16f, ry * 1.16f),
                            style = Stroke(width = (tilePx * 0.05f).coerceAtLeast(1.8f))
                        )
                    }
                    GroundZoneKind.CORROSION -> {
                        drawOval(
                            color = Color(0xFF6B8E23).copy(alpha = (0.24f + 0.12f * pulse) * lifeAlpha),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )
                        drawOval(
                            color = Color(0xFFB7D94B).copy(alpha = (0.55f + 0.25f * pulse) * lifeAlpha),
                            topLeft = Offset(cx - rx * 0.72f, cy - ry * 0.72f),
                            size = Size(rx * 1.44f, ry * 1.44f),
                            style = Stroke(width = (tilePx * 0.075f).coerceAtLeast(2.5f))
                        )
                        repeat(5) { index ->
                            val angle = frameTick * 0.035f + index * (Math.PI.toFloat() * 2f / 5f)
                            drawCircle(
                                color = Color(0xFFD9F99D).copy(alpha = 0.62f * lifeAlpha),
                                radius = tilePx * 0.055f,
                                center = Offset(cx + cos(angle) * rx * 0.58f, cy + sin(angle) * ry * 0.58f)
                            )
                        }
                    }
                }
            }

            // 3. Decorative Cartoon Trees / Props
            map.decorTrees.forEach { (tx, ty) ->
                val cx = originX + (tx + 0.5f) * tileW
                val cy = originY + (ty + 0.5f) * tileH
                drawGardenTreeFancy(cx, cy, tilePx, frameTick, theme)
            }

            // 4. Monster Entrance Portals at EVERY spawn point!
            map.spawnPoints.forEach { startTile ->
                drawGardenPortalFancy(
                    cx = originX + (startTile.first + 0.5f) * tileW,
                    cy = originY + (startTile.second + 0.5f) * tileH,
                    tilePx = tilePx,
                    tick = frameTick,
                    vortexColor = Color(theme.accentHex),
                    archTopColor = Color(theme.frameMidHex),
                    archBotColor = Color(theme.frameOuterHex)
                )
            }

            // 5. Sacred Smiling Golden Carrot Core + Parked PvZ Lawnmower!
            val endTile = map.coreTile
            val coreCx = originX + (endTile.first + 0.5f) * tileW
            val coreCy = originY + (endTile.second + 0.5f) * tileH
            drawCuteCarrotCore(
                cx = coreCx,
                cy = coreCy,
                tilePx = tilePx,
                hp = snapshot.coreHp,
                maxHp = snapshot.maxCoreHp,
                tick = frameTick,
                carrotSprite = carrotSprite,
                activeOutfit = activeCarrotOutfit
            )
            if (snapshot.lawnmowersLeft > 0) {
                drawLawnmowerFancy(
                    cx = coreCx - tileW * 0.52f,
                    cy = coreCy + tileH * 0.24f,
                    tilePx = tilePx * 0.72f,
                    tick = frameTick,
                    isActive = false
                )
            }

            // 6. Regular Destructible Obstacles (Carrot Fantasy style!)
            snapshot.obstacles.filter { it.kind != ObstacleKind.BOSS_BLOCK }.forEach { obs ->
                val cx = originX + (obs.gx + 0.5f) * tileW
                val cy = originY + (obs.gy + 0.5f) * tileH
                drawObstacleFancy(cx, cy, tilePx, obs, obs.id == snapshot.focusedObstacleId)
            }

            // 7. Stackable Aura Connection Beams (behind towers, cached outside draw pass)
            auraLinks.forEach { (aura, target, colorHex) ->
                val aPos = Offset(originX + (aura.gx + 0.5f) * tileW, originY + (aura.gy + 0.5f) * tileH)
                val tPos = Offset(originX + (target.gx + 0.5f) * tileW, originY + (target.gy + 0.5f) * tileH)
                drawLine(
                    color = Color(colorHex).copy(alpha = 0.42f),
                    start = aPos,
                    end = tPos,
                    strokeWidth = (tilePx * 0.065f).coerceAtLeast(2f),
                    pathEffect = PathEffect.dashPathEffect(auraDashIntervals, -(frameTick * 1.4f))
                )
            }

            // 8. Selected Tower OR Pending Placement Ghost + Range Ring + Live Aura Preview!
            val selectedTower = snapshot.towers.firstOrNull { it.id == selectedTowerId }
            if (selectedTower != null && selectedTowerStats != null) {
                val stats = selectedTowerStats
                val cx = originX + (selectedTower.gx + 0.5f) * tileW
                val cy = originY + (selectedTower.gy + 0.5f) * tileH
                val rx = stats.rangeTiles * tileW
                val ry = stats.rangeTiles * tileH
                val ringColor = if (selectedTower.type.emitsAura) Color(selectedTower.type.accentHex) else Color(0xFFFFF3B0)
                drawOval(
                    color = ringColor.copy(alpha = 0.16f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f)
                )
                drawOval(
                    color = ringColor.copy(alpha = 0.78f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 3f)
                )
                if (selectedTower.type.minRangeTiles > 0f) {
                    val mrx = selectedTower.type.minRangeTiles * tileW
                    val mry = selectedTower.type.minRangeTiles * tileH
                    drawOval(
                        color = Color(0x28EF4444),
                        topLeft = Offset(cx - mrx, cy - mry),
                        size = Size(mrx * 2f, mry * 2f)
                    )
                    drawOval(
                        color = Color(0xCCEF4444),
                        topLeft = Offset(cx - mrx, cy - mry),
                        size = Size(mrx * 2f, mry * 2f),
                        style = Stroke(
                            width = 2.4f,
                            pathEffect = PathEffect.dashPathEffect(previewDashIntervals, -(frameTick * 0.6f))
                        )
                    )
                }
            } else if (pendingBuildTile != null) {
                val (px, py) = pendingBuildTile
                val left = originX + px * tileW
                val top = originY + py * tileH
                val cx = left + tileW * 0.5f
                val cy = top + tileH * 0.5f
                val pulse = 1f + sin(frameTick * 0.18).toFloat() * 0.06f

                if (selectedBuildType != null) {
                    val affordable = snapshot.gold >= selectedBuildType.cost
                    val ringColor = when {
                        !affordable -> Color(0xFFFF6B6B)
                        selectedBuildType.emitsAura -> Color(selectedBuildType.accentHex)
                        else -> Color(0xFF7CF0A8)
                    }
                    val previewRange = engine.getBuildPreviewRange(selectedBuildType)
                    val rx = previewRange * tileW
                    val ry = previewRange * tileH
                    drawOval(
                        color = ringColor.copy(alpha = 0.16f),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f)
                    )
                    drawOval(
                        color = ringColor.copy(alpha = 0.88f),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(
                            width = 3f,
                            pathEffect = PathEffect.dashPathEffect(previewDashIntervals, -(frameTick * 0.8f))
                        )
                    )
                    if (selectedBuildType.minRangeTiles > 0f) {
                        val mrx = selectedBuildType.minRangeTiles * tileW
                        val mry = selectedBuildType.minRangeTiles * tileH
                        drawOval(
                            color = Color(0x2CEF4444),
                            topLeft = Offset(cx - mrx, cy - mry),
                            size = Size(mrx * 2f, mry * 2f)
                        )
                        drawOval(
                            color = Color(0xDCEF4444),
                            topLeft = Offset(cx - mrx, cy - mry),
                            size = Size(mrx * 2f, mry * 2f),
                            style = Stroke(
                                width = 2.4f,
                                pathEffect = PathEffect.dashPathEffect(previewDashIntervals, -(frameTick * 0.6f))
                            )
                        )
                    }
                    // Preview aura connection links from/to existing towers!
                    if (selectedBuildType.emitsAura) {
                        snapshot.towers.forEach { t ->
                            val d = kotlin.math.hypot((t.gx - px).toFloat(), (t.gy - py).toFloat())
                            if (d <= previewRange + 0.05f) {
                                drawLine(
                                    color = Color(selectedBuildType.accentHex).copy(alpha = 0.85f),
                                    start = Offset(cx, cy),
                                    end = Offset(originX + (t.gx + 0.5f) * tileW, originY + (t.gy + 0.5f) * tileH),
                                    strokeWidth = 3f
                                )
                            }
                        }
                    }
                    snapshot.towers.filter { it.type.emitsAura }.forEach { a ->
                        val aRange = engine.getAuraRangeTiles(a)
                        val d = kotlin.math.hypot((a.gx - px).toFloat(), (a.gy - py).toFloat())
                        if (d <= aRange + 0.05f) {
                            drawLine(
                                color = Color(a.type.accentHex).copy(alpha = 0.85f),
                                start = Offset(originX + (a.gx + 0.5f) * tileW, originY + (a.gy + 0.5f) * tileH),
                                end = Offset(cx, cy),
                                strokeWidth = 3f
                            )
                        }
                    }
                    // Translucent ghost tower turret on the preview tile
                    drawRoundRect(
                        color = Color(0xFFFFF6DE).copy(alpha = 0.82f),
                        topLeft = Offset(cx - tilePx * 0.46f, cy - tilePx * 0.46f),
                        size = Size(tilePx * 0.92f, tilePx * 0.92f),
                        cornerRadius = CornerRadius(tilePx * 0.22f, tilePx * 0.22f)
                    )
                    drawTowerTurretArt(cx, cy, tilePx * 0.90f, selectedBuildType)
                }

                // Crisp Carrot Fantasy animated corner bracket selector on pending tile
                val bracketColor = if (selectedBuildType == null || snapshot.gold >= selectedBuildType.cost) Color(0xFFFFE066) else Color(0xFFFF6B6B)
                val padX = tileW * (0.04f - (pulse - 1f) * 0.35f)
                val padY = tileH * (0.04f - (pulse - 1f) * 0.35f)
                val bl = tilePx * 0.24f
                val sw = (tilePx * 0.085f).coerceAtLeast(2.8f)
                // Top-left
                drawLine(bracketColor, Offset(left + padX, top + padY + bl), Offset(left + padX, top + padY), sw, StrokeCap.Round)
                drawLine(bracketColor, Offset(left + padX, top + padY), Offset(left + padX + bl, top + padY), sw, StrokeCap.Round)
                // Top-right
                drawLine(bracketColor, Offset(left + tileW - padX - bl, top + padY), Offset(left + tileW - padX, top + padY), sw, StrokeCap.Round)
                drawLine(bracketColor, Offset(left + tileW - padX, top + padY), Offset(left + tileW - padX, top + padY + bl), sw, StrokeCap.Round)
                // Bottom-left
                drawLine(bracketColor, Offset(left + padX, top + tileH - padY - bl), Offset(left + padX, top + tileH - padY), sw, StrokeCap.Round)
                drawLine(bracketColor, Offset(left + padX, top + tileH - padY), Offset(left + padX + bl, top + tileH - padY), sw, StrokeCap.Round)
                // Bottom-right
                drawLine(bracketColor, Offset(left + tileW - padX - bl, top + tileH - padY), Offset(left + tileW - padX, top + tileH - padY), sw, StrokeCap.Round)
                drawLine(bracketColor, Offset(left + tileW - padX, top + tileH - padY - bl), Offset(left + tileW - padX, top + tileH - padY), sw, StrokeCap.Round)
            }

            // 9. Towers (14 distinct active towers + equipped Tower Skin + cached aura counts!)
            snapshot.towers.forEach { tower ->
                val cx = originX + (tower.gx + 0.5f) * tileW
                val cy = originY + (tower.gy + 0.5f) * tileH
                val auraCount = auraCountByTowerId[tower.id] ?: 0
                val soulCount = equippedMap[tower.id]?.size ?: 0
                drawTowerFancy(cx, cy, tilePx * 1.08f, tower, tower.id == selectedTowerId, auraCount, soulCount, activeSkin, frameTick)
            }

            // 9.5 Boss Tile-Blocking Lock Cubes (drawn above towers so encased towers are clearly blocked!)
            snapshot.obstacles.filter { it.kind == ObstacleKind.BOSS_BLOCK }.forEach { obs ->
                val cx = originX + (obs.gx + 0.5f) * tileW
                val cy = originY + (obs.gy + 0.5f) * tileH
                drawObstacleFancy(cx, cy, tilePx, obs, obs.id == snapshot.focusedObstacleId)
            }

            // 10. Ring effects (AoE / pulse / boss skills)
            snapshot.rings.forEach { ring ->
                val progress = 1f - (ring.life / ring.maxLife).coerceIn(0f, 1f)
                val cx = originX + ring.x * tileW
                val cy = originY + ring.y * tileH
                val rad = ring.maxRadius * tilePx * (0.25f + 0.75f * progress)
                drawCircle(
                    color = Color(ring.colorHex).copy(alpha = (1f - progress) * 0.75f),
                    radius = rad,
                    center = Offset(cx, cy),
                    style = Stroke(width = (tilePx * 0.14f * (1f - progress)).coerceAtLeast(2f))
                )
            }

            // 11. Monsters & 7 Bosses (real Nano Banana transparent sprites!)
            snapshot.monsters.sortedBy { it.y }.forEach { m ->
                val cx = originX + m.x * tileW
                val cy = originY + m.y * tileH
                val standingTile = floor(m.x).toInt() to floor(m.y).toInt()
                val ridingBelt = map.conveyorTiles[standingTile]
                if (ridingBelt != null) {
                    drawCircle(
                        color = Color(ridingBelt.trackHex).copy(alpha = 0.34f),
                        radius = tilePx * 0.42f,
                        center = Offset(cx, cy + tilePx * 0.14f),
                        style = Stroke(width = 2.6f)
                    )
                }
                drawMonsterFancy(
                    cx, cy, tilePx, m, frameTick,
                    monsterSprite = if (snapshot.difficulty == com.example.game.DifficultyMode.ZOMBIE) zombieSpriteSheet else null,
                    mutantSprite = if (snapshot.difficulty == com.example.game.DifficultyMode.ZOMBIE) zombieMutantAtlas else null,
                    eliteSprite = if (snapshot.difficulty == com.example.game.DifficultyMode.ZOMBIE) zombieEliteSprite else null,
                    bossSprite = if (snapshot.difficulty == com.example.game.DifficultyMode.ZOMBIE) zombieBossSprite else null
                )
            }

            // 12. Beams & Chain Lightning
            snapshot.beams.forEach { beam ->
                val alpha = (beam.life / beam.maxLife).coerceIn(0f, 1f)
                for (i in 0 until beam.points.lastIndex) {
                    val p1 = beam.points[i]
                    val p2 = beam.points[i + 1]
                    drawLine(
                        color = Color(beam.colorHex).copy(alpha = alpha),
                        start = Offset(originX + p1.first * tileW, originY + p1.second * tileH),
                        end = Offset(originX + p2.first * tileW, originY + p2.second * tileH),
                        strokeWidth = beam.width * (tilePx / 42f).coerceAtLeast(0.8f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = alpha * 0.85f),
                        start = Offset(originX + p1.first * tileW, originY + p1.second * tileH),
                        end = Offset(originX + p2.first * tileW, originY + p2.second * tileH),
                        strokeWidth = (beam.width * 0.42f) * (tilePx / 42f).coerceAtLeast(0.6f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 13. Glossy 3D Candy Projectiles
            snapshot.projectiles.forEach { p ->
                val px = originX + p.x * tileW
                val py = originY + p.y * tileH
                val r = when (p.type) {
                    TowerType.METEOR_MORTAR -> tilePx * 0.24f
                    TowerType.FLAME_CANNON, TowerType.BLIZZARD -> tilePx * 0.17f
                    else -> tilePx * 0.13f
                }
                val base = Color(p.type.colorHex)
                val acc = Color(p.type.accentHex)
                drawCircle(color = base, radius = r, center = Offset(px, py))
                drawCircle(color = acc, radius = r * 0.82f, center = Offset(px - r * 0.08f, py - r * 0.08f))
                drawCircle(color = Color.White.copy(alpha = 0.90f), radius = r * 0.36f, center = Offset(px - r * 0.26f, py - r * 0.26f))
            }

            // 13.5 Active Sweeping PvZ Lawnmowers & Collectible Falling Sun Orbs!
            snapshot.lawnmowers.forEach { lm ->
                drawLawnmowerFancy(
                    cx = originX + lm.x * tileW,
                    cy = originY + lm.y * tileH,
                    tilePx = tilePx,
                    tick = frameTick,
                    isActive = true
                )
            }
            snapshot.sunOrbs.forEach { orb ->
                drawSunOrbFancy(
                    cx = originX + orb.x * tileW,
                    cy = originY + orb.y * tileH,
                    tilePx = tilePx,
                    orb = orb,
                    tick = frameTick
                )
            }

            // 14. Floating damage, crit, gold & skill text (cached Paint objects, zero per-frame allocation!)
            val fillPaint = floatingFillPaint
            val strokePaint = floatingStrokePaint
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
                val fx = originX + ft.x * tileW
                val fy = originY + ft.y * tileH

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

        // Live Interactive Minimap (shown only when zoomed in or toggled on so left-side build tiles stay 100% clear!)
        val hasScrollableRoom = canvasSize.width > 0 && (worldW > canvasSize.width + 6f || zoom > 1.05f)
        if (hasScrollableRoom && (showMiniMap || zoom > 1.08f)) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = 6.dp)
                    .size(width = 104.dp, height = 30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xB8183629))
                    .border(1.2.dp, Color(0xFFFFD84D).copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                    .pointerInput(map.id, canvasSize, tileW, tileH, worldW, worldH) {
                        detectTapGestures(
                            onTap = { tapOffset ->
                                val pad = 4.dp.toPx()
                                val innerW = (size.width - pad * 2f).coerceAtLeast(1f)
                                val innerH = (size.height - pad * 2f).coerceAtLeast(1f)
                                val fx = ((tapOffset.x - pad) / innerW).coerceIn(0f, 1f)
                                val fy = ((tapOffset.y - pad) / innerH).coerceIn(0f, 1f)
                                val targetPanX = (0.5f - fx) * worldW
                                val targetPanY = (0.5f - fy) * worldH
                                val (cx, cy) = clampPan(targetPanX, targetPanY, zoom)
                                panX = cx
                                panY = cy
                            },
                            onDoubleTap = {
                                zoom = 1.0f
                                val initW = map.cols * baseTileW
                                val initH = map.rows * baseTileH
                                panX = ((initW - canvasSize.width).coerceAtLeast(0f)) * 0.5f
                                panY = ((initH - canvasSize.height).coerceAtLeast(0f)) * 0.5f
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    val cw = size.width / map.cols
                    val ch = size.height / map.rows
                    map.paths.forEach { route ->
                        val mp = Path().apply {
                            route.forEachIndexed { i, (x, y) ->
                                val px = (x + 0.5f) * cw
                                val py = (y + 0.5f) * ch
                                if (i == 0) moveTo(px, py) else lineTo(px, py)
                            }
                        }
                        drawPath(mp, color = Color(theme.pathFillHex).copy(alpha = 0.88f), style = Stroke(width = 2.2f))
                    }
                    map.conveyorTiles.forEach { (pt, kind) ->
                        drawCircle(
                            color = Color(kind.trackHex),
                            radius = 1.6f,
                            center = Offset((pt.first + 0.5f) * cw, (pt.second + 0.5f) * ch)
                        )
                    }
                    map.spawnPoints.forEach { sp ->
                        drawCircle(
                            color = Color(theme.accentHex),
                            radius = 2.6f,
                            center = Offset((sp.first + 0.5f) * cw, (sp.second + 0.5f) * ch)
                        )
                    }
                    drawCircle(
                        color = Color(0xFFFFA500),
                        radius = 2.9f,
                        center = Offset((map.coreTile.first + 0.5f) * cw, (map.coreTile.second + 0.5f) * ch)
                    )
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
                    if (canvasSize.width > 0 && tileW > 0f && tileH > 0f) {
                        val originX = (canvasSize.width - worldW) * 0.5f + panX
                        val originY = (canvasSize.height - worldH) * 0.5f + panY
                        val vx = ((-originX) / tileW).coerceIn(0f, map.cols.toFloat())
                        val vy = ((-originY) / tileH).coerceIn(0f, map.rows.toFloat())
                        val vw = (canvasSize.width / tileW).coerceAtMost(map.cols - vx)
                        val vh = (canvasSize.height / tileH).coerceAtMost(map.rows - vy)
                        drawRect(
                            color = Color(0xFFF5C542),
                            topLeft = Offset(vx * cw, vy * ch),
                            size = Size(vw * cw, vh * ch),
                            style = Stroke(width = 1.6f)
                        )
                    }
                }
            }
        }
    }
}


