package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.DashboardBannerItem
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.data.remote.pocketbase.PocketBaseConfig
import com.example.data.remote.pocketbase.PocketBaseIdCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

object TabunganProofHelper {
    private const val PROOF_DIR = "tabungan_proofs"
    private const val MAX_DIMENSION_PX = 1080
    private const val JPEG_QUALITY = 80

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun createTempCameraImageUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, PROOF_DIR).apply { if (!exists()) mkdirs() }
        val file = File(dir, "cam_tab_proof_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        return uri to file
    }

    suspend fun compressAndSaveProofPhoto(
        context: Context,
        sourceUri: Uri,
        idHint: Long = System.currentTimeMillis()
    ): File? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return@withContext null

            var inSample = 1
            while ((srcW / inSample) > MAX_DIMENSION_PX * 2 || (srcH / inSample) > MAX_DIMENSION_PX * 2) {
                inSample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val rotationDeg = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val rotated = if (rotationDeg != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDeg) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val maxSide = max(rotated.width, rotated.height)
            val finalBmp = if (maxSide > MAX_DIMENSION_PX) {
                val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
                val newW = (rotated.width * scale).roundToInt().coerceAtLeast(1)
                val newH = (rotated.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(rotated, newW, newH, true).also {
                    if (it !== rotated) rotated.recycle()
                }
            } else {
                rotated
            }

            val outDir = File(context.filesDir, PROOF_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(outDir, "tab_proof_${idHint}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                finalBmp.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            finalBmp.recycle()
            outFile
        } catch (_: Exception) {
            null
        }
    }

    fun deleteLocalProofFile(path: String) {
        if (path.isBlank()) return
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }

    fun resolveRemoteUrls(context: Context, tx: TabunganTransaction): List<String> {
        if (TabunganHelper.isProofExpired(tx)) return emptyList()
        val list = mutableListOf<String>()
        if (tx.proofPhotoUrl.isNotBlank()) list.add(tx.proofPhotoUrl.trim())
        if (tx.proofPhotoFallbackUrl.isNotBlank()) list.add(tx.proofPhotoFallbackUrl.trim())
        val filename = tx.pbFilename.trim()
        if (filename.isNotBlank()) {
            val colId = tx.pbCollectionId.trim().ifBlank { "tabungan_transactions" }
            val safeId = if (tx.id > 0L) tx.id else PocketBaseIdCodec.stablePositiveHash(
                "tab_tx:${tx.schoolId}:${tx.ownerWaliUsername}:${tx.studentId}:${tx.createdAt}"
            )
            val pbId = PocketBaseIdCodec.toPbId(safeId)
            val baseUrl = PocketBaseConfig.getBaseUrl(context).trim().trimEnd('/')
            val cdn = DashboardBannerItem.buildR2CdnUrl(colId, pbId, filename)
            if (cdn.isNotBlank()) list.add(cdn)
            if (baseUrl.startsWith("http")) {
                val pbApi = DashboardBannerItem.buildPbApiFileUrl(baseUrl, colId, pbId, filename)
                if (pbApi.isNotBlank()) list.add(pbApi)
            }
        }
        return list.filter { it.startsWith("http", ignoreCase = true) }.distinct()
    }

    fun resolvePhotoModel(context: Context, tx: TabunganTransaction): Any? {
        if (TabunganHelper.isProofExpired(tx)) return null
        if (tx.proofPhotoLocalPath.isNotBlank()) {
            val localFile = File(tx.proofPhotoLocalPath)
            if (localFile.exists() && localFile.length() > 0L) {
                return localFile
            }
        }
        return resolveRemoteUrls(context, tx).firstOrNull()
    }

    suspend fun resolveOrFetchProofFile(context: Context, tx: TabunganTransaction): File? = withContext(Dispatchers.IO) {
        if (TabunganHelper.isProofExpired(tx)) return@withContext null
        if (tx.proofPhotoLocalPath.isNotBlank()) {
            val f = File(tx.proofPhotoLocalPath)
            if (f.exists() && f.length() > 0L) return@withContext f
        }
        val candidates = resolveRemoteUrls(context, tx)
        if (candidates.isEmpty()) return@withContext null

        val dir = File(context.cacheDir, PROOF_DIR).apply { if (!exists()) mkdirs() }
        val dest = File(dir, "remote_tab_proof_${tx.id}.jpg")
        for (url in candidates) {
            val ok = runCatching {
                val req = Request.Builder().url(url).get().build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val bytes = resp.body?.bytes() ?: error("Empty body")
                    dest.writeBytes(bytes)
                }
                dest.exists() && dest.length() > 0L
            }.getOrDefault(false)
            if (ok) return@withContext dest
        }
        null
    }

    /**
     * Merangkai foto bukti (bila ada) dengan kartu struk transaksi yang rapi agar saat dikirim
     * ke WhatsApp Orang Tua otomatis masuk ke Galeri HP Orang Tua dengan data lengkap.
     */
    suspend fun buildShareableReceiptImage(
        context: Context,
        tx: TabunganTransaction,
        currentBalance: Long,
        schoolName: String,
        isEn: Boolean = false
    ): File? = withContext(Dispatchers.IO) {
        try {
            val sourceFile = resolveOrFetchProofFile(context, tx)
            val sourceBmp = sourceFile?.let { BitmapFactory.decodeFile(it.absolutePath) }

            val targetWidth = 1080
            val photoHeight = if (sourceBmp != null && sourceBmp.width > 0) {
                ((sourceBmp.height.toFloat() / sourceBmp.width.toFloat()) * targetWidth).roundToInt().coerceIn(480, 1280)
            } else {
                0
            }
            val footerHeight = if (photoHeight > 0) 340 else 420
            val totalHeight = photoHeight + footerHeight

            val outBmp = Bitmap.createBitmap(targetWidth, totalHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outBmp)
            canvas.drawColor(Color.WHITE)

            if (sourceBmp != null && photoHeight > 0) {
                val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                val destRect = Rect(0, 0, targetWidth, photoHeight)
                canvas.drawBitmap(sourceBmp, null, destRect, bmpPaint)
                sourceBmp.recycle()
            }

            val footerTop = photoHeight.toFloat()
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F3D34")
            }
            canvas.drawRect(RectF(0f, footerTop, targetWidth.toFloat(), totalHeight.toFloat()), footerPaint)

            val isIncome = TabunganHelper.isIncome(tx.transactionType)
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isIncome) Color.parseColor("#10B981") else Color.parseColor("#EF4444")
            }
            canvas.drawRect(RectF(0f, footerTop, targetWidth.toFloat(), footerTop + 12f), accentPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FDE68A")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 37f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 27f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 23f
            }

            val cleanSchool = schoolName.ifBlank { "Wali Asuh Care" }
            val sign = if (isIncome) "+" else "-"
            val headerTitle = if (isEn) {
                if (isIncome) "SAVINGS DEPOSIT PROOF • $cleanSchool" else "SAVINGS EXPENSE PROOF • $cleanSchool"
            } else {
                if (isIncome) "BUKTI TITIP MASUK TABUNGAN • $cleanSchool" else "BUKTI PENGELUARAN TABUNGAN • $cleanSchool"
            }
            val purposeText = tx.title.ifBlank {
                if (isIncome) "Titip Uang Saku" else "Pengeluaran Kebutuhan"
            }
            val dateText = DateUtils.formatFullDate(tx.transactionDate)
            val balanceText = TabunganHelper.formatRupiah(currentBalance)
            val retentionNote = if (photoHeight > 0) {
                if (isEn) "Photo stored max 6 months (180 days)" else "Foto bukti disimpan maks. 6 bulan (180 hari)"
            } else {
                if (isEn) "Digital Savings Receipt" else "Struk Digital Tabungan Anak Asuh"
            }

            canvas.drawText(headerTitle.take(58), 40f, footerTop + 56f, titlePaint)
            canvas.drawText("${tx.studentName}  ($sign${TabunganHelper.formatRupiah(tx.amount)})".take(45), 40f, footerTop + 114f, mainPaint)
            canvas.drawText("${if (isEn) "Purpose" else "Keperluan"}: $purposeText".take(54), 40f, footerTop + 168f, subPaint)
            if (tx.notes.isNotBlank() && photoHeight == 0) {
                canvas.drawText("${if (isEn) "Notes" else "Catatan"}: ${tx.notes}".take(54), 40f, footerTop + 218f, subPaint)
                canvas.drawText("${if (isEn) "Current Balance" else "Saldo Saat Ini"}: $balanceText • $dateText".take(58), 40f, footerTop + 268f, subPaint)
                canvas.drawText("${if (isEn) "Wali Asuh" else "Dicatat oleh"}: ${tx.ownerWaliName} • $retentionNote", 40f, footerTop + 328f, notePaint)
            } else {
                canvas.drawText("${if (isEn) "Current Balance" else "Saldo Saat Ini"}: $balanceText • $dateText".take(58), 40f, footerTop + 220f, subPaint)
                canvas.drawText("${if (isEn) "Wali Asuh" else "Dicatat oleh"}: ${tx.ownerWaliName} • $retentionNote", 40f, footerTop + 278f, notePaint)
            }

            val outDir = File(context.cacheDir, PROOF_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(outDir, "wa_tab_receipt_${tx.id}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                outBmp.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            outBmp.recycle()
            outFile
        } catch (_: Exception) {
            null
        }
    }

    fun buildWhatsAppCaption(
        tx: TabunganTransaction,
        currentBalance: Long,
        schoolName: String,
        remotePhotoUrl: String? = null,
        isEn: Boolean = false
    ): String {
        val cleanSchool = schoolName.trim().ifBlank { "Wali Asuh Care" }
        val isIncome = TabunganHelper.isIncome(tx.transactionType)
        val dateStr = DateUtils.formatFullDate(tx.transactionDate)
        val amountStr = TabunganHelper.formatRupiah(tx.amount)
        val balanceStr = TabunganHelper.formatRupiah(currentBalance)
        val hasProof = TabunganHelper.isProofActive(tx)

        return if (isEn) {
            buildString {
                appendLine(if (isIncome) "💰 *SAVINGS DEPOSIT RECEIPT*" else "🧾 *SAVINGS EXPENSE PROOF*")
                appendLine("*$cleanSchool*")
                appendLine("----------------------------------------")
                appendLine("👦 *Student:* ${tx.studentName}${if (tx.studentClass.isNotBlank()) " (${tx.studentClass})" else ""}")
                appendLine("📅 *Date:* $dateStr")
                appendLine("💵 *Amount:* ${if (isIncome) "+$amountStr" else "-$amountStr"}")
                appendLine("📝 *Description:* ${tx.title.ifBlank { "-" }}")
                if (tx.notes.isNotBlank()) appendLine("📌 *Notes:* ${tx.notes}")
                appendLine("💳 *Current Balance:* $balanceStr")
                appendLine("👤 *Caregiver:* ${tx.ownerWaliName}")
                if (!remotePhotoUrl.isNullOrBlank()) {
                    appendLine("🖼️ *Cloud Proof (6 months):* $remotePhotoUrl")
                }
                appendLine("----------------------------------------")
                append(
                    if (hasProof) "_Attached receipt & photo proof auto-saves to WhatsApp Gallery when received._"
                    else "_Digital savings receipt attached._"
                )
            }.trim()
        } else {
            buildString {
                appendLine(if (isIncome) "💰 *BUKTI TITIP MASUK TABUNGAN ANAK ASUH*" else "🧾 *BUKTI PENGELUARAN TABUNGAN ANAK ASUH*")
                appendLine("*$cleanSchool*")
                appendLine("----------------------------------------")
                appendLine("👦 *Nama Anak:* ${tx.studentName}${if (tx.studentClass.isNotBlank()) " (${tx.studentClass})" else ""}")
                appendLine("📅 *Tanggal:* $dateStr")
                appendLine("💵 *Nominal:* ${if (isIncome) "+$amountStr" else "-$amountStr"}")
                appendLine("📝 *Keterangan:* ${tx.title.ifBlank { "-" }}")
                if (tx.notes.isNotBlank()) appendLine("📌 *Catatan:* ${tx.notes}")
                appendLine("💳 *Saldo Saat Ini:* $balanceStr")
                appendLine("👤 *Dicatat oleh:* ${tx.ownerWaliName}")
                if (!remotePhotoUrl.isNullOrBlank()) {
                    appendLine("🖼️ *Link Bukti (aktif 6 bulan):* $remotePhotoUrl")
                }
                appendLine("----------------------------------------")
                append(
                    if (hasProof) "_Struk & bukti foto terlampir otomatis tersimpan di galeri WhatsApp Orang Tua._"
                    else "_Struk digital transaksi tabungan terlampir._"
                )
            }.trim()
        }
    }

    suspend fun shareTransactionToWhatsApp(
        context: Context,
        tx: TabunganTransaction,
        currentBalance: Long,
        schoolName: String,
        parentContactHint: String = "",
        isEn: Boolean = false
    ): Boolean {
        val remoteUrl = resolveRemoteUrls(context, tx).firstOrNull()
        val caption = buildWhatsAppCaption(tx, currentBalance, schoolName, remoteUrl, isEn)
        val receiptImage = buildShareableReceiptImage(context, tx, currentBalance, schoolName, isEn)

        val intent = if (receiptImage != null && receiptImage.exists()) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", receiptImage)
            Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, caption)
            }
        }

        val waPhone = SavingProofPhotoHelper.normalizeIndonesianPhoneForWhatsApp(parentContactHint)
        val pm = context.packageManager
        val waPackage = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { pkg ->
            runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
        }

        return withContext(Dispatchers.Main) {
            try {
                if (waPackage != null) {
                    val directIntent = Intent(intent).apply {
                        setPackage(waPackage)
                        if (waPhone != null) {
                            putExtra("jid", "$waPhone@s.whatsapp.net")
                        }
                    }
                    runCatching {
                        context.startActivity(directIntent)
                        return@withContext true
                    }
                }
                context.startActivity(
                    Intent.createChooser(
                        intent,
                        if (isEn) "Send Transaction Proof via WhatsApp" else "Kirim Bukti ke WhatsApp Orang Tua"
                    )
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    /**
     * Menyimpan struk / foto bukti ke Galeri perangkat tanpa deklarasi izin penyimpanan sensitif:
     * menggunakan Scoped Storage MediaStore (API 29+) atau app-scoped external Pictures fallback (API 24-28).
     */
    suspend fun saveTransactionProofToGallery(
        context: Context,
        tx: TabunganTransaction,
        currentBalance: Long,
        schoolName: String,
        isEn: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        val imageFile = buildShareableReceiptImage(context, tx, currentBalance, schoolName, isEn)
            ?: return@withContext false
        val safeName = tx.studentName.replace(Regex("[^A-Za-z0-9]"), "_").take(20).ifBlank { "Santri" }
        val displayName = "Bukti_Tabungan_${safeName}_${tx.id}.jpg"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
        ) {
            val savedMediaStore = runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WaliAsuhCare")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore insert returned null")
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        imageFile.inputStream().use { input -> input.copyTo(out) }
                    } ?: error("Cannot open MediaStore stream")
                    val clearPending = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                    resolver.update(uri, clearPending, null, null)
                    true
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw e
                }
            }.getOrNull()
            if (savedMediaStore == true) return@withContext true
        }

        // App-scoped fallback pada API 24-28 (tanpa WRITE_EXTERNAL_STORAGE)
        return@withContext runCatching {
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
            val galleryDir = File(baseDir, "WaliAsuhCare").apply { mkdirs() }
            val dest = File(galleryDir, displayName)
            imageFile.copyTo(dest, overwrite = true)
            dest.exists() && dest.length() > 0L
        }.getOrDefault(false)
    }
}
