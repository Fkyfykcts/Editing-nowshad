package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AiPhotoRepository
import com.example.data.BackgroundEffectPreset
import com.example.data.CustomTemplate
import com.example.data.EditingAdjustments
import com.example.data.EditingTemplate
import com.example.data.GenerationState
import com.example.data.ImageStorageManager
import com.example.data.PhotoAnalysisResult
import com.example.data.RecentEdit
import com.example.data.TemplateCatalog
import com.example.data.TemplateCategory
import com.example.data.TemplateMotif
import com.example.data.UiState
import com.example.data.UserCloudRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HOME("Home"),
    GALLERY("Templates"),
    STUDIO("Studio"),
    LIBRARY("Library")
}

data class ActiveResultData(
    val editId: String,
    val template: EditingTemplate,
    val editedBitmap: Bitmap,
    val originalBitmap: Bitmap?,
    val adjustments: EditingAdjustments,
    val aiSummary: String,
    val liked: Boolean
)

class NowshadViewModel(
    private val cloudRepo: UserCloudRepository,
    private val aiRepo: AiPhotoRepository,
    val currentUserId: String
) : ViewModel() {

    val favoriteIdsState: StateFlow<UiState<Set<String>>> = cloudRepo.observeFavoriteIds(currentUserId)
        .map<Set<String>, UiState<Set<String>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).message ?: "Failed to load favorites"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val recentEditsState: StateFlow<UiState<List<RecentEdit>>> = cloudRepo.observeRecentEdits(currentUserId)
        .map<List<RecentEdit>, UiState<List<RecentEdit>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).message ?: "Failed to load recent edits"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val customTemplatesState: StateFlow<UiState<List<CustomTemplate>>> =
        cloudRepo.observeCustomTemplates(currentUserId)
            .map<List<CustomTemplate>, UiState<List<CustomTemplate>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(UiState.Error((fsError ?: error).message ?: "Failed to load custom templates"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(TemplateCategory.ALL)
    val selectedCategory: StateFlow<TemplateCategory> = _selectedCategory.asStateFlow()

    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly.asStateFlow()

    private val _selectedTemplate = MutableStateFlow(TemplateCatalog.allTemplates.first())
    val selectedTemplate: StateFlow<EditingTemplate> = _selectedTemplate.asStateFlow()

    private val _sourceBitmap = MutableStateFlow<Bitmap?>(null)
    val sourceBitmap: StateFlow<Bitmap?> = _sourceBitmap.asStateFlow()

    private val _sourceSavedPath = MutableStateFlow<String?>(null)
    val sourceSavedPath: StateFlow<String?> = _sourceSavedPath.asStateFlow()

    private val _customPrompt = MutableStateFlow("")
    val customPrompt: StateFlow<String> = _customPrompt.asStateFlow()

    private val _adjustments = MutableStateFlow(EditingAdjustments())
    val adjustments: StateFlow<EditingAdjustments> = _adjustments.asStateFlow()

    private val _analysisResult = MutableStateFlow<PhotoAnalysisResult?>(null)
    val analysisResult: StateFlow<PhotoAnalysisResult?> = _analysisResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val generationState: StateFlow<GenerationState> = _generationState.asStateFlow()

    private val _activeResult = MutableStateFlow<ActiveResultData?>(null)
    val activeResult: StateFlow<ActiveResultData?> = _activeResult.asStateFlow()

    private val _uploadProgress = MutableStateFlow(false)
    val uploadProgress: StateFlow<Boolean> = _uploadProgress.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var timerJob: Job? = null

    fun selectTab(tab: AppTab) {
        _activeResult.value = null
        _currentTab.value = tab
    }

    fun openGalleryWithCategory(category: TemplateCategory) {
        _selectedCategory.value = category
        _favoritesOnly.value = false
        _activeResult.value = null
        _currentTab.value = AppTab.GALLERY
    }

    fun openGalleryWithSearch() {
        _activeResult.value = null
        _currentTab.value = AppTab.GALLERY
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: TemplateCategory) {
        _selectedCategory.value = category
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.update { !it }
    }

    fun selectTemplate(template: EditingTemplate, openStudio: Boolean = true) {
        _selectedTemplate.value = template
        _generationState.value = GenerationState.Idle
        _analysisResult.value = null
        if (openStudio) {
            _activeResult.value = null
            _currentTab.value = AppTab.STUDIO
        }
    }

    fun selectCustomPreset(preset: CustomTemplate) {
        _selectedTemplate.value = EditingTemplate(
            id = preset.id.ifBlank { "custom_ai_style" },
            number = 50,
            name = preset.name,
            subtitle = "Your custom AI style preset",
            category = TemplateCategory.CUSTOM,
            prompt = preset.prompt,
            accentHex = preset.accentHex,
            secondaryHex = "#A855F7",
            baseHex = "#080C1F",
            motif = TemplateMotif.PRISM
        )
        _customPrompt.value = preset.prompt
        _activeResult.value = null
        _currentTab.value = AppTab.STUDIO
    }

    fun updateCustomPrompt(prompt: String) {
        _customPrompt.value = prompt.take(500)
    }

    fun updateAdjustments(transform: (EditingAdjustments) -> EditingAdjustments) {
        _adjustments.update(transform)
    }

    fun resetAdjustments() {
        _adjustments.value = EditingAdjustments()
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun dismissResultToStudio() {
        val current = _activeResult.value
        if (current != null) {
            _adjustments.value = current.adjustments
            _selectedTemplate.value = current.template
        }
        _activeResult.value = null
        _currentTab.value = AppTab.STUDIO
    }

    fun dismissResultToGallery() {
        _activeResult.value = null
        _currentTab.value = AppTab.GALLERY
    }

    fun dismissResultBack() {
        _activeResult.value = null
    }

    fun toggleFavorite(templateId: String) {
        val current = (favoriteIdsState.value as? UiState.Success)?.data ?: emptySet()
        val willFavorite = templateId !in current
        viewModelScope.launch {
            val res = cloudRepo.setFavorite(templateId, willFavorite)
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Couldn't update favorites."
            }
        }
    }

    fun onPhotoPicked(context: Context, uri: Uri, openStudio: Boolean = true) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            _uploadProgress.value = true
            _generationState.value = GenerationState.Idle
            val bitmap = ImageStorageManager.loadScaledBitmapFromUri(appContext, uri, maxDimension = 1280)
            if (bitmap == null) {
                _uploadProgress.value = false
                _statusBanner.value = "Could not open that image. Choose a JPG, PNG, or WEBP photo."
                return@launch
            }
            val savedPath = ImageStorageManager.saveBitmapPrivately(
                appContext,
                bitmap,
                prefix = "orig",
                compressAsPng = false
            )
            _sourceBitmap.value = bitmap
            _sourceSavedPath.value = savedPath
            _analysisResult.value = null
            _uploadProgress.value = false
            if (openStudio) {
                _activeResult.value = null
                _currentTab.value = AppTab.STUDIO
            }
            // Kick off smart portrait lighting analysis in background
            runPortraitAnalysis(bitmap, _selectedTemplate.value)
        }
    }

    fun runPortraitAnalysis(bitmap: Bitmap? = _sourceBitmap.value, template: EditingTemplate = _selectedTemplate.value) {
        if (bitmap == null) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            val result = aiRepo.analyzePortrait(bitmap, template)
            _isAnalyzing.value = false
            result.onSuccess { analysis ->
                _analysisResult.value = analysis
            }
        }
    }

    fun generateAiEdit(context: Context) {
        val bitmap = _sourceBitmap.value
        if (bitmap == null) {
            _statusBanner.value = "Please upload a portrait photo first."
            return
        }
        val appContext = context.applicationContext
        val template = _selectedTemplate.value
        val currentAdj = _adjustments.value
        val promptText = _customPrompt.value

        if (template.id == "custom_ai_style" && promptText.isBlank()) {
            _statusBanner.value = "Enter a custom AI prompt to describe your desired style."
            return
        }

        timerJob?.cancel()
        viewModelScope.launch {
            try {
                // Step 1: ensure we have portrait lighting analysis if possible
                var analysis = _analysisResult.value
                if (analysis == null) {
                    _generationState.value = GenerationState.Analyzing("Analyzing face framing & lighting…")
                    analysis = aiRepo.analyzePortrait(bitmap, template).getOrNull()
                    if (analysis != null) {
                        _analysisResult.value = analysis
                    }
                }

                // Step 2: real Gemini image-to-image synthesis
                var seconds = 0
                _generationState.value = GenerationState.Generating(0, "Transforming with ${template.name}…")
                timerJob = viewModelScope.launch {
                    while (true) {
                        delay(1000L)
                        seconds++
                        val stage = when {
                            seconds < 6 -> "Preserving facial identity…"
                            seconds < 16 -> "Sculpting ${template.name} lighting…"
                            seconds < 30 -> "Blending shadows & atmosphere…"
                            else -> "Refining ultra-HD detail…"
                        }
                        _generationState.value = GenerationState.Generating(seconds, stage)
                    }
                }

                val editResult = aiRepo.transformPortrait(
                    sourceBitmap = bitmap,
                    template = template,
                    customPrompt = promptText,
                    adjustments = currentAdj,
                    analysisHint = analysis?.recommendedPromptBoost
                )
                timerJob?.cancel()

                val outputBitmap = editResult.getOrElse { err ->
                    _generationState.value = GenerationState.Error(
                        err.localizedMessage ?: "AI image editing failed. Please try again."
                    )
                    return@launch
                }

                val savedPath = ImageStorageManager.saveBitmapPrivately(
                    appContext,
                    outputBitmap,
                    prefix = "edit",
                    compressAsPng = true
                )
                val summary = analysis?.subjectSummary ?: "Transformed with ${template.name}"
                val cloudRes = cloudRepo.saveRecentEdit(
                    template = template,
                    customPrompt = promptText,
                    adjustments = currentAdj,
                    aiSummary = summary,
                    localImagePath = savedPath,
                    originalImagePath = _sourceSavedPath.value
                )
                val editId = cloudRes.getOrElse {
                    _statusBanner.value = "Saved locally; cloud sync pending."
                    "local_${System.currentTimeMillis()}"
                }

                _generationState.value = GenerationState.Success(savedPath, editId, summary)
                _activeResult.value = ActiveResultData(
                    editId = editId,
                    template = template,
                    editedBitmap = outputBitmap,
                    originalBitmap = bitmap,
                    adjustments = currentAdj,
                    aiSummary = summary,
                    liked = false
                )
            } catch (e: CancellationException) {
                timerJob?.cancel()
                throw e
            } catch (e: Exception) {
                timerJob?.cancel()
                _generationState.value = GenerationState.Error(
                    e.localizedMessage ?: "Unexpected error while generating edit."
                )
            }
        }
    }

    fun openRecentEdit(edit: RecentEdit) {
        viewModelScope.launch {
            val editedBmp = ImageStorageManager.loadBitmapFromPath(edit.localImagePath)
            if (editedBmp == null) {
                _statusBanner.value = "Image file is no longer available on this device."
                return@launch
            }
            val origBmp = edit.originalImagePath?.let { ImageStorageManager.loadBitmapFromPath(it) }
            val preset = BackgroundEffectPreset.entries.firstOrNull { it.label == edit.backgroundEffect }
                ?: BackgroundEffectPreset.NONE
            val template = TemplateCatalog.findById(edit.templateId)
            _activeResult.value = ActiveResultData(
                editId = edit.id,
                template = template,
                editedBitmap = editedBmp,
                originalBitmap = origBmp,
                adjustments = EditingAdjustments(
                    intensity = edit.intensity.toFloat(),
                    brightness = edit.brightness.toFloat(),
                    contrast = edit.contrast.toFloat(),
                    saturation = edit.saturation.toFloat(),
                    blur = edit.blur.toFloat(),
                    backgroundEffect = preset,
                    overlayText = edit.overlayText,
                    fontFamily = edit.fontFamily,
                    textColorHex = edit.textColorHex
                ),
                aiSummary = edit.aiSummary ?: "Transformed with ${edit.templateName}",
                liked = edit.liked
            )
        }
    }

    fun updateActiveResultAdjustments(
        adjustments: EditingAdjustments? = null,
        liked: Boolean? = null
    ) {
        val current = _activeResult.value ?: return
        val updated = current.copy(
            adjustments = adjustments ?: current.adjustments,
            liked = liked ?: current.liked
        )
        _activeResult.value = updated
        if (!updated.editId.startsWith("local_")) {
            viewModelScope.launch {
                cloudRepo.updateRecentEditAdjustments(
                    editId = updated.editId,
                    adjustments = updated.adjustments,
                    liked = updated.liked
                )
            }
        }
    }

    fun deleteRecentEdit(editId: String) {
        viewModelScope.launch {
            val res = cloudRepo.deleteRecentEdit(editId)
            if (res.isFailure) {
                _statusBanner.value = "Could not delete edit."
            }
        }
    }

    fun saveCustomPreset(name: String, prompt: String, accentHex: String) {
        viewModelScope.launch {
            val res = cloudRepo.saveCustomTemplate(name, prompt, accentHex)
            if (res.isSuccess) {
                _statusBanner.value = "Custom style preset saved!"
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Couldn't save preset."
            }
        }
    }

    fun downloadResultHd(context: Context) {
        val result = _activeResult.value ?: return
        val appContext = context.applicationContext
        viewModelScope.launch {
            _isExporting.value = true
            val finalBmp = ImageStorageManager.renderFinalEditedBitmap(
                appContext,
                result.editedBitmap,
                result.adjustments
            )
            val saved = ImageStorageManager.saveToGalleryHd(
                appContext,
                finalBmp,
                "nowshad_${result.template.id}_${System.currentTimeMillis()}.png"
            )
            _isExporting.value = false
            _statusBanner.value = if (saved.isSuccess) {
                "Saved HD image to Pictures/nowshad!"
            } else {
                saved.exceptionOrNull()?.localizedMessage ?: "Failed to save image."
            }
        }
    }

    fun shareResult(context: Context, onIntentReady: (Intent) -> Unit) {
        val result = _activeResult.value ?: return
        val appContext = context.applicationContext
        viewModelScope.launch {
            _isExporting.value = true
            val finalBmp = ImageStorageManager.renderFinalEditedBitmap(
                appContext,
                result.editedBitmap,
                result.adjustments
            )
            val shareRes = ImageStorageManager.createShareIntent(
                appContext,
                finalBmp,
                "Created with nowshad AI · ${result.template.name}"
            )
            _isExporting.value = false
            shareRes.onSuccess(onIntentReady).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Unable to share image."
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun provideFactory(currentUserId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NowshadViewModel(
                    cloudRepo = UserCloudRepository(db),
                    aiRepo = AiPhotoRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    }
}
