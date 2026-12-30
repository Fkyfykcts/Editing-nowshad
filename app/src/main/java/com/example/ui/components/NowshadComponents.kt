package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BackgroundEffectPreset
import com.example.data.EditingAdjustments
import com.example.data.EditingTemplate
import com.example.data.TemplateMotif
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassCardBrush
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PrimaryGlowBrush
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.posterFontFamilyByName
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun parseHexColor(hex: String, fallback: Color = CyanGlow): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}

@Composable
fun NowshadBrandMark(modifier: Modifier = Modifier) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_nowshad_glyph_1798636915247)
    } else null

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, GlassBorderBrush, RoundedCornerShape(10.dp))
                .background(Color(0xFF050D22))
        ) {
            AsyncImage(
                model = R.drawable.ic_nowshad_glyph_1798636915247,
                contentDescription = "nowshad logo",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "nowshad",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = OrbitronFamily,
                    fontWeight = FontWeight.Bold,
                    brush = PrimaryGlowBrush,
                    letterSpacing = 1.sp
                )
            )
            Text(
                text = "AI STUDIO",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp,
                    color = TextSecondary
                )
            )
        }
    }
}

@Composable
fun GlowPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (enabled) PrimaryGlowBrush
                else Brush.linearGradient(listOf(Color(0xFF233050), Color(0xFF1A2540)))
            )
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = VoidBlack,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = if (enabled) VoidBlack else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassCardBrush)
            .border(1.dp, GlassBorderBrush, shape)
    ) {
        content()
    }
}

