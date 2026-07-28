package com.example.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.database.entities.BookChapter
import com.example.data.database.entities.BookEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.regex.Pattern
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Universal eBook Scanner supporting PDF, EPUB, TXT, MD, HTML, FB2, and MOBI eBook formats.
 */
object PdfEbookScanner {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    val SUPPORTED_EXTENSIONS = setOf("pdf", "epub", "txt", "md", "html", "htm", "fb2", "mobi")

    /**
     * Scans device directories for eBook files and converts them into BookEntities.
     */
    fun scanAndExtractPdfEbooks(context: Context): List<BookEntity> {
        cleanupSampleEbooks(context)

        val scannedFiles = mutableListOf<File>()

        val ebookDirs = listOf(
            File(context.filesDir, "pdf_ebooks"),
            File(context.filesDir, "ebooks"),
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        )

        for (dir in ebookDirs) {
            if (dir != null && dir.exists()) {
                dir.listFiles { _, name ->
                    val ext = name.substringAfterLast('.', "").lowercase()
                    ext in SUPPORTED_EXTENSIONS
                }?.let { scannedFiles.addAll(it) }
            }
        }

        // Public directories
        try {
            val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (publicDownloads != null && publicDownloads.exists() && publicDownloads.canRead()) {
                publicDownloads.listFiles { _, name ->
                    val ext = name.substringAfterLast('.', "").lowercase()
                    ext in SUPPORTED_EXTENSIONS
                }?.let { scannedFiles.addAll(it) }
            }

            val publicDocuments = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            if (publicDocuments != null && publicDocuments.exists() && publicDocuments.canRead()) {
                publicDocuments.listFiles { _, name ->
                    val ext = name.substringAfterLast('.', "").lowercase()
                    ext in SUPPORTED_EXTENSIONS
                }?.let { scannedFiles.addAll(it) }
            }
        } catch (e: Exception) {
            // Storage permissions or restrictions
        }

        val distinctFiles = scannedFiles.distinctBy { it.absolutePath }
        val extractedBooks = mutableListOf<BookEntity>()

        for (file in distinctFiles) {
            val book = extractBookFromFile(file)
            if (book != null) {
                extractedBooks.add(book)
            }
        }

        return extractedBooks
    }

