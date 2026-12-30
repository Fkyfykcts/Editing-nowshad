package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TemplateCategory(val label: String) {
    ALL("All"),
    CINEMATIC("Cinematic"),
    SCI_FI("Sci-Fi"),
    NEON("Neon"),
    ANIME("Anime"),
    PORTRAIT("Portrait"),
    EFFECTS("Effects"),
    RETRO("Retro"),
    CUSTOM("Custom")
}

enum class TemplateMotif {
    ORBIT,
    NEON_GRID,
    RAINDROPS,
    EMBERS,
    PRISM,
    HALO,
    SCANLINES,
    CHROMATIC,
    GOLD_DUST,
    LIGHTNING,
    AURORA,
    CHROME,
    COMIC_DOTS,
    SMOKE,
    VIGNETTE
}

data class EditingTemplate(
    val id: String,
    val number: Int,
    val name: String,
    val subtitle: String,
    val category: TemplateCategory,
    val prompt: String,
    val accentHex: String,
    val secondaryHex: String,
    val baseHex: String,
    val motif: TemplateMotif,
    @DrawableRes val previewDrawable: Int? = null,
    val popular: Boolean = false,
    val trending: Boolean = false,
    val newlyAdded: Boolean = false
)

enum class BackgroundEffectPreset(val label: String, val promptHint: String) {
    NONE("Original Blend", "Seamlessly harmonize the new cinematic environment with natural edge falloff."),
    BOKEH("Soft Bokeh", "Add creamy anamorphic bokeh light orbs floating behind the subject."),
    NEBULA("Nebula Glow", "Fill the background with volumetric cosmic nebula dust and subtle starlight."),
    NEON_FOG("Neon Fog", "Wrap the lower background in moody electric blue and violet atmospheric mist."),
    SPOTLIGHT("Studio Spot", "Place a dramatic sculpted rim spotlight directly behind the subject's shoulders."),
    RAIN_STREAKS("Rain Streaks", "Layer soft cinematic falling rain streaks and specular wet highlights."),
    GOLD_SPARKS("Gold Sparks", "Scatter delicate floating golden dust motes drifting across deep shadows.")
}

data class TextColorPreset(val name: String, val hex: String)

val PosterTextColors = listOf(
    TextColorPreset("Pure", "#FFFFFF"),
    TextColorPreset("Cyan", "#22D3EE"),
    TextColorPreset("Blue", "#60A5FA"),
    TextColorPreset("Violet", "#C084FC"),
    TextColorPreset("Gold", "#FBBF24"),
    TextColorPreset("Emerald", "#34D399"),
    TextColorPreset("Crimson", "#FB7185")
)

data class EditingAdjustments(
    val intensity: Float = 0.85f,
    val brightness: Float = 0f,       // -1f..1f
    val contrast: Float = 1.05f,      // 0.5f..2f
    val saturation: Float = 1.08f,    // 0f..2f
    val blur: Float = 0f,             // 0f..20f
    val backgroundEffect: BackgroundEffectPreset = BackgroundEffectPreset.NONE,
    val overlayText: String = "",
    val fontFamily: String = "Orbitron",
    val textColorHex: String = "#FFFFFF"
)

data class PhotoAnalysisResult(
    val subjectSummary: String,
    val lightingAssessment: String,
    val recommendedPromptBoost: String,
    val suggestedIntensity: Float
)

@Keep
@IgnoreExtraProperties
data class FavoriteTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templateId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RecentEdit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templateId: String = "",
    val templateName: String = "",
    val category: String = "",
    val customPrompt: String = "",
    val overlayText: String = "",
    val fontFamily: String = "Orbitron",
    val textColorHex: String = "#FFFFFF",
    val backgroundEffect: String = BackgroundEffectPreset.NONE.label,
    val intensity: Double = 0.85,
    val brightness: Double = 0.0,
    val contrast: Double = 1.05,
    val saturation: Double = 1.08,
    val blur: Double = 0.0,
    val aiSummary: String? = null,
    val localImagePath: String = "",
    val originalImagePath: String? = null,
    val liked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val prompt: String = "",
    val accentHex: String = "#22D3EE",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface GenerationState {
    data object Idle : GenerationState
    data class Analyzing(val message: String) : GenerationState
    data class Generating(val elapsedSeconds: Int, val stageLabel: String) : GenerationState
    data class Success(val resultBitmapPath: String, val editId: String, val aiSummary: String) : GenerationState
    data class Error(val message: String) : GenerationState
}
