
package com.ryle.eloqua.ui.screens.mainscreens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.ryle.eloqua.ui.theme.ELOQUATheme
import kotlinx.coroutines.launch

private val ForestGreen = Color(0xFF193B32)
private val WarmIvory = Color(0xFFF8F7F2)
private val SoftSage = Color(0xFFDCE8DE)
private val ChampagneGold = Color(0xFFC6A878)
private val TextMuted = Color(0xFF718078)
private val PureWhite = Color.White

private data class OnboardingPage(
    val eyebrow: String,
    val title: String,
    val description: String,
    val highlight: String,
    val icon: ImageVector
)

private val onboardingPages = listOf(
    OnboardingPage(
        eyebrow = "WELCOME TO ELOQUA",
        title = "Your voice.\nYour world.",
        description = "Everyone deserves to be heard. ELOQUA gives you new ways to express yourself with confidence.",
        highlight = "Every expression matters.",
        icon = Icons.Outlined.RecordVoiceOver
    ),
    OnboardingPage(
        eyebrow = "COMMUNICATE FREELY",
        title = "More ways to\nsay what matters.",
        description = "Use expressive picture cards, type your thoughts or turn your words into natural speech.",
        highlight = "Communication, your way.",
        icon = Icons.Outlined.ChatBubbleOutline
    ),
    OnboardingPage(
        eyebrow = "MADE FOR EVERYDAY LIFE",
        title = "Be understood.\nBe independent.",
        description = "Keep favourite expressions close and access important emergency messages whenever you need them.",
        highlight = "Your voice goes everywhere.",
        icon = Icons.Outlined.FavoriteBorder
    )
)

@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    onGetStarted: () -> Unit = {}
) {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { onboardingPages.size }
    )

    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == onboardingPages.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvory)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 25.dp)
    ) {

        // BRAND HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(ForestGreen, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "E",
                    color = ChampagneGold,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column {
                Text(
                    text = "ELOQUA",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.5.sp,
                    color = ForestGreen
                )

                Text(
                    text = "THE POWER OF EXPRESSION",
                    fontSize = 8.sp,
                    letterSpacing = 1.3.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(
                onClick = onGetStarted,
                enabled = !isLastPage
            ) {
                Text(
                    text = "Skip",
                    color = if (isLastPage) {
                        TextMuted.copy(alpha = 0.4f)
                    } else {
                        TextMuted
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // ONBOARDING PAGES
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->

            val item = onboardingPages[page]

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OnboardingArtwork(
                    page = page,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.05f)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = item.eyebrow,
                    color = ChampagneGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = item.title,
                    color = ForestGreen,
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-1).sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = item.description,
                    color = TextMuted,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 9.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    color = SoftSage.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = item.highlight,
                        color = ForestGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            horizontal = 17.dp,
                            vertical = 10.dp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // PAGE INDICATORS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            onboardingPages.indices.forEach { index ->

                val selected = currentPage == index

                val width by animateFloatAsState(
                    targetValue = if (selected) 28f else 8f,
                    animationSpec = tween(300),
                    label = "page_indicator"
                )

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(width.dp)
                        .height(8.dp)
                        .background(
                            color = if (selected) {
                                ForestGreen
                            } else {
                                ChampagneGold.copy(alpha = 0.4f)
                            },
                            shape = CircleShape
                        )
                )
            }
        }

        // BOTTOM ACTION
        Button(
            onClick = {
                if (isLastPage) {
                    onGetStarted()
                } else {
                    scope.launch {
                        pagerState.animateScrollToPage(currentPage + 1)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = PureWhite
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 0.dp
            ),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            Text(
                text = if (isLastPage) "Get Started" else "Continue",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(17.dp))

        Text(
            text = "A voice for every thought.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun OnboardingArtwork(
    page: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {

        // BACKGROUND CIRCLE
        Box(
            modifier = Modifier
                .fillMaxHeight(0.88f)
                .aspectRatio(1f)
                .background(
                    color = SoftSage.copy(alpha = 0.65f),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .fillMaxHeight(0.68f)
                .aspectRatio(1f)
                .background(
                    color = WarmIvory,
                    shape = CircleShape
                )
        )

        // CENTRAL ARTWORK
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Box(
                modifier = Modifier
                    .size(156.dp)
                    .background(
                        ForestGreen,
                        RoundedCornerShape(43.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = page,
                    label = "onboarding_artwork"
                ) { targetPage ->

                    when (targetPage) {
                        0 -> Icon(
                            imageVector = Icons.Outlined.RecordVoiceOver,
                            contentDescription = "Voice communication",
                            tint = ChampagneGold,
                            modifier = Modifier.size(91.dp)
                        )

                        1 -> Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = "Communication tools",
                            tint = ChampagneGold,
                            modifier = Modifier.size(91.dp)
                        )

                        else -> Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Everyday support",
                            tint = ChampagneGold,
                            modifier = Modifier.size(91.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(50.dp),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 17.dp,
                        vertical = 11.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (page) {
                            0 -> Icons.Outlined.VolumeUp
                            1 -> Icons.Outlined.Mic
                            else -> Icons.Outlined.TouchApp
                        },
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(9.dp))

                    Text(
                        text = when (page) {
                            0 -> "Every voice deserves to be heard"
                            1 -> "Express yourself in your own way"
                            else -> "Confidence in every moment"
                        },
                        color = ForestGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // DECORATIVE DETAILS
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 23.dp, end = 25.dp)
                .size(17.dp)
                .background(ChampagneGold, CircleShape)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 42.dp, start = 28.dp)
                .size(11.dp)
                .background(
                    ForestGreen.copy(alpha = 0.55f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 58.dp, start = 32.dp)
                .size(8.dp)
                .background(
                    ChampagneGold.copy(alpha = 0.7f),
                    CircleShape
                )
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun OnboardingScreenPreview() {
    ELOQUATheme {
        OnboardingScreen()
    }
}
