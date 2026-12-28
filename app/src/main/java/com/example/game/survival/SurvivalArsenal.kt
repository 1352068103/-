package com.example.game.survival

import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.MitamaStatType
import com.example.game.TowerType

/**
 * Deployed classic TD tower placed inside Don't Starve Survival Mode.
 */
data class SurvivalTower(
    val id: Long,
    val type: TowerType,
    var x: Float,
    var y: Float,
    var attackCooldown: Float = 0f,
    var attackCount: Int = 0,
    var chargeBonus: Float = 0f
)

/**
 * Expanding radial visual effect (explosion, frost nova, solar pulse, poison cloud, sunfire).
 */
data class SurvivalRingEffect(
    val id: Long,
    val x: Float,
    val y: Float,
    val maxRadiusTiles: Float,
    val colorHex: Long,
    var lifeSec: Float = 0.36f,
    val maxLifeSec: Float = 0.36f
)

/**
 * Aggregated stat modifiers contributed by equipped main-mode MitamaSoul gear in Survival Mode.
 */
data class SurvivalGearStats(
    val atkFlat: Float = 0f,
    val atkPct: Float = 0f,
    val atkSpdPct: Float = 0f,
    val critRate: Float = 0.05f,
    val critDmg: Float = 1.5f,
    val rangePct: Float = 0f,
    val defenseBonus: Float = 0f,
    val goldBonus: Float = 0f
) {
    fun damageMultiplier(): Float = (1f + atkPct).coerceAtLeast(0.5f)
    fun cooldownMultiplier(): Float = (1f / (1f + atkSpdPct.coerceAtLeast(-0.5f))).coerceIn(0.32f, 1.8f)
}

/**
 * Recipe definitions bridging main-mode TD weapons (TowerType) and Mitama gear (MitamaSet)
 * into Don't Starve Survival Mode.
 */
object SurvivalArsenalCatalog {
    const val MAX_EQUIPPED_MITAMA = 3

    fun deployCostFor(type: TowerType): Map<SurvivalItemType, Int> = when (type) {
        TowerType.KUNAI -> mapOf(SurvivalItemType.LOGS to 2, SurvivalItemType.FLINT to 2)
        TowerType.FROST_ORB -> mapOf(SurvivalItemType.LOGS to 2, SurvivalItemType.ROCKS to 2)
        TowerType.TALISMAN -> mapOf(SurvivalItemType.TWIGS to 2, SurvivalItemType.FLINT to 2, SurvivalItemType.GOLD_NUGGET to 1)
        TowerType.POISON_LANTERN -> mapOf(SurvivalItemType.LOGS to 2, SurvivalItemType.GLOW_SPORE to 1, SurvivalItemType.BERRIES to 1)
        TowerType.FLAME_CANNON -> mapOf(SurvivalItemType.LOGS to 3, SurvivalItemType.FLINT to 3)
        TowerType.ARMOR_BREAKER -> mapOf(SurvivalItemType.LOGS to 2, SurvivalItemType.ROCKS to 3, SurvivalItemType.FLINT to 2)
        TowerType.LUCKY_CAT -> mapOf(SurvivalItemType.LOGS to 2, SurvivalItemType.GOLD_NUGGET to 1)
        TowerType.LIGHTNING_PILLAR -> mapOf(SurvivalItemType.IRON_ORE to 2, SurvivalItemType.GOLD_NUGGET to 1, SurvivalItemType.FLINT to 2)
        TowerType.GALE_FAN -> mapOf(SurvivalItemType.PETALS to 3, SurvivalItemType.GOLD_NUGGET to 1, SurvivalItemType.LOGS to 2)
        TowerType.BLIZZARD -> mapOf(SurvivalItemType.ICE_CRYSTAL to 2, SurvivalItemType.ROCKS to 2)
        TowerType.FOXFIRE -> mapOf(SurvivalItemType.LOGS to 3, SurvivalItemType.IRON_ORE to 2, SurvivalItemType.TWIGS to 2)
        TowerType.SOLAR_BEAM -> mapOf(SurvivalItemType.GOLD_NUGGET to 2, SurvivalItemType.IRON_ORE to 2, SurvivalItemType.FLINT to 2)
        TowerType.METEOR_MORTAR -> mapOf(SurvivalItemType.IRON_ORE to 3, SurvivalItemType.ROCKS to 3, SurvivalItemType.GOLD_NUGGET to 2)
        TowerType.SUSANOO -> mapOf(SurvivalItemType.OBSIDIAN to 2, SurvivalItemType.IRON_ORE to 2, SurvivalItemType.NIGHTMARE_FUEL to 1)
    }

