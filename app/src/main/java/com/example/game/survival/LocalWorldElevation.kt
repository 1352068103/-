package com.example.game.survival

import kotlin.math.floor

/** Deterministic low-frequency height field for the 2.5D local world. */
internal object LocalWorldElevation {
    const val SAMPLE_SPACING_METERS = 32.0
    const val MAX_HEIGHT_METERS = 18.0

    fun heightMeters(xMeters: Double, yMeters: Double): Double {
        require(xMeters.isFinite() && yMeters.isFinite())
        val gx = xMeters / SAMPLE_SPACING_METERS
        val gy = yMeters / SAMPLE_SPACING_METERS
        val x0 = floor(gx).toLong()
        val y0 = floor(gy).toLong()
        val tx = gx - x0
        val ty = gy - y0
        val h00 = sample(x0, y0)
        val h10 = sample(x0 + 1, y0)
        val h01 = sample(x0, y0 + 1)
        val h11 = sample(x0 + 1, y0 + 1)
        val north = h00 + (h10 - h00) * tx
        val south = h01 + (h11 - h01) * tx
        val base = if (xMeters !in 0.0..1_024.0 || yMeters !in 0.0..1_024.0) 2.0 else 0.0
        return (base + north + (south - north) * ty).coerceIn(0.0, MAX_HEIGHT_METERS)
    }

    fun slopeMetersPerMeter(xMeters: Double, yMeters: Double): Double {
        val step = SAMPLE_SPACING_METERS / 4.0
        val dx = heightMeters(xMeters + step, yMeters) - heightMeters(xMeters - step, yMeters)
        val dy = heightMeters(xMeters, yMeters + step) - heightMeters(xMeters, yMeters - step)
        return kotlin.math.hypot(dx, dy) / (step * 2.0)
    }

    private fun sample(x: Long, y: Long): Double {
        var z = x * -7046029254386353131L + y * -4658895280553007687L
        z = (z xor (z ushr 30)) * -4658895280553007687L
        z = (z xor (z ushr 27)) * -7723592293110705685L
        z = z xor (z ushr 31)
        val unit = (z ushr 11).toDouble() / (1L shl 53).toDouble()
        return 1.5 + unit * 8.5
    }
}
