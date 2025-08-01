package com.mj.mlkitplayground

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mj.mlkit.document_scanner.DocumentScannerRepository
import com.mj.mlkit.face_detection.FaceDetectionRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var scannerRepo: DocumentScannerRepository

    @Inject
    lateinit var faceDetectionRepo: FaceDetectionRepository


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val scannerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val success = scannerRepo.handleScanResult(this@MainActivity, result.data)
                    if (success) {
                        Toast.makeText(this, "이미지 저장 완료", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            val imagePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                if (uri == null) {
                    Toast.makeText(this@MainActivity, "uri is null", Toast.LENGTH_SHORT).show()
                    return@rememberLauncherForActivityResult
                }
                faceDetectionRepo.start(uri)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(WindowInsets.statusBars.asPaddingValues())
                    .padding(WindowInsets.navigationBars.asPaddingValues())
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Feature.entries.forEach { feature ->
                    Button(
                        onClick = {
                            when (feature) {
                                Feature.DOCUMENT_SCANNER -> scannerRepo.start(this@MainActivity, scannerLauncher)
                                Feature.FACE_DETECTION -> imagePickerLauncher.launch("image/*")
                            }
                        }
                    ) {
                        Text(feature.name)
                    }
                }
            }


        }
    }


}
