package br.com.maedodeam.calendariosimples.holidays

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay
import java.time.YearMonth

class HolidayCalendarTest {
    private val assets = AssetReader()
    private val national = assets.loader().load(null, null).calendar

    private fun d(s: String) = LocalDate.parse(s)
    private fun names(year: Int, kind: Kind? = null) =
        national.forYear(year).filter { kind == null || it.kind == kind }.associate { it.date to it.name }

    @Test fun feriadosNacionais2026() {
        val feriados = names(2026, Kind.FERIADO)
        assertEquals(
            listOf(
                "2026-01-01", "2026-04-03", "2026-04-21", "2026-05-01", "2026-09-07", "2026-10-12",
                "2026-11-02", "2026-11-15", "2026-11-20", "2026-12-25",
            ).map(::d),
            feriados.keys.toList(),
        )
        assertEquals("Paixão de Cristo", feriados[d("2026-04-03")])
        assertTrue(national.forYear(2026).filter { it.kind == Kind.FERIADO }.all { it.scope == Scope.NACIONAL })
    }

    @Test fun consciencaNegraNacionalSomenteDesde2024() {
        assertFalse(names(2023, Kind.FERIADO).containsKey(d("2023-11-20")))
        assertTrue(names(2024, Kind.FERIADO).containsKey(d("2024-11-20")))
    }

    @Test fun pontosFacultativosDaPortaria() {
        val pf = national.forYear(2026).filter { it.kind == Kind.PONTO_FACULTATIVO }
        val carnaval = pf.filter { it.name == "Carnaval" }.map { it.date }
        assertEquals(listOf(d("2026-02-16"), d("2026-02-17")), carnaval)
        assertTrue(pf.any { it.date == d("2026-06-04") && it.name == "Corpus Christi" })
        assertEquals("Ponto facultativo federal", pf.first().classification)
        // Dia do Servidor transferido para 30/10 em 2026.
        assertTrue(pf.any { it.date == d("2026-10-30") })
        assertTrue(national.hasFederalOptionalDays(2026))
        assertFalse(national.hasFederalOptionalDays(2027))
        assertTrue(national.forYear(2027).none { it.kind == Kind.PONTO_FACULTATIVO })
    }

    @Test fun ocultarPontosFacultativos() {
        val feb = YearMonth.of(2026, 2)
        assertEquals(2, national.forMonth(feb, includeOptional = true).count { it.name == "Carnaval" })
        assertTrue(national.forMonth(feb, includeOptional = false).isEmpty())
        assertTrue(national.byDate(2026, includeOptional = false).values.flatten().all { it.kind == Kind.FERIADO })
    }

    @Test fun foraDaCoberturaNaoExibeFeriados() {
        val c = national.meta.coverage
        assertTrue(national.forYear(c.first - 1).isEmpty())
        assertTrue(national.forYear(c.last + 1).isEmpty())
        assertTrue(national.forYear(c.last).isNotEmpty())
    }

    @Test fun ordemCronologica() {
        for (year in national.meta.coverage) {
            val list = national.forYear(year)
            assertEquals(list.sortedWith(holidayOrder), list)
            assertEquals(list.map { it.date }.sorted(), list.map { it.date })
        }
    }

    @Test fun feriadosCoincidentes() {
        val rules = listOf(HolidayRule("Tiradentes", Kind.FERIADO, DateRule.Fixed(MonthDay.of(4, 21)), law = "L1"))
        val local = listOf(
            HolidayRule("Fundação", Kind.FERIADO, DateRule.Fixed(MonthDay.of(4, 21)), law = "L2"),
            HolidayRule("Facultativo", Kind.PONTO_FACULTATIVO, DateRule.Fixed(MonthDay.of(4, 21)), law = "L3"),
        )
        val cal = HolidayCalendar(
            DataMeta(null, 2020..2030, emptySet()),
            listOf(HolidaySource(Scope.ESTADUAL, "Estado", local), HolidaySource(Scope.NACIONAL, "Brasil", rules)),
        )
        val day = cal.byDate(2026, includeOptional = true)[d("2026-04-21")]!!
        // Todas as datas do dia aparecem; feriado nacional primeiro, ponto facultativo por último.
        assertEquals(listOf("Tiradentes", "Fundação", "Facultativo"), day.map { it.name })
        assertEquals(Kind.FERIADO, day.minOf { it.kind })
        assertEquals(listOf("Tiradentes", "Fundação"), cal.byDate(2026, includeOptional = false).getValue(d("2026-04-21")).map { it.name })
    }

    @Test fun classificacao() {
        fun h(kind: Kind, scope: Scope) = Holiday(d("2026-01-01"), "x", kind, scope, "j", "l", null).classification
        assertEquals("Feriado nacional", h(Kind.FERIADO, Scope.NACIONAL))
        assertEquals("Feriado estadual", h(Kind.FERIADO, Scope.ESTADUAL))
        assertEquals("Feriado municipal", h(Kind.FERIADO, Scope.MUNICIPAL))
        assertEquals("Ponto facultativo federal", h(Kind.PONTO_FACULTATIVO, Scope.NACIONAL))
        assertEquals("Ponto facultativo estadual", h(Kind.PONTO_FACULTATIVO, Scope.ESTADUAL))
        assertEquals("Data comemorativa", h(Kind.DATA_COMEMORATIVA, Scope.ESTADUAL))
    }
}
