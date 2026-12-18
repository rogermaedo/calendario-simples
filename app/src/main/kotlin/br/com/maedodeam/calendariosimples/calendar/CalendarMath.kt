package br.com.maedodeam.calendariosimples.calendar

import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Dias da semana na ordem de exibição, começando por [first]. */
fun weekDays(first: DayOfWeek): List<DayOfWeek> = List(7) { first.plus(it.toLong()) }

/**
 * Grade do mês em semanas completas: posições fora do mês são `null`.
 * O tamanho é sempre múltiplo de 7 (4 a 6 semanas).
 */
fun monthGrid(month: YearMonth, first: DayOfWeek): List<LocalDate?> {
    val leading = Math.floorMod(month.atDay(1).dayOfWeek.value - first.value, 7)
    val days = month.lengthOfMonth()
    val cells = (leading + days + 6) / 7 * 7
    return List(cells) { i ->
        val day = i - leading + 1
        if (day in 1..days) month.atDay(day) else null
    }
}

/** Data de hoje segundo o relógio informado (fuso incluso). */
fun today(clock: Clock = Clock.systemDefaultZone()): LocalDate = LocalDate.now(clock)

/** Milissegundos até a próxima meia-noite no fuso do relógio (para virar o dia com o app aberto). */
fun millisUntilNextMidnight(clock: Clock = Clock.systemDefaultZone()): Long {
    val now = LocalDateTime.now(clock)
    val midnight = now.toLocalDate().plusDays(1).atStartOfDay()
    return ChronoUnit.MILLIS.between(now, midnight).coerceAtLeast(1)
}

/**
 * Índice contínuo de meses, usado pela paginação horizontal.
 * O intervalo suportado é [MIN_YEAR, MAX_YEAR].
 */
const val MIN_YEAR = 1900
const val MAX_YEAR = 2199
const val MONTH_PAGES = (MAX_YEAR - MIN_YEAR + 1) * 12
const val YEAR_PAGES = MAX_YEAR - MIN_YEAR + 1

fun YearMonth.toPage(): Int = ((year.coerceIn(MIN_YEAR, MAX_YEAR) - MIN_YEAR) * 12) + monthValue - 1
fun monthAtPage(page: Int): YearMonth = YearMonth.of(MIN_YEAR + page / 12, page % 12 + 1)
fun yearToPage(year: Int): Int = year.coerceIn(MIN_YEAR, MAX_YEAR) - MIN_YEAR
fun yearAtPage(page: Int): Int = MIN_YEAR + page
