package com.example.game

import com.example.data.PlayerProfileEntity
import com.example.data.serializeCarrotOutfitDuplicates
import com.example.data.serializeSkinDuplicates

data class CosmeticSalvageResult(
    val updatedProfile: PlayerProfileEntity,
    val salvagedCount: Int,
    val dustGained: Int,
    val diamondsGained: Int,
    val wasEquippedReset: Boolean = false
)

/**
 * Pure cosmetic dismantling / splitting rules for both Carrot Outfits and Tower Skins.
 * Guarantees default cosmetics ("classic" carrot & TowerSkinId.DEFAULT) can never be destroyed.
 */
object CosmeticSalvage {

    fun isDefaultCarrotItem(id: String): Boolean =
        id == CarrotOutfitCatalog.DEFAULT_ID ||
            id == CarrotApparelCatalog.DEFAULT_HAT_ID ||
            id == CarrotApparelCatalog.DEFAULT_DRESS_ID ||
            id == CarrotApparelCatalog.DEFAULT_PROP_ID ||
            id == CarrotApparelCatalog.DEFAULT_AURA_ID

    fun isCarrotOutfitSalvageable(profile: PlayerProfileEntity, outfitId: String): Boolean {
        if (isDefaultCarrotItem(outfitId)) return false
        val dupCount = profile.carrotOutfitDuplicates()[outfitId] ?: 0
        if (dupCount > 0) return true
        return outfitId in profile.unlockedCarrotOutfitIds()
    }

    fun isTowerSkinSalvageable(profile: PlayerProfileEntity, skinId: TowerSkinId): Boolean {
        val dupCount = profile.skinDuplicates()[skinId] ?: 0
        if (dupCount > 0) return true
        return skinId != TowerSkinId.DEFAULT && skinId in profile.unlockedSkins()
    }

    fun salvageCarrotOutfit(
        profile: PlayerProfileEntity,
        outfitId: String,
        allowLastCopy: Boolean
    ): CosmeticSalvageResult? {
        val outfit = CarrotOutfitCatalog.findById(outfitId)
        val dups = profile.carrotOutfitDuplicates().toMutableMap()
        val dupCount = dups[outfitId] ?: 0

        if (dupCount > 0) {
            if (dupCount == 1) dups.remove(outfitId) else dups[outfitId] = dupCount - 1
            val dust = outfit.rarity.salvageDust
            val diamonds = outfit.rarity.salvageDiamonds
            return CosmeticSalvageResult(
                updatedProfile = profile.copy(
                    runeDust = profile.runeDust + dust,
                    magatama = profile.magatama + diamonds,
                    carrotOutfitDuplicatesSerialized = serializeCarrotOutfitDuplicates(dups)
                ),
                salvagedCount = 1,
                dustGained = dust,
                diamondsGained = diamonds,
                wasEquippedReset = false
            )
        }

        if (!allowLastCopy || isDefaultCarrotItem(outfitId)) return null
        val owned = profile.unlockedCarrotOutfitIds().toMutableSet()
        if (outfitId !in owned) return null

        owned.remove(outfitId)
        owned.add(CarrotOutfitCatalog.DEFAULT_ID)
        val wasEquipped = profile.activeCarrotOutfitId == outfitId ||
            (profile.activeCarrotOutfitId.startsWith("mix:") && outfitId in profile.activeCarrotOutfitId)

        val nextActive = when {
            profile.activeCarrotOutfitId == outfitId -> CarrotOutfitCatalog.DEFAULT_ID
            profile.activeCarrotOutfitId.startsWith("mix:") && outfitId in profile.activeCarrotOutfitId -> {
                val parts = CarrotApparelCatalog.parseMixId(profile.activeCarrotOutfitId)
                val newH = if (parts.hatId == outfitId) CarrotApparelCatalog.DEFAULT_HAT_ID else parts.hatId
                val newD = if (parts.dressId == outfitId) CarrotApparelCatalog.DEFAULT_DRESS_ID else parts.dressId
                val newP = if (parts.propId == outfitId) CarrotApparelCatalog.DEFAULT_PROP_ID else parts.propId
                val newA = if (parts.auraId == outfitId) CarrotApparelCatalog.DEFAULT_AURA_ID else parts.auraId
                CarrotApparelCatalog.createMixId(newH, newD, newP, newA)
            }
            else -> profile.activeCarrotOutfitId
        }

        val dust = outfit.rarity.salvageDust
        val diamonds = outfit.rarity.salvageDiamonds

        return CosmeticSalvageResult(
            updatedProfile = profile.copy(
                runeDust = profile.runeDust + dust,
                magatama = profile.magatama + diamonds,
                activeCarrotOutfitId = nextActive,
                unlockedCarrotOutfitsSerialized = owned.joinToString(",")
            ),
            salvagedCount = 1,
            dustGained = dust,
            diamondsGained = diamonds,
            wasEquippedReset = wasEquipped
        )
    }