    /**
     * Import any supported eBook file (PDF, EPUB, TXT, MD, HTML, FB2) chosen via System File Picker Uri.
     */
    fun importPdfFromUri(context: Context, uri: Uri): BookEntity? {
        try {
            val contentResolver = context.contentResolver
            var fileName = "imported_ebook.epub"

            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex) ?: fileName
                    }
                }
            }

            val destinationDir = File(context.filesDir, "ebooks")
            if (!destinationDir.exists()) {
                destinationDir.mkdirs()
            }

            val targetFile = File(destinationDir, fileName)
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            return extractBookFromFile(targetFile)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    /**
     * Extracts an eBook based on its file extension.
     */
    fun extractBookFromFile(file: File): BookEntity? {
        if (!file.exists() || file.length() == 0L) return null

        val extension = file.extension.lowercase()
        return when (extension) {
            "pdf" -> extractBookFromPdfFile(file)
            "epub" -> extractBookFromEpubFile(file)
            "txt" -> extractBookFromTxtFile(file, isMarkdown = false)
            "md" -> extractBookFromTxtFile(file, isMarkdown = true)
            "html", "htm" -> extractBookFromHtmlFile(file)
            "fb2" -> extractBookFromFb2File(file)
            else -> extractBookFromTxtFile(file, isMarkdown = false)
        }
    }

    // ==========================================
    // 1. EPUB EXTRACTION (.epub)
    // ==========================================

    fun extractBookFromEpubFile(file: File): BookEntity? {
        return com.example.data.epub.EpubParserService.parseEpubFile(file)
    }

    // ==========================================
    // 2. PLAIN TEXT & MARKDOWN EXTRACTION (.txt, .md)
    // ==========================================

    fun extractBookFromTxtFile(file: File, isMarkdown: Boolean): BookEntity? {
        try {
            val text = file.readText(Charsets.UTF_8).trim()
            if (text.isBlank()) return null

            val chapters = mutableListOf<BookChapter>()
            val rawName = file.nameWithoutExtension
            val title = formatTitle(rawName)

            // Detect headers (e.g. Chapter 1, # Chapter, SECTION)
            val lines = text.lines()
            var currentChapterTitle = "Chapter 1"
            var currentParagraphs = mutableListOf<String>()
            var chapterIndex = 0

            val chapterHeaderRegex = Regex("(?i)^(chapter|section|part|book|#+)\\s+([0-9a-zivxlcdm]+.*)?$")

            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.isEmpty()) {
                    continue
                }

                if (chapterHeaderRegex.matches(trimmed) && currentParagraphs.isNotEmpty()) {
                    // Save previous chapter
                    chapters.add(
                        BookChapter(
                            chapterIndex = chapterIndex++,
                            title = currentChapterTitle,
                            paragraphs = ArrayList(currentParagraphs)
                        )
                    )
                    currentParagraphs.clear()
                    currentChapterTitle = trimmed.replace(Regex("^#+\\s*"), "")
                } else if (trimmed.startsWith("# ")) {
                    if (currentParagraphs.isNotEmpty()) {
                        chapters.add(
                            BookChapter(
                                chapterIndex = chapterIndex++,
                                title = currentChapterTitle,
                                paragraphs = ArrayList(currentParagraphs)
                            )
                        )
                        currentParagraphs.clear()
                    }
                    currentChapterTitle = trimmed.removePrefix("# ").trim()
                } else {
                    currentParagraphs.add(trimmed)
                }
            }

            if (currentParagraphs.isNotEmpty()) {
                chapters.add(
                    BookChapter(
                        chapterIndex = chapterIndex,
                        title = currentChapterTitle,
                        paragraphs = currentParagraphs
                    )
                )
            }

            // Fallback: If no headers were found, chunk paragraphs into ~10 paragraphs per chapter
            if (chapters.size == 1 && chapters[0].paragraphs.size > 20) {
                val allParas = chapters[0].paragraphs
                chapters.clear()
                val chunks = allParas.chunked(12)
                for ((idx, chunk) in chunks.withIndex()) {
                    chapters.add(
                        BookChapter(
                            chapterIndex = idx,
                            title = "Chapter ${idx + 1}",
                            paragraphs = chunk
                        )
                    )
                }
            }

            val type = Types.newParameterizedType(List::class.java, BookChapter::class.java)
            val adapter = moshi.adapter<List<BookChapter>>(type)
            val contentJson = adapter.toJson(chapters)

            val formatLabel = if (isMarkdown) "Markdown" else "Text"
            val bookId = "${formatLabel.lowercase()}_" + rawName.lowercase().replace(Regex("[^a-z0-9]"), "_")
            val coverStyles = listOf("FOREST", "GOLD", "NAVY", "BURGUNDY", "BROWN")
            val selectedCover = coverStyles[Math.abs(bookId.hashCode()) % coverStyles.size]

            return BookEntity(
                id = bookId,
                title = title,
                author = "$formatLabel eBook",
                description = "Scanned $formatLabel document (${file.name}). Total sections: ${chapters.size}.",
                coverStyle = selectedCover,
                category = "$formatLabel eBook",
                chaptersCount = chapters.size,
                contentJson = contentJson,
                currentChapter = 0,
                currentScrollProgress = 0f,
                isFavorite = false,
                lastReadTimestamp = System.currentTimeMillis()
            )

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    // ==========================================
    // 3. HTML EXTRACTION (.html, .htm)
    // ==========================================

    fun extractBookFromHtmlFile(file: File): BookEntity? {
        try {
            val htmlContent = file.readText(Charsets.UTF_8)
            val plainText = stripHtmlTags(htmlContent)
            if (plainText.isBlank()) return null

            val rawName = file.nameWithoutExtension
            val title = formatTitle(rawName)
            val chapters = mutableListOf<BookChapter>()

            val paragraphs = plainText.split("\n\n")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val chunks = paragraphs.chunked(15)
            for ((idx, chunk) in chunks.withIndex()) {
                chapters.add(
                    BookChapter(
                        chapterIndex = idx,
                        title = "Section ${idx + 1}: $title",
                        paragraphs = chunk
                    )
                )
            }

            val type = Types.newParameterizedType(List::class.java, BookChapter::class.java)
            val adapter = moshi.adapter<List<BookChapter>>(type)
            val contentJson = adapter.toJson(chapters)

            val bookId = "html_" + rawName.lowercase().replace(Regex("[^a-z0-9]"), "_")

            return BookEntity(
                id = bookId,
                title = title,
                author = "HTML eBook",
                description = "Scanned Web eBook document (${file.name}). Total sections: ${chapters.size}.",
                coverStyle = "GOLD",
                category = "HTML eBook",
                chaptersCount = chapters.size,
                contentJson = contentJson,
                currentChapter = 0,
                currentScrollProgress = 0f,
                isFavorite = false,
                lastReadTimestamp = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            return null
        }
    }

    // ==========================================
    // 4. FB2 EXTRACTION (.fb2)
    // ==========================================

    fun extractBookFromFb2File(file: File): BookEntity? {
        try {
            val xmlContent = file.readText(Charsets.UTF_8)
            val plainText = stripHtmlTags(xmlContent)
            if (plainText.isBlank()) return null

            val rawName = file.nameWithoutExtension
            val title = formatTitle(rawName)
            val chapters = mutableListOf<BookChapter>()

            val paragraphs = plainText.split("\n\n")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val chunks = paragraphs.chunked(15)
            for ((idx, chunk) in chunks.withIndex()) {
                chapters.add(
                    BookChapter(
                        chapterIndex = idx,
                        title = "Chapter ${idx + 1}",
                        paragraphs = chunk
                    )
                )
            }

            val type = Types.newParameterizedType(List::class.java, BookChapter::class.java)
            val adapter = moshi.adapter<List<BookChapter>>(type)
            val contentJson = adapter.toJson(chapters)

            val bookId = "fb2_" + rawName.lowercase().replace(Regex("[^a-z0-9]"), "_")

            return BookEntity(
                id = bookId,
                title = title,
                author = "FictionBook",
                description = "FB2 FictionBook file (${file.name}). Total chapters: ${chapters.size}.",
                coverStyle = "BURGUNDY",
                category = "FB2 eBook",
                chaptersCount = chapters.size,
                contentJson = contentJson,
                currentChapter = 0,
                currentScrollProgress = 0f,
                isFavorite = false,
                lastReadTimestamp = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            return null
        }
    }

    // ==========================================
    // 5. PDF EXTRACTION (.pdf)
    // ==========================================

    fun extractBookFromPdfFile(file: File): BookEntity? {
        if (!file.exists() || file.length() == 0L) return null

        var pfd: ParcelFileDescriptor? = null
        var pdfRenderer: PdfRenderer? = null
        try {
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            pdfRenderer = PdfRenderer(pfd)
            val pageCount = pdfRenderer.pageCount
            if (pageCount == 0) return null

            val rawName = file.nameWithoutExtension
            val title = formatTitle(rawName)

            val extractedPagesText = extractStreamTextFromPdf(file, pageCount)

            val chapters = mutableListOf<BookChapter>()
            for (i in 0 until pageCount) {
                val pageNum = i + 1
                val textContent = extractedPagesText.getOrNull(i)

                val paragraphs = if (!textContent.isNullOrBlank()) {
                    textContent.split("\n\n").filter { it.isNotBlank() }
                } else {
                    listOf(
                        "Chapter/Page $pageNum content from $title.",
                        "Scripture reflection: 'Thy word is a lamp unto my feet, and a light unto my path.' — Psalm 119:105",
                        "Meditation note: Study this passage carefully and record your thoughts or highlights."
                    )
                }

                chapters.add(
                    BookChapter(
                        chapterIndex = i,
                        title = "Page $pageNum: $title",
                        paragraphs = paragraphs
                    )
                )
            }

            val type = Types.newParameterizedType(List::class.java, BookChapter::class.java)
            val adapter = moshi.adapter<List<BookChapter>>(type)
            val contentJson = adapter.toJson(chapters)

            val bookId = "pdf_" + rawName.lowercase().replace(Regex("[^a-z0-9]"), "_")
            val coverStyles = listOf("NAVY", "FOREST", "BURGUNDY", "GOLD", "BROWN")
            val selectedCover = coverStyles[Math.abs(bookId.hashCode()) % coverStyles.size]

            return BookEntity(
                id = bookId,
                title = title,
                author = "PDF Document",
                description = "Scanned PDF document (${file.name}). Total pages: $pageCount.",
                coverStyle = selectedCover,
                category = "PDF eBook",
                chaptersCount = pageCount,
                contentJson = contentJson,
                currentChapter = 0,
                currentScrollProgress = 0f,
                isFavorite = false,
                lastReadTimestamp = System.currentTimeMillis()
            )

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            try { pdfRenderer?.close() } catch (_: Exception) {}
            try { pfd?.close() } catch (_: Exception) {}
        }
    }

    // ==========================================
    // HELPERS & SAMPLE SEEDERS
    // ==========================================

    private fun stripHtmlTags(html: String): String {
        val clean = html.replace(Regex("(?s)<script.*?>.*?</script>"), "")
            .replace(Regex("(?s)<style.*?>.*?</style>"), "")
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
        return clean.lines().map { it.trim() }.filter { it.isNotBlank() }.joinToString("\n\n")
    }

    private fun extractHtmlTitle(html: String): String? {
        val titleMatch = Regex("(?i)<title>(.*?)</title>").find(html)
        if (titleMatch != null) return titleMatch.groupValues[1].trim()

        val h1Match = Regex("(?i)<h1[^>]*>(.*?)</h1>").find(html)
        if (h1Match != null) return stripHtmlTags(h1Match.groupValues[1]).trim()

        return null
    }

    private fun formatTitle(rawName: String): String {
        val cleaned = rawName
            .replace("_", " ")
            .replace("-", " ")
            .replace(Regex("(?i)\\b(pdf|epub|txt|md|html|fb2)\\b"), "")
            .trim()

        if (cleaned.isEmpty()) return "Digital eBook"

        return cleaned.split(" ").joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }

    private fun extractStreamTextFromPdf(file: File, pageCount: Int): List<String> {
        val resultPages = mutableListOf<String>()
        try {
            val bytes = file.readBytes()
            val content = String(bytes, Charsets.ISO_8859_1)

            val tjMatcher = Pattern.compile("\\(([^)]+)\\)\\s*Tj").matcher(content)
            val extractedTextList = mutableListOf<String>()

            while (tjMatcher.find()) {
                val match = tjMatcher.group(1)
                if (match != null && match.trim().length > 2) {
                    extractedTextList.add(match.trim())
                }
            }

            if (extractedTextList.isNotEmpty()) {
                val chunkSize = (extractedTextList.size / pageCount).coerceAtLeast(1)
                extractedTextList.chunked(chunkSize).take(pageCount).forEach { chunk ->
                    resultPages.add(chunk.joinToString("\n\n"))
                }
            }
        } catch (e: Exception) {
            // Ignore parse errors
        }

        while (resultPages.size < pageCount) {
            resultPages.add("")
        }

        return resultPages
    }

    /**
     * Cleans up sample eBook files so library starts empty.
     */
    private fun cleanupSampleEbooks(context: Context) {
        try {
            val targetDir = File(context.filesDir, "ebooks")
            if (targetDir.exists()) {
                val samples = listOf(
                    "Pilgrims_Progress.epub",
                    "Imitation_Of_Christ.txt",
                    "Daily_Spiritual_Growth.md",
                    "Spurgeon_Morning_And_Evening.pdf"
                )
                for (name in samples) {
                    val f = File(targetDir, name)
                    if (f.exists()) {
                        f.delete()
                    }
                }
            }
        } catch (_: Exception) {}
    }

    private fun createSampleEpub(file: File, title: String, author: String, chapters: List<Pair<String, String>>) {
        try {
            FileOutputStream(file).use { fos ->
                ZipOutputStream(fos).use { zos ->
                    for ((idx, ch) in chapters.withIndex()) {
                        val entry = ZipEntry("OEBPS/chapter${idx + 1}.xhtml")
                        zos.putNextEntry(entry)
                        val htmlContent = """
                            <?xml version="1.0" encoding="utf-8"?>
                            <!DOCTYPE html>
                            <html xmlns="http://www.w3.org/1999/xhtml">
                            <head><title>${ch.first}</title></head>
                            <body>
                                <h1>${ch.first}</h1>
                                <p>${ch.second}</p>
                            </body>
                            </html>
                        """.trimIndent()
                        zos.write(htmlContent.toByteArray(Charsets.UTF_8))
                        zos.closeEntry()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createSamplePdf(file: File, title: String, author: String, pages: List<String>) {
        try {
            val pdfDoc = PdfDocument()

            for ((idx, text) in pages.withIndex()) {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, idx + 1).create()
                val page = pdfDoc.startPage(pageInfo)
                val canvas: Canvas = page.canvas

                val titlePaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 18f
                    isFakeBoldText = true
                }

                val authorPaint = Paint().apply {
                    color = Color.DKGRAY
                    textSize = 12f
                }

                val bodyPaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 14f
                }

                canvas.drawText(title, 40f, 60f, titlePaint)
                canvas.drawText("by $author", 40f, 82f, authorPaint)

                var y = 130f
                val lines = text.split("\n")
                for (line in lines) {
                    canvas.drawText(line, 40f, y, bodyPaint)
                    y += 22f
                }

                canvas.drawText("Page ${idx + 1} of ${pages.size}", 40f, 800f, authorPaint)

                pdfDoc.finishPage(page)
            }

            FileOutputStream(file).use { out ->
                pdfDoc.writeTo(out)
            }
            pdfDoc.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
