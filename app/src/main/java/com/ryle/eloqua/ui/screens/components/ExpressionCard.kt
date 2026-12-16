
package com.ryle.eloqua.ui.screens.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Help
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Accessible
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ryle.eloqua.Models.Expression

private val EloquaGreen = Color(0xFF193B32)
private val EloquaGold = Color(0xFFC6A878)
private val EloquaCream = Color(0xFFF8F7F2)

@Composable
fun ExpressionCard(
    expression: Expression,
    selected: Boolean = false,
    onClick: () -> Unit,
    selectedLanguage: String = "en"
) {
    val displayLabel = expression.getLabel(selectedLanguage)

    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            EloquaGreen
        } else {
            Color(0xFFE4E5DF)
        },
        label = "cardBorder"
    )

    val elevation by animateDpAsState(
        targetValue = if (selected) 6.dp else 2.dp,
        label = "cardElevation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.80f)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(19.dp)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFF0F1EC)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    expression.imageUrl.isNotBlank() -> {
                        AsyncImage(
                            model = expression.imageUrl,
                            contentDescription = displayLabel,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    expression.imageRes != null -> {
                        Image(
                            painter = painterResource(expression.imageRes),
                            contentDescription = displayLabel,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    else -> {
                        AnimatedAacIllustration(
                            expression = expression
                        )
                    }
                }

                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(7.dp)
                            .size(29.dp)
                            .background(EloquaGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = displayLabel,
                modifier = Modifier.fillMaxWidth(),
                color = EloquaGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            Text(
                text = expression.category.uppercase(),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(EloquaGold.copy(alpha = 0.17f))
                    .padding(horizontal = 11.dp, vertical = 4.dp),
                color = EloquaGreen,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AnimatedAacIllustration(
    expression: Expression
) {
    val label = expression.label.lowercase()

    val transition = rememberInfiniteTransition(
        label = "aacIllustration"
    )

    val floatOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "illustrationFloat"
    )

    val icon = when {
        "water" in label || "drink" in label ->
            Icons.Outlined.LocalDrink

        "food" in label || "eat" in label ->
            Icons.Outlined.Restaurant

        "toilet" in label || "bathroom" in label ->
            Icons.Outlined.Wc

        "help" in label || "emergency" in label ->
            Icons.Outlined.Help

        "love" in label || "heart" in label ->
            Icons.Outlined.Favorite

        "happy" in label || "sad" in label ||
                "feel" in label || "emotion" in label ->
            Icons.Outlined.Mood

        "more" in label ->
            Icons.Outlined.MoreHoriz

        "yes" in label || "finished" in label ->
            Icons.Outlined.Done

        "no" in label ->
            Icons.Outlined.Close

        "pain" in label || "sick" in label ->
            Icons.Outlined.Accessible

        else ->
            Icons.Outlined.Image
    }

    val accent = when {
        "help" in label || "emergency" in label ->
            Color(0xFFB84242)

        "food" in label || "eat" in label ->
            Color(0xFFC18A45)

        "water" in label || "drink" in label ->
            Color(0xFF5599B5)

        "love" in label ->
            Color(0xFFB86C78)

        else ->
            EloquaGreen
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = accent.copy(alpha = 0.055f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .background(
                    color = accent.copy(alpha = 0.09f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .size(59.dp)
                    .graphicsLayer {
                        translationY = floatOffset
                    }
            )
        }
    }
}
