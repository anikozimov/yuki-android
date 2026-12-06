package uz.yuki.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.yuki.companion.dialogue.engine.DialogueCategory
import uz.yuki.companion.dialogue.engine.OfflineDialogueEngine
import uz.yuki.companion.personality.mood.EmotionState

class OfflineDialogueEngineTest {

    @Test
    fun `extracts nickname when user introduces themselves in Uzbek`() {
        val engine = OfflineDialogueEngine()
        val reply = engine.respond("Salom, mening ismim Xushnudbek", EmotionState(), "Do'stim")
        assertEquals("Xushnudbek", reply.extractedNickname)
        assertTrue(reply.text.contains("Xushnudbek"))
    }

    @Test
    fun `detects joke intent and avoids immediate repeats`() {
        val engine = OfflineDialogueEngine()
        val first = engine.respond("Hazil aytib ber", EmotionState(), "Ali")
        val second = engine.respond("Yana bitta hazil", EmotionState(), "Ali")
        assertEquals(DialogueCategory.JOKES, first.category)
        assertEquals(DialogueCategory.JOKES, second.category)
        assertNotEquals(first.text, second.text)
    }
}
