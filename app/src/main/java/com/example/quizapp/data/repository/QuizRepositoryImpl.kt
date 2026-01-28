import com.example.quizapp.data.remote.QuizApi
import com.example.quizapp.data.dto.toDomain
import com.example.quizapp.domain.model.Question
import com.example.quizapp.domain.repository.QuizRepository
import com.example.quizapp.data.local.entity.toDomain
import javax.inject.Inject

import com.example.quizapp.data.local.QuizDao
import com.example.quizapp.data.local.entity.QuestionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class QuizRepositoryImpl @Inject constructor(
    private val api: QuizApi,
    private val dao: QuizDao
) : QuizRepository {

    override suspend fun getQuestions(): Flow<Result<List<Question>>> = flow {
         try {
            val dtos = api.getQuestions(limit = 10)
            val domainQuestions = dtos.map { it.toDomain() }
            
            dao.clearAll()
            dao.upsertAll(domainQuestions.map { it.toEntity() })
            
            emit(Result.success(domainQuestions))
        } catch (e: Exception) {
            try {
                val localEntities = dao.getAllQuestions()
                if (localEntities.isNotEmpty()) {
                    emit(Result.success(localEntities.map { it.toDomain() }))
                } else {
                    emit(Result.failure(e))
                }
            } catch (dbError: Exception) {
                emit(Result.failure(e))
            }
        }
    }.flowOn(Dispatchers.IO)
    
    private fun Question.toEntity(): QuestionEntity {
        return QuestionEntity(
            id = id,
            questionText = questionText,
            options = options,
            correctAnswer = correctAnswer,
            category = category,
            difficulty = difficulty
        )
    }
}
