package br.com.maedodeam.calendariosimples.calendar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** "Hoje" depende do fuso e da data do aparelho; o app reavalia ao voltar ao primeiro plano e à meia-noite. */
class TodayTest {
    private val instant = Instant.parse("2026-01-01T02:30:00Z")

    @Test fun alteracaoDeFusoHorario() {
        assertEquals(LocalDate.of(2025, 12, 31), today(Clock.fixed(instant, ZoneId.of("America/Sao_Paulo"))))
        // Fernando de Noronha (UTC-2): 00h30 de 1º de janeiro, enquanto em Brasília ainda é 31 de dezembro.
        assertEquals(LocalDate.of(2026, 1, 1), today(Clock.fixed(instant, ZoneId.of("America/Noronha"))))
        assertEquals(LocalDate.of(2026, 1, 1), today(Clock.fixed(instant, ZoneId.of("UTC"))))
        assertEquals(LocalDate.of(2026, 1, 1), today(Clock.fixed(instant, ZoneId.of("Asia/Tokyo"))))
        assertEquals(LocalDate.of(2025, 12, 31), today(Clock.fixed(instant, ZoneId.of("America/Rio_Branco"))))
    }

    @Test fun alteracaoDaDataDoAparelho() {
        val zone = ZoneId.of("America/Sao_Paulo")
        val before = today(Clock.fixed(Instant.parse("2026-03-10T15:00:00Z"), zone))
        val after = today(Clock.fixed(Instant.parse("2027-07-04T15:00:00Z"), zone))
        assertEquals(LocalDate.of(2026, 3, 10), before)
        assertEquals(LocalDate.of(2027, 7, 4), after)
        // A página do mês de "hoje" acompanha a nova data.
        assertEquals(java.time.YearMonth.of(2027, 7), monthAtPage(java.time.YearMonth.from(after).toPage()))
    }

    @Test fun milissegundosAteMeiaNoite() {
        val zone = ZoneId.of("America/Sao_Paulo")
        // 23:59:00 em São Paulo (UTC-3) = 02:59 UTC do dia seguinte.
        val clock = Clock.fixed(Instant.parse("2026-06-11T02:59:00Z"), zone)
        assertEquals(60_000L, millisUntilNextMidnight(clock))
        val noon = Clock.fixed(Instant.parse("2026-06-10T15:00:00Z"), zone)
        assertEquals(12 * 3_600_000L, millisUntilNextMidnight(noon))
    }
}
