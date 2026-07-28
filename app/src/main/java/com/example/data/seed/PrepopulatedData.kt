package com.example.data.seed

import com.example.data.database.entities.BibleVerseEntity
import com.example.data.database.entities.BookEntity
import com.example.data.database.entities.ReadingPlanEntity

object PrepopulatedData {

    fun getInitialBooks(): List<BookEntity> {
        return emptyList()
    }

    fun getInitialBibleVerses(): List<BibleVerseEntity> {
        return emptyList()
    }

    fun getInitialReadingPlans(): List<ReadingPlanEntity> {
        return emptyList()
    }
}
