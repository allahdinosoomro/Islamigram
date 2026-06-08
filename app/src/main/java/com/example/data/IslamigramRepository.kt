package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class IslamigramRepository(private val dao: IslamigramDao) {

    // --- User flow & functions ---
    val userFlow: Flow<UserEntity?> = dao.getUser()

    suspend fun updateProfile(name: String, bio: String, interests: String) = withContext(Dispatchers.IO) {
        val currentUser = dao.getUserSync()
        if (currentUser != null) {
            val updated = currentUser.copy(name = name, bio = bio, interests = interests)
            dao.updateUser(updated)
        } else {
            val newUser = UserEntity(
                name = name,
                bio = bio,
                profilePic = "avatar_default",
                goodDeedPoints = 120,
                interests = interests,
                badges = "Daily Faster"
            )
            dao.insertUser(newUser)
        }
    }

    suspend fun addGoodDeedPoints(points: Int, badgeToEarn: String?) = withContext(Dispatchers.IO) {
        val currentUser = dao.getUserSync()
        if (currentUser != null) {
            var updatedBadges = currentUser.badges
            if (badgeToEarn != null && !currentUser.badges.split(",").contains(badgeToEarn)) {
                updatedBadges = if (currentUser.badges.isEmpty()) badgeToEarn else "${currentUser.badges},$badgeToEarn"
            }
            val updated = currentUser.copy(
                goodDeedPoints = currentUser.goodDeedPoints + points,
                badges = updatedBadges
            )
            dao.updateUser(updated)
        }
    }

    // --- Videos ---
    val approvedVideos: Flow<List<VideoEntity>> = dao.getApprovedVideos()
    val allVideosAdmin: Flow<List<VideoEntity>> = dao.getAllVideosAdmin()

    suspend fun insertVideo(video: VideoEntity) = withContext(Dispatchers.IO) {
        dao.insertVideo(video)
    }

    suspend fun toggleLikeVideo(id: Int, isLiked: Boolean, likes: Int) = withContext(Dispatchers.IO) {
        // Find existing or update
        // Simple update: let's fetch list or directly write update logic.
        // For simplicity, we can pass the fully updated video from the UI state.
    }

    suspend fun updateVideoState(video: VideoEntity) = withContext(Dispatchers.IO) {
        dao.updateVideo(video)
    }

    suspend fun deleteVideo(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteVideo(id)
    }

    // --- Lessons ---
    val allLessons: Flow<List<LessonEntity>> = dao.getAllLessons()

    suspend fun updateLesson(lesson: LessonEntity) = withContext(Dispatchers.IO) {
        dao.updateLesson(lesson)
    }

    // --- Memes ---
    val approvedMemes: Flow<List<MemeEntity>> = dao.getApprovedMemes()
    val allMemesAdmin: Flow<List<MemeEntity>> = dao.getAllMemesAdmin()

    suspend fun insertMeme(meme: MemeEntity) = withContext(Dispatchers.IO) {
        dao.insertMeme(meme)
    }

    suspend fun updateMemeState(meme: MemeEntity) = withContext(Dispatchers.IO) {
        dao.updateMeme(meme)
    }

    suspend fun deleteMeme(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteMeme(id)
    }

    // --- News & Events ---
    val allNews: Flow<List<NewsEntity>> = dao.getAllNews()

    fun getNewsByCity(city: String): Flow<List<NewsEntity>> {
        return dao.getNewsByCity(city)
    }

    suspend fun insertNews(news: NewsEntity) = withContext(Dispatchers.IO) {
        dao.insertNews(news)
    }

    // --- Chat Groups ---
    val allGroups: Flow<List<ChatGroupEntity>> = dao.getAllGroups()

    suspend fun joinOrLeaveGroup(group: ChatGroupEntity) = withContext(Dispatchers.IO) {
        val updated = group.copy(
            isJoined = !group.isJoined,
            membersCount = group.membersCount + (if (group.isJoined) -1 else 1)
        )
        dao.updateGroup(updated)
    }

    // --- Chat Messages ---
    fun getMessagesForGroup(groupId: Int): Flow<List<MessageEntity>> {
        return dao.getMessagesForGroup(groupId)
    }

    suspend fun sendMessage(message: MessageEntity) = withContext(Dispatchers.IO) {
        dao.insertMessage(message)
    }

    // --- Database initialization ---
    suspend fun seedMockDataIfNeeded() = withContext(Dispatchers.IO) {
        val userCheck = dao.getUserSync()
        if (userCheck == null) {
            // 1. Set up a default user
            dao.insertUser(
                UserEntity(
                    id = 1,
                    name = "Bilal Ahmed",
                    bio = "Striving daily to follow the Sunnah and gain authentic Islamic knowledge 📖✨",
                    profilePic = "avatar_default",
                    goodDeedPoints = 150,
                    interests = "Quran study,Hadith studies,Seerah histories",
                    badges = "Daily Reciter,Fasting Hero"
                )
            )

            // 2. Prepopulate 3 Short Videos (approved)
            val initialVideos = listOf(
                VideoEntity(
                    title = "The Power of Tawakkul (Trusting Allah)",
                    creatorName = "Sheikh Abdul Basit",
                    creatorProfilePic = "sheikh_profile",
                    videoUrl = "https://example.com/stream1",
                    duration = "0:58",
                    description = "A beautiful and powerful reminder about leaving all your affairs to Allah, the absolute Best of Planners.",
                    likes = 480,
                    isLiked = false,
                    isVerifiedCreator = true,
                    isApprovedByAI = true
                ),
                VideoEntity(
                    title = "How to Stay Focused in Your Salah 🕌",
                    creatorName = "Dr. Yasir Qadhi",
                    creatorProfilePic = "yasir_profile",
                    videoUrl = "https://example.com/stream2",
                    duration = "1:25",
                    description = "Three immediate practical tips you can apply today to increase your Khushu' and calm during your daily prayers.",
                    likes = 720,
                    isLiked = true,
                    isVerifiedCreator = true,
                    isApprovedByAI = true
                ),
                VideoEntity(
                    title = "Sunnah Habits of Waking Up Early",
                    creatorName = "Ustadha Maryam",
                    creatorProfilePic = "maryam_profile",
                    videoUrl = "https://example.com/stream3",
                    duration = "1:10",
                    description = "Discover the immense barakah in the morning hours as taught by our Prophet Muhammad (PBUH).",
                    likes = 340,
                    isLiked = false,
                    isVerifiedCreator = false,
                    isApprovedByAI = true
                )
            )
            for (vid in initialVideos) {
                dao.insertVideo(vid)
            }

            // 3. Prepopulate Islamic Lessons
            val initialLessons = listOf(
                LessonEntity(
                    title = "The Concept of Tahara (Purification)",
                    category = "Fiqh",
                    description = "Learn the essential rules of cleanliness and physical purification (Wudu, Ghusl) which are the keys to validated Salah.",
                    content = "In Islam, purification (Tahara) is half of faith. Cleanliness is required before any salah. Wudu has four obligatory steps: washing the face, washing the arms up to the elbows, wiping the head/hair, and washing the feet to the ankles.\n\nWater used for purification must be pure (Tahur), which means it holds its original properties (not corrupted by impurities). Ghusl (complete bath) is required in certain major-impurity states before any devotional worship can be performed.",
                    isCompleted = false,
                    badgeEarned = "Tahara Scholar",
                    rewardPoints = 50
                ),
                LessonEntity(
                    title = "The Revelation of the Holy Quran",
                    category = "Quran",
                    description = "Journey through the night at Cave Hira where the first words: 'Read - Iqra' were revealed to the Prophet (PBUH).",
                    content = "The Holy Quran was revealed incrementally over a 23-year span. It began in the month of Ramadan of the year 610 CE, on the night of Al-Qadr (The Night of Decree) in Cave Hira, when Angel Jibreel commanded the Prophet Muhammad with the words: 'Iqra' (Read! In the name of your Lord who created).\n\nThe collection was meticulously preserved both in the absolute hearts of hafizeen (reciters) and through immediate recordings by primary scribes on tablets, leather sheets, and parchment.",
                    isCompleted = false,
                    badgeEarned = "Quran Pioneer",
                    rewardPoints = 75
                ),
                LessonEntity(
                    title = "Understanding Sahih Hadith Criteria",
                    category = "Hadith",
                    description = "How did scholars like Al-Bukhari filter tens of thousands of narrations to compile authentic teachings?",
                    content = "For a hadith to be classified as Sahih (authentic), Imam Bukhari and other scholars set five extremely strict guidelines:\n1. Sanad (Chain) Continuity: Every narrator must have met and directly heard from the person they are narrating from.\n2. Integrity (Adalah): Every narrator must be a trustworthy, practicing Muslim of solid character.\n3. Retention (Dabt): Narcotic accuracy in memorizing or recording in writing.\n4. No Shadh (Irregularity): The narration must not contradict stronger established narrations.\n5. No Illah (Hidden defects): No subtle theological holes in history or terminology.",
                    isCompleted = false,
                    badgeEarned = "Sunnah Guardian",
                    rewardPoints = 60
                ),
                LessonEntity(
                    title = "The Hijrah: Moving to Madinah",
                    category = "Seerah",
                    description = "Explore the strategic, spiritual, and community lessons of the migration that marked the beginning of the Hijri Calendar.",
                    content = "The Hijrah occurred in 622 CE. Facing severe persecution and plots in Makkah, the Muslims quietly moved to Yathrib (later named Madinah). The Prophet (PBUH) departed late with his closest friend Abu Bakr (RA), hiding in the Cave of Thawr where a spider web and a bird's nest famously concealed the entrance from pursuers.\n\nUpon arriving in Madinah, the Prophet established host neighborhoods, built the first Mosque (Al-Masjid an-Nabawi), and forged the historical brotherhood treaty between the Muhajireen (Migrants) and the Ansar (Helpers).",
                    isCompleted = false,
                    badgeEarned = "Seerah Traveler",
                    rewardPoints = 100
                ),
                LessonEntity(
                    title = "The Golden Age of Islamic Science",
                    category = "Islamic History",
                    description = "Discover the libraries and discoveries in Baghdad's House of Wisdom that paved the way for global modern science.",
                    content = "From the 8th to the 14th centuries, the Islamic world was the intellectual center of the world. Centered in Baghdad's 'House of Wisdom' (Bayt al-Hikmah), scholars gathered from all over the world to translate knowledge into Arabic and drive groundbreaking discoveries.\n\nIslamic breakthroughs established modern Algebra (by Al-Khwarizmi, hence 'Algorithm'), advanced Optics (Ibn al-Haytham, founder of the camera obscura principles), highly detailed Medicine (Ibn Sina, Avicenna, author of the Canon of Medicine), and globally navigated stellar Maps.",
                    isCompleted = false,
                    badgeEarned = "Golden Age Historian",
                    rewardPoints = 85
                )
            )
            dao.insertLessons(initialLessons)

            // 4. Prepopulate friendly approved memes
            val initialMemes = listOf(
                MemeEntity(
                    text = "When you set 5 Fajr alarms and wake up on the 6th one... right as the Sunnah countdown reaches 0:01 😅🕌",
                    imageUrl = "meme_fajr",
                    creatorName = "FajrStruggler",
                    likes = 340,
                    isLiked = false,
                    isApprovedByAI = true
                ),
                MemeEntity(
                    text = "My stomach making whale sounds in the middle of a quiet Tarawih prayer... 🐳🤫",
                    imageUrl = "meme_tarawih",
                    creatorName = "RamadanRoarer",
                    likes = 520,
                    isLiked = true,
                    isApprovedByAI = true
                ),
                MemeEntity(
                    text = "When you find your shoes exactly where you left them after a busy Jumu'ah Friday 👟✨ Alhamdulillah!",
                    imageUrl = "meme_shoes",
                    creatorName = "ShoeSeeker",
                    likes = 210,
                    isLiked = false,
                    isApprovedByAI = true
                )
            )
            for (meme in initialMemes) {
                dao.insertMeme(meme)
            }

            // 5. Prepopulate Global News Events
            val initialNews = listOf(
                NewsEntity(
                    title = "Pure Water Wells Campaign",
                    description = "Al-Khidmat is constructing 50 deep-water solar tube wells in water-scarce rural villages. Let's unite to secure pure clean drinking water as a Sadaqah Jariyah.",
                    orgName = "Al-Khidmat Trust",
                    locationCity = "Karachi",
                    category = "Charity",
                    date = "June 15, 2026"
                ),
                NewsEntity(
                    title = "Annual Youth Quran Camp & BBQ",
                    description = "Join us for a wonderful weekend in Epping Forest. Includes Tafseer circles, Archery (Sunnah sport), interactive Q&As, and an evening halal BBQ meet.",
                    orgName = "East London Mosque Youth",
                    locationCity = "London",
                    category = "Youth Camp",
                    date = "July 12, 2026"
                ),
                NewsEntity(
                    title = "Ramadan Relief Food Packs Distribution",
                    description = "We are packaging essential rice, flour, dates, and oil baskets to support 5000 families across disadvantaged locations.",
                    orgName = "Red Crescent Association",
                    locationCity = "Makkah",
                    category = "Charity",
                    date = "June 20, 2026"
                ),
                NewsEntity(
                    title = "Islamic Calligraphy Workshop for Teens",
                    description = "Learn the historic Thuluth script from master calligrapher Ahmed Al-Saeed. All materials provided.",
                    orgName = "Islamic Arts Society",
                    locationCity = "Karachi",
                    category = "Event",
                    date = "August 02, 2026"
                )
            )
            for (newsItem in initialNews) {
                dao.insertNews(newsItem)
            }

            // 6. Prepopulate Chat Groups
            val initialGroups = listOf(
                ChatGroupEntity(
                    name = "Daily Quran Challenge 📖",
                    description = "Let's read one page of Tafseer together daily and inspire each other towards consistent recital.",
                    category = "Quran Challenge",
                    membersCount = 1450,
                    isJoined = true
                ),
                ChatGroupEntity(
                    name = "Fajr Alarm Buddies ⏰",
                    description = "Post in the chat right after you wake up! Keep the community accountable to Fajr congregation.",
                    category = "Prayer",
                    membersCount = 820,
                    isJoined = false
                ),
                ChatGroupEntity(
                    name = "Hadith Study Circle 📜",
                    description = "Daily studies of Imam Nawawi's Forty Hadiths, focusing on practical actions.",
                    category = "Hadith Study",
                    membersCount = 490,
                    isJoined = false
                )
            )
            dao.insertGroups(initialGroups)

            // 7. Prepopulate starting Messages in Daily Quran Challenge (group id = 1)
            val initialMessages = listOf(
                MessageEntity(
                    groupId = 1,
                    senderName = "Scholar Yasir",
                    text = "Assalamu Alaikum beloved brothers and sisters! Let us focus on Surah Al-Mulk verse 1-5 tonight before resting. Read with Khushoo'.",
                    isScholar = true
                ),
                MessageEntity(
                    groupId = 1,
                    senderName = "Fatima Khan",
                    text = "Walaikum Assalam Sheikh! I finished reading my page. The Tafseer of verse 2 is incredibly eye-opening."
                ),
                MessageEntity(
                    groupId = 1,
                    senderName = "Zaid Ali",
                    text = "Recited! Alhamdulillah. Truly, Allah created life and death to test which of us is best in conduct."
                )
            )
            for (msg in initialMessages) {
                dao.insertMessage(msg)
            }
        }
    }
}
