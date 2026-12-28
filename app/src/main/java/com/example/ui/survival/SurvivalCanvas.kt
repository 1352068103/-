package com.example.ui.survival

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.R
import com.example.game.TowerType
import com.example.game.survival.CreatureKind
import com.example.game.survival.DayPhase
import com.example.game.survival.HousePieceType
import com.example.game.survival.HouseTile
import com.example.game.survival.SurvivalArsenalCatalog
import com.example.game.survival.SurvivalBiome
import com.example.game.survival.SurvivalItemType
import com.example.game.survival.SurvivalSnapshot
import com.example.game.survival.SurvivalWorldMap
import com.example.game.survival.TerrariaNpcKind
import com.example.game.survival.WorldObjectKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin

internal object BiomeArtCatalog {
    fun drawableFor(biome: SurvivalBiome): Int = when (biome) {
        SurvivalBiome.ARCTIC_TUNDRA, SurvivalBiome.ALPINE_PEAKS -> R.drawable.img_biome_tundra_1798456246293
        SurvivalBiome.EQUATORIAL_DESERT, SurvivalBiome.BEACH -> R.drawable.img_biome_desert_1798456245791
        SurvivalBiome.TROPICAL_SWAMP, SurvivalBiome.RIVER_BASIN -> R.drawable.img_biome_swamp_1798456247723
        SurvivalBiome.VOLCANIC_CALDERA -> R.drawable.img_biome_volcano_1798456247043
        SurvivalBiome.TEMPERATE_FOREST, SurvivalBiome.OCEAN -> R.drawable.img_biome_forest_1798456247935
    }

    val GALLERY_ITEMS: List<Pair<SurvivalBiome, Int>> = listOf(
        SurvivalBiome.TEMPERATE_FOREST to R.drawable.img_biome_forest_1798456247935,
        SurvivalBiome.ARCTIC_TUNDRA to R.drawable.img_biome_tundra_1798456246293,
        SurvivalBiome.EQUATORIAL_DESERT to R.drawable.img_biome_desert_1798456245791,
        SurvivalBiome.TROPICAL_SWAMP to R.drawable.img_biome_swamp_1798456247723,
        SurvivalBiome.VOLCANIC_CALDERA to R.drawable.img_biome_volcano_1798456247043
    )
}

private class BiomeShaderEntry(
    val shader: BitmapShader,
    val paint: Paint
)

@Composable
fun SurvivalCanvas(
    snapshot: SurvivalSnapshot,
    worldMap: SurvivalWorldMap,
    onTapHouseTile: (Int, Int) -> Unit = { _, _ -> },
    onTapWorld: (Float, Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    var biomeShaders by remember { mutableStateOf<Map<Int, BiomeShaderEntry>>(emptyMap()) }
    val shaderMatrix = remember { Matrix() }

    if (!isPreview) {
        LaunchedEffect(Unit) {
            val loaded = withContext(Dispatchers.IO) {
                val opts = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.RGB_565
                    inSampleSize = 2
                }
                val result = mutableMapOf<Int, BiomeShaderEntry>()
                BiomeArtCatalog.GALLERY_ITEMS.forEach { (_, resId) ->
                    runCatching {
                        BitmapFactory.decodeResource(context.resources, resId, opts)?.let { bmp ->
                            val shader = BitmapShader(bmp, Shader.TileMode.MIRROR, Shader.TileMode.MIRROR)
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                                this.shader = shader
                            }
                            result[resId] = BiomeShaderEntry(shader, paint)
                        }
                    }
                }
                result
            }
            biomeShaders = loaded
        }
    }

    val textPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val npcPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    // Single cached radial mist puff bitmap — eliminates 150-250 RadialGradient allocations per frame!
    val fogPuffBitmap = remember {
        val sz = 96
        val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(bmp)
        val r = sz * 0.5f
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                r, r, r,
                intArrayOf(0x990A131F.toInt(), 0x4D0A131F.toInt(), 0x000A131F),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawCircle(r, r, r, p)
        bmp
    }
    val fogDstRect = remember { RectF() }

    val latestSnapshot by rememberUpdatedState(snapshot)
    val latestOnTapTile by rememberUpdatedState(onTapHouseTile)
    val latestOnTapWorld by rememberUpdatedState(onTapWorld)
    val tileSize = 64f

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF142419))) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(snapshot.buildModeEnabled) {
                    detectTapGestures { offset ->
                        val s = latestSnapshot
                        val camX = size.width * 0.5f - s.playerX * tileSize
                        val camY = size.height * 0.5f - s.playerY * tileSize
                        val wx = (offset.x - camX) / tileSize
                        val wy = (offset.y - camY) / tileSize
                        if (s.buildModeEnabled) {
                            latestOnTapTile(floor(wx).toInt(), floor(wy).toInt())
                        } else {
                            latestOnTapWorld(wx, wy)
                        }
                    }
                }
        ) {
            val canvasW = size.width
            val canvasH = size.height

            // Center camera on player
            val camX = canvasW * 0.5f - snapshot.playerX * tileSize
            val camY = canvasH * 0.5f - snapshot.playerY * tileSize

            // Visible tile bounds for fast culling on the 96x64 continent
            val visMinX = floor(-camX / tileSize).toInt().coerceAtLeast(0) - 2
            val visMaxX = floor((canvasW - camX) / tileSize).toInt().coerceAtMost(worldMap.width - 1) + 2
            val visMinY = floor(-camY / tileSize).toInt().coerceAtLeast(0) - 2
            val visMaxY = floor((canvasH - camY) / tileSize).toInt().coerceAtMost(worldMap.height - 1) + 2

            // Slightly larger & softer painted tile scale so the ground feels calm and spacious
            val texScale = 1.08f
            shaderMatrix.setScale(texScale, texScale)
            shaderMatrix.postTranslate(camX, camY)
            biomeShaders.values.forEach { entry ->
                entry.shader.setLocalMatrix(shaderMatrix)
            }

            // 1. Seamless world-anchored Nano Banana painted ground + organic biome transitions & natural water
            drawSeamlessContinentTerrain(
                worldMap = worldMap,
                baseBiome = snapshot.currentBiome,
                biomeShaders = biomeShaders,
                camX = camX,
                camY = camY,
                tileSize = tileSize,
                visMinX = visMinX.coerceAtLeast(0),
                visMaxX = visMaxX.coerceAtMost(worldMap.width - 1),
                visMinY = visMinY.coerceAtLeast(0),
                visMaxY = visMaxY.coerceAtMost(worldMap.height - 1),
                canvasW = canvasW,
                canvasH = canvasH,
                frameVersion = snapshot.frameVersion
            )

            // Calm atmospheric ground wash so the detailed painted art stays secondary to hero, monsters & camp
            val groundScrim = when (snapshot.currentBiome) {
                SurvivalBiome.TEMPERATE_FOREST -> Color(0x6E1B2B1D)
                SurvivalBiome.ARCTIC_TUNDRA, SurvivalBiome.ALPINE_PEAKS -> Color(0x5A1C3042)
                SurvivalBiome.EQUATORIAL_DESERT, SurvivalBiome.BEACH -> Color(0x583E2813)
                SurvivalBiome.TROPICAL_SWAMP, SurvivalBiome.RIVER_BASIN -> Color(0x6211241B)
                SurvivalBiome.VOLCANIC_CALDERA -> Color(0x541B1218)
                SurvivalBiome.OCEAN -> Color(0x4E10253A)
            }
            drawRect(color = groundScrim, size = Size(canvasW, canvasH))

            // 2. Wooden Bridges & House Backwalls + Valid Room Glow
            drawHouseBackwallsAndBridges(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY)

            // 3. Build Mode Grid Overlay
            if (snapshot.buildModeEnabled) {
                drawBuildGridOverlay(snapshot, camX, camY, tileSize)
            }

            // 4. World Objects (Biome Resources, Altars, Campfires, Turrets, Traps) + Deployed Classic TD Towers
            drawWorldObjects(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY)
            drawDeployedTowers(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY, textPaint)

            // 5. Terraria/Minecraft Foreground Blocks, Doors, Windows, Torches, Furniture
            drawHouseForegroundPieces(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY)

            // 6. Ground Item Drops
            drawGroundDrops(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY)

            // 7. Terraria Resident NPCs
            drawHouseNpcs(snapshot, camX, camY, tileSize, npcPaint, visMinX, visMaxX, visMinY, visMaxY)

            // 8. Creatures & 5 Biome Bosses
            drawCreatures(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY, textPaint)

            // 9. Ring Effects (Explosions, Frost Nova, Sunfire), Projectiles & Beams
            drawRingEffects(snapshot, camX, camY, tileSize)
            drawTurretProjectiles(snapshot, camX, camY, tileSize, visMinX, visMaxX, visMinY, visMaxY)
            drawLightningBeams(snapshot, camX, camY, tileSize)

            // 10. Player (Survivor Carrot)
            drawPlayer(snapshot, camX, camY, tileSize)

            // 11. Cached soft radial mist fog-of-war (zero per-frame gradient allocations!)
            drawFogOfWarOverlay(
                worldMap = worldMap,
                fogPuffBitmap = fogPuffBitmap,
                fogDstRect = fogDstRect,
                camX = camX,
                camY = camY,
                tileSize = tileSize,
                visMinX = visMinX.coerceAtLeast(0),
                visMaxX = visMaxX.coerceAtMost(worldMap.width - 1),
                visMinY = visMinY.coerceAtLeast(0),
                visMaxY = visMaxY.coerceAtMost(worldMap.height - 1)
            )

            // 12. Dynamic Day/Dusk/Night Cutout Lighting & Charlie Warning
            drawDayNightLighting(snapshot, camX, camY, tileSize, canvasW, canvasH, visMinX, visMaxX, visMinY, visMaxY)

            // 13. Biome atmospheric edge tint (frost in tundra, embers in volcano)
            drawBiomeAtmosphere(snapshot.currentBiome, snapshot.frameVersion, canvasW, canvasH)

            // 14. Low Sanity Nightmare Vignette
            if (snapshot.sanity < 40f) {
                drawSanityNightmareVignette(snapshot.sanity, canvasW, canvasH)
            }

            // 15. Off-screen lit campfire compass hint
            drawCampfireCompass(snapshot, camX, camY, tileSize, canvasW, canvasH)

            // 16. Floating Combat & Gathering Texts
            drawFloatingTexts(snapshot, camX, camY, tileSize, textPaint)
        }
    }
}

