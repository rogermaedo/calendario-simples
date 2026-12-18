package br.com.maedodeam.calendariosimples

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.maedodeam.calendariosimples.settings.Preferences
import br.com.maedodeam.calendariosimples.settings.PreferencesStore
import br.com.maedodeam.calendariosimples.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek

@RunWith(AndroidJUnit4::class)
class PreferencesStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val file = "preferencias-teste"

    @Before fun clean() {
        context.getSharedPreferences(file, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun store() = PreferencesStore(context.getSharedPreferences(file, Context.MODE_PRIVATE))

    @Test fun padroes() {
        assertEquals(Preferences(), store().load())
    }

    @Test fun persisteTodasAsPreferencias() {
        val p = Preferences(ThemeMode.ESCURO, DayOfWeek.MONDAY, showOptional = false, uf = "SP", municipality = "3550308")
        store().save(p)
        assertEquals(p, store().load())
        store().save(p.copy(uf = null, municipality = null, theme = ThemeMode.CLARO))
        assertEquals(p.copy(uf = null, municipality = null, theme = ThemeMode.CLARO), store().load())
    }

    @Test fun valorInvalidoVoltaAoPadrao() {
        context.getSharedPreferences(file, Context.MODE_PRIVATE).edit().putString("tema", "ROXO").commit()
        assertEquals(ThemeMode.SISTEMA, store().load().theme)
    }
}
