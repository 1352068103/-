package com.example.game.survival

import java.util.LinkedHashMap

/**
 * Small access-ordered cache for generated local chunks.
 * It bounds retained terrain data while allowing nearby chunks to be reused during panning.
 */
internal class LocalChunkCache(private val capacity: Int = 96) {
    init {
        require(capacity > 0) { "Chunk cache capacity must be positive" }
    }

    private val entries = LinkedHashMap<LocalChunkAddress, LocalChunkSnapshot>(16, 0.75f, true)

    val size: Int get() = entries.size

    fun get(address: LocalChunkAddress): LocalChunkSnapshot? = entries[address]

    fun getOrGenerate(
        address: LocalChunkAddress,
        generator: (LocalChunkAddress) -> LocalChunkSnapshot = LocalCityChunkGenerator::generate
    ): LocalChunkSnapshot {
        entries[address]?.let { return it }
        val generated = generator(address)
        entries[address] = generated
        while (entries.size > capacity) {
            val eldest = entries.entries.iterator()
            eldest.next()
            eldest.remove()
        }
        return generated
    }

    fun retain(addresses: Set<LocalChunkAddress>) {
        val iterator = entries.keys.iterator()
        while (iterator.hasNext()) {
            if (iterator.next() !in addresses) iterator.remove()
        }
    }

    fun clear() = entries.clear()
}
