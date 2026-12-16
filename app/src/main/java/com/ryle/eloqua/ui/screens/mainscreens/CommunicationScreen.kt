
package com.ryle.eloqua.ui.screens.mainscreens

import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.ryle.eloqua.Data.CloudinaryUploadService
import com.ryle.eloqua.Data.CustomExpressionRepository
import com.ryle.eloqua.Data.ExpressionData
import com.ryle.eloqua.Models.CustomExpression
import com.ryle.eloqua.Models.Expression
import com.ryle.eloqua.Models.FavoriteItem
import com.ryle.eloqua.ui.screens.components.ExpressionCard
import com.ryle.eloqua.ui.screens.components.rememberImagePicker
import com.ryle.eloqua.ui.theme.ELOQUATheme

private val EmergencyAccent = Color(0xFFB84242)
private val EmergencyBackground = Color(0xFFFFF0EF)

@Composable
fun CommunicationScreen(
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: String = "en",
    onAddFavorite: (FavoriteItem) -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    // ELOQUA now uses English only.
    val appLanguage = "en"

    val categories = ExpressionData.categories
    val expressions = ExpressionData.defaultExpressions

    val repository = remember(isPreview) {
        if (!isPreview) CustomExpressionRepository() else null
    }

    val selectedExpressions = remember {
        mutableStateListOf<Expression>()
    }

    val customExpressions = remember {
        mutableStateListOf<CustomExpression>()
    }

    val selectedCategory = remember {
        mutableStateOf("All")
    }

    val selectedImageUri = remember {
        mutableStateOf<Uri?>(null)
    }

    val newLabel = remember { mutableStateOf("") }
    val newCategory = remember { mutableStateOf("Basic needs") }
    val showAddDialog = remember { mutableStateOf(false) }
    val isUploading = remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf("") }

    val imagePicker = rememberImagePicker { uri ->
        if (uri != null) {
            selectedImageUri.value = uri
            newLabel.value = ""
            newCategory.value = "Basic needs"
            errorMessage.value = ""
            showAddDialog.value = true
        }
    }

    LaunchedEffect(repository, isPreview) {
        if (!isPreview) {
            repository?.getExpressions { result ->
                result.onSuccess { savedExpressions ->
                    customExpressions.clear()
                    customExpressions.addAll(savedExpressions)
                }.onFailure { error ->
                    errorMessage.value = error.message
                        ?: "Could not load your pictures."
                }
            }
        }
    }

    val customAsExpressions = customExpressions.map { custom ->
        Expression(
            id = custom.id,
            label = custom.label,
            category = custom.category,
            imageUrl = custom.imageUrl
        )
    }

    val allExpressions = expressions + customAsExpressions

    val visibleExpressions =
        if (selectedCategory.value == "All") {
            allExpressions
        } else {
            allExpressions.filter {
                it.category == selectedCategory.value
            }
        }

    val sentence = selectedExpressions.joinToString(" ") {
        it.getLabel(appLanguage)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Picture communication",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Choose pictures to express what you need.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                imagePicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Text(
                text = "+ Add your own picture",
                fontWeight = FontWeight.SemiBold
            )
        }

        if (errorMessage.value.isNotBlank() && !showAddDialog.value) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = errorMessage.value,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "YOUR MESSAGE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "${selectedExpressions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = sentence.ifBlank {
                        "Your selected pictures will appear here."
                    },
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (sentence.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                if (selectedExpressions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        selectedExpressions.forEachIndexed { index, expression ->
                            val displayLabel = expression.getLabel(appLanguage)

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        start = 11.dp,
                                        end = 3.dp,
                                        top = 2.dp,
                                        bottom = 2.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = displayLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1
                                    )

                                    IconButton(
                                        onClick = {
                                            selectedExpressions.removeAt(index)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove $displayLabel",
                                            modifier = Modifier.size(15.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onSpeak(sentence) },
                        enabled = sentence.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(
                            horizontal = 8.dp,
                            vertical = 9.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )

                        Text(
                            text = " Speak",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { selectedExpressions.clear() },
                        enabled = selectedExpressions.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 9.dp
                        )
                    ) {
                        Text("Clear")
                    }

                    IconButton(
                        onClick = {
                            val favoriteId =
                                "phrase_${sentence.trim().hashCode()}"

                            onAddFavorite(
                                FavoriteItem(
                                    id = favoriteId,
                                    type = "phrase",
                                    labelOrText = sentence.trim()
                                )
                            )
                        },
                        enabled = sentence.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Save message",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(7.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory.value == category,
                    onClick = { selectedCategory.value = category },
                    label = {
                        Text(category)
                    }
                )
            }
        }

        if (selectedCategory.value == "Emergencies") {
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = EmergencyBackground
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "!",
                        color = EmergencyAccent,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.size(10.dp))

                    Text(
                        text = "Select a picture to communicate an urgent need.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmergencyAccent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Choose a picture",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${visibleExpressions.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (visibleExpressions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No pictures in this category yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    top = 3.dp,
                    bottom = 18.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = visibleExpressions,
                    key = { it.id }
                ) { expression ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ExpressionCard(
                            expression = expression,
                            selectedLanguage = appLanguage,
                            selected = selectedExpressions.any {
                                it.id == expression.id
                            },
                            onClick = {
                                val alreadySelected =
                                    selectedExpressions.any {
                                        it.id == expression.id
                                    }

                                if (alreadySelected) {
                                    selectedExpressions.removeAll {
                                        it.id == expression.id
                                    }
                                } else {
                                    selectedExpressions.add(expression)
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        OutlinedButton(
                            onClick = {
                                onAddFavorite(
                                    FavoriteItem(
                                        id = "expression_${expression.id}",
                                        type = "expression",
                                        labelOrText = expression.getLabel(appLanguage),
                                        imageUrl = expression.imageUrl
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(
                                horizontal = 5.dp,
                                vertical = 4.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )

                            Text(
                                text = " Save",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        val isCustom = customExpressions.any {
                            it.id == expression.id
                        }

                        if (isCustom) {
                            TextButton(
                                onClick = {
                                    repository?.deleteExpression(expression.id) { result ->
                                        result.onSuccess {
                                            customExpressions.removeAll {
                                                it.id == expression.id
                                            }

                                            selectedExpressions.removeAll {
                                                it.id == expression.id
                                            }

                                            errorMessage.value = ""
                                        }.onFailure { error ->
                                            errorMessage.value =
                                                error.message
                                                    ?: "Could not delete picture."
                                        }
                                    }
                                },
                                enabled = !isUploading.value
                            ) {
                                Text(
                                    text = "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog.value) {
        AlertDialog(
            onDismissRequest = {
                if (!isUploading.value) {
                    showAddDialog.value = false
                    selectedImageUri.value = null
                    errorMessage.value = ""
                }
            },
            title = {
                Text(
                    "Add picture",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = newLabel.value,
                        onValueChange = { newLabel.value = it },
                        label = {
                            Text("Picture name")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Choose a category",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        categories.filter { it != "All" }.forEach { category ->
                            FilterChip(
                                selected = newCategory.value == category,
                                onClick = { newCategory.value = category },
                                label = {
                                    Text(category)
                                }
                            )
                        }
                    }

                    if (isUploading.value) {
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(25.dp),
                                strokeWidth = 3.dp
                            )

                            Text(
                                text = "Uploading picture...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (errorMessage.value.isNotBlank()) {
                        Spacer(modifier = Modifier.height(9.dp))

                        Text(
                            text = errorMessage.value,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = selectedImageUri.value

                        if (uri == null || newLabel.value.isBlank()) {
                            errorMessage.value =
                                "Choose an image and enter its name."
                        } else {
                            isUploading.value = true
                            errorMessage.value = ""

                            CloudinaryUploadService.uploadImage(
                                context = context,
                                imageUri = uri
                            ) { uploadResult ->
                                uploadResult.onSuccess { imageUrl ->
                                    val customExpression = CustomExpression(
                                        label = newLabel.value.trim(),
                                        category = newCategory.value,
                                        imageUrl = imageUrl
                                    )

                                    repository?.saveExpression(
                                        customExpression
                                    ) { saveResult ->
                                        isUploading.value = false

                                        saveResult.onSuccess {
                                            repository?.getExpressions { loadResult ->
                                                loadResult.onSuccess { saved ->
                                                    customExpressions.clear()
                                                    customExpressions.addAll(saved)
                                                }.onFailure { error ->
                                                    errorMessage.value =
                                                        error.message
                                                            ?: "Picture saved but could not be refreshed."
                                                }
                                            }

                                            showAddDialog.value = false
                                            selectedImageUri.value = null
                                            newLabel.value = ""
                                            errorMessage.value = ""
                                        }.onFailure { error ->
                                            errorMessage.value =
                                                error.message
                                                    ?: "Could not save picture."
                                        }
                                    }
                                }.onFailure { error ->
                                    isUploading.value = false
                                    errorMessage.value =
                                        error.message
                                            ?: "Image upload failed."
                                }
                            }
                        }
                    },
                    enabled = !isUploading.value &&
                            newLabel.value.isNotBlank()
                ) {
                    Text("Upload picture")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        if (!isUploading.value) {
                            showAddDialog.value = false
                            selectedImageUri.value = null
                            errorMessage.value = ""
                        }
                    },
                    enabled = !isUploading.value
                ) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(22.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CommunicationScreenPreview() {
    ELOQUATheme {
        CommunicationScreen(
            onSpeak = {},
            selectedLanguage = "en"
        )
    }
}
