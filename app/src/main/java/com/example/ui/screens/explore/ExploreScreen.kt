package com.example.ui.screens.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont
import com.example.data.model.SubjectTaxonomy
import com.example.data.model.UiState
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperChip
import com.example.ui.components.PaperEmptyState
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperLoadingBox
import com.example.ui.components.PaperSearchField
import com.example.ui.components.PaperTone

@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onSubjectClick: (SubjectTaxonomy) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedSection by viewModel.selectedSection.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val sections = remember(state) {
        val loaded = (state as? UiState.Success)?.data?.stats?.sections.orEmpty()
        listOf("ALL") + loaded.map { it.uppercase() }.distinct()
    }

    val filteredSubjects by remember(state, selectedSection, searchQuery) {
        derivedStateOf {
            val all = (state as? UiState.Success)?.data?.subjects.orEmpty()
            val q = searchQuery.trim().lowercase()
            all.filter { subject ->
                val sectionOk = selectedSection == "ALL" ||
                    subject.sections.any { it.equals(selectedSection, ignoreCase = true) }
                val queryOk = q.isEmpty() ||
                    subject.subjectName.lowercase().contains(q) ||
                    subject.topics.any { it.topicName.lowercase().contains(q) }
                sectionOk && queryOk
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        PaperSearchField(
            query = searchQuery,
            onQueryChange = viewModel::updateSearchQuery,
            placeholder = stringResource(R.string.search_subjects_hint),
            modifier = Modifier.testTag("explore_search_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(sections, key = { it }) { section ->
                PaperChip(
                    label = section,
                    selected = selectedSection == section,
                    onClick = { viewModel.selectSection(section) },
                    modifier = Modifier.testTag("section_chip_${section.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (val ui = state) {
            is UiState.Loading -> PaperLoadingBox("Loading subjects…")
            is UiState.Error -> PaperEmptyState(
                icon = PaperIcons.CloudNotice,
                title = "Could not load subjects",
                body = ui.message,
                actionLabel = stringResource(R.string.action_retry),
                onAction = { viewModel.loadCatalog(forceRefresh = true) },
                modifier = Modifier.padding(top = 12.dp)
            )
            is UiState.Success -> {
                if (ui.data.subjects.isEmpty()) {
                    PaperEmptyState(
                        icon = PaperIcons.Booklet,
                        title = stringResource(R.string.empty_catalog_title),
                        body = stringResource(R.string.empty_catalog_body),
                        actionLabel = stringResource(R.string.action_refresh),
                        onAction = { viewModel.loadCatalog(forceRefresh = true) },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else if (filteredSubjects.isEmpty()) {
                    PaperEmptyState(
                        icon = PaperIcons.SearchNone,
                        title = "No matching subjects",
                        body = "Try clearing the search query or switching the exam section filter.",
                        actionLabel = "Clear Filters",
                        onAction = {
                            viewModel.updateSearchQuery("")
                            viewModel.selectSection("ALL")
                        },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                    ) {
                        item(key = "catalog_stats_bar") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${filteredSubjects.size} SUBJECTS",
                                    fontFamily = PaperMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = colors.inkSecondary
                                )
                                if (ui.data.stats.totalQuestions > 0) {
                                    PaperBadge(
                                        text = "${ui.data.stats.totalQuestions} Qs",
                                        tone = PaperTone.MONO
                                    )
                                }
                            }
                        }

                        items(filteredSubjects, key = { it.subjectSlug }) { subject ->
                            SubjectCard(
                                subject = subject,
                                onClick = { onSubjectClick(subject) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectTaxonomy,
    onClick: () -> Unit
) {
    val colors = LocalPaperColors.current
    val topicCount = if (subject.topicCount > 0) subject.topicCount else subject.topics.size
    PaperCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.subjectSlug}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.subjectName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$topicCount TOPICS • ${subject.totalQuestions} Qs",
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.inkSecondary
                    )
                    if (subject.pyqCount > 0) {
                        PaperBadge(text = "PYQ ${subject.pyqCount}", tone = PaperTone.RED)
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = PaperIcons.ChevronRight,
                contentDescription = "Open topics",
                tint = colors.inkPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun TopicListScreen(
    subject: SubjectTaxonomy,
    chunkSize: Int,
    onChunkSizeChange: (Int) -> Unit,
    onTopicClick: (topicSlug: String, topicName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        PaperCard(
            containerColor = colors.surfaceMuted,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${subject.topics.size} TOPICS • ${subject.totalQuestions} Qs",
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Questions per practice set",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaperChip(
                        label = "10 Qs",
                        selected = chunkSize == 10,
                        onClick = { onChunkSizeChange(10) },
                        modifier = Modifier.testTag("topic_chunk_10")
                    )
                    PaperChip(
                        label = "15 Qs",
                        selected = chunkSize == 15,
                        onClick = { onChunkSizeChange(15) },
                        modifier = Modifier.testTag("topic_chunk_15")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(subject.topics, key = { it.topicSlug }) { topic ->
                PaperCard(
                    onClick = { onTopicClick(topic.topicSlug, topic.topicName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_card_${topic.topicSlug}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.topicName,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${topic.questionCount} Qs",
                                    fontFamily = PaperMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = colors.inkSecondary
                                )
                                if (topic.pyqCount > 0) {
                                    PaperBadge(text = "PYQ ${topic.pyqCount}", tone = PaperTone.RED)
                                }
                            }
                        }
                        Icon(
                            imageVector = PaperIcons.ChevronRight,
                            contentDescription = "Start topic",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
