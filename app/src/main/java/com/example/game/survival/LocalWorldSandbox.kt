package com.example.game.survival

import kotlin.math.floor
import kotlin.math.hypot

/** Stable identity and metric position for an entity in the streamed local sandbox. */
internal data class LocalWorldEntity(
    val id: String,
    val kind: Kind,
    val position: LocalWorldPosition,
    val radiusMeters: Double,
    val chunk: LocalChunkAddress = LocalWorldGrid.chunkOf(
        LocalWorldGrid.tileAtMeters(position.xMeters, position.yMeters)
    )
) {
    enum class Kind { PLAYER, RESIDENT, INFECTED, RESOURCE, BUILDING, VEHICLE, ITEM }

    init {
        require(id.isNotBlank()) { "Entity id cannot be blank" }
        require(radiusMeters.isFinite() && radiusMeters >= 0.0) { "Entity radius must be finite and non-negative" }
        require(chunk == LocalWorldGrid.chunkOf(LocalWorldGrid.tileAtMeters(position.xMeters, position.yMeters))) {
            "Entity chunk must match its world position"
        }
    }

    fun movedTo(next: LocalWorldPosition): LocalWorldEntity = copy(
        position = next,
        chunk = LocalWorldGrid.chunkOf(LocalWorldGrid.tileAtMeters(next.xMeters, next.yMeters))
    )
}

/** Immutable spatial snapshot. Chunk membership is rebuilt from world positions, never hand-maintained. */
internal class LocalWorldEntityIndex(entities: Collection<LocalWorldEntity> = emptyList()) {
    private val byId: Map<String, LocalWorldEntity> = entities.associateBy { it.id }

    init {
        require(byId.size == entities.size) { "World entity ids must be unique" }
    }

    fun get(id: String): LocalWorldEntity? = byId[id]

    fun inChunk(chunk: LocalChunkAddress): List<LocalWorldEntity> =
        byId.values.filter { it.chunk == chunk }

    fun within(center: LocalWorldPosition, radiusMeters: Double): List<LocalWorldEntity> {
        require(radiusMeters.isFinite() && radiusMeters >= 0.0)
        return byId.values.filter {
            hypot(it.position.xMeters - center.xMeters, it.position.yMeters - center.yMeters) <= radiusMeters
        }
    }

    fun upsert(entity: LocalWorldEntity): LocalWorldEntityIndex =
        LocalWorldEntityIndex(byId.values.filterNot { it.id == entity.id } + entity)

    fun remove(id: String): LocalWorldEntityIndex =
        LocalWorldEntityIndex(byId.values.filterNot { it.id == id })

    fun snapshot(): List<LocalWorldEntity> = byId.values.sortedBy { it.id }
}

/** Collision queries use the same generated tile data as the renderer. */
internal object LocalWorldCollision {
    fun isWalkable(position: LocalWorldPosition): Boolean =
        when (LocalCityChunkGenerator.tileAtMeters(position.xMeters, position.yMeters)) {
            LocalTileKind.WATER, LocalTileKind.BUILDING, LocalTileKind.RUBBLE -> false
            LocalTileKind.GRASS, LocalTileKind.DIRT, LocalTileKind.ASPHALT,
            LocalTileKind.SIDEWALK, LocalTileKind.FOREST_FLOOR -> true
        }

    /** Axis-separated movement permits sliding along walls without tunnelling through corners. */
    fun move(
        from: LocalWorldPosition,
        deltaX: Double,
        deltaY: Double,
        stepMeters: Double = 1.0
    ): LocalWorldPosition {
        require(deltaX.isFinite() && deltaY.isFinite())
        require(stepMeters.isFinite() && stepMeters > 0.0)
        val steps = kotlin.math.ceil(maxOf(kotlin.math.abs(deltaX), kotlin.math.abs(deltaY)) / stepMeters)
            .toInt().coerceAtLeast(1)
        val stepX = deltaX / steps
        val stepY = deltaY / steps
        var x = from.xMeters
        var y = from.yMeters
        repeat(steps) {
            val nextX = LocalWorldPosition(x + stepX, y)
            if (isWalkable(nextX)) x = nextX.xMeters
            val nextY = LocalWorldPosition(x, y + stepY)
            if (isWalkable(nextY)) y = nextY.yMeters
        }
        return LocalWorldPosition(x, y)
    }
}
