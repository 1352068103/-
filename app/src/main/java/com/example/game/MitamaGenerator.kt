package com.example.game

import java.util.UUID
import kotlin.random.Random

/**
 * Golden Spatula / TFT-style Equipment Generator & 2-into-1 Crafting Engine.
 * Zero execute/instant-kill runes!
 */
object MitamaGenerator {

    fun combine(a: MitamaSet, b: MitamaSet): MitamaSet? {
        if (!a.isComponent || !b.isComponent) return null
        if (a == MitamaSet.COMP_SPATULA || b == MitamaSet.COMP_SPATULA) {
            return MitamaSet.SPATULA_CROWN
        }
        val pair = setOf(a.id, b.id)
        return MitamaSet.COMPLETED.firstOrNull { item ->
            val ra = item.recipeA
            val rb = item.recipeB
            if (ra == null || rb == null) false
            else {
                if (ra == rb) a.id == ra && b.id == rb
                else setOf(ra, rb) == pair
            }
        } ?: MitamaSet.THIEVES_GLOVES
    }

    fun generate(
        wave: Int = 1,
        forcedSet: MitamaSet? = null,
        forcedSlot: Int? = null,
        forcedRarity: MitamaRarity? = null,
        guaranteedHigh: Boolean = false
    ): MitamaSoul {
        val item = forcedSet ?: when {
            forcedRarity == MitamaRarity.MYTHIC || guaranteedHigh -> MitamaSet.COMPLETED.random()
            Random.nextFloat() < (0.28f + wave / 160f).coerceAtMost(0.55f) -> MitamaSet.COMPLETED.random()
            else -> MitamaSet.COMPONENTS.random()
        }
        val rarity = when {
            forcedRarity != null -> if (item.isComponent && forcedRarity == MitamaRarity.MYTHIC) MitamaRarity.FINE else forcedRarity
            item.isComponent -> if (Random.nextFloat() < 0.25f) MitamaRarity.FINE else MitamaRarity.COMMON
            guaranteedHigh -> if (Random.nextFloat() < 0.26f) MitamaRarity.MYTHIC else MitamaRarity.EPIC
            else -> if (Random.nextFloat() < (0.08f + wave / 180f).coerceAtMost(0.24f)) MitamaRarity.MYTHIC else MitamaRarity.EPIC
        }
        val slot = (forcedSlot ?: 1).coerceIn(1, 3)

        return MitamaSoul(
            id = UUID.randomUUID().toString(),
            set = item,
            slot = slot,
            rarity = rarity,
            level = 0,
            mainType = if (item.atkPct >= item.atkSpd) MitamaStatType.ATK_PCT else MitamaStatType.ATK_SPD,
            mainBaseValue = maxOf(item.atkPct, item.atkSpd, item.critRate, item.pierce, item.rangePct, 0.08f),
            substats = emptyList(),
            equippedTowerId = null,
            locked = false
        )
    }

    fun craft(a: MitamaSoul, b: MitamaSoul): MitamaSoul? {
        val resultSet = combine(a.set, b.set) ?: return null
        val radiantChance = if (a.rarity == MitamaRarity.FINE && b.rarity == MitamaRarity.FINE) 0.14f else 0.06f
        val rarity = if (Random.nextFloat() < radiantChance) MitamaRarity.MYTHIC else MitamaRarity.EPIC
        return generate(forcedSet = resultSet, forcedRarity = rarity)
    }

    /**
     * Starter bundle so players immediately feel 金铲铲之战 equipment crafting & 3-slot gearing!
     */
    fun generateStarterSouls(): List<MitamaSoul> {
        return listOf(
            generate(forcedSet = MitamaSet.INFINITY_EDGE, forcedSlot = 1, forcedRarity = MitamaRarity.EPIC),
            generate(forcedSet = MitamaSet.COMP_SWORD, forcedSlot = 2, forcedRarity = MitamaRarity.FINE),
            generate(forcedSet = MitamaSet.COMP_BOW, forcedSlot = 3, forcedRarity = MitamaRarity.COMMON),
            generate(forcedSet = MitamaSet.COMP_ROD, forcedSlot = 1, forcedRarity = MitamaRarity.COMMON),
            generate(forcedSet = MitamaSet.COMP_GLOVE, forcedSlot = 2, forcedRarity = MitamaRarity.COMMON),
            generate(forcedSet = MitamaSet.COMP_SPATULA, forcedSlot = 3, forcedRarity = MitamaRarity.FINE)
        )
    }

    fun enhance(soul: MitamaSoul): MitamaSoul {
        // Upgrade a completed item directly into Radiant tier (光明至臻)!
        if (soul.set.isComponent || soul.rarity == MitamaRarity.MYTHIC) return soul
        return soul.copy(rarity = MitamaRarity.MYTHIC, level = 1)
    }

    fun computeBonus(souls: List<MitamaSoul>): ComputedMitamaBonus {
        var atkPct = 0f
        var atkSpd = 0f
        var critRate = 0f
        var critDmg = 0f
        var pierce = 0f
        var rangePct = 0f
        var auraAmp = 0f
        var goldBonus = 0f
        var radiantCount = 0

        souls.take(3).forEach { soul ->
            val mult = soul.tierMultiplier
            if (soul.isRadiant) radiantCount++
            val item = soul.set
            atkPct += item.atkPct * mult
            atkSpd += item.atkSpd * mult
            critRate += item.critRate * mult
            critDmg += item.critDmg * mult
            pierce += item.pierce * mult
            rangePct += item.rangePct * mult
            auraAmp += item.auraAmp * mult
            goldBonus += item.goldBonus * mult
        }

        val itemSets = souls.take(3).map { it.set }
        return ComputedMitamaBonus(
            atkFlat = 0.0,
            atkPct = atkPct,
            atkSpdPct = atkSpd,
            critRate = critRate,
            critDmg = critDmg,
            pierce = pierce,
            rangePct = rangePct,
            auraAmp = auraAmp,
            effectHit = 0f,
            goldBonus = goldBonus,
            activeTwoSets = itemSets,
            activeFourSet = itemSets.firstOrNull { !it.isComponent },
            radiantCount = radiantCount
        )
    }
}
