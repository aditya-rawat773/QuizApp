package com.example.quizapp.ui.quiz

import com.example.quizapp.domain.model.Question
import com.example.quizapp.domain.model.QuizResult

sealed interface QuizUiState {
    data object Loading : QuizUiState
    data class Error(val message: String) : QuizUiState
    
    data class Active(
        val question: Question,
        val questionIndex: Int,
        val totalQuestions: Int,
        val selectedOption: String? = null,
        val isAnswerCorrect: Boolean? = null,
        val remainingTimeMillis: Long = 10_000,
        val isTimerRunning: Boolean = true
    ) : QuizUiState

    data class Finished(
        val result: QuizResult
    ) : QuizUiState
}

sealed interface QuizIntent {
    data object LoadQuiz : QuizIntent
    data class SelectOption(val option: String) : QuizIntent
    data object SubmitAnswer : QuizIntent
    data object NextQuestion : QuizIntent
    data object PreviousQuestion : QuizIntent
    data object TimerExpired : QuizIntent
}
