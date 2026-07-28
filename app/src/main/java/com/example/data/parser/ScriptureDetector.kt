package com.example.data.parser

import java.util.regex.Pattern

data class ScriptureMatch(
    val rawMatchedText: String,
    val bookName: String,
    val chapter: Int,
    val startVerse: Int,
    val endVerse: Int?,
    val startOffset: Int,
    val endOffset: Int
) {
    val formattedReference: String
        get() = if (endVerse != null && endVerse != startVerse) {
            "$bookName $chapter:$startVerse-$endVerse"
        } else {
            "$bookName $chapter:$startVerse"
        }
}

object ScriptureDetector {
    private val BOOK_NAME_REGEX = "(?:1|2|3|I|II|III|1st|2nd|3rd)?\\s*(?:Genesis|Exodus|Leviticus|Numbers|Deuteronomy|Joshua|Judges|Ruth|1 Samuel|2 Samuel|1 Kings|2 Kings|1 Chronicles|2 Chronicles|Ezra|Nehemiah|Esther|Job|Psalms|Psalm|Proverbs|Ecclesiastes|Song of Solomon|Isaiah|Jeremiah|Lamentations|Ezekiel|Daniel|Hosea|Joel|Amos|Obadiah|Jonah|Micah|Nahum|Habakkuk|Zephaniah|Haggai|Zechariah|Malachi|Matthew|Mark|Luke|John|Acts|Romans|1 Corinthians|2 Corinthians|Galatians|Ephesians|Philippians|Colossians|1 Thessalonians|2 Thessalonians|1 Timothy|2 Timothy|Titus|Philemon|Hebrews|James|1 Peter|2 Peter|1 John|2 John|3 John|Jude|Revelation|Gen|Exo|Lev|Num|Deut|Josh|Judg|1Sam|2Sam|1Kgs|2Kgs|1Chr|2Chr|Neh|Esth|Psa|Ps|Prov|Pro|Isa|Jer|Ezek|Dan|Hos|Joel|Amos|Mic|Hab|Zech|Mal|Matt|Mat|Mark|Luke|John|Acts|Rom|1Cor|2Cor|Gal|Eph|Phil|Col|1Thess|2Thess|1Tim|2Tim|Tit|Heb|Jas|1Pet|2Pet|1John|2John|3John|Rev)"

    private val SCRIPTURE_PATTERN = Pattern.compile(
        "\\b($BOOK_NAME_REGEX)\\s+(\\d{1,3})\\s*:\\s*(\\d{1,3})(?:\\s*[-–—]\\s*(\\d{1,3}))?\\b",
        Pattern.CASE_INSENSITIVE
    )

    fun findScriptureReferences(text: String): List<ScriptureMatch> {
        val matches = mutableListOf<ScriptureMatch>()
        val matcher = SCRIPTURE_PATTERN.matcher(text)

        while (matcher.find()) {
            val rawText = matcher.group(0) ?: continue
            val rawBook = matcher.group(1) ?: continue
            val chapterStr = matcher.group(2) ?: continue
            val startVerseStr = matcher.group(3) ?: continue
            val endVerseStr = matcher.group(4)

            val normalizedBook = normalizeBookName(rawBook)
            val chapter = chapterStr.toIntOrNull() ?: continue
            val startVerse = startVerseStr.toIntOrNull() ?: continue
            val endVerse = endVerseStr?.toIntOrNull()

            matches.add(
                ScriptureMatch(
                    rawMatchedText = rawText,
                    bookName = normalizedBook,
                    chapter = chapter,
                    startVerse = startVerse,
                    endVerse = endVerse,
                    startOffset = matcher.start(),
                    endOffset = matcher.end()
                )
            )
        }
        return matches
    }

    fun normalizeBookName(book: String): String {
        val clean = book.trim().replace("\\s+".toRegex(), " ")
        return when (clean.lowercase()) {
            "gen", "genesis" -> "Genesis"
            "exo", "exodus" -> "Exodus"
            "psa", "ps", "psalm", "psalms" -> "Psalms"
            "pro", "prov", "proverbs" -> "Proverbs"
            "mat", "matt", "matthew" -> "Matthew"
            "mark", "mk" -> "Mark"
            "luke", "lk" -> "Luke"
            "john", "jhn" -> "John"
            "acts" -> "Acts"
            "rom", "romans" -> "Romans"
            "1cor", "1 corinthians" -> "1 Corinthians"
            "2cor", "2 corinthians" -> "2 Corinthians"
            "gal", "galatians" -> "Galatians"
            "eph", "ephesians" -> "Ephesians"
            "phil", "philippians" -> "Philippians"
            "col", "colossians" -> "Colossians"
            "1tim", "1 timothy" -> "1 Timothy"
            "2tim", "2 timothy" -> "2 Timothy"
            "heb", "hebrews" -> "Hebrews"
            "jas", "james" -> "James"
            "1pet", "1 peter" -> "1 Peter"
            "1john", "1 john" -> "1 John"
            "rev", "revelation" -> "Revelation"
            else -> clean.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }
}
