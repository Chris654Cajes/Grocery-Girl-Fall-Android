// File: util/GroceryListParser.kt
package com.grocerygirlfall.app.util

import org.json.JSONArray
import org.json.JSONObject

object GroceryListParser {

    // Common noise words/tokens that are not grocery items
    private val NOISE_WORDS = setOf(
        "the", "a", "an", "and", "or", "buy", "get", "need", "want", "pick", "pickup",
        "grab", "add", "some", "few", "couple", "pack", "box", "bag", "bottle", "can",
        "jar", "carton", "dozen", "half", "full", "large", "small", "medium", "big",
        "fresh", "frozen", "organic", "free", "range", "extra", "virgin", "whole",
        "skim", "low", "fat", "sugar", "salt", "item", "items", "grocery", "list",
        "store", "market", "shopping", "shop", "note", "notes", "of", "for", "with",
        "from", "at", "to", "in", "on", "by", "up", "its", "is", "it"
    )

    // Regex patterns for leading list markers
    private val LEADING_MARKERS = Regex(
        """^\s*[-–—•*·▪▸►❯✓✔☐☑○●◦>+#]+\s*""" +  // bullet symbols
        """|^\s*\d+[.):\-]?\s*"""                  // numbered list: 1. 1) 1: 1-
    )

    // Quantity/unit patterns to strip, e.g. "2 kg", "500ml", "x3", "3x"
    private val QUANTITY_UNIT = Regex(
        """(?i)\b(\d+[\.,]?\d*)\s*(kg|g|mg|lb|lbs|oz|ml|l|litre|liter|litres|liters|cup|cups|tbsp|tsp|pcs|piece|pieces|pack|packs|box|boxes|bag|bags|bottle|bottles|can|cans|jar|jars|bunch|head|heads|dozen|doz|x)?\b"""
    )

    // Leading "x3" or "3x" shorthand
    private val SHORTHAND_QTY = Regex("""(?i)^\s*[xX]?\d+[xX]?\s*""")

    /**
     * Parses arbitrary text into a deduplicated list of grocery item names.
     * Handles bullet lists, numbered lists, comma/tab/pipe-separated,
     * paragraph, "and"-joined, and even raw JSON array formats — regardless
     * of what shape the user pastes, as long as it resembles a list of items.
     *
     * @param text Raw pasted text from the user
     * @param existingNames Names already in the list (for duplicate detection)
     * @return Pair of (newItems, skippedDuplicates count)
     */
    fun parse(text: String, existingNames: List<String>): Pair<List<String>, Int> {
        val existingNormalized = existingNames.map { it.trim().lowercase() }.toSet()

        val jsonCandidates = tryParseAsJson(text)
        val rawCandidates = if (jsonCandidates != null) {
            jsonCandidates
        } else {
            val rawLines = splitIntoLines(text)
            rawLines.flatMap { splitByDelimitersIfNoMarker(it) }
        }

        val candidates = rawCandidates
            .map { cleanToken(it) }
            .filter { isValidItem(it) }

        // Deduplicate preserving order: within parsed results and against existing
        val seen = mutableSetOf<String>()
        val newItems = mutableListOf<String>()
        var skipped = 0

        for (item in candidates) {
            val key = item.lowercase()
            if (key in seen) {
                skipped++
                continue
            }
            seen.add(key)
            if (key in existingNormalized) {
                skipped++
                continue
            }
            newItems.add(item)
        }

        return Pair(newItems, skipped)
    }

    /**
     * If the pasted text is a JSON array (either of plain strings, or of
     * objects with a "name"/"item"/"title" field), extract item name
     * candidates directly. Returns null if the text isn't valid JSON.
     */
    private fun tryParseAsJson(text: String): List<String>? {
        val trimmed = text.trim()
        if (!trimmed.startsWith("[")) return null
        return try {
            val array = JSONArray(trimmed)
            val results = mutableListOf<String>()
            for (i in 0 until array.length()) {
                when (val element = array.get(i)) {
                    is String -> results.add(element)
                    is JSONObject -> {
                        val name = element.optString("name", "")
                            .ifBlank { element.optString("item", "") }
                            .ifBlank { element.optString("title", "") }
                        if (name.isNotBlank()) results.add(name)
                    }
                    else -> { /* ignore numbers/booleans/nulls */ }
                }
            }
            results
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Splits text into lines, handling different line endings and also
     * splitting on semicolons, tabs, and pipes which spreadsheet/notes
     * apps commonly use as item separators.
     */
    private fun splitIntoLines(text: String): List<String> {
        return text
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .split("\n", ";", "\t", "|")
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    /**
     * If a line has no leading list marker, split it further on commas,
     * " and ", or " & " — common ways people write inline lists.
     * If it has a marker, treat the whole line as one item.
     */
    private fun splitByDelimitersIfNoMarker(line: String): List<String> {
        val hasMarker = LEADING_MARKERS.containsMatchIn(line)
        if (hasMarker) return listOf(line)

        val normalized = line
            .replace(Regex("(?i)\\s+and\\s+"), ",")
            .replace("&", ",")

        return if (normalized.contains(",")) {
            normalized.split(",").map { it.trim() }.filter { it.isNotBlank() }
        } else {
            listOf(line)
        }
    }

    /**
     * Cleans a raw token:
     * 1. Strip leading list markers (bullets, numbers)
     * 2. Strip quantity/unit fragments
     * 3. Strip leading shorthand quantities (x2, 3x)
     * 4. Strip punctuation from edges
     * 5. Title-case the result
     */
    private fun cleanToken(raw: String): String {
        var s = raw.trim()
        // Strip leading marker
        s = LEADING_MARKERS.replace(s, "")
        // Strip leading shorthand qty (x3, 3x, 2x)
        s = SHORTHAND_QTY.replace(s, "")
        // Strip quantity+unit patterns anywhere in the string
        s = QUANTITY_UNIT.replace(s, " ")
        // Strip stray punctuation from edges: ()[]{}\"'!?.,;:
        s = s.trim().trimStart('-', '–', '—', '(', '[', '{', '"', '\'')
            .trimEnd(')', ']', '}', '"', '\'', '.', ',', '!', '?', ':')
        s = s.trim()
        // Collapse multiple spaces
        s = s.replace(Regex("\\s{2,}"), " ").trim()
        // Title case
        return s.split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercaseChar() }
        }
    }

    /**
     * Returns true if this candidate string looks like a real grocery item name.
     */
    private fun isValidItem(item: String): Boolean {
        if (item.isBlank()) return false
        if (item.length < 2) return false
        // Must contain at least one letter
        if (!item.any { it.isLetter() }) return false
        // Must not be purely a noise word
        if (item.lowercase() in NOISE_WORDS) return false
        // Reject if it's more than 5 words (likely a sentence/description, not an item)
        if (item.split(" ").size > 5) return false
        return true
    }
}
