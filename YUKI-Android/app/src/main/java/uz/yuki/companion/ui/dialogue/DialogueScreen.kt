package uz.yuki.companion.ui.dialogue

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.ui.theme.WinterBackground
import uz.yuki.companion.ui.theme.WinterPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogueScreen(app: YukiApplication) {
    val scope = rememberCoroutineScope()
    val messages by app.memoryRepository.messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val settings by app.currentSettings.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun sendMessage(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        inputText = ""
        scope.launch {
            val emotion = app.emotionEngine.state.value
            app.memoryRepository.recordMessage(
                sender = "USER",
                text = text,
                intentTag = "USER_INPUT",
                moodSnapshot = emotion.dominantMood().labelUz
            )

            val reply = app.dialogueEngine.respond(text, emotion, settings.userNickname)
            reply.extractedNickname?.let { newName ->
                app.memoryRepository.saveUserNickname(newName)
            }
            app.emotionEngine.onEvent(reply.emotionEvent)
            app.animationController.playAnimation(reply.animation)
            app.memoryRepository.recordMessage(
                sender = "YUKI",
                text = reply.text,
                intentTag = reply.category.name,
                moodSnapshot = app.emotionEngine.state.value.dominantMood().labelUz
            )
            app.audioManager.speak(reply.text)
        }
    }

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Text(
                text = "YUKI bilan Oflayn Suhbat",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.sender == "USER"
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isUser) WinterPalette.IceBluePrimary else Color.White
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = if (isUser) Color.White else WinterPalette.DeepWinterNavy,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            FlowRow(
                modifier = Modifier.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Salom!", "Hazil ayt", "Charchadim", "Bugun nima yangilik?", "Xayr").forEach { quick ->
                    AssistChip(onClick = { sendMessage(quick) }, label = { Text(quick) })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("O'zbek tilida yozing...") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = { sendMessage(inputText) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Yuborish",
                        tint = WinterPalette.IceBluePrimary
                    )
                }
            }
        }
    }
}
