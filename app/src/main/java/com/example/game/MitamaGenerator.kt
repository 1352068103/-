package com.example.game

import java.util.UUID
import kotlin.random.Random

object MitamaGenerator {

    private val subStatPool = listOf(
        MitamaStatType.ATK_FLAT,
        MitamaStatType.ATK_PCT,
        MitamaStatType.ATK_SPD,
        MitamaStatType.CRIT_RATE,
        MitamaStatType.CRIT_DMG,
        MitamaStatType.PIERCE,
        MitamaStatType.RANGE_PCT,
        MitamaStatType.AURA_AMP,
        MitamaStatType.EFFECT_HIT,
        MitamaStatType.GOLD_BONUS
    )

    private fun mainStatForSlot(slot: Int): Pair<MitamaStatType, Float> = when (slot) {
        1 -> MitamaStatType.ATK_FLAT to 14f
        2 -> when (Random.nextInt(3)) {
            0 -> MitamaStatType.ATK_PCT to 0.08f
            1 -> MitamaStatType.ATK_SPD to 0.075f
            else -> MitamaStatType.GOLD_BONUS to 0.055f
        }
        3 -> MitamaStatType.PIERCE to 0.07f
        4 -> when (Random.nextInt(3)) {
            0 -> MitamaStatType.ATK_PCT to 0.085f
            1 -> MitamaStatType.EFFECT_HIT to 0.09f
            else -> MitamaStatType.AURA_AMP to 0.08f
        }
        5 -> MitamaStatType.RANGE_PCT to 0.055f
        6 -> when (Random.nextInt(3)) {
            0 -> MitamaStatType.CRIT_RATE to 0.075f
            1 -> MitamaStatType.CRIT_DMG to 0.14f
            else -> MitamaStatType.ATK_PCT to 0.09f
        }
        else -> MitamaStatType.ATK_PCT to 0.07f
    }

    private fun rollSubValue(type: MitamaStatType, rarity: MitamaRarity): Float {
        val base = when (type) {
            MitamaStatType.ATK_FLAT -> Random.nextFloat() * 6f + 4f
            MitamaStatType.ATK_PCT -> Random.nextFloat() * 0.025f + 0.02f
            MitamaStatType.ATK_SPD -> Random.nextFloat() * 0.022f + 0.018f
            MitamaStatType.CRIT_RATE -> Random.nextFloat() * 0.02f + 0.015f
            MitamaStatType.CRIT_DMG -> Random.nextFloat() * 0.04f + 0.03f
            MitamaStatType.PIERCE -> Random.nextFloat() * 0.025f + 0.02f
            MitamaStatType.RANGE_PCT -> Random.nextFloat() * 0.018f + 0.012f
            MitamaStatType.AURA_AMP -> Random.nextFloat() * 0.025f + 0.018f
            MitamaStatType.EFFECT_HIT -> Random.nextFloat() * 0.028f + 0.02f
            MitamaStatType.GOLD_BONUS -> Random.nextFloat() * 0.018f + 0.012f
        }
        return base * rarity.subMultiplier
    }

    fun rollRarityForWave(wave: Int, guaranteedHigh: Boolean = false): MitamaRarity {
        val roll = Random.nextFloat()
        val mythicBoost = (wave / 120f).coerceAtMost(0.18f)
        val epicBoost = (wave / 60f).coerceAtMost(0.28f)
        if (guaranteedHigh) {
            return when {
                roll < 0.16f + mythicBoost -> MitamaRarity.MYTHIC
                roll < 0.56f + epicBoost -> MitamaRarity.EPIC
                else -> MitamaRarity.RARE
            }
        }
        return when {
            roll < 0.04f + mythicBoost -> MitamaRarity.MYTHIC
            roll < 0.18f + epicBoost -> MitamaRarity.EPIC
            roll < 0.45f -> MitamaRarity.RARE
            roll < 0.78f -> MitamaRarity.FINE
            else -> MitamaRarity.COMMON
        }
    }

    fun generate(
        wave: Int = 1,
        forcedSet: MitamaSet? = null,
        forcedSlot: Int? = null,
        forcedRarity: MitamaRarity? = null,
        guaranteedHigh: Boolean = false
    ): MitamaSoul {
        val set = forcedSet ?: MitamaSet.entries.random()
        val slot = forcedSlot ?: Random.nextInt(1, 7)
        val rarity = forcedRarity ?: rollRarityForWave(wave, guaranteedHigh)
        val (mainType, baseVal) = mainStatForSlot(slot)
        val mainBase = baseVal * rarity.mainMultiplier

        val chosenTypes = subStatPool
            .filter { it != mainType }
            .shuffled()
            .take(rarity.subStatCount)
        val subs = chosenTypes.map { MitamaSubStat(it, rollSubValue(it, rarity)) }

        return MitamaSoul(
            id = UUID.randomUUID().toString(),
            set = set,
            slot = slot,
            rarity = rarity,
            level = 0,
            mainType = mainType,
            mainBaseValue = mainBase,
            substats = subs,
            equippedTowerId = null,
            locked = false
        )
    }

