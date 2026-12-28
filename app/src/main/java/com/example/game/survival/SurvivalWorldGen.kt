package com.example.game.survival

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates a real-world geography inspired continent (96x64 tiles by default):
 * - Ocean perimeter + golden sand beaches (island continent)
 * - Northern Arctic Tundra & Glacial Lakes (high latitude)
 * - Western Alpine Mountain Peaks (tectonic ridge rich in stone, iron, gold)
 * - Central Temperate Forest & fertile meadows (spawn heartland)
 * - Sinuous River Basin flowing from western alpine snowmelt east to the ocean delta
 * - Eastern Tropical Rainforest & Swamp Marsh
 * - Southern/Southwestern Equatorial Desert & Oasis
 * - Southeastern Ring-of-Fire Volcanic Caldera (obsidian & Magma Lord altar)
 */
class SurvivalWorldMap(
    val width: Int,
    val height: Int,
    val seed: Int,
    val biomes: Array<SurvivalBiome>,
    val elevation: FloatArray,
    val landmarks: List<BossLandmark>,
    val explored: BooleanArray = BooleanArray(width * height)
) {
    var exploredCount: Int = 0
        private set

    fun biomeAt(gx: Int, gy: Int): SurvivalBiome {
        if (gx !in 0 until width || gy !in 0 until height) return SurvivalBiome.OCEAN
        return biomes[gy * width + gx]
    }

    fun elevationAt(gx: Int, gy: Int): Float {
        if (gx !in 0 until width || gy !in 0 until height) return 0f
        return elevation[gy * width + gx]
    }

    fun isExplored(gx: Int, gy: Int): Boolean {
        if (gx !in 0 until width || gy !in 0 until height) return false
        return explored[gy * width + gx]
    }

    fun revealAround(cx: Float, cy: Float, radiusTiles: Int = 7) {
        val r2 = radiusTiles * radiusTiles
        val minX = (cx.toInt() - radiusTiles).coerceAtLeast(0)
        val maxX = (cx.toInt() + radiusTiles).coerceAtMost(width - 1)
        val minY = (cy.toInt() - radiusTiles).coerceAtLeast(0)
        val maxY = (cy.toInt() + radiusTiles).coerceAtMost(height - 1)

        for (gy in minY..maxY) {
            val dy = gy - cy.toInt()
            val rowOff = gy * width
            for (gx in minX..maxX) {
                val dx = gx - cx.toInt()
                if (dx * dx + dy * dy <= r2) {
                    val idx = rowOff + gx
                    if (!explored[idx]) {
                        explored[idx] = true
                        exploredCount++
                    }
                }
            }
        }
    }

    fun exploredPercent(): Int {
        if (biomes.isEmpty()) return 0
        return ((exploredCount * 100f) / biomes.size).toInt().coerceIn(0, 100)
    }

    fun clearExploration() {
        explored.fill(false)
        exploredCount = 0
    }
}

object SurvivalWorldGenerator {

    private fun fbmNoise(x: Float, y: Float, seed: Int): Float {
        val sx = x * 0.08f + seed * 0.13f
        val sy = y * 0.08f - seed * 0.09f
        val n1 = sin(sx * 1.4f + cos(sy * 1.1f)) * 0.5f
        val n2 = cos(sy * 2.3f - sin(sx * 1.9f)) * 0.3f
        val n3 = sin((sx + sy) * 3.7f) * 0.2f
        return (n1 + n2 + n3) * 0.5f + 0.5f // 0..1
    }

