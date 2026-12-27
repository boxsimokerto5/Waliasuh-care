package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.R
import com.example.data.model.KesepakatanBab
import com.example.data.model.KesepakatanBersamaHelper
import com.example.data.model.KesepakatanCategory
import com.example.data.model.KesepakatanClause
import com.example.data.model.SchoolProfile
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class KesepakatanPdfOptions(
    val includeRevisionHistory: Boolean = false,
    val includeSignatureBlock: Boolean = true
)

object KesepakatanPdfHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 35f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2f
    private const val FOOTER_LIMIT_Y = PAGE_HEIGHT - 48f

    private const val UNIT_TITLE_ID = "KESEKRETARIATAN & TATA TERTIB PENGASUHAN"
    private const val UNIT_TITLE_EN = "CAREGIVER GOVERNANCE & JOINT AGREEMENTS"

    fun generateKesepakatanRecapPdf(
        context: Context,
        categories: List<KesepakatanCategory>,
        schoolProfile: SchoolProfile = SchoolProfile(),
        signerName: String = "",
        singleCategoryTitle: String? = null,
        options: KesepakatanPdfOptions = KesepakatanPdfOptions()
    ): File? {
        if (categories.isEmpty()) return null
        return try {
            val lang = AppLanguageManager.getLanguage(context)
            val localizedContext = AppLanguageManager.createLocalizedContext(context, lang)
            val isEn = lang == AppLanguage.ENGLISH
            val disclaimerText = localizedContext.getString(R.string.disclaimer_pdf_footer)

            val document = PdfDocument()
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            val isSingleCategory = categories.size == 1 && !singleCategoryTitle.isNullOrBlank()
            val documentTitle = when {
                isSingleCategory && isEn -> "JOINT AGREEMENT DOCUMENT"
                isSingleCategory -> "DOKUMEN KESEPAKATAN BERSAMA"
                isEn -> "JOINT AGREEMENTS RECAPITULATION"
                else -> "REKAPITULASI KESEPAKATAN BERSAMA"
            }

            fun finishCurrentPageWithFooter() {
                drawPageFooter(
                    canvas = canvas,
                    paint = paint,
                    pageNumber = pageNumber,
                    schoolProfile = schoolProfile,
                    disclaimerText = disclaimerText,
                    isEn = isEn
                )
                document.finishPage(page)
            }

            fun startNextPage(): Float {
                finishCurrentPageWithFooter()
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas

                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.LEFT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 8.5f
                paint.color = Color.rgb(109, 40, 217)
                val contTitle = if (isSingleCategory) {
                    "${singleCategoryTitle.orEmpty()} (${if (isEn) "Page" else "Halaman"} $pageNumber)"
                } else {
                    "${if (isEn) "Joint Agreements Recap" else "Rekap Kesepakatan Bersama"} (${if (isEn) "Page" else "Halaman"} $pageNumber)"
                }
                canvas.drawText(contTitle, MARGIN_X, 34f, paint)

                paint.textAlign = Paint.Align.RIGHT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(
                    schoolProfile.shortName.ifBlank { schoolProfile.schoolName }.take(40),
                    PAGE_WIDTH - MARGIN_X,
                    34f,
                    paint
                )
                paint.textAlign = Paint.Align.LEFT

                paint.color = Color.rgb(221, 214, 254)
                paint.strokeWidth = 0.8f
                canvas.drawLine(MARGIN_X, 40f, PAGE_WIDTH - MARGIN_X, 40f, paint)
                return 56f
            }

            var currentY = PdfReportGenerator.drawHeader(
                context = context,
                canvas = canvas,
                paint = paint,
                width = PAGE_WIDTH,
                startY = 35f,
                schoolProfile = schoolProfile,
                unitTitle = if (isEn) UNIT_TITLE_EN else UNIT_TITLE_ID
            )

            // Document title & subtitle
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 12.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(documentTitle, PAGE_WIDTH / 2f, currentY, paint)
            currentY += 14f

            if (isSingleCategory) {
                paint.textSize = 10.5f
                paint.color = Color.rgb(109, 40, 217)
                canvas.drawText(singleCategoryTitle!!.trim().uppercase(Locale("id", "ID")), PAGE_WIDTH / 2f, currentY, paint)
                currentY += 13f
            }

            val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", if (isEn) Locale.ENGLISH else Locale("id", "ID"))
            val printedAt = dateFormatter.format(Date())
            val effectiveSigner = signerName.trim().ifBlank {
                schoolProfile.adminName.trim().ifBlank { "Admin Sekolah" }
            }
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            paint.color = Color.rgb(100, 116, 139)
            val printedMeta = if (isEn) {
                "Printed: $printedAt • By: $effectiveSigner"
            } else {
                "Dicetak: $printedAt • Oleh: $effectiveSigner"
            }
            canvas.drawText(printedMeta, PAGE_WIDTH / 2f, currentY, paint)
            paint.textAlign = Paint.Align.LEFT
            currentY += 14f

            // Executive Summary Box
            val totalBabs = categories.sumOf { it.babsCount }
            val totalClauses = categories.sumOf { it.clauses.size }
            val totalPoints = categories.sumOf { it.totalPointsCount }
            val totalRevisions = categories.sumOf { it.totalRevisionsCount }
            val latestUpdate = categories.maxOfOrNull { it.updatedAt } ?: 0L
            val latestUpdateLabel = KesepakatanBersamaHelper.formatShortDate(latestUpdate, isEn)

            val summaryHeight = 46f
            val summaryRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + summaryHeight)
            paint.color = Color.rgb(245, 243, 255)
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(summaryRect, 7f, 7f, paint)
            paint.color = Color.rgb(196, 181, 253)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(summaryRect, 7f, 7f, paint)
            paint.style = Paint.Style.FILL

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 8.8f
            paint.color = Color.rgb(91, 33, 182)
            canvas.drawText(
                if (isEn) "DOCUMENTATION SUMMARY" else "RINGKASAN DOKUMENTASI KESEPAKATAN",
                MARGIN_X + 12f,
                currentY + 15f,
                paint
            )

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.1f
            paint.color = Color.rgb(51, 65, 85)
            val line1 = if (isEn) {
                buildString {
                    append("Categories: ${categories.size}")
                    if (totalBabs > 0) append("  •  Chapters: $totalBabs")
                    append("  •  Articles: $totalClauses")
                    if (totalPoints > 0) append("  •  Points: $totalPoints")
                    append("  •  Revisions: $totalRevisions")
                }
            } else {
                buildString {
                    append("Kategori: ${categories.size}")
                    if (totalBabs > 0) append("  •  BAB: $totalBabs")
                    append("  •  Pasal: $totalClauses")
                    if (totalPoints > 0) append("  •  Poin/Ayat: $totalPoints")
                    append("  •  Revisi: $totalRevisions")
                }
            }
            val line2 = if (isEn) {
                "Latest Update: $latestUpdateLabel   •   Revision Appendix: ${if (options.includeRevisionHistory) "Included" else "Active Articles Only"}"
            } else {
                "Pembaruan Terakhir: $latestUpdateLabel   •   Mode Cetak: ${if (options.includeRevisionHistory) "Pasal + Riwayat Revisi" else "Pasal Aktif Terbaru"}"
            }
            canvas.drawText(line1, MARGIN_X + 12f, currentY + 28f, paint)
            canvas.drawText(line2, MARGIN_X + 12f, currentY + 40f, paint)
            currentY += summaryHeight + 14f

            // Render each category & clauses
            categories.forEachIndexed { catIdx, category ->
                val catTitleText = "${catIdx + 1}. ${category.name.trim()}"
                val catTitleLayout = buildStaticLayout(
                    text = catTitleText,
                    width = (CONTENT_WIDTH - 24f).toInt(),
                    textSize = 10.5f,
                    bold = true,
                    color = Color.rgb(76, 29, 149)
                )
                val catDescLayout = if (category.description.isNotBlank()) {
                    buildStaticLayout(
                        text = category.description.trim(),
                        width = (CONTENT_WIDTH - 24f).toInt(),
                        textSize = 8.4f,
                        bold = false,
                        color = Color.rgb(71, 85, 105)
                    )
                } else {
                    null
                }
                val catBoxHeight = 14f + catTitleLayout.height + (catDescLayout?.height?.plus(4f) ?: 0f) + 18f

                if (currentY + catBoxHeight + 36f > FOOTER_LIMIT_Y) {
                    currentY = startNextPage()
                }

                // Category header card
                val catRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + catBoxHeight)
                paint.color = Color.rgb(248, 247, 255)
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(catRect, 6f, 6f, paint)
                paint.color = Color.rgb(221, 214, 254)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 0.9f
                canvas.drawRoundRect(catRect, 6f, 6f, paint)

                // Left accent bar
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(124, 58, 237)
                canvas.drawRoundRect(
                    RectF(MARGIN_X, currentY, MARGIN_X + 4.5f, currentY + catBoxHeight),
                    3f,
                    3f,
                    paint
                )

                var textCursorY = currentY + 8f
                drawLayout(canvas, catTitleLayout, MARGIN_X + 14f, textCursorY)
                textCursorY += catTitleLayout.height + 3f

                if (catDescLayout != null) {
                    drawLayout(canvas, catDescLayout, MARGIN_X + 14f, textCursorY)
                    textCursorY += catDescLayout.height + 4f
                }

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 7.6f
                paint.color = Color.rgb(100, 116, 139)
                val catMeta = buildString {
                    if (category.babsCount > 0) {
                        append(if (isEn) "${category.babsCount} Chapter(s) • " else "${category.babsCount} BAB • ")
                    }
                    append(if (isEn) "${category.clauses.size} Article(s)" else "${category.clauses.size} Pasal")
                    if (category.totalPointsCount > 0) {
                        append(if (isEn) " • ${category.totalPointsCount} Point(s)" else " • ${category.totalPointsCount} Poin")
                    }
                    val dateLabel = KesepakatanBersamaHelper.formatShortDate(category.updatedAt, isEn)
                    val editor = category.updatedByName.ifBlank { if (isEn) "School Admin" else "Admin Sekolah" }
                    append(if (isEn) " • Updated $dateLabel • $editor" else " • Diperbarui $dateLabel • $editor")
                }
                canvas.drawText(catMeta, MARGIN_X + 14f, textCursorY + 8f, paint)
                currentY += catBoxHeight + 8f

                if (category.clauses.isEmpty() && category.babs.isEmpty()) {
                    if (currentY + 22f > FOOTER_LIMIT_Y) {
                        currentY = startNextPage()
                    }
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                    paint.textSize = 8.5f
                    paint.color = Color.rgb(100, 116, 139)
                    canvas.drawText(
                        if (isEn) "No articles recorded in this category yet." else "Belum ada pasal yang tercatat dalam kategori ini.",
                        MARGIN_X + 12f,
                        currentY + 10f,
                        paint
                    )
                    currentY += 22f
                } else {
                    val groups = KesepakatanBersamaHelper.groupClausesByBab(category)
                    val hasBabs = category.babs.isNotEmpty()
                    var clauseCounter = 0

                    groups.forEach { group ->
                        if (hasBabs) {
                            currentY = drawBabBanner(
                                bab = group.bab,
                                startY = currentY,
                                isEn = isEn,
                                getCanvas = { canvas },
                                getPaint = { paint },
                                onNeedNewPage = { startNextPage() }
                            )
                        }

                        if (group.clauses.isEmpty()) {
                            if (currentY + 18f > FOOTER_LIMIT_Y) {
                                currentY = startNextPage()
                            }
                            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                            paint.textSize = 8.1f
                            paint.color = Color.rgb(148, 163, 184)
                            canvas.drawText(
                                if (isEn) "No articles in this chapter yet." else "Belum ada pasal di dalam BAB ini.",
                                MARGIN_X + 12f,
                                currentY + 9f,
                                paint
                            )
                            currentY += 18f
                        } else {
                            group.clauses.forEach { clause ->
                                currentY = drawClauseBlock(
                                    clause = clause,
                                    clauseIndex = clauseCounter,
                                    startY = currentY,
                                    includeRevisionHistory = options.includeRevisionHistory,
                                    isEn = isEn,
                                    getCanvas = { canvas },
                                    getPaint = { paint },
                                    onNeedNewPage = { startNextPage() }
                                )
                                clauseCounter++
                            }
                        }
                        if (hasBabs) currentY += 6f
                    }
                }

                currentY += 10f
            }

            if (options.includeSignatureBlock) {
                val signatureRequiredHeight = 128f
                if (currentY + signatureRequiredHeight > FOOTER_LIMIT_Y) {
                    currentY = startNextPage()
                }
                drawAgreementDualSignatureBlock(
                    canvas = canvas,
                    paint = paint,
                    startY = currentY + 6f,
                    schoolProfile = schoolProfile,
                    signerName = effectiveSigner,
                    isEn = isEn
                )
            }

            finishCurrentPageWithFooter()

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val scopeSlug = if (isSingleCategory) {
                singleCategoryTitle!!.replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_').take(28)
            } else {
                schoolProfile.tenantCode.replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_').ifBlank { "Sekolah" }
            }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(outputDir, "Rekap_Kesepakatan_${scopeSlug}_$stamp.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawBabBanner(
        bab: KesepakatanBab?,
        startY: Float,
        isEn: Boolean,
        getCanvas: () -> Canvas,
        getPaint: () -> Paint,
        onNeedNewPage: () -> Float
    ): Float {
        var currentY = startY + 4f
        val label = bab?.numberLabel?.trim()?.uppercase(Locale.getDefault())
            ?.ifBlank { if (isEn) "CHAPTER" else "BAB" }
            ?: if (isEn) "GENERAL PROVISIONS" else "KETENTUAN UMUM"
        val title = bab?.title?.trim()?.uppercase(Locale.getDefault()).orEmpty()
        val requiredHeight = if (title.isNotBlank()) 40f else 26f
        if (currentY + requiredHeight + 48f > FOOTER_LIMIT_Y) {
            currentY = onNeedNewPage()
        }
        val canvas = getCanvas()
        val paint = getPaint()

        // Centered official Indonesian regulation BAB header with subtle rule lines
        val boxRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + requiredHeight)
        paint.color = Color.rgb(243, 232, 255)
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(boxRect, 5f, 5f, paint)
        paint.color = Color.rgb(192, 132, 252)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.8f
        canvas.drawRoundRect(boxRect, 5f, 5f, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 9.4f
        paint.color = Color.rgb(88, 28, 135)
        canvas.drawText(label, PAGE_WIDTH / 2f, currentY + 14.5f, paint)
        if (title.isNotBlank()) {
            paint.textSize = 9.1f
            paint.color = Color.rgb(59, 7, 100)
            canvas.drawText(title, PAGE_WIDTH / 2f, currentY + 28.5f, paint)
        }
        paint.textAlign = Paint.Align.LEFT
        return currentY + requiredHeight + 9f
    }

    private fun drawClauseBlock(
        clause: KesepakatanClause,
        clauseIndex: Int,
        startY: Float,
        includeRevisionHistory: Boolean,
        isEn: Boolean,
        getCanvas: () -> Canvas,
        getPaint: () -> Paint,
        onNeedNewPage: () -> Float
    ): Float {
        var currentY = startY
        val clauseInnerX = MARGIN_X + 10f
        val clauseTextWidth = (CONTENT_WIDTH - 20f).toInt()
        val pointLabelWidth = 24f
        val pointTextX = clauseInnerX + pointLabelWidth
        val pointTextWidth = (CONTENT_WIDTH - 20f - pointLabelWidth).toInt()

        val numberLabel = clause.numberLabel.trim().ifBlank {
            if (isEn) "Article ${clauseIndex + 1}" else "Pasal ${clauseIndex + 1}"
        }
        val headerLine = buildString {
            append(numberLabel)
            if (clause.title.isNotBlank()) {
                append(" — ")
                append(clause.title.trim())
            }
        }
        val headerLayout = buildStaticLayout(
            text = headerLine,
            width = clauseTextWidth,
            textSize = 9.4f,
            bold = true,
            color = Color.rgb(15, 23, 42)
        )
        val hasDirectContent = clause.content.isNotBlank() || clause.points.isEmpty()
        val contentLayout = if (hasDirectContent) {
            buildStaticLayout(
                text = clause.content.trim().ifBlank { "-" },
                width = clauseTextWidth,
                textSize = 8.8f,
                bold = false,
                color = Color.rgb(30, 41, 59),
                lineSpacingExtra = 2.2f
            )
        } else null

        val metaText = buildString {
            val dateStr = KesepakatanBersamaHelper.formatShortDate(clause.updatedAt, isEn)
            val editor = clause.updatedByName.ifBlank { clause.createdByName.ifBlank { "Admin Sekolah" } }
            append(if (isEn) "Updated $dateStr • $editor" else "Diperbarui $dateStr • $editor")
            if (clause.hasPoints) {
                append(if (isEn) " • ${clause.points.size} Point(s)" else " • ${clause.points.size} Poin/Ayat")
            }
            if (clause.hasBeenEdited) {
                append(if (isEn) " • Edited ${clause.editCount}x" else " • Diubah ${clause.editCount}x")
            }
        }

        val initialPreviewHeight = headerLayout.height + (contentLayout?.height ?: 24) + 22f
        if (currentY + minOf(initialPreviewHeight, 120f) > FOOTER_LIMIT_Y) {
            currentY = onNeedNewPage()
        }

        var canvas = getCanvas()
        val paint = getPaint()

        // Bullet/dot accent next to clause heading
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(124, 58, 237)
        canvas.drawCircle(MARGIN_X + 3.5f, currentY + 6f, 2.2f, paint)

        drawLayout(canvas, headerLayout, clauseInnerX, currentY)
        currentY += headerLayout.height + 3f

        if (contentLayout != null) {
            if (currentY + contentLayout.height <= FOOTER_LIMIT_Y) {
                drawLayout(canvas, contentLayout, clauseInnerX, currentY)
                currentY += contentLayout.height + 3f
            } else {
                currentY = drawStaticLayoutPaginated(
                    layout = contentLayout,
                    x = clauseInnerX,
                    startY = currentY,
                    getCanvas = getCanvas,
                    onNeedNewPage = onNeedNewPage
                ) + 3f
                canvas = getCanvas()
            }
        }

        // Render structured ayat/points (1), (2), (3) with crisp hanging indentation
        clause.points.forEachIndexed { ptIdx, pt ->
            val ptLabel = pt.numberLabel.trim().ifBlank { "(${ptIdx + 1})" }
            val ptLayout = buildStaticLayout(
                text = pt.content.trim().ifBlank { "-" },
                width = pointTextWidth,
                textSize = 8.7f,
                bold = false,
                color = Color.rgb(30, 41, 59),
                lineSpacingExtra = 2.0f
            )
            val ptNeeded = minOf(ptLayout.height.toFloat(), 48f)
            if (currentY + ptNeeded > FOOTER_LIMIT_Y) {
                currentY = onNeedNewPage()
                canvas = getCanvas()
            }
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 8.7f
            paint.color = Color.rgb(91, 33, 182)
            val firstBaseline = (ptLayout.getLineBaseline(0) - ptLayout.getLineTop(0)).toFloat()
            canvas.drawText(ptLabel, clauseInnerX, currentY + firstBaseline, paint)

            if (currentY + ptLayout.height <= FOOTER_LIMIT_Y) {
                drawLayout(canvas, ptLayout, pointTextX, currentY)
                currentY += ptLayout.height + 3.5f
            } else {
                currentY = drawStaticLayoutPaginated(
                    layout = ptLayout,
                    x = pointTextX,
                    startY = currentY,
                    getCanvas = getCanvas,
                    onNeedNewPage = onNeedNewPage
                ) + 3.5f
                canvas = getCanvas()
            }
        }

        if (currentY + 14f > FOOTER_LIMIT_Y) {
            currentY = onNeedNewPage()
            canvas = getCanvas()
        }
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        paint.textSize = 7.4f
        paint.color = Color.rgb(100, 116, 139)
        canvas.drawText(metaText, clauseInnerX, currentY + 8f, paint)
        currentY += 13f

        // Optional revision history appendix for this clause
        if (includeRevisionHistory && clause.revisions.isNotEmpty()) {
            val revTitle = if (isEn) {
                "Revision History (${clause.revisions.size}):"
            } else {
                "Riwayat Revisi Sebelumnya (${clause.revisions.size}):"
            }
            if (currentY + 26f > FOOTER_LIMIT_Y) {
                currentY = onNeedNewPage()
                canvas = getCanvas()
            }
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 7.8f
            paint.color = Color.rgb(180, 83, 9)
            canvas.drawText(revTitle, clauseInnerX + 6f, currentY + 8f, paint)
            currentY += 12f

            val revTextWidth = (CONTENT_WIDTH - 34f).toInt()
            clause.revisions.forEach { rev ->
                val revHeader = buildString {
                    append(if (isEn) "Rev #${rev.revisionNumber}" else "Revisi #${rev.revisionNumber}")
                    append(" (${KesepakatanBersamaHelper.formatDateTime(rev.changedAt, isEn)}")
                    if (rev.changedByName.isNotBlank()) {
                        append(" • ${rev.changedByName}")
                    }
                    append(") — ")
                    if (rev.previousBabLabel.isNotBlank()) {
                        append("[${rev.previousBabLabel}] ")
                    }
                    append(rev.previousNumberLabel)
                    if (rev.previousTitle.isNotBlank()) {
                        append(" / ${rev.previousTitle}")
                    }
                }
                val revHeaderLayout = buildStaticLayout(
                    text = revHeader,
                    width = revTextWidth,
                    textSize = 7.5f,
                    bold = true,
                    color = Color.rgb(146, 64, 14)
                )
                val revContentLayout = buildStaticLayout(
                    text = rev.previousContent.trim().ifBlank { "-" },
                    width = revTextWidth,
                    textSize = 7.6f,
                    bold = false,
                    color = Color.rgb(71, 85, 105),
                    lineSpacingExtra = 1.6f
                )
                val revHeight = revHeaderLayout.height + revContentLayout.height + 10f
                if (currentY + minOf(revHeight, 90f) > FOOTER_LIMIT_Y) {
                    currentY = onNeedNewPage()
                    canvas = getCanvas()
                }
                val barStartY = currentY
                drawLayout(canvas, revHeaderLayout, clauseInnerX + 12f, currentY)
                currentY += revHeaderLayout.height + 2f
                currentY = drawStaticLayoutPaginated(
                    layout = revContentLayout,
                    x = clauseInnerX + 12f,
                    startY = currentY,
                    getCanvas = getCanvas,
                    onNeedNewPage = onNeedNewPage
                )
                canvas = getCanvas()
                // Subtle amber vertical bar on the revision entry if on same page
                if (currentY > barStartY) {
                    paint.color = Color.rgb(251, 191, 36)
                    paint.strokeWidth = 1.5f
                    canvas.drawLine(clauseInnerX + 7f, barStartY + 1f, clauseInnerX + 7f, currentY - 1f, paint)
                }
                currentY += 5f
            }
        }

        // Subtle divider between clauses
        if (currentY + 8f <= FOOTER_LIMIT_Y) {
            paint.color = Color.rgb(237, 233, 254)
            paint.strokeWidth = 0.6f
            canvas.drawLine(clauseInnerX, currentY + 2f, PAGE_WIDTH - MARGIN_X, currentY + 2f, paint)
        }
        return currentY + 8f
    }

    private fun drawStaticLayoutPaginated(
        layout: StaticLayout,
        x: Float,
        startY: Float,
        getCanvas: () -> Canvas,
        onNeedNewPage: () -> Float
    ): Float {
        var currentY = startY
        var canvas = getCanvas()
        val text = layout.text
        val paint = layout.paint

        for (lineIdx in 0 until layout.lineCount) {
            val lineHeight = (layout.getLineBottom(lineIdx) - layout.getLineTop(lineIdx)).toFloat()
            if (currentY + lineHeight > FOOTER_LIMIT_Y) {
                currentY = onNeedNewPage()
                canvas = getCanvas()
            }
            val lineStart = layout.getLineStart(lineIdx)
            val lineEnd = layout.getLineEnd(lineIdx)
            val lineText = text.subSequence(lineStart, lineEnd).toString().trimEnd('\n', '\r')
            val baselineOffset = (layout.getLineBaseline(lineIdx) - layout.getLineTop(lineIdx)).toFloat()
            canvas.drawText(lineText, x, currentY + baselineOffset, paint)
            currentY += lineHeight
        }
        return currentY
    }

    private fun drawAgreementDualSignatureBlock(
        canvas: Canvas,
        paint: Paint,
        startY: Float,
        schoolProfile: SchoolProfile,
        signerName: String,
        isEn: Boolean
    ) {
        val sigY = startY.coerceAtMost(PAGE_HEIGHT - 135f)
        val langLocale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        val datePattern = if (isEn) "MMMM d, yyyy" else "d MMMM yyyy"
        val todayDate = SimpleDateFormat(datePattern, langLocale).format(Date())
        val cityLabel = schoolProfile.city.trim().ifBlank { "Indonesia" }
        val schoolShort = schoolProfile.shortName.trim().ifBlank {
            schoolProfile.schoolName.trim().ifBlank { "Sekolah Rakyat" }
        }

        // Left: Mengetahui Kepala Sekolah
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.4f
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText(if (isEn) "Acknowledged by," else "Mengetahui,", 40f, sigY, paint)
        canvas.drawText(
            if (isEn) "Principal of $schoolShort," else "Kepala $schoolShort,",
            40f,
            sigY + 12f,
            paint
        )
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8.8f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            schoolProfile.adminName.trim().ifBlank { if (isEn) "School Principal" else "Kepala Sekolah" },
            40f,
            sigY + 78f,
            paint
        )

        // Right: Pencetak / Pengelola Kesepakatan + QR Verifikasi
        val rightX = PAGE_WIDTH - 40f
        paint.textAlign = Paint.Align.RIGHT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.4f
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("$cityLabel, $todayDate", rightX, sigY, paint)
        canvas.drawText(
            if (isEn) "Prepared / Printed by," else "Disusun / Dicetak oleh,",
            rightX,
            sigY + 12f,
            paint
        )

        val qrPayload = "KESEPAKATAN|${schoolProfile.tenantCode}|$signerName|$todayDate"
        val qrBitmap = StudentCardRenderer.generateQrBitmap(qrPayload, 200)
        if (qrBitmap != null) {
            val qrSize = 46f
            val qrRect = RectF(rightX - qrSize, sigY + 18f, rightX, sigY + 18f + qrSize)
            paint.color = Color.WHITE
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(
                RectF(qrRect.left - 2f, qrRect.top - 2f, qrRect.right + 2f, qrRect.bottom + 2f),
                4f,
                4f,
                paint
            )
            paint.color = Color.rgb(203, 213, 225)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 0.8f
            canvas.drawRoundRect(
                RectF(qrRect.left - 2f, qrRect.top - 2f, qrRect.right + 2f, qrRect.bottom + 2f),
                4f,
                4f,
                paint
            )
            paint.style = Paint.Style.FILL
            canvas.drawBitmap(qrBitmap, null, qrRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            qrBitmap.recycle()
        }

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8.8f
        paint.color = Color.rgb(109, 40, 217)
        canvas.drawText(signerName, rightX, sigY + 78f, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun drawPageFooter(
        canvas: Canvas,
        paint: Paint,
        pageNumber: Int,
        schoolProfile: SchoolProfile,
        disclaimerText: String,
        isEn: Boolean
    ) {
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 7f
        paint.color = Color.rgb(148, 163, 184)
        val leftFooter = if (isEn) {
            "Joint Agreements Documentation • ${schoolProfile.shortName.ifBlank { schoolProfile.schoolName }}"
        } else {
            "Dokumentasi Kesepakatan Bersama • ${schoolProfile.shortName.ifBlank { schoolProfile.schoolName }}"
        }
        canvas.drawText(leftFooter.take(72), MARGIN_X, PAGE_HEIGHT - 28f, paint)

        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            if (isEn) "Page $pageNumber" else "Halaman $pageNumber",
            PAGE_WIDTH - MARGIN_X,
            PAGE_HEIGHT - 28f,
            paint
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        paint.textSize = 6.5f
        canvas.drawText(disclaimerText, PAGE_WIDTH / 2f, PAGE_HEIGHT - 14f, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun buildStaticLayout(
        text: String,
        width: Int,
        textSize: Float,
        bold: Boolean,
        color: Int,
        lineSpacingExtra: Float = 1.5f
    ): StaticLayout {
        val tp = TextPaint().apply {
            isAntiAlias = true
            this.textSize = textSize
            typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
            this.color = color
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, tp, width.coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(lineSpacingExtra, 1.0f)
            .build()
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
