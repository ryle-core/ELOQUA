
package com.ryle.eloqua.ui.screens.mainscreens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Forest = Color(0xFF193B32)
private val DeepForest = Color(0xFF102B25)
private val Gold = Color(0xFFC6A878)
private val Cream = Color(0xFFF8F7F2)
private val MutedCream = Color(0xFFD9DED8)

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.88f) }
    val textAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(850))
        }
        launch {
            logoScale.animateTo(
                1f,
                tween(850, easing = FastOutSlowInEasing)
            )
        }

        delay(500)
        textAlpha.animateTo(1f, tween(650))

        launch {
            progress.animateTo(
                1f,
                tween(4000, easing = LinearEasing)
            )
        }

        delay(3850)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF254B3F),
                        Forest,
                        DeepForest
                    )
                )
            )
    ) {
        // Soft background decoration
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(240.dp)
                .offset(x = 100.dp, y = (-100).dp)
                .background(
                    Gold.copy(alpha = 0.045f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(200.dp)
                .offset(x = (-100).dp, y = 100.dp)
                .background(
                    Cream.copy(alpha = 0.025f),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.7f))

            // Animated tap-to-speak illustration
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .background(
                            Color.White.copy(alpha = 0.035f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(178.dp)
                            .background(
                                Color.White.copy(alpha = 0.045f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        TapToSpeakIllustration(
                            modifier = Modifier.size(160.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "ELOQUA",
                color = Cream,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 7.sp,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(3.dp)
                    .background(Gold, RoundedCornerShape(50))
                    .alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(17.dp))

            Text(
                text = "EVERY VOICE MATTERS",
                color = Gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(9.dp))

            Text(
                text = "Express yourself. Be understood.",
                color = MutedCream.copy(alpha = 0.8f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.weight(0.8f))

            // Loading indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 42.dp)
                    .alpha(textAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.48f)
                        .height(3.dp)
                        .background(
                            Cream.copy(alpha = 0.16f),
                            RoundedCornerShape(50)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value)
                            .fillMaxHeight()
                            .background(
                                Gold,
                                RoundedCornerShape(50)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(13.dp))

                Text(
                    text = "A VOICE FOR EVERYONE",
                    color = Cream.copy(alpha = 0.48f),
                    fontSize = 9.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun TapToSpeakIllustration(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(
        label = "tap_to_speak"
    )

    val tap = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tap"
    )

    val wave = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ),
        label = "wave"
    )

    Canvas(modifier = modifier) {
        val s = size.width / 160f
        val cx = size.width / 2
        val cy = size.height / 2

        // Speech bubble
        val bubble = Path().apply {
            moveTo(cx - 43 * s, cy - 37 * s)
            quadraticTo(
                cx - 43 * s, cy - 48 * s,
                cx - 31 * s, cy - 48 * s
            )
            lineTo(cx + 34 * s, cy - 48 * s)
            quadraticTo(
                cx + 46 * s, cy - 48 * s,
                cx + 46 * s, cy - 36 * s
            )
            lineTo(cx + 46 * s, cy + 12 * s)
            quadraticTo(
                cx + 46 * s, cy + 24 * s,
                cx + 34 * s, cy + 24 * s
            )
            lineTo(cx - 12 * s, cy + 24 * s)
            lineTo(cx - 35 * s, cy + 43 * s)
            lineTo(cx - 30 * s, cy + 24 * s)
            quadraticTo(
                cx - 43 * s, cy + 24 * s,
                cx - 43 * s, cy + 12 * s
            )
            close()
        }

        drawPath(
            path = bubble,
            color = Cream,
            style = Stroke(
                width = 3.5f * s,
                cap = StrokeCap.Round
            )
        )

        // Three gold communication dots
        listOf(-21f, 0f, 21f).forEach { x ->
            drawCircle(
                color = Gold,
                radius = 4.5f * s,
                center = Offset(cx + x * s, cy - 12 * s)
            )
        }

        // Sound wave beside the speech bubble
        val radius = (9f + wave.value * 12f) * s
        drawArc(
            color = Gold.copy(alpha = 1f - wave.value),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(
                cx + 37 * s - radius,
                cy - 38 * s - radius
            ),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = 2.5f * s)
        )

        // Tapping finger
        val movement = tap.value * 4f * s

        rotate(
            degrees = -28f,
            pivot = Offset(cx + 24 * s, cy + 30 * s)
        ) {
            drawLine(
                color = Cream,
                start = Offset(
                    cx + 26 * s,
                    cy + 57 * s + movement
                ),
                end = Offset(
                    cx + 7 * s,
                    cy + 12 * s + movement
                ),
                strokeWidth = 13f * s,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = Gold,
                radius = 6.5f * s,
                center = Offset(
                    cx + 7 * s,
                    cy + 12 * s + movement
                )
            )
        }
    }
}

@Preview(
    name = "ELOQUA Splash Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SplashScreenPreview() {
    MaterialTheme {
        SplashScreen(onFinished = {})
    }
}
