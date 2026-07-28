package com.example.data.epub

import com.example.data.database.entities.BookChapter
import com.example.data.database.entities.BookEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

/**
 * Service that parses local .epub files uploaded or scanned by the user
 * to extract book metadata (title, author, description), table of contents / chapters,
 * and text content for the eBook reader.
 */
object EpubParserService {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    data class EpubMetadata(
        val title: String,
        val author: String,
        val description: String,
        val opfPath: String? = null,
        val spineHrefs: List<String> = emptyList()
    )

    /**
     * Parses an EPUB file into a BookEntity with extracted metadata and chapters.
     */
    fun parseEpubFile(file: File): BookEntity? {
        if (!file.exists() || file.length() == 0L) return null
        return try {
            file.inputStream().use { inputStream ->
                parseEpubStream(inputStream, file.name)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Parses an EPUB input stream into a BookEntity.
     */
    fun parseEpubStream(inputStream: InputStream, fileName: String): BookEntity? {
        try {
            val fileBytes = inputStream.readBytes()
            if (fileBytes.isEmpty()) return null

            val entriesMap = mutableMapOf<String, String>()

            // 1. Read zip entries into memory map (case-insensitive keys)
            ZipInputStream(fileBytes.inputStream()).use { zipStream ->
                var entry: ZipEntry? = zipStream.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val entryName = entry.name
                        val isTextFile = entryName.endsWith(".xml", ignoreCase = true) ||
                                entryName.endsWith(".opf", ignoreCase = true) ||
                                entryName.endsWith(".xhtml", ignoreCase = true) ||
                                entryName.endsWith(".html", ignoreCase = true) ||
                                entryName.endsWith(".htm", ignoreCase = true) ||
                                entryName.endsWith(".ncx", ignoreCase = true)

                        if (isTextFile) {
                            val content = zipStream.bufferedReader(Charsets.UTF_8).readText()
                            entriesMap[entryName] = content
                            entriesMap[entryName.lowercase()] = content
                        }
                    }
                    zipStream.closeEntry()
                    entry = zipStream.nextEntry
                }
            }

            if (entriesMap.isEmpty()) return null

            // 2. Parse container.xml to locate OPF file path
            val containerXml = entriesMap["meta-inf/container.xml"] ?: entriesMap["META-INF/container.xml"]
            var opfPath: String? = null
            if (containerXml != null) {
                val fullPathMatch = Regex("full-path=[\"']([^\"']+)[\"']").find(containerXml)
                opfPath = fullPathMatch?.groupValues?.get(1)
            }

            // 3. Extract Metadata and Spine ordering from OPF
            val opfContent = if (opfPath != null) entriesMap[opfPath] ?: entriesMap[opfPath.lowercase()] else null
            val metadata = if (opfContent != null) {
                parseOpfContent(opfContent, opfPath)
            } else {
                // Fallback OPF search
                val foundOpfKey = entriesMap.keys.firstOrNull { it.endsWith(".opf", ignoreCase = true) }
                if (foundOpfKey != null) {
                    parseOpfContent(entriesMap[foundOpfKey]!!, foundOpfKey)
                } else null
            }

            // 4. Resolve chapter files in reading order
            val chapterHrefs = mutableListOf<String>()
            if (metadata != null && metadata.spineHrefs.isNotEmpty()) {
                chapterHrefs.addAll(metadata.spineHrefs)
            } else {
                // Fallback: collect all xhtml/html entries sorted by path
                val sortedHtmlKeys = entriesMap.keys
                    .filter { it.endsWith(".xhtml", ignoreCase = true) || it.endsWith(".html", ignoreCase = true) || it.endsWith(".htm", ignoreCase = true) }
                    .distinct()
                    .sorted()
                chapterHrefs.addAll(sortedHtmlKeys)
            }

            val chapters = mutableListOf<BookChapter>()
            var chapterIndex = 0

            for (href in chapterHrefs) {
                val resolvedContent = resolveHrefContent(entriesMap, metadata?.opfPath, href) ?: continue
                val plainText = stripHtmlTags(resolvedContent)
                if (plainText.isBlank()) continue

                val chapterTitle = extractHtmlTitle(resolvedContent) ?: "Chapter ${chapterIndex + 1}"
                val paragraphs = plainText.split("\n\n")
                    .map { cleanHtmlEntities(it.trim()) }
                    .filter { it.isNotBlank() }

                if (paragraphs.isNotEmpty()) {
                    chapters.add(
                        BookChapter(
                            chapterIndex = chapterIndex++,
                            title = cleanHtmlEntities(chapterTitle),
                            paragraphs = paragraphs
                        )
                    )
                }
            }

            if (chapters.isEmpty()) return null

            val rawName = fileName.substringBeforeLast('.')
            val title = metadata?.title?.takeIf { it.isNotBlank() } ?: formatTitle(rawName)
            val author = metadata?.author?.takeIf { it.isNotBlank() } ?: "Unknown Author"
            val description = metadata?.description?.takeIf { it.isNotBlank() }
                ?: "Extracted EPUB eBook ($fileName). Total chapters: ${chapters.size}."

            val type = Types.newParameterizedType(List::class.java, BookChapter::class.java)
            val adapter = moshi.adapter<List<BookChapter>>(type)
            val contentJson = adapter.toJson(chapters)

            val bookId = "epub_" + rawName.lowercase().replace(Regex("[^a-z0-9]"), "_")
            val coverStyles = listOf("BURGUNDY", "NAVY", "GOLD", "FOREST", "BROWN")
            val selectedCover = coverStyles[Math.abs(bookId.hashCode()) % coverStyles.size]

            return BookEntity(
                id = bookId,
                title = title,
                author = author,
                description = description,
                coverStyle = selectedCover,
                category = "EPUB eBook",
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

    private fun parseOpfContent(opfXml: String, opfPath: String?): EpubMetadata {
        val titleMatch = Regex("<dc:title[^>]*>(.*?)</dc:title>", RegexOption.DOT_MATCHES_ALL).find(opfXml)
        val title = titleMatch?.groupValues?.get(1)?.let { stripXmlTags(it) } ?: ""

        val creatorMatch = Regex("<dc:creator[^>]*>(.*?)</dc:creator>", RegexOption.DOT_MATCHES_ALL).find(opfXml)
        val creator = creatorMatch?.groupValues?.get(1)?.let { stripXmlTags(it) } ?: ""

        val descMatch = Regex("<dc:description[^>]*>(.*?)</dc:description>", RegexOption.DOT_MATCHES_ALL).find(opfXml)
        val description = descMatch?.groupValues?.get(1)?.let { stripXmlTags(it) } ?: ""

        // Manifest item id -> href map
        val manifestMap = mutableMapOf<String, String>()
        val itemMatches = Regex("<item\\s+[^>]*id=[\"']([^\"']+)[\"'][^>]*href=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE).findAll(opfXml)
        for (m in itemMatches) {
            val id = m.groupValues[1]
            val href = m.groupValues[2]
            manifestMap[id] = href
        }
        // Reversed attribute order fallback
        val itemMatchesReverse = Regex("<item\\s+[^>]*href=[\"']([^\"']+)[\"'][^>]*id=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE).findAll(opfXml)
        for (m in itemMatchesReverse) {
            val href = m.groupValues[1]
            val id = m.groupValues[2]
            manifestMap[id] = href
        }

        // Spine order
        val spineHrefs = mutableListOf<String>()
        val itemrefMatches = Regex("<itemref\\s+[^>]*idref=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE).findAll(opfXml)
        for (m in itemrefMatches) {
            val idref = m.groupValues[1]
            val href = manifestMap[idref]
            if (href != null) {
                spineHrefs.add(href)
            }
        }

        return EpubMetadata(
            title = title,
            author = creator,
            description = description,
            opfPath = opfPath,
            spineHrefs = spineHrefs
        )
    }

    private fun resolveHrefContent(entriesMap: Map<String, String>, opfPath: String?, href: String): String? {
        val cleanHref = href.substringBefore('#')
        val directMatch = entriesMap[cleanHref] ?: entriesMap[cleanHref.lowercase()]
        if (directMatch != null) return directMatch

        if (opfPath != null && opfPath.contains('/')) {
            val parentDir = opfPath.substringBeforeLast('/')
            val relativePath = "$parentDir/$cleanHref"
            val relativeMatch = entriesMap[relativePath] ?: entriesMap[relativePath.lowercase()]
            if (relativeMatch != null) return relativeMatch
        }

        val nameOnly = cleanHref.substringAfterLast('/')
        return entriesMap.keys.firstOrNull { it.endsWith(nameOnly, ignoreCase = true) }?.let { entriesMap[it] }
    }

    private fun stripHtmlTags(html: String): String {
        val noScripts = html.replace(Regex("(?s)<script.*?>.*?</script>"), " ")
            .replace(Regex("(?s)<style.*?>.*?</style>"), " ")

        // Replace structural blocks with newlines
        val formatted = noScripts
            .replace(Regex("(?i)<(p|div|h1|h2|h3|h4|h5|h6|li|tr|br)[^>]*>"), "\n\n")
            .replace(Regex("<[^>]+>"), "")

        return formatted
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString("\n\n")
    }

    private fun extractHtmlTitle(html: String): String? {
        val h1Match = Regex("(?i)<h1[^>]*>(.*?)</h1>").find(html)
        if (h1Match != null) {
            val text = stripXmlTags(h1Match.groupValues[1]).trim()
            if (text.isNotBlank()) return text
        }

        val h2Match = Regex("(?i)<h2[^>]*>(.*?)</h2>").find(html)
        if (h2Match != null) {
            val text = stripXmlTags(h2Match.groupValues[1]).trim()
            if (text.isNotBlank()) return text
        }

        val titleMatch = Regex("(?i)<title[^>]*>(.*?)</title>").find(html)
        if (titleMatch != null) {
            val text = stripXmlTags(titleMatch.groupValues[1]).trim()
            if (text.isNotBlank() && !text.contains("untitled", ignoreCase = true)) {
                return text
            }
        }
        return null
    }

    private fun stripXmlTags(xml: String): String {
        return xml.replace(Regex("<[^>]+>"), "").trim()
    }

    private fun cleanHtmlEntities(text: String): String {
        return text
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace(Regex("&[a-zA-Z0-9#]+;"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun formatTitle(rawName: String): String {
        val clean = rawName.replace('_', ' ').replace('-', ' ')
        return clean.split(" ").joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }
}
