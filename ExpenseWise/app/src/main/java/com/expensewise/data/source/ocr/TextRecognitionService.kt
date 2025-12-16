package com.expensewise.data.source.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class TextRecognitionService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val recognizer: TextRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    
    suspend fun recognizeTextFromImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val image = InputImage.fromFilePath(context, uri)
        recognizeText(image)
    }
    
    suspend fun recognizeTextFromBitmap(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizeText(image)
    }
    
    suspend fun recognizeTextFromPdf(uri: Uri): List<String> = withContext(Dispatchers.IO) {
        val results = mutableListOf<String>()
        
        val parcelFileDescriptor: ParcelFileDescriptor? = 
            context.contentResolver.openFileDescriptor(uri, "r")
        
        parcelFileDescriptor?.use { pfd ->
            val pdfRenderer = PdfRenderer(pfd)
            
            for (pageIndex in 0 until pdfRenderer.pageCount) {
                val page = pdfRenderer.openPage(pageIndex)
                
                // Create bitmap for the page
                val bitmap = Bitmap.createBitmap(
                    page.width * 2, // Higher resolution
                    page.height * 2,
                    Bitmap.Config.ARGB_8888
                )
                
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                
                // Recognize text from page
                val text = recognizeTextFromBitmap(bitmap)
                results.add(text)
                
                bitmap.recycle()
            }
            
            pdfRenderer.close()
        }
        
        results
    }
    
    private suspend fun recognizeText(image: InputImage): String = suspendCancellableCoroutine { continuation ->
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                continuation.resume(visionText.text)
            }
            .addOnFailureListener { exception ->
                continuation.resumeWithException(exception)
            }
    }
    
    fun close() {
        recognizer.close()
    }
}