    fun generate(width: Int = 96, height: Int = 64, seed: Int = 2026): SurvivalWorldMap {
        val biomes = Array(width * height) { SurvivalBiome.TEMPERATE_FOREST }
        val elevation = FloatArray(width * height)

        val cx = width * 0.5f
        val cy = height * 0.5f
        val spawnX = width * 0.48f
        val spawnY = height * 0.46f

        for (gy in 0 until height) {
            val lat = gy.toFloat() / height.toFloat() // 0 = Arctic North, 1 = Hot South
            for (gx in 0 until width) {
                val lon = gx.toFloat() / width.toFloat() // 0 = West Alpine, 1 = East Ocean/Swamp

                // Continent mask (elliptical island with organic coastline noise)
                val nx = (gx - cx) / (width * 0.45f)
                val ny = (gy - cy) / (height * 0.44f)
                val radial = hypot(nx, ny)
                val coastNoise = (fbmNoise(gx.toFloat(), gy.toFloat(), seed) - 0.5f) * 0.36f
                val landHeight = 1.0f - radial + coastNoise

                // Alpine mountain ridge running down the western spine
                val ridgeDist = abs(lon - (0.23f + sin(lat * 4.5f) * 0.05f))
                val mountainBoost = ((0.14f - ridgeDist).coerceAtLeast(0f) / 0.14f) * 0.55f * (if (lat in 0.16f..0.72f) 1f else 0.45f)

                val totalElev = (landHeight + mountainBoost).coerceIn(0f, 1.5f)
                elevation[gy * width + gx] = totalElev

                // Winding real-world snowmelt river flowing from west ridge to eastern ocean
                val riverCenterY = height * 0.47f + sin(lon * 6.5f + seed * 0.01f) * 5.2f + cos(lon * 13f) * 1.4f
                val inRiver = lon in 0.24f..0.90f && abs(gy - riverCenterY) < 1.55f && totalElev > 0.22f

                // Keep central spawn clearing flat fertile Temperate Forest
                val distToSpawn = hypot(gx - spawnX, gy - spawnY)

                val biome = when {
                    totalElev < 0.16f -> SurvivalBiome.OCEAN
                    totalElev < 0.23f -> SurvivalBiome.BEACH
                    distToSpawn < 8.5f -> SurvivalBiome.TEMPERATE_FOREST
                    inRiver -> SurvivalBiome.RIVER_BASIN
                    // Southeastern tectonic Volcanic Ring of Fire Caldera
                    lon > 0.66f && lat > 0.60f && totalElev > 0.24f -> SurvivalBiome.VOLCANIC_CALDERA
                    // Far North Arctic Tundra
                    lat < 0.24f + (fbmNoise(gx.toFloat() * 0.6f, 3f, seed) - 0.5f) * 0.1f -> SurvivalBiome.ARCTIC_TUNDRA
                    // Western Alpine Peaks
                    mountainBoost > 0.23f && totalElev > 0.62f -> SurvivalBiome.ALPINE_PEAKS
                    // Eastern Coastal Tropical Swamp
                    lon > 0.60f && lat in 0.24f..0.64f -> SurvivalBiome.TROPICAL_SWAMP
                    // Southern Equatorial Desert
                    lat > 0.63f + (fbmNoise(gx.toFloat() * 0.5f, 11f, seed) - 0.5f) * 0.12f -> SurvivalBiome.EQUATORIAL_DESERT
                    else -> SurvivalBiome.TEMPERATE_FOREST
                }

                biomes[gy * width + gx] = biome
            }
        }

        // Carve a charming oasis waterhole inside the Desert for realism
        val oasisX = (width * 0.38f).toInt()
        val oasisY = (height * 0.74f).toInt()
        for (dy in -2..2) {
            for (dx in -3..3) {
                if (dx * dx * 0.5f + dy * dy <= 4.2f) {
                    val ox = oasisX + dx
                    val oy = oasisY + dy
                    if (ox in 2 until width - 2 && oy in 2 until height - 2) {
                        biomes[oy * width + ox] = SurvivalBiome.RIVER_BASIN
                    }
                }
            }
        }

        // Place 5 iconic Biome Boss Landmarks (discoverable on the World Atlas!)
        val landmarks = listOf(
            BossLandmark(
                id = "altar_forest",
                name = "翡翠古树祭坛",
                bossKind = CreatureKind.TREEGUARD_BOSS,
                biome = SurvivalBiome.TEMPERATE_FOREST,
                gx = (width * 0.28f).toInt(),
                gy = (height * 0.30f).toInt()
            ),
            BossLandmark(
                id = "altar_tundra",
                name = "霜角极地冰殿",
                bossKind = CreatureKind.DEERCLOPS_BOSS,
                biome = SurvivalBiome.ARCTIC_TUNDRA,
                gx = (width * 0.50f).toInt(),
                gy = (height * 0.16f).toInt()
            ),
            BossLandmark(
                id = "altar_desert",
                name = "沙暴黄金金字塔",
                bossKind = CreatureKind.SAND_TITAN_BOSS,
                biome = SurvivalBiome.EQUATORIAL_DESERT,
                gx = (width * 0.44f).toInt(),
                gy = (height * 0.78f).toInt()
            ),
            BossLandmark(
                id = "altar_swamp",
                name = "幽毒沉没神庙",
                bossKind = CreatureKind.SWAMP_HYDRA_BOSS,
                biome = SurvivalBiome.TROPICAL_SWAMP,
                gx = (width * 0.74f).toInt(),
                gy = (height * 0.44f).toInt()
            ),
            BossLandmark(
                id = "altar_volcano",
                name = "黑曜熔火王座",
                bossKind = CreatureKind.MAGMA_LORD_BOSS,
                biome = SurvivalBiome.VOLCANIC_CALDERA,
                gx = (width * 0.76f).toInt(),
                gy = (height * 0.75f).toInt()
            )
        )

        return SurvivalWorldMap(
            width = width,
            height = height,
            seed = seed,
            biomes = biomes,
            elevation = elevation,
            landmarks = landmarks
        )
    }

