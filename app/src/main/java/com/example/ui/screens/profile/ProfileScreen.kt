package com.example.ui.screens.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.core.theme.ThemeMode
import com.example.core.theme.colorsForMode
import com.example.data.local.UserPreferences
import com.example.data.model.ChunkAttempt
import com.example.data.model.UiState
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperButtonVariant
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperChip
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperLoadingBox
import com.example.ui.components.PaperTone
import com.example.ui.components.PaperTopBar
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel?,
    isGuest: Boolean,
    displayName: String,
    email: String?,
    initials: String?,
    preferences: UserPreferences,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectChunkSize: (Int) -> Unit,
    onToggleNegativeMarking: (Boolean) -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalPaperColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        PaperTopBar(
            title = stringResource(R.string.action_profile),
            showBack = true,
            onBack = onBack,
            showProfileButton = false,
            userInitials = null,
            onProfileClick = {}
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Account Card
            item(key = "account") {
                PaperCard(containerColor = colors.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isGuest) colors.surfaceMuted else colors.splashBlueTint)
                                .border(
                                    BorderStroke(1.5.dp, if (isGuest) colors.borderInk else colors.splashBlue),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!initials.isNullOrBlank() && !isGuest) {
                                Text(
                                    text = initials,
                                    fontFamily = PaperMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = colors.splashBlue
                                )
                            } else {
                                Icon(
                                    imageVector = PaperIcons.Profile,
                                    contentDescription = null,
                                    tint = colors.inkPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = if (isGuest) {
                                    "Browsing without login"
                                } else {
                                    email.orEmpty()
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                        PaperBadge(
                            text = if (isGuest) stringResource(R.string.guest_mode_badge) else "SYNCED",
                            tone = if (isGuest) PaperTone.MONO else PaperTone.GREEN
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    if (isGuest) {
                        PaperButton(
                            text = stringResource(R.string.sign_in_google),
                            onClick = onSignIn,
                            variant = PaperButtonVariant.BLUE,
                            leadingIcon = PaperIcons.SignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_sign_in_button")
                        )
                    } else {
                        PaperButton(
                            text = stringResource(R.string.sign_out),
                            onClick = onSignOut,
                            variant = PaperButtonVariant.OUTLINE,
                            leadingIcon = PaperIcons.SignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        )
                    }
                }
            }

            // 2. 3-Theme Switcher Card
            item(key = "themes") {
                PaperCard(containerColor = colors.surface) {
                    Text(
                        text = stringResource(R.string.label_theme).uppercase(),
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            ThemePreviewCard(
                                mode = mode,
                                selected = preferences.themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_card_${mode.storageKey}")
                            )
                        }
                    }
                }
            }

            // 3. Practice Settings Card
            item(key = "settings") {
                PaperCard(containerColor = colors.surface) {
                    Text(
                        text = stringResource(R.string.label_practice_settings).uppercase(),
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_questions_per_set),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PaperChip(
                                label = "10",
                                selected = preferences.chunkSize == 10,
                                onClick = { onSelectChunkSize(10) },
                                modifier = Modifier.testTag("pref_chunk_10")
                            )
                            PaperChip(
                                label = "15",
                                selected = preferences.chunkSize == 15,
                                onClick = { onSelectChunkSize(15) },
                                modifier = Modifier.testTag("pref_chunk_15")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 1.dp, color = colors.borderInk.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_negative_marking),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = if (preferences.negativeMarkingEnabled) "+2.0 right / -0.66 wrong" else "+1.0 right / 0 wrong",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                        Switch(
                            checked = preferences.negativeMarkingEnabled,
                            onCheckedChange = onToggleNegativeMarking,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onSplashSolid,
                                checkedTrackColor = colors.splashBlue,
                                uncheckedThumbColor = colors.inkPrimary,
                                uncheckedTrackColor = colors.surfaceMuted,
                                uncheckedBorderColor = colors.borderInk
                            ),
                            modifier = Modifier.testTag("negative_marking_switch")
                        )
                    }
                }
            }

            // 4. Recent Attempts Section
            item(key = "attempts_header") {
                Text(
                    text = stringResource(R.string.label_recent_attempts).uppercase(),
                    fontFamily = PaperMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = colors.inkSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (isGuest || viewModel == null) {
                item(key = "attempts_guest") {
                    PaperCard(containerColor = colors.surfaceMuted) {
                        Text(
                            text = "Sign in with Google to view your solved counts, accuracy percentage, and recent practice scorecards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    }
                }
            } else {
                item(key = "attempts_live") {
                    AttemptsSection(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AttemptsSection(viewModel: ProfileViewModel) {
    val colors = LocalPaperColors.current
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()

    when (val ui = attemptsState) {
        is UiState.Loading -> PaperLoadingBox("Loading history…")
        is UiState.Error -> PaperCard(
            containerColor = colors.splashRedTint,
            borderColor = colors.splashRed
        ) {
            Text(
                text = ui.message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.splashRed
            )
        }
        is UiState.Success -> {
            if (ui.data.isEmpty()) {
                PaperCard(containerColor = colors.surfaceMuted) {
                    Text(
                        text = "No completed sets yet. Finish a 10 or 15 question practice chunk to track your accuracy here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            } else {
                val totalSolved = ui.data.sumOf { it.totalQuestions }
                val totalCorrect = ui.data.sumOf { it.correctCount }
                val overallAccuracy = if (totalSolved == 0) 0 else {
                    ((totalCorrect.toDouble() / totalSolved.toDouble()) * 100.0).roundToInt()
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaperCard(containerColor = colors.surfaceMuted) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatBlock("SOLVED", totalSolved.toString())
                            StatBlock("CORRECT", totalCorrect.toString())
                            StatBlock("ACCURACY", "$overallAccuracy%")
                        }
                    }
                    ui.data.take(10).forEach { attempt ->
                        AttemptRowCard(attempt = attempt)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColors = LocalPaperColors.current
    val preview = colorsForMode(mode)
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(preview.background)
            .border(
                BorderStroke(
                    width = if (selected) 2.2.dp else 1.5.dp,
                    color = if (selected) activeColors.splashBlue else preview.borderInk
                ),
                shape
            )
            .clickable(
                indication = ripple(color = activeColors.splashBlue.copy(alpha = 0.14f)),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(preview.surface)
                .border(BorderStroke(1.2.dp, preview.borderInk), RoundedCornerShape(6.dp))
                .padding(6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(preview.inkPrimary)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(preview.splashBlue))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(preview.splashGreen))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(preview.splashRed))
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(activeColors.splashBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PaperIcons.Check,
                        contentDescription = "Selected theme",
                        tint = activeColors.onSplashSolid,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = mode.label.uppercase(),
            fontFamily = PaperMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = preview.inkPrimary
        )
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    val colors = LocalPaperColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = colors.inkPrimary
        )
        Text(
            text = label,
            fontFamily = PaperMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = colors.inkSecondary
        )
    }
}

@Composable
private fun AttemptRowCard(attempt: ChunkAttempt) {
    val colors = LocalPaperColors.current
    val dateLabel = remember(attempt.createdAt) {
        val ts = attempt.createdAt ?: return@remember "Just now"
        SimpleDateFormat("d MMM, HH:mm", Locale.US).format(ts.toDate())
    }
    val acc = if (attempt.totalQuestions == 0) 0 else {
        ((attempt.correctCount.toDouble() / attempt.totalQuestions.toDouble()) * 100.0).roundToInt()
    }
    val tone = when {
        acc >= 75 -> PaperTone.GREEN
        acc >= 45 -> PaperTone.BLUE
        else -> PaperTone.RED
    }
    PaperCard(
        containerColor = colors.surface,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attempt.topicName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$dateLabel • ${attempt.correctCount}R ${attempt.wrongCount}W ${attempt.skippedCount}S",
                    fontFamily = PaperMonoFont,
                    fontSize = 10.5.sp,
                    color = colors.inkSecondary
                )
            }
            val scoreText = if (attempt.negativeMarking) {
                String.format(Locale.US, "%.2f", attempt.score)
            } else {
                "${attempt.correctCount}/${attempt.totalQuestions}"
            }
            PaperBadge("$scoreText ($acc%)", tone = tone)
        }
    }
}
