
package com.ryle.eloqua.ui.screens.mainscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.ryle.eloqua.Data.EmergencyPhraseRepository
import com.ryle.eloqua.Data.ExpressionData
import com.ryle.eloqua.Models.EmergencyPhrase
import com.ryle.eloqua.Models.FavoriteItem
import com.ryle.eloqua.ui.screens.components.EmergencySection
import com.ryle.eloqua.ui.screens.components.ExpressionCard
import com.ryle.eloqua.ui.theme.ELOQUATheme
import java.util.UUID

@Composable
fun HomeScreen(
    onOpenCommunication: () -> Unit,
    onOpenSpeech: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onSpeak: (String) -> Unit,
    selectedLanguage: String = "en",
    onAddFavorite: (FavoriteItem) -> Unit = {}
) {
    val context = LocalContext.current
    val isSwahili = selectedLanguage == "sw"
    val isPreview = LocalInspectionMode.current

    // Avoid Firebase initialization in Android Studio Preview.
    val currentUserId = if (isPreview) {
        "preview_user"
    } else {
        FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
    }

    // Only create the repository when running the actual app.
    val emergencyRepository = remember(
        context,
        currentUserId,
        isPreview
    ) {
        if (isPreview) {
            null
        } else {
            EmergencyPhraseRepository(context, currentUserId)
        }
    }

    val customEmergencies = remember(currentUserId) {
        mutableStateListOf<EmergencyPhrase>()
    }

    LaunchedEffect(emergencyRepository) {
        customEmergencies.clear()

        emergencyRepository?.let { repository ->
            customEmergencies.addAll(
                repository.loadEmergencies()
            )
        }
    }

    val emergencies =
        ExpressionData.defaultEmergencies + customEmergencies.toList()

    val expressions = ExpressionData.defaultExpressions.take(4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 20.dp,
                vertical = 20.dp
            )
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "ELOQUA",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = if (isSwahili) {
                        "Sauti yako. Njia yako."
                    } else {
                        "Your voice. Your way."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        CircleShape
                    )
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = if (isSwahili) {
                        "Fungua mipangilio"
                    } else {
                        "Open settings"
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // MAIN COMMUNICATION CARD

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier.padding(23.dp)
            ) {
                Text(
                    text = if (isSwahili) {
                        "KILA UJUMBE UNA MAANA"
                    } else {
                        "EVERY EXPRESSION MATTERS"
                    },
                    color = Color(0xFFC6A878),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isSwahili) {
                        "Ungependa kuwasiliana vipi leo?"
                    } else {
                        "How would you like to communicate today?"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isSwahili) {
                        "Chagua picha, andika ujumbe au tumia sauti yako."
                    } else {
                        "Choose pictures, type a message or use your voice."
                    },
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onOpenCommunication,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC6A878),
                        contentColor = Color(0xFF193B32)
                    )
                ) {
                    Text(
                        text = if (isSwahili) {
                            "Anza kuwasiliana"
                        } else {
                            "Start communicating"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(27.dp))

        // QUICK ACCESS

        Text(
            text = if (isSwahili) {
                "Ufikiaji wa haraka"
            } else {
                "Quick access"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = if (isSwahili) {
                    "Sauti na Maandishi"
                } else {
                    "Voice & Text"
                },
                description = if (isSwahili) {
                    "Ongea au andika"
                } else {
                    "Speak or type"
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.weight(1f),
                onClick = onOpenSpeech
            )

            QuickActionCard(
                title = if (isSwahili) {
                    "Vipendwa"
                } else {
                    "Favorites"
                },
                description = if (isSwahili) {
                    "Ujumbe uliohifadhiwa"
                } else {
                    "Saved expressions"
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFB65E69)
                    )
                },
                modifier = Modifier.weight(1f),
                onClick = onOpenFavorites
            )
        }

        Spacer(modifier = Modifier.height(27.dp))

        // EVERYDAY EXPRESSIONS

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isSwahili) {
                    "Ujumbe wa kila siku"
                } else {
                    "Everyday expressions"
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isSwahili) {
                    "Tazama zote"
                } else {
                    "See all"
                },
                modifier = Modifier.clickable(
                    onClick = onOpenCommunication
                ),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(390.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false
        ) {
            items(
                items = expressions,
                key = { it.id }
            ) { expression ->
                ExpressionCard(
                    expression = expression,
                    selectedLanguage = selectedLanguage,
                    onClick = {
                        onSpeak(
                            expression.getLabel(selectedLanguage)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(27.dp))

        // EMERGENCY MESSAGES

        EmergencySection(
            phrases = emergencies,
            onSpeak = onSpeak,
            selectedLanguage = selectedLanguage,
            onAddFavorite = onAddFavorite,
            onAddEmergency = { englishText, swahiliText ->

                val newPhrase = EmergencyPhrase(
                    id = UUID.randomUUID().toString(),
                    text = englishText,
                    textSw = swahiliText,
                    isDefault = false,
                    isFavorite = false
                )

                emergencyRepository?.saveEmergency(newPhrase)
                customEmergencies.add(newPhrase)
            },
            onDeleteEmergency = { emergencyId ->

                val phrase = customEmergencies.find {
                    it.id == emergencyId
                }

                if (phrase != null && !phrase.isDefault) {
                    emergencyRepository?.deleteEmergency(emergencyId)

                    customEmergencies.removeAll {
                        it.id == emergencyId
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(25.dp))
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(125.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(15.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            icon()

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ANDROID STUDIO PREVIEW

@Preview(
    name = "ELOQUA Home - Kiswahili",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenPreview() {
    ELOQUATheme {
        HomeScreen(
            onOpenCommunication = {},
            onOpenSpeech = {},
            onOpenFavorites = {},
            onOpenSettings = {},
            onSpeak = {},
            selectedLanguage = "sw"
        )
    }
}