@Composable
fun TemplateCard(
    template: EditingTemplate,
    isFavorite: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(template.accentHex) { parseHexColor(template.accentHex) }
    val secondary = remember(template.secondaryHex) { parseHexColor(template.secondaryHex, NeonViolet) }
    val base = remember(template.baseHex) { parseHexColor(template.baseHex, VoidBlack) }

    val borderBrush = if (isSelected) {
        PrimaryGlowBrush
    } else {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.55f), secondary.copy(alpha = 0.35f)))
    }

    Box(
        modifier = modifier
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(20.dp))
            .background(base)
            .border(if (isSelected) 2.dp else 1.dp, borderBrush, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("template_card_${template.id}")
    ) {
        // Optional curated artwork backdrop blended with unique template colors
        val drawableRes = template.previewDrawable
        if (drawableRes != null) {
            val preview = if (LocalInspectionMode.current) painterResource(drawableRes) else null
            AsyncImage(
                model = drawableRes,
                contentDescription = template.name,
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.16f),
                                Color(0x66040712),
                                Color(0xEC040712)
                            )
                        )
                    )
            )
        } else {
            // Distinct layered Canvas art so every single one of the 50 templates has a unique thumbnail
            TemplateArtworkCanvas(
                template = template,
                accent = accent,
                secondary = secondary,
                base = base,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top badges & accessible 48dp favorite target
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badgeLabel = when {
                template.trending -> "TRENDING"
                template.newlyAdded -> "NEW"
                template.popular -> "POPULAR"
                else -> "#${template.number}"
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xB3060B1A))
                    .border(0.75.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_btn_${template.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0x99040712)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                        tint = if (isFavorite) CrimsonAccent else TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Bottom title overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC040712), Color(0xF5040712))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Text(
                text = template.category.label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    letterSpacing = 1.sp
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = template.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = template.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TemplateArtworkCanvas(
    template: EditingTemplate,
    accent: Color,
    secondary: Color,
    base: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val seed = template.number

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(base, secondary.copy(alpha = 0.28f), base),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Central luminous aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.52f), secondary.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * (0.35f + (seed % 3) * 0.15f), h * 0.36f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * (0.35f + (seed % 3) * 0.15f), h * 0.36f)
        )

        // Minimalist sculptural silhouette representing a portrait frame
        val headCenter = Offset(w * 0.5f, h * 0.37f)
        val headR = w * 0.145f
        val bodyPath = Path().apply {
            moveTo(w * 0.18f, h * 0.85f)
            quadraticTo(w * 0.24f, h * 0.54f, w * 0.5f, h * 0.54f)
            quadraticTo(w * 0.76f, h * 0.54f, w * 0.82f, h * 0.85f)
            close()
        }
        drawPath(
            path = bodyPath,
            brush = Brush.verticalGradient(listOf(Color(0xD9050914), Color(0xFA03060E)))
        )
        drawCircle(
            color = Color(0xE6060A16),
            radius = headR,
            center = headCenter
        )
        // Rim light arc along head contour
        drawArc(
            color = accent.copy(alpha = 0.9f),
            startAngle = -140f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(headCenter.x - headR, headCenter.y - headR),
            size = Size(headR * 2, headR * 2),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )

        when (template.motif) {
            TemplateMotif.ORBIT -> {
                drawOval(
                    color = accent.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.1f, h * 0.24f),
                    size = Size(w * 0.8f, h * 0.24f),
                    style = Stroke(width = 2.5f)
                )
            }
            TemplateMotif.NEON_GRID -> {
                for (i in 1..4) {
                    val y = h * (0.48f + i * 0.08f)
                    drawLine(accent.copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }
                for (i in 0..4) {
                    val topX = w * (0.2f + i * 0.15f)
                    val botX = w * (-0.1f + i * 0.3f)
                    drawLine(secondary.copy(alpha = 0.28f), Offset(topX, h * 0.48f), Offset(botX, h), strokeWidth = 1.5f)
                }
            }
            TemplateMotif.RAINDROPS -> {
                for (i in 0..14) {
                    val x = w * ((i * 19 + seed * 7) % 100 / 100f)
                    val y = h * ((i * 29 + seed * 11) % 85 / 100f)
                    drawLine(accent.copy(alpha = 0.5f), Offset(x, y), Offset(x - 10f, y + 36f), strokeWidth = 2f)
                }
            }
            TemplateMotif.EMBERS, TemplateMotif.GOLD_DUST -> {
                for (i in 0..16) {
                    val x = w * ((i * 23 + seed * 13) % 94 + 3) / 100f
                    val y = h * ((i * 31 + seed * 5) % 82 + 6) / 100f
                    drawCircle(
                        color = (if (i % 2 == 0) accent else secondary).copy(alpha = 0.72f),
                        radius = (2f + (i % 4) * 1.5f),
                        center = Offset(x, y)
                    )
                }
            }
            TemplateMotif.PRISM -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.44f)
                    lineTo(w * 0.5f, h * 0.74f)
                    lineTo(w * 0.16f, h * 0.44f)
                    close()
                }
                drawPath(p, color = accent.copy(alpha = 0.55f), style = Stroke(width = 2.5f))
            }
            TemplateMotif.HALO -> {
                drawCircle(
                    color = accent.copy(alpha = 0.6f),
                    radius = w * 0.3f,
                    center = headCenter,
                    style = Stroke(width = 3f)
                )
            }
            TemplateMotif.SCANLINES -> {
                var y = 0f
                while (y < h) {
                    drawLine(accent.copy(alpha = 0.16f), Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                    y += 14f
                }
            }
            TemplateMotif.CHROMATIC -> {
                drawCircle(Color(0x6622D3EE), radius = headR * 1.08f, center = headCenter.copy(x = headCenter.x - 10f), style = Stroke(3f))
                drawCircle(Color(0x66EC4899), radius = headR * 1.08f, center = headCenter.copy(x = headCenter.x + 10f), style = Stroke(3f))
            }
            TemplateMotif.LIGHTNING -> {
                val bolt = Path().apply {
                    moveTo(w * 0.7f, h * 0.08f)
                    lineTo(w * 0.56f, h * 0.32f)
                    lineTo(w * 0.66f, h * 0.34f)
                    lineTo(w * 0.44f, h * 0.66f)
                }
                drawPath(bolt, accent.copy(alpha = 0.8f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }
            TemplateMotif.AURORA, TemplateMotif.SMOKE -> {
                for (i in 0..2) {
                    val y = h * (0.28f + i * 0.12f)
                    val wave = Path().apply {
                        moveTo(0f, y)
                        cubicTo(w * 0.3f, y - 32f, w * 0.7f, y + 36f, w, y - 10f)
                    }
                    drawPath(
                        wave,
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(alpha = 0.45f), secondary.copy(alpha = 0.4f), Color.Transparent)),
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                }
            }
            TemplateMotif.CHROME -> {
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent)),
                    start = Offset(w * 0.1f, h * 0.1f),
                    end = Offset(w * 0.9f, h * 0.6f),
                    strokeWidth = 10f
                )
            }
            TemplateMotif.COMIC_DOTS -> {
                for (r in 0..4) {
                    for (c in 0..4) {
                        val angle = (r * 0.5 + c * 0.5)
                        val cx = w * (0.14f + c * 0.18f + cos(angle).toFloat() * 0.01f)
                        val cy = h * (0.12f + r * 0.15f + sin(angle).toFloat() * 0.01f)
                        drawCircle(accent.copy(alpha = 0.25f), radius = 4f, center = Offset(cx, cy))
                    }
                }
            }
            TemplateMotif.VIGNETTE -> {
                drawCircle(
                    color = accent.copy(alpha = 0.22f),
                    radius = w * 0.42f,
                    center = headCenter,
                    style = Stroke(width = 1.5f)
                )
            }
        }
    }
}

