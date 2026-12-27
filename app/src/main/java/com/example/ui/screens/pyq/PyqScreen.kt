package com.example.ui.screens.pyq

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.AppStats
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
import com.example.ui.screens.explore.ExploreViewModel

@Composable
fun PyqScreen(
    exploreViewModel: ExploreViewModel,
    chunkSize: Int,
    onStartPyq: (section: String, examYear: Int?, title: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    val state by exploreViewModel.state.collectAsStateWithLifecycle()

    val stats: AppStats? = (state as? UiState.Success)?.data?.stats
    val sections = remember(stats) {
        stats?.sections?.takeIf { it.isNotEmpty() } ?: listOf("upsc")
    }
    val years = remember(stats) {
        stats?.examYears.orEmpty().sortedDescending()
    }

    var selectedSection by remember(sections) { mutableStateOf(sections.first()) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (state) {
            is UiState.Loading -> PaperLoadingBox("Loading PYQ filters…")
            is UiState.Error -> PaperEmptyState(
                icon = PaperIcons.PyqArchive,
                title = stringResource(R.string.empty_pyq_title),
                body = (state as UiState.Error).message,
                actionLabel = stringResource(R.string.action_retry),
                onAction = { exploreViewModel.loadCatalog(forceRefresh = true) }
            )
            is UiState.Success -> {
                PaperCard(containerColor = colors.surface) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaperBadge("PYQ ARCHIVE", tone = PaperTone.RED)
                        PaperBadge("$chunkSize Qs / SET", tone = PaperTone.MONO)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Previous Year Questions",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Filter official exam questions by section and year, then solve them in paginated chunks with instant local scoring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }

                PaperCard(containerColor = colors.surface) {
                    Text(
                        text = "EXAM SECTION",
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sections, key = { it }) { section ->
                            PaperChip(
                                label = section.uppercase(),
                                selected = selectedSection.equals(section, ignoreCase = true),
                                onClick = { selectedSection = section },
                                modifier = Modifier.testTag("pyq_section_${section.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "EXAM YEAR",
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        item(key = "all_years") {
                            PaperChip(
                                label = "ALL YEARS",
                                selected = selectedYear == null,
                                onClick = { selectedYear = null },
                                tone = PaperTone.RED,
                                modifier = Modifier.testTag("pyq_year_all")
                            )
                        }
                        items(years, key = { it }) { year ->
                            PaperChip(
                                label = year.toString(),
                                selected = selectedYear == year,
                                onClick = { selectedYear = year },
                                tone = PaperTone.RED,
                                modifier = Modifier.testTag("pyq_year_$year")
                            )
                        }
                    }

                    if (years.isEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Year chips will appear once examYears are populated in metadata/app_stats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }

                val setTitle = buildString {
                    append(selectedSection.uppercase())
                    append(" PYQ")
                    if (selectedYear != null) append(" $selectedYear")
                }

                PaperButton(
                    text = "Start PYQ Set ($chunkSize Qs)",
                    onClick = { onStartPyq(selectedSection, selectedYear, setTitle) },
                    variant = PaperButtonVariant.BLUE,
                    leadingIcon = PaperIcons.Play,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_pyq_button")
                )

                if (stats != null && stats.papers.isNotEmpty()) {
                    PaperCard(containerColor = colors.surfaceMuted) {
                        Text(
                            text = "INDEXED PAPERS",
                            fontFamily = PaperMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = colors.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            stats.papers.take(4).forEach { paper ->
                                PaperBadge(paper, tone = PaperTone.MONO)
                            }
                        }
                    }
                }
            }
        }
    }
}
