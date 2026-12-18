package br.com.maedodeam.calendariosimples

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.com.maedodeam.calendariosimples.holidays.HolidayLoader
import br.com.maedodeam.calendariosimples.settings.Preferences
import br.com.maedodeam.calendariosimples.ui.AppTheme
import br.com.maedodeam.calendariosimples.ui.CalendarApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate

/** Interface real com os dados embarcados, "hoje" fixo em 15/04/2026. */
@RunWith(AndroidJUnit4::class)
class CalendarUiTest {
    @get:Rule val rule = createComposeRule()

    private val assets = InstrumentationRegistry.getInstrumentation().targetContext.assets
    private val loader = HolidayLoader { path -> runCatching { assets.open("holidays/$path").bufferedReader().use { it.readText() } }.getOrNull() }
    private var prefs by mutableStateOf(Preferences())

    private fun start(initial: Preferences = Preferences()) {
        prefs = initial
        rule.setContent {
            AppTheme(dark = false) {
                CalendarApp(LocalDate.of(2026, 4, 15), prefs, { prefs = it }, loader, "teste")
            }
        }
        rule.waitUntil(5_000) { rule.onAllNodesWithText("Tiradentes", substring = true).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun abreNoMesAtualComHojeEFeriados() {
        start()
        rule.onNodeWithText("Abril 2026").assertIsDisplayed()
        rule.onNodeWithContentDescription("quarta-feira, 15 de abril de 2026, hoje").assertExists()
        rule.onNodeWithContentDescription("terça-feira, 21 de abril de 2026, Feriado nacional: Tiradentes").assertExists()
        rule.onAllNodesWithText("Hoje").assertCountEquals0()
    }

    @Test fun navegaPorBotoesEVoltaParaHoje() {
        start()
        rule.onNodeWithContentDescription("Próximo mês").performClick()
        rule.onNodeWithText("Maio 2026").assertIsDisplayed()
        rule.onNodeWithContentDescription("Próximo mês").performClick()
        rule.onNodeWithText("Junho 2026").assertIsDisplayed()
        rule.onNodeWithContentDescription("Mês anterior").performClick()
        rule.onNodeWithContentDescription("Mês anterior").performClick()
        rule.onNodeWithContentDescription("Mês anterior").performClick()
        rule.onNodeWithText("Março 2026").assertIsDisplayed()
        rule.onNodeWithText("Hoje").performClick()
        rule.onNodeWithText("Abril 2026").assertIsDisplayed()
    }

    @Test fun transicaoDeAno() {
        start()
        repeat(9) { rule.onNodeWithContentDescription("Próximo mês").performClick() }
        rule.onNodeWithText("Janeiro 2027").assertIsDisplayed()
        rule.onNodeWithContentDescription("sexta-feira, 1 de janeiro de 2027", substring = true).assertExists()
    }

    @Test fun navegaPorGesto() {
        start()
        rule.onNodeWithText("Tiradentes", substring = true).performTouchInput { swipeLeft() }
        rule.waitForIdle()
        rule.onNodeWithText("Maio 2026").assertIsDisplayed()
        rule.onNodeWithText("Dia Mundial do Trabalho", substring = true).performTouchInput { swipeRight() }
        rule.waitForIdle()
        rule.onNodeWithText("Abril 2026").assertIsDisplayed()
    }

    @Test fun escolheMesEAno() {
        start()
        rule.onNodeWithText("Abril 2026").performClick()
        rule.onNodeWithContentDescription("Próximo ano").performClick()
        rule.onNodeWithText("2027").assertIsDisplayed()
        rule.onNodeWithContentDescription("dezembro de 2027", substring = true, ignoreCase = true).performClick()
        rule.onNodeWithText("Dezembro 2027").assertIsDisplayed()
    }

    @Test fun mostraClassificacaoDoFeriado() {
        start()
        rule.onNodeWithText("Tiradentes", substring = true).performClick()
        rule.onAllNodesWithText("Feriado nacional", substring = true).onFirst().assertIsDisplayed()
        rule.onNodeWithText("Fechar").performClick()
    }

    @Test fun visaoAnualAbreMes() {
        start()
        rule.onNodeWithText("Ano").performClick()
        rule.onNodeWithText("2026").assertIsDisplayed()
        rule.onNodeWithContentDescription("Próximo ano").performClick()
        rule.onNodeWithText("2027").assertIsDisplayed()
        rule.onNode(hasContentDescription("Março de 2027", substring = true)).performClick()
        rule.onNodeWithText("Março 2027").assertIsDisplayed()
    }

    @Test fun ajustesAlteramPreferencias() {
        start()
        rule.onNodeWithContentDescription("Ajustes").performClick()
        rule.onNodeWithText("Exibir pontos facultativos").performClick()
        assertFalse(prefs.showOptional)
        rule.onNodeWithText("Segunda-feira").performClick()
        assertEquals(DayOfWeek.MONDAY, prefs.firstDayOfWeek)
        rule.onNodeWithText("Escuro").performClick()
        rule.onNodeWithText("Estado").performClick()
        rule.onAllNodes(hasScrollAction()).onLast().performScrollToNode(hasText("São Paulo", substring = true))
        rule.onNodeWithText("São Paulo", substring = true).performClick()
        assertEquals("SP", prefs.uf)
        rule.onNodeWithContentDescription("Voltar").performClick()
        // Feriado estadual de SP passa a aparecer em julho.
        repeat(3) { rule.onNodeWithContentDescription("Próximo mês").performClick() }
        rule.waitUntil(5_000) { rule.onAllNodesWithText("Revolução Constitucionalista", substring = true).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun pontosFacultativosOcultos() {
        start(Preferences(showOptional = false))
        rule.onNodeWithContentDescription("Mês anterior").performClick()
        rule.onNodeWithContentDescription("Mês anterior").performClick()
        // Fevereiro/2026: Carnaval (16 e 17) é ponto facultativo federal.
        rule.onNodeWithText("Fevereiro 2026").assertIsDisplayed()
        rule.onAllNodesWithText("Carnaval", substring = true).assertCountEquals0()
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteractionCollection.assertCountEquals0() =
        assertEquals(0, fetchSemanticsNodes().size)
}