private fun DrawScope.drawSeamlessContinentTerrain(
    worldMap: SurvivalWorldMap,
    baseBiome: SurvivalBiome,
    biomeShaders: Map<Int, BiomeShaderEntry>,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int,
    canvasW: Float,
    canvasH: Float,
    frameVersion: Long
) {
    val nativeCanvas = drawContext.canvas.nativeCanvas
    val baseResId = BiomeArtCatalog.drawableFor(
        if (baseBiome == SurvivalBiome.OCEAN || baseBiome == SurvivalBiome.RIVER_BASIN) {
            SurvivalBiome.TEMPERATE_FOREST
        } else {
            baseBiome
        }
    )
    val baseEntry = biomeShaders[baseResId]

    // 1. Full viewport base filled with world-anchored seamless Nano Banana art (ZERO blocky rectangles!)
    if (baseEntry != null) {
        nativeCanvas.drawRect(0f, 0f, canvasW, canvasH, baseEntry.paint)
    } else {
        drawRect(color = Color(baseBiome.mapColorHex), size = Size(canvasW, canvasH))
    }

    // 2. Collect visible water & neighboring land tiles in ONE pass instead of 4 separate loops
    val landBlendR = tileSize * 0.88f
    val waterTiles = ArrayList<Triple<Int, Int, SurvivalBiome>>(64)
    for (gy in visMinY..visMaxY) {
        val cy = camY + (gy + 0.5f) * tileSize
        for (gx in visMinX..visMaxX) {
            val biome = worldMap.biomeAt(gx, gy)
            if (biome == baseBiome) continue
            if (biome == SurvivalBiome.OCEAN || biome == SurvivalBiome.RIVER_BASIN) {
                waterTiles.add(Triple(gx, gy, biome))
                continue
            }
            val cx = camX + (gx + 0.5f) * tileSize
            val resId = BiomeArtCatalog.drawableFor(biome)
            val entry = biomeShaders[resId]
            if (biome == SurvivalBiome.BEACH) {
                drawCircle(color = Color(0xCCDFC285), radius = tileSize * 0.84f, center = Offset(cx, cy))
            } else if (entry != null && resId != baseResId) {
                nativeCanvas.drawCircle(cx, cy, landBlendR, entry.paint)
            } else if (biome == SurvivalBiome.ALPINE_PEAKS) {
                drawCircle(color = Color(0x666C757D), radius = landBlendR, center = Offset(cx, cy))
            }
        }
    }

    if (waterTiles.isNotEmpty()) {
        // 3. Soft sandy/earthy riverbanks & shoreline under natural water bodies
        waterTiles.forEach { (gx, gy, biome) ->
            val cx = camX + (gx + 0.5f) * tileSize
            val cy = camY + (gy + 0.5f) * tileSize
            val bankColor = if (biome == SurvivalBiome.OCEAN) Color(0xFFD2B47A) else Color(0xFF8C7A5B)
            drawCircle(color = bankColor, radius = tileSize * 0.90f, center = Offset(cx, cy))
        }

        // 4. Smooth rounded water surface + gentle wave shimmer in a single pass
        val waveShift = ((frameVersion % 90L) / 90f) * 6.283f
        waterTiles.forEach { (gx, gy, biome) ->
            val cx = camX + (gx + 0.5f) * tileSize
            val cy = camY + (gy + 0.5f) * tileSize
            val waterColor = if (biome == SurvivalBiome.OCEAN) Color(0xFF153B5B) else Color(0xFF215B69)
            drawCircle(color = waterColor, radius = tileSize * 0.78f, center = Offset(cx, cy))
            if ((gx + gy) % 2 == 0) {
                val shift = sin(waveShift + gx * 0.8f + gy * 0.5f) * 7f
                drawLine(
                    color = Color(0x44C8EEF5),
                    start = Offset(cx - 12f + shift, cy - 4f),
                    end = Offset(cx + 12f + shift, cy - 4f),
                    strokeWidth = 2.4f
                )
            }
        }
    }
}

private fun DrawScope.drawHouseBackwallsAndBridges(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    // 1. Wooden bridges (under objects & characters so you can walk across ocean/river)
    snapshot.houseWalls.forEach { tile ->
        if (tile.piece != HousePieceType.WOOD_FLOOR) return@forEach
        if (tile.gx !in visMinX..visMaxX || tile.gy !in visMinY..visMaxY) return@forEach
        val left = camX + tile.gx * tileSize
        val top = camY + tile.gy * tileSize
        drawRect(
            color = Color(0xFFA47148),
            topLeft = Offset(left + 1f, top + 1f),
            size = Size(tileSize - 2f, tileSize - 2f)
        )
        for (i in 1..3) {
            drawLine(
                color = Color(0xFF582F0E),
                start = Offset(left + 2f, top + tileSize * (i * 0.25f)),
                end = Offset(left + tileSize - 2f, top + tileSize * (i * 0.25f)),
                strokeWidth = 2.5f
            )
        }
        drawRect(
            color = Color(0xFF6F4518),
            topLeft = Offset(left + 1f, top + 1f),
            size = Size(tileSize - 2f, tileSize - 2f),
            style = Stroke(width = 3f)
        )
    }

    // 2. Terraria background walls
    snapshot.houseBackwalls.forEach { (gx, gy) ->
        if (gx !in visMinX..visMaxX || gy !in visMinY..visMaxY) return@forEach
        val left = camX + gx * tileSize
        val top = camY + gy * tileSize
        drawRect(
            color = Color(0xFF6B4828),
            topLeft = Offset(left, top),
            size = Size(tileSize, tileSize)
        )
        drawLine(
            color = Color(0xFF4F341B),
            start = Offset(left, top + tileSize * 0.33f),
            end = Offset(left + tileSize, top + tileSize * 0.33f),
            strokeWidth = 2f
        )
        drawLine(
            color = Color(0xFF4F341B),
            start = Offset(left, top + tileSize * 0.67f),
            end = Offset(left + tileSize, top + tileSize * 0.67f),
            strokeWidth = 2f
        )
        drawRect(
            color = Color(0x28FFD166),
            topLeft = Offset(left + 2f, top + 2f),
            size = Size(tileSize - 4f, tileSize - 4f),
            style = Stroke(width = 1.5f)
        )
    }

    // 3. Valid room warm golden floor shimmer
    snapshot.validHouses.forEach { house ->
        house.interiorTiles.forEach { (gx, gy) ->
            if (gx !in visMinX..visMaxX || gy !in visMinY..visMaxY) return@forEach
            drawRect(
                color = Color(0x20FFD166),
                topLeft = Offset(camX + gx * tileSize, camY + gy * tileSize),
                size = Size(tileSize, tileSize)
            )
        }
    }
}

private fun DrawScope.drawBuildGridOverlay(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float
) {
    val px = snapshot.playerX.toInt()
    val py = snapshot.playerY.toInt()
    val minX = (px - 7).coerceAtLeast(1)
    val maxX = (px + 7).coerceAtMost(snapshot.mapWidthTiles - 2)
    val minY = (py - 5).coerceAtLeast(1)
    val maxY = (py + 5).coerceAtMost(snapshot.mapHeightTiles - 2)

    for (gx in minX..maxX) {
        for (gy in minY..maxY) {
            drawRect(
                color = Color(0x4848CAE4),
                topLeft = Offset(camX + gx * tileSize, camY + gy * tileSize),
                size = Size(tileSize, tileSize),
                style = Stroke(width = 1.5f)
            )
        }
    }
}

