package br.com.maedodeam.calendariosimples.holidays

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay

class HolidayRulesTest {

    private fun d(s: String) = LocalDate.parse(s)

    @Test fun feriadosMoveisCalculadosPelaPascoa() {
        // 2026: Páscoa em 5 de abril.
        assertEquals(d("2026-02-16"), DateRule.EasterOffset(-48).dateIn(2026)) // segunda de Carnaval
        assertEquals(d("2026-02-17"), DateRule.EasterOffset(-47).dateIn(2026)) // terça de Carnaval
        assertEquals(d("2026-02-18"), DateRule.EasterOffset(-46).dateIn(2026)) // Quarta-feira de Cinzas
        assertEquals(d("2026-04-03"), DateRule.EasterOffset(-2).dateIn(2026))  // Paixão de Cristo
        assertEquals(d("2026-06-04"), DateRule.EasterOffset(60).dateIn(2026))  // Corpus Christi
        // 2025: Páscoa em 20 de abril.
        assertEquals(d("2025-04-18"), DateRule.EasterOffset(-2).dateIn(2025))
        assertEquals(d("2025-06-19"), DateRule.EasterOffset(60).dateIn(2025))
        assertEquals(d("2025-03-04"), DateRule.EasterOffset(-47).dateIn(2025))
    }

    @Test fun dataFixaEm29deFevereiro() {
        val rule = DateRule.Fixed(MonthDay.of(2, 29))
        assertEquals(d("2024-02-29"), rule.dateIn(2024))
        assertNull(rule.dateIn(2026))
    }

    @Test fun domingoSeguinte() {
        // Data Magna de SC: 11/08, transferida para o domingo seguinte.
        val rule = HolidayFile.parseDateRule("08-11>7")
        assertEquals(DateRule.WeekdayOnOrAfter(MonthDay.of(8, 11), DayOfWeek.SUNDAY), rule)
        assertEquals(d("2026-08-16"), rule.dateIn(2026))
        assertEquals(d("2024-08-11"), rule.dateIn(2024)) // já é domingo
        assertEquals(d("2018-08-12"), rule.dateIn(2018)) // sábado
        assertEquals(d("2011-08-14"), rule.dateIn(2011)) // quinta
    }

    @Test fun vigencia() {
        val r = HolidayRule("X", Kind.FERIADO, DateRule.Fixed(MonthDay.of(11, 20)), fromYear = 2024, law = "L")
        assertNull(r.dateIn(2023))
        assertEquals(d("2024-11-20"), r.dateIn(2024))
        val revoked = r.copy(fromYear = null, toYear = 2013)
        assertEquals(d("2013-11-20"), revoked.dateIn(2013))
        assertNull(revoked.dateIn(2014))
    }

    @Test fun dataUnica() {
        val r = DateRule.Single(d("2026-10-30"))
        assertEquals(d("2026-10-30"), r.dateIn(2026))
        assertNull(r.dateIn(2027))
    }

    @Test fun leituraDoFormato() {
        val p = HolidayFile.parse(
            "# comentário\n@reviewed\t2026-12-17\n@coverage\t2020\t2035\n@federal-optional-years\t2025,2026\n" +
                "F\t01-01\t-\t-\tConfraternização Universal\tLei nº 662/1949\t-\n" +
                "P\tE-47\t2020\t2030\tCarnaval\tPortaria\tNota\r\n",
        )
        assertEquals(2, p.rules.size)
        assertEquals(Kind.PONTO_FACULTATIVO, p.rules[1].kind)
        assertEquals(DateRule.EasterOffset(-47), p.rules[1].rule)
        assertEquals(2030, p.rules[1].toYear)
        assertEquals("Nota", p.rules[1].note)
        assertNull(p.rules[0].note)
        val meta = HolidayFile.meta(p)
        assertEquals(d("2026-12-17"), meta.reviewed)
        assertEquals(2020..2035, meta.coverage)
        assertEquals(setOf(2025, 2026), meta.federalOptionalYears)
    }

    @Test(expected = IllegalArgumentException::class)
    fun linhaInvalidaFalha() {
        HolidayFile.parse("X\t01-01\t-\t-\tNome\tLei\t-\n")
    }
}