    /**
     * Survival-mode forgeable Mitama completed equipment recipes (so players can also craft gear on the fly).
     */
    fun forgeCostFor(set: MitamaSet): Map<SurvivalItemType, Int> = when (set) {
        MitamaSet.COMP_SWORD, MitamaSet.COMP_BOW, MitamaSet.COMP_ROD,
        MitamaSet.COMP_GLOVE, MitamaSet.COMP_TEAR, MitamaSet.COMP_BELT,
        MitamaSet.COMP_ARMOR -> mapOf(SurvivalItemType.FLINT to 2, SurvivalItemType.LOGS to 2)
        MitamaSet.COMP_SPATULA -> mapOf(SurvivalItemType.GOLD_NUGGET to 2, SurvivalItemType.IRON_ORE to 1)
        MitamaSet.SPATULA_CROWN -> mapOf(SurvivalItemType.OBSIDIAN to 2, SurvivalItemType.GOLD_NUGGET to 3, SurvivalItemType.NIGHTMARE_FUEL to 1)
        MitamaSet.SUNFIRE_AURA, MitamaSet.FROZEN_HEART -> mapOf(SurvivalItemType.IRON_ORE to 3, SurvivalItemType.GOLD_NUGGET to 1)
        MitamaSet.INFINITY_EDGE, MitamaSet.GIANT_SLAYER, MitamaSet.LAST_WHISPER ->
            mapOf(SurvivalItemType.IRON_ORE to 3, SurvivalItemType.FLINT to 3, SurvivalItemType.GOLD_NUGGET to 1)
        MitamaSet.RABADON, MitamaSet.STATIKK_SHIV, MitamaSet.BLUE_BUFF, MitamaSet.GUINSOO ->
            mapOf(SurvivalItemType.GOLD_NUGGET to 2, SurvivalItemType.IRON_ORE to 2, SurvivalItemType.NIGHTMARE_FUEL to 1)
        else -> mapOf(SurvivalItemType.IRON_ORE to 2, SurvivalItemType.GOLD_NUGGET to 2)
    }

    fun handheldDamageFor(type: TowerType): Float = when (type) {
        TowerType.KUNAI -> 26f
        TowerType.TALISMAN -> 32f
        TowerType.FROST_ORB -> 24f
        TowerType.POISON_LANTERN -> 22f
        TowerType.ARMOR_BREAKER -> 46f
        TowerType.FLAME_CANNON -> 40f
        TowerType.GALE_FAN -> 26f
        TowerType.LUCKY_CAT -> 28f
        TowerType.LIGHTNING_PILLAR -> 42f
        TowerType.BLIZZARD -> 34f
        TowerType.FOXFIRE -> 24f // x4 homing arrows!
        TowerType.SOLAR_BEAM -> 54f
        TowerType.METEOR_MORTAR -> 108f
        TowerType.SUSANOO -> 96f
    }

