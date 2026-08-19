// File: util/ExportManager.kt
package com.grocerygirlfall.app.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.data.entity.PlayerProgress
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat { PDF, PNG, BOTH }

object ExportManager {

    // Arcade Quest palette, mirrored as raw ints for direct Canvas drawing.
    private val BG = Color.parseColor("#0B0705")
    private val SURFACE = Color.parseColor("#1D140D")
    private val SURFACE_CARD = Color.parseColor("#20160E")
    private val PRIMARY = Color.parseColor("#FFAA75")
    private val ACCENT = Color.parseColor("#FF8A65")
    private val PRIMARY_DARK = Color.parseColor("#E69560")
    private val PRIMARY_LIGHT = Color.parseColor("#FFCC99")
    private val WHITE = Color.parseColor("#FFFFFF")
    private val WHITE_FADED = Color.parseColor("#B3FFFFFF")

    private val FILE_DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault())

    // ─────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────

    /**
     * Generates the requested report format(s) for the given items/range and
     * saves them to the device. Returns the list of created file Uris.
     */
    fun exportReport(
        context: Context,
        items: List<GroceryItem>,
        progress: PlayerProgress,
        rangeLabel: String,
        format: ExportFormat
    ): List<Uri> {
        val results = mutableListOf<Uri>()
        val stamp = FILE_DATE_FORMAT.format(Date())

        if (format == ExportFormat.PDF || format == ExportFormat.BOTH) {
            val pdfBytes = buildPdfReport(items, progress, rangeLabel)
            val uri = saveBytes(context, "GroceryQuest_$stamp.pdf", "application/pdf", pdfBytes)
            uri?.let { results.add(it) }
        }
        if (format == ExportFormat.PNG || format == ExportFormat.BOTH) {
            val pngBytes = buildPngCard(items, progress, rangeLabel)
            val uri = saveBytes(context, "GroceryQuest_$stamp.png", "image/png", pngBytes)
            uri?.let { results.add(it) }
        }
        return results
    }

    fun buildShareIntent(uris: List<Uri>): Intent {
        return if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = mimeTypeFor(uris[0])
                putExtra(Intent.EXTRA_STREAM, uris[0])
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "*/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    private fun mimeTypeFor(uri: Uri): String =
        if (uri.toString().endsWith(".pdf")) "application/pdf" else "image/png"

    // ─────────────────────────────────────────────────────────────
    // PDF generation — dark arcade-styled report, dynamically sized
    // ─────────────────────────────────────────────────────────────

    private fun buildPdfReport(
        items: List<GroceryItem>,
        progress: PlayerProgress,
        rangeLabel: String
    ): ByteArray {
        val pageWidth = 595 // A4 width in points @72dpi
        val margin = 36f

        val notInCart = items.filter { !it.isInCart }
        val inCart = items.filter { it.isInCart }

        val rowHeight = 22f
        val estimatedHeight = (260 + (items.size.coerceAtLeast(1)) * rowHeight + 160).toInt()
        val pageHeight = estimatedHeight.coerceAtLeast(500)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        canvas.drawColor(BG)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        var y = margin

        // Header banner
        paint.color = SURFACE
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 80f), 16f, 16f, paint)
        paint.color = PRIMARY
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + 80f), 16f, 16f, paint)
        paint.style = Paint.Style.FILL

        paint.color = WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 22f
        canvas.drawText("GROCERY GIRL FALL", margin + 20f, y + 32f, paint)

        paint.color = PRIMARY_LIGHT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 13f
        canvas.drawText("Quest Log Report \u00b7 $rangeLabel", margin + 20f, y + 54f, paint)

        y += 96f

        // Player stats card
        val statsHeight = 70f
        paint.color = SURFACE_CARD
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + statsHeight), 14f, 14f, paint)
        paint.color = PRIMARY_DARK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(margin, y, pageWidth - margin, y + statsHeight), 14f, 14f, paint)
        paint.style = Paint.Style.FILL

        paint.color = WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 14f
        canvas.drawText("Level ${progress.level}", margin + 20f, y + 28f, paint)
        canvas.drawText("${progress.currentStreak}-Day Streak", margin + 200f, y + 28f, paint)
        canvas.drawText("${progress.coins} Coins", margin + 380f, y + 28f, paint)

        paint.color = WHITE_FADED
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 11f
        canvas.drawText(
            "${progress.currentXp}/${progress.xpRequiredForNextLevel()} XP to next level",
            margin + 20f, y + 48f, paint
        )
        canvas.drawText(
            "Longest streak: ${progress.longestStreak} days",
            margin + 200f, y + 48f, paint
        )
        canvas.drawText(
            "Items completed: ${progress.totalItemsCompleted}",
            margin + 380f, y + 48f, paint
        )

        y += statsHeight + 28f

        val contentWidth = pageWidth - margin * 2

        if (notInCart.isNotEmpty()) {
            y = drawSectionHeader(canvas, paint, "TO BUY", margin, y, contentWidth)
            for (item in notInCart) {
                y = drawItemRow(canvas, paint, item, margin, y, checked = false)
            }
            y += 12f
        }

        if (inCart.isNotEmpty()) {
            y = drawSectionHeader(canvas, paint, "IN CART / PURCHASED", margin, y, contentWidth)
            for (item in inCart) {
                y = drawItemRow(canvas, paint, item, margin, y, checked = true)
            }
            y += 12f
        }

        if (items.isEmpty()) {
            paint.color = WHITE_FADED
            paint.textSize = 13f
            canvas.drawText("No items in this date range.", margin, y + 10f, paint)
            y += 30f
        }

        // Footer
        paint.color = PRIMARY_DARK
        paint.strokeWidth = 1f
        canvas.drawLine(margin, y, pageWidth - margin, y, paint)
        y += 20f
        paint.color = PRIMARY_LIGHT
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText(
            "Total: ${items.size}   \u00b7   Remaining: ${notInCart.size}   \u00b7   Purchased: ${inCart.size}",
            margin, y, paint
        )

        document.finishPage(page)

        val output = ByteArrayOutputStream()
        document.writeTo(output)
        document.close()
        return output.toByteArray()
    }

    private fun drawSectionHeader(
        canvas: Canvas, paint: Paint, title: String, x: Float, y: Float, width: Float
    ): Float {
        paint.color = ACCENT
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 13f
        canvas.drawText(title, x, y + 14f, paint)
        paint.strokeWidth = 1f
        canvas.drawLine(x, y + 20f, x + width, y + 20f, paint)
        return y + 34f
    }

    private fun drawItemRow(
        canvas: Canvas, paint: Paint, item: GroceryItem, x: Float, y: Float, checked: Boolean
    ): Float {
        val boxSize = 14f
        paint.style = Paint.Style.STROKE
        paint.color = if (checked) PRIMARY else PRIMARY_DARK
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(x, y, x + boxSize, y + boxSize), 3f, 3f, paint)
        if (checked) {
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(RectF(x + 2f, y + 2f, x + boxSize - 2f, y + boxSize - 2f), 2f, 2f, paint)
        }
        paint.style = Paint.Style.FILL

        paint.color = WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 12.5f
        val amount = if (item.hasAmount()) "  (${item.getFormattedAmount()})" else ""
        canvas.drawText("${item.name}$amount", x + boxSize + 10f, y + boxSize - 2f, paint)

        return y + 22f
    }

    // ─────────────────────────────────────────────────────────────
    // PNG generation — compact shareable "quest card"
    // ─────────────────────────────────────────────────────────────

    private fun buildPngCard(
        items: List<GroceryItem>,
        progress: PlayerProgress,
        rangeLabel: String
    ): ByteArray {
        val width = 720
        val maxVisibleItems = 14
        val visibleItems = items.take(maxVisibleItems)
        val overflow = (items.size - maxVisibleItems).coerceAtLeast(0)

        val rowHeight = 34
        val height = 340 + visibleItems.size * rowHeight + (if (overflow > 0) 30 else 0)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(BG)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val margin = 32f
        var y = margin

        paint.color = SURFACE
        canvas.drawRoundRect(RectF(margin, y, width - margin, y + 100f), 20f, 20f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = PRIMARY
        paint.strokeWidth = 3f
        canvas.drawRoundRect(RectF(margin, y, width - margin, y + 100f), 20f, 20f, paint)
        paint.style = Paint.Style.FILL

        paint.color = WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 30f
        canvas.drawText("GROCERY GIRL FALL", margin + 24f, y + 42f, paint)
        paint.color = PRIMARY_LIGHT
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Quest Log \u00b7 $rangeLabel", margin + 24f, y + 70f, paint)

        y += 118f

        paint.color = SURFACE_CARD
        canvas.drawRoundRect(RectF(margin, y, width - margin, y + 84f), 16f, 16f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = PRIMARY_DARK
        paint.strokeWidth = 2f
        canvas.drawRoundRect(RectF(margin, y, width - margin, y + 84f), 16f, 16f, paint)
        paint.style = Paint.Style.FILL

        val colWidth = (width - margin * 2) / 3
        drawStatColumn(canvas, paint, "LEVEL", "${progress.level}", margin, y, colWidth)
        drawStatColumn(canvas, paint, "STREAK", "${progress.currentStreak}d", margin + colWidth, y, colWidth)
        drawStatColumn(canvas, paint, "COINS", "${progress.coins}", margin + colWidth * 2, y, colWidth)

        y += 104f

        paint.color = ACCENT
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 16f
        canvas.drawText("ITEMS (${items.size})", margin, y, paint)
        y += 16f
        paint.color = PRIMARY_DARK
        paint.strokeWidth = 1f
        canvas.drawLine(margin, y, width - margin, y, paint)
        y += 24f

        for (item in visibleItems) {
            val boxSize = 18f
            paint.style = Paint.Style.STROKE
            paint.color = if (item.isInCart) PRIMARY else PRIMARY_DARK
            paint.strokeWidth = 2f
            canvas.drawRoundRect(RectF(margin, y - 14f, margin + boxSize, y - 14f + boxSize), 4f, 4f, paint)
            if (item.isInCart) {
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(
                    RectF(margin + 3f, y - 11f, margin + boxSize - 3f, y - 14f + boxSize - 3f), 3f, 3f, paint
                )
            }
            paint.style = Paint.Style.FILL
            paint.color = if (item.isInCart) WHITE_FADED else WHITE
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 16f
            val amount = if (item.hasAmount()) "  (${item.getFormattedAmount()})" else ""
            canvas.drawText("${item.name}$amount", margin + boxSize + 14f, y, paint)
            y += rowHeight
        }

        if (overflow > 0) {
            paint.color = PRIMARY_LIGHT
            paint.textSize = 14f
            canvas.drawText("+ $overflow more item(s)", margin + 32f, y, paint)
        }

        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        bitmap.recycle()
        return output.toByteArray()
    }

    private fun drawStatColumn(canvas: Canvas, paint: Paint, label: String, value: String, x: Float, y: Float, colWidth: Float) {
        val centerX = x + colWidth / 2f
        paint.color = WHITE_FADED
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 11f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(label, centerX, y + 24f, paint)

        paint.color = PRIMARY
        paint.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        paint.textSize = 24f
        canvas.drawText(value, centerX, y + 58f, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    // ─────────────────────────────────────────────────────────────
    // File saving (MediaStore on Q+, legacy Downloads dir below)
    // ─────────────────────────────────────────────────────────────

    private fun saveBytes(context: Context, fileName: String, mimeType: String, bytes: ByteArray): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveViaMediaStore(context, fileName, mimeType, bytes)
        } else {
            saveViaLegacy(context, fileName, bytes)
        }
    }

    @Suppress("DEPRECATION")
    private fun saveViaMediaStore(context: Context, fileName: String, mimeType: String, bytes: ByteArray): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val itemUri = resolver.insert(collection, contentValues) ?: return null

        return try {
            resolver.openOutputStream(itemUri)?.use { stream -> stream.write(bytes) }
            contentValues.clear()
            contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(itemUri, contentValues, null, null)
            itemUri
        } catch (e: IOException) {
            resolver.delete(itemUri, null, null)
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun saveViaLegacy(context: Context, fileName: String, bytes: ByteArray): Uri? {
        return try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            downloadsDir.mkdirs()
            val file = File(downloadsDir, fileName)
            FileOutputStream(file).use { it.write(bytes) }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            null
        }
    }
}
