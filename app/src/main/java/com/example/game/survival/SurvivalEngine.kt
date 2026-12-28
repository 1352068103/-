package com.example.game.survival

import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.TowerType
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class SurvivalEngine(
    val mapWidthTiles: Int = 96,
    val mapHeightTiles: Int = 64,
    private val onSfx: (String) -> Unit = {}
) {
    var worldSeed: Int = 2026
        private set
    var worldMap: SurvivalWorldMap = SurvivalWorldGenerator.generate(mapWidthTiles, mapHeightTiles, worldSeed)
        private set

    var isGameOver: Boolean = false
        private set
    var gameOverReason: String = ""
        private set
    var daysSurvived: Int = 1
        private set
    var timeInDaySec: Float = 0f
        private set
    val dayTotalDurationSec: Float = 80f // 40s Day, 18s Dusk, 22s Night

    // 3 Vital Survival Gauges
    var health: Float = 100f
        private set
    var maxHealth: Float = 100f
        private set
    var hunger: Float = 100f
        private set
    var maxHunger: Float = 100f
        private set
    var sanity: Float = 100f
        private set
    var maxSanity: Float = 100f
        private set

    // Player position & motion (starts in fertile Central Temperate Forest)
    var playerX: Float = mapWidthTiles * 0.48f
        private set
    var playerY: Float = mapHeightTiles * 0.46f
        private set
    var playerFacingAngle: Float = 0f
        private set
    var isPlayerMoving: Boolean = false
        private set
    var attackSwingTimer: Float = 0f
        private set
    var chopMineTimer: Float = 0f
        private set
    var playerHitFlash: Float = 0f
        private set

    // Joystick movement input (normalized)
    private var moveInputX: Float = 0f
    private var moveInputY: Float = 0f

    // Equipment & light
    var equippedWeapon: SurvivalItemType? = null
        private set
    var equippedTowerWeapon: TowerType? = null
        private set
    var equippedArmor: SurvivalItemType? = null
        private set
    var equippedHead: SurvivalItemType? = null
        private set
    var equippedLight: SurvivalItemType? = null
        private set
    var torchFuelSec: Float = 0f
        private set
    val equippedMitama = mutableListOf<MitamaSoul>()
    val forgedMitamaBag = mutableListOf<MitamaSoul>()
    private var gearStats: SurvivalGearStats = SurvivalGearStats()
    private var playerHitCounter: Int = 0
    private var sunfireTimer: Float = 0f

    // Darkness & Charlie Warning
    var isInLightSource: Boolean = true
        private set
    var darknessDangerTimer: Float = 0f
        private set
    var charlieAttacking: Boolean = false
        private set

    // Inventory & Roguelike Boons
    val inventory = mutableListOf<ItemStack>()
    val activeBoons = mutableSetOf<String>()
    var pendingBoonChoices: List<RoguelikeBoon> = emptyList()

    // World Collections
    val worldObjects = mutableListOf<WorldObject>()
    val deployedTowers = mutableListOf<SurvivalTower>()
    val creatures = mutableListOf<SurvivalCreature>()
    val groundDrops = mutableListOf<GroundDrop>()
    val floatingTexts = mutableListOf<FloatingCombatText>()
    val turretProjectiles = mutableListOf<SurvivalProjectile>()
    val lightningBeams = mutableListOf<SurvivalLightningBeam>()
    val ringEffects = mutableListOf<SurvivalRingEffect>()

    // Statistics & Timers
    var totalTreesChopped: Int = 0
        private set
    var totalMonstersSlain: Int = 0
        private set
    var totalBossesSlain: Int = 0
        private set
    var houndWaveTimer: Float = 75f
    var houndWarningAlert: Boolean = false
    var houndWarningTimer: Float = 0f
    var bossWarningAlert: Boolean = false
        private set
    var bossWarningTimer: Float = 0f
        private set
    private var lastDeerclopsSpawnDay: Int = 0
    private var lastBiomeSeen: SurvivalBiome = SurvivalBiome.TEMPERATE_FOREST

    // Action feedback toast inside survival mode
    private var statusBannerText: String? = null
    private var statusBannerTimer: Float = 0f

    // Terraria + Minecraft Housing & Block Building System
    var buildModeEnabled: Boolean = false
        private set
    var selectedHousePiece: HousePieceType = HousePieceType.WOOD_WALL
        private set
    val houseWalls = mutableMapOf<Pair<Int, Int>, HouseTile>()
    val houseBackwalls = mutableSetOf<Pair<Int, Int>>()
    var validHouses: List<TerrariaHouse> = emptyList()
        private set
    private var enclosedRegions: List<TerrariaHouse> = emptyList()
    val npcs = mutableListOf<TerrariaNpc>()
    var housingCheckMessage: String? = null
        private set

    private var idSequence = 1L
    private var frameVersion = 1L
    private fun nextId() = idSequence++

    val currentPhase: DayPhase
        get() = when {
            timeInDaySec < 40f -> DayPhase.DAY
            timeInDaySec < 58f -> DayPhase.DUSK
            else -> DayPhase.NIGHT
        }

    init {
        resetGame()
    }

    fun resetGame(newSeed: Int = worldSeed) {
        worldSeed = newSeed
        worldMap = SurvivalWorldGenerator.generate(mapWidthTiles, mapHeightTiles, worldSeed)
        isGameOver = false
        gameOverReason = ""
        daysSurvived = 1
        timeInDaySec = 5f
        health = 100f
        maxHealth = 100f
        hunger = 100f
        maxHunger = 100f
        sanity = 100f
        maxSanity = 100f
        playerX = mapWidthTiles * 0.48f
        playerY = mapHeightTiles * 0.46f
        playerFacingAngle = 0f
        isPlayerMoving = false
        moveInputX = 0f
        moveInputY = 0f
        attackSwingTimer = 0f
        chopMineTimer = 0f
        playerHitFlash = 0f
        equippedWeapon = null
        equippedTowerWeapon = null
        equippedArmor = null
        equippedHead = null
        equippedLight = null
        torchFuelSec = 0f
        equippedMitama.clear()
        forgedMitamaBag.clear()
        recomputeGearStats()
        playerHitCounter = 0
        sunfireTimer = 0f
        isInLightSource = true
        darknessDangerTimer = 0f
        charlieAttacking = false
        totalTreesChopped = 0
        totalMonstersSlain = 0
        totalBossesSlain = 0
        houndWaveTimer = 75f
        houndWarningAlert = false
        houndWarningTimer = 0f
        bossWarningAlert = false
        bossWarningTimer = 0f
        lastDeerclopsSpawnDay = 0
        lastBiomeSeen = worldMap.biomeAt(playerX.toInt(), playerY.toInt())
        statusBannerText = "🌍 已登陆${lastBiomeSeen.displayName}！右上角小地图可查看全大陆地理与5大首领祭坛"
        statusBannerTimer = 5.0f
        activeBoons.clear()
        pendingBoonChoices = emptyList()
        buildModeEnabled = false
        selectedHousePiece = HousePieceType.WOOD_WALL
        houseWalls.clear()
        houseBackwalls.clear()
        validHouses = emptyList()
        enclosedRegions = emptyList()
        npcs.clear()
        housingCheckMessage = null

        inventory.clear()
        // Starter kit ready for immediate Terraria house building & survival exploration
        addItemToInventory(SurvivalItemType.LOGS, 14)
        addItemToInventory(SurvivalItemType.ROCKS, 8)
        addItemToInventory(SurvivalItemType.TWIGS, 4)
        addItemToInventory(SurvivalItemType.CUT_GRASS, 4)
        addItemToInventory(SurvivalItemType.FLINT, 4)
        addItemToInventory(SurvivalItemType.RAW_CARROT, 3)

        generateWorldEntities()
        worldMap.revealAround(playerX, playerY, 14)
        frameVersion++
    }

    private fun generateWorldEntities() {
        worldObjects.clear()
        deployedTowers.clear()
        creatures.clear()
        groundDrops.clear()
        floatingTexts.clear()
        turretProjectiles.clear()
        lightningBeams.clear()
        ringEffects.clear()

        // Starter campfire beside player spawn
        worldObjects.add(
            WorldObject(
                id = nextId(),
                kind = WorldObjectKind.CAMPFIRE,
                x = playerX + 1.8f,
                y = playerY + 1.0f,
                fuelTimeSec = 105f
            )
        )

        // Seed dense biome-authentic resources around the 96x64 continent
        val rng = Random(worldSeed + 77)
        val targetResources = ((mapWidthTiles * mapHeightTiles) / 24).coerceIn(80, 280)
        var placed = 0
        var attempts = 0
        while (placed < targetResources && attempts < targetResources * 5) {
            attempts++
            val ox = rng.nextFloat() * (mapWidthTiles - 6f) + 3f
            val oy = rng.nextFloat() * (mapHeightTiles - 6f) + 3f
            if (hypot(ox - playerX, oy - playerY) < 2.6f) continue

            val biome = worldMap.biomeAt(ox.toInt(), oy.toInt())
            val kind = SurvivalWorldGenerator.pickResourceForBiome(biome, rng) ?: continue
            // Keep reasonable spacing from boss altars
            if (worldMap.landmarks.any { hypot(ox - (it.gx + 0.5f), oy - (it.gy + 0.5f)) < 2.5f }) continue

            worldObjects.add(WorldObject(id = nextId(), kind = kind, x = ox, y = oy))
            placed++
        }

        // Guaranteed nearby starter resource ring around spawn for fast onboarding
        val starterRing = listOf(
            WorldObjectKind.TREE_PINE to (-2.6f to -1.5f),
            WorldObjectKind.TREE_PINE to (3.1f to -1.8f),
            WorldObjectKind.BOULDER to (-3.0f to 1.8f),
            WorldObjectKind.BERRY_BUSH to (2.4f to 2.5f),
            WorldObjectKind.WILD_CARROT_PATCH to (-1.6f to 2.7f),
            WorldObjectKind.IRON_ORE_NODE to (-4.4f to -0.2f),
            WorldObjectKind.FLOWER to (1.1f to -2.4f)
        )
        starterRing.forEach { (kind, off) ->
            worldObjects.add(
                WorldObject(
                    id = nextId(),
                    kind = kind,
                    x = (playerX + off.first).coerceIn(2f, mapWidthTiles - 2f),
                    y = (playerY + off.second).coerceIn(2f, mapHeightTiles - 2f)
                )
            )
        }

        // Place 5 Biome Boss Altars + their patrolling World Bosses!
        worldMap.landmarks.forEach { landmark ->
            val ax = landmark.gx + 0.5f
            val ay = landmark.gy + 0.5f
            worldObjects.add(
                WorldObject(id = nextId(), kind = WorldObjectKind.BOSS_ALTAR, x = ax, y = ay)
            )
            creatures.add(
                SurvivalCreature(
                    id = nextId(),
                    kind = landmark.bossKind,
                    x = ax + 1.2f,
                    y = ay + 0.8f,
                    homeX = ax,
                    homeY = ay
                )
            )
        }

        // Spawn biome-specific wildlife and monsters across the continent
        val targetCreatures = ((mapWidthTiles * mapHeightTiles) / 170).coerceIn(14, 38)
        var cPlaced = 0
        var cAttempts = 0
        while (cPlaced < targetCreatures && cAttempts < targetCreatures * 6) {
            cAttempts++
            val cx = rng.nextFloat() * (mapWidthTiles - 8f) + 4f
            val cy = rng.nextFloat() * (mapHeightTiles - 8f) + 4f
            if (hypot(cx - playerX, cy - playerY) < 6.0f) continue
            val biome = worldMap.biomeAt(cx.toInt(), cy.toInt())
            val kind = SurvivalWorldGenerator.pickCreatureForBiome(biome, rng) ?: continue
            creatures.add(SurvivalCreature(id = nextId(), kind = kind, x = cx, y = cy, homeX = cx, homeY = cy))
            cPlaced++
        }
    }

    fun setMoveInput(dirX: Float, dirY: Float) {
        val len = hypot(dirX, dirY)
        if (len < 0.05f) {
            moveInputX = 0f
            moveInputY = 0f
            isPlayerMoving = false
        } else {
            moveInputX = (dirX / len).coerceIn(-1f, 1f)
            moveInputY = (dirY / len).coerceIn(-1f, 1f)
            isPlayerMoving = true
        }
    }

    fun update(dt: Float) {
        if (isGameOver) return
        if (pendingBoonChoices.isNotEmpty()) return

        val clampedDt = dt.coerceIn(0f, 0.1f)
        if (clampedDt <= 0f) return

        if (moveInputX != 0f || moveInputY != 0f) {
            movePlayer(moveInputX, moveInputY, clampedDt)
        } else {
            isPlayerMoving = false
        }

        timeInDaySec += clampedDt

        if (timeInDaySec >= dayTotalDurationSec) {
            timeInDaySec -= dayTotalDurationSec
            daysSurvived++
            triggerDaybreak()
        }

        updateVitals(clampedDt)
        updateTorchAndLight(clampedDt)
        updateDarknessCharlie(clampedDt)
        updateWorldObjects(clampedDt)
        updateCreatures(clampedDt)
        updateTurrets(clampedDt)
        updateDeployedTowers(clampedDt)
        updateSunfireAura(clampedDt)
        updateNpcs(clampedDt)
        updateGroundDrops(clampedDt)
        updateCombatTimers(clampedDt)
        updateHoundWaves(clampedDt)
        updateDeerclopsBoss(clampedDt)

        frameVersion++
    }

    private fun triggerDaybreak() {
        onSfx("daybreak")
        spawnFloatingText(playerX, playerY - 0.8f, "🌅 第${daysSurvived}天 破晓黎明！", 0xFFFFD166)
        showStatusBanner("🌅 第${daysSurvived}天破晓！选择一项荒野肉鸽赐福")
        val available = RoguelikeBoonCatalog.ALL_BOONS.filter { it.id !in activeBoons }.shuffled()
        pendingBoonChoices = available.take(3)
    }

    fun chooseBoon(boon: RoguelikeBoon) {
        activeBoons.add(boon.id)
        pendingBoonChoices = emptyList()
        onSfx("boon_pick")
        spawnFloatingText(playerX, playerY - 1f, "✨ 领悟赐福：${boon.name}", 0xFF80ED99)
        showStatusBanner("✨ 已获得赐福：${boon.name}")

        if (boon.id == "iron_stomach") {
            maxHunger = 140f
            hunger = (hunger + 40f).coerceAtMost(maxHunger)
        }
        frameVersion++
    }

    fun currentBiome(): SurvivalBiome = worldMap.biomeAt(playerX.toInt(), playerY.toInt())

    fun isPlayerIndoors(): Boolean {
        val pxTile = playerX.toInt() to playerY.toInt()
        return enclosedRegions.any { pxTile in it.interiorTiles }
    }

    private fun updateVitals(dt: Float) {
        val biome = currentBiome()
        val indoors = isPlayerIndoors()
        val pxTile = playerX.toInt() to playerY.toInt()
        val currentValidHouse = validHouses.firstOrNull { pxTile in it.interiorTiles }

        // Biome discovery toast
        if (biome != lastBiomeSeen) {
            lastBiomeSeen = biome
            showStatusBanner("${biome.emoji} 进入新地貌：${biome.displayName}（${biome.tempLabel}）")
            spawnFloatingText(playerX, playerY - 0.9f, "${biome.emoji} ${biome.displayName}", biome.accentHex)
        }

        // 1. Hunger Drain
        var hungerDrainMultiplier = if ("iron_stomach" in activeBoons) 0.65f else 1.0f
        if (indoors) hungerDrainMultiplier *= 0.75f
        if (biome == SurvivalBiome.ARCTIC_TUNDRA || biome == SurvivalBiome.EQUATORIAL_DESERT) {
            hungerDrainMultiplier *= 1.18f
        }
        hunger -= (0.95f * hungerDrainMultiplier) * dt

        if (hunger <= 0f) {
            hunger = 0f
            health -= 5.5f * dt
            if (Random.nextFloat() < 0.05f) {
                spawnFloatingText(playerX, playerY - 0.5f, "饥肠辘辘! -5", 0xFFFF4D4D)
            }
        }

        // Mild environmental hazard in Volcanic Caldera unless wearing armor
        if (biome == SurvivalBiome.VOLCANIC_CALDERA && !indoors && equippedArmor != SurvivalItemType.IRON_ARMOR) {
            health -= 1.2f * dt
        }

        // 2. Sanity Drain & Regrowth
        val phase = currentPhase
        var sanityDelta = 0f
        when (phase) {
            DayPhase.DAY -> sanityDelta += 0.25f
            DayPhase.DUSK -> sanityDelta -= if (indoors) 0.1f else 0.6f
            DayPhase.NIGHT -> sanityDelta -= when {
                currentValidHouse != null -> -2.2f
                isInLightSource -> 1.2f
                else -> 3.5f
            }
        }
        if (biome == SurvivalBiome.TROPICAL_SWAMP && !indoors) sanityDelta -= 0.45f
        if (equippedHead == SurvivalItemType.GARLAND) sanityDelta += 1.6f

        if (currentValidHouse != null) {
            sanityDelta += 3.0f
            if (currentValidHouse.residentNpc == TerrariaNpcKind.NURSE ||
                npcs.any { it.kind == TerrariaNpcKind.NURSE && hypot(it.x - playerX, it.y - playerY) < 3.5f }
            ) {
                health = (health + 8.0f * dt).coerceAtMost(maxHealth)
            }
        }

        val nearestCampfire = worldObjects.firstOrNull {
            it.kind == WorldObjectKind.CAMPFIRE && it.fuelTimeSec > 0f && hypot(it.x - playerX, it.y - playerY) < 3.8f
        }
        if (nearestCampfire != null) {
            sanityDelta += if ("haven_hearth" in activeBoons) 4.0f else 1.8f
            if ("haven_hearth" in activeBoons) {
                health = (health + 3.0f * dt).coerceAtMost(maxHealth)
            }
        }

        val nearbyHostiles = creatures.count {
            it.kind.isHostile &&
                !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) &&
                hypot(it.x - playerX, it.y - playerY) < 4.5f
        }
        sanityDelta -= nearbyHostiles * 1.5f

        sanity = (sanity + sanityDelta * dt).coerceIn(0f, maxSanity)

        if (sanity < 35f && creatures.none { it.kind == CreatureKind.SHADOW_CRAWLER } && Random.nextFloat() < 0.015f) {
            val angle = Random.nextFloat() * 6.28f
            val sx = (playerX + cos(angle) * 6.0f).coerceIn(1f, mapWidthTiles - 1f)
            val sy = (playerY + sin(angle) * 6.0f).coerceIn(1f, mapHeightTiles - 1f)
            creatures.add(SurvivalCreature(id = nextId(), kind = CreatureKind.SHADOW_CRAWLER, x = sx, y = sy))
            val msg = if ("shadow_pact" in activeBoons) "🌑 暗影友军前来护驾！" else "👀 暗影窥视者从虚空中钻出！"
            spawnFloatingText(playerX, playerY - 0.8f, msg, 0xFF9D4EDD)
        }

        if (health <= 0f) {
            health = 0f
            isGameOver = true
            gameOverReason = when {
                hunger <= 0f -> "你因极度饥饿在${biome.displayName}倒下了……"
                sanity <= 0f -> "你的理智被彻底吞噬，迷失于永夜暗影之中……"
                charlieAttacking -> "黑夜中的查理终究抓住了你……"
                else -> "你在${biome.displayName}搏斗中不幸身亡……"
            }
            onSfx("game_over")
        }
    }

    private fun updateTorchAndLight(dt: Float) {
        if (equippedLight == SurvivalItemType.TORCH) {
            torchFuelSec -= dt
            if (torchFuelSec <= 0f) {
                torchFuelSec = 0f
                equippedLight = null
                consumeItem(SurvivalItemType.TORCH, 1)
                onSfx("torch_out")
                spawnFloatingText(playerX, playerY - 0.5f, "火把燃尽熄灭！", 0xFFFF9F1C)
                showStatusBanner("🔥 火把已燃尽！请靠近营火或合成新火把")
            }
        }

        if (currentPhase != DayPhase.NIGHT) {
            isInLightSource = true
        } else {
            val hasTorch = (equippedLight == SurvivalItemType.TORCH && torchFuelSec > 0f)
            val hasEmberSoul = ("ember_soul" in activeBoons)
            val nearCampfire = worldObjects.any {
                it.kind == WorldObjectKind.CAMPFIRE && it.fuelTimeSec > 0f &&
                    hypot(it.x - playerX, it.y - playerY) < (if ("haven_hearth" in activeBoons) 5.5f else 4.2f)
            }
            val nearWallTorch = houseWalls.values.any {
                it.piece == HousePieceType.WALL_TORCH && hypot(it.gx + 0.5f - playerX, it.gy + 0.5f - playerY) < 4.2f
            }
            val inSafeHouse = isPlayerIndoors() && validHouses.any { (playerX.toInt() to playerY.toInt()) in it.interiorTiles }
            isInLightSource = hasTorch || hasEmberSoul || nearCampfire || nearWallTorch || inSafeHouse
        }
    }

    private fun updateDarknessCharlie(dt: Float) {
        if (currentPhase != DayPhase.NIGHT) {
            darknessDangerTimer = 0f
            charlieAttacking = false
            return
        }

        if (!isInLightSource) {
            darknessDangerTimer += dt
            val charlieGracePeriod = if ("ember_soul" in activeBoons) 5.6f else 2.6f
            if (darknessDangerTimer >= charlieGracePeriod) {
                charlieAttacking = true
                darknessDangerTimer = charlieGracePeriod - 1.6f
                val dmg = 42f
                health -= dmg
                playerHitFlash = 0.35f
                onSfx("charlie_hit")
                spawnFloatingText(playerX, playerY - 0.6f, "查理爪击！ -${dmg.toInt()}", 0xFFFF2A2A)
            }
        } else {
            darknessDangerTimer = 0f
            charlieAttacking = false
        }
    }

    private fun updateWorldObjects(dt: Float) {
        val it = worldObjects.iterator()
        while (it.hasNext()) {
            val obj = it.next()
            when (obj.kind) {
                WorldObjectKind.CAMPFIRE -> {
                    if (obj.fuelTimeSec > 0f) {
                        obj.fuelTimeSec = (obj.fuelTimeSec - dt).coerceAtLeast(0f)
                    }
                }
                WorldObjectKind.TOOTH_TRAP -> {
                    if (obj.attackCooldown > 0f) {
                        obj.attackCooldown = (obj.attackCooldown - dt).coerceAtLeast(0f)
                    } else {
                        val victim = creatures.firstOrNull { creature ->
                            creature.kind.isHostile &&
                                !(creature.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) &&
                                hypot(creature.x - obj.x, creature.y - obj.y) < 0.78f
                        }
                        if (victim != null) {
                            val trapDamage = 120f
                            victim.hp -= trapDamage
                            victim.hitFlashTimer = 0.3f
                            victim.stunTimer = maxOf(victim.stunTimer, 0.55f)
                            obj.attackCooldown = 1.6f
                            obj.hp -= 25f
                            onSfx("player_attack")
                            spawnFloatingText(victim.x, victim.y - 0.45f, "🪤 陷阱重创 -${trapDamage.toInt()}", 0xFFFF9F1C)
                            if (obj.hp <= 0f) {
                                it.remove()
                                spawnFloatingText(obj.x, obj.y - 0.3f, "犬牙陷阱损毁", 0xFFADB5BD)
                            }
                        }
                    }
                }
                else -> {
                    if (obj.regrowTimer > 0f) {
                        obj.regrowTimer -= dt
                        if (obj.regrowTimer <= 0f) {
                            obj.regrowTimer = 0f
                            obj.hp = obj.kind.maxHp
                        }
                    }
                }
            }
        }
    }

    private fun updateCreatures(dt: Float) {
        val it = creatures.iterator()
        while (it.hasNext()) {
            val creature = it.next()

            if (creature.burnTimer > 0f) {
                creature.burnTimer = (creature.burnTimer - dt).coerceAtLeast(0f)
                creature.hp -= creature.burnDps * dt
            }

            if (creature.hp <= 0f) {
                resolveCreatureDeath(creature)
                it.remove()
                continue
            }

            if (creature.hitFlashTimer > 0f) creature.hitFlashTimer = (creature.hitFlashTimer - dt).coerceAtLeast(0f)
            if (creature.attackTimer > 0f) creature.attackTimer = (creature.attackTimer - dt).coerceAtLeast(0f)
            if (creature.stunTimer > 0f) {
                creature.stunTimer = (creature.stunTimer - dt).coerceAtLeast(0f)
                continue
            }

            val distToPlayer = hypot(playerX - creature.x, playerY - creature.y)

            when (creature.kind) {
                CreatureKind.RABBIT -> {
                    if (distToPlayer < 3.0f) {
                        val angle = atan2(creature.y - playerY, creature.x - playerX)
                        creature.x = (creature.x + cos(angle) * creature.kind.moveSpeed * dt).coerceIn(2f, mapWidthTiles - 2f)
                        creature.y = (creature.y + sin(angle) * creature.kind.moveSpeed * dt).coerceIn(2f, mapHeightTiles - 2f)
                    }
                }
                CreatureKind.SHADOW_CRAWLER -> {
                    val shadowAlliance = ("shadow_pact" in activeBoons)
                    if (shadowAlliance) {
                        val targetHostile = creatures
                            .filter { it.kind.isHostile && it.kind != CreatureKind.SHADOW_CRAWLER }
                            .minByOrNull { hypot(it.x - creature.x, it.y - creature.y) }
                        if (targetHostile != null && hypot(targetHostile.x - creature.x, targetHostile.y - creature.y) < 12f) {
                            val angle = atan2(targetHostile.y - creature.y, targetHostile.x - creature.x)
                            creature.x = (creature.x + cos(angle) * creature.kind.moveSpeed * dt).coerceIn(1f, mapWidthTiles - 1f)
                            creature.y = (creature.y + sin(angle) * creature.kind.moveSpeed * dt).coerceIn(1f, mapHeightTiles - 1f)
                            if (hypot(targetHostile.x - creature.x, targetHostile.y - creature.y) < 0.9f && creature.attackTimer <= 0f) {
                                targetHostile.hp -= creature.kind.attackDmg
                                targetHostile.hitFlashTimer = 0.2f
                                creature.attackTimer = creature.kind.attackCooldown
                                spawnFloatingText(targetHostile.x, targetHostile.y - 0.35f, "🌑暗影爪 -${creature.kind.attackDmg.toInt()}", 0xFFC77DFF)
                            }
                        } else if (distToPlayer > 2.2f) {
                            val angle = atan2(playerY - creature.y, playerX - creature.x)
                            creature.x = (creature.x + cos(angle) * creature.kind.moveSpeed * 0.8f * dt).coerceIn(1f, mapWidthTiles - 1f)
                            creature.y = (creature.y + sin(angle) * creature.kind.moveSpeed * 0.8f * dt).coerceIn(1f, mapHeightTiles - 1f)
                        }
                    } else if (distToPlayer > 0.8f && distToPlayer < 16f) {
                        val angle = atan2(playerY - creature.y, playerX - creature.x)
                        creature.x = (creature.x + cos(angle) * creature.kind.moveSpeed * dt).coerceIn(1f, mapWidthTiles - 1f)
                        creature.y = (creature.y + sin(angle) * creature.kind.moveSpeed * dt).coerceIn(1f, mapHeightTiles - 1f)
                    } else if (distToPlayer <= 0.8f && creature.attackTimer <= 0f) {
                        health -= creature.kind.attackDmg
                        sanity = (sanity - 8f).coerceAtLeast(0f)
                        playerHitFlash = 0.3f
                        creature.attackTimer = creature.kind.attackCooldown
                        onSfx("shadow_hit")
                        spawnFloatingText(playerX, playerY - 0.4f, "暗影噬心 -${creature.kind.attackDmg.toInt()}", 0xFF9D4EDD)
                    }
                }
                else -> {
                    // Aggro range so faraway Biome Bosses patrol their landmarks until approached
                    val aggroRange = when {
                        creature.kind == CreatureKind.HOUND -> 14f
                        creature.kind.isBoss -> 10.5f
                        else -> 8.5f
                    }
                    if (distToPlayer > aggroRange) {
                        // Gently return toward home landmark if leashed away
                        val homeDist = hypot(creature.homeX - creature.x, creature.homeY - creature.y)
                        if (homeDist > 2.2f) {
                            val angle = atan2(creature.homeY - creature.y, creature.homeX - creature.x)
                            creature.x = (creature.x + cos(angle) * creature.kind.moveSpeed * 0.5f * dt).coerceIn(1f, mapWidthTiles - 1f)
                            creature.y = (creature.y + sin(angle) * creature.kind.moveSpeed * 0.5f * dt).coerceIn(1f, mapHeightTiles - 1f)
                        }
                        continue
                    }

                    if (distToPlayer > 0.85f) {
                        val angle = atan2(playerY - creature.y, playerX - creature.x)
                        val stepX = (creature.x + cos(angle) * creature.kind.moveSpeed * dt).coerceIn(1f, mapWidthTiles - 1f)
                        val stepY = (creature.y + sin(angle) * creature.kind.moveSpeed * dt).coerceIn(1f, mapHeightTiles - 1f)

                        val blockedFull = isCreatureBlockedAt(stepX, stepY)
                        if (!blockedFull) {
                            creature.x = stepX
                            creature.y = stepY
                        } else if (!isCreatureBlockedAt(stepX, creature.y)) {
                            creature.x = stepX
                        } else if (!isCreatureBlockedAt(creature.x, stepY)) {
                            creature.y = stepY
                        } else if (creature.attackTimer <= 0f) {
                            val wallTile = houseWalls[stepX.toInt() to stepY.toInt()]
                                ?: houseWalls[stepX.toInt() to creature.y.toInt()]
                                ?: houseWalls[creature.x.toInt() to stepY.toInt()]
                            if (wallTile != null && wallTile.piece.blocksMonsters) {
                                wallTile.hp -= creature.kind.attackDmg
                                creature.attackTimer = creature.kind.attackCooldown
                                onSfx("harvest")
                                spawnFloatingText(wallTile.gx + 0.5f, wallTile.gy + 0.3f, "🧱-${creature.kind.attackDmg.toInt()}", 0xFFFF9F1C)
                                if (wallTile.hp <= 0f) {
                                    houseWalls.remove(wallTile.gx to wallTile.gy)
                                    spawnFloatingText(wallTile.gx + 0.5f, wallTile.gy + 0.5f, "${wallTile.piece.displayName}被摧毁!", 0xFFFF3838)
                                    recomputeHouses()
                                }
                            }
                        }
                    } else if (creature.attackTimer <= 0f) {
                        var dmg = creature.kind.attackDmg
                        val armorRatio = equippedArmor?.defenseRatio ?: 0f
                        val totalMitigation = (1f - (1f - armorRatio) * (1f - gearStats.defenseBonus)).coerceIn(0f, 0.92f)
                        if (totalMitigation > 0f) {
                            dmg *= (1f - totalMitigation)
                        }
                        health -= dmg
                        playerHitFlash = 0.3f
                        creature.attackTimer = creature.kind.attackCooldown
                        onSfx("monster_bite")
                        spawnFloatingText(playerX, playerY - 0.4f, "-${dmg.toInt()}", 0xFFFF3838)

                        if ("bramble_thorns" in activeBoons) {
                            val reflectDmg = dmg * 2.0f
                            creature.hp -= reflectDmg
                            creature.hitFlashTimer = 0.25f
                            creature.stunTimer = maxOf(creature.stunTimer, 0.8f)
                            val pushAngle = atan2(creature.y - playerY, creature.x - playerX)
                            creature.x = (creature.x + cos(pushAngle) * 0.8f).coerceIn(1f, mapWidthTiles - 1f)
                            creature.y = (creature.y + sin(pushAngle) * 0.8f).coerceIn(1f, mapHeightTiles - 1f)
                            spawnFloatingText(creature.x, creature.y - 0.4f, "🌵反噬震晕 -${reflectDmg.toInt()}", 0xFF90E0EF)
                        }
                    }
                }
            }
        }
    }

    private fun updateTurrets(dt: Float) {
        val turrets = worldObjects.filter { it.kind == WorldObjectKind.SURVIVAL_TURRET }
        val isTesla = ("tesla_coil" in activeBoons)

        turrets.forEach { turret ->
            if (turret.attackCooldown > 0f) turret.attackCooldown -= dt
            if (turret.attackCooldown <= 0f) {
                val target = creatures
                    .filter { it.kind.isHostile && !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) }
                    .minByOrNull { hypot(it.x - turret.x, it.y - turret.y) }
                if (target != null && hypot(target.x - turret.x, target.y - turret.y) < 5.2f) {
                    turret.attackCooldown = if (isTesla) 0.54f else 0.9f
                    if (isTesla) {
                        fireTeslaChain(turret, target)
                    } else {
                        turretProjectiles.add(
                            SurvivalProjectile(
                                id = nextId(),
                                startX = turret.x,
                                startY = turret.y,
                                targetId = target.id,
                                damage = 24f,
                                isTesla = false
                            )
                        )
                    }
                }
            }
        }

        val pit = turretProjectiles.iterator()
        while (pit.hasNext()) {
            val proj = pit.next()
            val target = creatures.firstOrNull { it.id == proj.targetId }
            if (target == null) {
                pit.remove()
                continue
            }
            val angle = atan2(target.y - proj.currY, target.x - proj.currX)
            proj.currX += cos(angle) * proj.speed * dt
            proj.currY += sin(angle) * proj.speed * dt
            if (hypot(target.x - proj.currX, target.y - proj.currY) < 0.42f) {
                if (proj.splashRadius > 0f) {
                    ringEffects.add(
                        SurvivalRingEffect(
                            id = nextId(),
                            x = target.x,
                            y = target.y,
                            maxRadiusTiles = proj.splashRadius,
                            colorHex = proj.colorHex,
                            lifeSec = if (proj.isRocket) 0.42f else 0.30f,
                            maxLifeSec = if (proj.isRocket) 0.42f else 0.30f
                        )
                    )
                    val splashTargets = creatures.toList().filter {
                        SurvivalCombatBridge.isTargetable(it, activeBoons) &&
                            hypot(it.x - target.x, it.y - target.y) <= proj.splashRadius
                    }
                    splashTargets.forEach { st ->
                        val ratio = if (st.id == target.id) 1f else 0.72f
                        applyDirectDamage(
                            st,
                            proj.damage * ratio,
                            if (proj.isRocket && st.id == target.id) "🚀-${(proj.damage * ratio).toInt()}" else "-${(proj.damage * ratio).toInt()}",
                            proj.colorHex,
                            proj.isCrit && st.id == target.id
                        )
                        if (proj.isFlame) {
                            st.burnTimer = maxOf(st.burnTimer, 3.6f)
                            st.burnDps = maxOf(st.burnDps, 12f)
                        }
                        if (proj.isPoison) {
                            st.burnTimer = maxOf(st.burnTimer, 4.5f)
                            st.burnDps = maxOf(st.burnDps, 10f)
                        }
                        if (proj.isFrost || proj.isRocket) {
                            st.stunTimer = maxOf(st.stunTimer, if (proj.isRocket) 0.35f else 0.55f)
                        }
                    }
                } else {
                    applyDirectDamage(
                        target,
                        proj.damage,
                        if (proj.isCrit) "暴击-${proj.damage.toInt()}!" else "-${proj.damage.toInt()}",
                        if (proj.isCrit) 0xFFFFD166 else proj.colorHex,
                        proj.isCrit
                    )
                    if (proj.isFlame) {
                        target.burnTimer = maxOf(target.burnTimer, 3.2f)
                        target.burnDps = maxOf(target.burnDps, 10f)
                    }
                }
                onSfx("dart_hit")
                pit.remove()
            }
        }
    }

    private fun fireTeslaChain(turret: WorldObject, primary: SurvivalCreature) {
        val hitChain = mutableListOf(primary)
        var current = primary
        val hitIds = mutableSetOf(primary.id)

        repeat(2) {
            val next = creatures
                .filter {
                    it.kind.isHostile &&
                        it.id !in hitIds &&
                        !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) &&
                        hypot(it.x - current.x, it.y - current.y) <= 3.6f
                }
                .minByOrNull { hypot(it.x - current.x, it.y - current.y) }
            if (next != null) {
                hitChain.add(next)
                hitIds.add(next.id)
                current = next
            }
        }

        val points = mutableListOf(turret.x to turret.y)
        val baseDamage = 36f
        hitChain.forEachIndexed { index, target ->
            val dmg = baseDamage * (1f - index * 0.2f)
            target.hp -= dmg
            target.hitFlashTimer = 0.24f
            points.add(target.x to target.y)
            spawnFloatingText(target.x, target.y - 0.35f, "⚡-${dmg.toInt()}", 0xFF48CAE4)
        }
        lightningBeams.add(SurvivalLightningBeam(id = nextId(), points = points))
        onSfx("dart_hit")
    }

    private fun updateGroundDrops(dt: Float) {
        val magnetRange = if ("forager_magnet" in activeBoons) 5.5f else 1.35f
        val it = groundDrops.iterator()
        while (it.hasNext()) {
            val drop = it.next()
            val dist = hypot(drop.x - playerX, drop.y - playerY)
            if (dist < magnetRange) {
                val angle = atan2(playerY - drop.y, playerX - drop.x)
                drop.x += cos(angle) * 7.2f * dt
                drop.y += sin(angle) * 7.2f * dt
                if (dist < 0.45f) {
                    addItemToInventory(drop.item, drop.count)
                    onSfx("pickup")
                    spawnFloatingText(playerX, playerY - 0.4f, "+${drop.count} ${drop.item.displayName}", 0xFF80ED99)
                    it.remove()
                }
            }
        }
    }

    private fun updateCombatTimers(dt: Float) {
        if (attackSwingTimer > 0f) attackSwingTimer = (attackSwingTimer - dt).coerceAtLeast(0f)
        if (chopMineTimer > 0f) chopMineTimer = (chopMineTimer - dt).coerceAtLeast(0f)
        if (playerHitFlash > 0f) playerHitFlash = (playerHitFlash - dt).coerceAtLeast(0f)
        if (statusBannerTimer > 0f) {
            statusBannerTimer = (statusBannerTimer - dt).coerceAtLeast(0f)
            if (statusBannerTimer <= 0f) statusBannerText = null
        }

        val fit = floatingTexts.iterator()
        while (fit.hasNext()) {
            val ft = fit.next()
            ft.lifeSec -= dt
            ft.y -= 0.6f * dt
            if (ft.lifeSec <= 0f) fit.remove()
        }

        val bit = lightningBeams.iterator()
        while (bit.hasNext()) {
            val beam = bit.next()
            beam.lifeSec -= dt
            if (beam.lifeSec <= 0f) bit.remove()
        }

        val rit = ringEffects.iterator()
        while (rit.hasNext()) {
            val ring = rit.next()
            ring.lifeSec -= dt
            if (ring.lifeSec <= 0f) rit.remove()
        }
    }

    private fun updateHoundWaves(dt: Float) {
        houndWaveTimer -= dt
        if (houndWaveTimer in 0f..8f) {
            houndWarningAlert = true
            houndWarningTimer += dt
        } else {
            houndWarningAlert = false
        }

        if (houndWaveTimer <= 0f) {
            houndWaveTimer = 110f
            val houndCount = (2 + daysSurvived / 2).coerceAtMost(6)
            onSfx("hound_howl")
            spawnFloatingText(playerX, playerY - 1f, "🐺 猎犬狼嚎突袭！共${houndCount}只！", 0xFFFF3838)
            showStatusBanner("🐺 猎犬群来袭（${houndCount}只）！准备迎战！")
            for (i in 0 until houndCount) {
                val angle = Random.nextFloat() * 6.28f
                val hx = (playerX + cos(angle) * 8.5f).coerceIn(2f, mapWidthTiles - 2f)
                val hy = (playerY + sin(angle) * 8.5f).coerceIn(2f, mapHeightTiles - 2f)
                creatures.add(SurvivalCreature(id = nextId(), kind = CreatureKind.HOUND, x = hx, y = hy, homeX = hx, homeY = hy))
            }
        }
    }

    private fun updateDeerclopsBoss(dt: Float) {
        val isBossCycleNight = daysSurvived >= 3 && daysSurvived % 3 == 0
        if (!isBossCycleNight || lastDeerclopsSpawnDay == daysSurvived) {
            if (bossWarningTimer > 0f) {
                bossWarningTimer = (bossWarningTimer - dt).coerceAtLeast(0f)
                if (bossWarningTimer <= 0f) bossWarningAlert = false
            }
            return
        }

        if (currentPhase == DayPhase.DUSK) {
            bossWarningAlert = true
            bossWarningTimer = 2f
            return
        }

        if (currentPhase == DayPhase.NIGHT) {
            lastDeerclopsSpawnDay = daysSurvived
            bossWarningAlert = true
            bossWarningTimer = 6f
            val angle = Random.nextFloat() * 6.28f
            val bx = (playerX + cos(angle) * 9.0f).coerceIn(2f, mapWidthTiles - 2f)
            val by = (playerY + sin(angle) * 9.0f).coerceIn(2f, mapHeightTiles - 2f)
            creatures.add(SurvivalCreature(id = nextId(), kind = CreatureKind.DEERCLOPS_BOSS, x = bx, y = by, homeX = bx, homeY = by))
            onSfx("hound_howl")
            spawnFloatingText(playerX, playerY - 1.1f, "❄️ 冬夜霜角巨鹿降临！", 0xFF00F5D4)
            showStatusBanner("❄️ 巨型首领「冬夜霜角巨鹿」已在黑夜现身！")
        }
    }

    private fun updateNpcs(dt: Float) {
        npcs.forEach { npc ->
            if (npc.attackCooldown > 0f) npc.attackCooldown = (npc.attackCooldown - dt).coerceAtLeast(0f)

            val distHome = hypot(npc.homeX - npc.x, npc.homeY - npc.y)
            if (distHome > 0.35f) {
                val angle = atan2(npc.homeY - npc.y, npc.homeX - npc.x)
                npc.x += cos(angle) * 1.2f * dt
                npc.y += sin(angle) * 1.2f * dt
            }

            if (npc.attackCooldown <= 0f && (npc.kind == TerrariaNpcKind.ARMS_DEALER || npc.kind == TerrariaNpcKind.WIZARD)) {
                val range = if (npc.kind == TerrariaNpcKind.WIZARD) 7.5f else 6.8f
                val target = creatures
                    .filter { it.kind.isHostile && !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) }
                    .minByOrNull { hypot(it.x - npc.x, it.y - npc.y) }
                if (target != null && hypot(target.x - npc.x, target.y - npc.y) <= range) {
                    if (npc.kind == TerrariaNpcKind.ARMS_DEALER) {
                        npc.attackCooldown = 0.78f
                        turretProjectiles.add(
                            SurvivalProjectile(
                                id = nextId(),
                                startX = npc.x,
                                startY = npc.y,
                                targetId = target.id,
                                damage = 32f,
                                isTesla = false
                            )
                        )
                    } else {
                        npc.attackCooldown = 1.05f
                        target.hp -= 42f
                        target.hitFlashTimer = 0.25f
                        target.stunTimer = maxOf(target.stunTimer, 0.45f)
                        lightningBeams.add(SurvivalLightningBeam(id = nextId(), points = listOf(npc.x to npc.y, target.x to target.y)))
                        spawnFloatingText(target.x, target.y - 0.35f, "🪄-42", 0xFFC77DFF)
                        onSfx("dart_hit")
                    }
                }
            }
        }
    }

    // --- Terraria + Minecraft Block Building & Housing Actions ---

    private fun isPlayerBlockedAt(x: Float, y: Float): Boolean {
        val key = x.toInt() to y.toInt()
        val tile = houseWalls[key]
        if (tile != null && tile.piece.blocksPlayer) return true
        val biome = worldMap.biomeAt(key.first, key.second)
        if (biome == SurvivalBiome.OCEAN && key !in houseBackwalls && tile?.piece != HousePieceType.WOOD_FLOOR) {
            return true
        }
        return false
    }

    private fun isCreatureBlockedAt(x: Float, y: Float): Boolean {
        val tile = houseWalls[x.toInt() to y.toInt()] ?: return false
        return tile.piece.blocksMonsters
    }

    fun toggleBuildMode(enabled: Boolean? = null) {
        buildModeEnabled = enabled ?: !buildModeEnabled
        housingCheckMessage = if (buildModeEnabled) {
            "🏠 建造模式开启：点击格网放置${selectedHousePiece.displayName}（支持木桥跨河）"
        } else null
        frameVersion++
    }

    fun selectHousePiece(piece: HousePieceType) {
        selectedHousePiece = piece
        housingCheckMessage = "已选方块：${piece.emoji}${piece.displayName}"
        frameVersion++
    }

    fun interactHouseTile(gx: Int, gy: Int): Boolean {
        if (isGameOver) return false
        if (gx !in 1 until mapWidthTiles - 1 || gy !in 1 until mapHeightTiles - 1) {
            showStatusBanner("无法在地图边缘建造")
            frameVersion++
            return false
        }
        val key = gx to gy

        if (selectedHousePiece == HousePieceType.DEMOLISH) {
            val existingWall = houseWalls.remove(key)
            val removedBack = if (existingWall == null) houseBackwalls.remove(key) else false
            if (existingWall != null) {
                existingWall.piece.cost.forEach { (item, qty) -> addItemToInventory(item, qty) }
                onSfx("harvest")
                spawnFloatingText(gx + 0.5f, gy + 0.3f, "拆除${existingWall.piece.displayName} 返还材料", 0xFF80ED99)
                recomputeHouses()
                frameVersion++
                return true
            } else if (removedBack) {
                addItemToInventory(SurvivalItemType.LOGS, 1)
                onSfx("harvest")
                spawnFloatingText(gx + 0.5f, gy + 0.3f, "拆除背景墙 +1原木", 0xFF80ED99)
                recomputeHouses()
                frameVersion++
                return true
            }
            return false
        }

        if (selectedHousePiece == HousePieceType.WOOD_BACKWALL) {
            if (key in houseBackwalls) return false
            if (!consumeItem(SurvivalItemType.LOGS, 1)) {
                showStatusBanner("🪵 原木不足（需要 1 原木）")
                frameVersion++
                return false
            }
            houseBackwalls.add(key)
            onSfx("place_structure")
            recomputeHouses()
            frameVersion++
            return true
        }

        val existing = houseWalls[key]
        if (existing?.piece == selectedHousePiece) return false

        selectedHousePiece.cost.forEach { (item, needed) ->
            val owned = inventory.filter { it.item == item }.sumOf { it.count }
            if (owned < needed) {
                showStatusBanner("材料不足：建造${selectedHousePiece.displayName}需要 ${item.emoji}${item.displayName}x$needed")
                frameVersion++
                return false
            }
        }
        selectedHousePiece.cost.forEach { (item, needed) -> consumeItem(item, needed) }
        existing?.piece?.cost?.forEach { (item, qty) -> addItemToInventory(item, qty) }

        worldObjects.removeAll {
            it.kind != WorldObjectKind.CAMPFIRE &&
                it.kind != WorldObjectKind.SURVIVAL_TURRET &&
                it.kind != WorldObjectKind.TOOTH_TRAP &&
                it.kind != WorldObjectKind.BOSS_ALTAR &&
                it.x.toInt() == gx && it.y.toInt() == gy
        }

        houseWalls[key] = HouseTile(gx = gx, gy = gy, piece = selectedHousePiece)
        onSfx("place_structure")
        recomputeHouses()
        frameVersion++
        return true
    }

    fun buildQuickCottage(): Boolean {
        if (isGameOver) return false
        val startX = playerX.toInt().coerceIn(2, mapWidthTiles - 7)
        val startY = (playerY.toInt() - 1).coerceIn(2, mapHeightTiles - 6)
        val logsNeeded = 12
        val twigsNeeded = 1
        val grassNeeded = 1
        val ownedLogs = inventory.filter { it.item == SurvivalItemType.LOGS }.sumOf { it.count }
        val ownedTwigs = inventory.filter { it.item == SurvivalItemType.TWIGS }.sumOf { it.count }
        val ownedGrass = inventory.filter { it.item == SurvivalItemType.CUT_GRASS }.sumOf { it.count }
        if (ownedLogs < logsNeeded || ownedTwigs < twigsNeeded || ownedGrass < grassNeeded) {
            showStatusBanner("🏡 一键木屋需要：🪵原木x$logsNeeded 🌿树枝x$twigsNeeded 🌾干草x$grassNeeded")
            housingCheckMessage = "❌ 一键木屋材料不足（需 原木x12、树枝x1、干草x1）"
            frameVersion++
            return false
        }

        consumeItem(SurvivalItemType.LOGS, logsNeeded)
        consumeItem(SurvivalItemType.TWIGS, twigsNeeded)
        consumeItem(SurvivalItemType.CUT_GRASS, grassNeeded)

        val w = 5
        val h = 4
        for (x in startX until startX + w) {
            for (y in startY until startY + h) {
                val isBorder = (x == startX || x == startX + w - 1 || y == startY || y == startY + h - 1)
                if (isBorder) {
                    val isDoor = (x == startX + w / 2 && y == startY + h - 1)
                    val piece = if (isDoor) HousePieceType.WOOD_DOOR else HousePieceType.WOOD_WALL
                    houseWalls[x to y] = HouseTile(gx = x, gy = y, piece = piece)
                } else {
                    houseWalls.remove(x to y)
                    houseBackwalls.add(x to y)
                }
            }
        }
        houseWalls[(startX + 1) to (startY + 1)] = HouseTile(gx = startX + 1, gy = startY + 1, piece = HousePieceType.WALL_TORCH)
        houseWalls[(startX + 3) to (startY + 1)] = HouseTile(gx = startX + 3, gy = startY + 1, piece = HousePieceType.FURNITURE_SET)

        playerX = (startX + w / 2 + 0.5f).coerceIn(1f, mapWidthTiles - 1f)
        playerY = (startY + 2.2f).coerceIn(1f, mapHeightTiles - 1f)

        recomputeHouses()
        onSfx("craft_success")
        spawnFloatingText(playerX, playerY - 0.8f, "🏡 泰拉瑞亚木屋落成！", 0xFFFFD166)
        showStatusBanner("🏡 泰拉瑞亚安全屋已建成！NPC 居民已入驻")
        frameVersion++
        return true
    }

    fun teleportToHome() {
        val house = validHouses.firstOrNull()
        if (house != null) {
            playerX = house.centerX
            playerY = house.centerY
            showStatusBanner("🏠 已传送回安全屋！")
        } else {
            playerX = mapWidthTiles * 0.48f
            playerY = mapHeightTiles * 0.46f
            showStatusBanner("🧭 已传送回出生营地！")
        }
        worldMap.revealAround(playerX, playerY, 14)
        onSfx("daybreak")
        frameVersion++
    }

    fun checkHousing(): String {
        recomputeHouses()
        val pxTile = playerX.toInt() to playerY.toInt()
        val targetHouse = enclosedRegions.firstOrNull { pxTile in it.interiorTiles }
            ?: enclosedRegions.minByOrNull { hypot(it.centerX - playerX, it.centerY - playerY) }
        val msg = targetHouse?.statusText
            ?: "❌ 未检测到闭合房间！请用【木方块/石块/砖墙/黑曜墙/玻璃窗 + 自动木门】围出至少2x2空间"
        housingCheckMessage = msg
        showStatusBanner(msg)
        spawnFloatingText(playerX, playerY - 0.7f, if (targetHouse?.isValid == true) "✅ 合格安全屋!" else "❌ 房屋待完善", 0xFFFFD166)
        frameVersion++
        return msg
    }

    private fun recomputeHouses() {
        val result = TerrariaHousingSolver.recompute(
            mapWidth = mapWidthTiles,
            mapHeight = mapHeightTiles,
            houseTiles = houseWalls,
            backwalls = houseBackwalls,
            worldObjects = worldObjects
        )
        enclosedRegions = result.allEnclosedRegions
        validHouses = result.houses

        val existingByHouse = npcs.associateBy { it.houseId }
        val updatedNpcs = mutableListOf<TerrariaNpc>()
        validHouses.forEach { house ->
            val kind = house.residentNpc ?: return@forEach
            val existing = existingByHouse[house.id]
            if (existing != null && existing.kind == kind) {
                existing.homeX = house.centerX
                existing.homeY = house.centerY
                updatedNpcs.add(existing)
            } else {
                updatedNpcs.add(
                    TerrariaNpc(
                        id = nextId(),
                        kind = kind,
                        houseId = house.id,
                        x = house.centerX,
                        y = house.centerY
                    )
                )
                spawnFloatingText(house.centerX, house.centerY - 0.6f, "${kind.emoji} ${kind.displayName} 入住安全屋！", 0xFF80ED99)
            }
        }
        npcs.clear()
        npcs.addAll(updatedNpcs)
    }

    // --- Player Actions ---

    fun movePlayer(dirX: Float, dirY: Float, dt: Float) {
        if (isGameOver) return
        val len = hypot(dirX, dirY)
        if (len < 0.05f) {
            isPlayerMoving = false
            return
        }

        val nx = dirX / len
        val ny = dirY / len
        playerFacingAngle = atan2(ny, nx)
        isPlayerMoving = true

        val onBridge = houseWalls[playerX.toInt() to playerY.toInt()]?.piece == HousePieceType.WOOD_FLOOR
        val biomeSpeed = if (currentBiome() == SurvivalBiome.RIVER_BASIN && !onBridge) 0.68f else 1.0f
        val baseSpeed = if ("wild_runner" in activeBoons) 4.8f else 3.8f
        val boost = if ("shadow_pact" in activeBoons && sanity < 40f) 1.4f else 1.0f
        val finalSpeed = baseSpeed * boost * biomeSpeed

        val candX = (playerX + nx * finalSpeed * dt).coerceIn(1f, mapWidthTiles - 1f)
        val candY = (playerY + ny * finalSpeed * dt).coerceIn(1f, mapHeightTiles - 1f)
        if (!isPlayerBlockedAt(candX, playerY)) playerX = candX
        if (!isPlayerBlockedAt(playerX, candY)) playerY = candY

        val revealRadius = when {
            equippedLight == SurvivalItemType.TORCH && torchFuelSec > 0f -> 11
            currentPhase == DayPhase.NIGHT && !isInLightSource -> 7
            else -> 10
        }
        worldMap.revealAround(playerX, playerY, revealRadius)
    }

    fun nearestInteractTarget(): WorldObject? {
        val harvestCandidate = worldObjects
            .filter {
                it.regrowTimer <= 0f &&
                    it.kind != WorldObjectKind.CAMPFIRE &&
                    it.kind != WorldObjectKind.SURVIVAL_TURRET &&
                    it.kind != WorldObjectKind.TOOTH_TRAP &&
                    it.kind != WorldObjectKind.BOSS_ALTAR
            }
            .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
        if (harvestCandidate != null && hypot(harvestCandidate.x - playerX, harvestCandidate.y - playerY) < 1.95f) {
            return harvestCandidate
        }
        return worldObjects.firstOrNull {
            it.kind == WorldObjectKind.CAMPFIRE && hypot(it.x - playerX, it.y - playerY) < 1.95f
        }
    }

    fun interactActionLabel(): String {
        val target = nearestInteractTarget() ?: return "采集"
        return when (target.kind) {
            WorldObjectKind.CAMPFIRE -> "添柴"
            WorldObjectKind.TREE_PINE, WorldObjectKind.GLACIAL_SPRUCE, WorldObjectKind.PALM_TREE -> "砍树"
            WorldObjectKind.BOULDER, WorldObjectKind.IRON_ORE_NODE, WorldObjectKind.OBSIDIAN_NODE, WorldObjectKind.ICE_CRYSTAL_NODE -> "采矿"
            else -> "采集"
        }
    }

    fun interactOrHarvest(): String {
        if (isGameOver) return ""
        val isWildRunner = ("wild_runner" in activeBoons)
        if (!isWildRunner && chopMineTimer > 0f) return "动作冷却中"
        chopMineTimer = if (isWildRunner) 0f else 0.24f

        val target = nearestInteractTarget()
        if (target != null && target.kind != WorldObjectKind.CAMPFIRE) {
            val isBeaver = ("beaver_frenzy" in activeBoons)
            var damage = if (isBeaver) 260f else 42f

            if (target.kind.toolRequired == SurvivalItemType.AXE && equippedWeapon == SurvivalItemType.AXE) {
                damage *= 2.8f
            } else if (target.kind.toolRequired == SurvivalItemType.PICKAXE && equippedWeapon == SurvivalItemType.PICKAXE) {
                damage *= 2.8f
            }

            target.hp -= damage
            onSfx("harvest")

            if (target.hp <= 0f) {
                if (target.kind == WorldObjectKind.TREE_PINE || target.kind == WorldObjectKind.GLACIAL_SPRUCE) {
                    totalTreesChopped++
                }

                target.kind.drops.forEach { drop ->
                    val extra = if (isBeaver) 1 else 0
                    dropGroundItem(drop.first, drop.second + extra, target.x, target.y)
                }

                if (target.kind == WorldObjectKind.FLOWER && "herbalist" in activeBoons) {
                    health = (health + 18f).coerceAtMost(maxHealth)
                    sanity = (sanity + 12f).coerceAtMost(maxSanity)
                    spawnFloatingText(playerX, playerY - 0.5f, "自然疗愈 +18HP +12理智", 0xFF80ED99)
                }

                if (target.kind == WorldObjectKind.BERRY_BUSH ||
                    target.kind == WorldObjectKind.SAPLING ||
                    target.kind == WorldObjectKind.GRASS_TUFT ||
                    target.kind == WorldObjectKind.GLOW_MUSHROOM
                ) {
                    target.regrowTimer = 65f
                } else {
                    worldObjects.remove(target)
                }
                val msg = "采集了 ${target.kind.displayName}"
                showStatusBanner(msg)
                frameVersion++
                return msg
            } else {
                spawnFloatingText(target.x, target.y - 0.2f, "剩余耐久 ${target.hp.toInt()}", 0xFFE0E0E0)
                frameVersion++
                return "正在开采 ${target.kind.displayName}..."
            }
        }

        if (target != null && target.kind == WorldObjectKind.CAMPFIRE) {
            val logs = inventory.firstOrNull { it.item == SurvivalItemType.LOGS }
            val twigs = inventory.firstOrNull { it.item == SurvivalItemType.TWIGS }
            when {
                logs != null && logs.count > 0 -> {
                    consumeItem(SurvivalItemType.LOGS, 1)
                    target.fuelTimeSec = (target.fuelTimeSec + 45f).coerceAtMost(160f)
                    onSfx("campfire_feed")
                    spawnFloatingText(target.x, target.y - 0.4f, "营火添原木 +45s", 0xFFFF9F1C)
                    showStatusBanner("🔥 营火已添柴 +45秒")
                    frameVersion++
                    return "添加了原木燃料！"
                }
                twigs != null && twigs.count > 0 -> {
                    consumeItem(SurvivalItemType.TWIGS, 1)
                    target.fuelTimeSec = (target.fuelTimeSec + 20f).coerceAtMost(160f)
                    onSfx("campfire_feed")
                    spawnFloatingText(target.x, target.y - 0.4f, "营火添树枝 +20s", 0xFFFF9F1C)
                    showStatusBanner("🔥 营火已添树枝 +20秒")
                    frameVersion++
                    return "添加了树枝燃料！"
                }
                else -> {
                    spawnFloatingText(target.x, target.y - 0.4f, "需要原木或树枝添柴！", 0xFFFF9F1C)
                    showStatusBanner("🪵 背包没有原木或树枝可添柴")
                    frameVersion++
                    return "缺少燃料"
                }
            }
        }

        // Fallback: if a monster is right next to the player and no resource was closer, swing at the monster!
        val nearbyEnemy = creatures.any {
            !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) &&
                hypot(it.x - playerX, it.y - playerY) <= if (it.kind.isBoss) 3.8f else 3.1f
        }
        if (nearbyEnemy) {
            return attackEnemies()
        }

        showStatusBanner("周围没有可采集的资源")
        frameVersion++
        return "周围没有可采集的资源"
    }

    private fun resolveCreatureDeath(creature: SurvivalCreature) {
        creature.kind.drops.forEach { drop ->
            dropGroundItem(drop.first, drop.second, creature.x, creature.y)
        }
        totalMonstersSlain++
        if (creature.kind.isBoss) {
            totalBossesSlain++
            showStatusBanner("🏆 伟大战绩！击杀了世界首领【${creature.kind.displayName}】！")
            spawnFloatingText(creature.x, creature.y - 0.6f, "🏆 首领击破！", 0xFFFFD166)
        } else {
            spawnFloatingText(creature.x, creature.y, "+${creature.kind.displayName} 击破", 0xFFFFD166)
        }
    }

    private fun meleeReachFor(creature: SurvivalCreature): Float =
        if (creature.kind.isBoss) 3.8f else 3.1f

    fun tapWorld(wx: Float, wy: Float) {
        if (isGameOver) return
        val tappedCreature = creatures
            .filter { !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons) }
            .filter { hypot(it.x - wx, it.y - wy) <= if (it.kind.isBoss) 1.8f else 1.25f }
            .minByOrNull { hypot(it.x - wx, it.y - wy) }
        if (tappedCreature != null) {
            playerFacingAngle = atan2(tappedCreature.y - playerY, tappedCreature.x - playerX)
            val dist = hypot(tappedCreature.x - playerX, tappedCreature.y - playerY)
            val reach = currentAttackReachFor(tappedCreature)
            if (dist <= reach) {
                attackEnemies(preferredTarget = tappedCreature)
            } else {
                val step = 0.6f
                val candX = (playerX + cos(playerFacingAngle) * step).coerceIn(1f, mapWidthTiles - 1f)
                val candY = (playerY + sin(playerFacingAngle) * step).coerceIn(1f, mapHeightTiles - 1f)
                if (!isPlayerBlockedAt(candX, playerY)) playerX = candX
                if (!isPlayerBlockedAt(playerX, candY)) playerY = candY
                showStatusBanner("⚔️ 再靠近一点就能攻击【${tappedCreature.kind.displayName}】(${dist.toInt()}格)")
                spawnFloatingText(tappedCreature.x, tappedCreature.y - 0.6f, "目标太远", 0xFFFFD166)
                frameVersion++
            }
            return
        }

        // Tapping a nearby resource harvests it directly
        val tappedObj = worldObjects
            .filter { it.kind != WorldObjectKind.BOSS_ALTAR && it.regrowTimer <= 0f }
            .filter { hypot(it.x - wx, it.y - wy) <= 1.25f && hypot(it.x - playerX, it.y - playerY) <= 3.0f }
            .minByOrNull { hypot(it.x - wx, it.y - wy) }
        if (tappedObj != null) {
            interactOrHarvest()
            return
        }

        // Otherwise face & swing in the tapped direction
        playerFacingAngle = atan2(wy - playerY, wx - playerX)
        attackEnemies()
    }

    private fun currentAttackReachFor(creature: SurvivalCreature): Float {
        val tw = equippedTowerWeapon
        return if (tw != null) {
            SurvivalArsenalCatalog.handheldRangeFor(tw) * (1f + gearStats.rangePct)
        } else {
            meleeReachFor(creature)
        }
    }

    private fun recomputeGearStats() {
        gearStats = SurvivalArsenalCatalog.computeGearStats(equippedMitama)
    }

    private val combatHost = object : SurvivalCombatHost {
        override val mapWidthTiles: Int get() = this@SurvivalEngine.mapWidthTiles
        override val mapHeightTiles: Int get() = this@SurvivalEngine.mapHeightTiles
        override val creatures: MutableList<SurvivalCreature> get() = this@SurvivalEngine.creatures
        override val projectiles: MutableList<SurvivalProjectile> get() = this@SurvivalEngine.turretProjectiles
        override val lightningBeams: MutableList<SurvivalLightningBeam> get() = this@SurvivalEngine.lightningBeams
        override val ringEffects: MutableList<SurvivalRingEffect> get() = this@SurvivalEngine.ringEffects
        override val activeBoons: Set<String> get() = this@SurvivalEngine.activeBoons

        override fun nextEntityId(): Long = nextId()

        override fun dealDamage(target: SurvivalCreature, rawDamage: Float, label: String, colorHex: Long, isCrit: Boolean) {
            applyDirectDamage(target, rawDamage, label, colorHex, isCrit)
        }

        override fun spawnRing(x: Float, y: Float, maxRadiusTiles: Float, colorHex: Long, lifeSec: Float) {
            ringEffects.add(SurvivalRingEffect(nextId(), x, y, maxRadiusTiles, colorHex, lifeSec, lifeSec))
        }

        override fun spawnBeam(points: List<Pair<Float, Float>>, colorHex: Long, strokeWidth: Float, lifeSec: Float) {
            lightningBeams.add(SurvivalLightningBeam(nextId(), points, lifeSec, colorHex, strokeWidth))
        }

        override fun spawnProjectile(proj: SurvivalProjectile) {
            turretProjectiles.add(proj)
        }

        override fun spawnText(x: Float, y: Float, text: String, colorHex: Long) {
            spawnFloatingText(x, y, text, colorHex)
        }

        override fun dropBonusLoot(x: Float, y: Float) {
            val roll = Random.nextFloat()
            val item = when {
                roll < 0.35f -> SurvivalItemType.GOLD_NUGGET
                roll < 0.65f -> SurvivalItemType.IRON_ORE
                roll < 0.85f -> SurvivalItemType.FLINT
                else -> SurvivalItemType.BERRIES
            }
            dropGroundItem(item, 1, x, y)
        }

        override fun playSfx(name: String) {
            onSfx(name)
        }
    }

    private fun applyDirectDamage(target: SurvivalCreature, dmg: Float, label: String, colorHex: Long, isCrit: Boolean) {
        if (target !in creatures) return
        target.hp -= dmg
        target.hitFlashTimer = 0.24f
        spawnFloatingText(target.x, target.y - 0.48f, label, if (isCrit) 0xFFFFD166 else colorHex)
        if ("vampiric_bite" in activeBoons) {
            health = (health + dmg * 0.25f).coerceAtMost(maxHealth)
        }
        if (target.hp <= 0f) {
            val hasBloodGold = equippedMitama.any { it.set == MitamaSet.BLOOD_GOLD }
            if (hasBloodGold) {
                ringEffects.add(SurvivalRingEffect(nextId(), target.x, target.y, 1.6f, 0xFFF59E0B, 0.32f, 0.32f))
                dropGroundItem(SurvivalItemType.GOLD_NUGGET, 1, target.x, target.y)
            }
            resolveCreatureDeath(target)
            creatures.remove(target)
        }
    }

    private fun updateDeployedTowers(dt: Float) {
        if (deployedTowers.isEmpty()) return
        val supportTowers = deployedTowers.filter { it.type == TowerType.GALE_FAN || it.type == TowerType.LUCKY_CAT }

        deployedTowers.forEach { tower ->
            val hasSunBuff = supportTowers.any { it.id != tower.id && it.type == TowerType.GALE_FAN && hypot(it.x - tower.x, it.y - tower.y) <= 3.6f }
            val hasCatBuff = supportTowers.any { it.id != tower.id && it.type == TowerType.LUCKY_CAT && hypot(it.x - tower.x, it.y - tower.y) <= 3.6f }
            val spdMult = (if (hasSunBuff) 1.2f else 1f) * (if ("tesla_coil" in activeBoons) 1.35f else 1f)
            val atkMult = if (hasSunBuff) 1.18f else 1f

            if (tower.attackCooldown > 0f) {
                tower.attackCooldown -= dt * spdMult
                if (tower.type == TowerType.SUSANOO) {
                    tower.chargeBonus = (tower.chargeBonus + dt * 0.45f).coerceAtMost(1.8f)
                }
            }
            if (tower.attackCooldown <= 0f) {
                val range = tower.type.rangeTiles.coerceAtLeast(3.4f) + 2.2f
                val target = creatures
                    .filter { SurvivalCombatBridge.isTargetable(it, activeBoons) && hypot(it.x - tower.x, it.y - tower.y) <= range }
                    .minByOrNull { hypot(it.x - tower.x, it.y - tower.y) }
                if (target != null) {
                    val cd = (1f / tower.type.attackRate.coerceAtLeast(0.28f)).coerceIn(0.35f, 1.8f)
                    tower.attackCooldown = cd
                    val isCrit = Random.nextFloat() < (if (hasCatBuff) 0.25f else 0.08f)
                    val baseDmg = SurvivalArsenalCatalog.handheldDamageFor(tower.type) * atkMult *
                        (1f + if (tower.type == TowerType.SUSANOO) tower.chargeBonus else 0f) *
                        (if (isCrit) 1.55f else 1f)
                    tower.chargeBonus = 0f
                    tower.attackCount++
                    SurvivalCombatBridge.fireTowerWeapon(combatHost, tower.type, tower.x, tower.y, target, baseDmg, isCrit)
                }
            }
        }
    }

    private fun updateSunfireAura(dt: Float) {
        val sunfire = equippedMitama.firstOrNull { it.set == MitamaSet.SUNFIRE_AURA } ?: return
        sunfireTimer += dt
        val interval = if (sunfire.isRadiant) 1.5f else 2.2f
        if (sunfireTimer >= interval) {
            sunfireTimer = 0f
            val dmg = (if (sunfire.isRadiant) 62f else 42f) * gearStats.damageMultiplier()
            val radius = 3.2f
            ringEffects.add(SurvivalRingEffect(nextId(), playerX, playerY, radius, 0xFFF97316, 0.38f, 0.38f))
            creatures.toList()
                .filter { SurvivalCombatBridge.isTargetable(it, activeBoons) && hypot(it.x - playerX, it.y - playerY) <= radius }
                .forEach { c ->
                    c.burnTimer = maxOf(c.burnTimer, 3.0f)
                    c.burnDps = maxOf(c.burnDps, 12f)
                    applyDirectDamage(c, dmg, "☀️日炎-${dmg.toInt()}", 0xFFF97316, false)
                }
        }
    }

    fun equipTowerWeapon(type: TowerType?) {
        equippedTowerWeapon = type
        if (type != null) {
            onSfx("equip")
            val msg = "${SurvivalArsenalCatalog.emojiForTower(type)} 已手持主模式武器：${type.displayName}（${SurvivalArsenalCatalog.towerRoleLabel(type)}）"
            showStatusBanner(msg)
            spawnFloatingText(playerX, playerY - 0.7f, "装备 ${type.displayName}", type.accentHex)
        } else {
            onSfx("equip")
            showStatusBanner("⚔️ 已切换回生存近战武器")
        }
        frameVersion++
    }

    fun deployClassicTower(type: TowerType): Boolean {
        if (isGameOver) return false
        val cost = SurvivalArsenalCatalog.deployCostFor(type)
        cost.forEach { (item, needed) ->
            val owned = inventory.filter { it.item == item }.sumOf { it.count }
            if (owned < needed) {
                showStatusBanner("部署${type.displayName}缺材料：需要 ${item.emoji}${item.displayName}x$needed")
                frameVersion++
                return false
            }
        }
        cost.forEach { (item, needed) -> consumeItem(item, needed) }
        val px = (playerX + cos(playerFacingAngle) * 1.1f).coerceIn(1.5f, mapWidthTiles - 1.5f)
        val py = (playerY + sin(playerFacingAngle) * 1.1f).coerceIn(1.5f, mapHeightTiles - 1.5f)
        deployedTowers.add(SurvivalTower(id = nextId(), type = type, x = px, y = py))
        onSfx("place_structure")
        spawnFloatingText(px, py - 0.6f, "部署 ${type.displayName}!", type.accentHex)
        showStatusBanner("🗼 已在营地部署【${type.displayName}】自动防卫！")
        frameVersion++
        return true
    }

    fun equipMitamaSoul(soul: MitamaSoul): Boolean {
        if (equippedMitama.any { it.id == soul.id }) return false
        if (equippedMitama.size >= SurvivalArsenalCatalog.MAX_EQUIPPED_MITAMA) {
            equippedMitama.removeAt(0)
        }
        equippedMitama.add(soul)
        recomputeGearStats()
        onSfx("equip")
        showStatusBanner("${soul.set.emoji} 已穿戴装备：${soul.set.displayName}（${equippedMitama.size}/${SurvivalArsenalCatalog.MAX_EQUIPPED_MITAMA}）")
        spawnFloatingText(playerX, playerY - 0.7f, "装备 ${soul.set.displayName}", soul.set.colorHex)
        frameVersion++
        return true
    }

    fun unequipMitamaSoul(soulId: String) {
        val removed = equippedMitama.firstOrNull { it.id == soulId } ?: return
        equippedMitama.remove(removed)
        recomputeGearStats()
        onSfx("equip")
        showStatusBanner("已卸下 ${removed.set.displayName}")
        frameVersion++
    }

    fun forgeAndEquipMitama(set: MitamaSet): Boolean {
        if (isGameOver) return false
        val cost = SurvivalArsenalCatalog.forgeCostFor(set)
        cost.forEach { (item, needed) ->
            val owned = inventory.filter { it.item == item }.sumOf { it.count }
            if (owned < needed) {
                showStatusBanner("锻造${set.displayName}缺材料：需要 ${item.emoji}${item.displayName}x$needed")
                frameVersion++
                return false
            }
        }
        cost.forEach { (item, needed) -> consumeItem(item, needed) }
        val forged = SurvivalArsenalCatalog.createForgedSoul(set, nextId())
        forgedMitamaBag.add(forged)
        equipMitamaSoul(forged)
        onSfx("craft_success")
        spawnFloatingText(playerX, playerY - 0.9f, "锻造神装 ${set.displayName}!", set.colorHex)
        frameVersion++
        return true
    }

    fun attackEnemies(preferredTarget: SurvivalCreature? = null): String {
        if (isGameOver) return ""
        val isWildRunner = ("wild_runner" in activeBoons)
        if (!isWildRunner && attackSwingTimer > 0f) return "攻击冷却中"

        val validTargets = creatures.filter {
            !(it.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons)
        }

        // Branch 1: Handheld Main-Mode TD Weapon (all 14 TowerType weapons!)
        val activeTowerWeapon = equippedTowerWeapon
        if (activeTowerWeapon != null) {
            val baseCd = SurvivalArsenalCatalog.handheldCooldownFor(activeTowerWeapon) * gearStats.cooldownMultiplier()
            attackSwingTimer = if (isWildRunner) 0f else baseCd.coerceIn(0.10f, 1.1f)
            val range = SurvivalArsenalCatalog.handheldRangeFor(activeTowerWeapon) * (1f + gearStats.rangePct)

            val primaryTarget = when {
                preferredTarget != null &&
                    preferredTarget in validTargets &&
                    hypot(preferredTarget.x - playerX, preferredTarget.y - playerY) <= range -> preferredTarget
                else -> {
                    val inRange = validTargets.filter { hypot(it.x - playerX, it.y - playerY) <= range }
                    inRange.filter { it.kind.isHostile }.minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                        ?: inRange.minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                }
            }

            if (primaryTarget != null) {
                playerFacingAngle = atan2(primaryTarget.y - playerY, primaryTarget.x - playerX)
                playerHitCounter++
                val isCrit = Random.nextFloat() < gearStats.critRate
                val rawDmg = (SurvivalArsenalCatalog.handheldDamageFor(activeTowerWeapon) + gearStats.atkFlat) *
                    gearStats.damageMultiplier() * (if (isCrit) gearStats.critDmg else 1f)
                SurvivalCombatBridge.fireTowerWeapon(combatHost, activeTowerWeapon, playerX, playerY, primaryTarget, rawDmg, isCrit)
                SurvivalCombatBridge.triggerMitamaOnHitProcs(
                    host = combatHost,
                    equipped = equippedMitama,
                    hitIndex = playerHitCounter,
                    originX = playerX,
                    originY = playerY,
                    target = primaryTarget,
                    baseDamage = rawDmg,
                    isCrit = isCrit,
                    reduceCooldownCallback = { ratio -> attackSwingTimer *= (1f - ratio).coerceIn(0.15f, 1f) }
                )
                frameVersion++
                return "使用${activeTowerWeapon.displayName}击中${primaryTarget.kind.displayName}！"
            } else {
                val nearestHostile = validTargets.filter { it.kind.isHostile }.minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                if (nearestHostile != null && hypot(nearestHostile.x - playerX, nearestHostile.y - playerY) < range + 5f) {
                    val d = hypot(nearestHostile.x - playerX, nearestHostile.y - playerY)
                    showStatusBanner("${SurvivalArsenalCatalog.emojiForTower(activeTowerWeapon)} ${activeTowerWeapon.displayName}射程${range.toInt()}格，目标距你${String.format("%.1f", d)}格")
                }
                onSfx("player_attack")
                spawnFloatingText(playerX + cos(playerFacingAngle) * 0.9f, playerY + sin(playerFacingAngle) * 0.6f - 0.35f, "射程外!", 0xFFE2E8F0)
                frameVersion++
                return "射程外"
            }
        }

        // Branch 2: Survival Melee Weapons + Mitama Gear bonuses & skills
        val meleeCd = 0.18f * gearStats.cooldownMultiplier()
        attackSwingTimer = if (isWildRunner) 0f else meleeCd.coerceIn(0.08f, 0.32f)

        val isCrit = Random.nextFloat() < gearStats.critRate
        val weaponDmg = ((14f + (equippedWeapon?.attackBonus ?: 0f) + gearStats.atkFlat) * gearStats.damageMultiplier()) *
            (if (isCrit) gearStats.critDmg else 1f)

        // Always prioritize hostile monsters & bosses within melee reach over peaceful rabbits!
        val primaryTarget = when {
            preferredTarget != null &&
                preferredTarget in validTargets &&
                hypot(preferredTarget.x - playerX, preferredTarget.y - playerY) <= meleeReachFor(preferredTarget) -> preferredTarget
            else -> {
                val inRange = validTargets.filter {
                    hypot(it.x - playerX, it.y - playerY) <= meleeReachFor(it)
                }
                inRange.filter { it.kind.isHostile }
                    .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                    ?: inRange.minByOrNull { hypot(it.x - playerX, it.y - playerY) }
            }
        }

        if (primaryTarget != null) {
            val angle = atan2(primaryTarget.y - playerY, primaryTarget.x - playerX)
            playerFacingAngle = angle
            playerHitCounter++
            onSfx("player_attack")

            val cleaveTargets = validTargets.filter {
                it.id != primaryTarget.id &&
                    it.kind.isHostile &&
                    hypot(it.x - playerX, it.y - playerY) <= meleeReachFor(it) * 0.9f
            }

            fun applyHit(target: SurvivalCreature, dmg: Float, isCleave: Boolean) {
                target.hp -= dmg
                target.hitFlashTimer = 0.24f
                spawnFloatingText(
                    target.x,
                    target.y - if (isCleave) 0.55f else 0.45f,
                    when {
                        isCleave -> "溅射-${dmg.toInt()}"
                        isCrit -> "暴击-${dmg.toInt()}!"
                        else -> "-${dmg.toInt()}"
                    },
                    when {
                        isCleave -> 0xFFFF9F1C
                        isCrit -> 0xFFFFD166
                        else -> 0xFFFF3838
                    }
                )
                if ("ember_soul" in activeBoons || equippedWeapon == SurvivalItemType.OBSIDIAN_GREATSWORD) {
                    target.burnTimer = 3.5f
                    target.burnDps = if (equippedWeapon == SurvivalItemType.OBSIDIAN_GREATSWORD) 14f else 8f
                    if (!isCleave) spawnFloatingText(target.x, target.y - 0.8f, "🔥灼烧", 0xFFFF9F1C)
                }
                val knockbackDist = when (equippedWeapon) {
                    SurvivalItemType.SPEAR, SurvivalItemType.OBSIDIAN_GREATSWORD -> 0.65f
                    SurvivalItemType.IRON_BLADE -> 0.55f
                    else -> 0.42f
                }
                val kbAngle = atan2(target.y - playerY, target.x - playerX)
                target.x = (target.x + cos(kbAngle) * knockbackDist).coerceIn(1f, mapWidthTiles - 1f)
                target.y = (target.y + sin(kbAngle) * knockbackDist).coerceIn(1f, mapHeightTiles - 1f)
                if ("vampiric_bite" in activeBoons) {
                    health = (health + dmg * 0.25f).coerceAtMost(maxHealth)
                }
                if (target.hp <= 0f) {
                    resolveCreatureDeath(target)
                    creatures.remove(target)
                }
            }

            applyHit(primaryTarget, weaponDmg, isCleave = false)
            cleaveTargets.forEach { applyHit(it, weaponDmg * 0.7f, isCleave = true) }

            if (primaryTarget in creatures) {
                SurvivalCombatBridge.triggerMitamaOnHitProcs(
                    host = combatHost,
                    equipped = equippedMitama,
                    hitIndex = playerHitCounter,
                    originX = playerX,
                    originY = playerY,
                    target = primaryTarget,
                    baseDamage = weaponDmg,
                    isCrit = isCrit,
                    reduceCooldownCallback = { ratio -> attackSwingTimer *= (1f - ratio).coerceIn(0.15f, 1f) }
                )
            }

            frameVersion++
            return "击中了 ${primaryTarget.kind.displayName}！"
        }

        // Clear feedback when swinging out of range
        val nearestHostile = validTargets
            .filter { it.kind.isHostile }
            .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
        if (nearestHostile != null && hypot(nearestHostile.x - playerX, nearestHostile.y - playerY) < 9f) {
            val d = hypot(nearestHostile.x - playerX, nearestHostile.y - playerY)
            playerFacingAngle = atan2(nearestHostile.y - playerY, nearestHostile.x - playerX)
            showStatusBanner("⚔️ 目标【${nearestHostile.kind.displayName}】距你 ${String.format("%.1f", d)} 格，再走近点攻击")
        }
        onSfx("player_attack")
        spawnFloatingText(
            playerX + cos(playerFacingAngle) * 0.9f,
            playerY + sin(playerFacingAngle) * 0.6f - 0.35f,
            "空挥!",
            0xFFE2E8F0
        )
        frameVersion++
        return "挥空了"
    }

    fun craft(recipe: CraftRecipe): Boolean {
        if (isGameOver) return false

        recipe.ingredients.forEach { (item, needed) ->
            val owned = inventory.filter { it.item == item }.sumOf { it.count }
            if (owned < needed) return false
        }

        if (recipe.requiresNearCampfire) {
            val nearFire = worldObjects.any {
                it.kind == WorldObjectKind.CAMPFIRE && it.fuelTimeSec > 0f && hypot(it.x - playerX, it.y - playerY) < 2.6f
            }
            if (!nearFire) {
                spawnFloatingText(playerX, playerY - 0.5f, "需要靠近燃烧的营火！", 0xFFFF9F1C)
                showStatusBanner("🔥 请靠近燃烧中的营火后再烹饪")
                frameVersion++
                return false
            }
        }

        recipe.ingredients.forEach { (item, needed) -> consumeItem(item, needed) }

        if (recipe.result.isPlaceableStructure) {
            placeStructure(recipe.result)
        } else {
            addItemToInventory(recipe.result, recipe.resultCount)
            if (recipe.result == SurvivalItemType.TORCH && equippedLight == null) {
                equippedLight = SurvivalItemType.TORCH
                torchFuelSec = SurvivalItemType.TORCH.maxDurabilitySec
            } else if (recipe.result.isEquippableWeapon &&
                (equippedWeapon == null || recipe.result.attackBonus > (equippedWeapon?.attackBonus ?: 0f))
            ) {
                equippedWeapon = recipe.result
            } else if (recipe.result.isEquippableArmor &&
                (equippedArmor == null || recipe.result.defenseRatio > (equippedArmor?.defenseRatio ?: 0f))
            ) {
                equippedArmor = recipe.result
            } else if (recipe.result == SurvivalItemType.GARLAND && equippedHead == null) {
                equippedHead = SurvivalItemType.GARLAND
            }
        }

        onSfx("craft_success")
        spawnFloatingText(playerX, playerY - 0.6f, "成功合成 ${recipe.result.displayName}", 0xFF80ED99)
        showStatusBanner("🔨 已合成 ${recipe.result.emoji}${recipe.result.displayName}")
        frameVersion++
        return true
    }

    fun useItemFromInventory(item: SurvivalItemType) {
        if (isGameOver) return

        if (item.isEdible) {
            if (consumeItem(item, 1)) {
                val sanityChange = if ("iron_stomach" in activeBoons && item.sanityRestore < 0f) 0f else item.sanityRestore
                val healthChange = if ("iron_stomach" in activeBoons && item.healthRestore < 0f) 0f else item.healthRestore
                hunger = (hunger + item.hungerRestore).coerceIn(0f, maxHunger)
                health = (health + healthChange).coerceIn(0f, maxHealth)
                sanity = (sanity + sanityChange).coerceIn(0f, maxSanity)
                onSfx("eat")
                spawnFloatingText(playerX, playerY - 0.5f, "食用${item.displayName} +${item.hungerRestore.toInt()}饱食", 0xFF80ED99)
                showStatusBanner("🍴 食用了 ${item.displayName}")
            }
        } else if (item.isLightSource) {
            equippedLight = item
            torchFuelSec = item.maxDurabilitySec
            onSfx("equip")
            spawnFloatingText(playerX, playerY - 0.5f, "点亮并装备火把！", 0xFFFFD166)
            showStatusBanner("🔥 已点燃并装备火把")
        } else if (item.isEquippableWeapon) {
            equippedWeapon = item
            equippedTowerWeapon = null
            onSfx("equip")
            spawnFloatingText(playerX, playerY - 0.5f, "装备了 ${item.displayName}", 0xFF80ED99)
            showStatusBanner("⚔️ 已装备 ${item.displayName}（切回近战）")
        } else if (item.isEquippableArmor) {
            equippedArmor = item
            onSfx("equip")
            spawnFloatingText(playerX, playerY - 0.5f, "穿上了 ${item.displayName}", 0xFF80ED99)
            showStatusBanner("🛡️ 已穿上 ${item.displayName}")
        } else if (item.isEquippableHead) {
            equippedHead = item
            onSfx("equip")
            spawnFloatingText(playerX, playerY - 0.5f, "戴上了 ${item.displayName}", 0xFF80ED99)
            showStatusBanner("👑 已戴上 ${item.displayName}")
        } else if (item.isPlaceableStructure) {
            if (consumeItem(item, 1)) placeStructure(item)
        }
        frameVersion++
    }

    private fun placeStructure(item: SurvivalItemType) {
        when (item) {
            SurvivalItemType.CAMPFIRE_KIT -> {
                worldObjects.add(WorldObject(id = nextId(), kind = WorldObjectKind.CAMPFIRE, x = playerX, y = playerY, fuelTimeSec = 95f))
                onSfx("place_structure")
                spawnFloatingText(playerX, playerY - 0.5f, "部署了燃烧营火！", 0xFFFF9F1C)
            }
            SurvivalItemType.TURRET_KIT -> {
                worldObjects.add(WorldObject(id = nextId(), kind = WorldObjectKind.SURVIVAL_TURRET, x = playerX, y = playerY))
                onSfx("place_structure")
                spawnFloatingText(playerX, playerY - 0.5f, "建造了哨戒防御炮塔！", 0xFF48CAE4)
            }
            SurvivalItemType.TOOTH_TRAP -> {
                worldObjects.add(WorldObject(id = nextId(), kind = WorldObjectKind.TOOTH_TRAP, x = playerX, y = playerY))
                onSfx("place_structure")
                spawnFloatingText(playerX, playerY - 0.5f, "布置了犬牙陷阱！", 0xFFE0E0E0)
            }
            else -> {}
        }
    }

    private fun addItemToInventory(item: SurvivalItemType, count: Int) {
        val maxStack = if ("bottomless_bag" in activeBoons) 99 else 40
        var remaining = count
        while (remaining > 0) {
            val existing = inventory.firstOrNull { it.item == item && it.count < maxStack }
            if (existing != null) {
                val add = minOf(maxStack - existing.count, remaining)
                existing.count += add
                remaining -= add
            } else {
                val add = minOf(maxStack, remaining)
                inventory.add(ItemStack(item = item, count = add))
                remaining -= add
            }
        }
    }

    private fun consumeItem(item: SurvivalItemType, count: Int): Boolean {
        val total = inventory.filter { it.item == item }.sumOf { it.count }
        if (total < count) return false

        var remaining = count
        val it = inventory.iterator()
        while (it.hasNext() && remaining > 0) {
            val stack = it.next()
            if (stack.item == item) {
                val take = minOf(stack.count, remaining)
                stack.count -= take
                remaining -= take
                if (stack.count <= 0) it.remove()
            }
        }
        return true
    }

    private fun dropGroundItem(item: SurvivalItemType, count: Int, x: Float, y: Float) {
        groundDrops.add(GroundDrop(id = nextId(), item = item, count = count, x = x, y = y))
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, colorHex: Long) {
        floatingTexts.add(FloatingCombatText(id = nextId(), text = text, x = x, y = y, colorHex = colorHex))
    }

    private fun showStatusBanner(msg: String) {
        statusBannerText = msg
        statusBannerTimer = 2.8f
    }

    fun snapshot(): SurvivalSnapshot {
        val nearFire = worldObjects.any {
            it.kind == WorldObjectKind.CAMPFIRE && it.fuelTimeSec > 0f && hypot(it.x - playerX, it.y - playerY) < 2.6f
        }
        val interactTarget = nearestInteractTarget()
        val nearbyBoss = creatures
            .filter { it.kind.isBoss && hypot(it.x - playerX, it.y - playerY) < 9.5f }
            .minByOrNull { hypot(it.x - playerX, it.y - playerY) }

        return SurvivalSnapshot(
            frameVersion = frameVersion,
            mapWidthTiles = mapWidthTiles,
            mapHeightTiles = mapHeightTiles,
            currentBiome = currentBiome(),
            exploredPercent = worldMap.exploredPercent(),
            worldSeed = worldSeed,
            isGameOver = isGameOver,
            gameOverReason = gameOverReason,
            daysSurvived = daysSurvived,
            timeInDaySec = timeInDaySec,
            dayTotalDurationSec = dayTotalDurationSec,
            currentPhase = currentPhase,
            health = health,
            maxHealth = maxHealth,
            hunger = hunger,
            maxHunger = maxHunger,
            sanity = sanity,
            maxSanity = maxSanity,
            playerX = playerX,
            playerY = playerY,
            playerFacingAngle = playerFacingAngle,
            isPlayerMoving = isPlayerMoving,
            attackSwingTimer = attackSwingTimer,
            chopMineTimer = chopMineTimer,
            playerHitFlash = playerHitFlash,
            equippedWeapon = equippedWeapon,
            equippedTowerWeapon = equippedTowerWeapon,
            equippedArmor = equippedArmor,
            equippedHead = equippedHead,
            equippedLight = equippedLight,
            equippedMitama = equippedMitama.toList(),
            forgedMitamaBag = forgedMitamaBag.toList(),
            gearStats = gearStats,
            torchFuelSec = torchFuelSec,
            isInLightSource = isInLightSource,
            isIndoors = isPlayerIndoors(),
            darknessDangerTimer = darknessDangerTimer,
            charlieAttacking = charlieAttacking,
            inventory = inventory.map { it.copy() },
            activeBoons = activeBoons.toSet(),
            pendingBoonChoices = pendingBoonChoices.toList(),
            worldObjects = worldObjects.map { it.copy() },
            deployedTowers = deployedTowers.map { it.copy() },
            creatures = creatures.map { it.copy() },
            groundDrops = groundDrops.map { it.copy() },
            floatingTexts = floatingTexts.map { it.copy() },
            turretProjectiles = turretProjectiles.map { it.copy() },
            lightningBeams = lightningBeams.map { it.copy() },
            ringEffects = ringEffects.map { it.copy() },
            buildModeEnabled = buildModeEnabled,
            selectedHousePiece = selectedHousePiece,
            houseWalls = houseWalls.values.map { it.copy() },
            houseBackwalls = houseBackwalls.toSet(),
            validHouses = validHouses.toList(),
            npcs = npcs.map { it.copy() },
            housingCheckMessage = housingCheckMessage,
            landmarks = worldMap.landmarks,
            activeNearbyBoss = nearbyBoss?.copy(),
            totalTreesChopped = totalTreesChopped,
            totalMonstersSlain = totalMonstersSlain,
            totalBossesSlain = totalBossesSlain,
            houndWaveTimer = houndWaveTimer,
            houndWarningAlert = houndWarningAlert,
            bossWarningAlert = bossWarningAlert,
            nearCampfire = nearFire,
            nearestInteractObjectId = interactTarget?.id,
            interactActionLabel = interactActionLabel(),
            statusBannerText = statusBannerText
        )
    }
}
