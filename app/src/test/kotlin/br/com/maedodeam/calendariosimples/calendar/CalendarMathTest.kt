package br.com.maedodeam.calendariosimples.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth

class CalendarMathTest {

    private fun daysShown(month: YearMonth) = monthGrid(month, DayOfWeek.SUNDAY).filterNotNull()

    @Test fun anosBissextos() {
        assertTrue(Year.isLeap(2024)); assertTrue(Year.isLeap(2000)); assertTrue(Year.isLeap(2028))
        assertFalse(Year.isLeap(1900)); assertFalse(Year.isLeap(2100)); assertFalse(Year.isLeap(2026))
        assertEquals(29, daysShown(YearMonth.of(2024, 2)).size)
        assertEquals(28, daysShown(YearMonth.of(2026, 2)).size)
        assertEquals(28, daysShown(YearMonth.of(2100, 2)).size)
        assertEquals(29, daysShown(YearMonth.of(2000, 2)).size)
    }

    @Test fun quantidadeDeDiasPorMes() {
        val expected = listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        expected.forEachIndexed { i, days ->
            val shown = daysShown(YearMonth.of(2026, i + 1))
            assertEquals("mês ${i + 1}", days, shown.size)
            assertEquals((1..days).toList(), shown.map { it.dayOfMonth })
        }
    }

    @Test fun gradeComSemanasCompletas() {
        for (year in listOf(1900, 2024, 2026, 2199)) for (m in 1..12) for (first in listOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY)) {
            val grid = monthGrid(YearMonth.of(year, m), first)
            assertEquals(0, grid.size % 7)
            assertTrue(grid.size in 28..42)
            // Cada dia está na coluna do seu dia da semana.
            grid.forEachIndexed { i, d -> if (d != null) assertEquals(weekDays(first)[i % 7], d.dayOfWeek) }
        }
    }

    @Test fun primeiroDiaDaSemana() {
        // 1º de janeiro de 2026 é quinta-feira.
        val sunday = monthGrid(YearMonth.of(2026, 1), DayOfWeek.SUNDAY)
        val monday = monthGrid(YearMonth.of(2026, 1), DayOfWeek.MONDAY)
        assertEquals(4, sunday.indexOfFirst { it != null })
        assertEquals(3, monday.indexOfFirst { it != null })
        assertEquals(DayOfWeek.SUNDAY, weekDays(DayOfWeek.SUNDAY).first())
        assertEquals(DayOfWeek.SATURDAY, weekDays(DayOfWeek.SUNDAY).last())
        assertEquals(DayOfWeek.SUNDAY, weekDays(DayOfWeek.MONDAY).last())
        // Fevereiro de 2026 começa num domingo: grade de exatamente 4 semanas.
        assertEquals(28, monthGrid(YearMonth.of(2026, 2), DayOfWeek.SUNDAY).size)
        assertNull(monthGrid(YearMonth.of(2026, 2), DayOfWeek.MONDAY)[0])
    }

    @Test fun transicoesEntreMesesEAnos() {
        val dec = YearMonth.of(2025, 12)
        assertEquals(YearMonth.of(2026, 1), monthAtPage(dec.toPage() + 1))
        assertEquals(YearMonth.of(2025, 11), monthAtPage(dec.toPage() - 1))
        assertEquals(YearMonth.of(2024, 12), monthAtPage(YearMonth.of(2025, 1).toPage() - 1))
        assertEquals(dec.toPage() + 12, YearMonth.of(2026, 12).toPage())
    }

    @Test fun paginasCobremTodoOIntervalo() {
        for (page in 0 until MONTH_PAGES) assertEquals(page, monthAtPage(page).toPage())
        assertEquals(YearMonth.of(MIN_YEAR, 1), monthAtPage(0))
        assertEquals(YearMonth.of(MAX_YEAR, 12), monthAtPage(MONTH_PAGES - 1))
        for (page in 0 until YEAR_PAGES) assertEquals(page, yearToPage(yearAtPage(page)))
        assertEquals(0, yearToPage(1500)) // fora do intervalo: limitado
    }
}
