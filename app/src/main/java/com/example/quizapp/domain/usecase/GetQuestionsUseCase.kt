package com.example.quizapp.domain.usecase

import com.example.quizapp.domain.model.Question
import com.example.quizapp.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow

class GetQuestionsUseCase(
    private val repository: QuizRepository
) {
    suspend operator fun invoke(): Flow<Result<List<Question>>> {
        return repository.getQuestions()
    }
}