private fun DrawScope.drawHouseForegroundPieces(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    snapshot.houseWalls.forEach { tile: HouseTile ->
        if (tile.gx !in visMinX..visMaxX || tile.gy !in visMinY..visMaxY) return@forEach
        val left = camX + tile.gx * tileSize
        val top = camY + tile.gy * tileSize
        val cx = left + tileSize * 0.5f
        val cy = top + tileSize * 0.5f

        when (tile.piece) {
            HousePieceType.WOOD_WALL -> {
                drawRoundRect(
                    color = Color(0xFF9C6644),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF582F0E),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 4f)
                )
                drawLine(color = Color(0xFF7F4F24), start = Offset(left + 8f, cy), end = Offset(left + tileSize - 8f, cy), strokeWidth = 3f)
            }
            HousePieceType.STONE_WALL -> {
                drawRoundRect(
                    color = Color(0xFF6C757D),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawRoundRect(
                    color = Color(0xFF343A40),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(5f, 5f),
                    style = Stroke(width = 4f)
                )
                drawLine(color = Color(0xFF495057), start = Offset(left + 4f, cy), end = Offset(left + tileSize - 4f, cy), strokeWidth = 3f)
                drawLine(color = Color(0xFF495057), start = Offset(cx, top + 4f), end = Offset(cx, cy), strokeWidth = 3f)
            }
            HousePieceType.BRICK_WALL -> {
                drawRoundRect(
                    color = Color(0xFFAE3B2B),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawLine(color = Color(0xFFE9ECEF), start = Offset(left + 3f, top + tileSize * 0.35f), end = Offset(left + tileSize - 3f, top + tileSize * 0.35f), strokeWidth = 2.5f)
                drawLine(color = Color(0xFFE9ECEF), start = Offset(left + 3f, top + tileSize * 0.7f), end = Offset(left + tileSize - 3f, top + tileSize * 0.7f), strokeWidth = 2.5f)
                drawLine(color = Color(0xFFE9ECEF), start = Offset(cx, top + 3f), end = Offset(cx, top + tileSize * 0.35f), strokeWidth = 2.5f)
                drawLine(color = Color(0xFFE9ECEF), start = Offset(left + tileSize * 0.25f, top + tileSize * 0.35f), end = Offset(left + tileSize * 0.25f, top + tileSize * 0.7f), strokeWidth = 2.5f)
                drawRoundRect(
                    color = Color(0xFF5C1E15),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 3.5f)
                )
            }
            HousePieceType.OBSIDIAN_WALL -> {
                drawRoundRect(
                    color = Color(0xFF240046),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF7B2CBF),
                    topLeft = Offset(left + 2f, top + 2f),
                    size = Size(tileSize - 4f, tileSize - 4f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 4f)
                )
                drawCircle(color = Color(0xFFC77DFF), radius = 6f, center = Offset(left + 18f, top + 18f))
                drawCircle(color = Color(0xFF9D4EDD), radius = 4.5f, center = Offset(left + 44f, top + 40f))
            }
            HousePieceType.GLASS_WINDOW -> {
                drawRoundRect(
                    color = Color(0x88CAF0F8),
                    topLeft = Offset(left + 4f, top + 4f),
                    size = Size(tileSize - 8f, tileSize - 8f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawLine(color = Color(0xAAFFFFFF), start = Offset(left + 12f, top + 12f), end = Offset(left + 24f, top + 24f), strokeWidth = 3f)
                drawLine(color = Color(0xFF7F4F24), start = Offset(cx, top + 4f), end = Offset(cx, top + tileSize - 4f), strokeWidth = 3.5f)
                drawLine(color = Color(0xFF7F4F24), start = Offset(left + 4f, cy), end = Offset(left + tileSize - 4f, cy), strokeWidth = 3.5f)
                drawRoundRect(
                    color = Color(0xFF582F0E),
                    topLeft = Offset(left + 4f, top + 4f),
                    size = Size(tileSize - 8f, tileSize - 8f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 4f)
                )
            }
            HousePieceType.WOOD_DOOR -> {
                val playerNear = hypot(tile.gx + 0.5f - snapshot.playerX, tile.gy + 0.5f - snapshot.playerY) < 1.35f
                if (playerNear) {
                    drawRect(color = Color(0xFF582F0E), topLeft = Offset(left + 4f, top + 4f), size = Size(10f, tileSize - 8f))
                    drawRect(color = Color(0xFFDDA15E), topLeft = Offset(left + 6f, top + 6f), size = Size(6f, tileSize - 12f))
                } else {
                    drawRoundRect(
                        color = Color(0xFFB07D4F),
                        topLeft = Offset(left + 10f, top + 4f),
                        size = Size(tileSize - 20f, tileSize - 8f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFF582F0E),
                        topLeft = Offset(left + 10f, top + 4f),
                        size = Size(tileSize - 20f, tileSize - 8f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 3.5f)
                    )
                    drawCircle(color = Color(0xFFFFD166), radius = 4.5f, center = Offset(cx + 10f, cy))
                }
            }
            HousePieceType.WALL_TORCH -> {
                val flicker = ((snapshot.frameVersion % 10L).toInt() - 5) * 0.25f
                drawLine(color = Color(0xFF6C584C), start = Offset(cx, cy + 16f), end = Offset(cx, cy - 4f), strokeWidth = 6f)
                drawCircle(color = Color(0xFFFF9F1C), radius = 11f + abs(flicker), center = Offset(cx, cy - 10f))
                drawCircle(color = Color(0xFFFFE66D), radius = 6f, center = Offset(cx, cy - 11f))
            }
            HousePieceType.FURNITURE_SET -> {
                drawRoundRect(color = Color(0xFFA47148), topLeft = Offset(left + 10f, top + 18f), size = Size(32f, 12f), cornerRadius = CornerRadius(3f, 3f))
                drawRect(color = Color(0xFF582F0E), topLeft = Offset(left + 14f, top + 30f), size = Size(6f, 18f))
                drawRect(color = Color(0xFF582F0E), topLeft = Offset(left + 32f, top + 30f), size = Size(6f, 18f))
                drawRect(color = Color(0xFF8B5E34), topLeft = Offset(left + 44f, top + 24f), size = Size(12f, 24f))
                drawRect(color = Color(0xFF582F0E), topLeft = Offset(left + 50f, top + 12f), size = Size(6f, 14f))
                drawCircle(color = Color(0xFFFFE66D), radius = 3.5f, center = Offset(left + 26f, top + 15f))
            }
            HousePieceType.WORKBENCH -> {
                drawRoundRect(color = Color(0xFF8D5524), topLeft = Offset(left + 8f, top + 18f), size = Size(tileSize - 16f, 14f), cornerRadius = CornerRadius(4f, 4f))
                drawRect(color = Color(0xFF4A3525), topLeft = Offset(left + 12f, top + 32f), size = Size(8f, 18f))
                drawRect(color = Color(0xFF4A3525), topLeft = Offset(left + tileSize - 20f, top + 32f), size = Size(8f, 18f))
                drawRect(color = Color(0xFFADB5BD), topLeft = Offset(left + 20f, top + 12f), size = Size(16f, 6f))
            }
            HousePieceType.WOOD_FLOOR, HousePieceType.WOOD_BACKWALL, HousePieceType.DEMOLISH -> Unit
        }

        if (tile.piece.blocksMonsters && tile.hp < tile.piece.maxHp) {
            val pct = (tile.hp / tile.piece.maxHp).coerceIn(0f, 1f)
            drawRect(color = Color.Black, topLeft = Offset(left + 8f, top - 6f), size = Size(tileSize - 16f, 5f))
            drawRect(color = Color(0xFFFF9F1C), topLeft = Offset(left + 8f, top - 6f), size = Size((tileSize - 16f) * pct, 5f))
        }
    }
}

private fun DrawScope.drawHouseNpcs(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    npcPaint: Paint,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    snapshot.npcs.forEach { npc ->
        if (npc.x.toInt() !in visMinX..visMaxX || npc.y.toInt() !in visMinY..visMaxY) return@forEach
        val nx = camX + npc.x * tileSize
        val ny = camY + npc.y * tileSize

        drawOval(color = Color(0x44000000), topLeft = Offset(nx - 14f, ny - 4f), size = Size(28f, 10f))
        drawRoundRect(color = Color(npc.kind.bodyColorHex), topLeft = Offset(nx - 10f, ny - 24f), size = Size(20f, 22f), cornerRadius = CornerRadius(6f, 6f))
        drawCircle(color = Color(0xFFFFE5D9), radius = 9f, center = Offset(nx, ny - 30f))
        when (npc.kind) {
            TerrariaNpcKind.WIZARD -> {
                val hatPath = Path().apply {
                    moveTo(nx, ny - 54f)
                    lineTo(nx - 12f, ny - 36f)
                    lineTo(nx + 12f, ny - 36f)
                    close()
                }
                drawPath(hatPath, Color(npc.kind.hatColorHex))
            }
            TerrariaNpcKind.NURSE -> {
                drawRect(color = Color.White, topLeft = Offset(nx - 8f, ny - 42f), size = Size(16f, 6f))
                drawCircle(color = Color(0xFFE63946), radius = 2.5f, center = Offset(nx, ny - 39f))
            }
            else -> {
                drawCircle(color = Color(npc.kind.hatColorHex), radius = 9.5f, center = Offset(nx, ny - 35f))
            }
        }
        drawCircle(color = Color(0xFF1D3557), radius = 2f, center = Offset(nx - 3.5f, ny - 30f))
        drawCircle(color = Color(0xFF1D3557), radius = 2f, center = Offset(nx + 3.5f, ny - 30f))

        npcPaint.color = android.graphics.Color.WHITE
        drawContext.canvas.nativeCanvas.drawText("${npc.kind.emoji}${npc.kind.displayName}", nx, ny - 52f, npcPaint)
    }
}

