package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.ExamItemDto
import shop.jokerx.qbank.data.remote.dto.LearningProgressItemDto
import shop.jokerx.qbank.ui.theme.EmeraldPass
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Full-Bleed Edge-to-Edge Learning Progress & Per-Module Exams Sheet.
 * Hardened against division-by-zero, long Arabic/English labels, and empty states.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningProgressSheet(
    isOpen: Boolean,
    items: List<LearningProgressItemDto>,
    selectedModuleExams: Pair<String, List<ExamItemDto>>?,
    onDismiss: () -> Unit,
    onOpenModuleExams: (slug: String, moduleName: String) -> Unit,
    onClearModuleExams: () -> Unit,
    onStartExam: (examId: String) -> Unit
) {
    if (!isOpen) return

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.86f)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedModuleExams?.first ?: stringResource(R.string.learning_progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (selectedModuleExams != null) {
                    TextButton(onClick = onClearModuleExams) { Text(stringResource(R.string.back_to_modules)) }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, null) }
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

            if (selectedModuleExams != null) {
                val exams = selectedModuleExams.second
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                    if (exams.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.empty_module_exams),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    items(exams, key = { it.id }) { exam ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartExam(exam.id); onDismiss() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(exam.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                Text("${exam.questionCount} Q · ${exam.passMark ?: 75}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(12.dp))
                            Button(
                                onClick = { onStartExam(exam.id); onDismiss() },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(stringResource(R.string.start_exam))
                            }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                    if (items.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.empty_learning_progress),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    items(items, key = { "${it.moduleId}_${it.chapterId}" }) { row ->
                        val ratio = if (row.materials > 0) (row.completed.toFloat() / row.materials.toFloat()).coerceIn(0f, 1f) else 0f
                        val pct = (ratio * 100).toInt()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { onOpenModuleExams(row.slug, row.moduleName) }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = row.moduleName.ifBlank { row.slug },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "$pct% (${row.completed}/${row.materials})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (pct >= 100) EmeraldPass else QbankCobalt,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (row.chapter.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = row.chapter,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = if (pct >= 100) EmeraldPass else QbankCobalt,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}
