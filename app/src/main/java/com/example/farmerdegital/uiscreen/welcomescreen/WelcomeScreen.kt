package com.example.farmerdegital.uiscreen.welcomescreen

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmerdegital.R
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class WelcomePage(
    @StringRes val badge: Int,
    @StringRes val title: Int,
    @StringRes val description: Int,
    @DrawableRes val imageRes: Int
)

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit = {},
    onSkip: () -> Unit = onGetStarted
) {
    val welcomePages = listOf(
        WelcomePage(
            badge = R.string.welcome_badge_1,
            title = R.string.welcome_title_1,
            description = R.string.welcome_desc_1,
            imageRes = R.drawable.img_4
        ),
        WelcomePage(
            badge = R.string.welcome_badge_2,
            title = R.string.welcome_title_2,
            description = R.string.welcome_desc_2,
            imageRes = R.drawable.img_6
        ),
        WelcomePage(
            badge = R.string.welcome_badge_3,
            title = R.string.welcome_title_3,
            description = R.string.welcome_desc_3,
            imageRes = R.drawable.img_5
        )
    )
    val pagerState = rememberPagerState(pageCount = { welcomePages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == welcomePages.lastIndex

    val infiniteTransition = rememberInfiniteTransition(label = "welcomeAmbient")

    // Slow Ken Burns zoom inside image frame (no vertical bounce)
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.08f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenBurnsScale"
    )

    // Gentle horizontal pan inside image frame
    val kenBurnsPanX by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenBurnsPanX"
    )

    // Soft breathing glow behind image card
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    // Subtle sheen sweep across primary button
    val sheenProgress by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheenProgress"
    )

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A2E14),
            Color(0xFF134E22),
            Color(0xFF061A0B)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Decorative ambient light orbs in background
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-60).dp, y = 80.dp)
                .blur(70.dp)
                .background(Color(0xFF2E7D32).copy(alpha = glowAlpha), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(220.dp)
                .offset(x = 60.dp, y = (-90).dp)
                .blur(75.dp)
                .background(Color(0xFF9CCC65).copy(alpha = glowAlpha * 0.45f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Brand + Animated Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.welcome_brand),
                    color = Color(0xFFD4E157),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                AnimatedVisibility(
                    visible = !isLastPage,
                    enter = fadeIn(tween(250)) + slideInVertically { -it / 2 },
                    exit = fadeOut(tween(200)) + slideOutVertically { -it / 2 }
                ) {
                    Text(
                        text = stringResource(id = R.string.welcome_skip),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { onSkip() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = welcomePages[pageIndex]
                val badgeText = stringResource(id = page.badge)
                val titleText = stringResource(id = page.title)
                val descriptionText = stringResource(id = page.description)
                val pageOffsetSigned = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                val pageOffsetAbs = pageOffsetSigned.absoluteValue

                val cardScale = (1f - (pageOffsetAbs * 0.10f)).coerceIn(0.90f, 1f)
                val cardAlpha = (1f - (pageOffsetAbs * 0.35f)).coerceIn(0.65f, 1f)
                val tiltY = (pageOffsetSigned * -8f).coerceIn(-10f, 10f)
                val swipeParallaxX = (pageOffsetSigned * 80f).coerceIn(-110f, 110f)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                            rotationY = tiltY
                            cameraDistance = 12f * density
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val cardShape = RoundedCornerShape(24.dp)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Soft lime glow behind the image card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(190.dp)
                                .offset(y = 14.dp)
                                .blur(28.dp)
                                .background(
                                    Color(0xFFD4E157).copy(alpha = glowAlpha * 0.55f),
                                    cardShape
                                )
                        )

                        // Image card with Ken Burns motion + swipe parallax
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(215.dp)
                                .clip(cardShape)
                                .background(Color(0xFF134E22).copy(alpha = 0.5f))
                                .border(
                                    width = 1.5.dp,
                                    color = Color(0xFFD4E157).copy(alpha = 0.5f),
                                    shape = cardShape
                                )
                        ) {
                            Image(
                                painter = painterResource(id = page.imageRes),
                                contentDescription = titleText,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationX = swipeParallaxX + kenBurnsPanX
                                        scaleX = kenBurnsScale
                                        scaleY = kenBurnsScale
                                    }
                            )

                            // Bottom gradient blend into dark green theme
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.62f to Color(0xFF0A2E14).copy(alpha = 0.25f),
                                            1.0f to Color(0xFF061A0B).copy(alpha = 0.80f)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Animated Badge
                    AnimatedContent(
                        targetState = badgeText,
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically { it / 2 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutVertically { -it / 2 })
                        },
                        label = "badgeAnim"
                    ) { badgeText ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF1B5E20).copy(alpha = 0.78f))
                                .border(1.dp, Color(0xFFD4E157).copy(alpha = 0.5f), CircleShape)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = Color(0xFFD4E157),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Animated Title
                    AnimatedContent(
                        targetState = titleText,
                        transitionSpec = {
                            (fadeIn(tween(320, delayMillis = 60)) + slideInVertically { it / 3 }) togetherWith
                                    (fadeOut(tween(200)) + slideOutVertically { -it / 3 })
                        },
                        label = "titleAnim"
                    ) { titleText ->
                        Text(
                            text = titleText,
                            color = Color.White,
                            fontSize = 27.sp,
                            lineHeight = 37.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Animated Description
                    AnimatedContent(
                        targetState = descriptionText,
                        transitionSpec = {
                            (fadeIn(tween(360, delayMillis = 120)) + slideInVertically { it / 4 }) togetherWith
                                    (fadeOut(tween(220)) + slideOutVertically { -it / 4 })
                        },
                        label = "descAnim"
                    ) { descText ->
                        Text(
                            text = descText,
                            color = Color(0xFFE8F5E9).copy(alpha = 0.88f),
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }

            // Smooth continuous page indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 20.dp)
            ) {
                repeat(welcomePages.size) { index ->
                    val currentPos = pagerState.currentPage + pagerState.currentPageOffsetFraction
                    val proximity = (1f - (currentPos - index).absoluteValue).coerceIn(0f, 1f)

                    val indicatorWidth by animateDpAsState(
                        targetValue = (8.dp + (22.dp * proximity)),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "indicatorWidth"
                    )

                    val indicatorColor by animateColorAsState(
                        targetValue = if (proximity > 0.5f) {
                            Color(0xFFD4E157)
                        } else {
                            Color.White.copy(alpha = 0.28f + (0.35f * proximity))
                        },
                        animationSpec = tween(220),
                        label = "indicatorColor"
                    )

                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(indicatorWidth)
                            .clip(CircleShape)
                            .background(indicatorColor)
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                    )
                }
            }

            // Bottom action buttons with press scale & sheen effect
            val nextInteraction = remember { MutableInteractionSource() }
            val isNextPressed by nextInteraction.collectIsPressedAsState()
            val nextScale by animateFloatAsState(
                targetValue = if (isNextPressed) 0.95f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessHigh),
                label = "nextScale"
            )

            val primaryInteraction = remember { MutableInteractionSource() }
            val isPrimaryPressed by primaryInteraction.collectIsPressedAsState()
            val primaryScale by animateFloatAsState(
                targetValue = if (isPrimaryPressed) 0.95f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessHigh),
                label = "primaryScale"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isLastPage) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        interactionSource = nextInteraction,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = nextScale
                                scaleY = nextScale
                            }
                    ) {
                        Text(
                            text = stringResource(id = R.string.welcome_next),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFD4E157),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onGetStarted()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(welcomePages.lastIndex)
                            }
                        }
                    },
                    interactionSource = primaryInteraction,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4E157),
                        contentColor = Color(0xFF0A2E14)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = primaryScale
                            scaleY = primaryScale
                        }
                        .drawWithContent {
                            drawContent()
                            val startX = size.width * sheenProgress
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.35f),
                                        Color.Transparent
                                    ),
                                    start = Offset(startX - 90f, 0f),
                                    end = Offset(startX + 90f, size.height)
                                )
                            )
                        }
                ) {
                    AnimatedContent(
                        targetState = if (isLastPage) stringResource(id = R.string.welcome_start) else stringResource(id = R.string.welcome_login_now),
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutVertically { -it / 3 })
                        },
                        label = "primaryButtonText"
                    ) { label ->
                        Text(
                            text = label,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}