package com.example.game.survival

import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.TowerType
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Callbacks allowing [SurvivalCombatBridge] to interact with [SurvivalEngine] cleanly
 * without bloating SurvivalEngine.kt.
 */
interface SurvivalCombatHost {
    val mapWidthTiles: Int
    val mapHeightTiles: Int
    val creatures: MutableList<SurvivalCreature>
    val projectiles: MutableList<SurvivalProjectile>
    val lightningBeams: MutableList<SurvivalLightningBeam>
    val ringEffects: MutableList<SurvivalRingEffect>
    val activeBoons: Set<String>

    fun nextEntityId(): Long
    fun dealDamage(target: SurvivalCreature, rawDamage: Float, label: String, colorHex: Long, isCrit: Boolean = false)
    fun spawnRing(x: Float, y: Float, maxRadiusTiles: Float, colorHex: Long, lifeSec: Float = 0.36f)
    fun spawnBeam(points: List<Pair<Float, Float>>, colorHex: Long, strokeWidth: Float = 6f, lifeSec: Float = 0.28f)
    fun spawnProjectile(proj: SurvivalProjectile)
    fun spawnText(x: Float, y: Float, text: String, colorHex: Long)
    fun dropBonusLoot(x: Float, y: Float)
    fun playSfx(name: String)
}

/**
 * Implements authentic main-mode TD weapon (TowerType) attacks and MitamaSoul on-hit skills
 * inside Don't Starve Survival Mode.
 */
object SurvivalCombatBridge {

    fun isTargetable(c: SurvivalCreature, activeBoons: Set<String>): Boolean =
        c.kind.isHostile && !(c.kind == CreatureKind.SHADOW_CRAWLER && "shadow_pact" in activeBoons)

