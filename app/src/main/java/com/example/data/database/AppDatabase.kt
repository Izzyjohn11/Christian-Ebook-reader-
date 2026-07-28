package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.database.dao.BibleDao
import com.example.data.database.dao.BookDao
import com.example.data.database.dao.BookmarkDao
import com.example.data.database.dao.GroupReadingDao
import com.example.data.database.dao.NoteHighlightDao
import com.example.data.database.dao.ReadingPlanDao
import com.example.data.database.dao.UserDao
import com.example.data.database.entities.BibleVerseEntity
import com.example.data.database.entities.BookEntity
import com.example.data.database.entities.BookmarkEntity
import com.example.data.database.entities.GroupChatMessageEntity
import com.example.data.database.entities.GroupReadingRoomEntity
import com.example.data.database.entities.HighlightEntity
import com.example.data.database.entities.MarginNoteEntity
import com.example.data.database.entities.ReadingPlanEntity
import com.example.data.database.entities.ReadingPlanProgressEntity
import com.example.data.database.entities.UserEntity

@Database(
    entities = [
        BookEntity::class,
        BibleVerseEntity::class,
        HighlightEntity::class,
        MarginNoteEntity::class,
        ReadingPlanEntity::class,
        ReadingPlanProgressEntity::class,
        BookmarkEntity::class,
        UserEntity::class,
        GroupReadingRoomEntity::class,
        GroupChatMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun bibleDao(): BibleDao
    abstract fun noteHighlightDao(): NoteHighlightDao
    abstract fun readingPlanDao(): ReadingPlanDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun userDao(): UserDao
    abstract fun groupReadingDao(): GroupReadingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "christian_reader_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
