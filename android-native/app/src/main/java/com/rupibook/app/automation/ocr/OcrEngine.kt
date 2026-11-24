package com.rupibook.app.automation.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.InputStream

/**
 * ML Kit Text Recognition v2 wrapper.
 * Extracts text from images (receipts, bills, etc.) for expense capture.
 */
open class OcrEngine(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val recognizer: TextRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

  /**
   * Processes an image URI and returns extracted text.
   * Caller must handle lifecycle (close recognizer when done).
   */
  suspend fun processImageUri(uri: Uri): OcrResult = withContext(Dispatchers.IO) {
    try {
      val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?:
        throw IllegalArgumentException("Cannot open input stream for URI: $uri")

      val bitmap = BitmapFactory.decodeStream(inputStream)
      inputStream.close()

      if (bitmap == null) {
        return@withContext OcrResult(success = false, text = "", error = "Failed to decode bitmap")
      }

      processBitmap(bitmap)
    } catch (e: Exception) {
      OcrResult(success = false, text = "", error = e.message ?: "Unknown error")
    }
  }

  /**
   * Processes a bitmap and returns extracted text.
   */
  suspend fun processBitmap(bitmap: Bitmap): OcrResult = withContext(Dispatchers.IO) {
    try {
      val image = InputImage.fromBitmap(bitmap, 0)
      val result = recognizer.process(image).await()

      val fullText = result.text
      val blocks = result.textBlocks.map { block ->
        OcrBlock(
          text = block.text,
          cornerPoints = block.cornerPoints?.map { corner -> corner.x.toInt() to corner.y.toInt() } ?: emptyList(),
          recognizedLanguage = block.recognizedLanguage ?: "unknown"
        )
      }

      OcrResult(success = true, text = fullText, blocks = blocks)
    } catch (e: Exception) {
      OcrResult(success = false, text = "", error = e.message ?: "OCR processing failed")
    }
  }

  /**
   * Closes the recognizer to free resources.
   */
  fun close() {
    scope.coroutineContext.cancelChildren()
    recognizer.close()
  }

  data class OcrResult(
    val success: Boolean,
    val text: String,
    val blocks: List<OcrBlock> = emptyList(),
    val error: String? = null
  )

  data class OcrBlock(
    val text: String,
    val cornerPoints: List<Pair<Int, Int>>,
    val recognizedLanguage: String
  )
}

/**
 * Lifecycle-aware OCR engine that auto-closes when LifecycleOwner is destroyed.
 */
class LifecycleOcrEngine(
  context: Context,
  lifecycleOwner: LifecycleOwner
) : OcrEngine(context) {

  init {
    lifecycleOwner.lifecycle.addObserver(object : androidx.lifecycle.DefaultLifecycleObserver {
      override fun onDestroy(owner: LifecycleOwner) {
        close()
      }
    })
  }
}