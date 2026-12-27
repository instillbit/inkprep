package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont

enum class PaperTone {
    MONO,
    BLUE,
    GREEN,
    RED
}

enum class PaperButtonVariant {
    PRIMARY,
    OUTLINE,
    BLUE,
    GREEN,
    RED
}

enum class OptionTileState {
    IDLE,
    SELECTED,
    CORRECT,
    WRONG
}

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    containerColor: Color = LocalPaperColors.current.surface,
    pressedContainerColor: Color = LocalPaperColors.current.surfaceMuted,
    borderColor: Color = LocalPaperColors.current.borderInk,
    borderWidth: Dp = 1.5.dp,
    cornerRadius: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalPaperColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveFill = if (isPressed && onClick != null) pressedContainerColor else containerColor
    val effectiveBorderWidth = if (isPressed && onClick != null) 2.dp else borderWidth

    Column(
        modifier = modifier
            .clip(shape)
            .background(effectiveFill)
            .border(BorderStroke(effectiveBorderWidth, borderColor), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = colors.inkPrimary.copy(alpha = 0.12f)),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PaperButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: PaperButtonVariant = PaperButtonVariant.PRIMARY,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    compact: Boolean = false
) {
    val colors = LocalPaperColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(10.dp)

    val (bg, fg, border) = when (variant) {
        PaperButtonVariant.PRIMARY -> Triple(colors.inkPrimary, colors.background, colors.inkPrimary)
        PaperButtonVariant.OUTLINE -> Triple(
            if (isPressed && enabled) colors.surfaceMuted else colors.surface,
            colors.inkPrimary,
            colors.borderInk
        )
        PaperButtonVariant.BLUE -> Triple(colors.splashBlue, colors.onSplashSolid, colors.splashBlue)
        PaperButtonVariant.GREEN -> Triple(colors.splashGreen, colors.onSplashSolid, colors.splashGreen)
        PaperButtonVariant.RED -> Triple(colors.splashRed, colors.onSplashSolid, colors.splashRed)
    }

    val effectiveAlpha = if (enabled) 1f else 0.45f
    val borderColor = if (isPressed && enabled && variant != PaperButtonVariant.OUTLINE) {
        colors.borderInk
    } else {
        border.copy(alpha = effectiveAlpha)
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(bg.copy(alpha = effectiveAlpha))
            .border(BorderStroke(if (isPressed && enabled) 2.dp else 1.5.dp, borderColor), shape)
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interactionSource,
                indication = ripple(color = fg.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(
                horizontal = if (compact) 12.dp else 18.dp,
                vertical = if (compact) 10.dp else 12.dp
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = fg,
                strokeWidth = 2.dp
            )
        } else {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg.copy(alpha = effectiveAlpha),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fg.copy(alpha = effectiveAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = fg.copy(alpha = effectiveAlpha),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PaperBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: PaperTone = PaperTone.MONO
) {
    val colors = LocalPaperColors.current
    val (bg, fg, border) = when (tone) {
        PaperTone.MONO -> Triple(colors.surfaceMuted, colors.inkPrimary, colors.borderInk)
        PaperTone.BLUE -> Triple(colors.splashBlueTint, colors.splashBlue, colors.splashBlue)
        PaperTone.GREEN -> Triple(colors.splashGreenTint, colors.splashGreen, colors.splashGreen)
        PaperTone.RED -> Triple(colors.splashRedTint, colors.splashRed, colors.splashRed)
    }
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(BorderStroke(1.dp, border), shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = PaperMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            letterSpacing = 0.4.sp,
            color = fg,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun PaperChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: PaperTone = PaperTone.BLUE
) {
    val colors = LocalPaperColors.current
    val (activeBg, activeFg, activeBorder) = when (tone) {
        PaperTone.MONO -> Triple(colors.inkPrimary, colors.background, colors.inkPrimary)
        PaperTone.BLUE -> Triple(colors.splashBlueTint, colors.splashBlue, colors.splashBlue)
        PaperTone.GREEN -> Triple(colors.splashGreenTint, colors.splashGreen, colors.splashGreen)
        PaperTone.RED -> Triple(colors.splashRedTint, colors.splashRed, colors.splashRed)
    }
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .clip(shape)
            .background(if (selected) activeBg else colors.surface)
            .border(
                BorderStroke(
                    width = if (selected) 2.dp else 1.5.dp,
                    color = if (selected) activeBorder else colors.borderInk
                ),
                shape
            )
            .clickable(
                indication = ripple(color = colors.inkPrimary.copy(alpha = 0.12f)),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = PaperMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (selected) activeFg else colors.inkPrimary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun PaperOptionTile(
    letter: String,
    text: String,
    state: OptionTileState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = LocalPaperColors.current
    val shape = RoundedCornerShape(10.dp)
    val badgeShape = RoundedCornerShape(6.dp)

    val (cardBg, borderColor, borderWidth, badgeBg, badgeFg, badgeText) = when (state) {
        OptionTileState.IDLE -> TileVisual(
            colors.surface, colors.borderInk, 1.5.dp,
            colors.surfaceMuted, colors.inkPrimary, letter
        )
        OptionTileState.SELECTED -> TileVisual(
            colors.splashBlueTint, colors.splashBlue, 2.dp,
            colors.splashBlue, colors.onSplashSolid, letter
        )
        OptionTileState.CORRECT -> TileVisual(
            colors.splashGreenTint, colors.splashGreen, 2.dp,
            colors.splashGreen, colors.onSplashSolid, "✓"
        )
        OptionTileState.WRONG -> TileVisual(
            colors.splashRedTint, colors.splashRed, 2.dp,
            colors.splashRed, colors.onSplashSolid, "✕"
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(cardBg)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .clickable(
                enabled = enabled,
                indication = ripple(color = borderColor.copy(alpha = 0.14f)),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(badgeShape)
                .background(badgeBg)
                .border(BorderStroke(1.2.dp, if (state == OptionTileState.IDLE) colors.borderInk else badgeBg), badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                fontFamily = PaperMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = badgeFg
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

private data class TileVisual(
    val cardBg: Color,
    val borderColor: Color,
    val borderWidth: Dp,
    val badgeBg: Color,
    val badgeFg: Color,
    val badgeText: String
)

@Composable
fun PaperProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = LocalPaperColors.current.splashBlue
) {
    val colors = LocalPaperColors.current
    val clamped = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(shape)
            .background(colors.surfaceMuted)
            .border(BorderStroke(1.5.dp, colors.borderInk), shape)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun PaperSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(1.5.dp, colors.borderInk), shape)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = PaperIcons.Search,
            contentDescription = null,
            tint = colors.inkSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.inkPrimary),
                cursorBrush = SolidColor(colors.splashBlue),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = PaperIcons.Close,
                    contentDescription = "Clear search",
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PaperEmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = LocalPaperColors.current
    PaperCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = colors.surface,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceMuted)
                    .border(BorderStroke(1.5.dp, colors.borderInk), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                PaperButton(
                    text = actionLabel,
                    onClick = onAction,
                    variant = PaperButtonVariant.OUTLINE
                )
            }
        }
    }
}

@Composable
fun PaperLoadingBox(
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalPaperColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = colors.splashBlue,
                trackColor = colors.surfaceMuted,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
        }
    }
}
