package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.roundToInt

enum class TimestampPosition {
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    TOP_LEFT
}

enum class TimestampStyle {
    DARK_BADGE,
    CLEAN_WHITE
}

enum class PhotoCollageLayout {
    STACK_VERTICAL_2,
    SIDE_BY_SIDE_2,
    GRID_2X2
}

enum class ImageCompressionPreset(
    val maxSidePx: Int,
    val jpegQuality: Int
) {
    LIGHT(maxSidePx = 1600, jpegQuality = 85),
    BALANCED(maxSidePx = 1280, jpegQuality = 72),
    WHATSAPP_SAVER(maxSidePx = 960, jpegQuality = 55)
}

enum class BmiCategory {
    UNDERWEIGHT,
    NORMAL,
    OVERWEIGHT,
    OBESE
}

data class LocalImageSourceItem(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long
)

data class LocalImageOutputResult(
    val cacheImageFiles: List<File>,
    val savedLocationLabel: String,
    val totalInputBytes: Long = 0L,
    val totalOutputBytes: Long = 0L
)

data class AgeCalculationResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDaysLived: Long,
    val daysUntilNextBirthday: Long,
    val schoolStageSuggestionId: String,
    val schoolStageSuggestionEn: String
)

data class BmiCalculationResult(
    val bmiValue: Float,
    val category: BmiCategory,
    val categoryLabelId: String,
    val categoryLabelEn: String,
    val guidanceId: String,
    val guidanceEn: String
)

object LocalFieldUtilitiesHelper {
    private const val SHARE_CACHE_DIR = "cam_scanner"

    fun formatCurrentTimestampLabel(isEn: Boolean = false): String {
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        val pattern = if (isEn) "dd MMM yyyy • HH:mm" else "dd MMM yyyy • HH:mm"
        return SimpleDateFormat(pattern, locale).format(Date())
    }

