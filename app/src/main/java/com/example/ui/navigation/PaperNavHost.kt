package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.AppContainer
import com.example.R
import com.example.core.theme.LocalPaperColors
import com.example.core.theme.PaperMonoFont
import com.example.data.local.UserPreferences
import com.example.data.model.PracticeLaunch
import com.example.data.model.SubjectTaxonomy
import com.example.data.repository.authStateFlow
import com.example.data.repository.computeUserInitials
import com.example.data.repository.onGoogleSignInClicked
import com.example.data.repository.signOutUser
import com.example.ui.components.PaperBadge
import com.example.ui.components.PaperBottomBar
import com.example.ui.components.PaperButton
import com.example.ui.components.PaperButtonVariant
import com.example.ui.components.PaperCard
import com.example.ui.components.PaperEmptyState
import com.example.ui.components.PaperIcons
import com.example.ui.components.PaperSearchField
import com.example.ui.components.PaperTone
import com.example.ui.components.PaperTopBar
import com.example.ui.components.RootTab
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.explore.ExploreScreen
import com.example.ui.screens.explore.ExploreViewModel
import com.example.ui.screens.explore.TopicListScreen
import com.example.ui.screens.practice.PracticeScreen
import com.example.ui.screens.practice.PracticeViewModel
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.ProfileViewModel
import com.example.ui.screens.pyq.PyqScreen
import com.example.ui.screens.saved.SavedScreen
import com.example.ui.screens.saved.SavedViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private sealed interface AppDestination {
    data object RootTabs : AppDestination
    data class TopicList(val subject: SubjectTaxonomy) : AppDestination
    data class Practice(val launch: PracticeLaunch, val launchKey: String) : AppDestination
    data object Profile : AppDestination
}

@Composable
fun PaperApp(
    container: AppContainer,
    preferences: UserPreferences
) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    var skippedSignIn by remember { mutableStateOf(false) }
    var returnedToAuth by remember { mutableStateOf(false) }

    when {
        user != null -> {
            key(user.uid) {
                LaunchedEffect(user.uid) {
                    container.questionRepository.upsertUserProfile(
                        userId = user.uid,
                        displayName = user.displayName ?: user.email?.substringBefore('@') ?: "Aspirant",
                        email = user.email,
                        photoUrl = user.photoUrl?.toString()
                    )
                }
                AuthenticatedShell(
                    container = container,
                    userId = user.uid,
                    displayName = user.displayName ?: user.email?.substringBefore('@') ?: "Aspirant",
                    email = user.email,
                    preferences = preferences
                )
            }
        }
        skippedSignIn -> {
            GuestPreviewShell(
                container = container,
                preferences = preferences,
                onRequestAuthScreen = {
                    returnedToAuth = true
                    skippedSignIn = false
                }
            )
        }
        else -> {
            AuthScreen(
                onAuthSuccess = { skippedSignIn = false },
                onSkipSignIn = { skippedSignIn = true },
                allowAutoSignIn = !returnedToAuth
            )
        }
    }
}

