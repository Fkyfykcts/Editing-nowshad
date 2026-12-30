package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.data.UiState
import com.example.ui.AppTab
import com.example.ui.NowshadViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromAccount
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.NowshadTheme
import com.example.ui.theme.SurfaceAmbientBrush
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST run before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            NowshadTheme {
                NowshadRoot()
            }
        }
    }
}

@Composable
private fun NowshadRoot() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            NowshadAuthenticatedApp(user = user)
        }
    }
}

@Composable
private fun NowshadAuthenticatedApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: NowshadViewModel = viewModel(
        key = user.uid,
        factory = NowshadViewModel.provideFactory(user.uid)
    )

    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val favoriteIdsState by vm.favoriteIdsState.collectAsStateWithLifecycle()
    val recentEditsState by vm.recentEditsState.collectAsStateWithLifecycle()
    val customTemplatesState by vm.customTemplatesState.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val favoritesOnly by vm.favoritesOnly.collectAsStateWithLifecycle()
    val selectedTemplate by vm.selectedTemplate.collectAsStateWithLifecycle()
    val sourceBitmap by vm.sourceBitmap.collectAsStateWithLifecycle()
    val uploadProgress by vm.uploadProgress.collectAsStateWithLifecycle()
    val customPrompt by vm.customPrompt.collectAsStateWithLifecycle()
    val adjustments by vm.adjustments.collectAsStateWithLifecycle()
    val analysisResult by vm.analysisResult.collectAsStateWithLifecycle()
    val isAnalyzing by vm.isAnalyzing.collectAsStateWithLifecycle()
    val generationState by vm.generationState.collectAsStateWithLifecycle()
    val activeResult by vm.activeResult.collectAsStateWithLifecycle()
    val isExporting by vm.isExporting.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()

    val favoriteIds = (favoriteIdsState as? UiState.Success)?.data ?: emptySet()
    val recentEdits = (recentEditsState as? UiState.Success)?.data ?: emptyList()
    val customTemplates = (customTemplatesState as? UiState.Success)?.data ?: emptyList()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    // Zero-permission Android Photo Picker (JPG, PNG, WEBP)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            vm.onPhotoPicked(context, uri, openStudio = true)
        }
    }

    val launchPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val showChrome = activeResult == null

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceAmbientBrush)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Color(0xFF142146),
                        contentColor = TextPrimary
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = Color(0xEB070D20),
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.border(0.75.dp, SurfaceBorder)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = VoidBlack,
                                    selectedTextColor = CyanGlow,
                                    indicatorColor = CyanGlow,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useNavRail) {
                    NavigationRail(
                        containerColor = Color(0xEB070D20),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VoidBlack,
                                    selectedTextColor = CyanGlow,
                                    indicatorColor = CyanGlow,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val resultData = activeResult
                    if (resultData != null) {
                        ResultScreen(
                            result = resultData,
                            isExporting = isExporting,
                            onBack = { vm.dismissResultBack() },
                            onDownloadHd = { vm.downloadResultHd(context) },
                            onShare = {
                                vm.shareResult(context) { shareIntent ->
                                    context.startActivity(shareIntent)
                                }
                            },
                            onToggleLike = { vm.updateActiveResultAdjustments(liked = !resultData.liked) },
                            onEditAgain = { vm.dismissResultToStudio() },
                            onTryAnotherTemplate = { vm.dismissResultToGallery() },
                            onAdjustmentsChange = { adj -> vm.updateActiveResultAdjustments(adjustments = adj) }
                        )
                    } else {
                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                favoriteIds = favoriteIds,
                                recentEdits = recentEdits,
                                onUploadPhotoClick = launchPicker,
                                onSearchClick = { vm.openGalleryWithSearch() },
                                onTemplateClick = { vm.selectTemplate(it, openStudio = true) },
                                onToggleFavorite = { vm.toggleFavorite(it) },
                                onCategoryClick = { vm.openGalleryWithCategory(it) },
                                onOpenRecentEdit = { vm.openRecentEdit(it) },
                                onOpenGallery = { vm.selectTab(AppTab.GALLERY) },
                                userInitial = (user.displayName ?: user.email ?: "N").first().uppercase(),
                                onProfileClick = { vm.selectTab(AppTab.LIBRARY) }
                            )
                            AppTab.GALLERY -> GalleryScreen(
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                favoritesOnly = favoritesOnly,
                                favoriteIds = favoriteIds,
                                customTemplates = customTemplates,
                                selectedTemplateId = selectedTemplate.id,
                                onSearchChange = { vm.updateSearchQuery(it) },
                                onCategorySelect = { vm.selectCategory(it) },
                                onToggleFavoritesOnly = { vm.toggleFavoritesOnly() },
                                onTemplateClick = { vm.selectTemplate(it, openStudio = true) },
                                onCustomPresetClick = { vm.selectCustomPreset(it) },
                                onToggleFavorite = { vm.toggleFavorite(it) }
                            )
                            AppTab.STUDIO -> StudioScreen(
                                selectedTemplate = selectedTemplate,
                                sourceBitmap = sourceBitmap,
                                uploadProgress = uploadProgress,
                                customPrompt = customPrompt,
                                adjustments = adjustments,
                                analysisResult = analysisResult,
                                isAnalyzing = isAnalyzing,
                                generationState = generationState,
                                onPickPhoto = launchPicker,
                                onSelectTemplate = { vm.selectTemplate(it, openStudio = false) },
                                onBrowseAllTemplates = { vm.selectTab(AppTab.GALLERY) },
                                onCustomPromptChange = { vm.updateCustomPrompt(it) },
                                onUpdateAdjustments = { vm.updateAdjustments(it) },
                                onResetAdjustments = { vm.resetAdjustments() },
                                onSavePreset = { name, prompt, hex -> vm.saveCustomPreset(name, prompt, hex) },
                                onGenerateClick = { vm.generateAiEdit(context) }
                            )
                            AppTab.LIBRARY -> LibraryScreen(
                                userEmail = user.email.orEmpty(),
                                userDisplayName = user.displayName.orEmpty(),
                                recentEdits = recentEdits,
                                favoriteIds = favoriteIds,
                                customTemplates = customTemplates,
                                onOpenRecentEdit = { vm.openRecentEdit(it) },
                                onDeleteRecentEdit = { vm.deleteRecentEdit(it) },
                                onTemplateClick = { vm.selectTemplate(it, openStudio = true) },
                                onToggleFavorite = { vm.toggleFavorite(it) },
                                onCustomPresetClick = { vm.selectCustomPreset(it) },
                                onSignOutClick = {
                                    signOutFromAccount(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.GALLERY -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    AppTab.STUDIO -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    AppTab.LIBRARY -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
}
