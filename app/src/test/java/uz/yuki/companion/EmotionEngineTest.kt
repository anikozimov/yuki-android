package uz.yuki.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.yuki.companion.personality.mood.DominantMood
import uz.yuki.companion.personality.mood.EmotionEngine
import uz.yuki.companion.personality.mood.EmotionState
import uz.yuki.companion.personality.mood.InteractionEvent

class EmotionEngineTest {

    @Test
    fun `head tap increases happiness and affection and reduces boredom`() {
        val engine = EmotionEngine(EmotionState(happiness = 60f, affection = 50f, boredom = 30f))
        engine.onEvent(InteractionEvent.TAP_HEAD)
        val state = engine.state.value
        assertTrue(state.happiness > 60f)
        assertTrue(state.affection > 50f)
        assertTrue(state.boredom < 30f)
    }

    @Test
    fun `values stay clamped between 0 and 100`() {
        val engine = EmotionEngine(EmotionState(happiness = 99f, boredom = 2f))
        engine.onEvent(InteractionEvent.DOUBLE_TAP)
        val state = engine.state.value
        assertEquals(100f, state.happiness)
        assertEquals(0f, state.boredom)
    }

    @Test
    fun `low energy maps to sleepy dominant mood`() {
        val state = EmotionState(energy = 15f, happiness = 90f)
        assertEquals(DominantMood.SLEEPY, state.dominantMood())
    }
}
