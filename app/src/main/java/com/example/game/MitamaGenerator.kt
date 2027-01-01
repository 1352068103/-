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
        guaranteedHigh: Boolean = false,
        forceComponent: Boolean = false
    ): MitamaSoul {
        val item = forcedSet ?: when {
            forceComponent -> MitamaSet.COMPONENTS.random()
            forcedRarity == MitamaRarity.MYTHIC || guaranteedHigh -> MitamaSet.COMPLETED.random()
            Random.nextFloat() < (0.15f + wave / 240f).coerceAtMost(0.40f) -> MitamaSet.COMPLETED.random()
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
            mainType = mainStatFor(item),
            mainBaseValue = when (rarity) {
                MitamaRarity.COMMON -> 0.025f
                MitamaRarity.FINE -> 0.035f
                MitamaRarity.RARE -> 0.045f
                MitamaRarity.EPIC -> 0.055f
                MitamaRarity.MYTHIC -> 0.065f
            },
            substats = emptyList(),
            equippedTowerId = null,
            locked = false
        )
    }

    private fun mainStatFor(item: MitamaSet): MitamaStatType = when (item) {
        MitamaSet.COMP_SWORD, MitamaSet.GIANT_SLAYER, MitamaSet.INFINITY_EDGE -> MitamaStatType.ATK_PCT
        MitamaSet.COMP_BOW, MitamaSet.STATIKK_SHIV, MitamaSet.GUINSOO, MitamaSet.BLUE_BUFF, MitamaSet.HURRICANE -> MitamaStatType.ATK_SPD
        MitamaSet.COMP_ROD, MitamaSet.RABADON, MitamaSet.MORELLO -> MitamaStatType.EFFECT_HIT
        MitamaSet.COMP_GLOVE, MitamaSet.JEWELED_GAUNTLET, MitamaSet.CRIT_CONVERTER -> MitamaStatType.CRIT_DMG
        MitamaSet.COMP_TEAR, MitamaSet.SHOJIN -> MitamaStatType.RANGE_PCT
        MitamaSet.COMP_BELT, MitamaSet.BLOOD_GOLD -> MitamaStatType.GOLD_BONUS
        MitamaSet.COMP_ARMOR, MitamaSet.FROZEN_HEART -> MitamaStatType.PIERCE
        MitamaSet.COMP_SPATULA, MitamaSet.SPATULA_CROWN -> MitamaStatType.AURA_AMP
        MitamaSet.LAST_WHISPER -> MitamaStatType.PIERCE
        MitamaSet.SUNFIRE_AURA -> MitamaStatType.AURA_AMP
        MitamaSet.THIEVES_GLOVES -> MitamaStatType.CRIT_RATE
    }

    fun craft(a: MitamaSoul, b: MitamaSoul): MitamaSoul? {
        val resultSet = combine(a.set, b.set) ?: return null
        val radiantChance = if (a.rarity == MitamaRarity.FINE && b.rarity == MitamaRarity.FINE) 0.14f else 0.06f
        val rarity = if (Random.nextFloat() < radiantChance) MitamaRarity.MYTHIC else MitamaRarity.EPIC
        return generate(forcedSet = resultSet, forcedRarity = rarity)
    }

    /**
     * Starter bundle so players immediately feel skill-based equipment (电刀/回响/末世 crafting)!
     */
    fun generateStarterSouls(): List<MitamaSoul> {
        return listOf(
            generate(forcedSet = MitamaSet.STATIKK_SHIV, forcedSlot = 1, forcedRarity = MitamaRarity.EPIC),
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
        val equipped = souls.take(3)
        val radiantCount = equipped.count { it.isRadiant }
        val itemSets = equipped.map { it.set }
        fun value(type: MitamaStatType): Float = equipped.sumOf { soul ->
            (if (soul.mainType == type) soul.mainValue.toDouble() else 0.0) +
                soul.substats.filter { it.type == type }.sumOf { it.value.toDouble() }
        }.toFloat()
        return ComputedMitamaBonus(
            atkFlat = 0.0,
            atkPct = value(MitamaStatType.ATK_PCT).coerceAtMost(0.35f),
            atkSpdPct = value(MitamaStatType.ATK_SPD).coerceAtMost(0.25f),
            critRate = value(MitamaStatType.CRIT_RATE).coerceAtMost(0.25f),
            critDmg = value(MitamaStatType.CRIT_DMG).coerceAtMost(0.45f),
            pierce = value(MitamaStatType.PIERCE).coerceAtMost(0.25f),
            rangePct = value(MitamaStatType.RANGE_PCT).coerceAtMost(0.18f),
            auraAmp = value(MitamaStatType.AURA_AMP).coerceAtMost(0.25f),
            effectHit = value(MitamaStatType.EFFECT_HIT).coerceAtMost(0.20f),
            goldBonus = value(MitamaStatType.GOLD_BONUS).coerceAtMost(0.25f),
            activeTwoSets = itemSets,
            activeFourSet = itemSets.firstOrNull { !it.isComponent },
            radiantCount = radiantCount
        )
    }
}
