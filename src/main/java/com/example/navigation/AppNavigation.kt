package com.example.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppStringsProvider
import com.example.ui.components.AdaptiveSideNavRail
import com.example.ui.components.BottomNavTab
import com.example.ui.components.FloatingPillBottomBar
import com.example.ui.screens.AboutPrivacyScreen
import com.example.ui.screens.CameraScannerScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VerifyGuideScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BluePrimary
import com.example.ui.viewmodel.MainViewModel

object AppRoutes {
    const val ROUTE_WELCOME = "welcome"
    const val ROUTE_SCAN = "scan"
    const val ROUTE_CAMERA_SCANNER = "camera_scanner"
    const val ROUTE_HISTORY = "history"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_RESULT = "result"
    const val ROUTE_VERIFY_GUIDE = "verify_guide"
    const val ROUTE_ABOUT_PRIVACY = "about_privacy"
}

data class IncomingSharePayload(
    val text: String? = null,
    val imageUri: Uri? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Composable
fun IsItChrueApp(
    incomingShare: IncomingSharePayload? = null,
    onConsumeIncomingShare: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val scanDraft by viewModel.scanDraft.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val currentResult by viewModel.currentResult.collectAsStateWithLifecycle()
    val checkedChecklistIndices by viewModel.checkedChecklistIndices.collectAsStateWithLifecycle()
    val isSavingResult by viewModel.isSavingResult.collectAsStateWithLifecycle()
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    val filteredHistory by viewModel.filteredHistory.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val historySearchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val geminiApiKey by viewModel.geminiApiKey.collectAsStateWithLifecycle()
    val profileDisplayName by viewModel.profileDisplayName.collectAsStateWithLifecycle()
    val profilePhotoUri by viewModel.profilePhotoUri.collectAsStateWithLifecycle()
    val profileEmail by viewModel.profileEmail.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isAiConfigured = geminiApiKey.isNotBlank() || runCatching { com.example.BuildConfig.GEMINI_API_KEY.trim().isNotBlank() }.getOrDefault(false)

    val strings = remember(selectedLanguage) { AppStringsProvider.forLanguage(selectedLanguage) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val message = snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    // Brief neutral splash while DataStore loads onboarding state
    val completed = onboardingCompleted
    if (completed == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BluePrimary),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AppBackground)
        }
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Clear stale analysis errors when switching between main features.
    LaunchedEffect(currentRoute) {
        viewModel.dismissAnalysisError()
    }
    val startDestination = remember {
        if (completed || incomingShare != null) AppRoutes.ROUTE_SCAN else AppRoutes.ROUTE_WELCOME
    }

    LaunchedEffect(incomingShare) {
        if (incomingShare != null) {
            viewModel.handleIncomingShare(incomingShare.text, incomingShare.imageUri)
            onConsumeIncomingShare()
            if (navController.currentDestination?.route != AppRoutes.ROUTE_SCAN) {
                navController.navigate(AppRoutes.ROUTE_SCAN) {
                    launchSingleTop = true
                }
            }
        }
    }

    val mainTabs = remember {
        setOf(
            AppRoutes.ROUTE_SCAN,
            AppRoutes.ROUTE_HISTORY,
            AppRoutes.ROUTE_SETTINGS
        )
    }
    val showMainNavigation = currentRoute in mainTabs

    val onSelectTab: (BottomNavTab) -> Unit = { tab ->
        if (currentRoute != tab.route) {
            navController.navigate(tab.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useSideRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = AppBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (showMainNavigation && useSideRail) {
                    AdaptiveSideNavRail(
                        currentRoute = currentRoute,
                        onSelectTab = onSelectTab,
                        strings = strings
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(AppRoutes.ROUTE_WELCOME) {
                            WelcomeScreen(
                                language = selectedLanguage,
                                onContinue = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(AppRoutes.ROUTE_SCAN) {
                                        popUpTo(AppRoutes.ROUTE_WELCOME) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.ROUTE_SCAN) {
                            ScanScreen(
                                draft = scanDraft,
                                analysisState = analysisState,
                                language = selectedLanguage,
                                onOpenCameraScanner = {
                                    navController.navigate(AppRoutes.ROUTE_CAMERA_SCANNER) {
                                        launchSingleTop = true
                                    }
                                },
                                onGalleryImageSelected = { uri -> viewModel.onGalleryImageSelected(uri) },
                                onRemoveScannedImage = viewModel::removeScannedImage,
                                onRevealTextInput = viewModel::revealTextInput,
                                onTextChanged = viewModel::updatePastedText,
                                onPasteFromClipboard = viewModel::pasteTextFromClipboard,
                                onClearText = viewModel::clearTextInput,
                                onSampleSelected = viewModel::loadSampleMessage,
                                onSampleScanImageSelected = viewModel::loadSampleScanImage,
                                onOpenVerifyGuide = {
                                    navController.navigate(AppRoutes.ROUTE_VERIFY_GUIDE) {
                                        launchSingleTop = true
                                    }
                                },
                                onAnalyzeClick = {
                                    viewModel.analyzeCurrentSubmission {
                                        navController.navigate(AppRoutes.ROUTE_RESULT) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                            )
                        }

                        composable(AppRoutes.ROUTE_CAMERA_SCANNER) {
                            CameraScannerScreen(
                                language = selectedLanguage,
                                createOutputFile = viewModel::createCameraCaptureFile,
                                onImageConfirmed = { capturedUri ->
                                    navController.popBackStack()
                                    viewModel.onCameraImageCaptured(capturedUri)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ROUTE_HISTORY) {
                            HistoryScreen(
                                items = filteredHistory,
                                allSavedItems = allHistory,
                                selectedFilter = selectedFilter,
                                searchQuery = historySearchQuery,
                                language = selectedLanguage,
                                onSelectFilter = viewModel::selectHistoryFilter,
                                onSearchQueryChange = viewModel::updateHistorySearchQuery,
                                onOpenResult = { savedScan ->
                                    viewModel.openHistoryResult(savedScan)
                                    navController.navigate(AppRoutes.ROUTE_RESULT) {
                                        launchSingleTop = true
                                    }
                                },
                                onDeleteItem = viewModel::deleteHistoryItem,
                                onClearAllHistory = viewModel::clearAllHistory,
                                onGoToScanner = { onSelectTab(BottomNavTab.SCAN) },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                            )
                        }

                        composable(AppRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                selectedLanguage = selectedLanguage,
                                isAiConfigured = isAiConfigured,
                                geminiApiKey = geminiApiKey,
                                savedHistoryCount = allHistory.size,
                                profileDisplayName = profileDisplayName,
                                profilePhotoUri = profilePhotoUri,
                                profileEmail = profileEmail,
                                onSelectLanguage = viewModel::setLanguage,
                                onUpdateGeminiApiKey = viewModel::updateGeminiApiKey,
                                onUpdateProfileDisplayName = viewModel::updateProfileDisplayName,
                                onUpdateProfilePhotoUri = viewModel::updateProfilePhotoUri,
                                onUpdateProfileEmail = viewModel::updateProfileEmail,
                                onClearProfile = viewModel::clearProfile,
                                onClearHistory = viewModel::clearAllHistory,
                                onOpenVerifyGuide = {
                                    navController.navigate(AppRoutes.ROUTE_VERIFY_GUIDE) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAboutPrivacy = {
                                    navController.navigate(AppRoutes.ROUTE_ABOUT_PRIVACY) {
                                        launchSingleTop = true
                                    }
                                },
                                onReplayOnboarding = {
                                    navController.navigate(AppRoutes.ROUTE_WELCOME) {
                                        launchSingleTop = true
                                    }
                                },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                            )
                        }

                        composable(AppRoutes.ROUTE_RESULT) {
                            ResultScreen(
                                result = currentResult,
                                language = selectedLanguage,
                                checkedChecklistIndices = checkedChecklistIndices,
                                onToggleChecklistItem = viewModel::toggleBeforeShareChecklist,
                                onBack = { navController.popBackStack() },
                                onSaveResult = viewModel::saveCurrentResult,
                                onOpenVerifyGuide = {
                                    navController.navigate(AppRoutes.ROUTE_VERIFY_GUIDE) {
                                        launchSingleTop = true
                                    }
                                },
                                onScanAnother = {
                                    viewModel.resetScanDraft()
                                    navController.popBackStack(AppRoutes.ROUTE_SCAN, inclusive = false)
                                },
                                onCopyWarning = viewModel::notifyCopiedWarning,
                                buildShareText = viewModel::buildWarnGcShareText,
                                isSavingResult = isSavingResult
                            )
                        }

                        composable(AppRoutes.ROUTE_VERIFY_GUIDE) {
                            VerifyGuideScreen(
                                language = selectedLanguage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ROUTE_ABOUT_PRIVACY) {
                            AboutPrivacyScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    if (showMainNavigation && !useSideRail) {
                        FloatingPillBottomBar(
                            currentRoute = currentRoute,
                            onSelectTab = onSelectTab,
                            strings = strings,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
