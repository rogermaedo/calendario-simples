package br.com.maedodeam.calendariosimples.holidays

import java.time.LocalDate
import java.time.YearMonth

/**
 * Conjunto de feriados aplicável à localidade escolhida: nacionais e, opcionalmente,
 * estaduais e municipais. Funções puras; o resultado por ano é memorizado.
 */
class HolidayCalendar(
    val meta: DataMeta,
    private val sources: List<HolidaySource>,
) {
    private val cache = HashMap<Int, List<Holiday>>()

    fun isCovered(year: Int): Boolean = year in meta.coverage

    /** Pontos facultativos federais dependem de portaria anual: só existem para anos publicados. */
    fun hasFederalOptionalDays(year: Int): Boolean = year in meta.federalOptionalYears

    /** Todas as datas do ano, em ordem cronológica e por prioridade de classificação. */
    fun forYear(year: Int): List<Holiday> {
        if (!isCovered(year)) return emptyList()
        return synchronized(cache) {
            cache.getOrPut(year) { sources.flatMap { it.occurrences(year) }.sortedWith(holidayOrder) }
        }
    }

    fun forMonth(month: YearMonth, includeOptional: Boolean): List<Holiday> =
        forYear(month.year).filter {
            it.date.monthValue == month.monthValue && (includeOptional || it.kind == Kind.FERIADO)
        }

    /** Mapa data → datas especiais do dia (já filtrado). */
    fun byDate(year: Int, includeOptional: Boolean): Map<LocalDate, List<Holiday>> =
        forYear(year).filter { includeOptional || it.kind == Kind.FERIADO }.groupBy { it.date }

    companion object {
        val EMPTY = HolidayCalendar(DataMeta.EMPTY, emptyList())
    }
}

/** Metadados da base embarcada (exibidos na tela Sobre). */
data class DataMeta(
    val reviewed: LocalDate?,
    val coverage: IntRange,
    val federalOptionalYears: Set<Int>,
) {
    companion object {
        val EMPTY = DataMeta(null, IntRange.EMPTY, emptySet())
    }
}
