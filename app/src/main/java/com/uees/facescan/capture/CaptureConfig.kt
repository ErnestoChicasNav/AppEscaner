package com.uees.facescan.capture

/** Parámetros de la captura. Los umbrales de calidad hay que calibrarlos en el celular real. */
object CaptureConfig {
    /** Máximo de fotos por barrido. */
    const val MAX_FRAMES = 60

    /** Duración máxima del barrido; el requisito clínico es menos de 1 minuto por captura. */
    const val MAX_DURATION_MS = 45_000L

    /** Luminancia media (0 a 255) fuera de la cual se avisa al operador. */
    const val MIN_BRIGHTNESS = 70f
    const val MAX_BRIGHTNESS = 200f

    /** Varianza del Laplaciano por debajo de la cual se considera la imagen borrosa. */
    // TODO calibrar con el S20 FE y el A56: este valor es provisional.
    const val MIN_SHARPNESS = 15f
}