    /**
     * Generates a starter bundle of 6 souls (4pc 针女 + 2pc 破势) so players can immediately
     * experience Onmyoji Mitama set building on first launch!
     */
    fun generateStarterSouls(): List<MitamaSoul> {
        return listOf(
            generate(wave = 10, forcedSet = MitamaSet.SED_GIRL, forcedSlot = 1, forcedRarity = MitamaRarity.RARE),
            generate(wave = 10, forcedSet = MitamaSet.SED_GIRL, forcedSlot = 2, forcedRarity = MitamaRarity.FINE),
            generate(wave = 10, forcedSet = MitamaSet.SED_GIRL, forcedSlot = 3, forcedRarity = MitamaRarity.RARE),
            generate(wave = 10, forcedSet = MitamaSet.SED_GIRL, forcedSlot = 4, forcedRarity = MitamaRarity.EPIC),
            generate(wave = 10, forcedSet = MitamaSet.NURI, forcedSlot = 5, forcedRarity = MitamaRarity.FINE),
            generate(wave = 10, forcedSet = MitamaSet.NURI, forcedSlot = 6, forcedRarity = MitamaRarity.RARE)
        )
    }

    /**
     * Authentic Onmyoji +1..+15 enhancement:
     * Every level boosts main stat by +14%; every 3 levels (+3,+6,+9,+12,+15) adds a new substat
     * or upgrades a random existing substat!
     */
    fun enhance(soul: MitamaSoul): MitamaSoul {
        if (soul.level >= 15) return soul
        val newLevel = soul.level + 1
        var updatedSubs = soul.substats.toMutableList()
        if (newLevel % 3 == 0) {
            if (updatedSubs.size < 4) {
                val existingTypes = updatedSubs.map { it.type }.toSet() + soul.mainType
                val candidates = subStatPool.filterNot { it in existingTypes }
                val newType = (candidates.ifEmpty { subStatPool }).random()
                updatedSubs.add(MitamaSubStat(newType, rollSubValue(newType, soul.rarity)))
            } else {
                val idx = Random.nextInt(updatedSubs.size)
                val target = updatedSubs[idx]
                updatedSubs[idx] = target.copy(value = target.value + rollSubValue(target.type, soul.rarity))
            }
        }
        return soul.copy(level = newLevel, substats = updatedSubs)
    }

    fun computeBonus(souls: List<MitamaSoul>): ComputedMitamaBonus {
        var atkFlat = 0.0
        var atkPct = 0f
        var atkSpd = 0f
        var critRate = 0f
        var critDmg = 0f
        var pierce = 0f
        var rangePct = 0f
        var auraAmp = 0f
        var effectHit = 0f
        var goldBonus = 0f

        fun add(type: MitamaStatType, value: Float) {
            when (type) {
                MitamaStatType.ATK_FLAT -> atkFlat += value
                MitamaStatType.ATK_PCT -> atkPct += value
                MitamaStatType.ATK_SPD -> atkSpd += value
                MitamaStatType.CRIT_RATE -> critRate += value
                MitamaStatType.CRIT_DMG -> critDmg += value
                MitamaStatType.PIERCE -> pierce += value
                MitamaStatType.RANGE_PCT -> rangePct += value
                MitamaStatType.AURA_AMP -> auraAmp += value
                MitamaStatType.EFFECT_HIT -> effectHit += value
                MitamaStatType.GOLD_BONUS -> goldBonus += value
            }
        }

        souls.forEach { soul ->
            add(soul.mainType, soul.mainValue)
            soul.substats.forEach { add(it.type, it.value) }
        }

        val counts = souls.groupingBy { it.set }.eachCount()
        val twoSets = mutableListOf<MitamaSet>()
        var fourSet: MitamaSet? = null

        counts.forEach { (set, count) ->
            if (count >= 2) {
                twoSets.add(set)
                when (set) {
                    MitamaSet.SED_GIRL -> critRate += 0.12f
                    MitamaSet.SHADOW -> critRate += 0.12f
                    MitamaSet.WATCHER -> atkPct += 0.15f
                    MitamaSet.FORTUNE_CAT -> atkSpd += 0.10f
                    MitamaSet.CLAWS -> pierce += 0.15f
                    MitamaSet.KYOUKOTSU -> atkPct += 0.15f
                    MitamaSet.SNOW_SPIRIT -> effectHit += 0.15f
                    MitamaSet.SCARLET -> atkPct += 0.15f
                    MitamaSet.NURI -> auraAmp += 0.15f
                    MitamaSet.TOMB_GUARD -> critDmg += 0.22f
                }
            }
            if (count >= 4) {
                fourSet = set
            }
        }

        return ComputedMitamaBonus(
            atkFlat = atkFlat,
            atkPct = atkPct,
            atkSpdPct = atkSpd,
            critRate = critRate,
            critDmg = critDmg,
            pierce = pierce,
            rangePct = rangePct,
            auraAmp = auraAmp,
            effectHit = effectHit,
            goldBonus = goldBonus,
            activeTwoSets = twoSets,
            activeFourSet = fourSet
        )
    }
}
