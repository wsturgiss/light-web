package com.sublunar.amp.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

// light-web's version of light-amp's StreamProxy (excluded in build.gradle.kts, toolExcludes).
// Upstream serves the player from a loopback ServerSocket, which a page can't open; without it,
// upstream hands the player an address that fails, and nothing plays. Here the browser's <audio>
// element is the player and fetches the server's address itself (WebAudioEngine retries through
// light-web's /proxy when the browser can't reach it directly). The rule (NetworkGate) is asked
// when an address is handed out rather than on each request.

/** Hands the player the server's own stream addresses while the rule is open. */
class StreamProxy(
    private val gateOpen: () -> Boolean,
    @Suppress("UNUSED_PARAMETER") upstream: () -> OkHttpClient,
    private val log: (String) -> Unit,
    @Suppress("UNUSED_PARAMETER") warn: (String) -> Unit = log,
    @Suppress("UNUSED_PARAMETER") readAheadBytes: () -> Int = { READ_AHEAD_BYTES },
) {
    sealed interface State {
        data object Starting : State
        data class On(val port: Int) : State
        data class Off(val reason: String) : State
    }

    private val _state = MutableStateFlow<State>(State.Starting)
    val state: StateFlow<State> = _state

    private var scope: CoroutineScope? = null

    /**
     * [url] itself while the rule is open, else [UNAVAILABLE_URL]. [prepare] (a Plex transcode
     * decision) is started here, as the browser fetches as soon as it has the address; it isn't
     * waited for.
     */
    fun wrap(url: String, group: String? = null, prepare: (suspend () -> Unit)? = null): String {
        if (url.isEmpty()) return url
        if (_state.value !is State.On) return UNAVAILABLE_URL
        if (!gateOpen()) {
            if (group != null) outcomes[group] = Outcome.Refused
            return UNAVAILABLE_URL
        }
        if (group != null) outcomes.remove(group)
        if (prepare != null) scope?.launch { runCatching { prepare() } }
        return url
    }

    val isOn: Boolean get() = _state.value is State.On

    sealed interface Outcome {
        data object Refused : Outcome
        data object Unreachable : Outcome
        data class Answered(val status: Int, val lengthKnown: Boolean) : Outcome
    }

    /** Only a refusal is known here: the browser's answers from the server aren't seen. */
    fun lastOutcome(group: String): Outcome? = outcomes[group]

    private val outcomes = object : lightweb.compat.AccessOrderLinkedHashMap<String, Outcome>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Outcome>?): Boolean =
            size > OUTCOMES_KEPT
    }

    fun start(scope: CoroutineScope) {
        this.scope = scope
        if (_state.value is State.On) return
        _state.value = State.On(0)
        log("proxy on (the browser fetches streams itself)")
    }

    fun stop() {
        _state.value = State.Off("stopped")
    }

    companion object {
        const val GATE_STATUS = 470
        const val UNAVAILABLE_URL = "file:///amp-stream-unavailable"
        const val READ_AHEAD_BYTES = 1024 * 1024
        const val READ_AHEAD_METERED_BYTES = 512 * 1024
        private const val OUTCOMES_KEPT = 512
    }
}
