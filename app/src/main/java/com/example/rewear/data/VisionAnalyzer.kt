package com.example.rewear.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object VisionAnalyzer {

    suspend fun analyzeImage(context: Context, uri: Uri): List<VisionLabelDto> {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val options = ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.55f)
                .build()
            val labeler = ImageLabeling.getClient(options)

            suspendCancellableCoroutine { continuation ->
                labeler.process(image)
                    .addOnSuccessListener { labels ->
                        val mapped = labels
                            .sortedByDescending { it.confidence }
                            .take(6)
                            .map { VisionLabelDto(text = it.text, confidence = it.confidence) }
                        if (continuation.isActive) {
                            continuation.resume(mapped)
                        }
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) {
                            continuation.resume(emptyList())
                        }
                    }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
