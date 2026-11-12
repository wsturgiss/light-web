package com.sublunar.amp.playback.output.airplay

import com.sublunar.amp.playback.output.Disconnect
import com.sublunar.amp.playback.output.Output
import com.sublunar.amp.playback.output.OutputFamily
import com.sublunar.amp.playback.output.OutputHost
import com.sublunar.amp.playback.output.OutputTarget
import com.sublunar.amp.playback.output.VolumeControl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// light-web's version of light-amp's AirPlay output (the airplay package is excluded in
// build.gradle.kts, toolExcludes). Finding speakers takes mDNS over UDP multicast and playing to
// them RTSP and RTP sockets, none of which a page can open, so no speaker is ever found. Outputs
// is the only file outside the package that names it, for AirPlayFamily alone.

/** AirPlay speakers: none are found in the browser. */
object AirPlayFamily : OutputFamily {
    override val id = "airplay"

    override val logTag = "AmpAirPlay"

    override val reportsItself = false

    override val needsLan = true

    override val groups = true

    override fun create(host: OutputHost): Output = NoSpeakers
}

/** Finds nothing, so the controller never connects it and the controls are never called. */
private object NoSpeakers : Output {
    override val volumeControl: StateFlow<VolumeControl> = MutableStateFlow(VolumeControl.Unknown)

    override suspend fun find(): List<OutputTarget> = emptyList()

    override fun play() {}
    override fun pause() {}
    override fun seekTo(ms: Long) {}
    override fun next() {}
    override fun previous() {}
    override fun jumpTo(index: Int) {}
    override fun setVolume(level: Float) {}
    override fun newQueue() {}
    override fun connect(target: OutputTarget, fromMs: Long, play: Boolean) {}
    override fun disconnect(target: OutputTarget, why: Disconnect) {}
    override fun stopPlayback() {}
}
