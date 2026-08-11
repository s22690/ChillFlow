package com.example.chillflow.engine

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PopEngineTest {
    private lateinit var engine: PopEngine

    @Before
    fun setup() {
        engine = PopEngine()
    }

    @Test
    fun `test grid setup`() {
        engine.setupGrid(1000f, 1000f)
        assertTrue(engine.bubbles.isNotEmpty())
    }

    @Test
    fun `test bubble popping`() {
        engine.setupGrid(500f, 500f)
        val bubble = engine.bubbles[0]
        
        var popped = false
        engine.setOnPopListener {
            popped = true
        }

        // Simulate touch on bubble center
        val center = Offset(bubble.centerX, bubble.centerY)
        engine.updateTouch(1, center)
        
        // Update several times to simulate pressure buildup and pop
        // We need enough update calls to reach pop threshold (currentRadius < baseRadius * 0.65)
        // Deformation progress increases based on pressure (1.0 at center)
        // currentRadius = baseRadius * (1 - deformationProgress * 0.5)
        // If deformationProgress reaches 1.0, currentRadius = baseRadius * 0.5, which is < 0.65
        
        repeat(10) {
            engine.update(0.016f)
        }

        assertEquals(BubbleState.Popped, bubble.state)
        assertTrue(popped)
    }

    @Test
    fun `test bubble respawn`() {
        engine.setupGrid(500f, 500f)
        val bubble = engine.bubbles[0]
        
        // Pop it
        engine.updateTouch(1, Offset(bubble.centerX, bubble.centerY))
        repeat(10) {
            engine.update(0.016f)
        }
        assertEquals(BubbleState.Popped, bubble.state)

        // Stop touch
        engine.updateTouch(1, null)

        // Wait for respawn (0.8s)
        engine.update(0.9f)
        
        assertEquals(BubbleState.Normal, bubble.state)
        assertEquals(bubble.baseRadius, bubble.currentRadius, 0.01f)
    }
}
