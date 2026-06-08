package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IslamigramDao {

    // --- User Dao ---
    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    fun getUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    suspend fun getUserSync(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    // --- Videos Dao (Vertical Feed) ---
    @Query("SELECT * FROM videos WHERE isFlagged = 0 ORDER BY id DESC")
    fun getApprovedVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos ORDER BY id DESC")
    fun getAllVideosAdmin(): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: VideoEntity)

    @Update
    suspend fun updateVideo(video: VideoEntity)

    @Query("DELETE FROM videos WHERE id = :id")
    suspend fun deleteVideo(id: Int)

    // --- Lessons Dao ---
    @Query("SELECT * FROM lessons ORDER BY id ASC")
    fun getAllLessons(): Flow<List<LessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Update
    suspend fun updateLesson(lesson: LessonEntity)

    // --- Memes Dao ---
    @Query("SELECT * FROM memes WHERE isFlagged = 0 ORDER BY id DESC")
    fun getApprovedMemes(): Flow<List<MemeEntity>>

    @Query("SELECT * FROM memes ORDER BY id DESC")
    fun getAllMemesAdmin(): Flow<List<MemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeme(meme: MemeEntity)

    @Update
    suspend fun updateMeme(meme: MemeEntity)

    @Query("DELETE FROM memes WHERE id = :id")
    suspend fun deleteMeme(id: Int)

    // --- News Dao ---
    @Query("SELECT * FROM news_events ORDER BY id DESC")
    fun getAllNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM news_events WHERE locationCity = :city ORDER BY id DESC")
    fun getNewsByCity(city: String): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity)

    // --- Chat Groups Dao ---
    @Query("SELECT * FROM chat_groups ORDER BY membersCount DESC")
    fun getAllGroups(): Flow<List<ChatGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<ChatGroupEntity>)

    @Update
    suspend fun updateGroup(group: ChatGroupEntity)

    // --- Messages Dao ---
    @Query("SELECT * FROM messages WHERE groupId = :groupId ORDER BY timestamp ASC")
    fun getMessagesForGroup(groupId: Int): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
}
