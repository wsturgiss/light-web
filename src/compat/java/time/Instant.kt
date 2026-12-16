package java.time

/** `java.time.Instant`: epoch times, ISO-8601 text, and [Duration] arithmetic. */
class Instant private constructor(internal val instant: kotlin.time.Instant) : Comparable<Instant> {
    fun toEpochMilli(): Long = instant.toEpochMilliseconds()
    val epochSecond: Long get() = instant.epochSeconds
    fun minus(d: Duration) = Instant(instant - d.duration)
    fun plus(d: Duration) = Instant(instant + d.duration)
    fun atZone(zone: ZoneId): ZonedDateTime = ZonedDateTime.of(instant, zone)
    override fun compareTo(other: Instant) = instant.compareTo(other.instant)
    override fun toString() = instant.toString()
    override fun equals(other: Any?) = other is Instant && other.instant == instant
    override fun hashCode() = instant.hashCode()

    companion object {
        fun ofEpochMilli(ms: Long) = Instant(kotlin.time.Instant.fromEpochMilliseconds(ms))
        fun ofEpochSecond(s: Long) = Instant(kotlin.time.Instant.fromEpochSeconds(s))
        internal fun of(instant: kotlin.time.Instant) = Instant(instant)

        /** ISO-8601, as Java's (`2024-01-31T12:00:00Z`); throws for anything else. */
        fun parse(text: CharSequence) = Instant(kotlin.time.Instant.parse(text))
        fun now() = Instant(kotlin.time.Clock.System.now())
    }
}