    fun defaultImageBaseName(prefix: String): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "${prefix}_$stamp"
    }

    fun createTempCameraCaptureUri(context: Context): Pair<File, Uri> {
        val dir = ensureShareCacheDir(context)
        val file = File(dir, "cam_tool_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        return file to uri
    }

    suspend fun inspectImageSource(
        context: Context,
        uri: Uri
    ): Result<LocalImageSourceItem> = withContext(Dispatchers.IO) {
        runCatching {
            val (name, size) = queryUriMetadata(context, uri)
            val resolvedName = name?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "Foto.jpg"
            val resolvedSize = size.takeIf { it > 0L }
                ?: runCatching {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length }?.takeIf { it > 0L } ?: 0L
                }.getOrDefault(0L)
            LocalImageSourceItem(
                uri = uri,
                displayName = resolvedName,
                sizeBytes = resolvedSize
            )
        }
    }

    suspend fun renderTimestampPreviewBitmap(
        context: Context,
        sourceUri: Uri,
        dateTimeText: String,
        activityCaption: String,
        locationLabel: String,
        position: TimestampPosition,
        style: TimestampStyle,
        maxSidePx: Int = 1100
    ): Bitmap? = withContext(Dispatchers.IO) {
        val decoded = decodeUriBitmap(context, sourceUri, maxSidePx) ?: return@withContext null
        val mutable = decoded.copy(Bitmap.Config.ARGB_8888, true).also {
            if (it !== decoded) decoded.recycle()
        }
        drawTimestampOverlayOnBitmap(
            bitmap = mutable,
            dateTimeText = dateTimeText,
            activityCaption = activityCaption,
            locationLabel = locationLabel,
            position = position,
            style = style
        )
        mutable
    }

    suspend fun saveTimestampedPhotoToGallery(
        context: Context,
        sourceUri: Uri,
        dateTimeText: String,
        activityCaption: String,
        locationLabel: String,
        position: TimestampPosition,
        style: TimestampStyle,
        outputBaseName: String,
        isEn: Boolean = false
    ): Result<LocalImageOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Timestamp Photo" else "Foto Stempel Waktu",
                isEn = isEn,
                initialTotalSteps = 1
            )
            try {
                val rawSize = queryUriMetadata(context, sourceUri).second.coerceAtLeast(0L)
                val decoded = decodeUriBitmap(context, sourceUri, maxSidePx = 2200)
                    ?: error(if (isEn) "Failed to read selected photo." else "Gagal membaca foto yang dipilih.")
                val stamped = decoded.copy(Bitmap.Config.ARGB_8888, true).also {
                    if (it !== decoded) decoded.recycle()
                }
                try {
                    drawTimestampOverlayOnBitmap(
                        bitmap = stamped,
                        dateTimeText = dateTimeText,
                        activityCaption = activityCaption,
                        locationLabel = locationLabel,
                        position = position,
                        style = style
                    )
                    val cacheDir = ensureShareCacheDir(context)
                    val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
                    val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
                    val displayName = "${safeBase}_$suffix.jpg"
                    val cacheFile = File(cacheDir, displayName)
                    FileOutputStream(cacheFile).use { out ->
                        stamped.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    if (!cacheFile.exists() || cacheFile.length() <= 0L) {
                        error(if (isEn) "Failed to write stamped JPG." else "Gagal menyimpan file JPG hasil stempel.")
                    }
                    saveJpgToGalleryPictures(context, displayName, cacheFile)
                    val savedLabel = "Pictures/WaliAsuhCare/$displayName"
                    notifSession.complete(
                        fileName = displayName,
                        savedLocationLabel = savedLabel,
                        previewFile = cacheFile,
                        mimeType = "image/jpeg",
                        extraSummary = PdfMergerHelper.formatFileSize(cacheFile.length())
                    )
                    LocalImageOutputResult(
                        cacheImageFiles = listOf(cacheFile),
                        savedLocationLabel = savedLabel,
                        totalInputBytes = rawSize,
                        totalOutputBytes = cacheFile.length()
                    )
                } finally {
                    stamped.recycle()
                }
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun renderPhotoCollageBitmap(
        context: Context,
        uris: List<Uri>,
        layout: PhotoCollageLayout,
        captions: List<String>,
        addSpacing: Boolean,
        maxCanvasWidth: Int = 1080
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext null
        val bitmaps = uris.take(4).mapNotNull { decodeUriBitmap(context, it, maxSidePx = 1200) }
        if (bitmaps.isEmpty()) return@withContext null
        try {
            buildPhotoCollageBitmap(
                bitmaps = bitmaps,
                layout = layout,
                captions = captions,
                addSpacing = addSpacing,
                canvasWidth = maxCanvasWidth
            )
        } finally {
            bitmaps.forEach { it.recycle() }
        }
    }

    suspend fun savePhotoCollageToGallery(
        context: Context,
        uris: List<Uri>,
        layout: PhotoCollageLayout,
        captions: List<String>,
        addSpacing: Boolean,
        outputBaseName: String,
        isEn: Boolean = false
    ): Result<LocalImageOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            val activeUris = uris.take(4)
            if (activeUris.size < 2) {
                error(if (isEn) "Pick at least 2 photos to combine." else "Pilih minimal 2 foto untuk digabung.")
            }
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Photo Collage" else "Kolase Foto",
                isEn = isEn,
                initialTotalSteps = activeUris.size
            )
            try {
                val totalIn = activeUris.sumOf { queryUriMetadata(context, it).second.coerceAtLeast(0L) }
                val bitmaps = activeUris.mapNotNull { decodeUriBitmap(context, it, maxSidePx = 1600) }
                if (bitmaps.size < 2) {
                    bitmaps.forEach { it.recycle() }
                    error(if (isEn) "Unable to decode selected photos." else "Foto yang dipilih tidak dapat diproses.")
                }
                val collage = try {
                    buildPhotoCollageBitmap(
                        bitmaps = bitmaps,
                        layout = layout,
                        captions = captions,
                        addSpacing = addSpacing,
                        canvasWidth = 1800
                    )
                } finally {
                    bitmaps.forEach { it.recycle() }
                }
                try {
                    val cacheDir = ensureShareCacheDir(context)
                    val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
                    val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
                    val displayName = "${safeBase}_$suffix.jpg"
                    val cacheFile = File(cacheDir, displayName)
                    FileOutputStream(cacheFile).use { out ->
                        collage.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    saveJpgToGalleryPictures(context, displayName, cacheFile)
                    val savedLabel = "Pictures/WaliAsuhCare/$displayName"
                    notifSession.complete(
                        fileName = displayName,
                        savedLocationLabel = savedLabel,
                        previewFile = cacheFile,
                        mimeType = "image/jpeg",
                        extraSummary = PdfMergerHelper.formatFileSize(cacheFile.length())
                    )
                    LocalImageOutputResult(
                        cacheImageFiles = listOf(cacheFile),
                        savedLocationLabel = savedLabel,
                        totalInputBytes = totalIn,
                        totalOutputBytes = cacheFile.length()
                    )
                } finally {
                    collage.recycle()
                }
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun compressImagesBatchToGallery(
        context: Context,
        items: List<LocalImageSourceItem>,
        preset: ImageCompressionPreset,
        outputBaseName: String,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<LocalImageOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (items.isEmpty()) {
                error(if (isEn) "Select at least 1 photo first." else "Pilih minimal 1 foto terlebih dahulu.")
            }
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Compress Photos" else "Kompres Foto",
                isEn = isEn,
                initialTotalSteps = items.size
            )
            try {
                val cacheDir = ensureShareCacheDir(context)
                val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
                val stamp = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
                val outFiles = mutableListOf<File>()
                var totalIn = 0L
                var totalOut = 0L

                items.forEachIndexed { idx, item ->
                    val itemSize = if (item.sizeBytes > 0L) {
                        item.sizeBytes
                    } else {
                        queryUriMetadata(context, item.uri).second.coerceAtLeast(0L)
                    }
                    totalIn += itemSize

                    val bmp = decodeUriBitmap(context, item.uri, maxSidePx = preset.maxSidePx)
                    if (bmp != null) {
                        try {
                            val fileName = if (items.size == 1) {
                                "${safeBase}_$stamp.jpg"
                            } else {
                                "${safeBase}_${idx + 1}_$stamp.jpg"
                            }
                            val cacheFile = File(cacheDir, fileName)
                            FileOutputStream(cacheFile).use { out ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, preset.jpegQuality, out)
                            }
                            if (cacheFile.exists() && cacheFile.length() > 0L) {
                                saveJpgToGalleryPictures(context, fileName, cacheFile)
                                outFiles.add(cacheFile)
                                totalOut += cacheFile.length()
                            }
                        } finally {
                            bmp.recycle()
                        }
                    }
                    onProgress(idx + 1, items.size)
                    notifSession.updateProgress(idx + 1, items.size, if (isEn) "photos" else "foto")
                }

                if (outFiles.isEmpty()) {
                    error(if (isEn) "Failed to compress selected photos." else "Gagal mengompres foto yang dipilih.")
                }
                val savedLabel = "Pictures/WaliAsuhCare (${outFiles.size} JPG)"
                notifSession.complete(
                    fileName = if (outFiles.size == 1) outFiles.first().name else "${safeBase}_$stamp (${outFiles.size} JPG)",
                    savedLocationLabel = savedLabel,
                    previewFile = outFiles.firstOrNull(),
                    mimeType = "image/jpeg",
                    extraSummary = PdfMergerHelper.formatFileSize(totalOut)
                )
                LocalImageOutputResult(
                    cacheImageFiles = outFiles,
                    savedLocationLabel = savedLabel,
                    totalInputBytes = totalIn,
                    totalOutputBytes = totalOut
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun extractTextFromImageUri(
        context: Context,
        uri: Uri,
        isEn: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = decodeUriBitmap(context, uri, maxSidePx = 2200)
                ?: error(if (isEn) "Unable to read selected image." else "Gagal membaca gambar yang dipilih.")
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                val inputImage = InputImage.fromBitmap(bmp, 0)
                val visionText = recognizer.process(inputImage).awaitResult()
                visionText.text.trim()
            } finally {
                recognizer.close()
                bmp.recycle()
            }
        }
    }

    suspend fun decodeBarcodeFromImageUri(
        context: Context,
        uri: Uri,
        isEn: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = decodeUriBitmap(context, uri, maxSidePx = 1800)
                ?: error(if (isEn) "Unable to read selected image." else "Gagal membaca gambar yang dipilih.")
            val options = BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A
                )
                .build()
            val scanner = BarcodeScanning.getClient(options)
            try {
                val inputImage = InputImage.fromBitmap(bmp, 0)
                val barcodes = scanner.process(inputImage).awaitResult()
                val raw = barcodes.firstNotNullOfOrNull { it.rawValue?.trim()?.takeIf { v -> v.isNotEmpty() } }
                raw ?: error(
                    if (isEn) "No QR or barcode found in this image." else "Tidak ditemukan QR Code atau Barcode pada foto ini."
                )
            } finally {
                scanner.close()
                bmp.recycle()
            }
        }
    }

    fun generateQrBitmap(
        content: String,
        caption: String = "",
        sizePx: Int = 840
    ): Bitmap? {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2
            )
            val bitMatrix = QRCodeWriter().encode(trimmed, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val w = bitMatrix.width
            val h = bitMatrix.height
            val cleanCaption = caption.trim()
            val footerHeight = if (cleanCaption.isNotEmpty()) 110 else 28
            val totalH = h + footerHeight
            val bitmap = Bitmap.createBitmap(w, totalH, Bitmap.Config.ARGB_8888)
            val pixels = IntArray(w * h)
            val darkInk = Color.parseColor("#0F172A")
            for (y in 0 until h) {
                val rowOffset = y * w
                for (x in 0 until w) {
                    pixels[rowOffset + x] = if (bitMatrix.get(x, y)) darkInk else Color.WHITE
                }
            }
            bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
            val canvas = Canvas(bitmap)
            val bgPaint = Paint().apply { color = Color.WHITE }
            canvas.drawRect(0f, h.toFloat(), w.toFloat(), totalH.toFloat(), bgPaint)
            if (cleanCaption.isNotEmpty()) {
                val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = darkInk
                    textSize = 36f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val truncated = if (cleanCaption.length > 42) "${cleanCaption.take(39)}..." else cleanCaption
                canvas.drawText(truncated, w / 2f, h + 64f, textPaint)
            }
            bitmap
        }.getOrNull()
    }

    suspend fun saveQrBitmapToGallery(
        context: Context,
        content: String,
        caption: String,
        outputBaseName: String,
        isEn: Boolean = false
    ): Result<LocalImageOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = generateQrBitmap(content = content, caption = caption, sizePx = 960)
                ?: error(if (isEn) "Enter text or URL to generate QR." else "Masukkan teks atau tautan untuk membuat QR.")
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "QR Code Image" else "Gambar QR Code",
                isEn = isEn,
                initialTotalSteps = 1
            )
            try {
                try {
                    val cacheDir = ensureShareCacheDir(context)
                    val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
                    val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
                    val displayName = "${safeBase}_$suffix.jpg"
                    val cacheFile = File(cacheDir, displayName)
                    FileOutputStream(cacheFile).use { out ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                    }
                    saveJpgToGalleryPictures(context, displayName, cacheFile)
                    val savedLabel = "Pictures/WaliAsuhCare/$displayName"
                    notifSession.complete(
                        fileName = displayName,
                        savedLocationLabel = savedLabel,
                        previewFile = cacheFile,
                        mimeType = "image/jpeg",
                        extraSummary = PdfMergerHelper.formatFileSize(cacheFile.length())
                    )
                    LocalImageOutputResult(
                        cacheImageFiles = listOf(cacheFile),
                        savedLocationLabel = savedLabel,
                        totalInputBytes = 0L,
                        totalOutputBytes = cacheFile.length()
                    )
                } finally {
                    bmp.recycle()
                }
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    fun calculateExactAge(
        birthYear: Int,
        birthMonth1To12: Int,
        birthDay: Int,
        refYear: Int? = null,
        refMonth1To12: Int? = null,
        refDay: Int? = null
    ): Result<AgeCalculationResult> = runCatching {
        require(birthYear in 1900..2100) { "Tahun lahir tidak valid" }
        require(birthMonth1To12 in 1..12) { "Bulan lahir tidak valid" }
        val maxDayInBirthMonth = Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, birthYear)
            set(Calendar.MONTH, birthMonth1To12 - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
        require(birthDay in 1..maxDayInBirthMonth) { "Tanggal lahir tidak valid untuk bulan tersebut" }

        val refCal = Calendar.getInstance().apply {
            if (refYear != null && refMonth1To12 != null && refDay != null) {
                set(refYear, refMonth1To12 - 1, refDay)
            }
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val birthCal = Calendar.getInstance().apply {
            set(birthYear, birthMonth1To12 - 1, birthDay, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        require(!birthCal.after(refCal)) { "Tanggal lahir tidak boleh melebihi hari ini" }

        val rYear = refCal.get(Calendar.YEAR)
        val rMonth = refCal.get(Calendar.MONTH) + 1
        val rDay = refCal.get(Calendar.DAY_OF_MONTH)

        var years = rYear - birthYear
        var months = rMonth - birthMonth1To12
        var days = rDay - birthDay

        if (days < 0) {
            months -= 1
            val prevMonthCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, rYear)
                set(Calendar.MONTH, rMonth - 1)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -1)
            }
            days += prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        val totalDaysLived = ((refCal.timeInMillis - birthCal.timeInMillis) / (24L * 60L * 60L * 1000L)).coerceAtLeast(0L)

        val nextBirthday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.YEAR, rYear)
            set(Calendar.MONTH, birthMonth1To12 - 1)
            val maxD = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, birthDay.coerceAtMost(maxD))
            if (before(refCal)) {
                add(Calendar.YEAR, 1)
                val nextMax = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, birthDay.coerceAtMost(nextMax))
            }
        }
        val daysToBday = ((nextBirthday.timeInMillis - refCal.timeInMillis) / (24L * 60L * 60L * 1000L)).coerceAtLeast(0L)

        val (stageId, stageEn) = when {
            years < 6 -> "Usia Balita / PAUD" to "Early Childhood / Preschool"
            years in 6..12 -> "Rentang Usia SD" to "Elementary School Age"
            years in 13..15 -> "Rentang Usia SMP" to "Junior High School Age"
            years in 16..18 -> "Rentang Usia SMA" to "Senior High School Age"
            else -> "Usia Dewasa" to "Adult"
        }

        AgeCalculationResult(
            years = years,
            months = months,
            days = days,
            totalDaysLived = totalDaysLived,
            daysUntilNextBirthday = daysToBday,
            schoolStageSuggestionId = stageId,
            schoolStageSuggestionEn = stageEn
        )
    }

    fun calculateBmi(weightKg: Float, heightCm: Float): Result<BmiCalculationResult> = runCatching {
        require(weightKg > 0f && weightKg <= 400f) { "Berat badan harus antara 1 - 400 kg" }
        require(heightCm in 40f..250f) { "Tinggi badan harus antara 40 - 250 cm" }
        val heightM = heightCm / 100f
        val bmi = weightKg / (heightM * heightM)

        val category = when {
            bmi < 18.5f -> BmiCategory.UNDERWEIGHT
            bmi < 25.0f -> BmiCategory.NORMAL
            bmi < 30.0f -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESE
        }

        val (labelId, labelEn, guideId, guideEn) = when (category) {
            BmiCategory.UNDERWEIGHT -> arrayOf(
                "Berat Kurang",
                "Underweight",
                "Perhatikan kecukupan gizi & porsi makan harian, konsultasikan ke petugas kesehatan bila perlu.",
                "Monitor daily nutrition and portion intake; consult school health staff if needed."
            )
            BmiCategory.NORMAL -> arrayOf(
                "Normal / Ideal",
                "Normal / Healthy",
                "Pertahankan pola makan seimbang, istirahat cukup, dan aktivitas fisik rutin.",
                "Maintain balanced meals, adequate sleep, and regular physical activity."
            )
            BmiCategory.OVERWEIGHT -> arrayOf(
                "Berat Berlebih",
                "Overweight",
                "Kurangi minuman manis/camilan berlebih serta tingkatkan aktivitas olahraga anak.",
                "Limit sugary snacks/drinks and encourage daily physical exercise."
            )
            BmiCategory.OBESE -> arrayOf(
                "Perlu Perhatian (Obesitas)",
                "Needs Attention (Obese)",
                "Disarankan pendampingan pola makan bertahap & konsultasi rutin bersama petugas kesehatan.",
                "Gradual meal planning and consultation with healthcare staff are recommended."
            )
        }

        BmiCalculationResult(
            bmiValue = bmi,
            category = category,
            categoryLabelId = labelId,
            categoryLabelEn = labelEn,
            guidanceId = guideId,
            guidanceEn = guideEn
        )
    }

    fun copyPlainTextToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun sharePlainText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun drawTimestampOverlayOnBitmap(
        bitmap: Bitmap,
        dateTimeText: String,
        activityCaption: String,
        locationLabel: String,
        position: TimestampPosition,
        style: TimestampStyle
    ) {
        val canvas = Canvas(bitmap)
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val minDim = minOf(w, h)
        val outerPad = (minDim * 0.032f).coerceIn(16f, 56f)
        val innerPadH = (minDim * 0.026f).coerceIn(14f, 44f)
        val innerPadV = (minDim * 0.018f).coerceIn(10f, 32f)

        val lines = buildList {
            if (dateTimeText.isNotBlank()) add(dateTimeText.trim())
            if (activityCaption.isNotBlank()) add(activityCaption.trim())
            if (locationLabel.isNotBlank()) add(locationLabel.trim())
        }
        if (lines.isEmpty()) return

        val titleSize = (minDim * 0.034f).coerceIn(22f, 54f)
        val subSize = (minDim * 0.026f).coerceIn(17f, 40f)
        val primaryTextColor = if (style == TimestampStyle.DARK_BADGE) Color.WHITE else Color.parseColor("#0F172A")
        val secondaryTextColor = if (style == TimestampStyle.DARK_BADGE) Color.parseColor("#E2E8F0") else Color.parseColor("#334155")
        val bgColor = if (style == TimestampStyle.DARK_BADGE) Color.argb(190, 15, 23, 42) else Color.argb(228, 255, 255, 255)
        val accentColor = Color.parseColor("#14B8A6")

        val maxBadgeContentW = ((w - outerPad * 2f - innerPadH * 2f) * 0.86f).toInt().coerceAtLeast(180)
        val lineLayouts = lines.mapIndexed { idx, line ->
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (idx == 0) primaryTextColor else secondaryTextColor
                textSize = if (idx == 0) titleSize else subSize
                typeface = Typeface.create(Typeface.DEFAULT, if (idx == 0) Typeface.BOLD else Typeface.NORMAL)
            }
            StaticLayout.Builder.obtain(line, 0, line.length, paint, maxBadgeContentW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
        }

        val contentW = lineLayouts.maxOf { layout ->
            var maxLine = 0f
            for (i in 0 until layout.lineCount) {
                maxLine = max(maxLine, layout.getLineWidth(i))
            }
            maxLine
        }
        val lineGap = (minDim * 0.006f).coerceIn(4f, 12f)
        val contentH = lineLayouts.sumOf { it.height } + (lineLayouts.size - 1) * lineGap

        val accentBarW = (minDim * 0.008f).coerceIn(5f, 12f)
        val badgeW = contentW + innerPadH * 2f + accentBarW + 10f
        val badgeH = contentH + innerPadV * 2f

        val left = when (position) {
            TimestampPosition.BOTTOM_LEFT, TimestampPosition.TOP_LEFT -> outerPad
            TimestampPosition.BOTTOM_RIGHT -> (w - outerPad - badgeW).coerceAtLeast(outerPad)
        }
        val top = when (position) {
            TimestampPosition.TOP_LEFT -> outerPad
            TimestampPosition.BOTTOM_LEFT, TimestampPosition.BOTTOM_RIGHT -> (h - outerPad - badgeH).coerceAtLeast(outerPad)
        }

        val radius = (minDim * 0.018f).coerceIn(10f, 26f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.drawRoundRect(RectF(left, top, left + badgeW, top + badgeH), radius, radius, bgPaint)

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(
            RectF(left + innerPadH * 0.55f, top + innerPadV, left + innerPadH * 0.55f + accentBarW, top + badgeH - innerPadV),
            accentBarW / 2f,
            accentBarW / 2f,
            accentPaint
        )

        var curY = top + innerPadV
        val textX = left + innerPadH * 0.55f + accentBarW + 12f
        lineLayouts.forEach { layout ->
            canvas.save()
            canvas.translate(textX, curY)
            layout.draw(canvas)
            canvas.restore()
            curY += layout.height + lineGap
        }
    }

    private fun buildPhotoCollageBitmap(
        bitmaps: List<Bitmap>,
        layout: PhotoCollageLayout,
        captions: List<String>,
        addSpacing: Boolean,
        canvasWidth: Int
    ): Bitmap {
        val gap = if (addSpacing) (canvasWidth * 0.022f).roundToInt().coerceAtLeast(14) else 4
        val activeBitmaps = when (layout) {
            PhotoCollageLayout.STACK_VERTICAL_2, PhotoCollageLayout.SIDE_BY_SIDE_2 -> bitmaps.take(2)
            PhotoCollageLayout.GRID_2X2 -> bitmaps.take(4)
        }

        val slotRects = mutableListOf<RectF>()
        val canvasHeight: Int

        when (layout) {
            PhotoCollageLayout.STACK_VERTICAL_2 -> {
                val innerW = (canvasWidth - gap * 2).toFloat()
                val slotH = (innerW * 0.62f).coerceAtLeast(240f)
                canvasHeight = (gap + activeBitmaps.size * slotH + (activeBitmaps.size - 1) * gap + gap).roundToInt()
                activeBitmaps.indices.forEach { idx ->
                    val y = gap + idx * (slotH + gap)
                    slotRects.add(RectF(gap.toFloat(), y, gap + innerW, y + slotH))
                }
            }
            PhotoCollageLayout.SIDE_BY_SIDE_2 -> {
                val slotW = ((canvasWidth - gap * 3) / 2f)
                val slotH = (slotW * 1.18f).coerceAtLeast(260f)
                canvasHeight = (gap * 2 + slotH).roundToInt()
                activeBitmaps.indices.forEach { idx ->
                    val x = gap + idx * (slotW + gap)
                    slotRects.add(RectF(x, gap.toFloat(), x + slotW, gap + slotH))
                }
            }
            PhotoCollageLayout.GRID_2X2 -> {
                val slotW = ((canvasWidth - gap * 3) / 2f)
                val slotH = (slotW * 0.85f).coerceAtLeast(220f)
                val rows = if (activeBitmaps.size > 2) 2 else 1
                canvasHeight = (gap + rows * slotH + (rows - 1) * gap + gap).roundToInt()
                activeBitmaps.indices.forEach { idx ->
                    val col = idx % 2
                    val row = idx / 2
                    val x = gap + col * (slotW + gap)
                    val y = gap + row * (slotH + gap)
                    slotRects.add(RectF(x, y, x + slotW, y + slotH))
                }
            }
        }

        val out = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)

        val cellBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") }
        val cellBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val captionBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(195, 15, 23, 42) }
        val captionTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (canvasWidth * 0.025f).coerceIn(18f, 38f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        activeBitmaps.forEachIndexed { idx, bmp ->
            val rect = slotRects[idx]
            canvas.drawRoundRect(rect, 14f, 14f, cellBgPaint)
            val pad = 6f
            val availW = (rect.width() - pad * 2).coerceAtLeast(20f)
            val availH = (rect.height() - pad * 2).coerceAtLeast(20f)
            val fitScale = minOf(availW / bmp.width.toFloat(), availH / bmp.height.toFloat())
            val drawW = bmp.width * fitScale
            val drawH = bmp.height * fitScale
            val left = rect.left + (rect.width() - drawW) / 2f
            val top = rect.top + (rect.height() - drawH) / 2f
            canvas.drawBitmap(bmp, null, RectF(left, top, left + drawW, top + drawH), bmpPaint)
            canvas.drawRoundRect(rect, 14f, 14f, cellBorderPaint)

            val label = captions.getOrNull(idx)?.trim().orEmpty()
            if (label.isNotEmpty()) {
                val tw = captionTextPaint.measureText(label)
                val pillW = (tw + 28f).coerceAtMost(rect.width() - 20f)
                val pillH = captionTextPaint.textSize + 18f
                val px = rect.left + 12f
                val py = rect.bottom - pillH - 12f
                canvas.drawRoundRect(RectF(px, py, px + pillW, py + pillH), 10f, 10f, captionBgPaint)
                canvas.drawText(label, px + 14f, py + pillH - 13f, captionTextPaint)
            }
        }
        return out
    }

    private fun ensureShareCacheDir(context: Context): File =
        File(context.cacheDir, SHARE_CACHE_DIR).apply { if (!exists()) mkdirs() }

    private fun saveJpgToGalleryPictures(
        context: Context,
        displayName: String,
        sourceImg: File
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
        ) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WaliAsuhCare")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("MediaStore Images insert failed")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    sourceImg.inputStream().use { input -> input.copyTo(out) }
                } ?: error("Cannot open Pictures stream")
                resolver.update(
                    uri,
                    ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                    null,
                    null
                )
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
        } else {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir,
                "WaliAsuhCare"
            ).apply { if (!exists()) mkdirs() }
            val dest = File(dir, displayName)
            sourceImg.copyTo(dest, overwrite = true)
        }
    }

    private fun decodeUriBitmap(context: Context, uri: Uri, maxSidePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var inSample = 1
        while ((bounds.outWidth / inSample) > maxSidePx * 2 || (bounds.outHeight / inSample) > maxSidePx * 2) {
            inSample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = inSample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return null
        val rotDeg = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                when (ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)
        val rotated = if (rotDeg != 0f) {
            val m = Matrix().apply { postRotate(rotDeg) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }
        val curMax = max(rotated.width, rotated.height)
        if (curMax <= maxSidePx) return rotated
        val scale = maxSidePx.toFloat() / curMax.toFloat()
        val tw = (rotated.width * scale).roundToInt().coerceAtLeast(1)
        val th = (rotated.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(rotated, tw, th, true).also {
            if (it !== rotated) rotated.recycle()
        }
    }

    private fun queryUriMetadata(context: Context, uri: Uri): Pair<String?, Long> {
        var name: String? = null
        var size = 0L
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { res ->
            if (cont.isActive) cont.resume(res)
        }
        addOnFailureListener { err ->
            if (cont.isActive) cont.resumeWithException(err)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.cancel()
        }
    }
}
