package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import java.io.FileInputStream
import java.nio.charset.StandardCharsets

@Implements(PdfRenderer::class)
class ShadowPdfRenderer {
    @RealObject
    private lateinit var realRenderer: PdfRenderer

    private var pageCountValue: Int = 1
    private var closed: Boolean = false

    @Implementation
    fun __constructor__(input: ParcelFileDescriptor?) {
        val pfd = requireNotNull(input) { "ParcelFileDescriptor cannot be null" }
        closed = false
        val text = runCatching {
            val dup = pfd.dup()
            dup.use { d ->
                FileInputStream(d.fileDescriptor).readBytes().toString(StandardCharsets.UTF_8)
            }
        }.getOrDefault("")

        if (text.contains("ENCRYPTED_TEST_PDF")) {
            throw SecurityException("Password required")
        }
        val countMatch = Regex("/Count\\s+(\\d+)").find(text)
        pageCountValue = countMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
    }

    @Implementation
    fun getPageCount(): Int {
        check(!closed) { "PdfRenderer already closed" }
        return pageCountValue
    }

    @Implementation
    fun openPage(index: Int): PdfRenderer.Page {
        check(!closed) { "PdfRenderer already closed" }
        require(index in 0 until pageCountValue) { "Invalid page index: $index" }
        val page = org.robolectric.shadow.api.Shadow.newInstanceOf(PdfRenderer.Page::class.java)
        pageIndices[page] = index
        return page
    }

    @Implementation
    fun close() {
        closed = true
    }

    @Implementation
    fun finalize() {
        // No-op in test shadow
    }

    companion object {
        internal val pageIndices = java.util.WeakHashMap<PdfRenderer.Page, Int>()
    }
}

@Implements(PdfRenderer.Page::class)
class ShadowPdfRendererPage {
    @RealObject
    private lateinit var realPage: PdfRenderer.Page

    @Implementation
    fun getWidth(): Int = 595

    @Implementation
    fun getHeight(): Int = 842

    @Implementation
    fun getIndex(): Int = ShadowPdfRenderer.pageIndices[realPage] ?: 0

    @Implementation
    fun render(
        destination: Bitmap?,
        destClip: Rect?,
        transform: Matrix?,
        renderMode: Int
    ) {
        val bmp = destination ?: return
        Canvas(bmp).drawColor(Color.WHITE)
    }

    @Implementation
    fun close() {
        // No-op
    }

    @Implementation
    fun finalize() {
        // No-op
    }
}
