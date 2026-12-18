package java.time

import java.time.format.DateTimeFormatter
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** `java.time.LocalDateTime`: a date and wall-clock time, on kotlinx-datetime's. `now()` is in the browser's time zone. */
class LocalDateTime private constructor(internal val dateTime: kotlinx.datetime.LocalDateTime) : Comparable<LocalDateTime> {
    fun format(formatter: DateTimeFormatter): String = formatter.format(this)

    override fun compareTo(other: LocalDateTime) = dateTime.compareTo(other.dateTime)
    override fun equals(other: Any?) = other is LocalDateTime && other.dateTime == dateTime
    override fun hashCode() = dateTime.hashCode()
    override fun toString() = dateTime.toString()

    companion object {
        internal fun of(dateTime: kotlinx.datetime.LocalDateTime): LocalDateTime = LocalDateTime(dateTime)
        fun now(): LocalDateTime = LocalDateTime(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()))
    }
}
