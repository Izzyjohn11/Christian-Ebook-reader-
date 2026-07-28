package com.example.data.bible

data class BibleVersion(
    val id: String, // e.g. "WEB", "KJV", "ASV", "BBE", "DARBY", "YLT"
    val apiKey: String, // e.g. "web", "kjv", "asv", "bbe", "darby", "ylt"
    val name: String,
    val description: String,
    val year: String,
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f
) {
    companion object {
        val DEFAULT_VERSION = BibleVersion(
            id = "WEB",
            apiKey = "web",
            name = "World English Bible",
            description = "Modern, clear, and highly readable public domain translation.",
            year = "2000"
        )

        val AVAILABLE_VERSIONS = listOf(
            BibleVersion("WEB", "web", "World English Bible", "Modern, clear, and highly readable public domain translation.", "2000"),
            BibleVersion("KJV", "kjv", "King James Version", "Classic Authorized Version with traditional phrasing and timeless majesty.", "1611"),
            BibleVersion("ASV", "asv", "American Standard Version", "Faithful 1901 word-for-word translation for deep Bible study.", "1901"),
            BibleVersion("BBE", "bbe", "Bible in Basic English", "Simplified English with a 1,000 basic word vocabulary.", "1949"),
            BibleVersion("DARBY", "darby", "Darby Translation", "Literal translation by John Nelson Darby with accurate textual fidelity.", "1890"),
            BibleVersion("YLT", "ylt", "Young's Literal Translation", "Strictly literal word-for-word rendering from original Hebrew & Greek.", "1898")
        )
    }
}
