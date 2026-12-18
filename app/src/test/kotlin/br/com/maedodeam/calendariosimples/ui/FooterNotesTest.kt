package br.com.maedodeam.calendariosimples.ui

import br.com.maedodeam.calendariosimples.holidays.AssetReader
import br.com.maedodeam.calendariosimples.holidays.HolidayLoader
import br.com.maedodeam.calendariosimples.settings.Preferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FooterNotesTest {
    private val loader = AssetReader().loader()

    @Test fun anoForaDaCobertura() {
        val data = loader.load(null, null)
        val c = data.calendar.meta.coverage
        assertEquals(listOf("Feriados disponíveis somente de ${c.first} a ${c.last}."), footerNotes(c.last + 1, data, Preferences(), true))
    }

    @Test fun pontosFacultativosNaoPublicados() {
        val data = loader.load(null, null)
        val year = data.calendar.meta.federalOptionalYears.max() + 1
        assertTrue(footerNotes(year, data, Preferences(), true).any { it.contains("ainda não publicados") })
        assertTrue(footerNotes(year, data, Preferences(showOptional = false), true).none { it.contains("publicados") })
    }

    @Test fun mesSemFeriadosEUfIndisponivel() {
        val data = HolidayLoader { if (it == "BR.tsv") AssetReader().read(it) else null }.load("XX", null)
        val notes = footerNotes(2026, data, Preferences(uf = "XX"), hasHolidays = false)
        assertTrue(notes.contains("Nenhum feriado neste mês."))
        assertTrue(notes.contains("Feriados estaduais de XX indisponíveis."))
    }

    @Test fun formatacao() {
        assertEquals("25/12/2026", PtBr.date(LocalDate.of(2026, 12, 25)))
        assertEquals("sexta-feira, 25 de dezembro de 2026", PtBr.longDate(LocalDate.of(2026, 12, 25)))
    }
}
