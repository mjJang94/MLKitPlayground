package com.mj.mlkit.face_detection

import android.net.Uri

interface FaceDetectionRepository {

    fun start(uri: Uri)
}