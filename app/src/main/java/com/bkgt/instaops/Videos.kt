package com.bkgt.instaops

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

object Videos {

    fun dir(ctx: Context): File = File(ctx.filesDir, "videos").apply { mkdirs() }

    fun file(ctx: Context, r: Reel): File? =
        if (r.file.isBlank()) null else File(dir(ctx), r.file).takeIf { it.exists() }

    /** Copies a video picked from the gallery into private storage. Returns (file name, title). */
    fun importUri(ctx: Context, uri: Uri): Pair<String, String>? {
        return try {
            var display = "video"
            ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) display = c.getString(idx) ?: "video"
            }
            val base = display.substringBeforeLast('.')
            val name = "imp_${System.currentTimeMillis()}.mp4"
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                File(dir(ctx), name).outputStream().use { out -> input.copyTo(out) }
            } ?: return null
            name to base
        } catch (e: Exception) {
            null
        }
    }

    fun thumbnail(file: File): Bitmap? {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(file.absolutePath)
            r.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        } catch (e: Exception) {
            null
        } finally {
            try {
                r.release()
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    fun copyText(ctx: Context, label: String, text: String) {
        val cm = ctx.getSystemService(ClipboardManager::class.java)
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    /**
     * Copies the caption to the clipboard (Instagram ignores captions sent through share intents),
     * then opens Instagram with the video. Falls back to the Android share sheet.
     */
    fun shareToInstagram(ctx: Context, r: Reel) {
        val f = file(ctx, r)
        if (f == null) {
            Toast.makeText(ctx, "Video file not found", Toast.LENGTH_SHORT).show()
            return
        }
        if (r.caption.isNotBlank()) {
            copyText(ctx, "caption", r.caption)
            Toast.makeText(ctx, "Caption copied: paste it in Instagram", Toast.LENGTH_LONG).show()
        }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("video", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            ctx.startActivity(Intent(send).setPackage("com.instagram.android"))
        } catch (e: Exception) {
            try {
                ctx.startActivity(Intent.createChooser(send, "Share video"))
            } catch (e2: Exception) {
                Toast.makeText(ctx, "No app can receive this video", Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Saves a copy in the phone gallery (Movies/InstaOps) so any Instagram copy can pick it. */
    fun saveToGallery(ctx: Context, r: Reel): Boolean {
        val f = file(ctx, r) ?: return false
        if (Build.VERSION.SDK_INT < 29) return false
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "instaops_${r.file}")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/InstaOps")
        }
        val uri = ctx.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: return false
        ctx.contentResolver.openOutputStream(uri)?.use { out ->
            f.inputStream().use { it.copyTo(out) }
        } ?: return false
        return true
    }
}
