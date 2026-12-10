package com.example.ufa.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabel
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume

/**
 * Classifies a room photo as Bedroom, Kitchen, Bathroom or Living room.
 *
 * 1. ML Kit Image Labeling (bundled model, runs on the phone, no internet)
 *    finds objects in the photo, e.g. "Bed", "Couch", "Sink" with a confidence.
 * 2. Each label is matched against keywords for every room type and its
 *    confidence is added to that room type's score.
 * 3. The room type with the highest score wins. If nothing matches, we return
 *    null and the user picks the type by hand.
 */
object RoomClassifier {

    // Keywords that point to each room type (compared in lower case)
    private val KEYWORDS = mapOf(
        "Bedroom" to listOf(
            "bed", "bedroom", "pillow", "duvet", "blanket", "mattress", "quilt",
            "wardrobe", "nightstand", "bunk"
        ),
        "Kitchen" to listOf(
            "kitchen", "oven", "stove", "microwave", "refrigerator", "fridge", "cutlery",
            "tableware", "cookware", "cup", "plate", "bowl", "kettle", "countertop",
            "food", "dishwasher", "pan", "pot"
        ),
        "Bathroom" to listOf(
            "bathroom", "toilet", "bathtub", "bath", "shower", "towel", "tile",
            "plumbing", "washbasin"
        ),
        "Living room" to listOf(
            "couch", "sofa", "television", "tv", "living room", "armchair", "cushion",
            "fireplace", "rug", "carpet", "curtain", "shelf", "bookcase", "coffee table"
        )
    )

    // Only keep labels ML Kit is at least 50% sure about
    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder().setConfidenceThreshold(0.5f).build()
    )

    /** Returns the detected room type, or null if the photo doesn't match any type. */
    suspend fun classify(context: Context, filePath: String): String? {
        val labels = runCatching { label(context, filePath) }.getOrDefault(emptyList())
        return pickRoomType(labels)
    }

    // ML Kit works with callbacks; this turns the callback into a suspend function
    private suspend fun label(context: Context, filePath: String): List<ImageLabel> {
        // fromFilePath also reads the EXIF rotation, so portrait photos work
        val image = InputImage.fromFilePath(context, Uri.fromFile(File(filePath)))
        return suspendCancellableCoroutine { cont ->
            labeler.process(image)
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(emptyList()) }
        }
    }

    private fun pickRoomType(labels: List<ImageLabel>): String? {
        val scores = mutableMapOf<String, Float>()
        for (label in labels) {
            val text = label.text.lowercase()
            for ((roomType, words) in KEYWORDS) {
                if (words.any { text.contains(it) }) {
                    scores[roomType] = (scores[roomType] ?: 0f) + label.confidence
                }
            }
        }
        return scores.maxByOrNull { it.value }?.key
    }
}