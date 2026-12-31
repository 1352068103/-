package com.example.game.survival

import com.example.game.ColonyInventory
import com.example.game.CropStage
import com.example.game.CropType
import com.example.game.FarmPlot
import com.example.game.FarmSimulation
import kotlin.random.Random

internal enum class ResidentFarmAction { PLANT, WATER, HARVEST }

/** Result of one real, inventory-backed action performed after a resident reaches a plot. */
internal data class ResidentFarmWorkResult(
    val plot: FarmPlot,
    val inventory: ColonyInventory,
    val action: ResidentFarmAction,
    val amountProduced: Int = 0
)

/**
 * Owns the decision and resource transaction for one resident's farm visit.
 * Movement, day-gating and UI feedback remain in SurvivalScreen for now.
 */
internal object ResidentFarmSystem {
    fun workAtPlot(
        plot: FarmPlot,
        inventory: ColonyInventory,
        selectedCropType: CropType,
        mutationRoll: Float = Random.nextFloat()
    ): ResidentFarmWorkResult? {
        return when (plot.stage) {
            CropStage.EMPTY -> {
                val crop = if (inventory[selectedCropType.seedItem] > 0) selectedCropType
                    else CropType.values().firstOrNull { inventory[it.seedItem] > 0 }
                    ?: return null
                val result = FarmSimulation.plant(plot, inventory, crop) ?: return null
                ResidentFarmWorkResult(result.plot, result.inventory, ResidentFarmAction.PLANT)
            }
            CropStage.GROWING -> {
                val result = FarmSimulation.waterAndGrow(plot, inventory, mutationRoll) ?: return null
                ResidentFarmWorkResult(result.plot, result.inventory, ResidentFarmAction.WATER)
            }
            CropStage.MATURE -> {
                val amount = plot.harvestYield * if (plot.variant == com.example.game.CropVariant.GIANT) 4 else 1
                val result = FarmSimulation.harvest(plot, inventory) ?: return null
                ResidentFarmWorkResult(result.plot, result.inventory, ResidentFarmAction.HARVEST, amount)
            }
        }
    }
}