    fun salvageAllDuplicateCarrotOutfits(profile: PlayerProfileEntity): CosmeticSalvageResult? {
        val dups = profile.carrotOutfitDuplicates()
        if (dups.isEmpty()) return null
        var total = 0
        var dustGain = 0
        var diaGain = 0
        dups.forEach { (id, cnt) ->
            val outfit = CarrotOutfitCatalog.findById(id)
            total += cnt
            dustGain += outfit.rarity.salvageDust * cnt
            diaGain += outfit.rarity.salvageDiamonds * cnt
        }
        return CosmeticSalvageResult(
            updatedProfile = profile.copy(
                runeDust = profile.runeDust + dustGain,
                magatama = profile.magatama + diaGain,
                carrotOutfitDuplicatesSerialized = ""
            ),
            salvagedCount = total,
            dustGained = dustGain,
            diamondsGained = diaGain,
            wasEquippedReset = false
        )
    }

    /**
     * Batch-dismantles all duplicates PLUS unlocked non-default, non-equipped Carrot Outfits
     * whose rarity ordinal <= [maxRarity] (e.g., dismantle all idle FINE/RARE outfits).
     */
    fun salvageExcessCarrotOutfits(
        profile: PlayerProfileEntity,
        maxRarity: TowerSkinRarity
    ): CosmeticSalvageResult? {
        var working = profile
        var totalCount = 0
        var totalDust = 0
        var totalDia = 0

        salvageAllDuplicateCarrotOutfits(working)?.let { dupRes ->
            working = dupRes.updatedProfile
            totalCount += dupRes.salvagedCount
            totalDust += dupRes.dustGained
            totalDia += dupRes.diamondsGained
        }

        val owned = working.unlockedCarrotOutfitIds().toMutableSet()
        val toRemove = owned.filter { id ->
            if (id == CarrotOutfitCatalog.DEFAULT_ID || id == working.activeCarrotOutfitId) return@filter false
            val rarity = CarrotOutfitCatalog.findById(id).rarity
            rarity.ordinal <= maxRarity.ordinal
        }

        if (toRemove.isNotEmpty()) {
            toRemove.forEach { id ->
                val outfit = CarrotOutfitCatalog.findById(id)
                owned.remove(id)
                totalCount += 1
                totalDust += outfit.rarity.salvageDust
                totalDia += outfit.rarity.salvageDiamonds
            }
            owned.add(CarrotOutfitCatalog.DEFAULT_ID)
            working = working.copy(
                runeDust = working.runeDust + toRemove.sumOf { CarrotOutfitCatalog.findById(it).rarity.salvageDust },
                magatama = working.magatama + toRemove.sumOf { CarrotOutfitCatalog.findById(it).rarity.salvageDiamonds },
                unlockedCarrotOutfitsSerialized = owned.joinToString(",")
            )
        }

        if (totalCount <= 0) return null
        return CosmeticSalvageResult(
            updatedProfile = working,
            salvagedCount = totalCount,
            dustGained = totalDust,
            diamondsGained = totalDia,
            wasEquippedReset = false
        )
    }

