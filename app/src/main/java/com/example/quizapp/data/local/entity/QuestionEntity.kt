package com.example.quizapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.quizapp.domain.model.Question

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val category: String,
    val difficulty: String
)

fun QuestionEntity.toDomain(): Question {
    return Question(
        id = id,
        questionText = questionText,
        options = options,
        correctAnswer = correctAnswer,
        category = category,
        difficulty = difficulty
    )
}
