package com.example.quizapp.domain.model

data class QuizResult(
    val totalQuestions: Int,
    val correctAnswers: Int,
    val finalScorePct: Int = (correctAnswers * 100) / totalQuestions
)
