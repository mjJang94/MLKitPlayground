package com.mj.mlkit.document_scanner

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions.RESULT_FORMAT_JPEG
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions.SCANNER_MODE_FULL
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class DocumentDocumentScanner @Inject constructor(
    private val context: Context
): DocumentScannerRepository {

    private val scanner = GmsDocumentScanning.getClient(
        GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(1)
            .setResultFormats(RESULT_FORMAT_JPEG)
            .setScannerMode(SCANNER_MODE_FULL)
            .build()
    )


    override fun start(activity: Activity, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        getScannerIntent(
            activity = activity,
            onSuccess = { intentSender ->
                launcher.launch(IntentSenderRequest.Builder(intentSender).build())
            },
            onFailure = { tr ->
                Log.w("DocumentScanner", tr)
            }
        )
    }

    override fun handleScanResult(activity: Activity, intent: Intent?): Boolean {
        val result = GmsDocumentScanningResult.fromActivityResultIntent(intent) ?: return false

        result.pages?.forEach { page ->
            saveImageToPicturesMediaStore(context, page.imageUri, formatTimestamp())
        }

        return true
    }

    private fun getScannerIntent(activity: Activity, onSuccess: (IntentSender) -> Unit, onFailure: (Exception) -> Unit) {
        scanner.getStartScanIntent(activity)
            .addOnSuccessListener { intentSender -> onSuccess(intentSender) }
            .addOnFailureListener { onFailure(it) }
    }

    private fun saveImageToPicturesMediaStore(context: Context, uri: Uri, filename: String): Uri? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/${context.packageName}")
        }

        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        imageUri?.let { outputUri ->
            resolver.openOutputStream(outputUri)?.use { outputStream ->
                resolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
        }

        return imageUri
    }

    private fun formatTimestamp(
        timestamp: Long = System.currentTimeMillis(),
        pattern: String = "yyyy-MM-dd HH:mm:ss",
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        return Instant.ofEpochMilli(timestamp)
            .atZone(zoneId)
            .format(formatter)
    }
}