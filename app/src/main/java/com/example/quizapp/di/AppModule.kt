package com.example.quizapp.di

import QuizRepositoryImpl
import com.example.quizapp.data.local.QuizDao
import com.example.quizapp.data.local.QuizDatabase
import com.example.quizapp.data.remote.QuizApi
import com.example.quizapp.domain.repository.QuizRepository
import com.example.quizapp.domain.usecase.GetQuestionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideQuizApi(): QuizApi {
        return Retrofit.Builder()
            .baseUrl("https://the-trivia-api.com/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuizApi::class.java)
    }

    @Provides
    @Singleton
    fun provideQuizDatabase(app: android.app.Application): QuizDatabase {
        return androidx.room.Room.databaseBuilder(
            app,
            QuizDatabase::class.java,
            "quiz.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideQuizDao(db: QuizDatabase): QuizDao {
        return db.quizDao()
    }

    @Provides
    @Singleton
    fun provideQuizRepository(api: QuizApi, dao: QuizDao): QuizRepository {
        return QuizRepositoryImpl(api, dao)
    }

    @Provides
    @Singleton
    fun provideGetQuestionsUseCase(repository: QuizRepository): GetQuestionsUseCase {
        return GetQuestionsUseCase(repository)
    }
}
