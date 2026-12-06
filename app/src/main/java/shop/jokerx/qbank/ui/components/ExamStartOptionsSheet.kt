package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import shop.jokerx.qbank.data.remote.dto.ExamItemDto

/**
 * Full-Bleed Exam Start Sheet: lets the user choose Timed Exam vs Study Practice
 * and question count before calling POST /exams/{id}/attempts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamStartOptionsSheet(
    exam: ExamItemDto?,
    onDismiss: () -> Unit,
    onConfirmStart: (examId: String, mode: String, questionCount: Int?) -> Unit
) {
    if (exam == null) return
    var selectedMode by remember(exam.id) { mutableStateOf("exam") }
    val maxQ = exam.questionCount.coerceAtLeast(1)
    val countOptions = remember(maxQ) {
        listOfNotNull(
            10.takeIf { it < maxQ },
            20.takeIf { it < maxQ },
            maxQ
        ).distinct()
    }
    var selectedCount by remember(exam.id) { mutableIntStateOf(maxQ) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(bottom = 28.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(exam.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${exam.questionCount} questions · ${exam.durationMinutes ?: 30}m", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, "Close") }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Mode", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = selectedMode == "exam", onClick = { selectedMode = "exam" }, label = { Text("Timed Exam") })
                    FilterChip(selected = selectedMode == "practice", onClick = { selectedMode = "practice" }, label = { Text("Practice Mode") })
                }

                Text("Questions", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    countOptions.forEach { cnt ->
                        FilterChip(
                            selected = selectedCount == cnt,
                            onClick = { selectedCount = cnt },
                            label = { Text(if (cnt == maxQ) "All ($cnt)" else "$cnt Qs") }
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { onConfirmStart(exam.id, selectedMode, selectedCount); onDismiss() },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Start Now")
                }
            }
        }
    }
}
