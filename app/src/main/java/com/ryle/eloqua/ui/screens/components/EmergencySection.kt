
package com.ryle.eloqua.ui.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ryle.eloqua.Models.EmergencyPhrase
import com.ryle.eloqua.Models.FavoriteItem

private val EmergencyRed = Color(0xFFB84242)
private val EmergencyCardBackground = Color(0xFFFFF0EF)

@Composable
fun EmergencySection(
    phrases: List<EmergencyPhrase>,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: String = "en",
    onAddFavorite: (FavoriteItem) -> Unit = {},
    onAddEmergency: (String, String) -> Unit = { _, _ -> },
    onDeleteEmergency: (String) -> Unit = {}
) {
    val isSwahili = selectedLanguage == "sw"

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newEnglishText by remember { mutableStateOf("") }
    var newSwahiliText by remember { mutableStateOf("") }

    val filteredPhrases = phrases.filter { phrase ->
        phrase.text.contains(searchQuery.trim(), ignoreCase = true) ||
                phrase.textSw.contains(searchQuery.trim(), ignoreCase = true)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmergencyCardBackground
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = EmergencyRed,
                    modifier = Modifier.padding(9.dp)
                )
            }

            Text(
                text = if (isSwahili) "Ujumbe wa dharura"
                else "Emergency messages",
                modifier = Modifier.padding(start = 11.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = if (isSwahili)
                "Tafuta au ongeza ujumbe wa dharura. Gusa ujumbe ili usemwe."
            else
                "Search or add emergency messages. Tap a message to speak.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = {
                Text(
                    if (isSwahili) "Tafuta ujumbe..."
                    else "Search emergency messages..."
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                newEnglishText = ""
                newSwahiliText = ""
                showAddDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmergencyRed
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text(
                text = if (isSwahili) "Ongeza ujumbe wa dharura"
                else "Add emergency message",
                modifier = Modifier.padding(start = 8.dp),
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (filteredPhrases.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (searchQuery.isNotBlank()) {
                        if (isSwahili) "Hakuna ujumbe unaolingana na utafutaji wako."
                        else "No matching emergency messages found."
                    } else {
                        if (isSwahili) "Hakuna ujumbe wa dharura kwa sasa."
                        else "No emergency messages available yet."
                    },
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            filteredPhrases.forEach { phrase ->
                val message = phrase.getText(selectedLanguage)

                EmergencyMessageButton(
                    message = message,
                    isSwahili = isSwahili,
                    isCustom = !phrase.isDefault,
                    onClick = { onSpeak(message) },
                    onFavorite = {
                        onAddFavorite(
                            FavoriteItem(
                                id = "emergency_${phrase.id.hashCode()}",
                                type = "emergency",
                                labelOrText = message
                            )
                        )
                    },
                    onDelete = { onDeleteEmergency(phrase.id) }
                )

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    if (isSwahili) "Ongeza ujumbe mpya"
                    else "Add emergency message"
                )
            },
            text = {
                Column {
                    Text(
                        if (isSwahili)
                            "Unaweza kuongeza ujumbe kwa Kiingereza na Kiswahili."
                        else
                            "Add the message in English and Kiswahili."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newEnglishText,
                        onValueChange = { newEnglishText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("English") },
                        placeholder = { Text("Example: I need help") },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newSwahiliText,
                        onValueChange = { newSwahiliText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Kiswahili") },
                        placeholder = { Text("Mfano: Ninahitaji msaada") },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newEnglishText.isNotBlank() ||
                            newSwahiliText.isNotBlank(),
                    onClick = {
                        onAddEmergency(
                            newEnglishText.trim(),
                            newSwahiliText.trim()
                        )
                        showAddDialog = false
                        newEnglishText = ""
                        newSwahiliText = ""
                    }
                ) {
                    Text(if (isSwahili) "Hifadhi" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(if (isSwahili) "Ghairi" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun EmergencyMessageButton(
    message: String,
    isSwahili: Boolean,
    isCustom: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = EmergencyCardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = EmergencyRed
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        modifier = Modifier.size(23.dp)
                    )

                    Text(
                        text = message,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmergencyRed
                    )

                    Text(
                        text = if (isSwahili) "SEMA" else "SPEAK",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmergencyRed
                    )
                }
            }

            IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = if (isSwahili)
                        "Hifadhi kwenye vipendwa"
                    else "Save to favorites",
                    tint = EmergencyRed
                )
            }

            if (isCustom) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = if (isSwahili)
                            "Futa ujumbe"
                        else "Delete message",
                        tint = EmergencyRed
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EmergencySectionPreview() {
    MaterialTheme {
        EmergencySection(
            phrases = listOf(
                EmergencyPhrase(
                    id = "1",
                    text = "Help me!",
                    textSw = "Nisaidie!",
                    isDefault = true
                ),
                EmergencyPhrase(
                    id = "2",
                    text = "I need medical help",
                    textSw = "Nahitaji msaada wa matibabu",
                    isDefault = true
                ),
                EmergencyPhrase(
                    id = "3",
                    text = "Call the police",
                    textSw = "Piga polisi",
                    isDefault = true
                )
            ),
            onSpeak = {},
            selectedLanguage = "en"
        )
    }
}
