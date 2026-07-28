package com.example.data.bible

data class BibleBookInfo(
    val name: String,
    val shortName: String,
    val testament: String, // "OT" or "NT"
    val chapterCount: Int
)

object BibleCatalog {
    val books: List<BibleBookInfo> = listOf(
        // Old Testament (39)
        BibleBookInfo("Genesis", "GEN", "OT", 50),
        BibleBookInfo("Exodus", "EXO", "OT", 40),
        BibleBookInfo("Leviticus", "LEV", "OT", 27),
        BibleBookInfo("Numbers", "NUM", "OT", 36),
        BibleBookInfo("Deuteronomy", "DEU", "OT", 34),
        BibleBookInfo("Joshua", "JOS", "OT", 24),
        BibleBookInfo("Judges", "JDG", "OT", 21),
        BibleBookInfo("Ruth", "RUT", "OT", 4),
        BibleBookInfo("1 Samuel", "1SA", "OT", 31),
        BibleBookInfo("2 Samuel", "2SA", "OT", 24),
        BibleBookInfo("1 Kings", "1KI", "OT", 22),
        BibleBookInfo("2 Kings", "2KI", "OT", 25),
        BibleBookInfo("1 Chronicles", "1CH", "OT", 29),
        BibleBookInfo("2 Chronicles", "2CH", "OT", 36),
        BibleBookInfo("Ezra", "EZR", "OT", 10),
        BibleBookInfo("Nehemiah", "NEH", "OT", 13),
        BibleBookInfo("Esther", "EST", "OT", 10),
        BibleBookInfo("Job", "JOB", "OT", 42),
        BibleBookInfo("Psalms", "PSA", "OT", 150),
        BibleBookInfo("Proverbs", "PRO", "OT", 31),
        BibleBookInfo("Ecclesiastes", "ECC", "OT", 12),
        BibleBookInfo("Song of Solomon", "SNG", "OT", 8),
        BibleBookInfo("Isaiah", "ISA", "OT", 66),
        BibleBookInfo("Jeremiah", "JER", "OT", 52),
        BibleBookInfo("Lamentations", "LAM", "OT", 5),
        BibleBookInfo("Ezekiel", "EZK", "OT", 48),
        BibleBookInfo("Daniel", "DAN", "OT", 12),
        BibleBookInfo("Hosea", "HOS", "OT", 14),
        BibleBookInfo("Joel", "JOL", "OT", 3),
        BibleBookInfo("Amos", "AMO", "OT", 9),
        BibleBookInfo("Obadiah", "OBA", "OT", 1),
        BibleBookInfo("Jonah", "JON", "OT", 4),
        BibleBookInfo("Micah", "MIC", "OT", 7),
        BibleBookInfo("Nahum", "NAM", "OT", 3),
        BibleBookInfo("Habakkuk", "HAB", "OT", 3),
        BibleBookInfo("Zephaniah", "ZEP", "OT", 3),
        BibleBookInfo("Haggai", "HAG", "OT", 2),
        BibleBookInfo("Zechariah", "ZEC", "OT", 14),
        BibleBookInfo("Malachi", "MAL", "OT", 4),

        // New Testament (27)
        BibleBookInfo("Matthew", "MAT", "NT", 28),
        BibleBookInfo("Mark", "MRK", "NT", 16),
        BibleBookInfo("Luke", "LUK", "NT", 24),
        BibleBookInfo("John", "JHN", "NT", 21),
        BibleBookInfo("Acts", "ACT", "NT", 28),
        BibleBookInfo("Romans", "ROM", "NT", 16),
        BibleBookInfo("1 Corinthians", "1CO", "NT", 16),
        BibleBookInfo("2 Corinthians", "2CO", "NT", 13),
        BibleBookInfo("Galatians", "GAL", "NT", 6),
        BibleBookInfo("Ephesians", "EPH", "NT", 6),
        BibleBookInfo("Philippians", "PHP", "NT", 4),
        BibleBookInfo("Colossians", "COL", "NT", 4),
        BibleBookInfo("1 Thessalonians", "1TH", "NT", 5),
        BibleBookInfo("2 Thessalonians", "2TH", "NT", 3),
        BibleBookInfo("1 Timothy", "1TI", "NT", 6),
        BibleBookInfo("2 Timothy", "2TI", "NT", 4),
        BibleBookInfo("Titus", "TIT", "NT", 3),
        BibleBookInfo("Philemon", "PHM", "NT", 1),
        BibleBookInfo("Hebrews", "HEB", "NT", 13),
        BibleBookInfo("James", "JAS", "NT", 5),
        BibleBookInfo("1 Peter", "1PE", "NT", 5),
        BibleBookInfo("2 Peter", "2PE", "NT", 3),
        BibleBookInfo("1 John", "1JN", "NT", 5),
        BibleBookInfo("2 John", "2JN", "NT", 1),
        BibleBookInfo("3 John", "3JN", "NT", 1),
        BibleBookInfo("Jude", "JUD", "NT", 1),
        BibleBookInfo("Revelation", "REV", "NT", 22)
    )

    fun getBookInfo(name: String): BibleBookInfo? {
        return books.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

    fun getChapters(bookName: String): List<Int> {
        val count = getBookInfo(bookName)?.chapterCount ?: 1
        return (1..count).toList()
    }

    val otBooks: List<BibleBookInfo> get() = books.filter { it.testament == "OT" }
    val ntBooks: List<BibleBookInfo> get() = books.filter { it.testament == "NT" }
}
