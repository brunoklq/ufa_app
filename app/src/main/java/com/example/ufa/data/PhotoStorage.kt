package com.example.ufa.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Creates photo files inside the app's private storage
object PhotoStorage {
    private const val FOLDER = "room_photos"

    fun newPhotoFile(context: Context): File {
        val dir = File(context.filesDir, FOLDER).apply { mkdirs() }
        return File(dir, "room_${System.currentTimeMillis()}.jpg")
    }

    // A content:// address that the camera app is allowed to write to
    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}