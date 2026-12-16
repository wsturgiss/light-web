package java.time

import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlinx.datetime.toLocalDateTime

/** `java.time.ZonedDateTime`, for reading a date-time with an offset into an [Instant]. */
class ZonedDateTime private constructor(
    private val instant: kotlin.time.Instant,
    private val zone: ZoneId? = null,
) {
    fun toInstant(): Instant = Instant.of(instant)

    fun format(formatter: DateTimeFormatter): String {
        val tz = (zone ?: ZoneId.systemDefault()).timeZone
        return formatter.format(LocalDateTime.of(instant.toLocalDateTime(tz)))
    }

    companion object {
        internal fun of(instant: kotlin.time.Instant, zone: ZoneId): ZonedDateTime = ZonedDateTime(instant, zone)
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
