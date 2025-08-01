package com.mj.mlkit.document_scanner

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest

interface DocumentScannerRepository {
    fun start(activity: Activity, launcher: ActivityResultLauncher<IntentSenderRequest>)
    fun handleScanResult(activity: Activity, intent : Intent?): Boolean
}