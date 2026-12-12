package com.example.ufa.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

// Creates photo files inside the app's private storage
object PhotoStorage {
    private const val FOLDER = "room_photos"
    private const val MAX_SIDE = 1600      // px: plenty for a phone screen
    private const val JPEG_QUALITY = 80    // %: visually the same, much smaller file

    fun newPhotoFile(context: Context): File {
        val dir = File(context.filesDir, FOLDER).apply { mkdirs() }
        return File(dir, "room_${System.currentTimeMillis()}.jpg")
    }

    // A content:// address that the camera app is allowed to write to
    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    /**
     * Mobile optimisation: camera photos are big (12+ MP, 3–5 MB).
     * This resizes the photo so its longest side is at most 1600 px,
     * turns it the right way up, and saves it as JPEG 80%.
     * Result: ~200–400 KB per photo → less storage, faster loading, less memory.
     * Runs on Dispatchers.IO so the screen never freezes.
     */
    suspend fun compress(path: String) = withContext(Dispatchers.IO) {
        runCatching {
            // 1. Read only the size (no pixels yet) to decide how much to shrink
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val longest = max(bounds.outWidth, bounds.outHeight)
            if (longest <= 0) return@runCatching

            // 2. Decode at a smaller size straight away (saves memory): 2x, 4x, 8x…
            var sample = 1
            while (longest / (sample * 2) >= MAX_SIDE) sample *= 2
            val decoded = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
                ?: return@runCatching

            // 3. Exact resize + rotation from the photo's EXIF data (portrait photos)
            val scale = MAX_SIDE.toFloat() / max(decoded.width, decoded.height)
            val matrix = Matrix().apply {
                if (scale < 1f) postScale(scale, scale)
                postRotate(rotationOf(path))
            }
            val output = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

            // 4. Write to a temporary file, then replace the original (safe if something fails)
            val temp = File("$path.tmp")
            FileOutputStream(temp).use { output.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            temp.renameTo(File(path))

            if (output !== decoded) output.recycle()
            decoded.recycle()
        }
    }

    private fun rotationOf(path: String): Float =
        when (ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
}