@Composable
fun BeforeAfterCompareCanvas(
    originalBitmap: Bitmap?,
    editedBitmap: Bitmap,
    adjustments: EditingAdjustments,
    modifier: Modifier = Modifier
) {
    var splitFraction by remember { mutableFloatStateOf(0.55f) }
    val density = LocalDensity.current

    val colorMatrix = remember(adjustments.brightness, adjustments.contrast, adjustments.saturation) {
        val m = com.example.data.ImageStorageManager.buildAdjustmentColorMatrix(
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
            BackgroundEffectPreset.NEBULA -> Color(0x3DA855F7)
            BackgroundEffectPreset.NEON_FOG -> Color(0x3D22D3EE)
            BackgroundEffectPreset.SPOTLIGHT -> Color(0x28FFFFFF)
            BackgroundEffectPreset.RAIN_STREAKS -> Color(0x303B82F6)
            BackgroundEffectPreset.GOLD_SPARKS -> Color(0x33F59E0B)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(VoidBlack)
            .border(1.dp, GlassBorderBrush, RoundedCornerShape(24.dp))
            .pointerInput(originalBitmap) {
                if (originalBitmap != null) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        splitFraction = (change.position.x / size.width.toFloat()).coerceIn(0.08f, 0.92f)
                    }
                }
            }
            .testTag("before_after_preview")
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val editedImage = remember(editedBitmap) { editedBitmap.asImageBitmap() }
        val origImage = remember(originalBitmap) { originalBitmap?.asImageBitmap() }

        // Full edited image layer
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                bitmap = editedImage,
                contentDescription = "AI edited portrait",
                contentScale = ContentScale.Crop,
                colorFilter = colorMatrix,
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
                                radius = widthPx.coerceAtLeast(100f) * 0.9f
                            )
                        )
                )
            }
            val label = adjustments.overlayText.trim()
            if (label.isNotEmpty()) {
                Text(
                    text = label,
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
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA000000))))
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                )
            }
        }

        // Clipped original image overlay on the left side when comparing
        if (origImage != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val splitX = size.width * splitFraction
                clipRect(left = 0f, top = 0f, right = splitX, bottom = size.height) {
                    val imgW = origImage.width.toFloat()
                    val imgH = origImage.height.toFloat()
                    val scale = maxOf(size.width / imgW, size.height / imgH)
                    val dstW = imgW * scale
                    val dstH = imgH * scale
                    val dstX = (size.width - dstW) / 2f
                    val dstY = (size.height - dstH) / 2f
                    drawImage(
                        image = origImage,
                        dstOffset = IntOffset(dstX.roundToInt(), dstY.roundToInt()),
                        dstSize = androidx.compose.ui.unit.IntSize(dstW.roundToInt(), dstH.roundToInt())
                    )
                }
                // Glowing divider line
                drawLine(
                    color = CyanGlow,
                    start = Offset(splitX, 0f),
                    end = Offset(splitX, size.height),
                    strokeWidth = 3.5f
                )
            }

            // Draggable handle pill
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset {
                        IntOffset((widthPx * splitFraction - with(density) { 18.dp.toPx() }).roundToInt(), 0)
                    }
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xE6070C1F))
                    .border(1.5.dp, CyanGlow, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Compare,
                    contentDescription = "Drag to compare before and after",
                    tint = CyanGlow,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Subtle Before / After corner chips
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ComparePill(text = "ORIGINAL", tint = Color(0xFFD6E2FF))
                ComparePill(text = "AI EDITED", tint = CyanGlow)
            }
        }
    }
}

@Composable
private fun ComparePill(text: String, tint: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xB3040712))
            .border(0.75.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = tint,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        )
    }
}

@Composable
fun AiSynthesisProgressCard(
    elapsedSeconds: Int,
    stageLabel: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ai_glow")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )

    GlassSurface(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f - 4f
                    val rad = (angle * PI / 180.0)
                    val cx = size.width / 2f + (r * cos(rad)).toFloat()
                    val cy = size.height / 2f + (r * sin(rad)).toFloat()
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(CyanGlow, ElectricBlue, NeonViolet, CyanGlow)),
                        radius = r,
                        style = Stroke(width = 4.5f)
                    )
                    drawCircle(
                        color = CyanGlow,
                        radius = 7f,
                        center = Offset(cx, cy)
                    )
                }
                Text(
                    text = "${elapsedSeconds}s",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text = stageLabel,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Real AI rendering usually takes 15–50s while preserving natural facial features.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
