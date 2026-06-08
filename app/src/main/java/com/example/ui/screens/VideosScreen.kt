package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.IslamigramViewModel
import com.example.data.VideoEntity
import com.example.ui.theme.*

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideosScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val approvedVideos by viewModel.approvedVideos.collectAsState()
    val moderationProgress by viewModel.moderationProgressText.collectAsState()
    val lastModerationResult by viewModel.lastModerationResult.collectAsState()

    var showUploadDialog by remember { mutableStateOf(false) }
    var uploadTitle by remember { mutableStateOf("") }
    var uploadDuration by remember { mutableStateOf("1:10") }
    var uploadDesc by remember { mutableStateOf("") }
    
    var alertMessage by remember { mutableStateOf<String?>(null) }
    var showModResultAlert by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { approvedVideos.size })

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("videos_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Short Reminders Feed", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("videos_back_btn")) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = IslamicGold)
                    }
                },
                actions = {
                    IconButton(onClick = { showUploadDialog = true }, modifier = Modifier.testTag("videos_add_btn")) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = "Upload Video", tint = IslamicGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IslamicGreenDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showUploadDialog = true },
                containerColor = IslamicGold,
                contentColor = IslamicGreenDark,
                shape = CircleShape,
                modifier = Modifier.testTag("video_upload_fab")
            ) {
                Icon(Icons.Filled.VideoCall, contentDescription = "Record Reminder", modifier = Modifier.size(30.dp))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (approvedVideos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = IslamicGold)
                }
            } else {
                // TikTok style swiper using Compose VerticalPager
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize().testTag("videos_vertical_pager")
                ) { index ->
                    val video = approvedVideos[index]
                    VideoPlayerItem(
                        video = video,
                        onLike = { viewModel.likeVideo(video) },
                        onShare = { alertMessage = "Link copied! Share this halal blessing with your friends." }
                    )
                }
            }

            // Real-time AI Moderating Overlay Spinner!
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
                                text = "Islamigram AI moderation active",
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

            // Share/Report Alert
            if (alertMessage != null) {
                AlertDialog(
                    onDismissRequest = { alertMessage = null },
                    confirmButton = {
                        TextButton(onClick = { alertMessage = null }) {
                            Text("Alhamdulillah", color = IslamicGold)
                        }
                    },
                    title = { Text("Notification", color = IslamicGold) },
                    text = { Text(alertMessage ?: "", color = SandalwoodCream) },
                    containerColor = IslamicGreenDark,
                    titleContentColor = IslamicGold,
                    textContentColor = SandalwoodCream
                )
            }

            // Upload dialog
            if (showUploadDialog) {
                Dialog(onDismissRequest = { showUploadDialog = false }) {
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
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = "Cloud Upload Logo",
                                tint = IslamicGold,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Upload Islamic Reminder",
                                color = PureWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "AI moderation shield will audit content.",
                                color = SandalwoodCream.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = uploadTitle,
                                onValueChange = { uploadTitle = it },
                                label = { Text("Video Title") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IslamicGold,
                                    unfocusedBorderColor = IslamicGreenMedium,
                                    focusedLabelColor = IslamicGold,
                                    focusedTextColor = SandalwoodCream,
                                    unfocusedTextColor = SandalwoodCream
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("video_upload_title")
                            )

                            OutlinedTextField(
                                value = uploadDuration,
                                onValueChange = { uploadDuration = it },
                                label = { Text("Duration (e.g. 1:15)") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IslamicGold,
                                    unfocusedBorderColor = IslamicGreenMedium,
                                    focusedLabelColor = IslamicGold,
                                    focusedTextColor = SandalwoodCream,
                                    unfocusedTextColor = SandalwoodCream
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            )

                            OutlinedTextField(
                                value = uploadDesc,
                                onValueChange = { uploadDesc = it },
                                label = { Text("Short Description / Du'a / Topic") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IslamicGold,
                                    unfocusedBorderColor = IslamicGreenMedium,
                                    focusedLabelColor = IslamicGold,
                                    focusedTextColor = SandalwoodCream,
                                    unfocusedTextColor = SandalwoodCream
                                ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).testTag("video_upload_desc")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showUploadDialog = false }) {
                                    Text("Cancel", color = SandalwoodCream)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        showUploadDialog = false
                                        viewModel.postVideo(
                                            title = uploadTitle,
                                            creatorName = viewModel.user.value?.name ?: "Brother Bilal",
                                            duration = uploadDuration,
                                            description = uploadDesc
                                        ) { approved ->
                                            showModResultAlert = true
                                        }
                                        uploadTitle = ""
                                        uploadDesc = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                                    modifier = Modifier.testTag("video_upload_submit")
                                ) {
                                    Text("Post Video", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Show results notice of AI audit
            if (showModResultAlert) {
                AlertDialog(
                    onDismissRequest = { showModResultAlert = false },
                    confirmButton = {
                        TextButton(onClick = { showModResultAlert = false }) {
                            Text("Understand", color = IslamicGold)
                        }
                    },
                    title = { Text("Gemini AI Audit Complete", color = IslamicGold) },
                    text = {
                        Column {
                            Text("Content valuation executed. Verify result in your feed or the Human Admin Dashboard if flagged.", color = SandalwoodCream)
                            if (lastModerationResult != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "AI Reason: ${lastModerationResult}",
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
fun VideoPlayerItem(
    video: VideoEntity,
    onLike: () -> Unit,
    onShare: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        IslamicGreenMedium.copy(alpha = 0.8f),
                        DarkBackground
                    )
                )
            )
    ) {
        // Aesthetic Arched Background Design framing the spiritual layout
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.65f)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(32.dp))
                .background(IslamicGreenDark)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(IslamicGreenMedium),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = "Active Video Placeholder",
                        tint = IslamicGold,
                        modifier = Modifier.size(64.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "[ Simulated Video Feed playback ]",
                    color = IslamicGoldLight,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = video.title,
                    color = PureWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)
                )
                Text(
                    text = "by ${video.creatorName}",
                    color = SandalwoodCream.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Sidebar interactions overlay (likes, share, verified status)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Liked button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (video.isLiked) IslamicGold else IslamicGreenDark)
                        .clickable { onLike() }
                        .testTag("video_like_btn_${video.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (video.isLiked) IslamicGreenDark else IslamicGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(text = "${video.likes}", color = PureWhite, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }

            // Share Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(IslamicGreenDark)
                        .clickable { onShare() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Filled.Share, contentDescription = "Share", tint = IslamicGold, modifier = Modifier.size(24.dp))
                }
                Text(text = "Share", color = PureWhite, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }

            // Scholar Verified Status Banner
            if (video.isVerifiedCreator) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IslamicGold.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Filled.Verified, contentDescription = "Scholar", tint = IslamicGold, modifier = Modifier.size(16.dp))
                        Text(text = "Scholar", color = IslamicGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bottom descriptive info card overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.85f)
                .padding(start = 16.dp, bottom = 40.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(IslamicGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = video.creatorName.take(1), color = IslamicGreenDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = video.creatorName,
                        color = PureWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${video.duration}",
                        color = IslamicGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = video.description,
                    color = SandalwoodCream,
                    fontSize = 13.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
