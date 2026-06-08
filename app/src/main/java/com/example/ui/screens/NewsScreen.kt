package com.example.ui.screens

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
import androidx.compose.ui.window.Dialog
import com.example.ui.IslamigramViewModel
import com.example.data.NewsEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    viewModel: IslamigramViewModel,
    onNavigateBack: () -> Unit
) {
    val newsItems by viewModel.filteredNews.collectAsState()
    val activeCity by viewModel.selectedCity.collectAsState()

    var showNewsDialog by remember { mutableStateOf(false) }
    var nTitle by remember { mutableStateOf("") }
    var nDesc by remember { mutableStateOf("") }
    var nCity by remember { mutableStateOf("Karachi") }
    var nOrg by remember { mutableStateOf("Ansar Volunteers") }
    var nCategory by remember { mutableStateOf("Charity") }

    val cities = listOf("All", "Karachi", "London", "Makkah")
    val categories = listOf("Charity", "Youth Camp", "Event Campaign")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("news_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("News & Youth Events", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = IslamicGold)
                    }
                },
                actions = {
                    IconButton(onClick = { showNewsDialog = true }) {
                        Icon(Icons.Filled.PostAdd, contentDescription = "Post Campaign", tint = IslamicGold)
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
            
            // Info Header Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, contentDescription = "Verified News", tint = IslamicGold, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Campaigns, meetups, and donation drives organized by authorized local Islamic associations.",
                        color = SandalwoodCream,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // City Filter Pills Selection
            Text(
                text = "FILTER BY CITITYWISE LOCATION:",
                color = IslamicGoldLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cities.forEach { city ->
                    val isSelected = activeCity == city
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) IslamicGold else IslamicGreenDark)
                            .clickable { viewModel.setCityFilter(city) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = city,
                            color = if (isSelected) IslamicGreenDark else SandalwoodCream,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Campaigns List
            if (newsItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No campaigns in $activeCity right now.", color = GrayText, fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).testTag("news_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(newsItems) { news ->
                        NewsItemCard(news)
                    }
                }
            }
        }

        // Post Campaign Dialog
        if (showNewsDialog) {
            Dialog(onDismissRequest = { showNewsDialog = false }) {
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
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "Submit Verified Event",
                            color = IslamicGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = nTitle,
                            onValueChange = { nTitle = it },
                            label = { Text("Event Title", color = SandalwoodCream.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IslamicGold,
                                unfocusedBorderColor = IslamicGreenMedium,
                                focusedTextColor = SandalwoodCream,
                                unfocusedTextColor = SandalwoodCream
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("news_post_title")
                        )

                        OutlinedTextField(
                            value = nDesc,
                            onValueChange = { nDesc = it },
                            label = { Text("Information Description", color = SandalwoodCream.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IslamicGold,
                                unfocusedBorderColor = IslamicGreenMedium,
                                focusedTextColor = SandalwoodCream,
                                unfocusedTextColor = SandalwoodCream
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        // City Select Text field
                        OutlinedTextField(
                            value = nCity,
                            onValueChange = { nCity = it },
                            label = { Text("City (e.g. London, Karachi, Makkah)", color = SandalwoodCream.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IslamicGold,
                                unfocusedBorderColor = IslamicGreenMedium,
                                focusedTextColor = SandalwoodCream,
                                unfocusedTextColor = SandalwoodCream
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = nOrg,
                            onValueChange = { nOrg = it },
                            label = { Text("Organization Name", color = SandalwoodCream.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IslamicGold,
                                unfocusedBorderColor = IslamicGreenMedium,
                                focusedTextColor = SandalwoodCream,
                                unfocusedTextColor = SandalwoodCream
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showNewsDialog = false }) {
                                Text("Discard", color = SandalwoodCream)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    showNewsDialog = false
                                    viewModel.insertNews(
                                        NewsEntity(
                                            title = nTitle,
                                            description = nDesc,
                                            orgName = nOrg,
                                            locationCity = nCity,
                                            category = nCategory,
                                            date = "Just now"
                                        )
                                    )
                                    nTitle = ""
                                    nDesc = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = IslamicGreenDark),
                                modifier = Modifier.testTag("news_post_submit")
                            ) {
                                Text("Post Campaign", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewsItemCard(news: NewsEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IslamicGreenMedium)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = news.category.uppercase(),
                        color = IslamicGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = "Pin", tint = IslamicGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = news.locationCity,
                        color = SandalwoodCream.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = news.title,
                color = PureWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            Text(
                text = "By ${news.orgName}",
                color = IslamicGoldLight,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )

            Text(
                text = news.description,
                color = SandalwoodCream,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = IslamicGreenMedium, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = "Date", tint = IslamicGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = news.date, color = SandalwoodCream.copy(alpha = 0.6f), fontSize = 11.sp)
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Verified, contentDescription = "Verified Organisation", tint = IslamicGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Verified Campaigns", color = IslamicGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
