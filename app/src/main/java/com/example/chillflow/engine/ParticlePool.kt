package com.example.chillflow.engine

import java.util.ArrayDeque

/**
 * A high-performance object pool for Particles to prevent GC stutters.
 */
class ParticlePool(initialSize: Int) {
    private val pool = ArrayDeque<Particle>(initialSize)

    init {
        for (i in 0 until initialSize) {
            pool.add(Particle())
        }
    }

    /**
     * Obtains a particle from the pool, creating a new one if empty.
     */
    fun acquire(): Particle {
        return if (pool.isEmpty()) {
            Particle()
        } else {
            pool.removeFirst()
        }
    }

    /**
     * Returns a particle to the pool for reuse.
     */
    fun release(particle: Particle) {
        pool.addLast(particle)
    }
}
