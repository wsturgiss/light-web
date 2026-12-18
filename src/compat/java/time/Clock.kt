package java.time

/** `java.time.Clock`, backed by [kotlin.time.Clock.System]. */
abstract class Clock {
    abstract val zone: ZoneId
    abstract fun instant(): Instant
    abstract fun withZone(zone: ZoneId): Clock

    private class SystemClock(override val zone: ZoneId) : Clock() {
        override fun instant(): Instant = Instant.now()
        override fun withZone(zone: ZoneId): Clock = if (zone == this.zone) this else SystemClock(zone)
    }

    private class FixedClock(private val fixedInstant: Instant, override val zone: ZoneId) : Clock() {
        override fun instant(): Instant = fixedInstant
        override fun withZone(zone: ZoneId): Clock = if (zone == this.zone) this else FixedClock(fixedInstant, zone)
    }

    companion object {
        fun systemUTC(): Clock = SystemClock(ZoneId.of("UTC"))
        fun system(zone: ZoneId): Clock = SystemClock(zone)
        fun systemDefaultZone(): Clock = SystemClock(ZoneId.systemDefault())
        fun fixed(fixedInstant: Instant, zone: ZoneId): Clock = FixedClock(fixedInstant, zone)
    }
}
