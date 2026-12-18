package br.com.maedodeam.calendariosimples.settings

import android.content.SharedPreferences
import java.time.DayOfWeek

enum class ThemeMode { SISTEMA, CLARO, ESCURO }

data class Preferences(
    val theme: ThemeMode = ThemeMode.SISTEMA,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    val showOptional: Boolean = true,
    /** Sigla da UF, ou null para somente feriados nacionais. */
    val uf: String? = null,
    /** Código IBGE do município, ou null. */
    val municipality: String? = null,
)

/**
 * Persistência em SharedPreferences (componente do sistema, sem dependência extra).
 * O arquivo tem poucos bytes; a leitura ocorre uma vez na abertura.
 */
class PreferencesStore(private val prefs: SharedPreferences) {

    fun load(): Preferences = Preferences(
        theme = prefs.getString(KEY_THEME, null)
            ?.let { v -> ThemeMode.entries.firstOrNull { it.name == v } } ?: ThemeMode.SISTEMA,
        firstDayOfWeek = if (prefs.getString(KEY_FIRST_DAY, null) == DayOfWeek.MONDAY.name) DayOfWeek.MONDAY else DayOfWeek.SUNDAY,
        showOptional = prefs.getBoolean(KEY_OPTIONAL, true),
        uf = prefs.getString(KEY_UF, null),
        municipality = prefs.getString(KEY_MUNICIPALITY, null),
    )

    fun save(p: Preferences) {
        prefs.edit()
            .putString(KEY_THEME, p.theme.name)
            .putString(KEY_FIRST_DAY, p.firstDayOfWeek.name)
            .putBoolean(KEY_OPTIONAL, p.showOptional)
            .putString(KEY_UF, p.uf)
            .putString(KEY_MUNICIPALITY, p.municipality)
            .apply()
    }

    companion object {
        const val FILE = "preferencias"
        private const val KEY_THEME = "tema"
        private const val KEY_FIRST_DAY = "primeiro_dia"
        private const val KEY_OPTIONAL = "pontos_facultativos"
        private const val KEY_UF = "uf"
        private const val KEY_MUNICIPALITY = "municipio"
    }
}
