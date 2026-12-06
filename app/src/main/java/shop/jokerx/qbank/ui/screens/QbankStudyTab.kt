package shop.jokerx.qbank.ui.screens

import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Star

import shop.jokerx.qbank.ui.components.ExamStartOptionsSheet
import shop.jokerx.qbank.ui.components.FbCircleIconButton
import shop.jokerx.qbank.ui.components.FbPillTab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.app.Activity
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.*
import shop.jokerx.qbank.core.review.SmartReviewHelper
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import shop.jokerx.qbank.core.media.ScoreCardGenerator
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import shop.jokerx.qbank.R
import shop.jokerx.qbank.data.remote.dto.AttemptDto
import shop.jokerx.qbank.ui.theme.*
import shop.jokerx.qbank.ui.viewmodel.MainViewModel
import java.time.Instant

@Composable
fun QbankStudyTab(
    viewModel: MainViewModel,
    isSignedIn: Boolean,
    onSignInClick: () -> Unit,
    onOpenProgress: () -> Unit = {},
    onOpenModules: () -> Unit = {}
) {
    val state by viewModel.studyState.collectAsStateWithLifecycle()
    val resultsHistory by viewModel.resultsHistory.collectAsStateWithLifecycle()
    val inProgressAttempts by viewModel.inProgressAttempts.collectAsStateWithLifecycle()
    LaunchedEffect(isSignedIn) { if (isSignedIn) viewModel.loadInProgressAttempts() }
    var subTab by remember { mutableIntStateOf(0) }
    var pendingStartExam by remember { mutableStateOf<shop.jokerx.qbank.data.remote.dto.ExamItemDto?>(null) }

    LaunchedEffect(isSignedIn) {
        if (isSignedIn) viewModel.loadStudyHub()
    }

    if (!isSignedIn) {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(64.dp).clip(CircleShape).background(QbankCobaltSoft), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, null, tint = QbankCobalt, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.nav_qbank), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.guest_notice), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(22.dp))
            Button(onClick = onSignInClick, shape = RoundedCornerShape(999.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text(stringResource(R.string.sign_in))
            }
        }
        return
    }

    state.activeAttempt?.let { attempt ->
        NativeExamRunner(
            attempt = attempt,
            selectedAnswers = state.selectedAnswers,
            onSelect = viewModel::selectAnswer,
            onSendFeedback = viewModel::submitQuestionFeedback,
            onSubmit = viewModel::submitActiveExam,
            onClose = viewModel::closeExamRunner
        )
        return
    }

    ExamStartOptionsSheet(
        exam = pendingStartExam,
        onDismiss = { pendingStartExam = null },
        onConfirmStart = { id, mode, count -> viewModel.startExam(id, mode, count) }
    )
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.nav_qbank), style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FbCircleIconButton(icon = Icons.AutoMirrored.Filled.List, contentDescription = "Modules", onClick = onOpenModules)
                    if (isSignedIn) {
                        FbCircleIconButton(icon = Icons.Filled.Star, contentDescription = "Progress", onClick = onOpenProgress)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FbPillTab(label = stringResource(R.string.tab_exams), selected = subTab == 0, onClick = { subTab = 0 })
                FbPillTab(label = stringResource(R.string.tab_mistakes), selected = subTab == 1, onClick = { subTab = 1 })
                FbPillTab(label = stringResource(R.string.tab_dashboard), selected = subTab == 2, onClick = { subTab = 2 })
            }
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return
        }

        when (subTab) {
            0 -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                state.dashboard?.let { dash ->
                    item(key = "metrics_strip") {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            InlineMetric("Avg Score", "${dash.averageScore.toInt()}%")
                            InlineMetric("Pass Rate", "${dash.passRate.toInt()}%")
                            InlineMetric("Completed", dash.completedAttempts.toString())
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }

                // Real Cohort / Group Exams (when assigned)
                if (state.groupExams.isNotEmpty()) {
                    item(key = "group_hdr") {
                        Text(
                            text = "Assigned Group Exams",
                            style = MaterialTheme.typography.titleMedium,
                            color = QbankCobalt,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 6.dp)
                        )
                    }
                    items(state.groupExams, key = { "grp_${it.id}" }) { ge ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.startExam(ge.examId.ifBlank { ge.id }) }.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(ge.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text("${ge.cohortName ?: "Cohort"} · ${ge.questionCount} questions", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(stringResource(R.string.start_exam), style = MaterialTheme.typography.labelLarge, color = QbankCobalt)
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = QbankCobalt)
                        }
                        HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }

                val modules = state.directory?.modules.orEmpty()
                modules.forEach { dirMod ->
                    item(key = "hdr_${dirMod.module.id}_${dirMod.module.name}") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 20.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(dirMod.module.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            if (!dirMod.locked && dirMod.module.slug.isNotBlank()) {
                                TextButton(onClick = { viewModel.openModuleMaterials(dirMod.module.slug, dirMod.module.name) }) {
                                    Text("Materials", style = MaterialTheme.typography.labelLarge)
                                }
                            } else if (dirMod.locked) {
                                Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    items(dirMod.exams, key = { "ex_${it.id}" }) { exam ->
                        val enabled = !exam.locked && !dirMod.locked
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = enabled) { pendingStartExam = exam }.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(exam.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(
                                    text = "${exam.questionCount} questions" + (exam.durationMinutes?.let { " · ${it}m" } ?: ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (enabled) {
                                Text(stringResource(R.string.start_exam), style = MaterialTheme.typography.labelLarge, color = QbankCobalt)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = QbankCobalt)
                            } else {
                                Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            1 -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                if (state.mistakes.isEmpty()) {
                    item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { Text("All caught up — zero unresolved mistakes.", color = MaterialTheme.colorScheme.onSurfaceVariant) } }
                }
                items(state.mistakes, key = { it.id }) { m ->
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
                        m.moduleName?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = QbankCobalt); Spacer(Modifier.height(4.dp)) }
                        Text(m.prompt, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        m.explanation?.let { Spacer(Modifier.height(6.dp)); Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = { viewModel.resolveMistake(m.id) }, contentPadding = PaddingValues(0.dp)) {
                            Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.mark_understood))
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                }
            }

            2 -> LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
                val dash = state.dashboard
                if (dash != null) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            InlineMetric("Avg Score", "${dash.averageScore.toInt()}%")
                            InlineMetric("Pass Rate", "${dash.passRate.toInt()}%")
                            InlineMetric("Passed", "${dash.passedAttempts}/${dash.completedAttempts}")
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                    if (inProgressAttempts.isNotEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.resume_attempts_title),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                        items(inProgressAttempts.take(3), key = { "inp_${it.id}" }) { att ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f))
                                    .clickable { viewModel.resumeAttempt(att.id) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(att.examName.ifBlank { "Active Exam" }, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text("${att.questionCount} Q · ${att.mode}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { viewModel.resumeAttempt(att.id) }) { Text(stringResource(R.string.resume_now)) }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                        }
                        item { HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background) }
                    }
                    if (resultsHistory.isNotEmpty()) {
                        item(key = "results_hdr") {
                            Text("Completed Exam Results", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 6.dp))
                        }
                        items(resultsHistory, key = { "res_${it.id}" }) { r ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { viewModel.openPastResultReview(r.id) }.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(r.examName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(r.submittedAt.take(10), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "${r.score.toInt()}% · ${if (r.passed) "Passed" else "Review"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (r.passed) EmeraldPass else QbankCobalt
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                    items(dash.modules, key = { it.name }) { mod ->
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(mod.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.width(12.dp))
                                Text("${mod.averageScore.toInt()}%", style = MaterialTheme.typography.labelLarge, color = QbankCobalt)
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { (mod.averageScore / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)))
                        }
                        HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StudyFocusTimerBar() {
    var running by remember { mutableStateOf(false) }
    var focusSecondsLeft by remember { mutableStateOf(25 * 60) }
    LaunchedEffect(running) {
        while (running && focusSecondsLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            focusSecondsLeft -= 1
        }
        if (focusSecondsLeft == 0) running = false
    }
    val mins = focusSecondsLeft / 60
    val secs = focusSecondsLeft % 60
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${stringResource(R.string.focus_timer_label)} %02d:%02d".format(mins, secs),
            style = MaterialTheme.typography.labelLarge,
            color = QbankCobalt
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { running = !running }) { Text(if (running) "Pause" else "Focus") }
            TextButton(onClick = { running = false; focusSecondsLeft = 25 * 60 }) { Text("Reset") }
        }
    }
}

@Composable
private fun NativeExamRunner(
    attempt: AttemptDto,
    selectedAnswers: Map<Int, Int>,
    onSelect: (Int, Int) -> Unit,
    onSendFeedback: (Int, String) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    var currentIdx by remember(attempt.id) { mutableIntStateOf(0) }
    var flaggedPositions by remember(attempt.id) { mutableStateOf(setOf<Int>()) }
    var navFilter by remember(attempt.id) { mutableIntStateOf(0) } // 0 = All, 1 = Unanswered, 2 = Flagged
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current
    val letters = listOf("A", "B", "C", "D", "E", "F")

    // Real Server-Synced Countdown Timer (from expires_at ISO timestamp)
    var remainingSec by remember(attempt.id, attempt.expiresAt) {
        val exp = runCatching { attempt.expiresAt?.let { Instant.parse(it).epochSecond } }.getOrNull()
        val now = Instant.now().epochSecond
        mutableLongStateOf(if (exp != null && exp > now) exp - now else -1L)
    }
    LaunchedEffect(attempt.id, remainingSec > 0) {
        while (remainingSec > 0 && attempt.status != "submitted") {
            delay(1000L)
            remainingSec = (remainingSec - 1L).coerceAtLeast(0L)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .onPreviewKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
                val activeQuestion = attempt.questions.getOrNull(currentIdx) ?: return@onPreviewKeyEvent false
                when (ev.key) {
                    Key.One -> { if (activeQuestion.options.isNotEmpty()) onSelect(activeQuestion.position, 0); true }
                    Key.Two -> { if (activeQuestion.options.size > 1) onSelect(activeQuestion.position, 1); true }
                    Key.Three -> { if (activeQuestion.options.size > 2) onSelect(activeQuestion.position, 2); true }
                    Key.Four -> { if (activeQuestion.options.size > 3) onSelect(activeQuestion.position, 3); true }
                    Key.DirectionRight -> { if (currentIdx < attempt.questions.lastIndex) currentIdx++; true }
                    Key.DirectionLeft -> { if (currentIdx > 0) currentIdx--; true }
                    Key.F -> {
                        flaggedPositions = if (flaggedPositions.contains(activeQuestion.position)) flaggedPositions - activeQuestion.position else flaggedPositions + activeQuestion.position
                        true
                    }
                    else -> false
                }
            }
    ) {
        StudyFocusTimerBar()
        val filteredIndices = remember(attempt.questions, selectedAnswers, flaggedPositions, navFilter) {
            attempt.questions.indices.filter { idx ->
                val pos = attempt.questions[idx].position
                when (navFilter) {
                    1 -> !selectedAnswers.containsKey(pos)
                    2 -> flaggedPositions.contains(pos)
                    else -> true
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = navFilter == 0, onClick = { navFilter = 0 }, label = { Text("All (${attempt.questions.size})") })
            FilterChip(selected = navFilter == 1, onClick = { navFilter = 1 }, label = { Text("Unanswered") })
            FilterChip(selected = navFilter == 2, onClick = { navFilter = 2 }, label = { Text("Flagged (${flaggedPositions.size})") })
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filteredIndices.size) { i ->
                val qIdx = filteredIndices[i]
                val pos = attempt.questions[qIdx].position
                val isCurrent = qIdx == currentIdx
                val isFlagged = flaggedPositions.contains(pos)
                val isAnswered = selectedAnswers.containsKey(pos)
                AssistChip(
                    onClick = { currentIdx = qIdx },
                    label = {
                        Text(
                            text = if (isFlagged) "${pos}*" else "$pos",
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.onPrimary
                                isAnswered -> QbankCobalt
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (isCurrent) QbankCobalt else MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(attempt.examName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Question ${currentIdx + 1}/${attempt.questions.size} · ${selectedAnswers.size} answered", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (remainingSec >= 0L && attempt.status != "submitted") {
                val mins = remainingSec / 60
                val secs = remainingSec % 60
                val urgent = remainingSec <= 120
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (urgent) CrimsonAlert else QbankCobalt,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) { Icon(Icons.Filled.Close, null) }
        }

        if (attempt.status == "submitted" || attempt.score != null) {
            Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.CheckCircle, null, tint = if (attempt.passed == true) EmeraldPass else QbankCobalt, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(14.dp))
                Text("${attempt.score?.toInt() ?: 0}%", style = MaterialTheme.typography.headlineSmall)
                Text(if (attempt.passed == true) "Passed" else "Completed", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
                val ctx = LocalContext.current
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { SmartReviewHelper.maybePromptAfterHighScore(ctx as? Activity, attempt.passed == true, attempt.score ?: 0.0)
                            ScoreCardGenerator.shareScoreCard(ctx, attempt.examName, attempt.score?.toInt() ?: 0, attempt.passed == true) },
                        shape = RoundedCornerShape(999.dp)
                    ) { Text("Share Score Card") }
                    Button(onClick = onClose, shape = RoundedCornerShape(999.dp)) { Text("Back to Exams") }
                }
            }
            return
        }

        LinearProgressIndicator(progress = { ((currentIdx + 1).toFloat() / attempt.questions.size.coerceAtLeast(1)) }, modifier = Modifier.fillMaxWidth().height(3.dp))

        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(attempt.questions.indices.toList()) { idx ->
                val qPos = attempt.questions[idx].position
                val isCurrent = idx == currentIdx
                val isAnswered = selectedAnswers.containsKey(qPos)
                val isFlagged = flaggedPositions.contains(qPos)
                val bg = when {
                    isCurrent -> QbankCobalt
                    isFlagged -> UnlimitedAmberBg
                    isAnswered -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val fg = when {
                    isCurrent -> Color.White
                    isFlagged -> UnlimitedAmber
                    isAnswered -> QbankCobalt
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(Modifier.size(34.dp).clip(CircleShape).background(bg).clickable { currentIdx = idx }, contentAlignment = Alignment.Center) {
                    Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)

        val q = attempt.questions.getOrNull(currentIdx) ?: return
        val isFlagged = flaggedPositions.contains(q.position)

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(q.prompt, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.5.sp, lineHeight = 26.sp))
                Spacer(Modifier.height(6.dp))
            }
            items(q.options.indices.toList()) { optIdx ->
                val chosen = selectedAnswers[q.position] == optIdx
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(if (chosen) 1.75.dp else 1.dp, if (chosen) QbankCobalt else MaterialTheme.colorScheme.outline),
                    color = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(q.position, optIdx)
                    }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(if (chosen) QbankCobalt else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Text(letters.getOrElse(optIdx) { "${optIdx + 1}" }, style = MaterialTheme.typography.labelMedium, color = if (chosen) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(q.options[optIdx], style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { if (currentIdx > 0) currentIdx-- }, enabled = currentIdx > 0, shape = RoundedCornerShape(999.dp), modifier = Modifier.heightIn(min = 48.dp)) { Text("Prev") }
            Row {
                IconButton(onClick = { flaggedPositions = if (isFlagged) flaggedPositions - q.position else flaggedPositions + q.position }, modifier = Modifier.size(48.dp)) {
                    Icon(if (isFlagged) Icons.Filled.Star else Icons.Outlined.Star, "Flag", tint = if (isFlagged) UnlimitedAmber else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { showFeedbackDialog = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Info, "Report question", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (currentIdx < attempt.questions.lastIndex) {
                Button(onClick = { currentIdx++ }, shape = RoundedCornerShape(999.dp), modifier = Modifier.heightIn(min = 48.dp)) { Text("Next") }
            } else {
                Button(onClick = { showSubmitConfirm = true }, shape = RoundedCornerShape(999.dp), modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.submit_exam)) }
            }
        }
    }

    if (showSubmitConfirm) {
        val unanswered = (attempt.questions.size - selectedAnswers.size).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text(stringResource(R.string.submit_exam)) },
            text = { Text(if (unanswered == 0) "All ${attempt.questions.size} questions answered. Submit?" else "$unanswered unanswered question(s). Submit anyway?") },
            confirmButton = { Button(onClick = { showSubmitConfirm = false; onSubmit() }) { Text(stringResource(R.string.submit_exam)) } },
            dismissButton = { TextButton(onClick = { showSubmitConfirm = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("Report Question Issue") },
            text = { OutlinedTextField(feedbackText, { feedbackText = it }, label = { Text("Describe the technical issue…") }, minLines = 3, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                Button(
                    onClick = { attempt.questions.getOrNull(currentIdx)?.let { onSendFeedback(it.position, feedbackText) }; feedbackText = ""; showFeedbackDialog = false },
                    enabled = feedbackText.isNotBlank()
                ) { Text("Send") }
            },
            dismissButton = { TextButton(onClick = { showFeedbackDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
