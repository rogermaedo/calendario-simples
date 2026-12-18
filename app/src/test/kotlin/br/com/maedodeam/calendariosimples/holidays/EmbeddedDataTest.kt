package br.com.maedodeam.calendariosimples.holidays

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Testes sobre os dados realmente embarcados no app (src/main/assets/holidays). */
class EmbeddedDataTest {
    private val assets = AssetReader()
    private fun d(s: String) = LocalDate.parse(s)

    @Test fun todosOsArquivosSaoValidos() {
        val files = assets.dir.walkTopDown().filter { it.isFile && it.name.endsWith(".tsv") && it.name != "index.tsv" }.toList()
        assertTrue(files.size > 2)
        files.forEach { f ->
            val parsed = HolidayFile.parse(f.readText())
            assertNotNull("${f.name}: @jurisdiction", parsed.meta["jurisdiction"])
            assertTrue("${f.name}: sem regras", parsed.rules.isNotEmpty() || f.parentFile.name == "uf")
        }
    }

    @Test fun indiceCobreAs27UFsEOsMunicipiosTemArquivo() {
        val localities = assets.loader().localities()
        assertEquals(27, localities.size)
        assertEquals(27, localities.map { it.uf }.toSet().size)
        localities.forEach { l ->
            if (l.status != StateStatus.UNAVAILABLE) assertTrue(l.uf, assets.dir.resolve("uf/${l.uf}.tsv").exists())
            l.municipalities.forEach { m ->
                assertTrue(m.name, assets.dir.resolve("mun/${m.ibge}.tsv").exists())
                assertEquals(7, m.ibge.length)
            }
        }
    }

    @Test fun metadadosDaRevisao() {
        val meta = assets.loader().load(null, null).calendar.meta
        assertNotNull("data da última revisão", meta.reviewed)
        assertFalse(meta.coverage.isEmpty())
        assertTrue(meta.federalOptionalYears.isNotEmpty())
    }

    @Test fun carregaSomenteOsArquivosNecessarios() {
        assets.loader().load(null, null)
        assertEquals(listOf("BR.tsv"), assets.reads)
        assets.reads.clear()
        assets.loader().load("SP", "3550308")
        assertEquals(listOf("BR.tsv", "uf/SP.tsv", "mun/3550308.tsv"), assets.reads)
    }

    @Test fun feriadoEstadualEMunicipal() {
        val cal = assets.loader().load("SP", "3550308").calendar
        val y2026 = cal.forYear(2026)
        val nineJuly = y2026.single { it.date == d("2026-07-09") }
        assertEquals(Scope.ESTADUAL, nineJuly.scope)
        assertEquals("Feriado estadual", nineJuly.classification)
        val anniversary = y2026.single { it.date == d("2026-01-25") }
        assertEquals("Feriado municipal", anniversary.classification)
        assertEquals("São Paulo (SP)", anniversary.jurisdiction)
        assertTrue(y2026.any { it.date == d("2026-06-04") && it.scope == Scope.MUNICIPAL && it.kind == Kind.FERIADO })
        // 2020: 9 de julho antecipado para 25 de maio pela Lei estadual nº 17.264/2020.
        val y2020 = cal.forYear(2020).filter { it.scope == Scope.ESTADUAL }
        assertTrue(y2020.any { it.date == d("2020-05-25") })
        assertTrue(y2020.none { it.date == d("2020-07-09") })
    }

    @Test fun coincidentesNoDistritoFederal() {
        val day = assets.loader().load("DF", null).calendar.byDate(2026, includeOptional = true)[d("2026-04-21")]!!
        assertEquals(listOf("Tiradentes", "Fundação de Brasília"), day.map { it.name })
        assertEquals(listOf(Scope.NACIONAL, Scope.ESTADUAL), day.map { it.scope })
    }

    @Test fun dataMagnaDeSantaCatarinaNoDomingo() {
        val sc = assets.loader().load("SC", null).calendar.forYear(2026).filter { it.scope == Scope.ESTADUAL }
        assertEquals(listOf(d("2026-08-16")), sc.map { it.date })
    }

    @Test fun pontoFacultativoEstadualEDataComemorativa() {
        val go = assets.loader().load("GO", null).calendar.forYear(2026).filter { it.scope == Scope.ESTADUAL }
        assertTrue(go.all { it.kind == Kind.PONTO_FACULTATIVO })
        val pr = assets.loader().load("PR", null).calendar.forYear(2026).filter { it.scope == Scope.ESTADUAL }
        assertEquals(Kind.DATA_COMEMORATIVA, pr.single().kind)
        assertEquals("Data comemorativa", pr.single().classification)
    }

    @Test fun transferenciaDoAcre() {
        val ac = assets.loader().load("AC", null).calendar.forYear(2026).filter { it.scope == Scope.ESTADUAL }
        // Calendário oficial de 2026 (TJAC): Dia do Católico 20/01 (terça) comemorado em 22/01; Tratado de Petrópolis 17/11 em 19/11.
        assertTrue(ac.any { it.name == "Dia do Católico" && it.date == d("2026-01-22") })
        assertTrue(ac.any { it.name == "Dia do Evangélico" && it.date == d("2026-01-23") })
        assertTrue(ac.any { it.name == "Tratado de Petrópolis" && it.date == d("2026-11-19") })
        assertTrue(ac.any { it.name.startsWith("Aniversário do Acre") && it.date == d("2026-06-15") })
    }

    @Test fun ufSemArquivoInformaIndisponibilidade() {
        val r = HolidayLoader { path -> if (path == "BR.tsv") assets.read(path) else null }.load("XX", "0000000")
        assertTrue(r.stateUnavailable)
        assertTrue(r.municipalityUnavailable)
        assertTrue(r.calendar.forYear(2026).all { it.scope == Scope.NACIONAL })
    }
}
