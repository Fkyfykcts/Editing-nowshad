package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BackgroundEffectPreset
import com.example.data.EditingAdjustments
import com.example.data.EditingTemplate
import com.example.data.GenerationState
import com.example.data.ImageStorageManager
import com.example.data.PhotoAnalysisResult
import com.example.data.PosterTextColors
import com.example.data.TemplateCatalog
import com.example.ui.components.AiSynthesisProgressCard
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowPrimaryButton
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AppPosterFonts
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.posterFontFamilyByName
import kotlin.math.roundToInt

@Composable
fun StudioScreen(
    selectedTemplate: EditingTemplate,
    sourceBitmap: Bitmap?,
    uploadProgress: Boolean,
    customPrompt: String,
    adjustments: EditingAdjustments,
    analysisResult: PhotoAnalysisResult?,
    isAnalyzing: Boolean,
    generationState: GenerationState,
    onPickPhoto: () -> Unit,
    onSelectTemplate: (EditingTemplate) -> Unit,
    onBrowseAllTemplates: () -> Unit,
    onCustomPromptChange: (String) -> Unit,
    onUpdateAdjustments: ((EditingAdjustments) -> EditingAdjustments) -> Unit,
    onResetAdjustments: () -> Unit,
    onSavePreset: (name: String, prompt: String, accentHex: String) -> Unit,
    onGenerateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var controlTab by remember { mutableIntStateOf(0) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }

    val colorFilter = remember(adjustments.brightness, adjustments.contrast, adjustments.saturation) {
        val m = ImageStorageManager.buildAdjustmentColorMatrix(
            brightness = adjustments.brightness,
            contrast = adjustments.contrast,
            saturation = adjustments.saturation
        )
        ColorFilter.colorMatrix(ColorMatrix(m.array))
    }

    val effectTint = remember(adjustments.backgroundEffect) {
        when (adjustments.backgroundEffect) {
            BackgroundEffectPreset.NONE -> Color.Transparent
            BackgroundEffectPreset.BOKEH -> Color(0x3060A5FA)
            BackgroundEffectPreset.NEBULA -> Color(0x3EA855F7)
            BackgroundEffectPreset.NEON_FOG -> Color(0x3E22D3EE)
            BackgroundEffectPreset.SPOTLIGHT -> Color(0x28FFFFFF)
            BackgroundEffectPreset.RAIN_STREAKS -> Color(0x303B82F6)
            BackgroundEffectPreset.GOLD_SPARKS -> Color(0x36F59E0B)
        }
    }

    val isGenerating = generationState is GenerationState.Analyzing || generationState is GenerationState.Generating

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Style: ${selectedTemplate.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = parseHexColor(selectedTemplate.accentHex, CyanGlow)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onBrowseAllTemplates)
                        .padding(horizontal = 12.dp)
                        .testTag("studio_browse_templates_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Change template",
                            tint = CyanGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Photo Upload / Live Preview Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF070D21))
                    .border(1.dp, GlassBorderBrush, RoundedCornerShape(24.dp))
                    .clickable(enabled = !isGenerating, onClick = onPickPhoto)
                    .testTag("studio_photo_preview"),
                contentAlignment = Alignment.Center
            ) {
                if (sourceBitmap != null) {
                    val imageBmp = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }
                    Image(
                        bitmap = imageBmp,
                        contentDescription = "Uploaded portrait preview",
                        contentScale = ContentScale.Crop,
                        colorFilter = colorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (adjustments.blur > 0.5f) {
                                    Modifier.blur((adjustments.blur * 0.25f).dp, BlurredEdgeTreatment.Rectangle)
                                } else Modifier
                            )
                    )
                    if (effectTint != Color.Transparent) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color.Transparent, effectTint),
                                        radius = 600f
                                    )
                                )
                        )
                    }
                    if (adjustments.overlayText.isNotBlank()) {
                        Text(
                            text = adjustments.overlayText.trim(),
                            color = parseHexColor(adjustments.textColorHex, Color.White),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = posterFontFamilyByName(adjustments.fontFamily),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xBB000000))))
                                .padding(horizontal = 16.dp, vertical = 18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xB3040712))
                            .border(0.75.dp, CyanGlow.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "TAP TO CHANGE",
                            style = MaterialTheme.typography.labelSmall.copy(color = CyanGlow, fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(CyanGlow.copy(alpha = 0.14f))
                                .border(1.5.dp, CyanGlow.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uploadProgress) {
                                CircularProgressIndicator(color = CyanGlow, modifier = Modifier.size(30.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Upload photo",
                                    tint = CyanGlow,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Upload Portrait or Selfie",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Supports JPG, PNG & WEBP · Zero storage permissions required",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // AI Portrait Analysis Status Card
        if (sourceBitmap != null) {
            item {
                AnimatedVisibility(visible = isAnalyzing || analysisResult != null) {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(
                                    color = CyanGlow,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "AI is analyzing lighting & facial framing…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            } else if (analysisResult != null) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = CyanGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "AI Lighting Scan · ${analysisResult.lightingAssessment}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CyanGlow
                                    )
                                    Text(
                                        text = analysisResult.subjectSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active AI Generation Progress or Transparent Error State
        when (generationState) {
            is GenerationState.Analyzing -> {
                item {
                    AiSynthesisProgressCard(
                        elapsedSeconds = 0,
                        stageLabel = generationState.message
                    )
                }
            }
            is GenerationState.Generating -> {
                item {
                    AiSynthesisProgressCard(
                        elapsedSeconds = generationState.elapsedSeconds,
                        stageLabel = generationState.stageLabel
                    )
                }
            }
            is GenerationState.Error -> {
                item {
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CrimsonAccent.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = CrimsonAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Edit Failed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrimsonAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = generationState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
            else -> Unit
        }

        // Primary Generate CTA
        item {
            GlowPrimaryButton(
                text = if (sourceBitmap == null) "Upload Photo to Start" else "Generate with ${selectedTemplate.name}",
                onClick = if (sourceBitmap == null) onPickPhoto else onGenerateClick,
                enabled = !isGenerating && !uploadProgress,
                loading = isGenerating,
                leadingIcon = {
                    Icon(
                        imageVector = if (sourceBitmap == null) Icons.Rounded.AddPhotoAlternate else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = VoidBlack,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_generate_button")
            )
        }

        // Quick Template Switcher Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Styles",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TemplateCatalog.allTemplates.take(18), key = { it.id }) { tpl ->
                        val active = tpl.id == selectedTemplate.id
                        val accent = parseHexColor(tpl.accentHex)
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) accent.copy(alpha = 0.22f) else SurfaceGlass)
                                .border(1.dp, if (active) accent else SurfaceBorder, RoundedCornerShape(12.dp))
                                .clickable { onSelectTemplate(tpl) }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tpl.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) accent else TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Custom AI Prompt Input + Save Preset
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Custom AI Prompt",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        IconButton(
                            onClick = { showSavePresetDialog = true },
                            enabled = customPrompt.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = "Save prompt as preset",
                                tint = if (customPrompt.isNotBlank()) CyanGlow else TextMuted
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customPrompt,
                        onValueChange = onCustomPromptChange,
                        placeholder = {
                            Text("e.g., wearing black leather jacket, subtle blue rain reflections…", color = TextMuted)
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0x66040712),
                            unfocusedContainerColor = Color(0x66040712),
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_custom_prompt_input")
                    )
                }
            }
        }

        // Tabbed Editing Controls (Tune / Effects / Text)
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Tune", "Effects", "Text").forEachIndexed { idx, label ->
                            val active = controlTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) ElectricBlue.copy(alpha = 0.25f) else Color(0x66040712))
                                    .border(1.dp, if (active) CyanGlow else SurfaceBorder, RoundedCornerShape(12.dp))
                                    .clickable { controlTab = idx }
                                    .testTag("studio_tab_${label.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) CyanGlow else TextSecondary
                                )
                            }
                        }
                    }

                    when (controlTab) {
                        0 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Lighting & Color", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                                IconButton(onClick = onResetAdjustments) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset adjustments", tint = CyanGlow)
                                }
                            }
                            AdjustmentSlider(
                                label = "AI Intensity",
                                value = adjustments.intensity,
                                range = 0.2f..1.0f,
                                display = "${(adjustments.intensity * 100).roundToInt()}%",
                                onValueChange = { v -> onUpdateAdjustments { it.copy(intensity = v) } }
                            )
                            AdjustmentSlider(
                                label = "Brightness",
                                value = adjustments.brightness,
                                range = -0.5f..0.5f,
                                display = String.format("%+.0f", adjustments.brightness * 100f),
                                onValueChange = { v -> onUpdateAdjustments { it.copy(brightness = v) } }
                            )
                            AdjustmentSlider(
                                label = "Contrast",
                                value = adjustments.contrast,
                                range = 0.6f..1.7f,
                                display = "${(adjustments.contrast * 100).roundToInt()}%",
                                onValueChange = { v -> onUpdateAdjustments { it.copy(contrast = v) } }
                            )
                            AdjustmentSlider(
                                label = "Saturation",
                                value = adjustments.saturation,
                                range = 0.0f..2.0f,
                                display = "${(adjustments.saturation * 100).roundToInt()}%",
                                onValueChange = { v -> onUpdateAdjustments { it.copy(saturation = v) } }
                            )
                            AdjustmentSlider(
                                label = "Soft Blur",
                                value = adjustments.blur,
                                range = 0f..16f,
                                display = "${adjustments.blur.roundToInt()}px",
                                onValueChange = { v -> onUpdateAdjustments { it.copy(blur = v) } }
                            )
                        }
                        1 -> {
                            Text(
                                text = "Background Atmosphere",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(BackgroundEffectPreset.entries, key = { it.name }) { effect ->
                                    val selected = adjustments.backgroundEffect == effect
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) NeonViolet.copy(alpha = 0.25f) else Color(0x66040712))
                                            .border(1.dp, if (selected) NeonViolet else SurfaceBorder, RoundedCornerShape(12.dp))
                                            .clickable {
                                                onUpdateAdjustments { it.copy(backgroundEffect = effect) }
                                            }
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = effect.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) TextPrimary else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                        2 -> {
                            OutlinedTextField(
                                value = adjustments.overlayText,
                                onValueChange = { txt -> onUpdateAdjustments { it.copy(overlayText = txt.take(80)) } },
                                label = { Text("Poster Text / Name") },
                                placeholder = { Text("e.g., NOWSHAD") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0x66040712),
                                    unfocusedContainerColor = Color(0x66040712),
                                    focusedBorderColor = CyanGlow,
                                    unfocusedBorderColor = SurfaceBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("studio_overlay_text_input")
                            )

                            Text("Font Style", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AppPosterFonts) { fontName ->
                                    val selected = adjustments.fontFamily == fontName
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) CyanGlow.copy(alpha = 0.2f) else Color(0x66040712))
                                            .border(1.dp, if (selected) CyanGlow else SurfaceBorder, RoundedCornerShape(12.dp))
                                            .clickable {
                                                onUpdateAdjustments { it.copy(fontFamily = fontName) }
                                            }
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fontName,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = posterFontFamilyByName(fontName)
                                            ),
                                            color = if (selected) CyanGlow else TextPrimary
                                        )
                                    }
                                }
                            }

                            Text("Text Color", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(PosterTextColors, key = { it.hex }) { swatch ->
                                    val selected = adjustments.textColorHex.equals(swatch.hex, ignoreCase = true)
                                    val color = parseHexColor(swatch.hex, Color.White)
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                onUpdateAdjustments { it.copy(textColorHex = swatch.hex) }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (selected) 34.dp else 28.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    if (selected) 2.5.dp else 1.dp,
                                                    if (selected) CyanGlow else SurfaceBorder,
                                                    CircleShape
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            containerColor = Color(0xFF0E1734),
            title = { Text("Save Custom AI Style", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it.take(60) },
                    label = { Text("Preset Name") },
                    placeholder = { Text("e.g., Cyber Rain Noir") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (presetName.isNotBlank()) {
                            onSavePreset(presetName, customPrompt, selectedTemplate.accentHex)
                            presetName = ""
                            showSavePresetDialog = false
                        }
                    }
                ) { Text("Save", color = CyanGlow) }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun AdjustmentSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = display, style = MaterialTheme.typography.labelMedium, color = CyanGlow)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = CyanGlow,
                activeTrackColor = ElectricBlue,
                inactiveTrackColor = SurfaceBorder
            )
        )
    }
}
