package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

object GuideFileExporter {
  const val ASSET_FILENAME = "Talamik_Grammar_and_Complete_Lexicon.txt"
  const val DISPLAY_FILENAME = "Talamik_Grammar_and_Complete_Lexicon.txt"
  const val MIME_TYPE = "text/plain"

  fun readGuideBytes(context: Context): ByteArray {
    return context.assets.open(ASSET_FILENAME).use { it.readBytes() }
  }

  fun readGuideText(context: Context): String {
    return context.assets.open(ASSET_FILENAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
  }

  /**
   * Saves the bundled guide .txt file directly to the public Downloads folder on Android 10+
   * (zero runtime storage permissions required via MediaStore.Downloads).
   * Returns a human-readable location message on success, or null if SAF fallback should be used.
   */
  fun saveToDownloads(context: Context): Result<String> {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
      return Result.failure(UnsupportedOperationException("Use Save As picker on Android 9 or lower."))
    }
    return runCatching {
      val bytes = readGuideBytes(context)
      val resolver = context.contentResolver
      val values =
        ContentValues().apply {
          put(MediaStore.Downloads.DISPLAY_NAME, DISPLAY_FILENAME)
          put(MediaStore.Downloads.MIME_TYPE, MIME_TYPE)
          put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
          put(MediaStore.Downloads.IS_PENDING, 1)
        }
      val uri =
        resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
          ?: error("Could not create file in Downloads.")
      resolver.openOutputStream(uri)?.use { out ->
        out.write(bytes)
        out.flush()
      } ?: error("Could not open Downloads output stream.")
      values.clear()
      values.put(MediaStore.Downloads.IS_PENDING, 0)
      resolver.update(uri, values, null, null)
      "Saved to Downloads/$DISPLAY_FILENAME"
    }
  }

  /** Writes the bundled guide .txt file to any SAF destination Uri selected by CreateDocument. */
  fun writeToUri(context: Context, destinationUri: Uri): Result<String> {
    return runCatching {
      val bytes = readGuideBytes(context)
      context.contentResolver.openOutputStream(destinationUri)?.use { out ->
        out.write(bytes)
        out.flush()
      } ?: error("Could not open selected location for writing.")
      "Saved $DISPLAY_FILENAME"
    }
  }

  /** Copies the guide into cache/guides and opens the Android share sheet for the .txt file. */
  fun shareGuideFile(context: Context): Result<Unit> {
    return runCatching {
      val dir = File(context.cacheDir, "guides").apply { mkdirs() }
      val file = File(dir, DISPLAY_FILENAME)
      file.writeBytes(readGuideBytes(context))
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      val intent =
        Intent(Intent.ACTION_SEND).apply {
          type = MIME_TYPE
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_SUBJECT, "Talamik Grammar & Complete Lexicon")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      context.startActivity(Intent.createChooser(intent, "Share Talamik Guide (.txt)"))
    }
  }
}
