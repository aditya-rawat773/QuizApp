package com.example.quizapp.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizapp.domain.model.QuizResult
import com.example.quizapp.ui.components.OptionCard
import com.example.quizapp.ui.components.QuizTimer


@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onFinish: (QuizResult) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState is QuizUiState.Loading) {
            viewModel.handleIntent(QuizIntent.LoadQuiz)
        }
    }
    
    val state = uiState
    if (state is QuizUiState.Finished) {
        LaunchedEffect(state) {
            onFinish(state.result)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (state) {
                QuizUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is QuizUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.handleIntent(QuizIntent.LoadQuiz) }) {
                            Text("Retry")
                        }
                    }
                }
                is QuizUiState.Finished -> {
                }
                is QuizUiState.Active -> {
                    ActiveQuizScreen(
                        state = state,
                        onIntent = viewModel::handleIntent
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveQuizScreen(
    state: QuizUiState.Active,
    onIntent: (QuizIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Question ${state.questionIndex + 1}/${state.totalQuestions}",
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        QuizTimer(
            totalTime = 10_000,
            remainingTime = state.remainingTimeMillis
        )
        Text(
            text = "${(state.remainingTimeMillis / 1000) + 1}s",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = state.question.questionText,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        state.question.options.forEach { option ->
            val isOptionCorrect = if (state.isAnswerCorrect != null) {
                 option == state.question.correctAnswer
            } else null
            
            val isSelected = option == state.selectedOption

            OptionCard(
                text = option,
                isSelected = isSelected,
                isCorrect = isOptionCorrect, 
                isResultState = state.isAnswerCorrect != null,
                onClick = { onIntent(QuizIntent.SelectOption(option)) }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { onIntent(QuizIntent.SubmitAnswer) },
            enabled = state.selectedOption != null && state.isAnswerCorrect == null,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Submit Answer")
            }

    }
}

