package com.example.isbnfinder.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.isbnfinder.data.db.entity.BookEntry
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    fun exportToCsv(context: Context, books: List<BookEntry>, sessionName: String): Uri {
        val sb = StringBuilder()
        sb.appendLine("ISBN,Title,Author,Publisher,Publish Date")
        books.forEach { book ->
            sb.appendLine("\"${book.isbn}\",\"${book.title.replace("\"", "\"\"")}\",\"${book.author.replace("\"", "\"\"")}\",\"${book.publisher.replace("\"", "\"\"")}\",\"${book.publishDate}\"")
        }
        val fileName = "books_${sanitize(sessionName)}_${timestamp()}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)
        file.writeText(sb.toString())
        return fileUri(context, file)
    }

    fun exportToExcel(context: Context, books: List<BookEntry>, sessionName: String): Uri {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Books")

        val headerStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.DARK_BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            val font = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
            }
            setFont(font)
        }

        val headers = listOf("ISBN", "Title", "Author", "Publisher", "Publish Date")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { i, h ->
            headerRow.createCell(i).also { cell ->
                cell.setCellValue(h)
                cell.cellStyle = headerStyle
            }
        }

        books.forEachIndexed { index, book ->
            val row = sheet.createRow(index + 1)
            row.createCell(0).setCellValue(book.isbn)
            row.createCell(1).setCellValue(book.title)
            row.createCell(2).setCellValue(book.author)
            row.createCell(3).setCellValue(book.publisher)
            row.createCell(4).setCellValue(book.publishDate)
        }

        headers.indices.forEach { sheet.autoSizeColumn(it) }

        val fileName = "books_${sanitize(sessionName)}_${timestamp()}.xlsx"
        val file = File(context.getExternalFilesDir(null), fileName)
        FileOutputStream(file).use { workbook.write(it) }
        workbook.close()
        return fileUri(context, file)
    }

    fun exportToPdf(context: Context, books: List<BookEntry>, sessionName: String): Uri {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val lineHeight = 20f
        val titleSize = 16f
        val bodySize = 11f
        val headerSize = 12f

        val titlePaint = Paint().apply { textSize = titleSize; isFakeBoldText = true }
        val headerPaint = Paint().apply { textSize = headerSize; isFakeBoldText = true; color = Color.rgb(30, 80, 160) }
        val bodyPaint = Paint().apply { textSize = bodySize }
        val separatorPaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        var pageNumber = 1
        var y = margin + 30f
        var page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas: Canvas = page.canvas

        fun newPage() {
            pdfDocument.finishPage(page)
            pageNumber++
            y = margin + 30f
            page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
        }

        canvas.drawText("Book Export — $sessionName", margin, y, titlePaint)
        y += lineHeight * 1.5f
        canvas.drawLine(margin, y, pageWidth - margin, y, separatorPaint)
        y += lineHeight

        canvas.drawText("ISBN", margin, y, headerPaint)
        canvas.drawText("Title", margin + 100f, y, headerPaint)
        canvas.drawText("Author", margin + 260f, y, headerPaint)
        canvas.drawText("Publisher", margin + 380f, y, headerPaint)
        y += lineHeight
        canvas.drawLine(margin, y, pageWidth - margin, y, separatorPaint)
        y += 8f

        books.forEach { book ->
            if (y + lineHeight * 2 > pageHeight - margin) newPage()
            canvas.drawText(book.isbn, margin, y, bodyPaint)
            canvas.drawText(book.title.take(22), margin + 100f, y, bodyPaint)
            canvas.drawText(book.author.take(18), margin + 260f, y, bodyPaint)
            canvas.drawText(book.publisher.take(14), margin + 380f, y, bodyPaint)
            y += lineHeight
        }

        pdfDocument.finishPage(page)

        val fileName = "books_${sanitize(sessionName)}_${timestamp()}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        FileOutputStream(file).use { pdfDocument.writeTo(it) }
        pdfDocument.close()
        return fileUri(context, file)
    }

    private fun fileUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    private fun sanitize(name: String) = name.replace(Regex("[^a-zA-Z0-9_-]"), "_")

    private fun timestamp() = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
}
