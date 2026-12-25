package com.uees.facescan.capture

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.nio.ByteBuffer

/** Medidas rápidas de calidad de un fotograma de la vista previa. */
data class FrameQuality(
    /** Luminancia media, de 0 (negro) a 255 (blanco). */
    val brightness: Float,
    /** Varianza del Laplaciano: más alta significa imagen más nítida. */
    val sharpness: Float
)

/**
 * Calcula brillo y nitidez sobre el plano Y (luminancia) muestreando 1 de cada 4 píxeles.
 * Es una guía para el operador, no una medición.
 */
class FrameQualityAnalyzer(
    private val onResult: (FrameQuality) -> Unit
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val rowStride = plane.rowStride
            val pixelStride = plane.pixelStride
            val width = image.width
            val height = image.height

            var count = 0
            var lumaSum = 0L
            var lapSum = 0.0
            var lapSqSum = 0.0

            var y = 1
            while (y < height - 1) {
                var x = 1
                while (x < width - 1) {
                    val center = luma(buffer, y * rowStride + x * pixelStride)
                    val left = luma(buffer, y * rowStride + (x - 1) * pixelStride)
                    val right = luma(buffer, y * rowStride + (x + 1) * pixelStride)
                    val up = luma(buffer, (y - 1) * rowStride + x * pixelStride)
                    val down = luma(buffer, (y + 1) * rowStride + x * pixelStride)

                    val laplacian = 4 * center - left - right - up - down
                    lumaSum += center
                    lapSum += laplacian
                    lapSqSum += laplacian.toDouble() * laplacian
                    count++
                    x += STEP
                }
                y += STEP
            }

            if (count > 0) {
                val meanLap = lapSum / count
                val variance = lapSqSum / count - meanLap * meanLap
                onResult(FrameQuality(lumaSum.toFloat() / count, variance.toFloat()))
            }
        } finally {
            image.close()
        }
    }

    private fun luma(buffer: ByteBuffer, index: Int): Int = buffer.get(index).toInt() and 0xFF

    private companion object {
        const val STEP = 4
    }
}
