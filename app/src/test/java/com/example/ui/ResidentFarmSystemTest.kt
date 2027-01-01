package com.example.ui

import com.example.game.survival.*
import com.example.game.ColonyInventory
import com.example.game.ColonyItem
import com.example.game.CropStage
import com.example.game.CropType
import com.example.game.CropVariant
import com.example.game.FarmPlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class ResidentFarmSystemTest {
    @Test
    fun `resident plants selected crop and consumes exactly one seed`() {
        val inventory = ColonyInventory(mapOf(
            ColonyItem.SOYBEAN_SEED to 2,
            ColonyItem.WATER to 5
        ))
        val result = ResidentFarmSystem.workAtPlot(
            FarmPlot("soy-field"),
            inventory,
            CropType.SOYBEAN
        )

        assertNotNull(result)
        assertEquals(CropType.SOYBEAN, result!!.plot.cropType)
        assertEquals(CropStage.GROWING, result.plot.stage)
        assertEquals(1, result.inventory[ColonyItem.SOYBEAN_SEED])
        assertEquals(ResidentFarmAction.PLANT, result.action)
    }

    @Test
    fun `resident falls back to an available seed when selected crop is unavailable`() {
        val inventory = ColonyInventory(mapOf(ColonyItem.CARROT_SEED to 1))
        val result = ResidentFarmSystem.workAtPlot(
            FarmPlot("fallback-field"),
            inventory,
            CropType.SOYBEAN
        )

        assertNotNull(result)
        assertEquals(CropType.CARROT, result!!.plot.cropType)
        assertEquals(0, result.inventory[ColonyItem.CARROT_SEED])
    }

    @Test
    fun `resident cannot water a growing crop without water`() {
        val plot = FarmPlot("dry-field", growthDays = 1, cropType = CropType.SOYBEAN)
        assertNull(ResidentFarmSystem.workAtPlot(plot, ColonyInventory(), CropType.SOYBEAN))
    }

    @Test
    fun `resident harvests mature mutant crop into mutant inventory`() {
        val plot = FarmPlot(
            "mutant-field",
            growthDays = CropType.SOYBEAN.growthDays,
            harvestYield = CropType.SOYBEAN.harvestYield,
            cropType = CropType.SOYBEAN,
            variant = CropVariant.MUTANT
        )
        val result = ResidentFarmSystem.workAtPlot(plot, ColonyInventory(), CropType.SOYBEAN)

        assertNotNull(result)
        assertEquals(4, result!!.inventory[ColonyItem.MUTANT_CROP])
        assertEquals(ResidentFarmAction.HARVEST, result.action)
        assertEquals(CropStage.EMPTY, result.plot.stage)
    }
}
