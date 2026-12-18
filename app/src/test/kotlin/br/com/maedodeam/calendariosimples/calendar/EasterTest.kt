package br.com.maedodeam.calendariosimples.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class EasterTest {

    @Test fun datasConhecidas() {
        // Datas publicadas de Domingo de Páscoa (calendário gregoriano).
        mapOf(
            1943 to "1943-04-25", // mais tardia possível
            2000 to "2000-04-23",
            2008 to "2008-03-23",
            2011 to "2011-04-24",
            2019 to "2019-04-21",
            2024 to "2024-03-31",
            2025 to "2025-04-20",
            2026 to "2026-04-05",
            2027 to "2027-03-28",
            2038 to "2038-04-25",
            2285 to "2285-03-22", // mais cedo possível
        ).forEach { (year, date) -> assertEquals(LocalDate.parse(date), easterSunday(year)) }
    }

    @Test fun sempreDomingoEntre22deMarcoE25deAbril() {
        for (year in MIN_YEAR..MAX_YEAR) {
            val e = easterSunday(year)
            assertEquals(DayOfWeek.SUNDAY, e.dayOfWeek)
            assertTrue("$year: $e", e >= LocalDate.of(year, 3, 22) && e <= LocalDate.of(year, 4, 25))
        }
    }
}