    fun salvageTowerSkin(
        profile: PlayerProfileEntity,
        skinId: TowerSkinId,
        allowLastCopy: Boolean
    ): CosmeticSalvageResult? {
        val dups = profile.skinDuplicates().toMutableMap()
        val dupCount = dups[skinId] ?: 0

        if (dupCount > 0) {
            if (dupCount == 1) dups.remove(skinId) else dups[skinId] = dupCount - 1
            val dust = skinId.rarity.salvageDust
            val diamonds = skinId.rarity.salvageDiamonds
            return CosmeticSalvageResult(
                updatedProfile = profile.copy(
                    runeDust = profile.runeDust + dust,
                    magatama = profile.magatama + diamonds,
                    skinDuplicatesSerialized = serializeSkinDuplicates(dups)
                ),
                salvagedCount = 1,
                dustGained = dust,
                diamondsGained = diamonds,
                wasEquippedReset = false
            )
        }

        if (!allowLastCopy || skinId == TowerSkinId.DEFAULT) return null
        val owned = profile.unlockedSkins().toMutableSet()
        if (skinId !in owned) return null

        owned.remove(skinId)
        owned.add(TowerSkinId.DEFAULT)
        val wasEquipped = profile.activeSkin() == skinId
        val nextActive = if (wasEquipped) TowerSkinId.DEFAULT.name else profile.activeSkinName
        val dust = skinId.rarity.salvageDust
        val diamonds = skinId.rarity.salvageDiamonds

        return CosmeticSalvageResult(
            updatedProfile = profile.copy(
                runeDust = profile.runeDust + dust,
                magatama = profile.magatama + diamonds,
                activeSkinName = nextActive,
                unlockedSkinsSerialized = owned.joinToString(",") { it.name }
            ),
            salvagedCount = 1,
            dustGained = dust,
            diamondsGained = diamonds,
            wasEquippedReset = wasEquipped
        )
    }

    fun salvageAllDuplicateSkins(profile: PlayerProfileEntity): CosmeticSalvageResult? {
        val dups = profile.skinDuplicates()
        if (dups.isEmpty()) return null
        var total = 0
        var dustGain = 0
        var diaGain = 0
        dups.forEach { (skin, cnt) ->
            total += cnt
            dustGain += skin.rarity.salvageDust * cnt
            diaGain += skin.rarity.salvageDiamonds * cnt
        }
        return CosmeticSalvageResult(
            updatedProfile = profile.copy(
                runeDust = profile.runeDust + dustGain,
                magatama = profile.magatama + diaGain,
                skinDuplicatesSerialized = ""
            ),
            salvagedCount = total,
            dustGained = dustGain,
            diamondsGained = diaGain,
            wasEquippedReset = false
        )
    }

    fun salvageExcessSkins(
        profile: PlayerProfileEntity,
        maxRarity: TowerSkinRarity
    ): CosmeticSalvageResult? {
        var working = profile
        var totalCount = 0
        var totalDust = 0
        var totalDia = 0

        salvageAllDuplicateSkins(working)?.let { dupRes ->
            working = dupRes.updatedProfile
            totalCount += dupRes.salvagedCount
            totalDust += dupRes.dustGained
            totalDia += dupRes.diamondsGained
        }

        val owned = working.unlockedSkins().toMutableSet()
        val active = working.activeSkin()
        val toRemove = owned.filter { skin ->
            skin != TowerSkinId.DEFAULT && skin != active && skin.rarity.ordinal <= maxRarity.ordinal
        }

        if (toRemove.isNotEmpty()) {
            toRemove.forEach { skin ->
                owned.remove(skin)
                totalCount += 1
                totalDust += skin.rarity.salvageDust
                totalDia += skin.rarity.salvageDiamonds
            }
            owned.add(TowerSkinId.DEFAULT)
            working = working.copy(
                runeDust = working.runeDust + toRemove.sumOf { it.rarity.salvageDust },
                magatama = working.magatama + toRemove.sumOf { it.rarity.salvageDiamonds },
                unlockedSkinsSerialized = owned.joinToString(",") { it.name }
            )
        }

        if (totalCount <= 0) return null
        return CosmeticSalvageResult(
            updatedProfile = working,
            salvagedCount = totalCount,
            dustGained = totalDust,
            diamondsGained = totalDia,
            wasEquippedReset = false
        )
    }
}
