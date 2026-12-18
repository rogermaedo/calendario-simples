package br.com.maedodeam.calendariosimples.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.maedodeam.calendariosimples.R
import br.com.maedodeam.calendariosimples.calendar.MAX_YEAR
import br.com.maedodeam.calendariosimples.calendar.MIN_YEAR
import br.com.maedodeam.calendariosimples.calendar.MONTH_PAGES
import br.com.maedodeam.calendariosimples.calendar.YEAR_PAGES
import br.com.maedodeam.calendariosimples.calendar.monthAtPage
import br.com.maedodeam.calendariosimples.calendar.monthGrid
import br.com.maedodeam.calendariosimples.calendar.toPage
import br.com.maedodeam.calendariosimples.calendar.weekDays
import br.com.maedodeam.calendariosimples.holidays.Holiday
import br.com.maedodeam.calendariosimples.holidays.HolidayLoader
import br.com.maedodeam.calendariosimples.holidays.Kind
import br.com.maedodeam.calendariosimples.settings.Preferences
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth

@Composable
fun MonthScreen(
    pager: PagerState,
    today: LocalDate,
    prefs: Preferences,
    data: HolidayLoader.Result?,
    onOpenYear: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val shown = monthAtPage(pager.currentPage)
    val thisMonth = YearMonth.from(today)
    var picker by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Holiday?>(null) }

    Column(Modifier.fillMaxSize()) {
        TopBar {
            TextButton(onClick = onOpenYear) {
                Icon(painterResource(R.drawable.ic_grid), contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ano")
            }
            Spacer(Modifier.weight(1f))
            if (shown != thisMonth) {
                TextButton(onClick = { pager.requestScrollToPage(thisMonth.toPage()) }) { Text("Hoje") }
            }
            IconAction(R.drawable.ic_settings, "Ajustes", onClick = onOpenSettings)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconAction(R.drawable.ic_chevron_left, "Mês anterior", enabled = pager.currentPage > 0) {
                pager.requestScrollToPage(pager.currentPage - 1)
            }
            TextButton(
                onClick = { picker = true },
                modifier = Modifier.weight(1f).semantics { heading() },
            ) {
                Text(
                    "${PtBr.month(shown.month)} ${shown.year}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Icon(painterResource(R.drawable.ic_arrow_drop_down), contentDescription = "Escolher mês e ano")
            }
            IconAction(R.drawable.ic_chevron_right, "Próximo mês", enabled = pager.currentPage < MONTH_PAGES - 1) {
                pager.requestScrollToPage(pager.currentPage + 1)
            }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth(), key = { it }) { page ->
            MonthPage(monthAtPage(page), today, prefs, data, onHolidayClick = { selected = it }, onOpenAbout = onOpenAbout)
        }
    }

    if (picker) {
        MonthPickerDialog(shown, onDismiss = { picker = false }) { pager.requestScrollToPage(it.toPage()) }
    }
    selected?.let { HolidayDialog(it) { selected = null } }
}

@Composable
private fun MonthPage(
    month: YearMonth,
    today: LocalDate,
    prefs: Preferences,
    data: HolidayLoader.Result?,
    onHolidayClick: (Holiday) -> Unit,
    onOpenAbout: () -> Unit,
) {
    val calendar = data?.calendar
    val byDate = remember(calendar, month.year, prefs.showOptional) {
        calendar?.byDate(month.year, prefs.showOptional).orEmpty()
    }
    val list = remember(calendar, month, prefs.showOptional) {
        calendar?.forMonth(month, prefs.showOptional).orEmpty()
    }
    // Duas colunas somente em janelas largas na horizontal (tablets, celulares deitados grandes).
    val window = LocalWindowInfo.current.containerSize
    val wide = window.width > window.height && with(LocalDensity.current) { window.width.toDp() } >= 600.dp

    val grid = @Composable { MonthGrid(month, prefs.firstDayOfWeek, today, byDate) }
    val details = @Composable {
        if (list.isNotEmpty()) {
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
            VSpace(4)
            list.forEach { h -> HolidayRow(h) { onHolidayClick(h) } }
        }
        VSpace(8)
        Footer(month.year, data, prefs, hasHolidays = list.isNotEmpty(), kinds = list.mapTo(sortedSetOf()) { it.kind }, onOpenAbout = onOpenAbout)
        VSpace(16)
    }

    if (wide) {
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { grid() }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { details() }
        }
    } else {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            grid()
            VSpace(8)
            details()
        }
    }
}

