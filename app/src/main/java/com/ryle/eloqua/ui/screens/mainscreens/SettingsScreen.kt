
package com.ryle.eloqua.ui.screens.mainscreens

import android.speech.tts.Voice
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ryle.eloqua.Models.UserPreferences
import com.ryle.eloqua.ui.theme.ELOQUAAppearance
import com.ryle.eloqua.ui.theme.ELOQUATheme

private val SettingsGreen = Color(0xFF193B32)
private val SettingsIvory = Color(0xFFF8F7F2)
private val SettingsGold = Color(0xFFC6A878)
private val SettingsMuted = Color(0xFF718078)
private val SettingsSoftGreen = Color(0xFFEAF0EC)

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    preferences: UserPreferences = UserPreferences(),
    availableVoices: List<String> = emptyList(),
    availableVoiceObjects: List<Voice> = emptyList(),
    selectedTextSize: Float = 18f,
    onVoiceSelected: (String) -> Unit = {},
    onSpeechRateChanged: (Float) -> Unit = {},
    onTextSizeChanged: (Float) -> Unit = {},
    onPreferencesChanged: (UserPreferences) -> Unit = {},
    onLanguageSelected: (String) -> Unit = {},
    onVoicePreview: (String) -> Unit = {},
    onAppearanceSelected: (String) -> Unit = {},
    selectedAppearance: String = ELOQUAAppearance.FOREST_GREEN,
    onLogout: () -> Unit = {}
) {
    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val largeTextEnabled = selectedTextSize >= 22f

    val colors = MaterialTheme.colorScheme

    val englishVoices = remember(availableVoiceObjects) {
        availableVoiceObjects.filter {
            it.locale.language == "en"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // HEADER

        Column(
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Personalise your communication experience",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // APPEARANCE SETTINGS

        SettingsCard(
            title = "Appearance",
            subtitle = "Choose your preferred screen colours",
            icon = {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(25.dp)
                )
            }
        ) {
            AppearanceOption(
                title = "Light mode",
                subtitle = "Clean white backgrounds",
                icon = {
                    Icon(
                        imageVector = Icons.Default.LightMode,
                        contentDescription = null
                    )
                },
                selected = selectedAppearance == ELOQUAAppearance.LIGHT,
                onClick = {
                    onAppearanceSelected(ELOQUAAppearance.LIGHT)
                }
            )

            AppearanceOption(
                title = "Dark mode",
                subtitle = "Dark backgrounds for comfortable viewing",
                icon = {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = null
                    )
                },
                selected = selectedAppearance == ELOQUAAppearance.DARK,
                onClick = {
                    onAppearanceSelected(ELOQUAAppearance.DARK)
                }
            )

            AppearanceOption(
                title = "Forest Green",
                subtitle = "ELOQUA's signature green, gold and cream",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null
                    )
                },
                selected = selectedAppearance == ELOQUAAppearance.FOREST_GREEN,
                onClick = {
                    onAppearanceSelected(ELOQUAAppearance.FOREST_GREEN)
                }
            )
        }

        // VOICE SETTINGS

        SettingsCard(
            title = "Voice settings",
            subtitle = "Choose how ELOQUA speaks",
            icon = {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(25.dp)
                )
            }
        ) {
            Text(
                text = "Voice preference",
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GenderOption(
                    label = "Female",
                    selected = preferences.preferredVoiceGender == "female",
                    modifier = Modifier.weight(1f)
                ) {
                    onPreferencesChanged(
                        preferences.copy(
                            preferredVoiceGender = "female"
                        )
                    )
                }

                GenderOption(
                    label = "Male",
                    selected = preferences.preferredVoiceGender == "male",
                    modifier = Modifier.weight(1f)
                ) {
                    onPreferencesChanged(
                        preferences.copy(
                            preferredVoiceGender = "male"
                        )
                    )
                }
            }

            Text(
                text = "This is your preferred voice style. Your device may not provide gender information for every voice.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Available English voices",
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )

            if (englishVoices.isEmpty()) {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "No English voices are currently available. Check your device's text-to-speech settings.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                englishVoices.forEach { voice ->
                    val selected =
                        preferences.selectedVoiceName == voice.name

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (selected) {
                                    colors.surfaceVariant
                                } else {
                                    Color.Transparent
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onVoiceSelected(voice.name)
                                onPreferencesChanged(
                                    preferences.copy(
                                        selectedVoiceName = voice.name
                                    )
                                )
                            }
                            .padding(
                                horizontal = 6.dp,
                                vertical = 5.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = {
                                onVoiceSelected(voice.name)
                                onPreferencesChanged(
                                    preferences.copy(
                                        selectedVoiceName = voice.name
                                    )
                                )
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.primary
                            )
                        )

                        Text(
                            text = voice.name,
                            modifier = Modifier.weight(1f),
                            color = colors.onSurface,
                            style = MaterialTheme.typography.bodySmall
                        )

                        IconButton(
                            onClick = {
                                onVoicePreview(voice.name)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Preview voice",
                                tint = colors.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = colors.primary
                )

                Text(
                    text = "Speech speed",
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.1f".format(preferences.speechRate)}x",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            Slider(
                value = preferences.speechRate.coerceIn(0.5f, 2f),
                onValueChange = { rate ->
                    onSpeechRateChanged(rate)
                    onPreferencesChanged(
                        preferences.copy(speechRate = rate)
                    )
                },
                valueRange = 0.5f..2f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.primary,
                    activeTrackColor = colors.primary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Slower",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )

                Text(
                    text = "Faster",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // ACCESSIBILITY SETTINGS

        SettingsCard(
            title = "Accessibility",
            subtitle = "Make ELOQUA easier to use",
            icon = {
                Icon(
                    imageVector = Icons.Default.AccessibilityNew,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(25.dp)
                )
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Large text",
                        color = colors.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Increase text size for better readability",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Switch(
                    checked = largeTextEnabled,
                    onCheckedChange = { enabled ->
                        onTextSizeChanged(
                            if (enabled) 22f else 18f
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.primary
                    )
                )
            }

            Text(
                text = "Text size",
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Preview text: I can communicate with ELOQUA.",
                fontSize = selectedTextSize.coerceIn(14f, 30f).sp,
                color = colors.onSurface
            )

            Slider(
                value = selectedTextSize.coerceIn(14f, 30f),
                onValueChange = onTextSizeChanged,
                valueRange = 14f..30f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.primary,
                    activeTrackColor = colors.primary
                )
            )
        }

        // ABOUT ELOQUA

        SettingsCard(
            title = "About ELOQUA",
            subtitle = "Your communication companion",
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(25.dp)
                )
            }
        ) {
            Text(
                text = "ELOQUA helps people communicate through speech, text and picture-based expressions.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            Surface(
                color = colors.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Version 1.0.0",
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    )
                )
            }
        }

        // ACCOUNT SETTINGS

        SettingsCard(
            title = "Account",
            subtitle = "Manage your ELOQUA account",
            icon = {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(25.dp)
                )
            }
        ) {
            Button(
                onClick = {
                    showLogoutDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.size(8.dp))

                Text(
                    text = "Log out",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // LOGOUT CONFIRMATION

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text(
                    text = "Log out of ELOQUA?",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out of your account?",
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Log out",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = colors.onSurfaceVariant
                    )
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun AppearanceOption(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (selected) {
                    colors.surfaceVariant
                } else {
                    Color.Transparent
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = colors.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(42.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = title,
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = subtitle,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = colors.primary
            )
        )
    }
}

@Composable
private fun GenderOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) {
                colors.surfaceVariant
            } else {
                Color.Transparent
            },
            contentColor = colors.onSurface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(17.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        icon()
                    }
                }

                Column(
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    Text(
                        text = title,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = subtitle,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ELOQUATheme {
        SettingsScreen(
            preferences = UserPreferences(
                selectedVoiceName = "",
                speechRate = 1.0f,
                selectedLanguage = "en",
                preferredVoiceGender = "female"
            )
        )
    }
}
