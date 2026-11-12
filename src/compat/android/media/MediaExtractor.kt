package android.media

import java.io.IOException

/**
 * `android.media.MediaExtractor`. Reading a container's tracks takes a demuxer the browser
 * doesn't offer synchronously, so [setDataSource] fails as Android's does for a file it can't
 * read, and callers take the file as unknown.
 */
class MediaExtractor {
    val trackCount: Int get() = 0
    fun setDataSource(path: String): Unit = throw IOException("Can't read media tracks in the browser: $path")
    fun getTrackFormat(index: Int): MediaFormat = throw IllegalArgumentException("No track $index")
    fun release() {}
}

/** `android.media.MediaFormat`: a track's keys and values. */
class MediaFormat {
    private val values = mutableMapOf<String, Any>()
    fun getString(name: String): String? = values[name] as? String
    fun setString(name: String, value: String) { values[name] = value }

    companion object {
        const val KEY_MIME = "mime"
    }
}