private fun DrawScope.drawWorldObjects(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    snapshot.worldObjects.forEach { obj ->
        if (obj.x.toInt() !in visMinX..visMaxX || obj.y.toInt() !in visMinY..visMaxY) return@forEach
        val ox = camX + obj.x * tileSize
        val oy = camY + obj.y * tileSize

        if (obj.id == snapshot.nearestInteractObjectId) {
            drawCircle(
                color = if (obj.kind == WorldObjectKind.CAMPFIRE) Color(0xAAFF9F1C) else Color(0xAA80ED99),
                radius = tileSize * 0.48f,
                center = Offset(ox, oy - 4f),
                style = Stroke(width = 3.5f)
            )
        }

        drawOval(
            color = Color(0x33000000),
            topLeft = Offset(ox - tileSize * 0.35f, oy - tileSize * 0.15f),
            size = Size(tileSize * 0.7f, tileSize * 0.3f)
        )

        when (obj.kind) {
            WorldObjectKind.TREE_PINE -> {
                drawRect(color = Color(0xFF4A3525), topLeft = Offset(ox - 6f, oy - 28f), size = Size(12f, 28f))
                val p1 = Path().apply {
                    moveTo(ox, oy - 55f); lineTo(ox - 24f, oy - 22f); lineTo(ox + 24f, oy - 22f); close()
                }
                drawPath(p1, Color(0xFF1B432C))
                val p2 = Path().apply {
                    moveTo(ox, oy - 68f); lineTo(ox - 18f, oy - 38f); lineTo(ox + 18f, oy - 38f); close()
                }
                drawPath(p2, Color(0xFF235336))
            }
            WorldObjectKind.GLACIAL_SPRUCE -> {
                drawRect(color = Color(0xFF495057), topLeft = Offset(ox - 6f, oy - 28f), size = Size(12f, 28f))
                val p1 = Path().apply {
                    moveTo(ox, oy - 56f); lineTo(ox - 24f, oy - 20f); lineTo(ox + 24f, oy - 20f); close()
                }
                drawPath(p1, Color(0xFF2D6A7B))
                val p2 = Path().apply {
                    moveTo(ox, oy - 70f); lineTo(ox - 17f, oy - 38f); lineTo(ox + 17f, oy - 38f); close()
                }
                drawPath(p2, Color(0xFFADE8F4))
            }
            WorldObjectKind.PALM_TREE -> {
                drawLine(color = Color(0xFF9C6644), start = Offset(ox, oy), end = Offset(ox + 8f, oy - 48f), strokeWidth = 10f)
                drawLine(color = Color(0xFF52B788), start = Offset(ox + 8f, oy - 48f), end = Offset(ox - 18f, oy - 40f), strokeWidth = 7f)
                drawLine(color = Color(0xFF52B788), start = Offset(ox + 8f, oy - 48f), end = Offset(ox + 32f, oy - 38f), strokeWidth = 7f)
                drawLine(color = Color(0xFF74C69D), start = Offset(ox + 8f, oy - 48f), end = Offset(ox - 8f, oy - 62f), strokeWidth = 6f)
                drawLine(color = Color(0xFF74C69D), start = Offset(ox + 8f, oy - 48f), end = Offset(ox + 26f, oy - 60f), strokeWidth = 6f)
                drawCircle(color = Color(0xFF6F4518), radius = 4.5f, center = Offset(ox + 4f, oy - 44f))
            }
            WorldObjectKind.BOULDER -> {
                drawRoundRect(color = Color(0xFF6C757D), topLeft = Offset(ox - 20f, oy - 24f), size = Size(40f, 28f), cornerRadius = CornerRadius(12f, 12f))
                drawCircle(color = Color(0xFFFFD166), radius = 3.5f, center = Offset(ox - 6f, oy - 14f))
                drawCircle(color = Color(0xFF343A40), radius = 4f, center = Offset(ox + 8f, oy - 10f))
            }
            WorldObjectKind.IRON_ORE_NODE -> {
                drawRoundRect(color = Color(0xFF495057), topLeft = Offset(ox - 22f, oy - 26f), size = Size(44f, 30f), cornerRadius = CornerRadius(10f, 10f))
                drawRect(color = Color(0xFFCBD5E1), topLeft = Offset(ox - 12f, oy - 18f), size = Size(10f, 8f))
                drawRect(color = Color(0xFF94A3B8), topLeft = Offset(ox + 4f, oy - 12f), size = Size(12f, 7f))
            }
            WorldObjectKind.OBSIDIAN_NODE -> {
                val crystal = Path().apply {
                    moveTo(ox, oy - 44f); lineTo(ox - 18f, oy - 12f); lineTo(ox - 10f, oy + 2f)
                    lineTo(ox + 12f, oy + 2f); lineTo(ox + 20f, oy - 16f); close()
                }
                drawPath(crystal, Color(0xFF240046))
                drawPath(crystal, Color(0xFFC77DFF), style = Stroke(width = 3f))
                drawCircle(color = Color(0xFFFF5400), radius = 4f, center = Offset(ox - 4f, oy - 16f))
            }
            WorldObjectKind.ICE_CRYSTAL_NODE -> {
                val ice = Path().apply {
                    moveTo(ox, oy - 42f); lineTo(ox - 16f, oy - 8f); lineTo(ox + 16f, oy - 8f); close()
                }
                drawPath(ice, Color(0xDD48CAE4))
                drawPath(ice, Color.White, style = Stroke(width = 2.5f))
            }
            WorldObjectKind.CACTUS -> {
                drawRoundRect(color = Color(0xFF2D6A4F), topLeft = Offset(ox - 8f, oy - 40f), size = Size(16f, 40f), cornerRadius = CornerRadius(8f, 8f))
                drawRoundRect(color = Color(0xFF40916C), topLeft = Offset(ox - 20f, oy - 28f), size = Size(14f, 10f), cornerRadius = CornerRadius(5f, 5f))
                drawRoundRect(color = Color(0xFF40916C), topLeft = Offset(ox - 20f, oy - 36f), size = Size(8f, 14f), cornerRadius = CornerRadius(4f, 4f))
                drawCircle(color = Color(0xFFFF4D6D), radius = 4f, center = Offset(ox, oy - 42f))
            }
            WorldObjectKind.GLOW_MUSHROOM -> {
                drawRect(color = Color(0xFFCED4DA), topLeft = Offset(ox - 4f, oy - 16f), size = Size(8f, 16f))
                drawCircle(color = Color(0xFF00F5D4), radius = 14f, center = Offset(ox, oy - 20f))
                drawCircle(color = Color(0xFF72EFDD), radius = 4f, center = Offset(ox - 5f, oy - 22f))
                drawCircle(color = Color(0xFFFFFFFF), radius = 2.5f, center = Offset(ox + 5f, oy - 18f))
            }
            WorldObjectKind.BOSS_ALTAR -> {
                val pulse = ((snapshot.frameVersion % 24L) / 24f) * 6.283f
                val glowR = 34f + sin(pulse) * 6f
                drawCircle(color = Color(0x44FFD166), radius = glowR, center = Offset(ox, oy - 10f))
                drawRoundRect(color = Color(0xFF343A40), topLeft = Offset(ox - 28f, oy - 20f), size = Size(56f, 28f), cornerRadius = CornerRadius(8f, 8f))
                drawRoundRect(color = Color(0xFFFFD166), topLeft = Offset(ox - 28f, oy - 20f), size = Size(56f, 28f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(width = 3f))
                drawCircle(color = Color(0xFFFF4D6D), radius = 9f, center = Offset(ox, oy - 28f))
                drawCircle(color = Color(0xFFFFE66D), radius = 4.5f, center = Offset(ox, oy - 28f))
            }
            WorldObjectKind.BERRY_BUSH -> {
                if (obj.regrowTimer <= 0f) {
                    drawCircle(color = Color(0xFF2D6A4F), radius = 18f, center = Offset(ox, oy - 10f))
                    drawCircle(color = Color(0xFFFF4D6D), radius = 4.5f, center = Offset(ox - 6f, oy - 12f))
                    drawCircle(color = Color(0xFFFF4D6D), radius = 4f, center = Offset(ox + 6f, oy - 14f))
                    drawCircle(color = Color(0xFFFF4D6D), radius = 5f, center = Offset(ox, oy - 6f))
                } else {
                    drawCircle(color = Color(0xFF40534C), radius = 14f, center = Offset(ox, oy - 8f))
                }
            }
            WorldObjectKind.WILD_CARROT_PATCH -> {
                drawCircle(color = Color(0xFFFB8500), radius = 8f, center = Offset(ox, oy - 4f))
                val leafPath = Path().apply {
                    moveTo(ox, oy - 6f); lineTo(ox - 8f, oy - 20f); lineTo(ox + 8f, oy - 20f); close()
                }
                drawPath(leafPath, Color(0xFF52B788))
            }
            WorldObjectKind.SAPLING -> {
                if (obj.regrowTimer <= 0f) {
                    drawLine(color = Color(0xFF936639), start = Offset(ox, oy), end = Offset(ox - 6f, oy - 22f), strokeWidth = 4f)
                    drawCircle(color = Color(0xFF74C69D), radius = 6f, center = Offset(ox - 7f, oy - 22f))
                } else {
                    drawCircle(color = Color(0xFF6C584C), radius = 4f, center = Offset(ox, oy - 2f))
                }
            }
            WorldObjectKind.GRASS_TUFT -> {
                if (obj.regrowTimer <= 0f) {
                    drawLine(color = Color(0xFF55A630), start = Offset(ox, oy), end = Offset(ox - 8f, oy - 18f), strokeWidth = 3f)
                    drawLine(color = Color(0xFF80B918), start = Offset(ox, oy), end = Offset(ox, oy - 22f), strokeWidth = 3.5f)
                    drawLine(color = Color(0xFF55A630), start = Offset(ox, oy), end = Offset(ox + 8f, oy - 18f), strokeWidth = 3f)
                } else {
                    drawCircle(color = Color(0xFF4F5D2F), radius = 5f, center = Offset(ox, oy - 2f))
                }
            }
            WorldObjectKind.FLOWER -> {
                drawCircle(color = Color(0xFFFF85A1), radius = 8f, center = Offset(ox, oy - 8f))
                drawCircle(color = Color(0xFFFFE66D), radius = 3.5f, center = Offset(ox, oy - 8f))
            }
            WorldObjectKind.CAMPFIRE -> {
                if (obj.fuelTimeSec > 0f) {
                    val flicker = ((snapshot.frameVersion % 12L).toInt() - 6) * 0.35f
                    // Warm cozy campfire ground glow visible even in daylight
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FFB703), Color(0x22FB8500), Color.Transparent),
                            center = Offset(ox, oy - 4f),
                            radius = 58f + abs(flicker)
                        ),
                        radius = 58f + abs(flicker),
                        center = Offset(ox, oy - 4f)
                    )
                    drawCircle(color = Color(0xFF343A40), radius = 19f, center = Offset(ox, oy - 4f), style = Stroke(width = 7f))
                    drawCircle(color = Color(0xFF6C757D), radius = 19f, center = Offset(ox, oy - 4f), style = Stroke(width = 4f))
                    drawCircle(color = Color(0xFFFF7B00), radius = 14f + abs(flicker), center = Offset(ox, oy - 7f))
                    drawCircle(color = Color(0xFFFFD166), radius = 8f, center = Offset(ox, oy - 10f))
                } else {
                    drawCircle(color = Color(0xFF343A40), radius = 18f, center = Offset(ox, oy - 4f), style = Stroke(width = 6f))
                    drawCircle(color = Color(0xFF2B2D42), radius = 11f, center = Offset(ox, oy - 4f))
                }
            }
            WorldObjectKind.SURVIVAL_TURRET -> {
                val isTesla = ("tesla_coil" in snapshot.activeBoons)
                drawLine(color = Color(0xFF6C584C), start = Offset(ox - 10f, oy), end = Offset(ox, oy - 16f), strokeWidth = 4f)
                drawLine(color = Color(0xFF6C584C), start = Offset(ox + 10f, oy), end = Offset(ox, oy - 16f), strokeWidth = 4f)
                drawCircle(color = if (isTesla) Color(0xFF00B4D8) else Color(0xFFE76F51), radius = 12f, center = Offset(ox, oy - 18f))
                drawRect(color = Color(0xFF264653), topLeft = Offset(ox + 4f, oy - 21f), size = Size(14f, 6f))
            }
            WorldObjectKind.TOOTH_TRAP -> {
                val armed = obj.attackCooldown <= 0f
                drawRoundRect(
                    color = if (armed) Color(0xFF6C757D) else Color(0xFF495057),
                    topLeft = Offset(ox - 13f, oy - 10f),
                    size = Size(26f, 16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                val spikeColor = if (armed) Color(0xFFF8F9FA) else Color(0xFFADB5BD)
                val spikeH = if (armed) 16f else 10f
                drawLine(color = spikeColor, start = Offset(ox - 8f, oy - 4f), end = Offset(ox - 10f, oy - spikeH), strokeWidth = 3f)
                drawLine(color = spikeColor, start = Offset(ox, oy - 4f), end = Offset(ox, oy - spikeH - 2f), strokeWidth = 3f)
                drawLine(color = spikeColor, start = Offset(ox + 8f, oy - 4f), end = Offset(ox + 10f, oy - spikeH), strokeWidth = 3f)
            }
        }
    }
}

