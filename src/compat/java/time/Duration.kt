package java.time

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** `java.time.Duration`, over kotlin.time's. */
class Duration private constructor(internal val duration: kotlin.time.Duration) : Comparable<Duration> {
    fun toMillis(): Long = duration.inWholeMilliseconds
    val seconds: Long get() = duration.inWholeSeconds
    override fun compareTo(other: Duration) = duration.compareTo(other.duration)
    override fun toString() = duration.toIsoString()
    override fun equals(other: Any?) = other is Duration && other.duration == duration
    override fun hashCode() = duration.hashCode()

    companion object {
        val ZERO = Duration(kotlin.time.Duration.ZERO)
        fun ofMillis(ms: Long) = Duration(ms.milliseconds)
        fun ofSeconds(s: Long) = Duration(s.seconds)
        fun ofMinutes(m: Long) = Duration(m.minutes)
    }
}
