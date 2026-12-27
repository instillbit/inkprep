package com.example.ui.screens.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont
import com.example.data.model.Question
import com.example.data.model.SavedEntry
import com.example.data.model.UiState
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperButtonVariant
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperChip
import com.example.ui.components.PaperEmptyState
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperLoadingBox
import com.example.ui.components.PaperTone

@Composable
fun SavedScreen(
    viewModel: SavedViewModel,
    onPracticeMistakes: (List<Question>) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    val state by viewModel.entriesState.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        val allEntries = (state as? UiState.Success)?.data.orEmpty()
        val bookmarkCount = allEntries.count { it.type == SavedEntry.TYPE_BOOKMARK }
        val mistakeCount = allEntries.count { it.type == SavedEntry.TYPE_MISTAKE }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaperChip(
                label = "BOOKMARKS ($bookmarkCount)",
                selected = selectedType == SavedEntry.TYPE_BOOKMARK,
                onClick = { viewModel.selectType(SavedEntry.TYPE_BOOKMARK) },
                tone = PaperTone.BLUE,
                modifier = Modifier.testTag("saved_tab_bookmarks")
            )
            PaperChip(
                label = "MISTAKES ($mistakeCount)",
                selected = selectedType == SavedEntry.TYPE_MISTAKE,
                onClick = { viewModel.selectType(SavedEntry.TYPE_MISTAKE) },
                tone = PaperTone.RED,
                modifier = Modifier.testTag("saved_tab_mistakes")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (val ui = state) {
            is UiState.Loading -> PaperLoadingBox("Loading saved bank…")
            is UiState.Error -> PaperEmptyState(
                icon = PaperIcons.AlertNote,
                title = "Could not load saved items",
                body = ui.message
            )
            is UiState.Success -> {
                val filtered = ui.data.filter { it.type == selectedType }
                if (filtered.isEmpty()) {
                    val isBookmarks = selectedType == SavedEntry.TYPE_BOOKMARK
                    PaperEmptyState(
                        icon = if (isBookmarks) PaperIcons.Bookmark else PaperIcons.AlertNote,
                        title = stringResource(
                            if (isBookmarks) R.string.empty_bookmarks_title else R.string.empty_mistakes_title
                        ),
                        body = stringResource(
                            if (isBookmarks) R.string.empty_bookmarks_body else R.string.empty_mistakes_body
                        ),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    if (selectedType == SavedEntry.TYPE_MISTAKE) {
                        PaperButton(
                            text = "${stringResource(R.string.action_practice_mistakes)} (${filtered.size.coerceAtMost(15)})",
                            onClick = { onPracticeMistakes(filtered.take(15).map { it.toQuestion() }) },
                            variant = PaperButtonVariant.RED,
                            leadingIcon = PaperIcons.Play,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("practice_mistakes_button")
                        )
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filtered, key = { it.id.ifBlank { it.questionId } }) { entry ->
                            SavedEntryCard(
                                entry = entry,
                                onDelete = { viewModel.deleteEntry(entry, onShowMessage) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedEntryCard(
    entry: SavedEntry,
    onDelete: () -> Unit
) {
    val colors = LocalPaperColors.current
    var expanded by remember { mutableStateOf(false) }

    PaperCard(
        containerColor = colors.surface,
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                PaperBadge(entry.subjectName.ifBlank { "General" }, tone = PaperTone.MONO)
                if (entry.pyq) {
                    val label = if (entry.examYear != null) "PYQ ${entry.examYear}" else "PYQ"
                    PaperBadge(label, tone = PaperTone.RED)
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_saved_button")
            ) {
                Icon(
                    imageVector = PaperIcons.Trash,
                    contentDescription = stringResource(R.string.action_remove),
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Text(
            text = entry.question,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkPrimary,
            maxLines = if (expanded) Int.MAX_VALUE else 3
        )

        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.borderInk.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(10.dp))
            val rightIndex = entry.answerIndex
            if (rightIndex in entry.options.indices) {
                val letter = ('A' + rightIndex)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.splashGreenTint)
                        .border(BorderStroke(1.dp, colors.splashGreen), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "ANSWER [$letter]",
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = colors.splashGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = entry.options[rightIndex],
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }
            if (entry.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceMuted)
                        .border(BorderStroke(1.dp, colors.borderInk), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_explanation),
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = colors.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = entry.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }
        }
    }
}