private fun DrawScope.drawGroundDrops(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    snapshot.groundDrops.forEach { drop ->
        if (drop.x.toInt() !in visMinX..visMaxX || drop.y.toInt() !in visMinY..visMaxY) return@forEach
        val dx = camX + drop.x * tileSize
        val dy = camY + drop.y * tileSize
        drawCircle(color = Color(0x55FFFFFF), radius = 12f, center = Offset(dx, dy))
        val dropColor = when (drop.item) {
            SurvivalItemType.LOGS -> Color(0xFF936639)
            SurvivalItemType.TWIGS, SurvivalItemType.CUT_GRASS -> Color(0xFF74C69D)
            SurvivalItemType.FLINT, SurvivalItemType.ROCKS, SurvivalItemType.IRON_ORE -> Color(0xFFCBD5E1)
            SurvivalItemType.OBSIDIAN -> Color(0xFF9D4EDD)
            SurvivalItemType.ICE_CRYSTAL -> Color(0xFF00B4D8)
            SurvivalItemType.GLOW_SPORE -> Color(0xFF00F5D4)
            SurvivalItemType.GOLD_NUGGET -> Color(0xFFFFD166)
            SurvivalItemType.BERRIES, SurvivalItemType.COOKED_BERRIES -> Color(0xFFFF4D6D)
            SurvivalItemType.RAW_CARROT, SurvivalItemType.ROASTED_CARROT -> Color(0xFFF77F00)
            SurvivalItemType.MONSTER_MEAT, SurvivalItemType.COOKED_MEAT -> Color(0xFFE63946)
            SurvivalItemType.NIGHTMARE_FUEL -> Color(0xFF7209B7)
            else -> Color(0xFFE9D8A6)
        }
        drawCircle(color = dropColor, radius = 7.5f, center = Offset(dx, dy))
    }
}

private fun DrawScope.drawCreatures(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int,
    labelPaint: Paint
) {
    snapshot.creatures.forEach { c ->
        if (c.x.toInt() !in visMinX..visMaxX || c.y.toInt() !in visMinY..visMaxY) return@forEach
        val cx = camX + c.x * tileSize
        val cy = camY + c.y * tileSize
        val isFlashing = c.hitFlashTimer > 0f
        val distToPlayer = hypot(c.x - snapshot.playerX, c.y - snapshot.playerY)
        val activeReach = snapshot.equippedTowerWeapon?.let {
            SurvivalArsenalCatalog.handheldRangeFor(it) * (1f + snapshot.gearStats.rangePct)
        } ?: if (c.kind.isBoss) 3.8f else 3.1f
        val inAttackReach = c.kind.isHostile &&
            !(c.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in snapshot.activeBoons) &&
            distToPlayer <= activeReach

        val shadowW = if (c.kind.isBoss) 78f else 36f
        drawOval(
            color = Color(0x55000000),
            topLeft = Offset(cx - shadowW * 0.5f, cy - 6f),
            size = Size(shadowW, if (c.kind.isBoss) 22f else 13f)
        )

        // Pulsing red/gold target reticle when hostile monster is within melee attack range!
        if (inAttackReach) {
            val reticleR = if (c.kind.isBoss) 48f else 28f
            val pulse = 0.65f + 0.3f * abs(sin((snapshot.frameVersion % 24L) / 24f * 6.283f))
            drawCircle(
                color = Color(0xFFFF3838).copy(alpha = pulse),
                radius = reticleR,
                center = Offset(cx, cy - if (c.kind.isBoss) 18f else 8f),
                style = Stroke(width = 3.5f)
            )
        }

        when (c.kind) {
            CreatureKind.RABBIT -> {
                val color = if (isFlashing) Color.White else Color(0xFFF8F9FA)
                drawCircle(color = color, radius = 11f, center = Offset(cx, cy - 8f))
                drawLine(color = color, start = Offset(cx - 3f, cy - 14f), end = Offset(cx - 4f, cy - 24f), strokeWidth = 3f)
                drawLine(color = color, start = Offset(cx + 3f, cy - 14f), end = Offset(cx + 4f, cy - 24f), strokeWidth = 3f)
                drawCircle(color = Color(0xFFFF85A1), radius = 2f, center = Offset(cx + 4f, cy - 9f))
            }
            CreatureKind.HOUND -> {
                val color = if (isFlashing) Color.White else Color(0xFF2B2D42)
                drawRoundRect(color = color, topLeft = Offset(cx - 16f, cy - 18f), size = Size(32f, 18f), cornerRadius = CornerRadius(6f, 6f))
                drawRect(color = color, topLeft = Offset(cx + 8f, cy - 14f), size = Size(10f, 10f))
                drawCircle(color = Color(0xFFFF0054), radius = 3f, center = Offset(cx + 6f, cy - 13f))
            }
            CreatureKind.FROST_WOLF -> {
                val color = if (isFlashing) Color.White else Color(0xFF90E0EF)
                drawRoundRect(color = color, topLeft = Offset(cx - 17f, cy - 19f), size = Size(34f, 19f), cornerRadius = CornerRadius(7f, 7f))
                drawCircle(color = Color(0xFF0077B6), radius = 3.5f, center = Offset(cx + 7f, cy - 13f))
                drawLine(color = Color.White, start = Offset(cx - 10f, cy - 19f), end = Offset(cx - 14f, cy - 27f), strokeWidth = 3.5f)
            }
            CreatureKind.DESERT_SCORPION -> {
                val color = if (isFlashing) Color.White else Color(0xFFD97706)
                drawOval(color = color, topLeft = Offset(cx - 16f, cy - 16f), size = Size(32f, 16f))
                drawLine(color = Color(0xFF92400E), start = Offset(cx - 12f, cy - 12f), end = Offset(cx - 18f, cy - 30f), strokeWidth = 5f)
                drawCircle(color = Color(0xFFFF0054), radius = 4f, center = Offset(cx - 18f, cy - 31f))
                drawCircle(color = Color.Black, radius = 2.5f, center = Offset(cx + 9f, cy - 11f))
            }
            CreatureKind.SWAMP_SLIME -> {
                val color = if (isFlashing) Color.White else Color(0xCC52B788)
                drawCircle(color = color, radius = 15f, center = Offset(cx, cy - 12f))
                drawCircle(color = Color(0xFF00F5D4), radius = 5f, center = Offset(cx - 4f, cy - 16f))
                drawCircle(color = Color.Black, radius = 2.5f, center = Offset(cx + 4f, cy - 13f))
            }
            CreatureKind.LAVA_IMP -> {
                val color = if (isFlashing) Color.White else Color(0xFFFF5400)
                drawCircle(color = color, radius = 15f, center = Offset(cx, cy - 18f))
                drawLine(color = Color(0xFF2B2D42), start = Offset(cx - 6f, cy - 28f), end = Offset(cx - 12f, cy - 38f), strokeWidth = 4f)
                drawLine(color = Color(0xFF2B2D42), start = Offset(cx + 6f, cy - 28f), end = Offset(cx + 12f, cy - 38f), strokeWidth = 4f)
                drawCircle(color = Color(0xFFFFE66D), radius = 3.5f, center = Offset(cx - 5f, cy - 19f))
                drawCircle(color = Color(0xFFFFE66D), radius = 3.5f, center = Offset(cx + 5f, cy - 19f))
            }
            CreatureKind.SHADOW_CRAWLER -> {
                val isAlly = ("shadow_pact" in snapshot.activeBoons)
                val shadowColor = when {
                    isFlashing -> Color.White
                    isAlly -> Color(0xCC5A189A)
                    else -> Color(0xDD3A0CA3)
                }
                drawCircle(color = shadowColor, radius = 20f, center = Offset(cx, cy - 18f))
                val eyeColor = if (isAlly) Color(0xFF80ED99) else Color.White
                drawCircle(color = eyeColor, radius = 2.5f, center = Offset(cx - 5f, cy - 18f))
                drawCircle(color = eyeColor, radius = 2.5f, center = Offset(cx + 5f, cy - 18f))
            }
            CreatureKind.TREEGUARD_BOSS -> {
                val bossColor = if (isFlashing) Color.White else Color(0xFF382314)
                drawRoundRect(color = bossColor, topLeft = Offset(cx - 32f, cy - 65f), size = Size(64f, 65f), cornerRadius = CornerRadius(16f, 16f))
                drawCircle(color = Color(0xFF1B432C), radius = 28f, center = Offset(cx, cy - 42f))
                drawCircle(color = Color(0xFFFF9F1C), radius = 5f, center = Offset(cx - 12f, cy - 45f))
                drawCircle(color = Color(0xFFFF9F1C), radius = 5f, center = Offset(cx + 12f, cy - 45f))
            }
            CreatureKind.DEERCLOPS_BOSS -> {
                val bossColor = if (isFlashing) Color.White else Color(0xFF1E293B)
                drawCircle(color = bossColor, radius = 38f, center = Offset(cx, cy - 48f))
                drawLine(color = Color(0xFF94A3B8), start = Offset(cx - 18f, cy - 70f), end = Offset(cx - 38f, cy - 98f), strokeWidth = 8f)
                drawLine(color = Color(0xFF94A3B8), start = Offset(cx + 18f, cy - 70f), end = Offset(cx + 38f, cy - 98f), strokeWidth = 8f)
                drawCircle(color = Color(0xFF00F5D4), radius = 10f, center = Offset(cx, cy - 48f))
            }
            CreatureKind.SAND_TITAN_BOSS -> {
                val bossColor = if (isFlashing) Color.White else Color(0xFFB45309)
                drawCircle(color = bossColor, radius = 38f, center = Offset(cx, cy - 36f))
                drawCircle(color = Color(0xFFFFD166), radius = 42f, center = Offset(cx, cy - 36f), style = Stroke(width = 4f))
                drawLine(color = Color(0xFFFEF08A), start = Offset(cx - 16f, cy - 16f), end = Offset(cx - 30f, cy + 6f), strokeWidth = 7f)
                drawLine(color = Color(0xFFFEF08A), start = Offset(cx + 16f, cy - 16f), end = Offset(cx + 30f, cy + 6f), strokeWidth = 7f)
                drawCircle(color = Color(0xFFFF0054), radius = 6f, center = Offset(cx - 12f, cy - 42f))
                drawCircle(color = Color(0xFFFF0054), radius = 6f, center = Offset(cx + 12f, cy - 42f))
            }
            CreatureKind.SWAMP_HYDRA_BOSS -> {
                val bossColor = if (isFlashing) Color.White else Color(0xFF14532D)
                drawCircle(color = bossColor, radius = 36f, center = Offset(cx, cy - 36f))
                // 3 Hydra heads
                listOf(-26f to -64f, 0f to -78f, 26f to -64f).forEach { (dx, dy) ->
                    drawLine(color = Color(0xFF22C55E), start = Offset(cx, cy - 36f), end = Offset(cx + dx, cy + dy), strokeWidth = 10f)
                    drawCircle(color = Color(0xFF16A34A), radius = 12f, center = Offset(cx + dx, cy + dy))
                    drawCircle(color = Color(0xFFFFD166), radius = 3.5f, center = Offset(cx + dx, cy + dy - 2f))
                }
            }
            CreatureKind.MAGMA_LORD_BOSS -> {
                val bossColor = if (isFlashing) Color.White else Color(0xFF240046)
                drawRoundRect(color = bossColor, topLeft = Offset(cx - 40f, cy - 84f), size = Size(80f, 84f), cornerRadius = CornerRadius(20f, 20f))
                drawRoundRect(color = Color(0xFFFF5400), topLeft = Offset(cx - 40f, cy - 84f), size = Size(80f, 84f), cornerRadius = CornerRadius(20f, 20f), style = Stroke(width = 5f))
                // Crown of obsidian flames
                val crown = Path().apply {
                    moveTo(cx - 28f, cy - 84f); lineTo(cx - 18f, cy - 108f); lineTo(cx - 6f, cy - 88f)
                    lineTo(cx, cy - 116f); lineTo(cx + 8f, cy - 88f); lineTo(cx + 20f, cy - 108f); lineTo(cx + 28f, cy - 84f); close()
                }
                drawPath(crown, Color(0xFFFF9F1C))
                drawCircle(color = Color(0xFFFFE66D), radius = 8f, center = Offset(cx - 15f, cy - 54f))
                drawCircle(color = Color(0xFFFFE66D), radius = 8f, center = Offset(cx + 15f, cy - 54f))
            }
        }

        if (c.burnTimer > 0f) {
            drawCircle(color = Color(0xCCFF9F1C), radius = 7f, center = Offset(cx + 16f, cy - 22f))
            drawCircle(color = Color(0xFFFFE66D), radius = 3.5f, center = Offset(cx + 16f, cy - 22f))
        }

        if (c.stunTimer > 0f) {
            drawCircle(color = Color(0xFF90E0EF), radius = 14f, center = Offset(cx, cy - 28f), style = Stroke(width = 2.5f))
        }

        if (c.kind.isBoss) {
            labelPaint.color = android.graphics.Color.YELLOW
            labelPaint.textSize = 22f
            val nameY = cy - if (c.kind == CreatureKind.MAGMA_LORD_BOSS) 132f else 112f
            drawContext.canvas.nativeCanvas.drawText("👑${c.kind.displayName}", cx, nameY, labelPaint)
        }

        if (c.kind.isHostile && (c.hp < c.kind.maxHp || c.kind.isBoss)) {
            val barW = if (c.kind.isBoss) 84f else 36f
            val barY = when (c.kind) {
                CreatureKind.MAGMA_LORD_BOSS -> cy - 124f
                CreatureKind.TREEGUARD_BOSS -> cy - 84f
                CreatureKind.DEERCLOPS_BOSS, CreatureKind.SAND_TITAN_BOSS, CreatureKind.SWAMP_HYDRA_BOSS -> cy - 104f
                CreatureKind.SHADOW_CRAWLER -> cy - 44f
                else -> cy - 30f
            }
            val pct = (c.hp / c.kind.maxHp).coerceIn(0f, 1f)
            drawRect(color = Color.Black, topLeft = Offset(cx - barW * 0.5f, barY), size = Size(barW, 6f))
            drawRect(
                color = if (c.kind.isBoss) Color(c.kind.accentColorHex) else Color(0xFFFF3838),
                topLeft = Offset(cx - barW * 0.5f, barY),
                size = Size(barW * pct, 6f)
            )
        }
    }
}

