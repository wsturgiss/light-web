package java.time.temporal

import java.time.DayOfWeek
import java.time.LocalDate

/** `java.time.temporal.TemporalAdjuster` for [LocalDate]. */
fun interface TemporalAdjuster {
    fun adjustInto(date: LocalDate): LocalDate
}

/** `java.time.temporal.TemporalAdjusters`. */
object TemporalAdjusters {
    fun previousOrSame(dayOfWeek: DayOfWeek): TemporalAdjuster = TemporalAdjuster { date ->
        val diff = (date.dayOfWeek.ordinal - dayOfWeek.ordinal + 7) % 7
        date.minusDays(diff.toLong())
    }
}
