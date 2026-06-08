package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Security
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
import com.example.ui.IslamigramViewModel
import com.example.data.MemeEntity
import com.example.data.VideoEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val allVideos by viewModel.adminVideos.collectAsState()
    val allMemes by viewModel.adminMemes.collectAsState()

    var activeTab by remember { mutableStateOf("Flagged Memes") }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Human Admin Dashboard", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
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
            
            // Header Info Shield
            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Gavel, contentDescription = "Judgement Shield", tint = IslamicGold, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Supreme Human Administrator Mode", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "Review posts flagged by Gemini's AI or community reports, and choose to overrule or purge permanently.", color = SandalwoodCream.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }
            }

            // Tab Buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Flagged Memes", "Moderated Videos").forEach { tab ->
                    val isSelected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) IslamicGold else IslamicGreenDark)
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) IslamicGreenDark else SandalwoodCream,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Tab Contents
            if (activeTab == "Flagged Memes") {
                val flaggedMemes = allMemes.filter { !it.isApprovedByAI || it.isFlagged }
                if (flaggedMemes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No memes currently pending human review! Alhamdulillah.", color = GrayText, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).testTag("flagged_memes_list"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(flaggedMemes) { meme ->
                            AdminMemeRow(
                                meme = meme,
                                onApprove = { viewModel.adminApproveMeme(meme) },
                                onDelete = { viewModel.adminDeleteMeme(meme.id) }
                            )
                        }
                    }
                }
            } else {
                val flaggedVideos = allVideos.filter { !it.isApprovedByAI || it.isFlagged }
                if (flaggedVideos.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No video uploads currently pending review.", color = GrayText, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).testTag("flagged_videos_list"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(flaggedVideos) { vid ->
                            AdminVideoRow(
                                video = vid,
                                onApprove = { viewModel.adminApproveVideo(vid) },
                                onDelete = { viewModel.adminDeleteVideo(vid.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMemeRow(
    meme: MemeEntity,
    onApprove: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "FLAGGED JOKE BY AI FILTER",
                color = Color.Red,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(text = "Creator: @${meme.creatorName}", color = SandalwoodCream.copy(alpha = 0.5f), fontSize = 11.sp)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IslamicGreenMedium)
                    .padding(10.dp)
            ) {
                Text(text = meme.text, color = PureWhite, fontSize = 13.sp)
            }

            Text(
                text = "Reason: ${meme.flagReason}",
                color = IslamicGoldLight,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Decision actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("admin_delete_meme_${meme.id}")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Purge Content", tint = Color.Red)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    modifier = Modifier.height(36.dp).testTag("admin_approve_meme_${meme.id}")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Approve", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Overrule & Post", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AdminVideoRow(
    video: VideoEntity,
    onApprove: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "MODERATED VIDEO METADATA",
                color = Color.Red,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(text = "Creator: ${video.creatorName} | ${video.duration}", color = SandalwoodCream.copy(alpha = 0.5f), fontSize = 11.sp)
            
            Text(
                text = video.title,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Description: ${video.description}",
                color = SandalwoodCream,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Text(
                text = "Reason: ${video.moderationLog}",
                color = IslamicGoldLight,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Purge Content", tint = Color.Red)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Approve", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish Video", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
