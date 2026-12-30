package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EditingAdjustments
import com.example.data.PosterTextColors
import com.example.ui.ActiveResultData
import com.example.ui.components.BeforeAfterCompareCanvas
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowPrimaryButton
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AppPosterFonts
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.posterFontFamilyByName
import kotlin.math.roundToInt

@Composable
fun ResultScreen(
    result: ActiveResultData,
    isExporting: Boolean,
    onBack: () -> Unit,
    onDownloadHd: () -> Unit,
    onShare: () -> Unit,
    onToggleLike: () -> Unit,
    onEditAgain: () -> Unit,
    onTryAnotherTemplate: () -> Unit,
    onAdjustmentsChange: (EditingAdjustments) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = result.template.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Drag slider to compare Before & After",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("result_like_button")
                ) {
                    Icon(
                        imageVector = if (result.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite this edit",
                        tint = if (result.liked) CrimsonAccent else TextPrimary
                    )
                }
            }
        }

        // Before/After Interactive Split Preview
        item {
            BeforeAfterCompareCanvas(
                originalBitmap = result.originalBitmap,
                editedBitmap = result.editedBitmap,
                adjustments = result.adjustments,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.82f)
            )
        }

        // Primary HD Save & Share Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlowPrimaryButton(
                    text = "Save HD",
                    onClick = onDownloadHd,
                    loading = isExporting,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = VoidBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_download_hd_button")
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, CyanGlow.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .clickable(enabled = !isExporting, onClick = onShare)
                        .testTag("result_share_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CyanGlow
                        )
                    }
                }
            }
        }

        // Secondary Actions: Edit Again & Try Another Template
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onEditAgain)
                        .testTag("result_edit_again_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Again", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                        .clickable(onClick = onTryAnotherTemplate)
                        .testTag("result_try_another_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Style, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Template", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }
            }
        }

        // AI Analysis Summary Badge
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = result.aiSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // Live Fine-Tuning Right on Result Screen
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Quick Finish & Poster Text", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    AdjustmentSlider(
                        label = "Brightness",
                        value = result.adjustments.brightness,
                        range = -0.5f..0.5f,
                        display = String.format("%+.0f", result.adjustments.brightness * 100f),
                        onValueChange = { v -> onAdjustmentsChange(result.adjustments.copy(brightness = v)) }
                    )
                    AdjustmentSlider(
                        label = "Contrast",
                        value = result.adjustments.contrast,
                        range = 0.6f..1.7f,
                        display = "${(result.adjustments.contrast * 100).roundToInt()}%",
                        onValueChange = { v -> onAdjustmentsChange(result.adjustments.copy(contrast = v)) }
                    )
                    AdjustmentSlider(
                        label = "Saturation",
                        value = result.adjustments.saturation,
                        range = 0f..2f,
                        display = "${(result.adjustments.saturation * 100).roundToInt()}%",
                        onValueChange = { v -> onAdjustmentsChange(result.adjustments.copy(saturation = v)) }
                    )
                    OutlinedTextField(
                        value = result.adjustments.overlayText,
                        onValueChange = { txt -> onAdjustmentsChange(result.adjustments.copy(overlayText = txt.take(80))) },
                        label = { Text("Poster Text Overlay") },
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
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppPosterFonts) { font ->
                            val active = result.adjustments.fontFamily == font
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) CyanGlow.copy(alpha = 0.2f) else Color(0x66040712))
                                    .border(1.dp, if (active) CyanGlow else SurfaceBorder, RoundedCornerShape(12.dp))
                                    .clickable { onAdjustmentsChange(result.adjustments.copy(fontFamily = font)) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = font,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = posterFontFamilyByName(font)),
                                    color = if (active) CyanGlow else TextPrimary
                                )
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PosterTextColors, key = { it.hex }) { swatch ->
                            val selected = result.adjustments.textColorHex.equals(swatch.hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onAdjustmentsChange(result.adjustments.copy(textColorHex = swatch.hex))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (selected) 32.dp else 26.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(swatch.hex, Color.White))
                                        .border(if (selected) 2.dp else 1.dp, if (selected) CyanGlow else SurfaceBorder, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}
