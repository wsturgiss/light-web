package com.thelightphone.sdk.audio

import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

/** Whether a [LightAudioPlayer] is initializing, accepts commands, or is terminal. */
enum class LightAudioPlayerAvailability { Initializing, Ready, Released }

/**
 * The SDK's player, with light-amp's additive patches (batch queue edits, a start position, repeat,
 * gain, device volume), on a [WebAudioEngine]. It's ready at once: there's no service to connect to.
 *
 * Releasing an attached player stops its audio. Releasing a detached one leaves it playing, as the
 * SDK's audio service does; the next detached handle sees and controls the same playback.
 */
class LightAudioPlayer internal constructor(
    private val engine: WebAudioEngine,
    internal val playback: LightAudioPlayback,
) {
    private val _availability = MutableStateFlow(LightAudioPlayerAvailability.Ready)
    private var released = false

    val positionMs: StateFlow<Long> = engine.positionMs.asStateFlow()
    val durationMs: StateFlow<Long> = engine.durationMs.asStateFlow()
    val isPlaying: StateFlow<Boolean> = engine.isPlaying.asStateFlow()
    val currentMediaItemIndex: StateFlow<Int> = engine.currentIndex.asStateFlow()
    /** Queue entries visible to this player, including edits by another handle. */
    val queue: StateFlow<List<LightQueueItem>> = engine.queue.asStateFlow()
    val error: StateFlow<LightAudioError?> = engine.error.asStateFlow()
    val availability: StateFlow<LightAudioPlayerAvailability> = _availability.asStateFlow()

    /** The page's playback level, 0..1. The browser can't set the computer's own volume. */
    val deviceVolume: StateFlow<Float> = engine.deviceVolume.asStateFlow()

    /** Per-track gain, 0..1, multiplied into the volume. */
    var playbackGain: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
            ifLive { engine.gain = field }
        }

    var speed: Float = 1.0f
        set(value) {
            field = value.coerceAtLeast(MIN_SPEED)
            ifLive { engine.speed = field }
        }

    fun setSystemVolume(fraction: Float) = ifLive { engine.setDeviceVolume(fraction) }

    fun setSource(file: File) {
        setMediaQueue(listOf(LightAudioItem(LightAudioSource.FileSource(file), LightMediaMetadata(file.nameWithoutExtension))))
    }

    fun setMediaQueue(items: List<LightAudioItem>, startIndex: Int = 0) {
        if (items.isNotEmpty()) require(startIndex in items.indices) { "Start index must reference a queue item" }
        ifLive { engine.setQueue(items, startIndex, 0) }
    }

    fun setMediaQueueAt(items: List<LightAudioItem>, startIndex: Int, startPositionMs: Long) {
        if (items.isNotEmpty()) require(startIndex in items.indices) { "Start index must reference a queue item" }
        ifLive { engine.setQueue(items, startIndex, startPositionMs) }
    }

    fun play() = ifLive { engine.play() }
    fun pause() = ifLive { engine.pause() }
    fun stop() = ifLive { engine.stop() }

    val playWhenReady: Boolean get() = !released && engine.playWhenReady
    val isCurrentItemSeekable: Boolean get() = !released && engine.isSeekable

    /** Seeks to [ms], clamped to the known duration (0 while it's unknown, as the SDK's). */
    fun seekTo(ms: Long) = ifLive { engine.seekTo(ms.coerceIn(0L, durationMs.value.coerceAtLeast(0L))) }

    fun skipToNext() = ifLive { engine.skipToNext() }
    fun skipToPrevious() = ifLive { engine.skipToPrevious() }

    /** Plays the item at [index] from its start; an index past the queue is ignored. */
    fun seekToDefaultPosition(index: Int) {
        require(index >= 0) { "Queue index must not be negative" }
        ifLive { engine.seekToIndex(index) }
    }

    fun addMediaItem(item: LightAudioItem) = ifLive { engine.addItems(listOf(item)) }

    /** Inserts [item] at [index], or at the end when [index] is past it. */
    fun addMediaItem(index: Int, item: LightAudioItem) {
        require(index >= 0) { "Queue index must not be negative" }
        ifLive { engine.addItemAt(index, item) }
    }

    fun removeMediaItem(index: Int) {
        require(index >= 0) { "Queue index must not be negative" }
        ifLive { engine.removeItem(index) }
    }

    /** Moves the item at [fromIndex] to [toIndex], clamped to the last index. */
    fun moveMediaItem(fromIndex: Int, toIndex: Int) {
        require(fromIndex >= 0 && toIndex >= 0) { "Queue indices must not be negative" }
        ifLive { engine.moveItem(fromIndex, toIndex.coerceAtMost(engine.itemCount - 1)) }
    }

    fun replaceMediaItem(index: Int, item: LightAudioItem) {
        require(index >= 0) { "Queue index must not be negative" }
        ifLive { if (index < engine.itemCount) engine.replaceRange(index, index + 1, listOf(item)) }
    }

    fun addItems(items: List<LightAudioItem>) { if (items.isNotEmpty()) ifLive { engine.addItems(items) } }
    fun replaceRange(fromIndex: Int, toIndex: Int, items: List<LightAudioItem>) = ifLive { engine.replaceRange(fromIndex, toIndex, items) }

    /** media3's constants: Player.REPEAT_MODE_OFF, _ONE or _ALL. */
    var repeatMode: Int
        get() = engine.repeatMode
        set(value) = ifLive { engine.repeatMode = value }

    /** Waits for connection, returning false if this player is released first. */
    suspend fun awaitReady(): Boolean =
        availability.first { it != LightAudioPlayerAvailability.Initializing } == LightAudioPlayerAvailability.Ready

    fun release() {
        if (released) return
        released = true
        _availability.value = LightAudioPlayerAvailability.Released
        if (playback == LightAudioPlayback.Attached) engine.release()
    }

    private inline fun ifLive(block: () -> Unit) {
        if (!released) block()
    }

    private companion object {
        const val MIN_SPEED = 0.1f
    }
}
