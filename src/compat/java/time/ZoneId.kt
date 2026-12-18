package java.time

import kotlinx.datetime.TimeZone

/** `java.time.ZoneId`, backed by kotlinx-datetime's [TimeZone]. */
class ZoneId private constructor(internal val timeZone: TimeZone) {
    val id: String get() = timeZone.id

    override fun equals(other: Any?) = other is ZoneId && other.timeZone == timeZone
    override fun hashCode() = timeZone.hashCode()
    override fun toString() = timeZone.id

    companion object {
        fun systemDefault(): ZoneId = ZoneId(TimeZone.currentSystemDefault())
        fun of(zoneId: String): ZoneId = ZoneId(TimeZone.of(zoneId))
    }
}
