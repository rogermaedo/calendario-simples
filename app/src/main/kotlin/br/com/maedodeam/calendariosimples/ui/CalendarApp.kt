package br.com.maedodeam.calendariosimples.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import br.com.maedodeam.calendariosimples.calendar.MONTH_PAGES
import br.com.maedodeam.calendariosimples.calendar.YEAR_PAGES
import br.com.maedodeam.calendariosimples.calendar.monthAtPage
import br.com.maedodeam.calendariosimples.calendar.toPage
import br.com.maedodeam.calendariosimples.calendar.yearToPage
import br.com.maedodeam.calendariosimples.holidays.HolidayLoader
import br.com.maedodeam.calendariosimples.holidays.Locality
import br.com.maedodeam.calendariosimples.settings.Preferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

enum class Screen { MONTH, YEAR, SETTINGS, ABOUT }

@Composable
fun CalendarApp(
    today: LocalDate,
    prefs: Preferences,
    onPrefsChange: (Preferences) -> Unit,
    loader: HolidayLoader,
    versionName: String,
) {
    // Somente os arquivos da localidade escolhida são lidos, fora da thread principal.
    val data by produceState<HolidayLoader.Result?>(null, prefs.uf, prefs.municipality) {
        value = withContext(Dispatchers.IO) { loader.load(prefs.uf, prefs.municipality) }
    }
    val stack = rememberSaveable(
        saver = listSaver(save = { s -> s.map { it.name } }, restore = { l -> l.map(Screen::valueOf).toMutableStateList() }),
    ) { mutableStateListOf(Screen.MONTH) }
    val screen = stack.last()
    fun push(s: Screen) = stack.add(s)
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

    val monthPager = rememberPagerState(YearMonth.from(today).toPage()) { MONTH_PAGES }
    val yearPager = rememberPagerState(yearToPage(today.year)) { YEAR_PAGES }

    BackHandler(enabled = stack.size > 1) { pop() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            when (screen) {
                Screen.MONTH -> MonthScreen(
                    pager = monthPager,
                    today = today,
                    prefs = prefs,
                    data = data,
                    onOpenYear = {
                        yearPager.requestScrollToPage(yearToPage(monthAtPage(monthPager.currentPage).year))
                        push(Screen.YEAR)
                    },
                    onOpenSettings = { push(Screen.SETTINGS) },
                    onOpenAbout = { push(Screen.ABOUT) },
                )
                Screen.YEAR -> YearScreen(
                    pager = yearPager,
                    today = today,
                    prefs = prefs,
                    data = data,
                    onOpenMonth = { month ->
                        monthPager.requestScrollToPage(month.toPage())
                        pop()
                    },
                    onBack = ::pop,
                    onOpenSettings = { push(Screen.SETTINGS) },
                    onOpenAbout = { push(Screen.ABOUT) },
                )
                Screen.SETTINGS -> SettingsScreen(
                    prefs = prefs,
                    localities = rememberLocalities(loader),
                    onChange = onPrefsChange,
                    onBack = ::pop,
                    onOpenAbout = { push(Screen.ABOUT) },
                )
                Screen.ABOUT -> AboutScreen(
                    versionName = versionName,
                    meta = data?.calendar?.meta,
                    localities = rememberLocalities(loader),
                    onBack = ::pop,
                )
            }
        }
    }
}

@Composable
private fun rememberLocalities(loader: HolidayLoader): List<Locality> {
    val list by produceState(emptyList<Locality>(), loader) {
        value = withContext(Dispatchers.IO) { loader.localities() }
    }
    return list
}
