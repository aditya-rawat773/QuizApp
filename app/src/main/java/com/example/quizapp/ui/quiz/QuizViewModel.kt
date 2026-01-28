package com.example.quizapp.ui.quiz

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.model.Question
import com.example.quizapp.domain.model.QuizResult
import com.example.quizapp.domain.usecase.GetQuestionsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var questions: List<Question> = emptyList()
    private var currentQuestionIndex = 0
    private var score = 0
    
    private val answerHistory = mutableMapOf<Int, AnswerHistoryState>()
    
    private var questionEndTime: Long = 0
    private var timerJob: Job? = null
    
    private val TIME_PER_QUESTION_MS = 10_000L

    fun handleIntent(intent: QuizIntent) {
        when (intent) {
            QuizIntent.LoadQuiz -> loadQuestions()
            is QuizIntent.SelectOption -> selectOption(intent.option)
            QuizIntent.SubmitAnswer -> submitAnswer()
            QuizIntent.NextQuestion -> nextQuestion()
            QuizIntent.PreviousQuestion -> previousQuestion()
            QuizIntent.TimerExpired -> onTimerExpired()
        }
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _uiState.value = QuizUiState.Loading
            getQuestionsUseCase().collect { result ->
                result.onSuccess { fetchedQuestions ->
                    questions = fetchedQuestions
                    if (questions.isNotEmpty()) {
                        currentQuestionIndex = 0
                        score = 0
                        answerHistory.clear()
                        startQuestion()
                    } else {
                        _uiState.value = QuizUiState.Error("No questions found.")
                    }
                }.onFailure { error ->
                    _uiState.value = QuizUiState.Error(error.localizedMessage ?: "Failed to load questions.")
                }
            }
        }
    }

    private fun startQuestion() {
        if (currentQuestionIndex >= questions.size) {
            finishQuiz()
            return
        }

        val question = questions[currentQuestionIndex]
        val total = questions.size

        val history = answerHistory[currentQuestionIndex]
        
        if (history != null) {
            timerJob?.cancel()
            _uiState.value = QuizUiState.Active(
                question = question,
                questionIndex = currentQuestionIndex,
                totalQuestions = total,
                selectedOption = history.selectedOption,
                isAnswerCorrect = history.isAnswerCorrect,
                remainingTimeMillis = 0,
                isTimerRunning = false
            )
        } else {
            questionEndTime = SystemClock.elapsedRealtime() + TIME_PER_QUESTION_MS
            _uiState.value = QuizUiState.Active(
                question = question,
                questionIndex = currentQuestionIndex,
                totalQuestions = total,
                remainingTimeMillis = TIME_PER_QUESTION_MS,
                isTimerRunning = true
            )
            startTimerLoop()
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                val remaining = questionEndTime - SystemClock.elapsedRealtime()
                
                if (remaining <= 0) {
                    handleIntent(QuizIntent.TimerExpired)
                    break
                }
                
                _uiState.update { state ->
                    if (state is QuizUiState.Active && state.isTimerRunning) {
                        state.copy(remainingTimeMillis = remaining)
                    } else {
                        state
                    }
                }
                delay(100)
            }
        }
    }

    private fun selectOption(option: String) {
        _uiState.update { state ->
            if (state is QuizUiState.Active && state.isAnswerCorrect == null) {
                state.copy(selectedOption = option)
            } else {
                state
            }
        }
    }

    private fun submitAnswer() {
        val currentState = _uiState.value as? QuizUiState.Active ?: return
        if (currentState.isAnswerCorrect != null) return
        
        val selected = currentState.selectedOption ?: return

        timerJob?.cancel()

        val isCorrect = selected == currentState.question.correctAnswer
        if (isCorrect) {
            score++
        }

        answerHistory[currentQuestionIndex] = AnswerHistoryState(
            selectedOption = selected,
            isAnswerCorrect = isCorrect,
            timeTakenMillis = TIME_PER_QUESTION_MS - currentState.remainingTimeMillis
        )

        _uiState.update { 
            currentState.copy(
                isAnswerCorrect = isCorrect,
                isTimerRunning = false
            )
        }
        
        viewModelScope.launch {
            delay(1500)
            handleIntent(QuizIntent.NextQuestion)
        }
    }
    
    private fun onTimerExpired() {
        val currentState = _uiState.value as? QuizUiState.Active ?: return
        if (currentState.isAnswerCorrect != null) return

        answerHistory[currentQuestionIndex] = AnswerHistoryState(
            selectedOption = "",
            isAnswerCorrect = false,
            timeTakenMillis = TIME_PER_QUESTION_MS
        )

        _uiState.update {
            currentState.copy(
                isAnswerCorrect = false,
                isTimerRunning = false,
                remainingTimeMillis = 0
            )
        }
        
        viewModelScope.launch {
            delay(1500)
            handleIntent(QuizIntent.NextQuestion)
        }
    }

    private fun nextQuestion() {
        currentQuestionIndex++
        startQuestion()
    }

    private fun previousQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--
            startQuestion()
        }
    }

    private fun finishQuiz() {
        val finalScore = answerHistory.values.count { it.isAnswerCorrect }
        _uiState.value = QuizUiState.Finished(
            QuizResult(questions.size, finalScore)
        )
    }

}
