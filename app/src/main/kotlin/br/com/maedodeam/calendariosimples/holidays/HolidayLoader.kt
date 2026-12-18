package br.com.maedodeam.calendariosimples.holidays

/**
 * Monta o [HolidayCalendar] da localidade escolhida lendo somente os arquivos necessários:
 * o nacional e, se selecionados, o da UF e o do município.
 *
 * [read] recebe um caminho relativo a `assets/holidays/` e devolve o conteúdo, ou null se não existir.
 * Não faz I/O por conta própria: quem chama decide a thread.
 */
class HolidayLoader(private val read: (String) -> String?) {

    data class Result(
        val calendar: HolidayCalendar,
        /** UF selecionada sem arquivo de dados verificados. */
        val stateUnavailable: Boolean,
        /** Município selecionado sem arquivo de dados verificados. */
        val municipalityUnavailable: Boolean,
    )

    fun load(uf: String?, municipality: String?): Result {
        val national = HolidayFile.parse(requireNotNull(read(NATIONAL)) { "Arquivo $NATIONAL ausente" })
        val sources = mutableListOf(HolidaySource(Scope.NACIONAL, "Brasil", national.rules))
        var stateUnavailable = false
        var municipalityUnavailable = false
        if (uf != null) {
            val state = read("uf/$uf.tsv")?.let(HolidayFile::parse)
            if (state == null) stateUnavailable = true
            else sources += HolidaySource(Scope.ESTADUAL, state.jurisdiction(uf), state.rules)
        }
        if (uf != null && municipality != null) {
            val muni = read("mun/$municipality.tsv")?.let(HolidayFile::parse)
            if (muni == null) municipalityUnavailable = true
            else sources += HolidaySource(Scope.MUNICIPAL, muni.jurisdiction(municipality), muni.rules)
        }
        return Result(HolidayCalendar(HolidayFile.meta(national), sources), stateUnavailable, municipalityUnavailable)
    }

    fun localities(): List<Locality> = read(INDEX)?.let(LocalityIndex::parse).orEmpty()

    private fun HolidayFile.Parsed.jurisdiction(fallback: String) =
        meta["jurisdiction"]?.firstOrNull() ?: fallback

    companion object {
        const val NATIONAL = "BR.tsv"
        const val INDEX = "index.tsv"
    }
}
