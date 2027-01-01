package com.example.game.survival

import com.example.game.CropStage
import com.example.game.FarmPlot
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Pure resident movement and destination planning.
 *
 * Kept separate from Compose so the screen only supplies current world snapshots
 * and applies the returned resident state.
 */
internal object ResidentSystem {
    fun moveOne(
        index: Int,
        residents: List<SurvivorResident>,
        night: Boolean,
        construction: SurvivorConstruction?,
        farmPlots: List<FarmPlot>,
        farmLastWorkedDay: Map<String, Int>,
        day: Int,
        kitchenCargoResidentIds: Set<Int>,
        workshopCargoResidentIds: Set<Int>
    ): SurvivorResident {
        val resident = residents[index]
        if (resident.isGptCompanion) return resident.copy(action = ResidentAction.IDLE)
        val homeAngle = (index * (2.0 * Math.PI / 16.0) - Math.PI / 2.0).toFloat()
        val homeX = (0.5f + cos(homeAngle) * 0.235f).coerceIn(0.12f, 0.88f)
        val homeY = (0.5f + sin(homeAngle) * 0.245f).coerceIn(0.12f, 0.88f)
        val site = construction
        // Five columns and four rows keep workers from stacking on one pixel.
        val workColumn = index % 5
        val workRow = index / 5
        val farmWorkerIndex = residents.take(index).count { it.assignment == 0 }
        val farmPlotIndex = if (farmPlots.isNotEmpty()) farmWorkerIndex % farmPlots.size else 0
        val farmColumn = farmPlotIndex % 3
        val farmRow = farmPlotIndex / 3
        val farmSpot = (0.65f + farmColumn * 0.13f) to (0.37f + farmRow * 0.13f)
        val workshopSpot = (0.43f + workColumn * 0.03f) to (0.16f + workRow * 0.035f)
        val kitchenSpot = (0.70f + workColumn * 0.03f) to (0.44f + workRow * 0.04f)
        val stockpileSpot = (0.45f + workColumn * 0.025f) to (0.68f + workRow * 0.025f)
        val carryingIngredients = resident.id in kitchenCargoResidentIds
        val carryingWorkshopMaterials = resident.id in workshopCargoResidentIds
        val injured = resident.hp in 1..39
        val target = when {
            night || !resident.onDuty || injured || resident.hp <= 0 -> homeX to homeY
            site?.builderId == resident.id -> site.x to site.y
            resident.assignment == 0 -> farmSpot
            resident.assignment == 1 -> if (carryingWorkshopMaterials) workshopSpot else stockpileSpot
            resident.assignment == 2 -> if (carryingIngredients) kitchenSpot else stockpileSpot
            else -> homeX to homeY
        }
        val dx = target.first - resident.x
        val dy = target.second - resident.y
        val moving = hypot(dx, dy) > 0.018f
        val action = when {
            resident.hp <= 0 || injured -> ResidentAction.INJURED
            night || !resident.onDuty -> ResidentAction.REST
            moving -> if ((resident.assignment == 2 && carryingIngredients) ||
                (resident.assignment == 1 && carryingWorkshopMaterials)
            ) ResidentAction.HAUL else ResidentAction.WALK
            site?.builderId == resident.id -> ResidentAction.BUILD
            resident.assignment == 0 -> {
                val workerIndex = residents.take(index).count { it.assignment == 0 }
                val plotIndex = if (farmPlots.isNotEmpty()) workerIndex % farmPlots.size else -1
                val plot = farmPlots.getOrNull(plotIndex)
                when {
                    plot == null -> ResidentAction.FARM
                    farmLastWorkedDay[plot.id] == day -> ResidentAction.FARM
                    plot.stage == CropStage.MATURE -> ResidentAction.FARM_HARVEST
                    plot.stage == CropStage.EMPTY -> ResidentAction.FARM_PLANT
                    else -> ResidentAction.FARM_WATER
                }
            }
            resident.assignment == 1 -> ResidentAction.CRAFT
            resident.assignment == 2 -> ResidentAction.COOK
            else -> ResidentAction.IDLE
        }
        val facing = when {
            dx > 0.002f -> 1f
            dx < -0.002f -> -1f
            else -> resident.facing
        }
        return resident.copy(
            x = resident.x + dx * 0.16f,
            y = resident.y + dy * 0.16f,
            action = action,
            facing = facing
        )
    }
}
