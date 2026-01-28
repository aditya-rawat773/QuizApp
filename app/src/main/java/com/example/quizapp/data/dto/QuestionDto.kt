package com.example.quizapp.data.dto

import com.google.gson.annotations.SerializedName
import com.example.quizapp.domain.model.Question

data class QuestionDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("question")
    val question: QuestionTextDto,
    @SerializedName("correctAnswer")
    val correctAnswer: String,
    @SerializedName("incorrectAnswers")
    val incorrectAnswers: List<String>,
    @SerializedName("category")
    val category: String,
    @SerializedName("difficulty")
    val difficulty: String
)

data class QuestionTextDto(
    @SerializedName("text")
    val text: String
)

fun QuestionDto.toDomain(): Question {
    val allOptions = (incorrectAnswers + correctAnswer).shuffled()
    return Question(
        id = id,
        questionText = question.text,
        options = allOptions,
        correctAnswer = correctAnswer,
        category = category,
        difficulty = difficulty
    )
}
