package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [QuestionEntity::class, HighlightEntity::class, TestAttemptEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class NeetEssayDatabase : RoomDatabase() {
    abstract fun neetDao(): NeetDao

    companion object {
        @Volatile private var INSTANCE: NeetEssayDatabase? = null

        fun getInstance(context: Context): NeetEssayDatabase =
            INSTANCE
                ?: synchronized(this) {
                    INSTANCE
                        ?: Room.databaseBuilder(
                                context.applicationContext,
                                NeetEssayDatabase::class.java,
                                "neet_essay.db",
                            )
                            .fallbackToDestructiveMigration(dropAllTables = true)
                            .build()
                            .also { INSTANCE = it }
                }
    }
}
