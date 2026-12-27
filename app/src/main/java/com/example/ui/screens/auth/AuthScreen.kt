package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont
import com.example.data.repository.attemptAutoSignIn
import com.example.data.repository.onGoogleSignInClicked
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperButtonVariant
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperTone

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onSkipSignIn: () -> Unit,
    allowAutoSignIn: Boolean = true
) {
    val colors = LocalPaperColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingAuto by remember { mutableStateOf(allowAutoSignIn) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(allowAutoSignIn) {
        if (!allowAutoSignIn) return@LaunchedEffect
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                isCheckingAuto = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAuto = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top-right close/cross button to skip login and inspect UI without signing in
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .clickable(
                    indication = ripple(bounded = false, radius = 24.dp),
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onSkipSignIn
                )
                .testTag("skip_sign_in_close_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(BorderStroke(1.5.dp, colors.borderInk), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PaperIcons.Close,
                    contentDescription = stringResource(R.string.action_skip_sign_in),
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .border(BorderStroke(1.5.dp, colors.borderInk), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.paperprep_icon_fg_1798379649975),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.wordmark_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                letterSpacing = (-0.8).sp
                            ),
                            color = colors.inkPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(colors.splashBlue)
                        )
                    }
                    Text(
                        text = "UPSC CSE & STATE PCS",
                        fontFamily = PaperMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = colors.inkSecondary
                    )
                }
            }

            PaperCard(
                containerColor = colors.surface,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaperBadge("FLAT PAPER", tone = PaperTone.MONO)
                    PaperBadge("PYQ + MCQs", tone = PaperTone.RED)
                    PaperBadge("SYNC", tone = PaperTone.BLUE)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.auth_tagline),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.auth_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(thickness = 1.dp, color = colors.borderInk.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(14.dp))
                FeatureLine(PaperIcons.Booklet, "Chunked 10 or 15 question sets with local scoring")
                Spacer(modifier = Modifier.height(10.dp))
                FeatureLine(PaperIcons.PyqArchive, "Previous Year Questions filtered by section & year")
                Spacer(modifier = Modifier.height(10.dp))
                FeatureLine(PaperIcons.Bookmark, "Auto-logged mistakes & cross-device bookmarks")
            }

            if (errorMessage != null) {
                PaperCard(
                    containerColor = colors.splashRedTint,
                    borderColor = colors.splashRed,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.splashRed
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaperButton(
                    text = if (isCheckingAuto) "Checking session…" else stringResource(R.string.sign_in_google),
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    variant = PaperButtonVariant.BLUE,
                    leadingIcon = PaperIcons.SignIn,
                    loading = isLoading,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_sign_in_button")
                )

                PaperButton(
                    text = "Explore UI without signing in",
                    onClick = onSkipSignIn,
                    variant = PaperButtonVariant.OUTLINE,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("skip_sign_in_button")
                )
            }

            Text(
                text = "Tap × anytime to preview the flat paper interface and themes. Sign in later from Profile when you are ready to sync.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
        }
    }
}

@Composable
private fun FeatureLine(icon: ImageVector, text: String) {
    val colors = LocalPaperColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.inkPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkPrimary
        )
    }
}
