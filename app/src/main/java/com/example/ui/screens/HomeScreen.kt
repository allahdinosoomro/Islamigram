package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.IslamigramViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: IslamigramViewModel,
    onNavigate: (String) -> Unit
) {
    val currentUser by viewModel.user.collectAsState()
    val currentTime by viewModel.currentTime.collectAsState()
    val countdown by viewModel.countdownToNextPrayer.collectAsState()
    val pName by viewModel.nextPrayerName.collectAsState()
    val ramadanText by viewModel.ramadanCountdownText.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_scaffold"),
        containerColor = LightBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(IslamicGreenMedium)
                                .border(1.5.dp, IslamicGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "I",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Islamigram",
                            color = TextDark,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    }
                },
                actions = {
                    // Admin dashboard button
                    IconButton(
                        onClick = { onNavigate("admin") },
                        modifier = Modifier.testTag("admin_panel_trigger")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Admin Moderation Panel",
                            tint = IslamicGreenMedium,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    // Profile button
                    IconButton(
                        onClick = { onNavigate("profile") },
                        modifier = Modifier.testTag("profile_trigger")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Profile Page",
                            tint = IslamicGreenMedium,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, TextDark.copy(alpha = 0.05f)),
                        RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Home Tab (Active)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { /* Active */ }
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IslamicGreenDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = "Home",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Home",
                            color = IslamicGreenDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Feed Tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onNavigate("videos") }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Feed",
                            tint = TextDark.copy(alpha = 0.5f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Feed",
                            color = TextDark.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Explore Tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onNavigate("lessons") }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = "Explore",
                            tint = TextDark.copy(alpha = 0.5f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Explore",
                            color = TextDark.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Profile Tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onNavigate("profile") }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profile",
                            tint = TextDark.copy(alpha = 0.5f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Profile",
                            color = TextDark.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            
            // 1. Interactive Custom Spiritual Header / Welcome Card
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(IslamicGreenDark, IslamicGreenMedium)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Assalamu Alaikum,",
                                    color = SandalwoodCream.copy(alpha = 0.6f),
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = currentUser?.name ?: "Brother Bilal",
                                    color = PureWhite,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("user_welcome_name")
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PureWhite.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Global Azaan Live",
                                    color = PureWhite,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "NEXT PRAYER: $pName",
                                    color = IslamicGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = countdown,
                                    color = PureWhite,
                                    fontSize = 28.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "LOCATION",
                                    color = IslamicGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "London, UK",
                                    color = SandalwoodCream,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Good Deeds panel
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PureWhite.copy(alpha = 0.1f))
                                    .border(1.dp, PureWhite.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "GOOD DEEDS",
                                    color = PureWhite.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${currentUser?.goodDeedPoints ?: 150} pts",
                                    color = PureWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Ramadan / Rank panel
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IslamicGold.copy(alpha = 0.2f))
                                    .border(1.dp, IslamicGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "RAMADAN SPIRIT",
                                    color = IslamicGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ramadanText,
                                    color = IslamicGold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Halal Ads Banner (Non-Alcohol, Non-Music, Clean Campaigns)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = PureWhite,
                    contentColor = TextDark
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TextDark.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(IslamicGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "HALAL SPONSOR",
                            color = PureWhite,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Noble Quran Translation project. Donate now to earn Sadaqah Jariyah!",
                        fontSize = 11.sp,
                        color = TextDark.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Launch,
                        contentDescription = "Donate",
                        tint = IslamicGold,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onNavigate("quran") }
                    )
                }
            }

            // Grid Title
            Text(
                text = "PRIMARY SECTIONS",
                color = TextDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
            )

            // 3. Grid of 6 interactive widgets (required: home page buttons grid of 6 widgets)
            GridOfWidgets(onNavigate)

            Spacer(modifier = Modifier.height(24.dp))

            // Study Study Quran Shortcut Box
            Card(
                onClick = { onNavigate("quran") },
                colors = CardDefaults.cardColors(
                    containerColor = PureWhite,
                    contentColor = TextDark
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, TextDark.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("quran_shortcut_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(ColorQuranBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = "Quran Audio",
                            tint = ColorQuranFg,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Interactive Quran Library",
                            color = TextDark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Audio Recitations, Transliteration & Tafseer",
                            color = TextDark.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Go to Quran",
                        tint = IslamicGreenMedium,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GridOfWidgets(onNavigate: (String) -> Unit) {
    val items = listOf(
        WidgetConfig(
            title = "Islamic Videos",
            icon = Icons.Filled.PlayCircle,
            route = "videos",
            description = "Short reminds, duayen, seerah stories.",
            badge = "LIVE",
            tag = "widget_videos"
        ),
        WidgetConfig(
            title = "Islamic Lessons",
            icon = Icons.Filled.AutoStories,
            route = "lessons",
            description = "Track Quran, Hadithes & Fiqh basics.",
            badge = "NEW",
            tag = "widget_lessons"
        ),
        WidgetConfig(
            title = "Halal Memes",
            icon = Icons.Filled.EmojiEmotions,
            route = "memes",
            description = "Jokes & daily Fajr struggles.",
            badge = "FUN",
            tag = "widget_memes"
        ),
        WidgetConfig(
            title = "Verified News",
            icon = Icons.Filled.Campaign,
            route = "news",
            description = "Charity campaigns, youth meetups.",
            badge = "EVENTS",
            tag = "widget_news"
        ),
        WidgetConfig(
            title = "Global Azaans",
            icon = Icons.Filled.VolumeUp,
            route = "azaan",
            description = "Prayer counts around different zones.",
            badge = "REAL",
            tag = "widget_azaan"
        ),
        WidgetConfig(
            title = "Ummah Connect",
            icon = Icons.Filled.Forum,
            route = "chat_list",
            description = "Groups and challenger challenges.",
            badge = "CHAT",
            tag = "widget_connect"
        )
    )

    // Using Column/Row layout to guarantee visual stability and scroll support on all devices
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (i in items.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Item 1
                Box(modifier = Modifier.weight(1f)) {
                    WidgetButton(items[i], onNavigate)
                }
                
                // Item 2
                Box(modifier = Modifier.weight(1f)) {
                    if (i + 1 < items.size) {
                        WidgetButton(items[i + 1], onNavigate)
                    } else {
                        Spacer(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetButton(config: WidgetConfig, onNavigate: (String) -> Unit) {
    val colors = getWidgetColors(config.route)
    Card(
        onClick = { onNavigate(config.route) },
        colors = CardDefaults.cardColors(
            containerColor = PureWhite,
            contentColor = TextDark
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, TextDark.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .testTag(config.tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = config.icon,
                        contentDescription = config.title,
                        tint = colors.fg,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // Tiny decorative badge Style
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = config.badge,
                        color = colors.fg,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column {
                Text(
                    text = config.title,
                    color = TextDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = config.description,
                    color = TextDark.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    maxLines = 2
                )
            }
        }
    }
}

fun getWidgetColors(route: String): SelectedWidgetColors {
    return when (route) {
        "videos" -> SelectedWidgetColors(
            bg = ColorVideoBg,
            fg = ColorVideoFg,
            badgeBg = ColorVideoBg.copy(alpha = 0.4f),
            badgeFg = ColorVideoFg
        )
        "lessons" -> SelectedWidgetColors(
            bg = ColorLessonsBg,
            fg = ColorLessonsFg,
            badgeBg = ColorLessonsBg.copy(alpha = 0.4f),
            badgeFg = ColorLessonsFg
        )
        "memes" -> SelectedWidgetColors(
            bg = ColorMemesBg,
            fg = ColorMemesFg,
            badgeBg = ColorMemesBg.copy(alpha = 0.4f),
            badgeFg = ColorMemesFg
        )
        "chat_list" -> SelectedWidgetColors(
            bg = ColorConnectBg,
            fg = ColorConnectFg,
            badgeBg = ColorConnectBg.copy(alpha = 0.4f),
            badgeFg = ColorConnectFg
        )
        "news" -> SelectedWidgetColors(
            bg = ColorEventsBg,
            fg = ColorEventsFg,
            badgeBg = ColorEventsBg.copy(alpha = 0.4f),
            badgeFg = ColorEventsFg
        )
        else -> SelectedWidgetColors(
            bg = ColorQuranBg,
            fg = ColorQuranFg,
            badgeBg = ColorQuranBg.copy(alpha = 0.4f),
            badgeFg = ColorQuranBg
        )
    }
}

data class SelectedWidgetColors(
    val bg: Color,
    val fg: Color,
    val badgeBg: Color,
    val badgeFg: Color
)

data class WidgetConfig(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val description: String,
    val badge: String,
    val tag: String
)
