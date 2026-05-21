package com.grocerygirlfall.app.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.grocerygirlfall.app.data.entity.GroceryItem
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportManager {

    private val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault())
    private val DISPLAY_DATE_FORMAT = SimpleDateFormat("MMMM d, yyyy 'at' h:mm a", Locale.getDefault())

    /**
     * Exports the grocery list to a .txt file.
     * On Android Q+ uses MediaStore; below Q uses a file in the Downloads dir.
     *
     * @return The Uri of the created file, or null on failure.
     */
    fun exportToTxt(context: Context, items: List<GroceryItem>): Uri? {
        val content = buildFileContent(items)
        val fileName = "GroceryList_${DATE_FORMAT.format(Date())}.txt"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            exportViaMediaStore(context, fileName, content)
        } else {
            exportViaLegacy(context, fileName, content)
        }
    }

    private fun buildFileContent(items: List<GroceryItem>): String {
        val sb = StringBuilder()
        sb.appendLine("============================")
        sb.appendLine("  GROCERY GIRL FALL - LIST  ")
        sb.appendLine("  ${DISPLAY_DATE_FORMAT.format(Date())}  ")
        sb.appendLine("============================")
        sb.appendLine()

        val notInCart = items.filter { !it.isInCart }
        val inCart = items.filter { it.isInCart }

        if (notInCart.isNotEmpty()) {
            sb.appendLine("TO BUY:")
            notInCart.forEach { item ->
                val amount = if (item.hasAmount()) " (${item.getFormattedAmount()})" else ""
                sb.appendLine("  [ ] ${item.name}$amount")
            }
            sb.appendLine()
        }

        if (inCart.isNotEmpty()) {
            sb.appendLine("IN CART / PURCHASED:")
            inCart.forEach { item ->
                val amount = if (item.hasAmount()) " (${item.getFormattedAmount()})" else ""
                sb.appendLine("  [x] ${item.name}$amount")
            }
            sb.appendLine()
        }

        sb.appendLine("----------------------------")
        sb.appendLine("Total items: ${items.size}")
        sb.appendLine("Remaining:   ${notInCart.size}")
        sb.appendLine("In cart:     ${inCart.size}")

        return sb.toString()
    }

    @Suppress("DEPRECATION")
    private fun exportViaMediaStore(context: Context, fileName: String, content: String): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val itemUri = resolver.insert(collection, contentValues) ?: return null

        return try {
            resolver.openOutputStream(itemUri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
            }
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
    private fun exportViaLegacy(context: Context, fileName: String, content: String): Uri? {
        return try {
            val downloadsDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            downloadsDir.mkdirs()
            val file = File(downloadsDir, fileName)
            FileOutputStream(file).use { it.write(content.toByteArray(Charsets.UTF_8)) }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            null
        }
    }

    /** Builds a share Intent for the exported file Uri. */
    fun buildShareIntent(uri: Uri): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Builds a view Intent so the user can open the file in a text viewer. */
    fun buildViewIntent(uri: Uri): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "text/plain")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
