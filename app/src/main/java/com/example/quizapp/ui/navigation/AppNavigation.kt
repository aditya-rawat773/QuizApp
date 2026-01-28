package com.example.quizapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quizapp.ui.quiz.QuizScreen
import com.example.quizapp.ui.quiz.QuizViewModel
import com.example.quizapp.ui.result.ResultScreen
import com.example.quizapp.ui.start.StartScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "start") {
        
        // 1. Start Screen
        composable("start") {
            StartScreen(
                onStartQuiz = {
                    navController.navigate("quiz")
                }
            )
        }

        // 2. Quiz Screen
        composable("quiz") {
            val viewModel: QuizViewModel = hiltViewModel()
            
            QuizScreen(
                viewModel = viewModel,
                onFinish = { result ->
                    navController.navigate("result/${result.correctAnswers}/${result.totalQuestions}") {
                        popUpTo("start") { inclusive = false }
                    }
                }
            )
        }

        // 3. Result Screen
        composable(
            route = "result/{correct}/{total}",
            arguments = listOf(
                navArgument("correct") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val correct = backStackEntry.arguments?.getInt("correct") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0

            ResultScreen(
                correctAnswers = correct,
                totalQuestions = total,
                onRestart = {
                    navController.navigate("quiz") {
                        popUpTo("start") { inclusive = false }
                    }
                }
            )
        }
    }
}
