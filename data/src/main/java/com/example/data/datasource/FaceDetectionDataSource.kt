package com.example.data.datasource
import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class FaceDetectionDataSource(private val context: Context) {

    private val detectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .build()

    private val detector = FaceDetection.getClient(detectorOptions)

    suspend fun hasFace(uri: Uri): Boolean = suspendCancellableCoroutine { continuation ->
        try {
            val image = InputImage.fromFilePath(context, uri)

            detector.process(image)
                .addOnSuccessListener { faces ->
                    if (continuation.isActive) {
                        continuation.resume(faces.isNotEmpty())
                    }
                }
                .addOnFailureListener {
                    // Detection failed for this image — treat as "no face" rather than crashing
                    if (continuation.isActive) {
                        continuation.resume(false)
                    }
                }
        } catch (e: Exception) {
            // Corrupt image / unreadable file — don't crash the whole scan
            if (continuation.isActive) {
                continuation.resume(false)
            }
        }
    }
}