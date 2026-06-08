package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val bio: String,
    val profilePic: String,
    val goodDeedPoints: Int,
    val interests: String, // Comma separated e.g., "Quran,Hadith,Seerah"
    val badges: String // Comma separated e.g., "Fasting Hero,Quran Reciter"
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val creatorName: String,
    val creatorProfilePic: String,
    val videoUrl: String, 
    val duration: String,
    val description: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val isVerifiedCreator: Boolean = true,
    val isApprovedByAI: Boolean = true,
    val isFlagged: Boolean = false,
    val moderationLog: String = ""
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // Quran, Hadith, Fiqh, Seerah, Islamic History
    val description: String,
    val content: String,
    val isCompleted: Boolean = false,
    val badgeEarned: String,
    val rewardPoints: Int
)

@Entity(tableName = "memes")
data class MemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val imageUrl: String, // Use either real or generated placeholder indices
    val creatorName: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val isApprovedByAI: Boolean = true,
    val isFlagged: Boolean = false,
    val flagReason: String = ""
)

@Entity(tableName = "news_events")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val orgName: String,
    val locationCity: String,
    val category: String, // Charity, Event, Youth Camp, Campaign
    val date: String
)

@Entity(tableName = "chat_groups")
data class ChatGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // Quran Challenge, Prayer, Youth Study, General
    val membersCount: Int,
    val isJoined: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isScholar: Boolean = false
)