@Composable
private fun GuestPreviewShell(
    container: AppContainer,
    preferences: UserPreferences,
    onRequestAuthScreen: () -> Unit
) {
    val colors = LocalPaperColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val genAiMessage = stringResource(R.string.gen_ai_phase2_msg)

    var activeTab by remember { mutableStateOf(RootTab.EXPLORE) }
    var showingProfile by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    val launchInlineSignIn: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {},
            onAuthError = { msg -> showMessage(msg) },
            onAuthCancelled = { onRequestAuthScreen() }
        )
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = {
            val extraBottom = if (!showingProfile) 74.dp else 8.dp
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = extraBottom)
            ) { data ->
                Snackbar(
                    containerColor = colors.inkPrimary,
                    contentColor = colors.background,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .border(BorderStroke(1.5.dp, colors.borderInk), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = data.visuals.message,
                        fontFamily = PaperMonoFont
                    )
                }
            }
        }
    ) { _ ->
        if (showingProfile) {
            ProfileScreen(
                viewModel = null,
                isGuest = true,
                displayName = "Preview Mode",
                email = null,
                initials = null,
                preferences = preferences,
                onSelectTheme = { mode ->
                    scope.launch { container.preferencesManager.setThemeMode(mode) }
                },
                onSelectChunkSize = { size ->
                    scope.launch { container.preferencesManager.setChunkSize(size) }
                },
                onToggleNegativeMarking = { enabled ->
                    scope.launch { container.preferencesManager.setNegativeMarkingEnabled(enabled) }
                },
                onSignIn = launchInlineSignIn,
                onSignOut = {},
                onBack = { showingProfile = false }
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                PaperTopBar(
                    title = null,
                    showBack = false,
                    onBack = {},
                    showProfileButton = true,
                    userInitials = null,
                    onProfileClick = { showingProfile = true }
                )

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeTab) {
                            RootTab.EXPLORE, RootTab.GEN_AI -> {
                                PaperSearchField(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    placeholder = stringResource(R.string.search_subjects_hint)
                                )
                                PaperCard(containerColor = colors.surfaceMuted) {
                                    PaperBadge(stringResource(R.string.guest_mode_badge), tone = PaperTone.BLUE)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Flat paper UI preview — no account active",
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                        color = colors.inkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Open Profile in the top right to try Light, Beige, and Dark earthy paper themes or adjust set size (10/15).",
                                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    PaperButton(
                                        text = stringResource(R.string.sign_in_google),
                                        onClick = onRequestAuthScreen,
                                        variant = PaperButtonVariant.BLUE,
                                        leadingIcon = PaperIcons.SignIn,
                                        compact = true
                                    )
                                }
                                PaperEmptyState(
                                    icon = PaperIcons.Booklet,
                                    title = stringResource(R.string.guest_explore_title),
                                    body = stringResource(R.string.guest_explore_body),
                                    actionLabel = stringResource(R.string.action_profile),
                                    onAction = { showingProfile = true }
                                )
                            }

                            RootTab.PYQS -> {
                                PaperEmptyState(
                                    icon = PaperIcons.PyqArchive,
                                    title = "PYQ Archive",
                                    body = "Sign in with Google to filter Previous Year Questions by exam section and year from Firestore.",
                                    actionLabel = stringResource(R.string.sign_in_google),
                                    onAction = onRequestAuthScreen
                                )
                            }

                            RootTab.SAVED -> {
                                PaperEmptyState(
                                    icon = PaperIcons.Bookmark,
                                    title = "Bookmarks & Mistakes",
                                    body = stringResource(R.string.guest_saved_body),
                                    actionLabel = stringResource(R.string.sign_in_google),
                                    onAction = onRequestAuthScreen
                                )
                            }
                        }
                    }
                }

                PaperBottomBar(
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it },
                    onInactiveGenAiTap = { showMessage(genAiMessage) }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedShell(
    container: AppContainer,
    userId: String,
    displayName: String,
    email: String?,
    preferences: UserPreferences
) {
    val colors = LocalPaperColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val userInitials = remember(displayName, email) { computeUserInitials(displayName, email) ?: "PP" }
    val genAiMessage = stringResource(R.string.gen_ai_phase2_msg)

    var activeTab by remember { mutableStateOf(RootTab.EXPLORE) }
    var destination by remember { mutableStateOf<AppDestination>(AppDestination.RootTabs) }
    var previousDestination by remember { mutableStateOf<AppDestination>(AppDestination.RootTabs) }

    val exploreViewModel: ExploreViewModel = viewModel(
        key = "explore_$userId",
        factory = viewModelFactory {
            initializer { ExploreViewModel(container.questionRepository) }
        }
    )
    val savedViewModel: SavedViewModel = viewModel(
        key = "saved_$userId",
        factory = viewModelFactory {
            initializer { SavedViewModel(container.questionRepository, userId) }
        }
    )
    val profileViewModel: ProfileViewModel = viewModel(
        key = "profile_$userId",
        factory = viewModelFactory {
            initializer { ProfileViewModel(container.questionRepository, userId) }
        }
    )

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }

    if (destination is AppDestination.TopicList) {
        BackHandler { destination = AppDestination.RootTabs }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = {
            val extraBottom = if (destination is AppDestination.RootTabs || destination is AppDestination.TopicList) 74.dp else 8.dp
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = extraBottom)
            ) { data ->
                Snackbar(
                    containerColor = colors.inkPrimary,
                    contentColor = colors.background,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .border(BorderStroke(1.5.dp, colors.borderInk), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = data.visuals.message,
                        fontFamily = PaperMonoFont
                    )
                }
            }
        }
    ) { _ ->
        when (val dest = destination) {
            is AppDestination.Practice -> {
                val practiceViewModel: PracticeViewModel = viewModel(
                    key = "practice_${userId}_${dest.launchKey}",
                    factory = viewModelFactory {
                        initializer {
                            PracticeViewModel(
                                repository = container.questionRepository,
                                userId = userId,
                                launch = dest.launch,
                                chunkSize = preferences.chunkSize,
                                negativeMarking = preferences.negativeMarkingEnabled
                            )
                        }
                    }
                )
                PracticeScreen(
                    viewModel = practiceViewModel,
                    onBack = { destination = previousDestination },
                    onShowMessage = showMessage
                )
            }

            is AppDestination.Profile -> {
                ProfileScreen(
                    viewModel = profileViewModel,
                    isGuest = false,
                    displayName = displayName,
                    email = email,
                    initials = userInitials,
                    preferences = preferences,
                    onSelectTheme = { mode ->
                        scope.launch { container.preferencesManager.setThemeMode(mode) }
                    },
                    onSelectChunkSize = { size ->
                        scope.launch { container.preferencesManager.setChunkSize(size) }
                    },
                    onToggleNegativeMarking = { enabled ->
                        scope.launch { container.preferencesManager.setNegativeMarkingEnabled(enabled) }
                    },
                    onSignIn = {},
                    onSignOut = {
                        signOutUser(credentialManager = credentialManager, scope = scope)
                    },
                    onBack = { destination = AppDestination.RootTabs }
                )
            }

            is AppDestination.TopicList -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    PaperTopBar(
                        title = dest.subject.subjectName,
                        showBack = true,
                        onBack = { destination = AppDestination.RootTabs },
                        showProfileButton = false,
                        userInitials = null,
                        onProfileClick = {}
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        TopicListScreen(
                            subject = dest.subject,
                            chunkSize = preferences.chunkSize,
                            onChunkSizeChange = { size ->
                                scope.launch { container.preferencesManager.setChunkSize(size) }
                            },
                            onTopicClick = { topicSlug, topicName ->
                                previousDestination = dest
                                destination = AppDestination.Practice(
                                    launch = PracticeLaunch.Topic(
                                        subjectSlug = dest.subject.subjectSlug,
                                        topicSlug = topicSlug,
                                        topicName = topicName
                                    ),
                                    launchKey = "topic_${dest.subject.subjectSlug}_${topicSlug}_${System.currentTimeMillis()}"
                                )
                            }
                        )
                    }
                    PaperBottomBar(
                        activeTab = activeTab,
                        onSelectTab = { tab ->
                            activeTab = tab
                            destination = AppDestination.RootTabs
                        },
                        onInactiveGenAiTap = { showMessage(genAiMessage) }
                    )
                }
            }

            is AppDestination.RootTabs -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    PaperTopBar(
                        title = null,
                        showBack = false,
                        onBack = {},
                        showProfileButton = true,
                        userInitials = userInitials,
                        onProfileClick = { destination = AppDestination.Profile }
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        when (activeTab) {
                            RootTab.EXPLORE -> ExploreScreen(
                                viewModel = exploreViewModel,
                                onSubjectClick = { subject ->
                                    destination = AppDestination.TopicList(subject)
                                }
                            )
                            RootTab.PYQS -> PyqScreen(
                                exploreViewModel = exploreViewModel,
                                chunkSize = preferences.chunkSize,
                                onStartPyq = { section, examYear, title ->
                                    previousDestination = AppDestination.RootTabs
                                    destination = AppDestination.Practice(
                                        launch = PracticeLaunch.Pyq(
                                            section = section,
                                            examYear = examYear,
                                            title = title
                                        ),
                                        launchKey = "pyq_${section}_${examYear ?: "all"}_${System.currentTimeMillis()}"
                                    )
                                }
                            )
                            RootTab.SAVED -> SavedScreen(
                                viewModel = savedViewModel,
                                onPracticeMistakes = { questions ->
                                    previousDestination = AppDestination.RootTabs
                                    destination = AppDestination.Practice(
                                        launch = PracticeLaunch.Mistakes(questions),
                                        launchKey = "mistakes_${System.currentTimeMillis()}"
                                    )
                                },
                                onShowMessage = showMessage
                            )
                            RootTab.GEN_AI -> ExploreScreen(
                                viewModel = exploreViewModel,
                                onSubjectClick = { subject ->
                                    destination = AppDestination.TopicList(subject)
                                }
                            )
                        }
                    }
                    PaperBottomBar(
                        activeTab = activeTab,
                        onSelectTab = { tab -> activeTab = tab },
                        onInactiveGenAiTap = { showMessage(genAiMessage) }
                    )
                }
            }
        }
    }
}
