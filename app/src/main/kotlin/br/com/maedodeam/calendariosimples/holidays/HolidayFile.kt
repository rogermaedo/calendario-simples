package br.com.maedodeam.calendariosimples.holidays

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay

/**
 * Leitor do formato TSV embarcado em assets/holidays (gerado por tools/holidays).
 *
 * Linhas iniciadas por `#` são comentários; por `@`, metadados (`@chave<TAB>valor...`).
 * Demais linhas: `tipo<TAB>regra<TAB>de<TAB>até<TAB>nome<TAB>fundamento<TAB>nota`
 *  - tipo: F (feriado), P (ponto facultativo), C (data comemorativa)
 *  - regra: `MM-DD` (fixa), `MM-DD>N` (primeiro dia da semana ISO N em ou após MM-DD),
 *    `E+N`/`E-N` (Páscoa + N dias) ou `AAAA-MM-DD` (data única)
 *  - de/até: ano inicial/final de vigência, ou `-`
 *  - nota: texto ou `-`
 */
object HolidayFile {

    class Parsed(val meta: Map<String, List<String>>, val rules: List<HolidayRule>)

    fun parse(text: String): Parsed {
        val meta = LinkedHashMap<String, List<String>>()
        val rules = ArrayList<HolidayRule>()
        text.lineSequence().forEachIndexed { index, raw ->
            val line = raw.trimEnd('\r')
            when {
                line.isBlank() || line.startsWith("#") -> Unit
                line.startsWith("@") -> {
                    val parts = line.substring(1).split('\t')
                    meta[parts[0]] = parts.drop(1)
                }
                else -> rules += parseRule(line, index + 1)
            }
        }
        return Parsed(meta, rules)
    }

    private fun parseRule(line: String, lineNo: Int): HolidayRule {
        val c = line.split('\t')
        require(c.size == 7) { "Linha $lineNo: esperadas 7 colunas, encontradas ${c.size}" }
        val kind = when (c[0]) {
            "F" -> Kind.FERIADO
            "P" -> Kind.PONTO_FACULTATIVO
            "C" -> Kind.DATA_COMEMORATIVA
            else -> throw IllegalArgumentException("Linha $lineNo: tipo inválido '${c[0]}'")
        }
        return HolidayRule(
            name = c[4],
            kind = kind,
            rule = parseDateRule(c[1], lineNo),
            fromYear = c[2].optional()?.toInt(),
            toYear = c[3].optional()?.toInt(),
            law = c[5],
            note = c[6].optional(),
        )
    }

    fun parseDateRule(text: String, lineNo: Int = 0): DateRule = when {
        text.startsWith("E") -> DateRule.EasterOffset(text.substring(1).toInt())
        text.length == 7 && text[5] == '>' -> DateRule.WeekdayOnOrAfter(
            MonthDay.of(text.substring(0, 2).toInt(), text.substring(3, 5).toInt()),
            DayOfWeek.of(text.substring(6).toInt()),
        )
        text.length == 5 -> DateRule.Fixed(MonthDay.of(text.substring(0, 2).toInt(), text.substring(3, 5).toInt()))
        text.length == 10 -> DateRule.Single(LocalDate.parse(text))
        else -> throw IllegalArgumentException("Linha $lineNo: regra de data inválida '$text'")
    }

    private fun String.optional(): String? = takeUnless { it == "-" || it.isEmpty() }

    fun meta(parsed: Parsed): DataMeta {
        val reviewed = parsed.meta["reviewed"]?.firstOrNull()?.let(LocalDate::parse)
        val coverage = parsed.meta["coverage"]?.let { it[0].toInt()..it[1].toInt() } ?: IntRange.EMPTY
        val optional = parsed.meta["federal-optional-years"]?.firstOrNull()
            ?.split(',')?.filter { it.isNotBlank() }?.map { it.trim().toInt() }?.toSet() ?: emptySet()
        return DataMeta(reviewed, coverage, optional)
    }
}

/** Índice de localidades disponíveis (assets/holidays/index.tsv). */
data class Locality(val uf: String, val name: String, val status: StateStatus, val municipalities: List<Municipality>)

data class Municipality(val ibge: String, val name: String, val uf: String)

enum class StateStatus {
    /** Há feriados estaduais verificados. */
    DATA,
    /** Verificado: a UF não possui feriados estaduais além dos nacionais. */
    NONE,
    /** Não há dados verificados para a UF. */
    UNAVAILABLE,
}

object LocalityIndex {
    /**
     * Formato: `S<TAB>UF<TAB>Nome<TAB>status` (status: data|none|unavailable) e
     * `M<TAB>UF<TAB>códigoIBGE<TAB>Nome` para municípios com dados.
     */
    fun parse(text: String): List<Locality> {
        val states = LinkedHashMap<String, Pair<String, StateStatus>>()
        val munis = LinkedHashMap<String, MutableList<Municipality>>()
        text.lineSequence().map { it.trimEnd('\r') }
            .filter { it.isNotBlank() && !it.startsWith("#") && !it.startsWith("@") }
            .forEach { line ->
                val c = line.split('\t')
                when (c[0]) {
                    "S" -> states[c[1]] = c[2] to when (c[3]) {
                        "data" -> StateStatus.DATA
                        "none" -> StateStatus.NONE
                        else -> StateStatus.UNAVAILABLE
                    }
                    "M" -> munis.getOrPut(c[1]) { ArrayList() } += Municipality(c[2], c[3], c[1])
                    else -> throw IllegalArgumentException("Linha de índice inválida: $line")
                }
            }
        return states.map { (uf, v) -> Locality(uf, v.first, v.second, munis[uf].orEmpty().sortedBy { it.name }) }
    }
}
