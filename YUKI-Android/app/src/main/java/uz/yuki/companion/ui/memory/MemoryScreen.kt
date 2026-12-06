package uz.yuki.companion.ui.memory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uz.yuki.companion.YukiApplication
import uz.yuki.companion.ui.theme.FrostCard
import uz.yuki.companion.ui.theme.WinterBackground
import uz.yuki.companion.ui.theme.WinterPalette

@Composable
fun MemoryScreen(app: YukiApplication) {
    val scope = rememberCoroutineScope()
    val settings by app.currentSettings.collectAsStateWithLifecycle()
    val facts by app.memoryRepository.memoryFactsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val messages by app.memoryRepository.messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var nicknameInput by remember(settings.userNickname) { mutableStateOf(settings.userNickname) }
    var newKey by remember { mutableStateOf("") }
    var newValue by remember { mutableStateOf("") }

    WinterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mahalliy Xotira (Room)", style = MaterialTheme.typography.headlineMedium)

            FrostCard {
                Text("Foydalanuvchi ismi / laqabi", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nicknameInput,
                    onValueChange = { nicknameInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("YUKI sizni qanday chaqirsin?") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { scope.launch { app.memoryRepository.saveUserNickname(nicknameInput) } }) {
                    Text("Ismni saqlash")
                }
            }

            FrostCard {
                Text("Yangi xotira qo'shish", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newKey,
                    onValueChange = { newKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Mavzu (masalan: Sevimli rang)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = newValue,
                    onValueChange = { newValue = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Qiymat (masalan: Moviy)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (newKey.isNotBlank() && newValue.isNotBlank()) {
                            scope.launch {
                                app.memoryRepository.saveMemoryFact(newKey, newValue)
                                newKey = ""
                                newValue = ""
                            }
                        }
                    }
                ) {
                    Text("Saqlash")
                }
            }

            FrostCard {
                Text("Saqlangan xotiralar (${facts.size})", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                if (facts.isEmpty()) {
                    Text("Hozircha saqlangan faktlar yo'q.", style = MaterialTheme.typography.labelMedium)
                } else {
                    facts.forEach { fact ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${fact.key}: ${fact.value}", style = MaterialTheme.typography.bodyMedium)
                            IconButton(onClick = { scope.launch { app.memoryRepository.deleteMemoryFact(fact.id) } }) {
                                Icon(Icons.Default.Delete, contentDescription = "O'chirish")
                            }
                        }
                    }
                }
            }

            FrostCard {
                Text("Suhbat tarixi: ${messages.size} ta xabar", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { scope.launch { app.memoryRepository.clearConversationHistory() } }) {
                        Text("Suhbatni tozalash")
                    }
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = WinterPalette.ErrorRose),
                        onClick = { scope.launch { app.memoryRepository.clearAllMemories() } }
                    ) {
                        Text("Hammasini o'chirish")
                    }
                }
            }
        }
    }
}
