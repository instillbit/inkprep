package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.FeatureFlags
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont

enum class RootTab(val route: String, val labelRes: Int) {
    EXPLORE("explore", R.string.tab_explore),
    PYQS("pyqs", R.string.tab_pyqs),
    GEN_AI("gen_ai", R.string.tab_gen_ai),
    SAVED("saved", R.string.tab_saved)
}

@Composable
fun PaperTopBar(
    title: String?,
    showBack: Boolean,
    onBack: () -> Unit,
    showProfileButton: Boolean,
    userInitials: String?,
    onProfileClick: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalPaperColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = if (showBack) 4.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = PaperIcons.Back,
                        contentDescription = stringResource(R.string.action_back),
                        tint = colors.inkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title ?: stringResource(R.string.wordmark_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            letterSpacing = (-0.8).sp
                        ),
                        color = colors.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.splashBlue)
                    )
                }
            }

            if (trailingContent != null) {
                trailingContent()
            } else if (showProfileButton) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(
                            indication = ripple(bounded = false, radius = 24.dp),
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = onProfileClick
                        )
                        .testTag("profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val shape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(shape)
                            .background(colors.surface)
                            .border(BorderStroke(1.5.dp, colors.borderInk), shape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!userInitials.isNullOrBlank()) {
                            Text(
                                text = userInitials,
                                fontFamily = PaperMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.inkPrimary
                            )
                        } else {
                            Icon(
                                imageVector = PaperIcons.Profile,
                                contentDescription = stringResource(R.string.action_profile),
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.5.dp, color = colors.borderInk)
    }
}

@Composable
fun PaperBottomBar(
    activeTab: RootTab,
    onSelectTab: (RootTab) -> Unit,
    onInactiveGenAiTap: () -> Unit
) {
    val colors = LocalPaperColors.current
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
                .height(68.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RootTab.entries.forEach { tab ->
                val isGenAiLocked = tab == RootTab.GEN_AI && !FeatureFlags.GEN_AI_ENABLED
                val isSelected = activeTab == tab && !isGenAiLocked
                val icon: ImageVector = when (tab) {
                    RootTab.EXPLORE -> PaperIcons.Explore
                    RootTab.PYQS -> PaperIcons.PyqArchive
                    RootTab.GEN_AI -> PaperIcons.GenAiSpark
                    RootTab.SAVED -> if (isSelected) PaperIcons.BookmarkActive else PaperIcons.Bookmark
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            indication = ripple(color = colors.inkPrimary.copy(alpha = 0.08f)),
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = {
                                if (isGenAiLocked) onInactiveGenAiTap() else onSelectTab(tab)
                            }
                        )
                        .testTag("nav_tab_${tab.route}")
                        .alpha(if (isGenAiLocked) 0.55f else 1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(width = 50.dp, height = 30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) colors.splashBlueTint else colors.surface)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                BorderStroke(1.5.dp, colors.splashBlue),
                                                RoundedCornerShape(8.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = stringResource(tab.labelRes),
                                    tint = if (isSelected) colors.splashBlue else colors.inkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (isGenAiLocked) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(start = 18.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colors.splashBlueTint)
                                        .border(
                                            BorderStroke(1.dp, colors.splashBlue),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.badge_soon),
                                        fontFamily = PaperMonoFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 7.sp,
                                        lineHeight = 9.sp,
                                        color = colors.splashBlue
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            fontFamily = PaperMonoFont,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.sp,
                            color = if (isSelected) colors.splashBlue else colors.inkPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
