// File: util/ImportManager.kt
package com.grocerygirlfall.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class ImportResult(
    val newItems: List<String>,
    val skippedDuplicates: Int,
    val success: Boolean
)

object ImportManager {

    val SUPPORTED_MIME_TYPES = arrayOf(
        "text/csv",
        "text/comma-separated-values",
        "application/json",
        "text/plain",
        "*/*"
    )

    fun importFromUri(context: Context, uri: Uri, existingNames: List<String>): ImportResult {
        val fileText = readText(context, uri) ?: return ImportResult(emptyList(), 0, success = false)
        val fileName = getFileName(context, uri).lowercase()

        val candidateNames: List<String> = when {
            fileName.endsWith(".csv") -> parseCsv(fileText)
            fileName.endsWith(".json") -> parseJson(fileText)
            else -> {
                // .txt or unknown extension: try JSON first (in case of a
                // misnamed export), then fall back to CSV-style, then to the
                // flexible free-text parser used for pasted lists.
                parseJson(fileText).ifEmpty {
                    if (fileText.contains(",") && fileText.lines().size > 1) parseCsv(fileText)
                    else emptyList()
                }
            }
        }

        val effectiveCandidates = candidateNames.ifEmpty {
            // Last-resort fallback: run the free-text parser over the whole file.
            GroceryListParser.parse(fileText, emptyList()).first
        }

        val (deduped, skipped) = dedupe(effectiveCandidates, existingNames)
        return ImportResult(deduped, skipped, success = true)
    }

    private fun dedupe(candidates: List<String>, existingNames: List<String>): Pair<List<String>, Int> {
        val existingNormalized = existingNames.map { it.trim().lowercase() }.toSet()
        val seen = mutableSetOf<String>()
        val result = mutableListOf<String>()
        var skipped = 0
        for (raw in candidates) {
            val name = raw.trim()
            if (name.isBlank()) continue
            val key = name.lowercase()
            if (key in seen || key in existingNormalized) {
                skipped++
                continue
            }
            seen.add(key)
            result.add(name.split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercaseChar() } })
        }
        return Pair(result, skipped)
    }

    /**
     * Parses CSV content. Supports:
     *  - A header row containing "name"/"item" column (case-insensitive), or
     *  - No header at all (first column of every row is treated as the name).
     */
    private fun parseCsv(text: String): List<String> {
        val lines = text.split("\r\n", "\r", "\n").map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val firstRowCells = splitCsvLine(lines[0])
        val headerIndex = firstRowCells.indexOfFirst {
            it.trim().lowercase() in setOf("name", "item", "item name", "title", "grocery", "product")
        }

        return if (headerIndex >= 0) {
            lines.drop(1).mapNotNull { line ->
                val cells = splitCsvLine(line)
                cells.getOrNull(headerIndex)?.trim()?.takeIf { it.isNotBlank() }
            }
        } else {
            // No recognizable header: treat first cell of every row as item name.
            lines.mapNotNull { line ->
                splitCsvLine(line).firstOrNull()?.trim()?.takeIf { it.isNotBlank() }
            }
        }
    }

    private fun splitCsvLine(line: String): List<String> {
        // Minimal CSV split handling quoted commas.
        val cells = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (c in line) {
            when {
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    cells.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(c)
            }
        }
        cells.add(sb.toString())
        return cells
    }

    /**
     * Parses JSON content: an array of strings, or an array of objects with
     * a name/item/title field, or an object containing an "items" array of
     * either shape.
     */
    private fun parseJson(text: String): List<String> {
        val trimmed = text.trim()
        return try {
            when {
                trimmed.startsWith("[") -> extractFromJsonArray(JSONArray(trimmed))
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    val itemsArray = obj.optJSONArray("items") ?: obj.optJSONArray("groceryItems")
                    if (itemsArray != null) extractFromJsonArray(itemsArray) else emptyList()
                }
                else -> emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun extractFromJsonArray(array: JSONArray): List<String> {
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
                else -> { /* ignore */ }
            }
        }
        return results
    }

    private fun readText(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = uri.lastPathSegment ?: ""
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    name = cursor.getString(idx) ?: name
                }
            }
        } catch (e: Exception) {
            // Ignore; fall back to lastPathSegment.
        }
        return name
    }
}
