package com.example.quizapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.quizapp.data.local.converter.Converters
import com.example.quizapp.data.local.entity.QuestionEntity

@Database(
    entities = [QuestionEntity::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao
}