private fun DrawScope.drawDeployedTowers(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int,
    labelPaint: Paint
) {
    snapshot.deployedTowers.forEach { tower ->
        if (tower.x.toInt() !in visMinX..visMaxX || tower.y.toInt() !in visMinY..visMaxY) return@forEach
        val tx = camX + tower.x * tileSize
        val ty = camY + tower.y * tileSize

        // Support aura ring for Sunflower / Lucky Cat
        if (tower.type == TowerType.GALE_FAN || tower.type == TowerType.LUCKY_CAT) {
            drawCircle(
                color = Color(tower.type.accentHex).copy(alpha = 0.22f),
                radius = tileSize * 3.2f,
                center = Offset(tx, ty),
                style = Stroke(width = 2.5f)
            )
        }

        drawOval(color = Color(0x55000000), topLeft = Offset(tx - 20f, ty - 4f), size = Size(40f, 14f))
        drawRoundRect(
            color = Color(0xFF2B2D42),
            topLeft = Offset(tx - 18f, ty - 14f),
            size = Size(36f, 20f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawCircle(color = Color(tower.type.colorHex), radius = 17f, center = Offset(tx, ty - 18f))
        drawCircle(color = Color(tower.type.accentHex), radius = 17f, center = Offset(tx, ty - 18f), style = Stroke(width = 3.5f))
        drawCircle(color = Color(tower.type.accentHex), radius = 6f, center = Offset(tx, ty - 18f))
        labelPaint.color = android.graphics.Color.WHITE
        labelPaint.textSize = 20f
        drawContext.canvas.nativeCanvas.drawText(tower.type.shortName, tx, ty - 11f, labelPaint)
    }
}

private fun DrawScope.drawRingEffects(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float
) {
    snapshot.ringEffects.forEach { ring ->
        val progress = (1f - ring.lifeSec / ring.maxLifeSec).coerceIn(0f, 1f)
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val radiusPx = (ring.maxRadiusTiles * tileSize * (0.28f + 0.72f * progress)).coerceAtLeast(8f)
        val cx = camX + ring.x * tileSize
        val cy = camY + ring.y * tileSize - 10f
        val color = Color(ring.colorHex)
        drawCircle(color = color.copy(alpha = alpha * 0.22f), radius = radiusPx, center = Offset(cx, cy))
        drawCircle(color = color.copy(alpha = alpha * 0.85f), radius = radiusPx, center = Offset(cx, cy), style = Stroke(width = 5f))
    }
}

private fun DrawScope.drawTurretProjectiles(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    snapshot.turretProjectiles.forEach { p ->
        if (p.currX.toInt() !in visMinX..visMaxX || p.currY.toInt() !in visMinY..visMaxY) return@forEach
        val px = camX + p.currX * tileSize
        val py = camY + p.currY * tileSize - 10f
        val col = if (p.isTesla) Color(0xFF00F5D4) else Color(p.colorHex)
        when {
            p.isRocket -> {
                drawCircle(color = Color(0x88FF9F1C), radius = p.radius + 6f, center = Offset(px, py))
                drawCircle(color = col, radius = p.radius, center = Offset(px, py))
                drawCircle(color = Color.White, radius = p.radius * 0.4f, center = Offset(px, py))
            }
            p.isStar -> {
                drawCircle(color = col.copy(alpha = 0.45f), radius = p.radius + 4f, center = Offset(px, py))
                drawCircle(color = Color.White, radius = p.radius * 0.7f, center = Offset(px, py))
            }
            p.isArrow -> {
                drawCircle(color = col.copy(alpha = 0.35f), radius = p.radius + 3f, center = Offset(px, py))
                drawCircle(color = col, radius = p.radius, center = Offset(px, py))
            }
            else -> {
                drawCircle(color = col.copy(alpha = 0.4f), radius = p.radius + 3f, center = Offset(px, py))
                drawCircle(color = col, radius = p.radius, center = Offset(px, py))
            }
        }
    }
}

private fun DrawScope.drawLightningBeams(snapshot: SurvivalSnapshot, camX: Float, camY: Float, tileSize: Float) {
    snapshot.lightningBeams.forEach { beam ->
        val alpha = (beam.lifeSec / 0.28f).coerceIn(0f, 1f)
        val beamColor = Color(beam.colorHex)
        for (i in 0 until beam.points.size - 1) {
            val (x1, y1) = beam.points[i]
            val (x2, y2) = beam.points[i + 1]
            val start = Offset(camX + x1 * tileSize, camY + y1 * tileSize - 12f)
            val end = Offset(camX + x2 * tileSize, camY + y2 * tileSize - 12f)
            drawLine(color = beamColor.copy(alpha = alpha), start = start, end = end, strokeWidth = beam.strokeWidth + 2f)
            drawLine(color = Color.White.copy(alpha = alpha), start = start, end = end, strokeWidth = (beam.strokeWidth * 0.42f).coerceAtLeast(2f))
        }
    }
}

private fun DrawScope.drawPlayer(snapshot: SurvivalSnapshot, camX: Float, camY: Float, tileSize: Float) {
    val px = camX + snapshot.playerX * tileSize
    val py = camY + snapshot.playerY * tileSize

    // Generous hero locator halo & crisp shadow so the playable character dominates the scene clearly
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x5CFFF3B0), Color(0x22FB8500), Color.Transparent),
            center = Offset(px, py - 14f),
            radius = 66f
        ),
        radius = 66f,
        center = Offset(px, py - 14f)
    )
    drawOval(color = Color(0x88000000), topLeft = Offset(px - 28f, py - 7f), size = Size(56f, 20f))

    val isHit = snapshot.playerHitFlash > 0f
    val bodyColor = if (isHit) Color.White else Color(0xFFFF8800)
    val inkColor = Color(0xFF1A1410)

    // Large, charming, unmistakably readable Survivor Carrot Hero (~1.55x larger!)
    val bodyPath = Path().apply {
        moveTo(px, py + 10f)
        lineTo(px - 23f, py - 34f)
        lineTo(px + 23f, py - 34f)
        close()
    }
    drawPath(bodyPath, bodyColor)
    drawPath(bodyPath, inkColor, style = Stroke(width = 4.5f))
    drawCircle(color = bodyColor, radius = 23.5f, center = Offset(px, py - 34f))
    drawCircle(color = inkColor, radius = 23.5f, center = Offset(px, py - 34f), style = Stroke(width = 4.5f))

    when (snapshot.equippedArmor) {
        SurvivalItemType.WOOD_SUIT -> {
            drawRoundRect(color = Color(0xFF6C584C), topLeft = Offset(px - 18f, py - 28f), size = Size(36f, 24f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(color = inkColor, topLeft = Offset(px - 18f, py - 28f), size = Size(36f, 24f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(width = 3.5f))
        }
        SurvivalItemType.IRON_ARMOR -> {
            drawRoundRect(color = Color(0xFFCBD5E1), topLeft = Offset(px - 19f, py - 30f), size = Size(38f, 26f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(color = Color(0xFF334155), topLeft = Offset(px - 19f, py - 30f), size = Size(38f, 26f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(width = 3.5f))
        }
        else -> Unit
    }

    // Bright expressive eyes & rosy cheeks
    drawCircle(color = inkColor, radius = 4.5f, center = Offset(px - 8f, py - 36f))
    drawCircle(color = inkColor, radius = 4.5f, center = Offset(px + 8f, py - 36f))
    drawCircle(color = Color.White, radius = 1.9f, center = Offset(px - 6.5f, py - 37.5f))
    drawCircle(color = Color.White, radius = 1.9f, center = Offset(px + 9.5f, py - 37.5f))
    drawCircle(color = Color(0xBBFF5D8F), radius = 4.5f, center = Offset(px - 14f, py - 28f))
    drawCircle(color = Color(0xBBFF5D8F), radius = 4.5f, center = Offset(px + 14f, py - 28f))

    if (snapshot.equippedHead == SurvivalItemType.GARLAND) {
        drawCircle(color = Color(0xFFFF85A1), radius = 7.5f, center = Offset(px - 14f, py - 56f))
        drawCircle(color = Color(0xFFFFE66D), radius = 7.5f, center = Offset(px, py - 60f))
        drawCircle(color = Color(0xFF70E000), radius = 7.5f, center = Offset(px + 14f, py - 56f))
    } else {
        val tuftPath = Path().apply {
            moveTo(px, py - 52f)
            lineTo(px - 14f, py - 74f)
            lineTo(px + 14f, py - 74f)
            close()
        }
        drawPath(tuftPath, Color(0xFF52B788))
        drawPath(tuftPath, inkColor, style = Stroke(width = 3.5f))
    }

    // Orbiting Mitama equipment gems around hero so equipped gear feels visually alive!
    if (snapshot.equippedMitama.isNotEmpty()) {
        val baseAngle = (snapshot.frameVersion % 120L) / 120f * 6.283f
        snapshot.equippedMitama.forEachIndexed { idx, soul ->
            val a = baseAngle + idx * (6.283f / snapshot.equippedMitama.size)
            val ox = px + cos(a) * 44f
            val oy = py - 24f + sin(a) * 20f
            drawCircle(color = Color(soul.set.colorHex).copy(alpha = 0.45f), radius = 9.5f, center = Offset(ox, oy))
            drawCircle(color = Color(soul.set.colorHex), radius = 5.5f, center = Offset(ox, oy))
            drawCircle(color = Color.White, radius = 2.2f, center = Offset(ox, oy))
        }
    }

    val handX = px + 24f
    val handY = py - 22f
    val heldTower = snapshot.equippedTowerWeapon

    if (snapshot.equippedLight == SurvivalItemType.TORCH && snapshot.torchFuelSec > 0f && heldTower == null) {
        drawLine(color = Color(0xFF7F4F24), start = Offset(handX, handY), end = Offset(handX + 10f, handY - 24f), strokeWidth = 6f)
        drawCircle(color = Color(0xFFFF9F1C), radius = 12f, center = Offset(handX + 10f, handY - 28f))
        drawCircle(color = Color(0xFFFFE66D), radius = 7f, center = Offset(handX + 10f, handY - 29f))
    } else if (heldTower != null) {
        // Draw classic TD handheld weapon cannon/orb/staff colored by TowerType!
        val dx = cos(snapshot.playerFacingAngle)
        val dy = sin(snapshot.playerFacingAngle)
        val gunBase = Offset(px + dx * 18f, py - 26f + dy * 12f)
        val gunTip = Offset(px + dx * 42f, py - 26f + dy * 28f)
        drawLine(color = Color(0xFF1E293B), start = gunBase, end = gunTip, strokeWidth = 11f)
        drawLine(color = Color(heldTower.colorHex), start = gunBase, end = gunTip, strokeWidth = 7f)
        drawCircle(color = Color(heldTower.accentHex), radius = 7.5f, center = gunTip)
        drawCircle(color = Color.White, radius = 3.2f, center = gunTip)
    } else {
        when (snapshot.equippedWeapon) {
            SurvivalItemType.SPEAR -> {
                drawLine(color = Color(0xFFCBD5E1), start = Offset(handX, handY + 10f), end = Offset(handX + 16f, handY - 36f), strokeWidth = 6f)
                drawCircle(color = Color(0xFF1E293B), radius = 5.5f, center = Offset(handX + 16f, handY - 36f))
            }
            SurvivalItemType.IRON_BLADE -> {
                drawLine(color = Color(0xFFF1F5F9), start = Offset(handX, handY + 6f), end = Offset(handX + 20f, handY - 40f), strokeWidth = 8f)
                drawLine(color = Color(0xFFFFD166), start = Offset(handX - 6f, handY - 3f), end = Offset(handX + 14f, handY + 3f), strokeWidth = 6f)
            }
            SurvivalItemType.OBSIDIAN_GREATSWORD -> {
                drawLine(color = Color(0xFFC77DFF), start = Offset(handX, handY + 8f), end = Offset(handX + 22f, handY - 46f), strokeWidth = 10f)
                drawLine(color = Color(0xFFFF5400), start = Offset(handX + 16f, handY - 30f), end = Offset(handX + 24f, handY - 48f), strokeWidth = 4.5f)
                drawLine(color = Color(0xFFFFD166), start = Offset(handX - 7f, handY - 3f), end = Offset(handX + 16f, handY + 3f), strokeWidth = 6.5f)
            }
            SurvivalItemType.AXE -> {
                drawLine(color = Color(0xFF7F4F24), start = Offset(handX, handY), end = Offset(handX + 8f, handY - 22f), strokeWidth = 5.5f)
                drawRect(color = Color(0xFFCBD5E1), topLeft = Offset(handX + 6f, handY - 28f), size = Size(14f, 10f))
            }
            SurvivalItemType.PICKAXE -> {
                drawLine(color = Color(0xFF7F4F24), start = Offset(handX, handY), end = Offset(handX + 8f, handY - 22f), strokeWidth = 5.5f)
                drawLine(color = Color(0xFFCBD5E1), start = Offset(handX - 4f, handY - 26f), end = Offset(handX + 18f, handY - 26f), strokeWidth = 5.5f)
            }
            else -> Unit
        }
    }

    if (snapshot.attackSwingTimer > 0f) {
        val swingColor = when {
            heldTower != null -> Color(heldTower.accentHex).copy(alpha = 0.85f)
            snapshot.equippedWeapon == SurvivalItemType.OBSIDIAN_GREATSWORD -> Color(0xDDFF5400)
            else -> Color(0xDDFFFFFF)
        }
        val slashX = px + cos(snapshot.playerFacingAngle) * 24f
        val slashY = py - 24f + sin(snapshot.playerFacingAngle) * 18f
        drawCircle(
            color = swingColor,
            radius = if (heldTower != null) 34f else if (snapshot.equippedWeapon == SurvivalItemType.OBSIDIAN_GREATSWORD) 56f else 46f,
            center = Offset(slashX, slashY),
            style = Stroke(width = 7f)
        )
    }
}

private fun DrawScope.drawFogOfWarOverlay(
    worldMap: SurvivalWorldMap,
    fogPuffBitmap: Bitmap,
    fogDstRect: RectF,
    camX: Float,
    camY: Float,
    tileSize: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    // Fast cached radial mist puff stamps — ZERO per-frame RadialGradient allocations!
    val mistRadius = tileSize * 1.18f
    val nativeCanvas = drawContext.canvas.nativeCanvas
    for (gy in visMinY..visMaxY) {
        val cy = camY + (gy + 0.5f) * tileSize
        for (gx in visMinX..visMaxX) {
            if (!worldMap.isExplored(gx, gy)) {
                val cx = camX + (gx + 0.5f) * tileSize
                fogDstRect.set(cx - mistRadius, cy - mistRadius, cx + mistRadius, cy + mistRadius)
                nativeCanvas.drawBitmap(fogPuffBitmap, null, fogDstRect, null)
            }
        }
    }
}

private fun DrawScope.drawDayNightLighting(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    canvasW: Float,
    canvasH: Float,
    visMinX: Int,
    visMaxX: Int,
    visMinY: Int,
    visMaxY: Int
) {
    when (snapshot.currentPhase) {
        DayPhase.DAY -> Unit
        DayPhase.DUSK -> {
            drawRect(color = Color(0x32E85D04), topLeft = Offset.Zero, size = Size(canvasW, canvasH))
        }
        DayPhase.NIGHT -> {
            val px = camX + snapshot.playerX * tileSize
            val py = camY + snapshot.playerY * tileSize

            val hasPlayerLight = (snapshot.equippedLight == SurvivalItemType.TORCH && snapshot.torchFuelSec > 0f) ||
                ("ember_soul" in snapshot.activeBoons)
            val playerLightRadius = if ("ember_soul" in snapshot.activeBoons) 245f else 195f
            val fireRadius = if ("haven_hearth" in snapshot.activeBoons) 340f else 265f
            val activeFires = snapshot.worldObjects.filter {
                it.kind == WorldObjectKind.CAMPFIRE && it.fuelTimeSec > 0f &&
                    it.x.toInt() in (visMinX - 4)..(visMaxX + 4) && it.y.toInt() in (visMinY - 4)..(visMaxY + 4)
            }
            val glowShrooms = snapshot.worldObjects.filter {
                it.kind == WorldObjectKind.GLOW_MUSHROOM &&
                    it.x.toInt() in visMinX..visMaxX && it.y.toInt() in visMinY..visMaxY
            }
            val wallTorches = snapshot.houseWalls.filter {
                it.piece == HousePieceType.WALL_TORCH &&
                    it.gx in (visMinX - 3)..(visMaxX + 3) && it.gy in (visMinY - 3)..(visMaxY + 3)
            }

            val nativeCanvas = drawContext.canvas.nativeCanvas
            val saveCount = nativeCanvas.saveLayer(0f, 0f, canvasW, canvasH, null)

            drawRect(color = Color(0xEB07090C), topLeft = Offset.Zero, size = Size(canvasW, canvasH))

            if (hasPlayerLight) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black, Color.Black.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(px, py),
                        radius = playerLightRadius
                    ),
                    radius = playerLightRadius,
                    center = Offset(px, py),
                    blendMode = BlendMode.DstOut
                )
            }

            activeFires.forEach { fire ->
                val fx = camX + fire.x * tileSize
                val fy = camY + fire.y * tileSize
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black, Color.Black.copy(alpha = 0.78f), Color.Transparent),
                        center = Offset(fx, fy),
                        radius = fireRadius
                    ),
                    radius = fireRadius,
                    center = Offset(fx, fy),
                    blendMode = BlendMode.DstOut
                )
            }

            glowShrooms.forEach { shroom ->
                val sx = camX + shroom.x * tileSize
                val sy = camY + shroom.y * tileSize
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.75f), Color.Transparent),
                        center = Offset(sx, sy),
                        radius = 105f
                    ),
                    radius = 105f,
                    center = Offset(sx, sy),
                    blendMode = BlendMode.DstOut
                )
            }

            wallTorches.forEach { torch ->
                val tx = camX + (torch.gx + 0.5f) * tileSize
                val ty = camY + (torch.gy + 0.5f) * tileSize
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black, Color.Black.copy(alpha = 0.8f), Color.Transparent),
                        center = Offset(tx, ty),
                        radius = 230f
                    ),
                    radius = 230f,
                    center = Offset(tx, ty),
                    blendMode = BlendMode.DstOut
                )
            }

            nativeCanvas.restoreToCount(saveCount)

            if (hasPlayerLight) {
                drawCircle(
                    brush = Brush.radialGradient(colors = listOf(Color(0x2EFFB703), Color.Transparent), center = Offset(px, py), radius = playerLightRadius * 0.85f),
                    radius = playerLightRadius * 0.85f,
                    center = Offset(px, py)
                )
            }
            activeFires.forEach { fire ->
                val fx = camX + fire.x * tileSize
                val fy = camY + fire.y * tileSize
                drawCircle(
                    brush = Brush.radialGradient(colors = listOf(Color(0x36FF9F1C), Color.Transparent), center = Offset(fx, fy), radius = fireRadius * 0.8f),
                    radius = fireRadius * 0.8f,
                    center = Offset(fx, fy)
                )
            }
            wallTorches.forEach { torch ->
                val tx = camX + (torch.gx + 0.5f) * tileSize
                val ty = camY + (torch.gy + 0.5f) * tileSize
                drawCircle(
                    brush = Brush.radialGradient(colors = listOf(Color(0x33FFD166), Color.Transparent), center = Offset(tx, ty), radius = 190f),
                    radius = 190f,
                    center = Offset(tx, ty)
                )
            }

            if (!snapshot.isInLightSource) {
                drawCircle(color = Color(0xFFFF0054), radius = 3.5f, center = Offset(px - 60f, py - 40f))
                drawCircle(color = Color(0xFFFF0054), radius = 3.5f, center = Offset(px - 50f, py - 40f))
                drawCircle(color = Color(0xFFFF0054), radius = 3.5f, center = Offset(px + 65f, py + 35f))
                drawCircle(color = Color(0xFFFF0054), radius = 3.5f, center = Offset(px + 75f, py + 35f))
            }
        }
    }
}

