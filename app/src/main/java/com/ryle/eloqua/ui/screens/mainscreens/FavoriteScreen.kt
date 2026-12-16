
package com.ryle.eloqua.ui.screens.mainscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ryle.eloqua.Models.FavoriteItem
import com.ryle.eloqua.ui.theme.ELOQUATheme

private val ForestGreen = Color(0xFF193B32)
private val WarmIvory = Color(0xFFF8F7F2)
private val TextMuted = Color(0xFF718078)
private val SoftGreen = Color(0xFFEAF0EC)
private val SoftRed = Color(0xFFFBEDEC)

@Composable
fun FavoritesScreen(
    modifier: Modifier = Modifier,
    favoriteItems: List<FavoriteItem> = emptyList(),
    onSpeak: (String) -> Unit = {},
    onRemoveFavorite: (FavoriteItem) -> Unit = {},
    selectedLanguage: String = "en"
) {
    val isSwahili = selectedLanguage == "sw"

    val filters = if (isSwahili) {
        listOf("Zote", "Picha", "Ujumbe", "Dharura")
    } else {
        listOf("All", "Pictures", "Phrases", "Emergency")
    }

    val selectedFilter = remember(isSwahili) {
        mutableStateOf(filters.first())
    }

    val filteredItems = favoriteItems.filter { item ->
        when (selectedFilter.value) {
            "Pictures", "Picha" ->
                item.type.equals("expression", ignoreCase = true)

            "Phrases", "Ujumbe" ->
                item.type.equals("phrase", ignoreCase = true)

            "Emergency", "Dharura" ->
                item.type.equals("emergency", ignoreCase = true)

            else -> true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvory)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = if (isSwahili) "Vipendwa vyangu" else "My Favorites",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = if (isSwahili) {
                "Maneno na picha ulizohifadhi kwa matumizi ya haraka."
            } else {
                "Your saved expressions and messages, ready when you need them."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                val selected = selectedFilter.value == filter

                Surface(
                    color = if (selected) ForestGreen else Color.White,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.clickable {
                        selectedFilter.value = filter
                    }
                ) {
                    Text(
                        text = filter,
                        color = if (selected) Color.White else ForestGreen,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(18.dp))

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyFavoritesState(
                    isSwahili = isSwahili,
                    isFiltered = favoriteItems.isNotEmpty()
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSwahili) {
                        "VIPENDWA VILIVYOHIFADHIWA"
                    } else {
                        "SAVED ITEMS"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    color = SoftGreen,
                    shape = CircleShape
                ) {
                    Text(
                        text = filteredItems.size.toString(),
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 5.dp
                        ),
                        color = ForestGreen,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredItems,
                    key = { it.id }
                ) { item ->
                    FavoriteCard(
                        item = item,
                        isSwahili = isSwahili,
                        onSpeak = { onSpeak(item.labelOrText) },
                        onRemove = { onRemoveFavorite(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesState(
    isSwahili: Boolean,
    isFiltered: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Surface(
            modifier = Modifier.size(88.dp),
            shape = CircleShape,
            color = SoftGreen
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Text(
            text = when {
                isFiltered && isSwahili -> "Hakuna vipendwa hapa"
                isFiltered -> "Nothing in this category"
                isSwahili -> "Bado hakuna vipendwa"
                else -> "No favorites yet"
            },
            color = ForestGreen,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 20.dp)
        )

        Text(
            text = if (isSwahili) {
                "Hifadhi picha na ujumbe unaotumia mara nyingi ili uvipate hapa."
            } else {
                "Save the pictures and phrases you use often, and they will appear here."
            },
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FavoriteCard(
    item: FavoriteItem,
    isSwahili: Boolean,
    onSpeak: () -> Unit,
    onRemove: () -> Unit
) {
    val isEmergency = item.type.equals("emergency", ignoreCase = true)

    val typeLabel = when (item.type.lowercase()) {
        "expression" -> if (isSwahili) "Picha" else "Picture"
        "emergency" -> if (isSwahili) "Dharura" else "Emergency"
        else -> if (isSwahili) "Ujumbe" else "Phrase"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(13.dp),
                color = if (isEmergency) SoftRed else SoftGreen
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isEmergency) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = null,
                        tint = if (isEmergency) {
                            Color(0xFFD66B68)
                        } else {
                            ForestGreen
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = item.labelOrText,
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    color = if (isEmergency) SoftRed else SoftGreen,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(top = 7.dp)
                ) {
                    Text(
                        text = typeLabel,
                        color = if (isEmergency) {
                            Color(0xFFAD514D)
                        } else {
                            ForestGreen
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            IconButton(onClick = onSpeak) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = if (isSwahili) {
                        "Sema ujumbe"
                    } else {
                        "Speak favorite"
                    },
                    tint = ForestGreen
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = if (isSwahili) {
                        "Ondoa kwenye vipendwa"
                    } else {
                        "Remove favorite"
                    },
                    tint = Color(0xFFD66B68)
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    ELOQUATheme {
        FavoritesScreen(
            favoriteItems = listOf(
                FavoriteItem(
                    id = "1",
                    type = "expression",
                    labelOrText = "Water"
                ),
                FavoriteItem(
                    id = "2",
                    type = "phrase",
                    labelOrText = "I need some help"
                ),
                FavoriteItem(
                    id = "3",
                    type = "emergency",
                    labelOrText = "Please call my emergency contact"
                )
            )
        )
    }
}
