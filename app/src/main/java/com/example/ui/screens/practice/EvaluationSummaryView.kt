package com.example.ui.screens.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont
import com.example.data.model.Question
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperButtonVariant
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperChip
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperTone
import java.util.Locale

private enum class ReviewFilter(val label: String) {
    ALL("All"),
    WRONG("Wrong"),
    SKIPPED("Skipped"),
    CORRECT("Correct")
}

@Composable
fun EvaluationSummaryView(
    state: PracticeUiState,
    onLoadNextChunk: () -> Unit,
    onRetrySet: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    val eval = state.evaluation ?: return
    var activeFilter by remember { mutableStateOf(ReviewFilter.ALL) }

    val (stampText, stampTone) = when {
        eval.accuracyPercent >= 75 -> "SOLID!" to PaperTone.GREEN
        eval.accuracyPercent >= 45 -> "KEEP GOING" to PaperTone.BLUE
        else -> "REVIEW TIME" to PaperTone.RED
    }

    val indexedQuestions = remember(state.questions, state.selectedAnswers, activeFilter) {
        state.questions.mapIndexed { idx, q ->
            val chosen = state.selectedAnswers[idx]
            val right = q.resolvedAnswerIndex
            val bucket = when {
                chosen == null -> ReviewFilter.SKIPPED
                chosen == right -> ReviewFilter.CORRECT
                else -> ReviewFilter.WRONG
            }
            Triple(idx, q, bucket)
        }.filter { activeFilter == ReviewFilter.ALL || it.third == activeFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "scorecard") {
                PaperCard(
                    containerColor = colors.surface,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (eval.negativeMarking) "UPSC SCORE (+2 / -0.66)" else "RAW SCORE (+1 / 0)",
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = colors.inkSecondary
                        )
                        PaperBadge(stampText, tone = stampTone)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val scoreFormatted = if (eval.negativeMarking) {
                        String.format(Locale.US, "%.2f / %.2f", eval.score, eval.maxScore)
                    } else {
                        "${eval.correctCount} / ${eval.totalQuestions}"
                    }
                    Text(
                        text = scoreFormatted,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${eval.accuracyPercent}% accuracy across ${eval.totalQuestions} questions",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaperBadge("${eval.correctCount} CORRECT", tone = PaperTone.GREEN)
                        PaperBadge("${eval.wrongCount} WRONG", tone = PaperTone.RED)
                        PaperBadge("${eval.skippedCount} SKIPPED", tone = PaperTone.MONO)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    if (state.hasMore) {
                        PaperButton(
                            text = "Load Next ${state.chunkSize} Questions",
                            onClick = onLoadNextChunk,
                            variant = PaperButtonVariant.PRIMARY,
                            trailingIcon = PaperIcons.ArrowForward,
                            loading = state.isLoadingNextChunk,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("load_next_chunk_button")
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PaperButton(
                                text = "Practice Again",
                                onClick = onRetrySet,
                                variant = PaperButtonVariant.OUTLINE,
                                leadingIcon = PaperIcons.Replay,
                                compact = true,
                                modifier = Modifier.weight(1f)
                            )
                            PaperButton(
                                text = "Done",
                                onClick = onBack,
                                variant = PaperButtonVariant.PRIMARY,
                                compact = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item(key = "review_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(ReviewFilter.entries) { _, filter ->
                        val tone = when (filter) {
                            ReviewFilter.CORRECT -> PaperTone.GREEN
                            ReviewFilter.WRONG -> PaperTone.RED
                            ReviewFilter.SKIPPED -> PaperTone.MONO
                            ReviewFilter.ALL -> PaperTone.BLUE
                        }
                        PaperChip(
                            label = filter.label.uppercase(),
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            tone = tone,
                            modifier = Modifier.testTag("review_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            itemsIndexed(
                items = indexedQuestions,
                key = { _, triple -> "rev_${triple.first}_${triple.second.id}" }
            ) { _, (origIdx, question, bucket) ->
                ReviewQuestionCard(
                    questionNumber = origIdx + 1,
                    question = question,
                    chosenIndex = state.selectedAnswers[origIdx],
                    bucket = bucket
                )
            }
        }
    }
}

@Composable
private fun ReviewQuestionCard(
    questionNumber: Int,
    question: Question,
    chosenIndex: Int?,
    bucket: ReviewFilter
) {
    val colors = LocalPaperColors.current
    var expanded by remember { mutableStateOf(bucket != ReviewFilter.CORRECT) }
    val statusTone = when (bucket) {
        ReviewFilter.CORRECT -> PaperTone.GREEN
        ReviewFilter.WRONG -> PaperTone.RED
        else -> PaperTone.MONO
    }
    val statusText = when (bucket) {
        ReviewFilter.CORRECT -> "CORRECT"
        ReviewFilter.WRONG -> "WRONG"
        else -> "SKIPPED"
    }
    val correctIndex = question.resolvedAnswerIndex

    PaperCard(
        containerColor = colors.surface,
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Q.${questionNumber.toString().padStart(2, '0')}",
                fontFamily = PaperMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = colors.inkPrimary
            )
            PaperBadge(statusText, tone = statusTone)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = question.question,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkPrimary,
            maxLines = if (expanded) Int.MAX_VALUE else 3
        )
        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.borderInk.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(10.dp))

            if (chosenIndex != null && chosenIndex in question.options.indices) {
                val chosenLetter = ('A' + chosenIndex)
                val isRight = chosenIndex == correctIndex
                AnswerRow(
                    label = "YOURS [$chosenLetter]",
                    text = question.options[chosenIndex],
                    isCorrect = isRight,
                    isWrong = !isRight
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            if (correctIndex in question.options.indices) {
                val rightLetter = ('A' + correctIndex)
                AnswerRow(
                    label = "ANSWER [$rightLetter]",
                    text = question.options[correctIndex],
                    isCorrect = true,
                    isWrong = false
                )
            }
            if (question.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceMuted)
                        .border(BorderStroke(1.dp, colors.borderInk), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_explanation),
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = colors.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerRow(
    label: String,
    text: String,
    isCorrect: Boolean,
    isWrong: Boolean
) {
    val colors = LocalPaperColors.current
    val (bg, border, fg) = when {
        isCorrect -> Triple(colors.splashGreenTint, colors.splashGreen, colors.splashGreen)
        isWrong -> Triple(colors.splashRedTint, colors.splashRed, colors.splashRed)
        else -> Triple(colors.surfaceMuted, colors.borderInk, colors.inkPrimary)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(BorderStroke(1.dp, border), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = label,
            fontFamily = PaperMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = fg
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkPrimary
        )
    }
}
