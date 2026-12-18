package com.thelightphone.sdk

import android.content.Context
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

// The SDK's vibrator API, as v0.2.2 declares it, on `navigator.vibrate` (a no-op on browsers
// without one). The SDK's own file is excluded from the build: it's Android's Vibrator.

value class VibrationAmplitude(val value: Int) {
    init {
        require(value in 0..255) { "Amplitude must be in 0..255" }
    }
}

fun vibrationAmplitudesOf(vararg values: Int): List<VibrationAmplitude> =
    values.map(::VibrationAmplitude)

enum class LightVibrationUsage {
    /** Feedback for a direct touch. */
    Touch,
    /** An alarm or timer the user set. Vibrates while the screen is off. */
    Alarm,
}

/**
 * Segment `i` lasts `durations[i]` at intensity `amplitudes[i]`,
 * where `0` is off and `255` is the motor's maximum.
 */
class LightVibrationWaveform(
    val durations: List<Duration>,
    val amplitudes: List<VibrationAmplitude>,
) {
    init {
        require(durations.size == amplitudes.size) { "Each duration needs one amplitude" }
        require(durations.all { it >= Duration.ZERO }) { "Durations must not be negative" }
    }

    val duration: Duration get() = durations.fold(Duration.ZERO, Duration::plus)
}

interface LightVibrator {
    fun click()
    fun vibrate(duration: Duration)
    fun vibrate(duration: Duration, amplitude: VibrationAmplitude)
    fun vibrate(waveform: LightVibrationWaveform, usage: LightVibrationUsage)
    fun cancel()
}

/**
 * The browser's vibration has no amplitude control, so amplitudes are pulse widths, as the SDK
 * does for a motor without it: each segment is on for its amplitude's fraction of its duration.
 */
class ContextLightVibrator(@Suppress("UNUSED_PARAMETER") context: Context) : LightVibrator {
    override fun click() = vibrate(45.milliseconds)

    override fun vibrate(duration: Duration) {
        val durationMs = duration.inWholeMilliseconds
        if (durationMs <= 0L) return
        vibratePattern(listOf(0L, durationMs))
    }

    override fun vibrate(duration: Duration, amplitude: VibrationAmplitude) {
        if (duration.inWholeMilliseconds <= 0L || amplitude.value == 0) return
        vibratePattern(LightVibrationWaveform(listOf(duration), listOf(amplitude)).pulseWidthTimings())
    }

    override fun vibrate(waveform: LightVibrationWaveform, usage: LightVibrationUsage) {
        if (waveform.duration <= Duration.ZERO) return
        vibratePattern(waveform.pulseWidthTimings())
    }

    override fun cancel() = vibrateMs(0)
}

/** Off/on timings, starting with off, as Android's createWaveform takes them. */
private fun vibratePattern(offOn: List<Long>) {
    // navigator.vibrate's pattern starts with on: drop a leading off of 0, or lead with a 0 on.
    val pattern = if (offOn.firstOrNull() == 0L) offOn.drop(1) else listOf(0L) + offOn
    val array = JsArray<JsNumber>()
    pattern.forEachIndexed { i, ms -> array[i] = ms.toDouble().toJsNumber() }
    vibrateArray(array)
}

/** On/off timings for a waveform without amplitudes, as the SDK's pulseWidthTimings. */
internal fun LightVibrationWaveform.pulseWidthTimings(): List<Long> {
    val timings = mutableListOf(0L)
    durations.forEachIndexed { index, duration ->
        val durationMs = duration.inWholeMilliseconds
        val onMs = durationMs * amplitudes[index].value / 255
        timings += onMs
        timings += durationMs - onMs
    }
    return timings
}

private fun vibrateArray(pattern: JsArray<JsNumber>): Unit = js("{ if (navigator.vibrate) navigator.vibrate(pattern); }")
private fun vibrateMs(ms: Int): Unit = js("{ if (navigator.vibrate) navigator.vibrate(ms); }")
