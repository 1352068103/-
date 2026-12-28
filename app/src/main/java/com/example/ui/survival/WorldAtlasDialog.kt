package com.example.ui.survival

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.game.survival.SurvivalBiome
import com.example.game.survival.SurvivalSnapshot
import com.example.game.survival.SurvivalWorldMap

@Composable
fun MiniMapRadar(
    snapshot: SurvivalSnapshot,
    worldMap: SurvivalWorldMap,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exploredPct = snapshot.exploredPercent
    val frameTick = snapshot.frameVersion

    // Cache the static 96x64 biome + fog radar into a single bitmap so we draw 1 image instead of 1,536 rects per frame!
    val radarBitmap = androidx.compose.runtime.remember(worldMap, snapshot.worldSeed, exploredPct) {
        val w = worldMap.width
        val h = worldMap.height
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(bmp)
        val paint = AndroidPaint()
        for (gy in 0 until h) {
            for (gx in 0 until w) {
                val biome = worldMap.biomeAt(gx, gy)
                val baseColor = biome.mapColorHex.toInt()
                paint.color = if (worldMap.isExplored(gx, gy)) {
                    baseColor
                } else {
                    (baseColor and 0x00FFFFFF) or 0x3D000000
                }
                c.drawPoint(gx.toFloat(), gy.toFloat(), paint)
            }
        }
        bmp.asImageBitmap()
    }

    Surface(
        onClick = onClick,
        color = Color(0xEE0D1B2A),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.8.dp, Color(snapshot.currentBiome.accentHex)),
        shadowElevation = 6.dp,
        modifier = modifier
            .width(96.dp)
            .height(64.dp)
            .testTag("survival_minimap_button")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                drawImage(
                    image = radarBitmap,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                )

                // Boss altar markers
                worldMap.landmarks.forEach { lm ->
                    val lx = (lm.gx.toFloat() / worldMap.width) * size.width
                    val ly = (lm.gy.toFloat() / worldMap.height) * size.height
                    drawCircle(color = Color(0xFFFF4D6D), radius = 3.2f, center = Offset(lx, ly))
                    drawCircle(color = Color(0xFFFFE66D), radius = 1.4f, center = Offset(lx, ly))
                }

                // House markers
                snapshot.validHouses.forEach { h ->
                    val hx = (h.centerX / worldMap.width) * size.width
                    val hy = (h.centerY / worldMap.height) * size.height
                    drawCircle(color = Color(0xFF80ED99), radius = 2.6f, center = Offset(hx, hy))
                }

                // Player pulsing dot
                val px = (snapshot.playerX / worldMap.width) * size.width
                val py = (snapshot.playerY / worldMap.height) * size.height
                val pulseR = if ((frameTick / 8L) % 2L == 0L) 4.6f else 3.6f
                drawCircle(color = Color.White, radius = pulseR, center = Offset(px, py))
                drawCircle(color = Color(0xFFFB8500), radius = 2.4f, center = Offset(px, py))
            }

            Surface(
                color = Color(0xBB0B1320),
                shape = RoundedCornerShape(topStart = 6.dp),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "🗺️$exploredPct%",
                    color = Color(0xFFFFD166),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun WorldAtlasDialog(
    snapshot: SurvivalSnapshot,
    worldMap: SurvivalWorldMap,
    onTeleportHome: () -> Unit,
    onDismiss: () -> Unit
) {
    val isPreview = LocalInspectionMode.current
    val fallbackPainter = remember { ColorPainter(Color(0xFF1E293B)) }
    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.WHITE
        }
    }
    val compassPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.rgb(255, 209, 102)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF101926),
            border = BorderStroke(2.5.dp, Color(0xFFFFD166))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🗺️ 探索大陆地理图鉴 · 种子 #${snapshot.worldSeed}",
                            color = Color(0xFFFFD166),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "已探索 ${snapshot.exploredPercent}%  ·  击败首领 ${snapshot.totalBossesSlain}/5  ·  当前: ${snapshot.currentBiome.emoji}${snapshot.currentBiome.displayName} (${snapshot.currentBiome.tempLabel})",
                            color = Color(0xFFCBD5E1),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                onTeleportHome()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A9D8F)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("atlas_teleport_home_button")
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("传送回安全屋", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp).testTag("atlas_close_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭地图", tint = Color.White)
                        }
                    }
                }

                // Body: Map on left + Painted Biome Gallery on right (ideal for landscape emulator!)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Full 96x64 Real-Geography Continent Map
                    Surface(
                        modifier = Modifier.weight(1.45f).fillMaxHeight(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0A1624),
                        border = BorderStroke(1.8.dp, Color(0xFF48CAE4))
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(worldMap.width.toFloat() / worldMap.height.toFloat())
                                    .padding(6.dp)
                            ) {
                                val cellW = size.width / worldMap.width
                                val cellH = size.height / worldMap.height

                                for (gy in 0 until worldMap.height) {
                                    val top = gy * cellH
                                    for (gx in 0 until worldMap.width) {
                                        val left = gx * cellW
                                        val biome = worldMap.biomeAt(gx, gy)
                                        val seen = worldMap.isExplored(gx, gy)
                                        val color = if (seen) {
                                            Color(biome.mapColorHex)
                                        } else {
                                            Color(biome.mapColorHex).copy(alpha = 0.28f)
                                        }
                                        drawRect(
                                            color = color,
                                            topLeft = Offset(left, top),
                                            size = Size(cellW + 0.6f, cellH + 0.6f)
                                        )
                                    }
                                }

                                // Subtle latitude/longitude grid lines
                                for (i in 1..3) {
                                    val lx = size.width * (i / 4f)
                                    drawLine(color = Color(0x28FFFFFF), start = Offset(lx, 0f), end = Offset(lx, size.height), strokeWidth = 1f)
                                    val ly = size.height * (i / 4f)
                                    drawLine(color = Color(0x28FFFFFF), start = Offset(0f, ly), end = Offset(size.width, ly), strokeWidth = 1f)
                                }

                                // Compass labels
                                val nc = drawContext.canvas.nativeCanvas
                                nc.drawText("N 极地", size.width * 0.5f, 22f, compassPaint)
                                nc.drawText("S 赤道", size.width * 0.5f, size.height - 8f, compassPaint)
                                nc.drawText("W 雪峰", 42f, size.height * 0.5f, compassPaint)
                                nc.drawText("E 沼泽", size.width - 42f, size.height * 0.5f, compassPaint)

                                // Houses
                                snapshot.validHouses.forEach { house ->
                                    val hx = (house.centerX / worldMap.width) * size.width
                                    val hy = (house.centerY / worldMap.height) * size.height
                                    drawCircle(color = Color(0xFF80ED99), radius = 6f, center = Offset(hx, hy))
                                    drawCircle(color = Color.White, radius = 6f, center = Offset(hx, hy), style = Stroke(width = 1.5f))
                                }

                                // 5 Boss Altar Landmarks
                                worldMap.landmarks.forEach { lm ->
                                    val lx = (lm.gx.toFloat() / worldMap.width) * size.width
                                    val ly = (lm.gy.toFloat() / worldMap.height) * size.height
                                    val bossAlive = snapshot.creatures.any { it.kind == lm.bossKind }
                                    drawCircle(
                                        color = if (bossAlive) Color(0xFFFF4D6D) else Color(0xFF52B788),
                                        radius = 7f,
                                        center = Offset(lx, ly)
                                    )
                                    drawCircle(color = Color(0xFFFFE66D), radius = 7f, center = Offset(lx, ly), style = Stroke(width = 2f))
                                    labelPaint.textSize = 16f
                                    labelPaint.color = if (bossAlive) android.graphics.Color.rgb(255, 230, 109) else android.graphics.Color.rgb(128, 237, 153)
                                    val shortBoss = if (bossAlive) "☠${lm.bossKind.displayName}" else "✓${lm.name}"
                                    nc.drawText(shortBoss, lx.coerceIn(72f, size.width - 72f), (ly - 12f).coerceAtLeast(24f), labelPaint)
                                }

                                // Player location marker
                                val px = (snapshot.playerX / worldMap.width) * size.width
                                val py = (snapshot.playerY / worldMap.height) * size.height
                                drawCircle(color = Color(0x66FB8500), radius = 12f, center = Offset(px, py))
                                drawCircle(color = Color.White, radius = 6f, center = Offset(px, py))
                                drawCircle(color = Color(0xFFFB8500), radius = 3.5f, center = Offset(px, py))
                            }
                        }
                    }

                    // Painted Biome Gallery powered by Coil 2 AsyncImage (Nano Banana backgrounds!)
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🎨 生态地貌画廊 (大香蕉手绘)",
                            color = Color(0xFFE2E8F0),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                        )
                        BiomeArtCatalog.GALLERY_ITEMS.forEach { (biome, resId) ->
                            val isHere = snapshot.currentBiome == biome ||
                                (biome == SurvivalBiome.ARCTIC_TUNDRA && snapshot.currentBiome == SurvivalBiome.ALPINE_PEAKS) ||
                                (biome == SurvivalBiome.EQUATORIAL_DESERT && snapshot.currentBiome == SurvivalBiome.BEACH) ||
                                (biome == SurvivalBiome.TROPICAL_SWAMP && snapshot.currentBiome == SurvivalBiome.RIVER_BASIN)

                            Surface(
                                color = Color(0xFF192738),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (isHere) 2.dp else 1.dp, if (isHere) Color(0xFFFFD166) else Color(0xFF334155)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = resId,
                                        contentDescription = biome.displayName,
                                        contentScale = ContentScale.Crop,
                                        placeholder = if (isPreview) fallbackPainter else null,
                                        error = if (isPreview) fallbackPainter else null,
                                        modifier = Modifier
                                            .width(80.dp)
                                            .height(52.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(biome.mapColorHex))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = "${biome.emoji} ${biome.displayName}",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (isHere) {
                                                Text("📍当前", color = Color(0xFFFFD166), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
                                            }
                                        }
                                        Text(
                                            text = "${biome.tempLabel} · 危险 ${"★".repeat(biome.dangerLevel)}",
                                            color = Color(biome.accentHex),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = biome.description,
                                            color = Color(0xFF94A3B8),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Biome Legend Strip
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SurvivalBiome.entries.forEach { b ->
                        Surface(
                            color = Color(0xFF192738),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color(b.accentHex).copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(Color(b.mapColorHex)))
                                Text(
                                    text = "${b.emoji}${b.shortName}",
                                    color = Color(0xFFE2E8F0),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
