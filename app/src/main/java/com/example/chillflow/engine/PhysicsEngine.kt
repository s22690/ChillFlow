package com.example.chillflow.engine

/**
 * Foundational interface for all physics engines in ChillFlow.
 */
interface PhysicsEngine {
    /**
     * Updates the simulation state based on the time elapsed.
     */
    fun update(deltaTime: Float)

    /**
     * Resets the simulation to its initial state.
     */
    fun reset()
}
