package com.thelightphone.sdk.audio

import com.thelightphone.sdk.SealedLightActivity

// The SDK's audio API (v0.2.2 plus light-amp's additive patches), for playback. Recording,
// capture and voice aren't provided yet: no tool light-web runs uses them.

enum class LightAudioUsage { Music, Speech, Alarm, VoiceCall }

/** Whether playback is tied to the tool screen or survives leaving it. */
enum class LightAudioPlayback { Attached, Detached }

enum class LightAudioErrorKind { Source, Unsupported, Output, Unknown }

data class LightAudioError(
    val kind: LightAudioErrorKind,
    val diagnostic: String,
    /** Queue index that failed, or `-1` when unavailable. Follows queue edits. */
    val itemIndex: Int,
    /** [LightQueueItem.id] of the item that failed, or `null` when unavailable. */
    val itemId: String? = null,
)

data class AudioCapabilities(val sampleRate: Int) {
    companion object {
        val Default = AudioCapabilities(sampleRate = 48_000)
    }
}

data class LightMediaMetadata(
    val title: String,
    val artist: String? = null,
    val album: String? = null,
    val durationMs: Long? = null,
)

/** Location of audio that can be added to a [LightAudioPlayer] queue. */
sealed interface LightAudioSource {
    data class FileSource(val file: java.io.File) : LightAudioSource
    data class AssetSource(val assetPath: String) : LightAudioSource
    data class UrlSource(val url: String) : LightAudioSource
}

data class LightAudioItem(
    val source: LightAudioSource,
    val metadata: LightMediaMetadata,
    /** The item's identity in [LightAudioPlayer.queue]; its location when null. */
    val id: String? = null,
)

/** An entry in [LightAudioPlayer.queue]. */
data class LightQueueItem(val id: String, val metadata: LightMediaMetadata)

/** A named on-disk cache for streamed media. The browser has its own HTTP cache, so it's not used here. */
data class LightMediaCache(
    val name: String,
    val sizeBytes: Long,
) {
    init {
        require(name.isNotBlank()) { "Cache name must not be blank" }
        require(name.all { it.isLetterOrDigit() || it == '-' || it == '_' }) {
            "Cache name must contain only letters, digits, '-', or '_', but was '$name'"
        }
        require(sizeBytes > 0) { "Cache size must be positive, but was $sizeBytes" }
    }
}

data class LightPlayerSpec(
    val usage: LightAudioUsage = LightAudioUsage.Music,
    val playback: LightAudioPlayback = LightAudioPlayback.Attached,
    val cache: LightMediaCache? = null,
)

class LightAudioPlayerException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/** Queue index reported when a player has no media item. */
const val NO_MEDIA_ITEM = -1

interface LightAudio {
    val capabilities: AudioCapabilities
    fun newPlayer(spec: LightPlayerSpec = LightPlayerSpec()): LightAudioPlayer
}

/**
 * Factory for audio components. A [LightAudioPlayback.Detached] player plays on the page's one
 * shared audio element, which carries on after the handle is released and after the tool closes,
 * as the SDK's audio service does on the phone; the next detached handle picks up where it is.
 */
class DefaultLightAudio(private val sealedActivity: SealedLightActivity) : LightAudio {
    override val capabilities: AudioCapabilities get() = AudioCapabilities.Default

    override fun newPlayer(spec: LightPlayerSpec): LightAudioPlayer {
        val assetPack = sealedActivity.activity.tool.assetPack
        return when (spec.playback) {
            LightAudioPlayback.Attached -> LightAudioPlayer(WebAudioEngine(assetPack), spec.playback)
            LightAudioPlayback.Detached -> LightAudioPlayer(WebAudioEngine.detached(assetPack), spec.playback)
        }
    }
}
