package com.example.ui.screens.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont
import com.example.data.model.Question
import com.example.data.model.sanitizeFirestoreId
import com.example.ui.components.OptionTileState
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperButtonVariant
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperChip
import com.example.ui.components.PaperEmptyState
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperLoadingBox
import com.example.ui.components.PaperOptionTile
import com.example.ui.components.PaperTone
import com.example.ui.components.PaperTopBar

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = LocalPaperColors.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDiscardDialog by remember { mutableStateOf(false) }

    val handleBack: () -> Unit = {
        if (state.hasUnsubmittedMarks) showDiscardDialog = true else onBack()
    }

    BackHandler(onBack = handleBack)

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            onShowMessage(msg)
            viewModel.consumeSnackbar()
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.inkPrimary,
            textContentColor = colors.inkSecondary,
            shape = RoundedCornerShape(10.dp),
            title = {
                Text(
                    text = stringResource(R.string.discard_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.discard_dialog_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                PaperButton(
                    text = stringResource(R.string.action_discard),
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                    variant = PaperButtonVariant.RED,
                    compact = true,
                    modifier = Modifier.testTag("confirm_discard_button")
                )
            },
            dismissButton = {
                PaperButton(
                    text = stringResource(R.string.action_keep_solving),
                    onClick = { showDiscardDialog = false },
                    variant = PaperButtonVariant.OUTLINE,
                    compact = true
                )
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        PaperTopBar(
            title = state.title,
            showBack = true,
            onBack = handleBack,
            showProfileButton = false,
            userInitials = null,
            onProfileClick = {},
            trailingContent = {
                if (!state.isEvaluated && state.questions.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Text(
                            text = "Q.${(state.currentIndex + 1).toString().padStart(2, '0')}/${state.questions.size.toString().padStart(2, '0')}",
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = colors.inkSecondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PaperButton(
                            text = stringResource(R.string.action_submit),
                            onClick = viewModel::evaluateSet,
                            variant = PaperButtonVariant.BLUE,
                            compact = true,
                            modifier = Modifier.testTag("practice_submit_button")
                        )
                    }
                }
            }
        )

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                PaperLoadingBox("Loading question chunk…")
            }

            state.errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                PaperEmptyState(
                    icon = PaperIcons.QuizSheet,
                    title = "Could not load questions",
                    body = state.errorMessage.orEmpty(),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = viewModel::loadInitialChunk
                )
            }

            state.questions.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                PaperEmptyState(
                    icon = PaperIcons.QuizSheet,
                    title = "No questions in this set",
                    body = "Upload matching questions to Firestore for this topic or PYQ filter, then retry.",
                    actionLabel = stringResource(R.string.action_back),
                    onAction = onBack
                )
            }

            state.isEvaluated && state.evaluation != null -> {
                EvaluationSummaryView(
                    state = state,
                    onLoadNextChunk = viewModel::loadNextChunk,
                    onRetrySet = viewModel::loadInitialChunk,
                    onBack = onBack,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                val question = state.currentQuestion ?: return
                val selectedOption = state.selectedAnswers[state.currentIndex]
                val isInstantRevealed = state.mode == PracticeMode.INSTANT && selectedOption != null
                val isBookmarked = sanitizeFirestoreId(question.id) in state.bookmarkedDocIds
                val isFlagged = state.currentIndex in state.flaggedIndices
                val isLastQuestion = state.currentIndex == state.questions.lastIndex

                // Flat progress strip + mode toggle
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val progress = (state.selectedAnswers.size.toFloat() / state.questions.size.toFloat()).coerceIn(0f, 1f)
                    com.example.ui.components.PaperProgressBar(progress = progress)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.selectedAnswers.size} / ${state.questions.size} ANSWERED",
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = colors.inkSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PaperChip(
                                label = stringResource(R.string.mode_test),
                                selected = state.mode == PracticeMode.TEST,
                                onClick = { viewModel.toggleMode(PracticeMode.TEST) },
                                modifier = Modifier.testTag("mode_test_chip")
                            )
                            PaperChip(
                                label = stringResource(R.string.mode_instant),
                                selected = state.mode == PracticeMode.INSTANT,
                                onClick = { viewModel.toggleMode(PracticeMode.INSTANT) },
                                modifier = Modifier.testTag("mode_instant_chip")
                            )
                        }
                    }

                    // Horizontal question palette (1..15)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(state.questions) { idx, _ ->
                            val isCurrent = idx == state.currentIndex
                            val answered = state.selectedAnswers.containsKey(idx)
                            val flagged = idx in state.flaggedIndices
                            PaletteSquare(
                                number = idx + 1,
                                isCurrent = isCurrent,
                                isAnswered = answered,
                                isFlagged = flagged,
                                onClick = { viewModel.jumpTo(idx) }
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = colors.borderInk.copy(alpha = 0.3f))

                // Main reading area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuestionCard(question = question)

                    question.options.forEachIndexed { optIdx, optionText ->
                        val letter = ('A' + optIdx).toString()
                        val tileState = when {
                            isInstantRevealed && optIdx == question.resolvedAnswerIndex -> OptionTileState.CORRECT
                            isInstantRevealed && optIdx == selectedOption && optIdx != question.resolvedAnswerIndex -> OptionTileState.WRONG
                            !isInstantRevealed && optIdx == selectedOption -> OptionTileState.SELECTED
                            else -> OptionTileState.IDLE
                        }
                        PaperOptionTile(
                            letter = letter,
                            text = optionText,
                            state = tileState,
                            enabled = !isInstantRevealed,
                            onClick = { viewModel.selectOption(optIdx) },
                            modifier = Modifier.testTag("option_tile_$letter")
                        )
                    }

                    if (isInstantRevealed && question.explanation.isNotBlank()) {
                        PaperCard(
                            containerColor = colors.surfaceMuted,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.label_explanation),
                                fontFamily = PaperMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = colors.inkSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Bottom flat action strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    HorizontalDivider(thickness = 1.5.dp, color = colors.borderInk)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = viewModel::toggleBookmarkCurrent,
                            modifier = Modifier.testTag("bookmark_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) PaperIcons.BookmarkActive else PaperIcons.Bookmark,
                                contentDescription = "Toggle bookmark",
                                tint = if (isBookmarked) colors.splashBlue else colors.inkPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = viewModel::toggleFlagCurrent,
                            modifier = Modifier.testTag("flag_review_button")
                        ) {
                            Icon(
                                imageVector = if (isFlagged) PaperIcons.FlagActive else PaperIcons.Flag,
                                contentDescription = "Mark for review",
                                tint = if (isFlagged) colors.splashRed else colors.inkPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        PaperButton(
                            text = stringResource(R.string.action_prev),
                            onClick = viewModel::goPrev,
                            variant = PaperButtonVariant.OUTLINE,
                            enabled = state.currentIndex > 0,
                            compact = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("practice_prev_button")
                        )
                        if (isLastQuestion) {
                            PaperButton(
                                text = stringResource(R.string.action_evaluate_set),
                                onClick = viewModel::evaluateSet,
                                variant = PaperButtonVariant.BLUE,
                                compact = true,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("practice_evaluate_button")
                            )
                        } else {
                            PaperButton(
                                text = stringResource(R.string.action_next),
                                onClick = viewModel::goNext,
                                variant = PaperButtonVariant.PRIMARY,
                                compact = true,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("practice_next_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteSquare(
    number: Int,
    isCurrent: Boolean,
    isAnswered: Boolean,
    isFlagged: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalPaperColors.current
    val bg = when {
        isAnswered -> colors.splashBlueTint
        else -> colors.surface
    }
    val border = when {
        isCurrent -> colors.inkPrimary
        isAnswered -> colors.splashBlue
        else -> colors.borderInk.copy(alpha = 0.6f)
    }
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(
                indication = ripple(bounded = false, radius = 22.dp),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(shape)
                .background(bg)
                .border(BorderStroke(if (isCurrent) 2.2.dp else 1.2.dp, border), shape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                fontFamily = PaperMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (isAnswered) colors.splashBlue else colors.inkPrimary
            )
            if (isFlagged) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.splashRed)
                )
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: Question,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    val lines = remember(question.question) {
        question.question.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
    }
    val statementRegex = remember { Regex("^\\d+\\..*") }

    PaperCard(
        containerColor = colors.surface,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!question.paper.isNullOrBlank()) {
                PaperBadge(question.paper, tone = PaperTone.MONO)
            }
            if (question.questionFormat.isNotBlank()) {
                PaperBadge(question.questionFormat.replace('-', ' '), tone = PaperTone.MONO)
            }
            if (question.isPyq) {
                val pyqLabel = if (question.examYear != null) "PYQ ${question.examYear}" else "PYQ"
                PaperBadge(pyqLabel, tone = PaperTone.RED)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            lines.forEach { line ->
                val isStatement = statementRegex.matches(line)
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(start = if (isStatement) 8.dp else 0.dp)
                )
            }
        }
        if (question.hasImage && !question.imageUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.5.dp, colors.borderInk), RoundedCornerShape(8.dp))
            ) {
                AsyncImage(
                    model = question.imageUrl,
                    contentDescription = "Question diagram",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
