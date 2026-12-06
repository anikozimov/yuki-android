package uz.yuki.companion.personality.mood

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class InteractionEvent {
    TAP_HEAD,
    TAP_BODY,
    DOUBLE_TAP,
    LONG_PRESS,
    DRAG_START,
    DRAG_RELEASE,
    CHAT_POSITIVE,
    CHAT_TEASE,
    CHAT_NEUTRAL,
    SLEEP_REST,
    IDLE_TICK
}

class EmotionEngine(initialState: EmotionState = EmotionState()) {

    private val _state = MutableStateFlow(initialState.clamped())
    val state: StateFlow<EmotionState> = _state.asStateFlow()

    fun setState(newState: EmotionState) {
        _state.value = newState.clamped()
    }

    fun onEvent(event: InteractionEvent) {
        val cur = _state.value
        val next = when (event) {
            InteractionEvent.TAP_HEAD -> cur.copy(
                happiness = cur.happiness + 4f,
                affection = cur.affection + 3.5f,
                boredom = cur.boredom - 12f,
                irritation = cur.irritation - 2f
            )
            InteractionEvent.TAP_BODY -> cur.copy(
                happiness = cur.happiness + 1.5f,
                boredom = cur.boredom - 8f,
                irritation = cur.irritation + 2.5f
            )
            InteractionEvent.DOUBLE_TAP -> cur.copy(
                happiness = cur.happiness + 6f,
                affection = cur.affection + 4f,
                boredom = cur.boredom - 15f,
                energy = cur.energy - 1f
            )
            InteractionEvent.LONG_PRESS -> cur.copy(
                boredom = cur.boredom - 6f
            )
            InteractionEvent.DRAG_START -> cur.copy(
                energy = cur.energy - 1.5f,
                irritation = cur.irritation + 1.5f,
                boredom = cur.boredom - 8f
            )
            InteractionEvent.DRAG_RELEASE -> cur.copy(
                happiness = cur.happiness + 1f
            )
            InteractionEvent.CHAT_POSITIVE -> cur.copy(
                happiness = cur.happiness + 5f,
                affection = cur.affection + 4f,
                boredom = cur.boredom - 18f,
                irritation = cur.irritation - 5f
            )
            InteractionEvent.CHAT_TEASE -> cur.copy(
                happiness = cur.happiness + 2f,
                irritation = cur.irritation + 4f,
                boredom = cur.boredom - 14f
            )
            InteractionEvent.CHAT_NEUTRAL -> cur.copy(
                happiness = cur.happiness + 2f,
                boredom = cur.boredom - 10f
            )
            InteractionEvent.SLEEP_REST -> cur.copy(
                energy = cur.energy + 8f,
                irritation = cur.irritation - 4f,
                boredom = cur.boredom - 2f
            )
            InteractionEvent.IDLE_TICK -> cur.copy(
                energy = cur.energy - 0.35f,
                boredom = cur.boredom + 0.6f,
                irritation = cur.irritation - 0.3f
            )
        }
        _state.value = next.clamped()
    }
}