    fun pickResourceForBiome(biome: SurvivalBiome, rng: Random): WorldObjectKind? {
        val roll = rng.nextFloat()
        return when (biome) {
            SurvivalBiome.OCEAN, SurvivalBiome.RIVER_BASIN -> null
            SurvivalBiome.BEACH -> when {
                roll < 0.35f -> WorldObjectKind.PALM_TREE
                roll < 0.58f -> WorldObjectKind.GRASS_TUFT
                roll < 0.72f -> WorldObjectKind.SAPLING
                else -> WorldObjectKind.BOULDER
            }
            SurvivalBiome.TEMPERATE_FOREST -> when {
                roll < 0.28f -> WorldObjectKind.TREE_PINE
                roll < 0.42f -> WorldObjectKind.BERRY_BUSH
                roll < 0.54f -> WorldObjectKind.WILD_CARROT_PATCH
                roll < 0.66f -> WorldObjectKind.SAPLING
                roll < 0.78f -> WorldObjectKind.GRASS_TUFT
                roll < 0.88f -> WorldObjectKind.FLOWER
                else -> WorldObjectKind.BOULDER
            }
            SurvivalBiome.ALPINE_PEAKS -> when {
                roll < 0.44f -> WorldObjectKind.BOULDER
                roll < 0.76f -> WorldObjectKind.IRON_ORE_NODE
                else -> WorldObjectKind.GLACIAL_SPRUCE
            }
            SurvivalBiome.ARCTIC_TUNDRA -> when {
                roll < 0.38f -> WorldObjectKind.GLACIAL_SPRUCE
                roll < 0.70f -> WorldObjectKind.ICE_CRYSTAL_NODE
                roll < 0.86f -> WorldObjectKind.BOULDER
                else -> WorldObjectKind.IRON_ORE_NODE
            }
            SurvivalBiome.EQUATORIAL_DESERT -> when {
                roll < 0.42f -> WorldObjectKind.CACTUS
                roll < 0.66f -> WorldObjectKind.BOULDER
                roll < 0.82f -> WorldObjectKind.PALM_TREE
                else -> WorldObjectKind.GRASS_TUFT
            }
            SurvivalBiome.TROPICAL_SWAMP -> when {
                roll < 0.40f -> WorldObjectKind.GLOW_MUSHROOM
                roll < 0.68f -> WorldObjectKind.TREE_PINE
                roll < 0.84f -> WorldObjectKind.GRASS_TUFT
                else -> WorldObjectKind.BERRY_BUSH
            }
            SurvivalBiome.VOLCANIC_CALDERA -> when {
                roll < 0.52f -> WorldObjectKind.OBSIDIAN_NODE
                roll < 0.82f -> WorldObjectKind.IRON_ORE_NODE
                else -> WorldObjectKind.BOULDER
            }
        }
    }

    fun pickCreatureForBiome(biome: SurvivalBiome, rng: Random): CreatureKind? {
        return when (biome) {
            SurvivalBiome.TEMPERATE_FOREST, SurvivalBiome.BEACH -> CreatureKind.RABBIT
            SurvivalBiome.ALPINE_PEAKS -> if (rng.nextFloat() < 0.6f) CreatureKind.FROST_WOLF else CreatureKind.RABBIT
            SurvivalBiome.ARCTIC_TUNDRA -> CreatureKind.FROST_WOLF
            SurvivalBiome.EQUATORIAL_DESERT -> CreatureKind.DESERT_SCORPION
            SurvivalBiome.TROPICAL_SWAMP -> CreatureKind.SWAMP_SLIME
            SurvivalBiome.VOLCANIC_CALDERA -> CreatureKind.LAVA_IMP
            else -> null
        }
    }
}
