package com.example.quizapp.domain.model

data class Question(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val category: String,
    val difficulty: String
)
