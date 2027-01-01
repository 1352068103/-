package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MapLayoutTest {

    @Test
    fun `all map routes are continuous bounded and long enough to defend`() {
        MapDefinitions.ALL_MAPS.forEach { map ->
            assertTrue("${map.name} needs at least one route", map.paths.isNotEmpty())
            val core = map.coreTile

            map.paths.forEachIndexed { routeIndex, route ->
                assertTrue("${map.name} route $routeIndex is too short", route.size >= 15)
                assertEquals("${map.name} route $routeIndex must not revisit tiles", route.size, route.toSet().size)
                assertEquals("${map.name} route $routeIndex must reach the shared core", core, route.last())

                val spawn = route.first()
                assertTrue(
                    "${map.name} route $routeIndex must enter from a map edge",
                    spawn.first == 0 || spawn.first == map.cols - 1 ||
                        spawn.second == 0 || spawn.second == map.rows - 1
                )

                route.forEach { (x, y) ->
                    assertTrue("${map.name} route $routeIndex escaped map bounds", x in 0 until map.cols && y in 0 until map.rows)
                }
                route.zipWithNext().forEach { (a, b) ->
                    val distance = kotlin.math.abs(a.first - b.first) + kotlin.math.abs(a.second - b.second)
                    assertEquals("${map.name} route $routeIndex contains a jump", 1, distance)
                }
            }

            assertTrue("${map.name} conveyor must sit on a route", map.conveyorTiles.keys.all { it in map.allPathTiles })
            assertTrue("${map.name} water must not block a route", map.waterTiles.none { it in map.allPathTiles })
            assertTrue("${map.name} trees must not block a route", map.decorTrees.none { it in map.allPathTiles })
            assertTrue(
                "${map.name} obstacles must not block a route",
                map.obstacles.none { (x, y, _) -> (x to y) in map.allPathTiles }
            )
        }
    }

    @Test
    fun `separate routes only meet along their final shared segment`() {
        MapDefinitions.ALL_MAPS.forEach { map ->
            for (i in map.paths.indices) {
                for (j in i + 1 until map.paths.size) {
                    val first = map.paths[i]
                    val second = map.paths[j]
                    val shared = first.toSet().intersect(second.toSet())
                    if (shared.isNotEmpty()) {
                        assertEquals("${map.name} route $i merges before its final segment", shared, first.takeLast(shared.size).toSet())
                        assertEquals("${map.name} route $j merges before its final segment", shared, second.takeLast(shared.size).toSet())
                    }
                }
            }
        }
    }

    @Test
    fun `cataclysm march is a genuinely long single-front siege route`() {
        val map = MapDefinitions.CATACLYSM_MARCH
        assertEquals("cataclysm_march", map.id)
        assertEquals(1, map.paths.size)
        assertTrue("Expedition route should exceed 65 tiles", map.path.size >= 65)
        assertTrue("Expedition should have enough build lanes", map.rows >= 9)
        assertEquals(map.path.size, map.path.toSet().size)
    }

    @Test
    fun `four corner fortress routes have equal travel length`() {
        val lengths = MapDefinitions.VOLCANO_FORTRESS.paths.map { it.size }
        assertEquals(4, lengths.size)
        assertTrue("Four-sided siege routes should be balanced", lengths.distinct().size == 1)
    }
}
