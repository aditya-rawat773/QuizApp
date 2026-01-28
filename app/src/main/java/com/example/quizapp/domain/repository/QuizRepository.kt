package com.example.quizapp.domain.repository

import com.example.quizapp.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface QuizRepository {

    suspend fun getQuestions(): Flow<Result<List<Question>>>
}