@Composable
private fun MonthGrid(month: YearMonth, first: DayOfWeek, today: LocalDate, byDate: Map<LocalDate, List<Holiday>>) {
    val cells = remember(month, first) { monthGrid(month, first) }
    val colors = LocalCalendarColors.current
    Column(Modifier.padding(horizontal = 8.dp)) {
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            weekDays(first).forEach { d ->
                Text(
                    PtBr.weekdayInitial(d),
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (d == DayOfWeek.SUNDAY) colors.holiday else colors.muted,
                )
            }
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    DayCell(date, date == today, date?.let(byDate::get), Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate?, isToday: Boolean, holidays: List<Holiday>?, modifier: Modifier) {
    Box(modifier.heightIn(min = 52.dp), contentAlignment = Alignment.Center) {
        if (date == null) return@Box
        val colors = LocalCalendarColors.current
        val kind = holidays?.minOf { it.kind }
        val red = date.dayOfWeek == DayOfWeek.SUNDAY || kind == Kind.FERIADO
        val textColor = when {
            isToday -> MaterialTheme.colorScheme.onPrimary
            red -> colors.holiday
            kind == Kind.PONTO_FACULTATIVO -> colors.optional
            else -> MaterialTheme.colorScheme.onBackground
        }
        val description = buildString {
            append(PtBr.longDate(date))
            if (isToday) append(", hoje")
            holidays?.forEach { append(", ").append(it.classification).append(": ").append(it.name) }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        ) {
            Box(
                Modifier
                    .defaultMinSize(36.dp, 36.dp)
                    .then(if (isToday) Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary) else Modifier)
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor,
                    fontWeight = if (isToday || red || kind != null) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
            Spacer(Modifier.height(2.dp))
            KindDot(kind)
        }
    }
}

/** Avisos discretos sobre a disponibilidade dos dados e data da última revisão. */
@Composable
fun Footer(
    year: Int,
    data: HolidayLoader.Result?,
    prefs: Preferences,
    hasHolidays: Boolean?,
    kinds: Set<Kind>,
    onOpenAbout: () -> Unit,
) {
    val calendar = data?.calendar ?: return
    // Legenda só quando há cores além do vermelho de feriado para explicar.
    if (kinds.any { it != Kind.FERIADO }) Legend(kinds + Kind.FERIADO)
    footerNotes(year, data, prefs, hasHolidays).forEach { MutedText(it) }
    calendar.meta.reviewed?.let { MutedText("Feriados atualizados em ${PtBr.date(it)} · Sobre", onClick = onOpenAbout) }
}

/** Avisos aplicáveis a um ano. Função pura, testável. */
fun footerNotes(year: Int, data: HolidayLoader.Result, prefs: Preferences, hasHolidays: Boolean?): List<String> {
    val calendar = data.calendar
    val c = calendar.meta.coverage
    if (!calendar.isCovered(year)) {
        return listOf("Feriados disponíveis somente de ${c.first} a ${c.last}.")
    }
    return buildList {
        if (hasHolidays == false) add("Nenhum feriado neste mês.")
        if (prefs.showOptional && !calendar.hasFederalOptionalDays(year)) {
            add("Pontos facultativos federais de $year ainda não publicados.")
        }
        if (data.stateUnavailable) add("Feriados estaduais de ${prefs.uf} indisponíveis.")
        if (data.municipalityUnavailable) add("Feriados municipais indisponíveis para o município escolhido.")
    }
}

@Composable
fun MonthPickerDialog(initial: YearMonth, onDismiss: () -> Unit, onPick: (YearMonth) -> Unit) {
    var year by remember { mutableIntStateOf(initial.year) }
    var choosingYear by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconAction(R.drawable.ic_chevron_left, "Ano anterior", enabled = year > MIN_YEAR) { year-- }
                TextButton(onClick = { choosingYear = !choosingYear }, modifier = Modifier.weight(1f)) {
                    Text("$year", style = MaterialTheme.typography.titleLarge)
                    Icon(painterResource(R.drawable.ic_arrow_drop_down), contentDescription = "Escolher ano")
                }
                IconAction(R.drawable.ic_chevron_right, "Próximo ano", enabled = year < MAX_YEAR) { year++ }
            }
        },
        text = {
            if (choosingYear) {
                val state = rememberLazyListState((year - MIN_YEAR - 3).coerceAtLeast(0))
                LazyColumn(Modifier.height(280.dp), state = state) {
                    items(YEAR_PAGES) { i ->
                        val y = MIN_YEAR + i
                        Text(
                            "$y",
                            textAlign = TextAlign.Center,
                            fontWeight = if (y == year) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { year = y; choosingYear = false }
                                .padding(12.dp),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Month.entries.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { m ->
                                val isSelected = m == initial.month && year == initial.year
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .then(
                                            if (isSelected) Modifier.background(MaterialTheme.colorScheme.primary)
                                            else Modifier,
                                        )
                                        .semantics { selected = isSelected; contentDescription = "${PtBr.month(m)} de $year" }
                                        .clickable(role = Role.Button) { onPick(YearMonth.of(year, m)); onDismiss() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        PtBr.monthShort(m),
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
