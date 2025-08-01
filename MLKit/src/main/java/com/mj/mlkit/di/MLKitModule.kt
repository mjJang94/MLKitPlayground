package com.mj.mlkit.di

import android.content.Context
import com.mj.mlkit.document_scanner.DocumentDocumentScanner
import com.mj.mlkit.document_scanner.DocumentScannerRepository
import com.mj.mlkit.face_detection.FaceDetection
import com.mj.mlkit.face_detection.FaceDetectionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object MLKitModule {

    @Provides
    fun provideScannerRepository(@ApplicationContext context: Context): DocumentScannerRepository =
        DocumentDocumentScanner(context)

    @Provides
    fun provideFaceDetectionRepository(@ApplicationContext context: Context): FaceDetectionRepository =
        FaceDetection(context)
}