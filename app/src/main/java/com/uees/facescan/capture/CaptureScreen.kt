package com.uees.facescan.capture

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Hito 0: vista previa de cámara con guía de encuadre, avisos de luz y nitidez, y un barrido que
 * guarda fotos con metadatos para el experimento de reconstrucción en PC.
 */
@Composable
fun CaptureScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = context as LifecycleOwner
    val previewView = remember { PreviewView(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var quality by remember { mutableStateOf<FrameQuality?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var frames by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    var recorder by remember { mutableStateOf<ScanRecorder?>(null) }

    LaunchedEffect(lensFacing) {
        try {
            val provider = context.awaitCameraProvider()
            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(previewView.surfaceProvider)
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(analysisExecutor, FrameQualityAnalyzer { quality = it })
            val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()

            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, selector, preview, capture, analysis)
            imageCapture = capture
        } catch (e: Exception) {
            message = "No se pudo abrir la cámara: ${e.message}"
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        FaceGuideOverlay(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(Color(0x99000000), RoundedCornerShape(12.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = qualityHint(quality), color = Color.White)
            quality?.let {
                Text(
                    text = "Luz %.0f · Nitidez %.0f".format(it.brightness, it.sharpness),
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
            Text(text = "Fotos: $frames / ${CaptureConfig.MAX_FRAMES}", color = Color.White)
            message?.let { Text(text = it, color = Color.White, fontSize = 12.sp) }

            Spacer(modifier = Modifier.padding(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        if (scanning) {
                            recorder?.stop()
                        } else {
                            val capture = imageCapture
                            if (capture != null) {
                                frames = 0
                                message = null
                                scanning = true
                                val newRecorder = ScanRecorder(
                                    context = context,
                                    imageCapture = capture,
                                    lens = if (lensFacing == CameraSelector.LENS_FACING_BACK) "back" else "front",
                                    currentQuality = { quality },
                                    onProgress = { frames = it },
                                    onFinished = { dir, count ->
                                        scanning = false
                                        message = "Guardadas $count fotos en ${dir.absolutePath}"
                                    },
                                    onFailure = { error ->
                                        scanning = false
                                        message = "Error: $error"
                                    }
                                )
                                recorder = newRecorder
                                newRecorder.start()
                            }
                        }
                    }
                ) {
                    Text(if (scanning) "Detener" else "Iniciar barrido")
                }
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(
                    enabled = !scanning,
                    onClick = {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    }
                ) {
                    Text("Cambiar cámara")
                }
            }
        }
    }
}

/** Óvalo que indica dónde debe quedar el rostro. */
@Composable
private fun FaceGuideOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val ovalWidth = size.width * 0.7f
        val ovalHeight = ovalWidth * 1.3f
        drawOval(
            color = Color.White.copy(alpha = 0.8f),
            topLeft = Offset((size.width - ovalWidth) / 2f, (size.height - ovalHeight) / 2f - size.height * 0.05f),
            size = Size(ovalWidth, ovalHeight),
            style = Stroke(width = 4.dp.toPx())
        )
    }
}

private fun qualityHint(q: FrameQuality?): String = when {
    q == null -> "Apunta al rostro"
    q.brightness < CaptureConfig.MIN_BRIGHTNESS -> "Poca luz: busca más iluminación"
    q.brightness > CaptureConfig.MAX_BRIGHTNESS -> "Demasiada luz: evita reflejos directos"
    q.sharpness < CaptureConfig.MIN_SHARPNESS -> "Imagen borrosa: mantén el celular estable"
    else -> "Imagen correcta"
}

private suspend fun Context.awaitCameraProvider(): ProcessCameraProvider = suspendCoroutine { cont ->
    val future = ProcessCameraProvider.getInstance(this)
    future.addListener({ cont.resume(future.get()) }, ContextCompat.getMainExecutor(this))
}