    fun fireTowerWeapon(
        host: SurvivalCombatHost,
        type: TowerType,
        originX: Float,
        originY: Float,
        primaryTarget: SurvivalCreature,
        baseDamage: Float,
        isCrit: Boolean
    ) {
        val tagColor = if (isCrit) 0xFFFFD166 else type.accentHex
        val critSuffix = if (isCrit) " 暴击!" else ""

        when (type) {
            TowerType.KUNAI -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFFFFD84D,
                        radius = 5f,
                        speed = 13.5f,
                        isCrit = isCrit
                    )
                )
                host.playSfx("dart_hit")
            }

            TowerType.TALISMAN -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFFFF5C8A,
                        isStar = true,
                        radius = 7f,
                        speed = 11.5f,
                        isCrit = isCrit
                    )
                )
                // Ricochet star to 1 extra nearby hostile
                val extra = host.creatures
                    .filter { it.id != primaryTarget.id && isTargetable(it, host.activeBoons) }
                    .minByOrNull { hypot(it.x - primaryTarget.x, it.y - primaryTarget.y) }
                if (extra != null && hypot(extra.x - primaryTarget.x, extra.y - primaryTarget.y) <= 4.2f) {
                    host.spawnProjectile(
                        SurvivalProjectile(
                            id = host.nextEntityId(),
                            startX = primaryTarget.x,
                            startY = primaryTarget.y,
                            targetId = extra.id,
                            damage = baseDamage * 0.78f,
                            isTesla = false,
                            colorHex = 0xFFFFB3C6,
                            isStar = true,
                            radius = 6f,
                            speed = 11f
                        )
                    )
                }
                host.playSfx("dart_hit")
            }

            TowerType.FROST_ORB -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFFA47148,
                        splashRadius = 1.6f,
                        radius = 7f,
                        speed = 9.5f,
                        isCrit = isCrit
                    )
                )
                val pushAngle = atan2(primaryTarget.y - originY, primaryTarget.x - originX)
                primaryTarget.x = (primaryTarget.x + cos(pushAngle) * 0.65f).coerceIn(1f, host.mapWidthTiles - 1f)
                primaryTarget.y = (primaryTarget.y + sin(pushAngle) * 0.65f).coerceIn(1f, host.mapHeightTiles - 1f)
                host.playSfx("dart_hit")
            }

            TowerType.POISON_LANTERN -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFF70E000,
                        splashRadius = 1.75f,
                        isPoison = true,
                        radius = 6.5f,
                        speed = 10f,
                        isCrit = isCrit
                    )
                )
                host.playSfx("dart_hit")
            }

            TowerType.ARMOR_BREAKER -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFF90E0EF,
                        isArrow = true,
                        radius = 6f,
                        speed = 14f,
                        isCrit = isCrit
                    )
                )
                primaryTarget.stunTimer = maxOf(primaryTarget.stunTimer, 0.75f)
                host.playSfx("player_attack")
            }

            TowerType.FLAME_CANNON -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFFFF6B35,
                        splashRadius = 2.0f,
                        isFlame = true,
                        radius = 8f,
                        speed = 9.0f,
                        isCrit = isCrit
                    )
                )
                host.playSfx("player_attack")
            }

            TowerType.GALE_FAN -> {
                val radius = 3.8f
                host.spawnRing(originX, originY, radius, 0xFFFFD166, 0.40f)
                val hits = host.creatures.toList().filter {
                    isTargetable(it, host.activeBoons) && hypot(it.x - originX, it.y - originY) <= radius
                }
                val targets = if (hits.isNotEmpty()) hits else listOf(primaryTarget)
                targets.forEach { t ->
                    host.dealDamage(t, baseDamage, "🌻-${baseDamage.toInt()}$critSuffix", tagColor, isCrit)
                }
                if (Random.nextFloat() < 0.14f) host.dropBonusLoot(primaryTarget.x, primaryTarget.y)
                host.playSfx("boon_pick")
            }

            TowerType.LUCKY_CAT -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFFFFD166,
                        radius = 6.5f,
                        speed = 11.5f,
                        isCrit = isCrit
                    )
                )
                if (Random.nextFloat() < 0.18f) host.dropBonusLoot(primaryTarget.x, primaryTarget.y)
                host.playSfx("pickup")
            }

            TowerType.LIGHTNING_PILLAR -> {
                fireChainBeam(
                    host = host,
                    originX = originX,
                    originY = originY,
                    primary = primaryTarget,
                    baseDamage = baseDamage,
                    maxChains = 6,
                    chainRange = 4.2f,
                    beamColor = 0xFFC77DFF,
                    labelPrefix = "⚡",
                    isCrit = isCrit
                )
            }

            TowerType.BLIZZARD -> {
                val radius = 4.2f
                host.spawnRing(originX, originY, radius, 0xFF48CAE4, 0.42f)
                val hits = host.creatures.toList().filter {
                    isTargetable(it, host.activeBoons) && hypot(it.x - originX, it.y - originY) <= radius
                }
                val targets = if (hits.isNotEmpty()) hits else listOf(primaryTarget)
                targets.forEach { t ->
                    t.stunTimer = maxOf(t.stunTimer, 0.65f)
                    host.dealDamage(t, baseDamage, "❄️-${baseDamage.toInt()}$critSuffix", 0xFF90E0EF, isCrit)
                }
                host.playSfx("dart_hit")
            }

            TowerType.FOXFIRE -> {
                val nearbyHostiles = host.creatures
                    .filter { isTargetable(it, host.activeBoons) && hypot(it.x - originX, it.y - originY) <= 8.0f }
                    .sortedBy { hypot(it.x - originX, it.y - originY) }
                val soloBonus = if (nearbyHostiles.size <= 1) 1.35f else 1.0f
                val arrowCount = 4
                for (i in 0 until arrowCount) {
                    val tgt = if (nearbyHostiles.isNotEmpty()) nearbyHostiles[i % nearbyHostiles.size] else primaryTarget
                    val offsetX = (i - 1.5f) * 0.16f
                    val offsetY = ((i % 2) - 0.5f) * 0.16f
                    host.spawnProjectile(
                        SurvivalProjectile(
                            id = host.nextEntityId(),
                            startX = originX + offsetX,
                            startY = originY + offsetY,
                            targetId = tgt.id,
                            damage = baseDamage * soloBonus,
                            isTesla = false,
                            colorHex = 0xFF9BF6FF,
                            isArrow = true,
                            radius = 5.5f,
                            speed = 14.5f,
                            isCrit = isCrit
                        )
                    )
                }
                host.playSfx("dart_hit")
            }

            TowerType.SOLAR_BEAM -> {
                host.spawnBeam(
                    points = listOf(originX to originY, primaryTarget.x to primaryTarget.y),
                    colorHex = 0xFFFFE066,
                    strokeWidth = 9f,
                    lifeSec = 0.24f
                )
                host.spawnRing(primaryTarget.x, primaryTarget.y, 1.15f, 0xFFFFF3B0, 0.25f)
                host.dealDamage(primaryTarget, baseDamage, "🔦-${baseDamage.toInt()}$critSuffix", 0xFFFFE066, isCrit)
                host.playSfx("player_attack")
            }

            TowerType.METEOR_MORTAR -> {
                host.spawnProjectile(
                    SurvivalProjectile(
                        id = host.nextEntityId(),
                        startX = originX,
                        startY = originY,
                        targetId = primaryTarget.id,
                        damage = baseDamage,
                        isTesla = false,
                        colorHex = 0xFFFF4D6D,
                        splashRadius = 2.4f,
                        isRocket = true,
                        isFlame = true,
                        radius = 9f,
                        speed = 10.5f,
                        isCrit = isCrit
                    )
                )
                host.playSfx("charlie_hit")
            }

            TowerType.SUSANOO -> {
                fireChainBeam(
                    host = host,
                    originX = originX,
                    originY = originY,
                    primary = primaryTarget,
                    baseDamage = baseDamage,
                    maxChains = 4,
                    chainRange = 4.6f,
                    beamColor = 0xFF64DFDF,
                    labelPrefix = "💠真伤",
                    isCrit = isCrit
                )
            }
        }
    }

    private fun fireChainBeam(
        host: SurvivalCombatHost,
        originX: Float,
        originY: Float,
        primary: SurvivalCreature,
        baseDamage: Float,
        maxChains: Int,
        chainRange: Float,
        beamColor: Long,
        labelPrefix: String,
        isCrit: Boolean
    ) {
        val hitChain = mutableListOf(primary)
        val hitIds = mutableSetOf(primary.id)
        var current = primary

        repeat((maxChains - 1).coerceAtLeast(0)) {
            val next = host.creatures
                .filter {
                    isTargetable(it, host.activeBoons) &&
                        it.id !in hitIds &&
                        hypot(it.x - current.x, it.y - current.y) <= chainRange
                }
                .minByOrNull { hypot(it.x - current.x, it.y - current.y) }
            if (next != null) {
                hitChain.add(next)
                hitIds.add(next.id)
                current = next
            }
        }

        val points = mutableListOf(originX to originY)
        hitChain.forEachIndexed { idx, target ->
            val dmg = baseDamage * (1f - idx * 0.1f).coerceAtLeast(0.55f)
            points.add(target.x to target.y)
            host.dealDamage(target, dmg, "$labelPrefix-${dmg.toInt()}${if (isCrit && idx == 0) "!" else ""}", beamColor, isCrit && idx == 0)
        }
        host.spawnBeam(points, beamColor, strokeWidth = 7f, lifeSec = 0.28f)
        host.playSfx("dart_hit")
    }

    /**
     * Triggers equipped main-mode MitamaSoul passive & on-hit skills whenever the player attacks.
     */
    fun triggerMitamaOnHitProcs(
        host: SurvivalCombatHost,
        equipped: List<MitamaSoul>,
        hitIndex: Int,
        originX: Float,
        originY: Float,
        target: SurvivalCreature,
        baseDamage: Float,
        isCrit: Boolean,
        reduceCooldownCallback: (Float) -> Unit
    ) {
        if (equipped.isEmpty() || target.hp <= 0f) return

        equipped.forEach { soul ->
            val mult = if (soul.isRadiant) 1.5f else 1.0f
            val set = soul.set
            when (set) {
                MitamaSet.COMP_SWORD -> if (hitIndex % 2 == 0) {
                    host.dealDamage(target, baseDamage * 0.9f, "⚔️锋芒-${(baseDamage * 0.9f).toInt()}", 0xFFF59E0B)
                }
                MitamaSet.COMP_BOW -> if (Random.nextFloat() < 0.28f) {
                    host.spawnProjectile(
                        SurvivalProjectile(host.nextEntityId(), originX, originY, targetId = target.id, damage = baseDamage * 0.65f, isTesla = false, colorHex = 0xFF10B981, isArrow = true, speed = 13f)
                    )
                }
                MitamaSet.COMP_ROD -> {
                    host.spawnRing(target.x, target.y, 1.1f, 0xFF8B5CF6, 0.24f)
                    splashAround(host, target, 1.1f, baseDamage * 0.4f, "🪄星弹", 0xFF8B5CF6)
                }
                MitamaSet.COMP_GLOVE -> if (Random.nextFloat() < 0.28f) {
                    fireChainBeam(host, originX, originY, target, baseDamage * 0.55f, 2, 3.2f, 0xFFEC4899, "🥊火花", false)
                }
                MitamaSet.COMP_TEAR -> if (Random.nextFloat() < 0.25f) reduceCooldownCallback(0.5f)
                MitamaSet.COMP_BELT -> {
                    target.burnTimer = maxOf(target.burnTimer, 3.0f)
                    target.burnDps = maxOf(target.burnDps, baseDamage * 0.22f)
                }
                MitamaSet.COMP_ARMOR -> if (Random.nextFloat() < 0.25f) {
                    target.stunTimer = maxOf(target.stunTimer, 0.45f)
                }
                MitamaSet.COMP_SPATULA -> if (Random.nextFloat() < 0.25f) host.dropBonusLoot(target.x, target.y)

                MitamaSet.GIANT_SLAYER -> {
                    val pctDmg = (target.hp * 0.055f * mult).coerceIn(8f, 180f)
                    host.dealDamage(target, pctDmg, "🩸末世-${pctDmg.toInt()}", 0xFFE53935)
                }
                MitamaSet.STATIKK_SHIV -> if (hitIndex % (if (soul.isRadiant) 1 else 2) == 0) {
                    fireChainBeam(host, originX, originY, target, baseDamage * 1.15f * mult, if (soul.isRadiant) 5 else 4, 4.0f, 0xFF00B4D8, "⚡电刀", false)
                }
                MitamaSet.RABADON -> if (hitIndex % (if (soul.isRadiant) 1 else 2) == 0) {
                    host.spawnRing(target.x, target.y, 1.9f, 0xFF7C3AED, 0.34f)
                    splashAround(host, target, 1.9f, baseDamage * 1.45f * mult, "🔮回响", 0xFF7C3AED)
                }
                MitamaSet.INFINITY_EDGE -> if (hitIndex % (if (soul.isRadiant) 2 else 3) == 0) {
                    val burst = baseDamage * 2.4f * mult
                    host.spawnRing(target.x, target.y, 1.55f, 0xFFFFA000, 0.32f)
                    host.dealDamage(target, burst, "🗡️天罚-${burst.toInt()}", 0xFFFFA000, true)
                    splashAround(host, target, 1.55f, burst * 0.65f, "天罚溅射", 0xFFFFA000)
                }
                MitamaSet.GUINSOO -> if (hitIndex % (if (soul.isRadiant) 2 else 3) == 0) {
                    repeat(if (soul.isRadiant) 3 else 2) {
                        host.dealDamage(target, baseDamage * 0.85f * mult, "🔥幻影-${(baseDamage * 0.85f * mult).toInt()}", 0xFFFF5722)
                    }
                }
                MitamaSet.JEWELED_GAUNTLET -> {
                    val bonus = baseDamage * 0.55f * mult
                    host.dealDamage(target, bonus, "💎冥火-${bonus.toInt()}", 0xFFAB47BC)
                }
                MitamaSet.SHOJIN -> if (Random.nextFloat() < (if (soul.isRadiant) 0.6f else 0.4f)) {
                    reduceCooldownCallback(0.45f)
                    host.dealDamage(target, baseDamage * 0.95f * mult, "🔱青龙-${(baseDamage * 0.95f * mult).toInt()}", 0xFF29B6F6)
                }
                MitamaSet.LAST_WHISPER -> if (hitIndex % (if (soul.isRadiant) 1 else 2) == 0) {
                    val dmg = baseDamage * 1.65f * mult
                    host.dealDamage(target, dmg, "🎯狙击-${dmg.toInt()}", 0xFFFB7185, true)
                }
                MitamaSet.BLOOD_GOLD -> if (Random.nextFloat() < 0.30f) {
                    host.dropBonusLoot(target.x, target.y)
                }
                MitamaSet.MORELLO -> {
                    target.burnTimer = 5.0f
                    target.burnDps = maxOf(target.burnDps, baseDamage * 0.35f * mult)
                    host.spawnRing(target.x, target.y, 1.45f, 0xFFEF4444, 0.28f)
                    splashAround(host, target, 1.45f, baseDamage * 0.35f, "📕灼烧", 0xFFEF4444)
                }
                MitamaSet.BLUE_BUFF -> if (hitIndex % 2 == 0) {
                    reduceCooldownCallback(if (soul.isRadiant) 0.8f else 0.65f)
                    val count = if (soul.isRadiant) 3 else 2
                    repeat(count) {
                        host.spawnProjectile(
                            SurvivalProjectile(host.nextEntityId(), originX, originY, targetId = target.id, damage = baseDamage * 0.85f, isTesla = false, colorHex = 0xFF2563EB, isStar = true, speed = 13f)
                        )
                    }
                }
                MitamaSet.HURRICANE -> {
                    val extras = host.creatures
                        .filter { it.id != target.id && isTargetable(it, host.activeBoons) && hypot(it.x - originX, it.y - originY) <= 7.5f }
                        .take(if (soul.isRadiant) 3 else 2)
                    extras.forEach { ex ->
                        host.spawnProjectile(
                            SurvivalProjectile(host.nextEntityId(), originX, originY, targetId = ex.id, damage = baseDamage * 0.65f * mult, isTesla = false, colorHex = 0xFF14B8A6, isArrow = true, speed = 13.5f)
                        )
                    }
                }
                MitamaSet.FROZEN_HEART -> if (hitIndex % (if (soul.isRadiant) 1 else 2) == 0) {
                    host.spawnRing(target.x, target.y, 2.0f, 0xFF0EA5E9, 0.34f)
                    host.creatures.toList().filter {
                        isTargetable(it, host.activeBoons) && hypot(it.x - target.x, it.y - target.y) <= 2.0f
                    }.forEach { c ->
                        c.stunTimer = maxOf(c.stunTimer, if (soul.isRadiant) 0.9f else 0.55f)
                        host.dealDamage(c, baseDamage * 0.65f, "❄️冰心", 0xFF0EA5E9)
                    }
                }
                MitamaSet.SPATULA_CROWN -> if (hitIndex % (if (soul.isRadiant) 2 else 3) == 0) {
                    val dmg = baseDamage * 2.1f * mult
                    target.stunTimer = maxOf(target.stunTimer, 0.7f)
                    host.spawnBeam(listOf(target.x to (target.y - 4f), target.x to target.y), 0xFFFFB703, strokeWidth = 9f, lifeSec = 0.32f)
                    host.dealDamage(target, dmg, "👑天雷-${dmg.toInt()}", 0xFFFFB703, true)
                }
                MitamaSet.THIEVES_GLOVES -> {
                    when (Random.nextInt(4)) {
                        0 -> fireChainBeam(host, originX, originY, target, baseDamage * 1.1f * mult, 3, 3.8f, 0xFFDB2777, "🧤雷击", false)
                        1 -> {
                            target.stunTimer = maxOf(target.stunTimer, 0.75f)
                            host.spawnRing(target.x, target.y, 1.8f, 0xFF48CAE4, 0.3f)
                        }
                        2 -> {
                            target.burnTimer = 4.0f
                            target.burnDps = maxOf(target.burnDps, baseDamage * 0.45f)
                        }
                        else -> host.dropBonusLoot(target.x, target.y)
                    }
                }
                MitamaSet.CRIT_CONVERTER -> if (isCrit) {
                    val bonus = baseDamage * 0.45f * mult
                    host.dealDamage(target, bonus, "💢溢暴-${bonus.toInt()}", 0xFFE11D48, true)
                }
                MitamaSet.SUNFIRE_AURA -> Unit // Handled passively every 2.2s in SurvivalEngine!
            }
        }
    }

    private fun splashAround(
        host: SurvivalCombatHost,
        center: SurvivalCreature,
        radius: Float,
        dmg: Float,
        label: String,
        colorHex: Long
    ) {
        host.creatures.toList()
            .filter { it.id != center.id && isTargetable(it, host.activeBoons) && hypot(it.x - center.x, it.y - center.y) <= radius }
            .forEach { host.dealDamage(it, dmg, "$label-${dmg.toInt()}", colorHex) }
    }
}
