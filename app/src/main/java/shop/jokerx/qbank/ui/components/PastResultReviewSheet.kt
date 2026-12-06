package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import shop.jokerx.qbank.R
import shop.jokerx.qbank.core.media.ScoreCardGenerator
import shop.jokerx.qbank.data.remote.dto.AttemptResultReviewDto
import shop.jokerx.qbank.data.remote.dto.ReviewQuestionItemDto
import shop.jokerx.qbank.ui.theme.EmeraldPass
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Full-Bleed Question-by-Question Review Sheet for Past Exam Attempts (GET /attempts/{id}/result).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastResultReviewSheet(
    review: AttemptResultReviewDto?,
    onDismiss: () -> Unit
) {
    if (review == null) return
    val context = LocalContext.current
    var filterMode by remember { mutableStateOf(0) } // 0 = All, 1 = Incorrect, 2 = Correct

    val filtered = remember(review, filterMode) {
        when (filterMode) {
            1 -> review.questions.filter { it.outcome.equals("incorrect", true) || (it.selectedAnswer != null && it.correctAnswer != null && it.selectedAnswer != it.correctAnswer) }
            2 -> review.questions.filter { it.outcome.equals("correct", true) || (it.selectedAnswer != null && it.correctAnswer != null && it.selectedAnswer == it.correctAnswer) }
            else -> review.questions
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.9f)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(review.examName.ifBlank { stringResource(R.string.review_title) }, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    val scorePct = review.score?.toInt() ?: 0
                    val statusColor = if (review.passed == true) EmeraldPass else MaterialTheme.colorScheme.error
                    Text(
                        text = "$scorePct% · ${review.correctCount}/${review.questionCount} · ${if (review.passed == true) stringResource(R.string.status_passed) else stringResource(R.string.status_review_needed)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor
                    )
                }
                IconButton(onClick = {
                    ScoreCardGenerator.shareScoreCard(
                        context = context,
                        examName = review.examName.ifBlank { "Qbank Exam" },
                        scorePercent = review.score?.toInt() ?: 0,
                        passed = review.passed == true,
                        totalQuestions = review.questionCount
                    )
                }) {
                    Icon(Icons.Filled.Share, stringResource(R.string.share_score_card), tint = QbankCobalt)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filterMode == 0, onClick = { filterMode = 0 }, label = { Text(stringResource(R.string.filter_all)) })
                FilterChip(selected = filterMode == 1, onClick = { filterMode = 1 }, label = { Text(stringResource(R.string.filter_incorrect)) })
                FilterChip(selected = filterMode == 2, onClick = { filterMode = 2 }, label = { Text(stringResource(R.string.filter_correct)) })
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.review_empty_filter),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                items(filtered, key = { "${it.position}_${it.questionId ?: 0}" }) { q ->
                    ReviewQuestionRow(q)
                    HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
                }
            }
        }
    }
}

@Composable
private fun ReviewQuestionRow(q: ReviewQuestionItemDto) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
        val isCorrect = q.outcome.equals("correct", true) || (q.selectedAnswer != null && q.correctAnswer != null && q.selectedAnswer == q.correctAnswer)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Q${q.position}", style = MaterialTheme.typography.labelLarge, color = QbankCobalt, fontWeight = FontWeight.Bold)
            Text(
                text = if (isCorrect) stringResource(R.string.outcome_correct) else stringResource(R.string.outcome_incorrect),
                style = MaterialTheme.typography.labelMedium,
                color = if (isCorrect) EmeraldPass else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(q.body, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(10.dp))

        if (q.options.isNotEmpty()) {
            q.options.forEachIndexed { index, opt ->
                val isSelected = q.selectedAnswer == index
                val isAnswer = q.correctAnswer == index
                val bg = when {
                    isAnswer -> EmeraldPass.copy(alpha = 0.12f)
                    isSelected && !isAnswer -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                    else -> Color.Transparent
                }
                val fg = when {
                    isAnswer -> EmeraldPass
                    isSelected && !isAnswer -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${('A' + index)}. $opt",
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg,
                        fontWeight = if (isAnswer || isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
        } else if (!q.answerText.isNullOrBlank()) {
            Text(q.answerText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!q.awardedPoints.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("${q.awardedPoints} / ${q.maxPoints ?: "-"}", style = MaterialTheme.typography.labelMedium, color = QbankCobalt)
            }
        }

        val note = q.explanation.ifBlank { q.gradingNote.orEmpty() }
        if (note.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(8.dp))
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
