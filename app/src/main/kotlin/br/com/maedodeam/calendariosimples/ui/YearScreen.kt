package br.com.maedodeam.calendariosimples.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.maedodeam.calendariosimples.R
import br.com.maedodeam.calendariosimples.calendar.YEAR_PAGES
import br.com.maedodeam.calendariosimples.calendar.monthGrid
import br.com.maedodeam.calendariosimples.calendar.weekDays
import br.com.maedodeam.calendariosimples.calendar.yearAtPage
import br.com.maedodeam.calendariosimples.calendar.yearToPage
import br.com.maedodeam.calendariosimples.holidays.Holiday
import br.com.maedodeam.calendariosimples.holidays.HolidayLoader
import br.com.maedodeam.calendariosimples.holidays.Kind
import br.com.maedodeam.calendariosimples.settings.Preferences
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import kotlin.math.max

@Composable
fun YearScreen(
    pager: PagerState,
    today: LocalDate,
    prefs: Preferences,
    data: HolidayLoader.Result?,
    onOpenMonth: (YearMonth) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val year = yearAtPage(pager.currentPage)
    Column(Modifier.fillMaxSize()) {
        TopBar {
            IconAction(R.drawable.ic_arrow_back, "Voltar ao mês", onClick = onBack)
            Spacer(Modifier.weight(1f))
            if (year != today.year) {
                TextButton(onClick = { pager.requestScrollToPage(yearToPage(today.year)) }) { Text("Hoje") }
            }
            IconAction(R.drawable.ic_settings, "Ajustes", onClick = onOpenSettings)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconAction(R.drawable.ic_chevron_left, "Ano anterior", enabled = pager.currentPage > 0) {
                pager.requestScrollToPage(pager.currentPage - 1)
            }
            Text(
                "$year",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            IconAction(R.drawable.ic_chevron_right, "Próximo ano", enabled = pager.currentPage < YEAR_PAGES - 1) {
                pager.requestScrollToPage(pager.currentPage + 1)
            }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth(), key = { it }) { page ->
            YearPage(yearAtPage(page), today, prefs, data, onOpenMonth, onOpenAbout)
        }
    }
}

@Composable
private fun YearPage(
    year: Int,
    today: LocalDate,
    prefs: Preferences,
    data: HolidayLoader.Result?,
    onOpenMonth: (YearMonth) -> Unit,
    onOpenAbout: () -> Unit,
) {
    val byDate = remember(data, year, prefs.showOptional) {
        data?.calendar?.byDate(year, prefs.showOptional).orEmpty()
    }
    // Colunas conforme largura disponível e escala de fonte (acessibilidade).
    val density = LocalDensity.current
    val width = with(density) { LocalWindowInfo.current.containerSize.width.toDp().value }
    val columns = (width / (124 * max(1f, density.fontScale))).toInt().coerceIn(1, 4)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
        Month.entries.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { m ->
                    MiniMonth(YearMonth.of(year, m), prefs.firstDayOfWeek, today, byDate, Modifier.weight(1f)) {
                        onOpenMonth(YearMonth.of(year, m))
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        VSpace(8)
        Footer(year, data, prefs, hasHolidays = null, kinds = byDate.values.flatten().mapTo(sortedSetOf()) { it.kind }, onOpenAbout = onOpenAbout)
        VSpace(16)
    }
}

/** Mês em miniatura desenhado num único Canvas (barato de compor e de desenhar). */
@Composable
private fun MiniMonth(
    month: YearMonth,
    first: DayOfWeek,
    today: LocalDate,
    byDate: Map<LocalDate, List<Holiday>>,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val cells = remember(month, first) { monthGrid(month, first) }
    val colors = LocalCalendarColors.current
    val scheme = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelSmall
    val measurer = rememberTextMeasurer(cacheSize = 48)
    val isCurrent = month == YearMonth.from(today)
    val monthHolidays = byDate.filterKeys { it.year == month.year && it.month == month.month }.values.flatten()
    val description = buildString {
        append(PtBr.month(month.month)).append(" de ").append(month.year)
        val count = monthHolidays.count { it.kind == Kind.FERIADO }
        append(if (count == 1) ", 1 feriado" else ", $count feriados")
    }
    val rowHeight = with(LocalDensity.current) { (style.fontSize * 1.9f).toDp() }
    val weeks = cells.size / 7

    Column(
        modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .clearAndSetSemantics { contentDescription = description; role = Role.Button }
            .padding(6.dp),
    ) {
        Text(
            PtBr.month(month.month),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            color = if (isCurrent) scheme.primary else scheme.onBackground,
            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
        )
        val header = weekDays(first)
        Canvas(Modifier.fillMaxWidth().height(rowHeight * (weeks + 1))) {
            val cw = size.width / 7f
            val rh = size.height / (weeks + 1)
            header.forEachIndexed { i, d ->
                val layout = measurer.measure(PtBr.weekdayInitial(d), style)
                drawText(
                    layout,
                    color = if (d == DayOfWeek.SUNDAY) colors.holiday else colors.muted,
                    topLeft = Offset(cw * i + (cw - layout.size.width) / 2f, (rh - layout.size.height) / 2f),
                )
            }
            cells.forEachIndexed { i, date ->
                if (date == null) return@forEachIndexed
                val col = i % 7
                val row = i / 7 + 1
                val kind = byDate[date]?.minOf { it.kind }
                val isToday = date == today
                val cx = cw * col + cw / 2f
                val cy = rh * row + rh / 2f
                if (isToday) drawCircle(scheme.primary, radius = minOf(cw, rh) / 2f, center = Offset(cx, cy))
                val color = when {
                    isToday -> scheme.onPrimary
                    date.dayOfWeek == DayOfWeek.SUNDAY || kind == Kind.FERIADO -> colors.holiday
                    kind == Kind.PONTO_FACULTATIVO -> colors.optional
                    else -> scheme.onBackground
                }
                val layout = measurer.measure(date.dayOfMonth.toString(), style)
                drawText(
                    layout,
                    color = color,
                    topLeft = Offset(cx - layout.size.width / 2f, cy - layout.size.height / 2f),
                )
            }
        }
    }
}
