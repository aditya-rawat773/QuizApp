package com.example.quizapp.ui.quiz

data class AnswerHistoryState(
    val selectedOption: String,
    val isAnswerCorrect: Boolean,
    val timeTakenMillis: Long
)
