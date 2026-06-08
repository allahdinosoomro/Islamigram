package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.IslamigramViewModel
import com.example.data.ChatGroupEntity
import com.example.data.MessageEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val activeGroupId by viewModel.activeGroupId.collectAsState()
    val allGroups by viewModel.allGroups.collectAsState()
    val messages by viewModel.activeGroupMessages.collectAsState()

    var typedMessageText by remember { mutableStateOf("") }
    
    // Friend follow lists
    var followedScholarList by remember { mutableStateOf(listOf("Sheikh Al-Haram", "Ustadha Maryam")) }
    var followSuggestions by remember { mutableStateOf(listOf("Scholar Zaid", "Imam Faruqui", "Hafiz Bilal")) }

    val activeGroup = remember(allGroups, activeGroupId) {
        allGroups.find { it.id == activeGroupId }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("chat_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    if (activeGroup != null) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeGroup!!.name,
                                    color = IslamicGold,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(IslamicGold.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "active", color = IslamicGold, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = "${activeGroup!!.membersCount} Active Members",
                                color = SandalwoodCream.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        Text("Ummah Connect Spaces", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeGroup != null) {
                                viewModel.exitChatGroup()
                            } else {
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.testTag("chat_back_btn")
                    ) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = IslamicGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IslamicGreenDark)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeGroup == null) {
                // LIST OF CHAT GROUPS & COMMUNITY FOLLOWS
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    
                    // Welcome Group challenge banner
                    Card(
                        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Group, contentDescription = "Ummah Challenges", tint = IslamicGold, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Daily Quran & Prayer Challenges 📖", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "Join study circles, share insights, and connect with verified scholars.", color = SandalwoodCream.copy(alpha = 0.7f), fontSize = 11.sp)
                            }
                        }
                    }

                    // Scholar Follow list dashboard requested
                    Text(
                        text = "SCHOLAR FOLLOW SYSTEM",
                        color = IslamicGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Suggestion list
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                followSuggestions.forEach { name ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(IslamicGreenMedium)
                                            .clickable {
                                                followSuggestions = followSuggestions.filter { it != name }
                                                followedScholarList = followedScholarList + name
                                            }
                                            .padding(10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Filled.PersonAdd, contentDescription = "Add", tint = IslamicGold, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = name, color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text(text = "Follow", color = IslamicGoldLight, fontSize = 8.sp)
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Followed Scholars: ${followedScholarList.joinToString(", ")} 🌟",
                                color = SandalwoodCream,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Chat channels
                    Text(
                        text = "CHALLENGE GROUPS AVAILABLE:",
                        color = IslamicGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f).testTag("groups_list")
                    ) {
                        items(allGroups) { group ->
                            GroupItemRow(
                                group = group,
                                onEnter = { viewModel.enterChatGroup(group.id) },
                                onToggleJoin = { viewModel.joinOrLeaveGroup(group) }
                            )
                        }
                    }
                }
            } else {
                // ACTIVE CHAT MESSAGING ROOM
                Column(modifier = Modifier.fillMaxSize()) {
                    
                    // Messages body list
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("messages_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages) { msg ->
                            MessageBubble(msg)
                        }
                    }

                    // Input Message Bar
                    Surface(
                        color = IslamicGreenDark,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .navigationBarsPadding(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = typedMessageText,
                                onValueChange = { typedMessageText = it },
                                placeholder = { Text("Write message to community...", color = SandalwoodCream.copy(alpha = 0.5f)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("msg_input_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = IslamicGold,
                                    unfocusedBorderColor = IslamicGreenMedium,
                                    focusedTextColor = SandalwoodCream,
                                    unfocusedTextColor = SandalwoodCream
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (typedMessageText.trim().isNotEmpty()) {
                                        viewModel.sendGroupMessage(typedMessageText)
                                        typedMessageText = ""
                                    }
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(IslamicGold)
                                    .testTag("send_msg_btn")
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = "Send", tint = IslamicGreenDark)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupItemRow(
    group: ChatGroupEntity,
    onEnter: () -> Unit,
    onToggleJoin: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onEnter() }
            ) {
                Text(text = group.name, color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(text = group.description, color = SandalwoodCream.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.People, contentDescription = "People", tint = IslamicGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${group.membersCount} connected", color = IslamicGoldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Join Toggle Icon Button
            Button(
                onClick = onToggleJoin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (group.isJoined) IslamicGreenMedium else IslamicGold,
                    contentColor = if (group.isJoined) PureWhite else IslamicGreenDark
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(text = if (group.isJoined) "Joined" else "Join", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MessageBubble(message: MessageEntity) {
    // Determine align
    val checkUserIsMine = message.senderName == "Bilal Ahmed"
    
    val bubbleColor = if (checkUserIsMine) IslamicGreenMedium else IslamicGreenDark
    val align = if (checkUserIsMine) Alignment.CenterEnd else Alignment.CenterStart
    val txtColor = if (checkUserIsMine) PureWhite else SandalwoodCream

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = align
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            shape = RoundedCornerShape(
                topStart = 16.dp, 
                topEnd = 16.dp, 
                bottomStart = if (checkUserIsMine) 16.dp else 0.dp, 
                bottomEnd = if (checkUserIsMine) 0.dp else 16.dp
            ),
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.senderName, 
                        color = IslamicGold, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 11.sp
                    )
                    
                    // Scholar Tag
                    if (message.isScholar) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(IslamicGold.copy(alpha = 0.2f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("Scholar", color = IslamicGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.text, 
                    color = txtColor, 
                    fontSize = 13.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}
