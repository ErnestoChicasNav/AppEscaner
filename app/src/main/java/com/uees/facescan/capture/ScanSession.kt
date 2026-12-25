package com.uees.facescan.capture

import android.content.Context
import android.os.Build
import android.os.SystemClock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Una carpeta con las fotos de un barrido y un metadata.json.
 *
 * Ruta en el celular: Android/data/com.uees.facescan/files/scans/<fecha_hora>/
 * Se puede copiar al PC con el Device Explorer de Android Studio o con `adb pull`.
 */
class ScanSession private constructor(
    val dir: File,
    private val lens: String
) {
    private val frames = JSONArray()
    private val startedAt = SystemClock.elapsedRealtime()
    private val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())

    val frameCount: Int get() = frames.length()

    fun elapsedMs(): Long = SystemClock.elapsedRealtime() - startedAt

    fun nextFrameFile(): File = File(dir, "frame_%04d.jpg".format(Locale.US, frameCount + 1))

    fun recordFrame(file: File, quality: FrameQuality?) {
        val entry = JSONObject()
        entry.put("file", file.name)
        entry.put("elapsed_ms", elapsedMs())
        if (quality != null) {
            entry.put("brightness", quality.brightness.toDouble())
            entry.put("sharpness", quality.sharpness.toDouble())
        }
        frames.put(entry)
    }

    fun writeMetadata(status: String) {
        val device = JSONObject()
        device.put("manufacturer", Build.MANUFACTURER)
        device.put("model", Build.MODEL)
        device.put("android_sdk", Build.VERSION.SDK_INT)

        val root = JSONObject()
        root.put("session", dir.name)
        root.put("created_at", createdAt)
        root.put("status", status)
        root.put("duration_ms", elapsedMs())
        root.put("lens", lens)
        root.put("device", device)
        root.put("frame_count", frameCount)
        root.put("frames", frames)
        File(dir, "metadata.json").writeText(root.toString(2))
    }

    companion object {
        fun create(context: Context, lens: String): ScanSession {
            val base = context.getExternalFilesDir(null) ?: context.filesDir
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val dir = File(File(base, "scans"), stamp)
            dir.mkdirs()
            return ScanSession(dir, lens)
        }
    }
}
