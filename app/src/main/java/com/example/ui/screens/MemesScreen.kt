package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.MemeEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemesScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val approvedMemes by viewModel.approvedMemes.collectAsState()
    val moderationProgress by viewModel.moderationProgressText.collectAsState()
    val lastModerationResult by viewModel.lastModerationResult.collectAsState()

    var showMemeDialog by remember { mutableStateOf(false) }
    var memeText by remember { mutableStateOf("") }
    var memeTemplate by remember { mutableStateOf("Fajr Alarm template") }
    
    var alertMsg by remember { mutableStateOf<String?>(null) }
    var showModResultAlert by remember { mutableStateOf(false) }

    val memeTemplates = listOf("Fajr Alarm struggle", "Ramadan Hunger wait", "Missing Shoes Jumu'ah", "Standard Text Only")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("memes_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Halal Memes Forum", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = IslamicGold)
                    }
                },
                actions = {
                    IconButton(onClick = { showMemeDialog = true }) {
                        Icon(Icons.Filled.AddReaction, contentDescription = "Post Meme", tint = IslamicGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IslamicGreenDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showMemeDialog = true },
                containerColor = IslamicGold,
                contentColor = IslamicGreenDark,
                shape = CircleShape,
                modifier = Modifier.testTag("meme_post_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Joke", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Note
                Card(
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = "AI Safe Shield", tint = IslamicGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Every meme is checked by Gemini AI content validation before posting. Pure, respectful halal smiles only! 😊",
                            color = SandalwoodCream.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Memes column
                if (approvedMemes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IslamicGold)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).testTag("memes_list"),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(approvedMemes) { meme ->
                            MemeItemCard(
                                meme = meme,
                                onLike = { viewModel.likeMeme(meme) },
                                onShare = { alertMsg = "Meme link copied! Propagate smiles." }
                            )
                        }
                    }
                }
            }

            // Real-time Moderating Layer
            if (moderationProgress != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = IslamicGold, modifier = Modifier.size(54.dp))
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Evaluating with Gemini AI Moderation...",
                                color = IslamicGold,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = moderationProgress ?: "",
                                color = SandalwoodCream,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            if (lastModerationResult != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(IslamicGreenMedium)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = lastModerationResult ?: "",
                                        color = IslamicGoldLight,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Report/Success Alerts
            if (alertMsg != null) {
                AlertDialog(
                    onDismissRequest = { alertMsg = null },
                    confirmButton = {
                        TextButton(onClick = { alertMsg = null }) {
                            Text("Excellent", color = IslamicGold)
                        }
                    },
                    title = { Text("App Alert", color = IslamicGold) },
                    text = { Text(alertMsg ?: "", color = SandalwoodCream) },
                    containerColor = IslamicGreenDark,
                    titleContentColor = IslamicGold,
                    textContentColor = SandalwoodCream
                )
            }

            // Post Meme Dialog
            if (showMemeDialog) {
                Dialog(onDismissRequest = { showMemeDialog = false }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Create Islamic-friendly Joke",
                                color = PureWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "Keep jokes positive, clean, and respectful.",
                                color = SandalwoodCream.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )

                            // Template Selection
                            Text(
                                text = "Select Joke Template:",
                                color = IslamicGoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                memeTemplates.take(2).forEach { temp ->
                                    val isSelected = memeTemplate == temp
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) IslamicGold else IslamicGreenDark)
                                            .border(1.dp, IslamicGreenMedium, RoundedCornerShape(10.dp))
                                            .clickable { memeTemplate = temp }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = temp,
                                            color = if (isSelected) IslamicGreenDark else SandalwoodCream,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = memeText,
                                onValueChange = { memeText = it },
                                label = { Text("Write your joke... 😄") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IslamicGold,
                                    unfocusedBorderColor = IslamicGreenMedium,
                                    focusedLabelColor = IslamicGold,
                                    focusedTextColor = SandalwoodCream,
                                    unfocusedTextColor = SandalwoodCream
                                ),
                                placeholder = { Text("e.g., Quran challenge read, looking for slippers...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .padding(bottom = 20.dp)
                                    .testTag("meme_input_text")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showMemeDialog = false }) {
                                    Text("Discard", color = SandalwoodCream)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        showMemeDialog = false
                                        viewModel.postMeme(
                                            text = memeText,
                                            imageUrl = when (memeTemplate) {
                                                "Fajr Alarm struggle" -> "meme_fajr"
                                                "Ramadan Hunger wait" -> "meme_tarawih"
                                                else -> "meme_shoes"
                                            },
                                            creatorName = viewModel.user.value?.name ?: "Brother Bilal"
                                        ) { approved ->
                                            showModResultAlert = true
                                        }
                                        memeText = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                                    modifier = Modifier.testTag("meme_post_submit")
                                ) {
                                    Text("Post to Feed", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Results note the AI audit
            if (showModResultAlert) {
                AlertDialog(
                    onDismissRequest = { showModResultAlert = false },
                    confirmButton = {
                        TextButton(onClick = { showModResultAlert = false }) {
                            Text("Perfect", color = IslamicGold)
                        }
                    },
                    title = { Text("AI Moderation Finished", color = IslamicGold) },
                    text = {
                        Column {
                            Text("Meme audited under moral and halal filters.", color = SandalwoodCream)
                            if (lastModerationResult != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Verdict: ${lastModerationResult}",
                                    color = IslamicGoldLight,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    },
                    containerColor = IslamicGreenDark,
                    titleContentColor = IslamicGold,
                    textContentColor = SandalwoodCream
                )
            }
        }
    }
}

@Composable
fun MemeItemCard(
    meme: MemeEntity,
    onLike: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            
            // Header Creator
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(IslamicGreenMedium),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = meme.creatorName.take(1).uppercase(), color = IslamicGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "@${meme.creatorName}", color = SandalwoodCream.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // AI shield verification label
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IslamicGold.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Verified, contentDescription = "AI Checked", tint = IslamicGold, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Halal AI Clean", color = IslamicGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Joke Graphic Representation Area (Modern Arched design matching themed aesthetics)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(IslamicGreenMedium)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (meme.imageUrl) {
                            "meme_fajr" -> "⏰ FAJR ALARM STRUGGLE ⏰"
                            "meme_tarawih" -> "🍕 RAMADAN MAGHRIB WAIT 🍕"
                            else -> "👟 LOST SHOES JUMU'AH 👟"
                        },
                        color = IslamicGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = meme.text,
                        color = PureWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action counts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (meme.isLiked) IslamicGold.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable { onLike() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (meme.isLiked) Icons.Filled.ThumbUp else Icons.Filled.ThumbUp,
                            contentDescription = "Thumbs Up",
                            tint = if (meme.isLiked) IslamicGold else SandalwoodCream.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${meme.likes} Likes",
                            color = if (meme.isLiked) IslamicGold else SandalwoodCream,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(onClick = onShare) {
                    Icon(imageVector = Icons.Filled.Share, contentDescription = "Share", tint = IslamicGold, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
