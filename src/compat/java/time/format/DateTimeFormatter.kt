package java.time.format

import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.DateTimeFormatBuilder
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

/**
 * `DateTimeFormatter.ofPattern` in English, as a kotlinx-datetime format: y/u (yy two-digit), M/L
 * (number, MMM short name, MMMM full), d, D, E (EEE short, EEEE full), H, h, a, m, s, and quoted
 * literals. A letter it doesn't know fails here, when the pattern is made, as Java's does; a
 * pattern with a time in it can't format a [LocalDate], as Java's can't.
 */
class DateTimeFormatter private constructor(
    private val dateFormat: DateTimeFormat<kotlinx.datetime.LocalDate>?,
    private val localDateTimeFormat: DateTimeFormat<kotlinx.datetime.LocalDateTime>? = null,
    /** For a formatter of date-times with an offset; see ZonedDateTime.parse. */
    internal val dateTimeFormat: DateTimeFormat<DateTimeComponents>? = null,
) {

    fun format(date: LocalDate): String =
        (dateFormat ?: throw UnsupportedTemporalTypeException("this formatter needs a time")).format(date.date)

    fun format(dateTime: LocalDateTime): String =
        (localDateTimeFormat ?: throw UnsupportedTemporalTypeException("this formatter isn't for local date-times")).format(dateTime.dateTime)

    companion object {
        fun ofPattern(pattern: String): DateTimeFormatter {
            val dateTime = kotlinx.datetime.LocalDateTime.Format { javaPattern(pattern) }
            val date = if (hasTimeLetter(pattern)) null else kotlinx.datetime.LocalDate.Format { javaDatePattern(pattern) }
            return DateTimeFormatter(date, dateTime)
        }
        val ISO_LOCAL_DATE = DateTimeFormatter(kotlinx.datetime.LocalDate.Formats.ISO)
        /** `Tue, 3 Jun 2008 11:05:30 GMT`, as HTTP's Date header. */
        val RFC_1123_DATE_TIME = DateTimeFormatter(null, null, DateTimeComponents.Formats.RFC_1123)
    }
}

/** `java.time.temporal.UnsupportedTemporalTypeException`. */
class UnsupportedTemporalTypeException(message: String) : DateTimeException(message)

/** `java.time.format.DateTimeParseException`, as LocalDate.parse throws. */
class DateTimeParseException(message: String, val parsedString: CharSequence, val errorIndex: Int = 0) : DateTimeException(message)

/** Calls [letter] for each run of a pattern letter and [literal] for each literal character. */
private fun walkPattern(pattern: String, letter: (c: Char, n: Int) -> Unit, literal: (Char) -> Unit) {
    var i = 0
    while (i < pattern.length) {
        val c = pattern[i]
        if (c == '\'') {
            val end = pattern.indexOf('\'', i + 1).let { if (it < 0) pattern.length else it }
            if (end == i + 1) literal('\'') else pattern.substring(i + 1, end).forEach(literal)
            i = end + 1
            continue
        }
        var n = 1
        while (i + n < pattern.length && pattern[i + n] == c) n++
        if (c in 'a'..'z' || c in 'A'..'Z') letter(c, n) else repeat(n) { literal(c) }
        i += n
    }
}

private fun hasTimeLetter(pattern: String): Boolean {
    var found = false
    walkPattern(pattern, { c, _ -> if (c in "Hhmsa") found = true }, {})
    return found
}

private fun DateTimeFormatBuilder.WithDate.dateLetter(c: Char, n: Int, pattern: String) {
    val pad = if (n >= 2) Padding.ZERO else Padding.NONE
    when (c) {
        'y', 'u' -> if (n == 2) yearTwoDigits(baseYear = 2000) else year(pad)
        'M', 'L' -> when {
            n >= 4 -> monthName(MonthNames.ENGLISH_FULL)
            n == 3 -> monthName(MonthNames.ENGLISH_ABBREVIATED)
            else -> monthNumber(pad)
        }
        'd' -> day(pad)
        'D' -> dayOfYear(if (n >= 3) Padding.ZERO else Padding.NONE)
        'E' -> dayOfWeek(if (n >= 4) DayOfWeekNames.ENGLISH_FULL else DayOfWeekNames.ENGLISH_ABBREVIATED)
        else -> throw IllegalArgumentException("Unsupported pattern letter '$c' in \"$pattern\"")
    }
}

private fun DateTimeFormatBuilder.WithDate.javaDatePattern(pattern: String) =
    walkPattern(pattern, { c, n -> dateLetter(c, n, pattern) }, { char(it) })

private fun DateTimeFormatBuilder.WithDateTime.javaPattern(pattern: String) =
    walkPattern(pattern, { c, n ->
        val pad = if (n >= 2) Padding.ZERO else Padding.NONE
        when (c) {
            'H' -> hour(pad)
            'h' -> amPmHour(pad)
            'a' -> amPmMarker("AM", "PM")
            'm' -> minute(pad)
            's' -> second(pad)
            else -> dateLetter(c, n, pattern)
        }
    }, { char(it) })
