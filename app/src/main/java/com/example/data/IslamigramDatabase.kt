package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        VideoEntity::class,
        LessonEntity::class,
        MemeEntity::class,
        NewsEntity::class,
        ChatGroupEntity::class,
        MessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class IslamigramDatabase : RoomDatabase() {
    abstract fun dao(): IslamigramDao

    companion object {
        @Volatile
        private var INSTANCE: IslamigramDatabase? = null

        fun getDatabase(context: Context): IslamigramDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    IslamigramDatabase::class.java,
                    "islamigram_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
