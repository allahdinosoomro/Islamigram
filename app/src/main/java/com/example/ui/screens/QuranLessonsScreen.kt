package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun QuranLessonsScreen(
    onNavigateBack: () -> Unit
) {
    var activeSurahIndex by remember { mutableStateOf(0) }
    var isAudioPlaying by remember { mutableStateOf(false) }

    val surahs = listOf(
        SurahData(
            id = 1,
            nameArabic = "سورة الملك",
            nameEnglish = "Surah Al-Mulk",
            transliteration = "Al-Mulk (The Sovereignty)",
            audioName = "Sheikh Mishary Al-Afasy Recital",
            versesList = listOf(
                VerseItem(
                    number = 1,
                    arabic = "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                    translit = "Tabārakal-lazhī biyadihil-mulku wa huwa 'alā kulli shay'in qadīr",
                    translation = "Blessed is He in whose hand is dominion, and He is over all things competent.",
                    tafseer = "Allah praises Himself here. This Surah is known as a shield in the grave. Dominion means absolute control. He is capable of doing everything, and nothing escapes His majestic design."
                ),
                VerseItem(
                    number = 2,
                    arabic = "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ",
                    translit = "Al-lazhī khalaqal-mawta wal-hayāta liyabluwakum ayyukum ahsanu 'amalā, wa huwal-'azīzul-ghafūr",
                    translation = "He who created death and life to test you as to which of you is best in deed - and He is the Exalted in Might, the Forgiving.",
                    tafseer = "Life and death are created states acting as tests of character (Ihsan). Wealth and status do not matter; only the spiritual purity of our daily actions (acts of charity, praying on time, fasting) determine true spiritual height."
                )
            )
        ),
        SurahData(
            id = 2,
            nameArabic = "سورة الإخلاص",
            nameEnglish = "Surah Al-Ikhlas",
            transliteration = "Al-Ikhlas (The Sincerity)",
            audioName = "Sheikh Abdul Rahman Al-Sudais",
            versesList = listOf(
                VerseItem(
                    number = 1,
                    arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    translit = "Qul huwal-lahu ahad",
                    translation = "Say, 'He is Allah, [who is] One.'",
                    tafseer = "This verse defines the absolute oneness of Allah (Tawheed), the foundation of Islam. There is no other god, partner or helper in His dominion."
                ),
                VerseItem(
                    number = 2,
                    arabic = "اللَّهُ الصَّمَدُ",
                    translit = "Al-lahus-samad",
                    translation = "Allah, the Eternal Refuge.",
                    tafseer = "As-Samad means the Self-Sufficient master on whom all creatures depend, but He does not need anything from his creations."
                )
            )
        )
    )

    val activeSurah = surahs[activeSurahIndex]

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_scaffold"),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Noble Quran Study", color = IslamicGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) },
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
            
            // Surah selection pills
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                surahs.forEachIndexed { index, surah ->
                    val isSelected = activeSurahIndex == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) IslamicGold else IslamicGreenDark)
                            .clickable {
                                activeSurahIndex = index
                                isAudioPlaying = false
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = surah.nameEnglish,
                            color = if (isSelected) IslamicGreenDark else SandalwoodCream,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Majestic Header Book Representation Card
            Card(
                colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeSurah.nameArabic,
                        color = IslamicGold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeSurah.transliteration,
                        color = PureWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Audio toggle
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(IslamicGreenMedium)
                            .clickable { isAudioPlaying = !isAudioPlaying }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Filled.StopCircle else Icons.Filled.PlayArrow,
                            contentDescription = "Play Audio",
                            tint = IslamicGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isAudioPlaying) "Playing Offline Stream" else "Listen Recitation",
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeSurah.audioName,
                                color = SandalwoodCream.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Audio Player Active Banner
            AnimatedVisibility(
                visible = isAudioPlaying,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = IslamicGreenMedium),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = "Active Track", tint = IslamicGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Azaan-standard pure vocal offline recitation playing now.",
                            color = SandalwoodCream,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        CircularProgressIndicator(color = IslamicGold, modifier = Modifier.size(24.dp))
                    }
                }
            }

            // Study list values
            Text(
                text = "VERSES DETAILS & TAFSEER STUDY:",
                color = IslamicGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            activeSurah.versesList.forEach { verse ->
                VerseItemCard(verse)
            }
        }
    }
}

@Composable
fun VerseItemCard(verse: VerseItem) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IslamicGreenDark),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Verse tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(IslamicGreenMedium)
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "${verse.number}", color = IslamicGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                
                Text(
                    text = "VERSE ${verse.number}",
                    color = IslamicGoldLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic Text
            Text(
                text = verse.arabic,
                color = IslamicGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                lineHeight = 36.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            )

            // Transliteration
            Text(
                text = "Translit: ${verse.translit}",
                color = SandalwoodCream.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Translation English
            Text(
                text = "\"${verse.translation}\"",
                color = PureWhite,
                fontSize = 13.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Divider(color = IslamicGreenMedium, thickness = 1.dp)

            // Tafseer Context Details
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.HistoryEdu, contentDescription = "Tafseer", tint = IslamicGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Tafseer (Exegesis Context):", color = IslamicGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = verse.tafseer,
                    color = SandalwoodCream.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

data class SurahData(
    val id: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val transliteration: String,
    val audioName: String,
    val versesList: List<VerseItem>
)

data class VerseItem(
    val number: Int,
    val arabic: String,
    val translit: String,
    val translation: String,
    val tafseer: String
)
