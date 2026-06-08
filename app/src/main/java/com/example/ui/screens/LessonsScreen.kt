package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.IslamigramViewModel
import com.example.data.LessonEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonsScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val lessons by viewModel.allLessons.collectAsState()
    val activeLesson by viewModel.studyLesson.collectAsState()

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedLessonForReview by remember { mutableStateOf<LessonEntity?>(null) }
    var showQuizDialog by remember { mutableStateOf(false) }
    var showBadgeSuccessAlert by remember { mutableStateOf<String?>(null) }
    
    // Simple mock trivia state
    var selectedAnswerIndex by remember { mutableStateOf(-1) }
    var triviaError by remember { mutableStateOf(false) }

    val categories = listOf("All", "Quran", "Hadith", "Fiqh", "Seerah", "Islamic History")

    val filteredLessons = remember(lessons, selectedCategory) {
        if (selectedCategory == "All") lessons else lessons.filter { it.category == selectedCategory }
    }

    val completedCount = remember(lessons) { lessons.count { it.isCompleted } }
    val progressPercent = remember(lessons) {
        if (lessons.isEmpty()) 0f else completedCount.toFloat() / lessons.size.toFloat()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lessons_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Islamic Study Academy", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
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
                .padding(16.dp)
        ) {
            
            // Progression Meter Card
            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "YOUR ACADEMY PROGRESS",
                        color = IslamicGoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$completedCount of ${lessons.size} Lessons Completed",
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${(progressPercent * 100).toInt()}%",
                            color = IslamicGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = progressPercent,
                        color = IslamicGold,
                        trackColor = IslamicGreenMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // Category Horizontal Selection Row
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory),
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                divider = {},
                indicator = {}
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    Tab(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        text = {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) IslamicGold else IslamicGreenDark)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = category,
                                    color = if (isSelected) IslamicGreenDark else SandalwoodCream,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lessons List
            if (filteredLessons.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No lessons available in this category.", color = GrayText, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).testTag("lessons_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredLessons) { lesson ->
                        LessonCard(
                            lesson = lesson,
                            onStart = {
                                selectedLessonForReview = lesson
                            }
                        )
                    }
                }
            }
        }

        // 1. Reading Material Dialog
        if (selectedLessonForReview != null) {
            val lesson = selectedLessonForReview!!
            Dialog(onDismissRequest = { selectedLessonForReview = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f),
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        // Title header
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(IslamicGreenMedium)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = lesson.category,
                                    color = IslamicGoldLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { selectedLessonForReview = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = SandalwoodCream)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = lesson.title,
                            color = PureWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Scrollable content body
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = lesson.content,
                                color = SandalwoodCream,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                modifier = Modifier.testTag("lesson_content_body")
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Triggering knowledge review / quiz!
                        if (lesson.isCompleted) {
                            Button(
                                onClick = { selectedLessonForReview = null },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGreenMedium),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = IslamicGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Lesson Completed (Collected!)", color = SandalwoodCream)
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    selectedAnswerIndex = -1
                                    triviaError = false
                                    showQuizDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                                modifier = Modifier.fillMaxWidth().testTag("start_test_btn")
                            ) {
                                Text("Complete and Test Knowledge (+${lesson.rewardPoints} XP)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Trivia / Knowledge Verification Screen
        if (showQuizDialog && selectedLessonForReview != null) {
            val lesson = selectedLessonForReview!!
            val options = remember(lesson) {
                when (lesson.category) {
                    "Fiqh" -> listOf(
                        "Cleaning with pure natural water before any salah.",
                        "Singing and chanting morning melodies.",
                        "Running quickly without stopping."
                    )
                    "Quran" -> listOf(
                        "Inside Cave Hira in the year 610 CE",
                        "Inside Medina Islamic Library",
                        "During Jumu'ah Friday prayers inside Makkah"
                    )
                    "Hadith" -> listOf(
                        "Sanad continuity, narrator integrity, high accuracy, no irregularities, no hidden defects.",
                        "Only if it sounds exciting.",
                        "Listening from any random passerby."
                    )
                    "Seerah" -> listOf(
                        "Migration to Yathrib (Madinah) marking the official Hijri calendar.",
                        "Conquering castles overseas.",
                        "Writing a physical book."
                    )
                    else -> listOf(
                        "House of Wisdom (Bayt al-Hikmah) in Baghdad driving global research.",
                        "Building castles inside sand hills.",
                        "Reading only from translations."
                    )
                }
            }

            Dialog(onDismissRequest = { showQuizDialog = false }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Help, contentDescription = "Trivia", tint = IslamicGold, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Knowledge Check",
                            color = PureWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "Confirm accuracy to earn the '${lesson.badgeEarned}' badge!",
                            color = SandalwoodCream.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )

                        Text(
                            text = "Question: Which option accurately matches the core teaching of this lesson?",
                            color = SandalwoodCream,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Answer list selection
                        options.forEachIndexed { idx, option ->
                            val isSelected = selectedAnswerIndex == idx
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) IslamicGreenMedium else Color.Transparent)
                                    .clickable { selectedAnswerIndex = idx }
                                    .padding(12.dp)
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedAnswerIndex = idx },
                                        colors = RadioButtonDefaults.colors(selectedColor = IslamicGold, unselectedColor = IslamicGoldLight)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = option, color = SandalwoodCream, fontSize = 12.sp)
                                }
                            }
                        }

                        if (triviaError) {
                            Text(
                                text = "Incorrect. Please review the material and try again!",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showQuizDialog = false }) {
                                Text("Retry", color = SandalwoodCream)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (selectedAnswerIndex == 0) { // Index 0 is always correct
                                        viewModel.completeLesson(lesson)
                                        showQuizDialog = false
                                        selectedLessonForReview = null
                                        showBadgeSuccessAlert = lesson.badgeEarned
                                    } else {
                                        triviaError = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                                modifier = Modifier.testTag("submit_quiz_btn")
                            ) {
                                Text("Submit", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Unlock Celebration Alert!
        if (showBadgeSuccessAlert != null) {
            Dialog(onDismissRequest = { showBadgeSuccessAlert = null }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenMedium),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(IslamicGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "Earned Badge!", tint = IslamicGold, modifier = Modifier.size(50.dp))
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "MABROOK (CONGRATULATIONS)",
                            color = IslamicGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Badge Unlocked!",
                            color = PureWhite,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(IslamicGreenDark)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = showBadgeSuccessAlert ?: "",
                                color = IslamicGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "You have earned Good Deed Points (GDP) and established spiritual honor in the active user leaderboard!",
                            color = SandalwoodCream.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { showBadgeSuccessAlert = null },
                            colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                            modifier = Modifier.fillMaxWidth().testTag("close_badge_btn")
                        ) {
                            Text("Alhamdulillah! Seek more knowledge", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonCard(
    lesson: LessonEntity,
    onStart: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (lesson.isCompleted) IslamicGreenMedium.copy(alpha = 0.4f) else IslamicGreenDark
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onStart() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (lesson.isCompleted) IslamicGold else IslamicGreenMedium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (lesson.isCompleted) Icons.Filled.Verified else Icons.Filled.MenuBook,
                    contentDescription = "Status",
                    tint = if (lesson.isCompleted) IslamicGreenDark else IslamicGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lesson.category.uppercase(),
                        color = IslamicGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    if (lesson.isCompleted) {
                        Text(
                            text = "COMPLETED",
                            color = IslamicGoldLight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = lesson.title,
                    color = PureWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = lesson.description,
                    color = SandalwoodCream.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    maxLines = 2,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
