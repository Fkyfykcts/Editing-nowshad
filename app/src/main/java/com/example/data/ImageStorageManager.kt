package com.example.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorageManager {

    private fun editsDir(context: Context): File =
        File(context.filesDir, "edits").apply { mkdirs() }

    suspend fun loadScaledBitmapFromUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1280
    ): Bitmap? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return@withContext null

        var sampleSize = 1
        while (origW / (sampleSize * 2) >= maxDimension || origH / (sampleSize * 2) >= maxDimension) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext null

        val maxSide = maxOf(decoded.width, decoded.height)
        if (maxSide > maxDimension) {
            val scale = maxDimension.toFloat() / maxSide.toFloat()
            val matrix = Matrix().apply { postScale(scale, scale) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                .also { if (it !== decoded) decoded.recycle() }
        } else {
            decoded
        }
    }

    suspend fun loadBitmapFromPath(path: String): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        BitmapFactory.decodeFile(file.absolutePath)
    }

    suspend fun saveBitmapPrivately(
        context: Context,
        bitmap: Bitmap,
        prefix: String = "edit",
        compressAsPng: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val ext = if (compressAsPng) "png" else "jpg"
        val file = File(editsDir(context), "${prefix}_${UUID.randomUUID()}.$ext")
        FileOutputStream(file).use { out ->
            if (compressAsPng) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } else {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
        }
        file.absolutePath
    }

    suspend fun renderFinalEditedBitmap(
        context: Context,
        baseBitmap: Bitmap,
        adjustments: EditingAdjustments
    ): Bitmap = withContext(Dispatchers.IO) {
        val width = baseBitmap.width
        val height = baseBitmap.height
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        // Apply brightness, contrast, saturation color matrix
        val colorMatrix = buildAdjustmentColorMatrix(
            brightness = adjustments.brightness,
            contrast = adjustments.contrast,
            saturation = adjustments.saturation
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(colorMatrix)
        }
        canvas.drawBitmap(baseBitmap, 0f, 0f, paint)

        // Draw subtle atmospheric tint for selected background effect preset
        val effectColor = when (adjustments.backgroundEffect) {
            BackgroundEffectPreset.NONE -> null
            BackgroundEffectPreset.BOKEH -> android.graphics.Color.argb(38, 96, 165, 250)
            BackgroundEffectPreset.NEBULA -> android.graphics.Color.argb(46, 168, 85, 247)
            BackgroundEffectPreset.NEON_FOG -> android.graphics.Color.argb(48, 34, 211, 238)
            BackgroundEffectPreset.SPOTLIGHT -> android.graphics.Color.argb(30, 255, 255, 255)
            BackgroundEffectPreset.RAIN_STREAKS -> android.graphics.Color.argb(38, 59, 130, 246)
            BackgroundEffectPreset.GOLD_SPARKS -> android.graphics.Color.argb(36, 245, 158, 11)
        }
        if (effectColor != null) {
            val vignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.RadialGradient(
                    width * 0.5f,
                    height * 0.42f,
                    maxOf(width, height) * 0.72f,
                    intArrayOf(android.graphics.Color.TRANSPARENT, effectColor),
                    floatArrayOf(0.45f, 1.0f),
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), vignette)
        }

        // Draw custom poster text overlay if provided
        val label = adjustments.overlayText.trim()
        if (label.isNotEmpty()) {
            val fontRes = when (adjustments.fontFamily) {
                "Orbitron" -> R.font.orbitron
                "Bebas Neue" -> R.font.bebas_neue
                "Playfair" -> R.font.playfair_display
                "Space Grotesk" -> R.font.space_grotesk
                "Mono" -> R.font.jetbrains_mono
                else -> R.font.plus_jakarta_sans
            }
            val typeface = ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT_BOLD
            val parsedColor = try {
                android.graphics.Color.parseColor(adjustments.textColorHex)
            } catch (_: Exception) {
                android.graphics.Color.WHITE
            }
            val textSizePx = (minOf(width, height) * 0.082f).coerceIn(28f, 128f)
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                color = parsedColor
                textSize = textSizePx
                letterSpacing = if (adjustments.fontFamily == "Orbitron" || adjustments.fontFamily == "Bebas Neue") 0.08f else 0.02f
                setShadowLayer(textSizePx * 0.28f, 0f, textSizePx * 0.08f, android.graphics.Color.argb(210, 0, 0, 0))
            }
            val maxTextWidth = (width * 0.86f).toInt().coerceAtLeast(100)
            val layout = StaticLayout.Builder.obtain(label, 0, label.length, textPaint, maxTextWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setIncludePad(false)
                .build()
            val x = (width - maxTextWidth) / 2f
            val y = height - layout.height - height * 0.07f
            canvas.save()
            canvas.translate(x, y)
            layout.draw(canvas)
            canvas.restore()
        }
        output
    }

    fun buildAdjustmentColorMatrix(
        brightness: Float,
        contrast: Float,
        saturation: Float
    ): ColorMatrix {
        val cm = ColorMatrix()
        cm.setSaturation(saturation)
        val b = brightness * 90f
        val c = contrast
        val translate = (-0.5f * c + 0.5f) * 255f + b
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, translate,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        cm.postConcat(contrastMatrix)
        return cm
    }

    suspend fun saveToGalleryHd(
        context: Context,
        bitmap: Bitmap,
        displayName: String = "nowshad_${System.currentTimeMillis()}.png"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/nowshad")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext Result.failure(IllegalStateException("Unable to create gallery entry."))
            resolver.openOutputStream(uri)?.use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw IllegalStateException("Failed to encode HD PNG.")
                }
            } ?: return@withContext Result.failure(IllegalStateException("Unable to open gallery stream."))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createShareIntent(
        context: Context,
        bitmap: Bitmap,
        caption: String
    ): Result<Intent> = withContext(Dispatchers.IO) {
        try {
            val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
            val file = File(shareDir, "nowshad_share_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Result.success(Intent.createChooser(intent, "Share nowshad Edit"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
