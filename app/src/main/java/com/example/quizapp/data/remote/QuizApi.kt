package com.example.quizapp.data.remote

import com.example.quizapp.data.dto.QuestionDto
import retrofit2.http.GET
import retrofit2.http.Query

interface QuizApi {
    @GET("questions")
    suspend fun getQuestions(
        @Query("limit") limit: Int = 10
    ): List<QuestionDto>
}