    fun handheldCooldownFor(type: TowerType): Float = when (type) {
        TowerType.KUNAI -> 0.24f
        TowerType.TALISMAN -> 0.30f
        TowerType.FOXFIRE -> 0.42f
        TowerType.SOLAR_BEAM -> 0.32f
        TowerType.LIGHTNING_PILLAR -> 0.44f
        TowerType.FLAME_CANNON -> 0.48f
        TowerType.BLIZZARD -> 0.56f
        TowerType.POISON_LANTERN -> 0.42f
        TowerType.FROST_ORB -> 0.40f
        TowerType.ARMOR_BREAKER -> 0.46f
        TowerType.GALE_FAN -> 0.50f
        TowerType.LUCKY_CAT -> 0.36f
        TowerType.METEOR_MORTAR -> 0.85f
        TowerType.SUSANOO -> 0.72f
    }

    fun handheldRangeFor(type: TowerType): Float = when (type) {
        TowerType.METEOR_MORTAR -> 9.0f
        TowerType.SUSANOO -> 8.2f
        TowerType.SOLAR_BEAM -> 7.6f
        TowerType.FOXFIRE, TowerType.TALISMAN, TowerType.LIGHTNING_PILLAR -> 7.2f
        TowerType.ARMOR_BREAKER, TowerType.POISON_LANTERN, TowerType.FROST_ORB, TowerType.FLAME_CANNON -> 6.4f
        TowerType.BLIZZARD, TowerType.GALE_FAN -> 4.8f
        else -> 6.2f
    }

    fun towerRoleLabel(type: TowerType): String = when (type) {
        TowerType.KUNAI -> "连击机枪"
        TowerType.TALISMAN -> "弹射追星"
        TowerType.FLAME_CANNON -> "灼烧火海"
        TowerType.LIGHTNING_PILLAR -> "6链雷电"
        TowerType.FOXFIRE -> "4连必中箭"
        TowerType.SOLAR_BEAM -> "熔甲激光"
        TowerType.METEOR_MORTAR -> "超距火箭炮"
        TowerType.SUSANOO -> "真伤轨道炮"
        TowerType.FROST_ORB -> "泥沼击退"
        TowerType.POISON_LANTERN -> "剧毒重伤"
        TowerType.ARMOR_BREAKER -> "破甲眩晕"
        TowerType.BLIZZARD -> "冰冻脉冲"
        TowerType.GALE_FAN -> "太阳光环"
        TowerType.LUCKY_CAT -> "暴击悬赏"
    }

    fun emojiForTower(type: TowerType): String = when (type) {
        TowerType.KUNAI -> "🔫"
        TowerType.TALISMAN -> "⭐"
        TowerType.FLAME_CANNON -> "🔥"
        TowerType.LIGHTNING_PILLAR -> "⚡"
        TowerType.FOXFIRE -> "🏹"
        TowerType.SOLAR_BEAM -> "🔦"
        TowerType.METEOR_MORTAR -> "🚀"
        TowerType.SUSANOO -> "💠"
        TowerType.FROST_ORB -> "🟤"
        TowerType.POISON_LANTERN -> "☠️"
        TowerType.ARMOR_BREAKER -> "🐟"
        TowerType.BLIZZARD -> "❄️"
        TowerType.GALE_FAN -> "🌻"
        TowerType.LUCKY_CAT -> "🐱"
    }

