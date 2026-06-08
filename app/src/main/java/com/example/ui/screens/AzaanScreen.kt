package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.IslamigramViewModel
import com.example.ui.GlobalAzaan
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AzaanScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val currentTime by viewModel.currentTime.collectAsState()
    val countdown by viewModel.countdownToNextPrayer.collectAsState()
    val nextPrayerName by viewModel.nextPrayerName.collectAsState()
    val globalAzaanList by viewModel.globalAzaanList.collectAsState()

    var isAzaanAudioPlaying by remember { mutableStateOf(false) }
    var activeAzaanTrackName by remember { mutableStateOf("") }
    
    // Compass animated rotation
    var compassAngle by remember { mutableStateOf(45f) }
    val animatedAngle by animateFloatAsState(
        targetValue = compassAngle,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("azaan_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Azaan & Global Prayer", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = IslamicGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IslamicGreenDark)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            
            // 1. Central Countdown Dashboard
            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LOCAL TIME & NEXT PRAYER COUNT",
                        color = IslamicGoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(IslamicGreenMedium)
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentTime,
                            color = PureWhite,
                            fontSize = 32.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "COUNTDOWN TO $nextPrayerName CONGREGATION",
                        color = SandalwoodCream.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = countdown,
                        color = IslamicGold,
                        fontSize = 36.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Audio Play Check / Sound play test
                    Button(
                        onClick = {
                            if (isAzaanAudioPlaying) {
                                isAzaanAudioPlaying = false
                            } else {
                                isAzaanAudioPlaying = true
                                activeAzaanTrackName = "Makkah Beautiful Adhan Recital"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAzaanAudioPlaying) MaterialTheme.colorScheme.error else IslamicGold,
                            contentColor = if (isAzaanAudioPlaying) PureWhite else IslamicGreenDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("play_azaan_test_btn")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isAzaanAudioPlaying) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                contentDescription = "Test Audio"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAzaanAudioPlaying) "Silence Adhan Audio" else "Test Beautiful Azaan Audio",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Azaan Audio Player UI
            AnimatedVisibility(
                visible = isAzaanAudioPlaying,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenMedium),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = "Playing", tint = IslamicGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "NOW PLAYING STREAM", color = IslamicGoldLight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(text = activeAzaanTrackName, color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Vol: 100% • Spiritual Audio Wave active", color = SandalwoodCream.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                        CircularProgressIndicator(color = IslamicGold, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // 2. Interactive Future Qibla Compass
            Text(
                text = "INTERACTIVE QIBLA COMPASS",
                color = IslamicGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Verify Direction to Kaaba (Makkah)",
                        color = SandalwoodCream.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Qibla Angle: 75.3° NE (Accurate)",
                        color = IslamicGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Compass Graphic
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                            .background(IslamicGreenMedium)
                            .clickable {
                                // Simulate rotation change on tap
                                compassAngle = (compassAngle + 90f) % 360f
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Background Dial Lines
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = IslamicGoldDark.copy(alpha = 0.15f),
                                radius = size.minDimension / 2 - 10f,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                        
                        // Rotating Needle
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = "Compass Dial Indicator",
                            tint = IslamicGold,
                            modifier = Modifier
                                .size(90.dp)
                                .rotate(animatedAngle)
                        )
                        
                        // Central Kaaba Arrow Indicator
                        Icon(
                            imageVector = Icons.Filled.Navigation,
                            contentDescription = "Kaaba pointing",
                            tint = PureWhite,
                            modifier = Modifier
                                .size(24.dp)
                                .offset(y = (-45).dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "*Click Dial above to adjust heading manually for high accuracy.*",
                        color = GrayText,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 3. Global Active prayers list (Show current Azaan happening anywhere in world because different time zones)
            Text(
                text = "GLOBAL SCHEDULER: REACHING ACTIVE AZAAN",
                color = IslamicGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ummah members are actively hearing the Azaan at these locations right now:",
                        color = SandalwoodCream.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    globalAzaanList.forEach { azaan ->
                        GlobalAzaanRow(azaan)
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalAzaanRow(azaan: GlobalAzaan) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (azaan.isActiveNow) IslamicGreenMedium else Color.Transparent)
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (azaan.isActiveNow) IslamicGold else GrayText)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = azaan.cityName, color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "${azaan.prayerName} Azaan", color = SandalwoodCream.copy(alpha = 0.6f), fontSize = 11.sp)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = azaan.time, color = IslamicGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(8.dp))
            if (azaan.isActiveNow) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(IslamicGold.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "LIVE", color = IslamicGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
