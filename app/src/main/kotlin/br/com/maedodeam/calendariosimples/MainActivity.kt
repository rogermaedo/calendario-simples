package br.com.maedodeam.calendariosimples

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.com.maedodeam.calendariosimples.calendar.millisUntilNextMidnight
import br.com.maedodeam.calendariosimples.calendar.today
import br.com.maedodeam.calendariosimples.holidays.HolidayLoader
import br.com.maedodeam.calendariosimples.settings.Preferences
import br.com.maedodeam.calendariosimples.settings.PreferencesStore
import br.com.maedodeam.calendariosimples.settings.ThemeMode
import br.com.maedodeam.calendariosimples.ui.AppTheme
import br.com.maedodeam.calendariosimples.ui.CalendarApp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    /** Data de hoje; reavaliada ao voltar ao app (data/fuso podem ter mudado) e à meia-noite. */
    private var today by mutableStateOf(today())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = PreferencesStore(getSharedPreferences(PreferencesStore.FILE, MODE_PRIVATE))
        var prefs by mutableStateOf(store.load())
        val loader = HolidayLoader { path ->
            runCatching { assets.open("holidays/$path").bufferedReader().use { it.readText() } }.getOrNull()
        }
        val versionName = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()

        setContent {
            val dark = when (prefs.theme) {
                ThemeMode.SISTEMA -> isSystemInDarkTheme()
                ThemeMode.CLARO -> false
                ThemeMode.ESCURO -> true
            }
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(bars, bars)
            }
            LaunchedEffect(today) {
                delay(millisUntilNextMidnight())
                today = today()
            }
            AppTheme(dark) {
                CalendarApp(
                    today = today,
                    prefs = prefs,
                    onPrefsChange = { new: Preferences ->
                        prefs = new
                        store.save(new)
                        applySystemNightMode(new.theme)
                    },
                    loader = loader,
                    versionName = versionName,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        today = today()
    }

    /** No Android 12+, informa ao sistema o tema do app para que a janela inicial já abra na cor certa. */
    private fun applySystemNightMode(theme: ThemeMode) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val mode = when (theme) {
            ThemeMode.SISTEMA -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.CLARO -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.ESCURO -> UiModeManager.MODE_NIGHT_YES
        }
        getSystemService(UiModeManager::class.java).setApplicationNightMode(mode)
    }
}
