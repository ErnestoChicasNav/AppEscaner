package com.uees.facescan.capture

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import java.io.File

/**
 * Toma fotos una tras otra con [ImageCapture] hasta llegar al máximo de fotos o de tiempo,
 * o hasta que se llame a [stop]. Todos los callbacks llegan en el hilo principal.
 */
class ScanRecorder(
    private val context: Context,
    private val imageCapture: ImageCapture,
    private val lens: String,
    private val currentQuality: () -> FrameQuality?,
    private val onProgress: (Int) -> Unit,
    private val onFinished: (File, Int) -> Unit,
    private val onFailure: (String) -> Unit
) {
    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private var session: ScanSession? = null
    private var running = false

    fun start() {
        if (running) return
        session = ScanSession.create(context, lens)
        running = true
        captureNext()
    }

    /** Pide terminar; la foto en curso se guarda y luego se cierra la sesión. */
    fun stop() {
        running = false
    }

    private fun captureNext() {
        val current = session ?: return
        val limitReached = current.frameCount >= CaptureConfig.MAX_FRAMES ||
            current.elapsedMs() >= CaptureConfig.MAX_DURATION_MS
        if (!running || limitReached) {
            finish(current)
            return
        }

        val file = current.nextFrameFile()
        val options = ImageCapture.OutputFileOptions.Builder(file).build()
        imageCapture.takePicture(
            options,
            mainExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    current.recordFrame(file, currentQuality())
                    onProgress(current.frameCount)
                    captureNext()
                }

                override fun onError(exception: ImageCaptureException) {
                    running = false
                    current.writeMetadata("error")
                    session = null
                    onFailure(exception.message ?: "Error al tomar la foto")
                }
            }
        )
    }

    private fun finish(current: ScanSession) {
        running = false
        current.writeMetadata("completed")
        session = null
        onFinished(current.dir, current.frameCount)
    }
}
