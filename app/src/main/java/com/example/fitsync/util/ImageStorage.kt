package com.example.fitsync.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

// სურათების კოპირება აპლიკაციის საკუთარ (private) საქაღალდეში,
// რომ გალერეადან წაშლის შემთხვევაშიც ხელმისაწვდომი დარჩეს
object ImageStorage {

    private const val IMAGES_DIR = "images"

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, IMAGES_DIR).apply { mkdirs() }
            val mimeType = context.contentResolver.getType(uri)
            val extension = if (mimeType == "image/gif") "gif" else "jpg"
            val outFile = File(dir, "${UUID.randomUUID()}.$extension")

            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null

            Uri.fromFile(outFile).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
