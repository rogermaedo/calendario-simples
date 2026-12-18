package br.com.maedodeam.calendariosimples.ui

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

/**
 * Nomes em português do Brasil, fixos no código: o app tem um único idioma e assim
 * independe dos dados de localidade do aparelho.
 */
object PtBr {
    private val months = listOf(
        "janeiro", "fevereiro", "março", "abril", "maio", "junho",
        "julho", "agosto", "setembro", "outubro", "novembro", "dezembro",
    )
    private val weekdays = listOf(
        "segunda-feira", "terça-feira", "quarta-feira", "quinta-feira", "sexta-feira", "sábado", "domingo",
    )
    private val weekdaysShort = listOf("seg", "ter", "qua", "qui", "sex", "sáb", "dom")
    private val weekdaysInitial = listOf("S", "T", "Q", "Q", "S", "S", "D")

    fun month(m: Month): String = months[m.ordinal].replaceFirstChar(Char::uppercaseChar)
    fun monthLower(m: Month): String = months[m.ordinal]
    fun monthShort(m: Month): String = months[m.ordinal].take(3)
    fun weekday(d: DayOfWeek): String = weekdays[d.ordinal]
    fun weekdayShort(d: DayOfWeek): String = weekdaysShort[d.ordinal]
    fun weekdayInitial(d: DayOfWeek): String = weekdaysInitial[d.ordinal]

    /** 25/12/2026 */
    fun date(d: LocalDate): String = "%02d/%02d/%04d".format(d.dayOfMonth, d.monthValue, d.year)

    /** quinta-feira, 25 de dezembro de 2026 */
    fun longDate(d: LocalDate): String =
        "${weekday(d.dayOfWeek)}, ${d.dayOfMonth} de ${months[d.monthValue - 1]} de ${d.year}"
}