private fun DrawScope.drawBiomeAtmosphere(
    biome: SurvivalBiome,
    frameVersion: Long,
    canvasW: Float,
    canvasH: Float
) {
    when (biome) {
        SurvivalBiome.ARCTIC_TUNDRA -> {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x3390E0EF)),
                    center = Offset(canvasW * 0.5f, canvasH * 0.5f),
                    radius = canvasW * 0.72f
                ),
                size = Size(canvasW, canvasH)
            )
            // Gently falling snowflakes
            for (i in 0 until 12) {
                val fx = ((i * 197 + frameVersion * 2) % canvasW.toInt().coerceAtLeast(10)).toFloat()
                val fy = ((i * 131 + frameVersion * 4) % canvasH.toInt().coerceAtLeast(10)).toFloat()
                drawCircle(color = Color(0x88FFFFFF), radius = 2.5f + (i % 3), center = Offset(fx, fy))
            }
        }
        SurvivalBiome.VOLCANIC_CALDERA -> {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x38FF4D00)),
                    center = Offset(canvasW * 0.5f, canvasH * 0.5f),
                    radius = canvasW * 0.72f
                ),
                size = Size(canvasW, canvasH)
            )
            // Rising magma embers
            for (i in 0 until 10) {
                val ex = ((i * 211 + frameVersion * 1) % canvasW.toInt().coerceAtLeast(10)).toFloat()
                val ey = (canvasH - ((i * 97 + frameVersion * 5) % canvasH.toInt().coerceAtLeast(10))).toFloat()
                drawCircle(color = Color(0xAAFF9F1C), radius = 2.5f + (i % 2), center = Offset(ex, ey))
            }
        }
        SurvivalBiome.TROPICAL_SWAMP -> {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x2800F5D4)),
                    center = Offset(canvasW * 0.5f, canvasH * 0.5f),
                    radius = canvasW * 0.72f
                ),
                size = Size(canvasW, canvasH)
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawCampfireCompass(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    canvasW: Float,
    canvasH: Float
) {
    val nearestFire = snapshot.worldObjects
        .filter { it.kind == WorldObjectKind.CAMPFIRE && it.fuelTimeSec > 0f }
        .minByOrNull { (it.x - snapshot.playerX) * (it.x - snapshot.playerX) + (it.y - snapshot.playerY) * (it.y - snapshot.playerY) }
        ?: return

    val fx = camX + nearestFire.x * tileSize
    val fy = camY + nearestFire.y * tileSize
    if (fx in 40f..(canvasW - 40f) && fy in 40f..(canvasH - 40f)) return

    val angle = atan2(fy - canvasH * 0.5f, fx - canvasW * 0.5f)
    val mx = canvasW * 0.5f + cos(angle) * (canvasW * 0.42f)
    val my = canvasH * 0.5f + sin(angle) * (canvasH * 0.36f)

    drawCircle(color = Color(0xCCFF9F1C), radius = 14f, center = Offset(mx, my))
    drawCircle(color = Color(0xFFFFD166), radius = 7f, center = Offset(mx, my))
}

private fun DrawScope.drawSanityNightmareVignette(sanity: Float, canvasW: Float, canvasH: Float) {
    val intensity = ((40f - sanity) / 40f).coerceIn(0f, 1f)
    val vignetteAlpha = (intensity * 0.45f).coerceIn(0f, 0.45f)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color(0x003A0CA3), Color(0x99240046).copy(alpha = vignetteAlpha)),
            center = Offset(canvasW * 0.5f, canvasH * 0.5f),
            radius = canvasW * 0.65f
        ),
        topLeft = Offset.Zero,
        size = Size(canvasW, canvasH)
    )
}

private fun DrawScope.drawFloatingTexts(
    snapshot: SurvivalSnapshot,
    camX: Float,
    camY: Float,
    tileSize: Float,
    textPaint: Paint
) {
    snapshot.floatingTexts.forEach { ft ->
        val fx = camX + ft.x * tileSize
        val fy = camY + ft.y * tileSize
        textPaint.color = ft.colorHex.toInt()
        textPaint.textSize = 26f
        drawContext.canvas.nativeCanvas.drawText(ft.text, fx, fy, textPaint)
    }
}
