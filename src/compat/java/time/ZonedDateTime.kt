package java.time

import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/** `java.time.ZonedDateTime`, for reading a date-time with an offset into an [Instant]. */
class ZonedDateTime private constructor(private val instant: kotlin.time.Instant) {
    fun toInstant(): Instant = Instant.of(instant)

    companion object {
        /** Only with a formatter that reads an offset (RFC_1123_DATE_TIME). */
        fun parse(text: CharSequence, formatter: DateTimeFormatter): ZonedDateTime {
            val format = formatter.dateTimeFormat
                ?: throw UnsupportedOperationException("ZonedDateTime.parse needs a formatter with an offset")
            val components = try {
                format.parse(text)
            } catch (e: IllegalArgumentException) {
                throw DateTimeParseException(e.message ?: "Text '$text' could not be parsed", text)
            }
            return ZonedDateTime(components.toInstantUsingOffset())
        }
    }
}
