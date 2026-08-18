package com.example.facerecognitionapp.details
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.facerecognitionapp.databinding.ActivityDetailBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_URI = "extra_image_uri"
    }

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uriString = intent.getStringExtra(EXTRA_IMAGE_URI) ?: return
        val uri = Uri.parse(uriString)

        lifecycleScope.launch {
            val boxedBitmap = withContext(Dispatchers.Default) {
                drawFaceBoxes(uri)
            }
            binding.detailImageView.setImageBitmap(boxedBitmap)
        }
    }

    private suspend fun drawFaceBoxes(uri: Uri): Bitmap {
        val original = MediaStore.Images.Media.getBitmap(contentResolver, uri)
        val mutableBitmap = original.copy(Bitmap.Config.ARGB_8888, true)

        val detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .build()
        )

        val inputImage = InputImage.fromBitmap(mutableBitmap, 0)

        val faces = kotlinx.coroutines.suspendCancellableCoroutine<List<com.google.mlkit.vision.face.Face>> { cont ->
            detector.process(inputImage)
                .addOnSuccessListener { if (cont.isActive) cont.resume(it) {} }
                .addOnFailureListener { if (cont.isActive) cont.resume(emptyList()) {} }
        }

        val canvas = Canvas(mutableBitmap)
        val paint = Paint().apply {
            color = Color.GREEN
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }

        faces.forEach { face ->
            canvas.drawRect(face.boundingBox, paint)
        }

        return mutableBitmap
    }
}