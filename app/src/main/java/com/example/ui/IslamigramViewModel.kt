package com.example.ui

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class IslamigramViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = IslamigramDatabase.getDatabase(application)
    private val repository = IslamigramRepository(database.dao())

    // --- Authentication State ---
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- Active User Profile Flow ---
    val user: StateFlow<UserEntity?> = repository.userFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // --- Videos ---
    val approvedVideos: StateFlow<List<VideoEntity>> = repository.approvedVideos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adminVideos: StateFlow<List<VideoEntity>> = repository.allVideosAdmin.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Lessons ---
    val allLessons: StateFlow<List<LessonEntity>> = repository.allLessons.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Memes ---
    val approvedMemes: StateFlow<List<MemeEntity>> = repository.approvedMemes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adminMemes: StateFlow<List<MemeEntity>> = repository.allMemesAdmin.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- News ---
    private val _selectedCity = MutableStateFlow("All")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    val filteredNews: StateFlow<List<NewsEntity>> = _selectedCity
        .flatMapLatest { city ->
            if (city == "All") {
                repository.allNews
            } else {
                repository.getNewsByCity(city)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Chat Groups ---
    val allGroups: StateFlow<List<ChatGroupEntity>> = repository.allGroups.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Active Chat Room ---
    private val _activeGroupId = MutableStateFlow<Int?>(null)
    val activeGroupId: StateFlow<Int?> = _activeGroupId.asStateFlow()

    val activeGroupMessages: StateFlow<List<MessageEntity>> = _activeGroupId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getMessagesForGroup(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Active study session ---
    fun insertNews(news: NewsEntity) {
        viewModelScope.launch {
            repository.insertNews(news)
        }
    }

    private val _studyLesson = MutableStateFlow<LessonEntity?>(null)
    val studyLesson: StateFlow<LessonEntity?> = _studyLesson.asStateFlow()

    // --- AI Moderating Animation State ---
    private val _moderationProgressText = MutableStateFlow<String?>(null)
    val moderationProgressText: StateFlow<String?> = _moderationProgressText.asStateFlow()

    private val _lastModerationResult = MutableStateFlow<String?>(null)
    val lastModerationResult: StateFlow<String?> = _lastModerationResult.asStateFlow()

    // --- Realtime Clock and Prayer Times for countdown ---
    private val _currentTime = MutableStateFlow("")
    val currentTime: StateFlow<String> = _currentTime.asStateFlow()

    private val _countdownToNextPrayer = MutableStateFlow("02:45:12")
    val countdownToNextPrayer: StateFlow<String> = _countdownToNextPrayer.asStateFlow()

    private val _nextPrayerName = MutableStateFlow("Asr")
    val nextPrayerName: StateFlow<String> = _nextPrayerName.asStateFlow()

    // Global active Azaans happens around the world in different cities
    private val _globalAzaanList = MutableStateFlow<List<GlobalAzaan>>(emptyList())
    val globalAzaanList: StateFlow<List<GlobalAzaan>> = _globalAzaanList.asStateFlow()

    // Ramadan countdown
    private val _ramadanCountdownText = MutableStateFlow("Sehri ends in 4h 15m")
    val ramadanCountdownText: StateFlow<String> = _ramadanCountdownText.asStateFlow()

    init {
        // Run database seeding safely in background
        viewModelScope.launch {
            repository.seedMockDataIfNeeded()
            generateGlobalAzaans()
        }

        // Start dynamic clock/prayer calculation loops
        startPrayerCountdownTimer()
    }

    // --- Actions ---

    fun login(email: String, phone: String) {
        viewModelScope.launch {
            if (email.contains("@") && email.length > 5) {
                _isLoggedIn.value = true
                _authError.value = null
            } else {
                _authError.value = "Please enter a valid Email Address"
            }
        }
    }

    fun signup(name: String, email: String, bio: String) {
        viewModelScope.launch {
            if (name.isEmpty() || email.isEmpty()) {
                _authError.value = "Name and Email are required"
                return@launch
            }
            _isLoggedIn.value = true
            _authError.value = null
            repository.updateProfile(name, bio, "Quran study,Hadith studies")
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun setCityFilter(city: String) {
        _selectedCity.value = city
    }

    fun enterChatGroup(groupId: Int) {
        _activeGroupId.value = groupId
    }

    fun exitChatGroup() {
        _activeGroupId.value = null
    }

    fun selectLesson(lesson: LessonEntity) {
        _studyLesson.value = lesson
    }

    // --- Post Video Action ---
    fun postVideo(title: String, creatorName: String, duration: String, description: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            _moderationProgressText.value = "Uploading and invoking Gemini AI content moderator..."
            delay(1500)
            
            // Invoke Gemini Content Moderation
            val textToModerate = "$title, description: $description"
            val result = GeminiModerator.moderateText(textToModerate)
            
            _moderationProgressText.value = "Gemini Verdict: " + (if (result.approved) "Approved (Halal)" else "Flagged")
            _lastModerationResult.value = result.reason
            delay(1500)
            
            val newVideo = VideoEntity(
                title = title,
                creatorName = creatorName,
                creatorProfilePic = "avatar_default",
                videoUrl = "https://example.com/uploaded_stream",
                duration = duration,
                description = description,
                likes = 0,
                isApprovedByAI = result.approved,
                isFlagged = !result.approved,
                moderationLog = result.reason
            )
            
            repository.insertVideo(newVideo)
            _moderationProgressText.value = null
            callback(result.approved)
        }
    }

    // --- Post Meme Action ---
    fun postMeme(text: String, imageUrl: String, creatorName: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            _moderationProgressText.value = "Sending meme to Gemini AI Content Moderation..."
            delay(1500)

            val result = GeminiModerator.moderateText(text)
            
            _moderationProgressText.value = "Gemini Verdict: " + (if (result.approved) "Approved (Halal)" else "Flagged")
            _lastModerationResult.value = result.reason
            delay(1500)

            val newMeme = MemeEntity(
                text = text,
                imageUrl = imageUrl,
                creatorName = creatorName,
                likes = 0,
                isApprovedByAI = result.approved,
                isFlagged = !result.approved,
                flagReason = result.reason
            )

            repository.insertMeme(newMeme)
            _moderationProgressText.value = null
            callback(result.approved)
        }
    }

    // --- Like Video ---
    fun likeVideo(video: VideoEntity) {
        viewModelScope.launch {
            val updated = video.copy(
                isLiked = !video.isLiked,
                likes = video.likes + (if (video.isLiked) -1 else 1)
            )
            repository.updateVideoState(updated)
            
            // Grant points when liking
            if (updated.isLiked) {
                repository.addGoodDeedPoints(2, null)
            }
        }
    }

    // --- Like Meme ---
    fun likeMeme(meme: MemeEntity) {
        viewModelScope.launch {
            val updated = meme.copy(
                isLiked = !meme.isLiked,
                likes = meme.likes + (if (meme.isLiked) -1 else 1)
            )
            repository.updateMemeState(updated)
            
            if (updated.isLiked) {
                repository.addGoodDeedPoints(2, null)
            }
        }
    }

    // --- Complete Lesson & Unlock Badges ---
    fun completeLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            if (!lesson.isCompleted) {
                val updated = lesson.copy(isCompleted = true)
                repository.updateLesson(updated)
                
                // Earn points & badges
                repository.addGoodDeedPoints(lesson.rewardPoints, lesson.badgeEarned)
                
                // Update active study model to success state
                _studyLesson.value = updated
            }
        }
    }

    // --- Send Group Message ---
    fun sendGroupMessage(text: String) {
        val groupId = _activeGroupId.value ?: return
        val currentUser = user.value ?: return
        viewModelScope.launch {
            val newMsg = MessageEntity(
                groupId = groupId,
                senderName = currentUser.name,
                text = text,
                isScholar = currentUser.badges.contains("Scholar") || currentUser.name.contains("Sheikh")
            )
            repository.sendMessage(newMsg)
        }
    }

    fun joinOrLeaveGroup(group: ChatGroupEntity) {
        viewModelScope.launch {
            repository.joinOrLeaveGroup(group)
        }
    }

    // --- Admin Functions ---
    fun adminApproveVideo(video: VideoEntity) {
        viewModelScope.launch {
            val updated = video.copy(isFlagged = false, isApprovedByAI = true, moderationLog = "Approved manually by Human Admin.")
            repository.updateVideoState(updated)
        }
    }

    fun adminDeleteVideo(id: Int) {
        viewModelScope.launch {
            repository.deleteVideo(id)
        }
    }

    fun adminApproveMeme(meme: MemeEntity) {
        viewModelScope.launch {
            val updated = meme.copy(isFlagged = false, isApprovedByAI = true, flagReason = "Approved manually by Human Admin.")
            repository.updateMemeState(updated)
        }
    }

    fun adminDeleteMeme(id: Int) {
        viewModelScope.launch {
            repository.deleteMeme(id)
        }
    }

    // --- Helper calculations & clock ---
    private fun generateGlobalAzaans() {
        _globalAzaanList.value = listOf(
            GlobalAzaan("Makkah (Al-Haram)", "Maghrib", "19:02", true),
            GlobalAzaan("Medina", "Asr", "15:45", false),
            GlobalAzaan("Cairo", "Dhuhr", "12:12", false),
            GlobalAzaan("Karachi", "Fajr", "04:15", false),
            GlobalAzaan("Jakarta", "Isha", "20:05", true),
            GlobalAzaan("London", "Sunrise", "04:46", false),
            GlobalAzaan("New York", "Fajr", "04:02", true)
        )
    }

    private fun startPrayerCountdownTimer() {
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                val calendar = Calendar.getInstance()
                
                // Clock display
                val sdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
                _currentTime.value = sdf.format(calendar.time)

                // Simulated changing countdowns to local prayer times (e.g. Asr countdown)
                val hour = calendar.get(Calendar.HOUR_OF_DAY)
                val minute = calendar.get(Calendar.MINUTE)
                val sec = calendar.get(Calendar.SECOND)

                val targetHour = 16 // 04:00 PM for Asr
                val targetMin = 45
                
                val currentSecs = hour * 3600 + minute * 60 + sec
                val targetSecs = targetHour * 3600 + targetMin * 60

                val diff = targetSecs - currentSecs
                if (diff > 0) {
                    _nextPrayerName.value = "Asr"
                    val h = diff / 3600
                    val m = (diff % 3600) / 60
                    val s = diff % 60
                    _countdownToNextPrayer.value = String.format("%02d:%02d:%02d", h, m, s)
                } else {
                    _nextPrayerName.value = "Maghrib"
                    val targetMaghribSecs = 19 * 3600 + 15 * 60
                    val diffMaghrib = targetMaghribSecs - currentSecs
                    if (diffMaghrib > 0) {
                        val h = diffMaghrib / 3600
                        val m = (diffMaghrib % 3600) / 60
                        val s = diffMaghrib % 60
                        _countdownToNextPrayer.value = String.format("%02d:%02d:%02d", h, m, s)
                    } else {
                        _nextPrayerName.value = "Isha"
                        _countdownToNextPrayer.value = "01:15:32"
                    }
                }

                // Ramadan counts:
                _ramadanCountdownText.value = if (calendar.get(Calendar.HOUR_OF_DAY) < 19) {
                    val iftarH = 19 - hour - 1
                    val iftarM = 60 - minute - 1
                    "Iftar in ${iftarH}h ${iftarM}m"
                } else {
                    val sehriH = (28 - hour - 1) % 24
                    val sehriM = 60 - minute - 1
                    "Suhoor ends in ${sehriH}h ${sehriM}m"
                }

                handler.postDelayed(this, 1000)
            }
        }
        handler.post(runnable)
    }
}

data class GlobalAzaan(
    val cityName: String,
    val prayerName: String,
    val time: String,
    val isActiveNow: Boolean
)
