package br.com.maedodeam.calendariosimples.holidays

import br.com.maedodeam.calendariosimples.calendar.easterSunday
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.TemporalAdjusters

/** Classificação legal da data. A ordem define a prioridade de exibição. */
enum class Kind { FERIADO, PONTO_FACULTATIVO, DATA_COMEMORATIVA }

/** Esfera que instituiu a data. A ordem define a prioridade de exibição. */
enum class Scope { NACIONAL, ESTADUAL, MUNICIPAL }

/** Regra que determina a data de um feriado em um ano. */
sealed interface DateRule {
    fun dateIn(year: Int): LocalDate?

    /** Data fixa (dia/mês). 29/02 só ocorre em anos bissextos. */
    data class Fixed(val monthDay: MonthDay) : DateRule {
        override fun dateIn(year: Int): LocalDate? =
            if (monthDay.isValidYear(year)) monthDay.atYear(year) else null
    }

    /**
     * Primeiro [dayOfWeek] em ou após a data-base (ex.: feriado transferido para o domingo seguinte
     * quando a data-base cai em dia útil).
     */
    data class WeekdayOnOrAfter(val monthDay: MonthDay, val dayOfWeek: DayOfWeek) : DateRule {
        override fun dateIn(year: Int): LocalDate? =
            if (monthDay.isValidYear(year)) monthDay.atYear(year).with(TemporalAdjusters.nextOrSame(dayOfWeek)) else null
    }

    /** Data móvel: deslocamento em dias a partir do Domingo de Páscoa. */
    data class EasterOffset(val days: Int) : DateRule {
        override fun dateIn(year: Int): LocalDate = easterSunday(year).plusDays(days.toLong())
    }

    /** Data específica de um único ano (ex.: ponto facultativo definido por portaria anual). */
    data class Single(val date: LocalDate) : DateRule {
        override fun dateIn(year: Int): LocalDate? = date.takeIf { it.year == year }
    }
}

data class HolidayRule(
    val name: String,
    val kind: Kind,
    val rule: DateRule,
    /** Primeiro e último ano de vigência (inclusive); null = sem limite. */
    val fromYear: Int? = null,
    val toYear: Int? = null,
    /** Fundamento legal resumido, exibido ao usuário. */
    val law: String,
    val note: String? = null,
) {
    fun dateIn(year: Int): LocalDate? {
        if (fromYear != null && year < fromYear) return null
        if (toYear != null && year > toYear) return null
        return rule.dateIn(year)
    }
}

/** Uma ocorrência concreta, já com data. */
data class Holiday(
    val date: LocalDate,
    val name: String,
    val kind: Kind,
    val scope: Scope,
    /** Ex.: "Brasil", "São Paulo (SP)", "Recife (PE)". */
    val jurisdiction: String,
    val law: String,
    val note: String?,
) {
    /** Texto curto da classificação, ex.: "Feriado estadual". */
    val classification: String
        get() = when (kind) {
            Kind.FERIADO -> when (scope) {
                Scope.NACIONAL -> "Feriado nacional"
                Scope.ESTADUAL -> "Feriado estadual"
                Scope.MUNICIPAL -> "Feriado municipal"
            }
            Kind.PONTO_FACULTATIVO -> when (scope) {
                Scope.NACIONAL -> "Ponto facultativo federal"
                Scope.ESTADUAL -> "Ponto facultativo estadual"
                Scope.MUNICIPAL -> "Ponto facultativo municipal"
            }
            Kind.DATA_COMEMORATIVA -> "Data comemorativa"
        }
}

val holidayOrder: Comparator<Holiday> =
    compareBy<Holiday>({ it.date }, { it.kind }, { it.scope }, { it.name })

/** Regras de uma jurisdição (um arquivo de dados). */
data class HolidaySource(
    val scope: Scope,
    val jurisdiction: String,
    val rules: List<HolidayRule>,
) {
    fun occurrences(year: Int): List<Holiday> = rules.mapNotNull { r ->
        r.dateIn(year)?.let { Holiday(it, r.name, r.kind, scope, jurisdiction, r.law, r.note) }
    }
}
