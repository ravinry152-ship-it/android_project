package com.example.farmerdegital.uiscreen.welcomescreen

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.farmerdegital.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class WelcomePage(
    val badge: String,
    val title: String,
    val description: String,
    @DrawableRes val imageRes: Int
)

private val welcomePages = listOf(
    WelcomePage(
        badge = "កសិកម្មទំនើប",
        title = "គ្រប់គ្រងកសិដ្ឋាន\nងាយស្រួលជាងមុន",
        description = "តាមដានការដាំដុះ ការប្រើប្រាស់ជី និងកត់ត្រាទិន្នផលកសិកម្មរបស់អ្នកបានគ្រប់ពេលវេលា។",
        imageRes = R.drawable.img_4
    ),
    WelcomePage(
        badge = "ទីផ្សារផ្ទាល់",
        title = "លក់កសិផលផ្ទាល់\nទៅកាន់ទីផ្សារ",
        description = "ភ្ជាប់កសិករដោយផ្ទាល់ជាមួយអ្នកទិញ និងឈ្មួញកណ្តាល ទទួលបានតម្លៃសមរម្យ និងតម្លាភាព។",
        imageRes = R.drawable.img_6
    ),
    WelcomePage(
        badge = "ព័ត៌មានកសិកម្ម",
        title = "ទទួលបានព័ត៌មាន\nនិងបច្ចេកទេសថ្មីៗ",
        description = "ស្វែងយល់ពីតម្លៃទីផ្សារ ការព្យាករណ៍អាកាសធាតុ និងវិធីសាស្ត្រដាំដុះដែលមានប្រសិទ្ធភាព។",
        imageRes = R.drawable.img_5
    )
)

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit = {},
    onSkip: () -> Unit = onGetStarted
) {
    val pagerState = rememberPagerState(pageCount = { welcomePages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == welcomePages.lastIndex

    // Subtle floating animation for full banner/card image
    val infiniteTransition = rememberInfiniteTransition(label = "welcomeAmbient")
    val floatOffsetY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatOffsetY"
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
                    text = "FARMER DIGITAL",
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
                        text = "រំលង",
                        color = Color.White.copy(alpha = 0.8f),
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
                val pageOffset = (
                        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                        ).absoluteValue

                val scale = (1f - (pageOffset * 0.12f)).coerceIn(0.88f, 1f)
                val alpha = (1f - (pageOffset * 0.35f)).coerceIn(0.6f, 1f)

                // Staggered entrance when page becomes active
                var showBadge by remember(pageIndex) { mutableStateOf(false) }
                var showTitle by remember(pageIndex) { mutableStateOf(false) }
                var showDesc by remember(pageIndex) { mutableStateOf(false) }

                LaunchedEffect(pagerState.currentPage, pageIndex) {
                    if (pagerState.currentPage == pageIndex) {
                        showBadge = false
                        showTitle = false
                        showDesc = false
                        delay(60)
                        showBadge = true
                        delay(90)
                        showTitle = true
                        delay(110)
                        showDesc = true
                    } else {
                        showBadge = true
                        showTitle = true
                        showDesc = true
                    }
                }

                val badgeAlpha by animateFloatAsState(
                    targetValue = if (showBadge) 1f else 0f,
                    animationSpec = tween(350),
                    label = "badgeAlpha"
                )
                val badgeOffset by animateDpAsState(
                    targetValue = if (showBadge) 0.dp else 16.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "badgeOffset"
                )

                val titleAlpha by animateFloatAsState(
                    targetValue = if (showTitle) 1f else 0f,
                    animationSpec = tween(400),
                    label = "titleAlpha"
                )
                val titleOffset by animateDpAsState(
                    targetValue = if (showTitle) 0.dp else 22.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "titleOffset"
                )

                val descAlpha by animateFloatAsState(
                    targetValue = if (showDesc) 1f else 0f,
                    animationSpec = tween(450),
                    label = "descAlpha"
                )
                val descOffset by animateDpAsState(
                    targetValue = if (showDesc) 0.dp else 26.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "descOffset"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Full rectangular / rounded card image (not circular)
                    val cardShape = RoundedCornerShape(24.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                            .offset(y = floatOffsetY.dp)
                            .clip(cardShape)
                            .background(Color(0xFF134E22).copy(alpha = 0.5f))
                            .border(
                                width = 1.5.dp,
                                color = Color(0xFFD4E157).copy(alpha = 0.45f),
                                shape = cardShape
                            )
                    ) {
                        Image(
                            painter = painterResource(id = page.imageRes),
                            contentDescription = page.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Bottom gradient blend so image melts smoothly into dark green theme
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.65f to Color(0xFF0A2E14).copy(alpha = 0.25f),
                                        1.0f to Color(0xFF061A0B).copy(alpha = 0.78f)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Badge pill
                    Box(
                        modifier = Modifier
                            .offset(y = badgeOffset)
                            .graphicsLayer { this.alpha = badgeAlpha }
                            .clip(CircleShape)
                            .background(Color(0xFF1B5E20).copy(alpha = 0.75f))
                            .border(1.dp, Color(0xFFD4E157).copy(alpha = 0.5f), CircleShape)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = page.badge,
                            color = Color(0xFFD4E157),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Title
                    Text(
                        text = page.title,
                        color = Color.White,
                        fontSize = 27.sp,
                        lineHeight = 37.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .offset(y = titleOffset)
                            .graphicsLayer { this.alpha = titleAlpha }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Description
                    Text(
                        text = page.description,
                        color = Color(0xFFE8F5E9).copy(alpha = 0.88f),
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .offset(y = descOffset)
                            .graphicsLayer { this.alpha = descAlpha }
                    )
                }
            }

            // Page indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 20.dp)
            ) {
                repeat(welcomePages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 8.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "indicatorWidth"
                    )
                    val indicatorColor by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFFD4E157) else Color.White.copy(alpha = 0.3f),
                        animationSpec = tween(300),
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

            // Bottom action buttons with press scale animation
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
                            text = "បន្ទាប់",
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
                ) {
                    AnimatedContent(
                        targetState = if (isLastPage) "ចាប់ផ្តើមប្រើប្រាស់" else "ចូលប្រើភ្លាម",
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