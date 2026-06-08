package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToAuth: () -> Unit) {
    // Entrance animations
    val scale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(30f) }
    val subtitleAlpha = remember { Animatable(0f) }
    
    // Progress tracking for loader
    var progress by remember { mutableStateOf(0f) }
    var statusText by remember { mutableStateOf("Bismillah Ar-Rahman Ar-Rahim...") }
    
    // Fade out state for clean route transitions
    var isTransitioningOut by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (isTransitioningOut) 0f else 1f,
        animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing),
        label = "Screen Fade Out"
    )

    // Sequence trigger
    LaunchedEffect(key1 = true) {
        // Step 1: Scale up the sacred geometry logo with a spring bounce
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        
        // Step 2: Rotate the geometric layers
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(key1 = true) {
        delay(300)
        // Step 3: Slide up and fade in the title
        titleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing)
        )
    }

    LaunchedEffect(key1 = true) {
        delay(300)
        titleOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    LaunchedEffect(key1 = true) {
        delay(1000)
        // Step 4: Fade in the tagline description
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        )
    }

    // Progress bar animation & simulated initialization sequence
    LaunchedEffect(key1 = true) {
        // Over a duration of ~2500ms, increment progress smoothly
        val steps = 50
        for (i in 1..steps) {
            delay(50)
            progress = i / steps.toFloat()
            
            // Periodically cycle status texts to feel authentic
            statusText = when {
                progress < 0.25f -> "Bismillah Ar-Rahman Ar-Rahim..."
                progress < 0.50f -> "Calibrating prayer countdowns..."
                progress < 0.75f -> "Aligning spiritual wisdom..."
                else -> "Striving for Ihsan..."
            }
        }
        
        // Final transition trigger - fade out screen then navigate
        delay(200)
        isTransitioningOut = true
        delay(600) // matches screenAlpha fadeout animation duration
        onNavigateToAuth()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1E16), // Dark premium green root
                        IslamicGreenDark, // 0xFF1B4332
                        Color(0xFF04100B)  // Midnight emerald shadows
                    )
                )
            )
            .alpha(screenAlpha)
            .testTag("splash_container"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .windowInsetsPadding(WindowInsets.systemBars),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Invisible spacing at the top to balance the bottom content
            Spacer(modifier = Modifier.height(40.dp))

            // 1. Central Branded Sacred Geometry Layer (Rub el Hizb element)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .scale(scale.value),
                    contentAlignment = Alignment.Center
                ) {
                    // Accent Outer Aura Glow
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .border(1.dp, IslamicGold.copy(alpha = 0.25f), CircleShape)
                    )

                    // Rotating Layer 1 (Outer Rub el Hizb Square)
                    Box(
                        modifier = Modifier
                            .size(115.dp)
                            .graphicsLayer { rotationZ = rotation.value }
                            .border(2.5.dp, IslamicGold, RoundedCornerShape(14.dp))
                            .background(IslamicGreenDark.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    )

                    // Rotating Layer 2 (Inner Rub el Hizb Square rotated 45 degrees offset)
                    Box(
                        modifier = Modifier
                            .size(115.dp)
                            .graphicsLayer { rotationZ = -rotation.value - 45f }
                            .border(2.5.dp, IslamicGold.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                            .background(IslamicGreenMedium.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    )

                    // Central Solid Logo Circle
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(IslamicGreenVibrant, IslamicGreenMedium)
                                )
                            )
                            .border(1.5.dp, IslamicGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mosque,
                            contentDescription = "Islamigram Mosque Logo",
                            tint = IslamicGold,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // 2. Beautiful Brand Typography headings (Serif & Elegant pairing)
                Text(
                    text = "Islamigram",
                    color = IslamicGold,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 2.sp,
                    modifier = Modifier
                        .alpha(titleAlpha.value)
                        .offset(y = titleOffsetY.value.dp)
                        .testTag("splash_title")
                )

                Text(
                    text = "The Modern Spiritual Hub for the Ummah",
                    color = SandalwoodCream.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .alpha(subtitleAlpha.value)
                        .padding(top = 10.dp, start = 12.dp, end = 12.dp)
                )
            }

            // 3. Bottom Loader & Spiritual Status cycle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subtle linear loading indicator matching gold accents
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = IslamicGold,
                    trackColor = IslamicGreenMedium.copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Beautiful changing message tracking progress phases
                Text(
                    text = statusText,
                    color = SandalwoodCream.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
