package lightweb.shell

import kotlinx.browser.sessionStorage
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import lightweb.compat.JvmThread
import lightweb.LightTool
import lightweb.compat.WebFiles
import lightweb.dropDatabasesOnNextLoad
import org.w3c.dom.events.Event

/**
 * What Android does when an app throws: the process dies and the user is back at the launcher,
 * told the app stopped. Here the page reloads, which is the nearest thing to a new process.
 *
 * A reload, not just going back to the home screen, because an exception while composing
 * leaves Compose dead: nothing redraws and no input is handled. An exception in a click or a
 * coroutine leaves the page running but the tool half-way through whatever it was doing, which
 * is no better. Before the reload, the tool's default uncaught exception handler hears about it,
 * as on Android, and file writes still on their way to IndexedDB are waited for (briefly), so
 * what the tool saved survives.
 *
 * Only while a tool is open (or opening): an exception in the shell itself is logged and left
 * alone, so a broken shell can't reload forever.
 *
 * A Room error saying the tool's stored database doesn't fit its schema (stored by an older build
 * of the tool) isn't reported as a crash: the reload deletes that tool's databases before
 * anything opens them (see lightweb.dropDatabasesOnNextLoad) and opens the tool again. Only
 * once in a row: the same error straight after a drop is reported as a crash.
 */
object CrashGuard {
    private const val KEY = "lightweb:crash"
    private const val REOPEN_KEY = "lightweb:reopen"

    private var openTool: LightTool? = null

    /** Set by the last reload, if it was a crash: "<tool> stopped" and the error. */
    val lastCrash: Crash? = runCatching { sessionStorage.getItem(KEY) }.getOrNull()?.let { text ->
        runCatching { sessionStorage.removeItem(KEY) }
        val (tool, error) = text.split('\n', limit = 2).let { it[0] to it.getOrElse(1) { "" } }
        Crash(tool, error)
    }

    /** Set by the last reload, if it dropped a tool's databases: that tool's name, to open again. */
    val reopen: String? = runCatching { sessionStorage.getItem(REOPEN_KEY) }.getOrNull()?.also {
        runCatching { sessionStorage.removeItem(REOPEN_KEY) }
    }

    class Crash(val tool: String, val error: String) {
        /** The error's first line: the exception and its message, without the stack. */
        val summary get() = error.lineSequence().first().removePrefix("kotlin.")
    }

    fun install() {
        lastCrash?.let { consoleError("Before this reload, ${it.tool} stopped:\n${it.error}") }
        window.addEventListener("error", ::onUncaught)
        window.addEventListener("unhandledrejection", ::onUncaught)
    }

    fun toolOpening(tool: LightTool) {
        openTool = tool
    }

    fun toolClosed() {
        openTool = null
    }

    private fun onUncaught(event: Event) {
        val tool = openTool ?: return
        openTool = null
        val error = describe(event)
        // Once per tool: if the same error comes back after the drop, it's a crash like any other.
        if (STALE_DATABASE.any { it in error } && reopen != tool.name) {
            consoleError("${tool.name}'s stored database doesn't fit its schema; dropping it and opening ${tool.name} again:\n$error")
            dropDatabasesOnNextLoad(tool.id)
            runCatching { sessionStorage.setItem(REOPEN_KEY, tool.name) }
        } else {
            runCatching { sessionStorage.setItem(KEY, "${tool.name}\n$error") }
            JvmThread.reportUncaught(RuntimeException(error))
        }
        MainScope().launch {
            withTimeoutOrNull(FLUSH_TIMEOUT_MS) { WebFiles.flush() }
            window.location.reload()
        }
    }

    private const val FLUSH_TIMEOUT_MS = 2_000L

    /** Room's messages when a stored database's version or tables don't match the tool's schema. */
    private val STALE_DATABASE = listOf(
        "Migration didn't properly handle",
        "was required but not found",
        "Room cannot verify the data integrity",
    )
}

/** The stack (or message) of an `error` event's error, or an `unhandledrejection`'s reason. */
private fun describe(event: Event): String = js(
    """{
        const e = event.error ?? event.reason;
        return String((e && e.stack) || (e && e.message) || event.message || e);
    }"""
)

private fun consoleError(message: String): Unit = js("console.error(message)")
