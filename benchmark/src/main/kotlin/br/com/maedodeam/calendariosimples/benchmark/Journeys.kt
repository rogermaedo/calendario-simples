package br.com.maedodeam.calendariosimples.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

const val PACKAGE = "br.com.maedodeam.calendariosimples"

/** Espera o calendário mensal aparecer (botão "Próximo mês"). */
fun MacrobenchmarkScope.waitForCalendar() {
    check(device.wait(Until.hasObject(By.desc("Próximo mês")), 5_000)) { "Calendário não apareceu" }
}

/** Navega por meses com gestos horizontais e volta com os botões. */
fun MacrobenchmarkScope.swipeMonths(times: Int = 6) {
    val w = device.displayWidth
    val h = device.displayHeight
    repeat(times) {
        device.swipe(w * 4 / 5, h / 2, w / 5, h / 2, 12)
        device.waitForIdle()
    }
    repeat(times) {
        device.findObject(By.desc("Mês anterior"))?.click()
        device.waitForIdle()
    }
}

/** Abre a visão anual, troca de ano e volta a um mês. */
fun MacrobenchmarkScope.openYearAndBack() {
    device.findObject(By.text("Ano"))?.click()
    device.wait(Until.hasObject(By.desc("Próximo ano")), 3_000)
    device.findObject(By.desc("Próximo ano"))?.click()
    device.waitForIdle()
    device.findObject(By.desc("Ano anterior"))?.click()
    device.waitForIdle()
    device.findObject(By.descStartsWith("Março de"))?.click()
    device.waitForIdle()
}

/** Rola a tela mensal (lista de feriados). */
fun MacrobenchmarkScope.scrollMonth() {
    device.findObject(By.scrollable(true))?.let {
        it.setGestureMargin(device.displayWidth / 5)
        it.fling(Direction.DOWN)
        it.fling(Direction.UP)
    }
}
