package com.docflow.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

/**
 * Writes the front and back bitmaps as PNGs plus a two-page PDF into
 * app-private storage under filesDir/docflow/. No external permission
 * required on any API level from 26 up.
 */
object Exporter {

    data class Result(
        val front: File,
        val back: File,
        val pdf: File,
        val dir: File,
    )

    fun save(context: Context, front: Bitmap, back: Bitmap, form: DocForm): Result {
        val dir = File(context.filesDir, "docflow").apply { mkdirs() }
        val base = safeName(form)
        val frontFile = File(dir, "${base}_front.png")
        val backFile = File(dir, "${base}_back.png")
        val pdfFile = File(dir, "${base}_card.pdf")

        FileOutputStream(frontFile).use { front.compress(Bitmap.CompressFormat.PNG, 100, it) }
        FileOutputStream(backFile).use { back.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val pdf = PdfDocument()
        try {
            addPage(pdf, 1, front)
            addPage(pdf, 2, back)
            FileOutputStream(pdfFile).use { pdf.writeTo(it) }
        } finally {
            pdf.close()
        }

        return Result(frontFile, backFile, pdfFile, dir)
    }

    private fun addPage(pdf: PdfDocument, pageNumber: Int, bitmap: Bitmap) {
        val info = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, pageNumber).create()
        val page = pdf.startPage(info)
        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
        pdf.finishPage(page)
    }

    private fun safeName(form: DocForm): String {
        val raw = "${form.lastName}_${form.firstName}".trim().ifEmpty { "doc" }
        return raw.replace(Regex("[^A-Za-z0-9_-]"), "_").take(40)
    }
}
