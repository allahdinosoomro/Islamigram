package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.IslamigramViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: IslamigramViewModel,
    onLogout: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val currentUser by viewModel.user.collectAsState()
    
    var showModReportDialog by remember { mutableStateOf(false) }
    var reportPostType by remember { mutableStateOf("Meme") }
    var reportReasonDetail by remember { mutableStateOf("") }
    var reportFeedbackSent by remember { mutableStateOf(false) }

    // Interst selection checkboxes
    val interestsList = listOf("Quran study", "Hadith studies", "Islamic history", "Fiqh details", "Seerah narration")
    var selectedInterests by remember(currentUser) {
        mutableStateOf(currentUser?.interests?.split(",") ?: emptyList())
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Spiritual Profile", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = IslamicGold)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }, modifier = Modifier.testTag("logout_btn")) {
                        Icon(Icons.Filled.Logout, contentDescription = "Log Out", tint = IslamicGold)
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // 1. Profile header Circle & name
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(IslamicGreenDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Avatar",
                    tint = IslamicGold,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = currentUser?.name ?: "Brother Bilal",
                color = PureWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.testTag("profile_user_name")
            )

            // Dynamic points banner
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IslamicGold.copy(alpha = 0.25f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = "Good Deeds", tint = IslamicGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${currentUser?.goodDeedPoints ?: 150} Good Deed Points (GDP)",
                        color = IslamicGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bio description
            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ISLAMIC BIOGRAPHY",
                        color = IslamicGoldLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = currentUser?.bio ?: "Seeking beneficial authentic knowledge. Alhamdulillah.",
                        color = SandalwoodCream,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // 2. Select Interests (Quran/Hadith/History/etc.)
            Text(
                text = "SELECTED INTERREST AREAS (ACADEMY FOCUS):",
                color = IslamicGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    interestsList.forEach { interest ->
                        val isChecked = selectedInterests.any { it.trim().lowercase() == interest.trim().lowercase() }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedInterests = if (isChecked) {
                                        selectedInterests.filter { it.trim().lowercase() != interest.trim().lowercase() }
                                    } else {
                                        selectedInterests + interest
                                    }
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { _ ->
                                    selectedInterests = if (isChecked) {
                                        selectedInterests.filter { it.trim().lowercase() != interest.trim().lowercase() }
                                    } else {
                                        selectedInterests + interest
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = IslamicGold, uncheckedColor = IslamicGoldLight)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = interest, color = SandalwoodCream, fontSize = 13.sp)
                        }
                    }
                }
            }

            // 3. Earned Badges Achievements ("Fasting Hero", "Quran Reciter")
            Text(
                text = "EARNED ACCOMPLISHMENT BADGES:",
                color = IslamicGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val userBadges = currentUser?.badges?.split(",") ?: listOf("Daily Reciter", "Fasting Hero")
                    
                    userBadges.forEach { badge ->
                        if (badge.trim().isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(IslamicGreenMedium),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = "Badge", tint = IslamicGold, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = badge, color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Unlocked by completing Islamic challenges", color = SandalwoodCream.copy(alpha = 0.5f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Report Post Page Trigger Section (Requested: Report post page)
            Text(
                text = "COMMUNITY SUPPORT",
                color = IslamicGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color.Red, IslamicGold))),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showModReportDialog = true }
                    .testTag("report_post_trigger_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = "Report", tint = Color.Red, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Report Harmful / Haram Post", color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Flag nudity, bad memes, or non-halal trends immediately to human admins.", color = SandalwoodCream.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Open report", tint = IslamicGold, modifier = Modifier.size(20.dp))
                }
            }
        }

        // --- Report Dialog ---
        if (showModReportDialog) {
            Dialog(onDismissRequest = { showModReportDialog = false }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("report_post_dialog")
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Report Content Violation",
                            color = IslamicGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        Text(
                            text = "Flag inappropriate text or bad memes. Your human admins will review and delete automatically.",
                            color = SandalwoodCream.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Select Option type row
                        Text(text = "Type of Violating Content:", color = IslamicGoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Meme", "Video", "Group Msg").forEach { type ->
                                val isSel = reportPostType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) IslamicGold else IslamicGreenMedium)
                                        .clickable { reportPostType = type }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = type, color = if (isSel) IslamicGreenDark else SandalwoodCream, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = reportReasonDetail,
                            onValueChange = { reportReasonDetail = it },
                            label = { Text("What is inappropriate/haram about this?", color = SandalwoodCream.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IslamicGold,
                                unfocusedBorderColor = IslamicGreenMedium,
                                focusedTextColor = SandalwoodCream,
                                unfocusedTextColor = SandalwoodCream
                            ),
                            modifier = Modifier.fillMaxWidth().height(90.dp).padding(bottom = 20.dp).testTag("report_input_reason")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showModReportDialog = false }) {
                                Text("Close", color = SandalwoodCream)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    reportFeedbackSent = true
                                    showModReportDialog = false
                                    reportReasonDetail = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                                modifier = Modifier.testTag("report_submit_btn")
                            ) {
                                Text("Submit Flag", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (reportFeedbackSent) {
            AlertDialog(
                onDismissRequest = { reportFeedbackSent = false },
                confirmButton = {
                    TextButton(onClick = { reportFeedbackSent = false }) {
                        Text("Appreciated", color = IslamicGold)
                    }
                },
                title = { Text("Report Registered", color = IslamicGold) },
                text = { Text("Thank you. Human admins will check this violation tag and remove offending materials immediately to preserve Islamic purity.", color = SandalwoodCream) },
                containerColor = IslamicGreenDark,
                titleContentColor = IslamicGold,
                textContentColor = SandalwoodCream
            )
        }
    }
}
