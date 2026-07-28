package com.example.data.bible

import com.example.data.database.entities.BibleVerseEntity

object BibleTextGenerator {

    /**
     * Returns empty fallback list when chapter content is not yet downloaded or cached,
     * encouraging real Bible online fetching or version downloading.
     */
    fun generateFallbackChapter(bookInfo: BibleBookInfo, chapter: Int): List<BibleVerseEntity> {
        return emptyList()
    }
}
