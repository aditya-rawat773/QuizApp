package com.example.quizapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.quizapp.data.local.entity.QuestionEntity

@Dao
interface QuizDao {
    @Upsert
    suspend fun upsertAll(questions: List<QuestionEntity>)

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestions(): List<QuestionEntity>

    @Query("DELETE FROM questions")
    suspend fun clearAll()
}
