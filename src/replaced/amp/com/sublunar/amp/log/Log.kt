package com.sublunar.amp.log

import com.sublunar.amp.data.MusicSource
import com.sublunar.amp.data.ServerException
import java.io.File
import java.io.IOException

// light-web's version of light-amp's Log and LogStore (excluded in build.gradle.kts,
// toolExcludes). Upstream keeps a log file on the phone, written by its own thread, and catches
// crashes through the JVM's default handler. In the browser every line goes, scrubbed as
// upstream's, to the console (android.util.Log), and there is no file to save or clear.

/** Amp's one logger: scrubbed lines to the browser console. */
object Log {
    fun i(tag: String, msg: String) { android.util.Log.i(tag, LogScrubber.scrub(msg)) }
    fun w(tag: String, msg: String) { android.util.Log.w(tag, LogScrubber.scrub(msg)) }
    fun e(tag: String, msg: String) { android.util.Log.e(tag, LogScrubber.scrub(msg)) }

    fun attach(dir: File, header: String) {
        i("AmpLife", "start: $header")
    }

    /** There's no log file in the browser to copy. */
    fun copyTo(target: File, note: String): File? = throw IOException("Amp keeps no log file in the browser")

    fun clear() {}
}

/** The real clocks; wall time for the reader, elapsed for what the wall clock can't be trusted with. */
object SystemClocks {
    fun wallMs(): Long = System.currentTimeMillis()
    fun elapsedMs(): Long = android.os.SystemClock.elapsedRealtime()
}

/**
 * A failure named for a log line: the class of each cause, outermost first, and the HTTP status
 * where one of Amp's own exceptions carries it. Never the message.
 */
fun Throwable.logName(): String {
    val chain = causes()
    val names = chain.joinToString(">") { it::class.simpleName ?: "Throwable" }
    val status = chain.filterIsInstance<ServerException>().firstNotNullOfOrNull { it.status }
    return names + (status?.let { " status=$it" } ?: "")
}

/** Where it was thrown: Kotlin/Wasm has no stack frames to give, so none. */
fun Throwable.logFrames(max: Int): List<String> = emptyList()

/** A source as a log line names it: its kind and the end of Amp's own random id, never its name. */
val MusicSource.logRef: String
    get() = kind.name.lowercase() + if (id.startsWith("src-")) "/" + id.takeLast(4) else ""

/** Text a server or a device chose, as a log line may hold it: plain words and numbers, or "unknown". */
fun loggableWord(text: String?): String =
    text?.trim()?.takeIf { LOGGABLE_WORD.matches(it) } ?: "unknown"

private val LOGGABLE_WORD = Regex("""[A-Za-z0-9 .,+()_/-]{1,40}""")

private fun Throwable.causes(): List<Throwable> {
    val chain = mutableListOf<Throwable>()
    var at: Throwable? = this
    while (at != null && chain.size < 6 && chain.none { it === at }) {
        chain += at
        at = at.cause
    }
    return chain
}
