package br.com.maedodeam.calendariosimples.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Gera o Baseline Profile cobrindo a abertura e as jornadas principais.
 * Executar: ./gradlew :app:generateBaselineProfile (com emulador/dispositivo conectado).
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(packageName = PACKAGE, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        waitForCalendar()
        swipeMonths(times = 3)
        openYearAndBack()
        scrollMonth()
    }
}
