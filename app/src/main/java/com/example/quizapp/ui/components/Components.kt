package com.example.quizapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuizTimer(
    totalTime: Long,
    remainingTime: Long,
    modifier: Modifier = Modifier
) {
    val progress = remainingTime.toFloat() / totalTime.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "TimeProgress")
    
    val color = when {
        progress > 0.5f -> Color(0xFF4CAF50) // Green
        progress > 0.2f -> Color(0xFFFFC107) // Amber
        else -> Color(0xFFF44336) // Red
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color.LightGray.copy(alpha = 0.3f),
        )
    }
}

@Composable
fun OptionCard(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean?,
    isResultState: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isResultState && isCorrect == true -> Color(0xFFD1F2D3)
            isResultState && isSelected && isCorrect == false -> Color(0xFFFFCDD2)
            isSelected && !isResultState -> Color(0xFFE3F2FD)
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "CardColor"
    )

    val borderColor = when {
        isResultState && isCorrect == true -> Color(0xFF4CAF50)
        isResultState && isSelected && isCorrect == false -> Color(0xFFF44336)
        isSelected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(enabled = !isResultState, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = if (borderColor != Color.Transparent) BorderStroke(2.dp, borderColor) else null
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = if (isResultState && isSelected) Color.White else Color.Black
                )
            )
        }
    }
}
