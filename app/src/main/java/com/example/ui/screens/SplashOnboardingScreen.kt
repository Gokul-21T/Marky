package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashOnboardingScreen(
    currentStep: String, // "SPLASH" or "ONBOARDING"
    onFinishedSplash: () -> Unit,
    onFinishedOnboarding: () -> Unit
) {
    if (currentStep == "SPLASH") {
        SplashScreen(onFinished = onFinishedSplash)
    } else {
        OnboardingScreen(onFinished = onFinishedOnboarding)
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "Alpha"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1.2f else 0.8f,
        animationSpec = tween(durationMillis = 1500, easing = EaseOutBack),
        label = "Scale"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BgSlate, Color(0xFF070B14))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(24.dp)
                .alpha(alphaAnim)
        ) {
            // Visual Logo Icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp * scaleAnim)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.radialGradient(listOf(GoldAmber, DarkGold)))
                    .testTag("splash_logo")
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "RentMap Logo",
                    tint = BgSlate,
                    modifier = Modifier.size(52.dp)
                )
                // Distinctive "R" symbol overlapping
                Text(
                    text = "R",
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = CreamWhite,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "RentMap",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = CreamWhite,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Discover Renting Visually",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = LightGold,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            CircularProgressIndicator(
                color = GoldAmber,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradientColor: Color
)

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    var currentPage by remember { mutableStateOf(0) }
    
    val pages = listOf(
        OnboardingPage(
            title = "Interactive Explorer Map",
            description = "Discover high-quality rental opportunities geographically using beautiful location-based pins on an immersive dark-mesh canvas.",
            icon = Icons.Default.Map,
            gradientColor = GoldAmber
        ),
        OnboardingPage(
            title = "Intelligent AI Assistant",
            description = "Leverage Gemini to audit listings for fraud safety, estimate realistic regional market rates, and generate advertising descriptions with one tap.",
            icon = Icons.Default.Psychology,
            gradientColor = AccentBlue
        ),
        OnboardingPage(
            title = "Direct Real-Time Chat",
            description = "Inquire instantly with certified property owners through real-time Messaging, preloaded inquiry templates, and live typing feeds.",
            icon = Icons.Default.RecordVoiceOver,
            gradientColor = SuccessGreen
        )
    )

    val page = pages[currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        // Skip Button
        Text(
            text = "Skip",
            style = MaterialTheme.typography.labelLarge.copy(
                color = MediumSlate,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clickable { onFinished() }
                .padding(8.dp)
                .testTag("skip_onboarding_button")
        )

        // Core Page Contents
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rounded Icon Box with glow background
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(page.gradientColor.copy(alpha = 0.15f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = page.gradientColor,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Text Titles
            Text(
                text = page.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = CreamWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = LightSlate,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Bottom Controls Layout (Indicators & Next FAB)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Page Dot Indicator
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.forEachIndexed { index, _ ->
                    val width = if (index == currentPage) 24.dp else 8.dp
                    val color = if (index == currentPage) GoldAmber else BorderSlate
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            // Next / Finish Button
            FloatingActionButton(
                onClick = {
                    if (currentPage < pages.size - 1) {
                        currentPage++
                    } else {
                        onFinished()
                    }
                },
                containerColor = GoldAmber,
                contentColor = BgSlate,
                shape = CircleShape,
                modifier = Modifier.testTag("onboarding_next_fab")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Page"
                )
            }
        }
    }
}