    fun computeGearStats(equipped: List<MitamaSoul>): SurvivalGearStats {
        var atkFlat = 0f
        var atkPct = 0f
        var atkSpdPct = 0f
        var critRate = 0.05f
        var critDmg = 1.5f
        var rangePct = 0f
        var goldBonus = 0f
        var defenseBonus = 0f

        fun applyStat(stat: MitamaStatType, value: Float) {
            when (stat) {
                MitamaStatType.ATK_FLAT -> atkFlat += value * 0.45f
                MitamaStatType.ATK_PCT -> atkPct += value
                MitamaStatType.ATK_SPD -> atkSpdPct += value
                MitamaStatType.CRIT_RATE -> critRate += value
                MitamaStatType.CRIT_DMG -> critDmg += value
                MitamaStatType.RANGE_PCT -> rangePct += value
                MitamaStatType.GOLD_BONUS -> goldBonus += value
                MitamaStatType.PIERCE -> atkPct += value * 0.5f
                MitamaStatType.AURA_AMP -> atkPct += value * 0.35f
                MitamaStatType.EFFECT_HIT -> critRate += value * 0.25f
            }
        }

        equipped.forEach { soul ->
            applyStat(soul.mainType, soul.mainValue)
            soul.substats.forEach { applyStat(it.type, it.value) }
            // Completed gear & defense sets provide extra toughness
            when (soul.set) {
                MitamaSet.SUNFIRE_AURA, MitamaSet.FROZEN_HEART -> defenseBonus += if (soul.isRadiant) 0.28f else 0.20f
                MitamaSet.COMP_ARMOR -> defenseBonus += 0.10f
                MitamaSet.SPATULA_CROWN -> {
                    atkPct += if (soul.isRadiant) 0.28f else 0.18f
                    defenseBonus += 0.12f
                }
                else -> if (!soul.set.isComponent) atkPct += if (soul.isRadiant) 0.18f else 0.10f
            }
        }

        // Convert excess crit rate above 100% into attack% if Crit Converter is equipped
        if (equipped.any { it.set == MitamaSet.CRIT_CONVERTER } && critRate > 1.0f) {
            val overflowPct = (critRate - 1.0f) * 100f
            val ratio = if (equipped.any { it.set == MitamaSet.CRIT_CONVERTER && it.isRadiant }) 0.045f else 0.03f
            atkPct += overflowPct * ratio
        }

        return SurvivalGearStats(
            atkFlat = atkFlat,
            atkPct = atkPct,
            atkSpdPct = atkSpdPct,
            critRate = critRate.coerceIn(0f, 1.0f),
            critDmg = critDmg.coerceAtLeast(1.2f),
            rangePct = rangePct.coerceIn(0f, 0.7f),
            defenseBonus = defenseBonus.coerceIn(0f, 0.65f),
            goldBonus = goldBonus.coerceIn(0f, 1.2f)
        )
    }

    /** Create a forged Survival-run MitamaSoul from a catalog MitamaSet. */
    fun createForgedSoul(set: MitamaSet, idSeed: Long): MitamaSoul {
        val rarity = if (set.isComponent) com.example.game.MitamaRarity.FINE else com.example.game.MitamaRarity.EPIC
        val (mainType, mainBaseValue) = when (set) {
            MitamaSet.SUNFIRE_AURA, MitamaSet.FROZEN_HEART, MitamaSet.COMP_ARMOR ->
                MitamaStatType.ATK_PCT to 0.18f
            MitamaSet.STATIKK_SHIV, MitamaSet.BLUE_BUFF, MitamaSet.GUINSOO, MitamaSet.COMP_BOW ->
                MitamaStatType.ATK_SPD to 0.22f
            MitamaSet.INFINITY_EDGE, MitamaSet.CRIT_CONVERTER, MitamaSet.COMP_GLOVE ->
                MitamaStatType.CRIT_RATE to 0.24f
            else -> MitamaStatType.ATK_PCT to 0.26f
        }
        val substats = if (set.isComponent) {
            listOf(com.example.game.MitamaSubStat(MitamaStatType.ATK_FLAT, 12f))
        } else {
            listOf(
                com.example.game.MitamaSubStat(MitamaStatType.ATK_FLAT, 28f),
                com.example.game.MitamaSubStat(MitamaStatType.CRIT_DMG, 0.24f)
            )
        }
        return MitamaSoul(
            id = "surv_forge_${set.id}_$idSeed",
            set = set,
            slot = 1,
            rarity = rarity,
            level = 1,
            mainType = mainType,
            mainBaseValue = mainBaseValue,
            substats = substats
        )
    }
}
