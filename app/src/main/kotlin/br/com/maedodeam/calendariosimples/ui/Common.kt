package br.com.maedodeam.calendariosimples.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.maedodeam.calendariosimples.R
import br.com.maedodeam.calendariosimples.holidays.Holiday
import br.com.maedodeam.calendariosimples.holidays.Kind
import br.com.maedodeam.calendariosimples.holidays.Scope

@Composable
fun IconAction(@DrawableRes icon: Int, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(painterResource(icon), contentDescription = description)
    }
}

@Composable
fun TopBar(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun ScreenTitleBar(title: String, onBack: () -> Unit) {
    TopBar {
        IconAction(R.drawable.ic_arrow_back, "Voltar", onClick = onBack)
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 8.dp).semantics { heading() },
        )
    }
}

@Composable
fun kindColor(kind: Kind): Color {
    val c = LocalCalendarColors.current
    return when (kind) {
        Kind.FERIADO -> c.holiday
        Kind.PONTO_FACULTATIVO -> c.optional
        Kind.DATA_COMEMORATIVA -> c.commemorative
    }
}

@Composable
fun KindDot(kind: Kind?, modifier: Modifier = Modifier) {
    Box(
        modifier.size(5.dp).then(
            if (kind != null) Modifier.background(kindColor(kind), CircleShape) else Modifier,
        ),
    )
}

/** Linha da lista de feriados do mês. */
@Composable
fun HolidayRow(h: Holiday, onClick: () -> Unit) {
    val color = kindColor(h.kind)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "ver classificação", onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.widthIn(min = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(h.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = color)
            Text(
                PtBr.weekdayShort(h.date.dayOfWeek),
                style = MaterialTheme.typography.labelSmall,
                color = LocalCalendarColors.current.muted,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(h.name, style = MaterialTheme.typography.bodyLarge)
            val where = if (h.scope == Scope.NACIONAL) "" else " · ${h.jurisdiction}"
            Text(h.classification + where, style = MaterialTheme.typography.bodySmall, color = color)
        }
    }
}

/** Detalhes da classificação de uma data, ao tocar em um feriado. */
@Composable
fun HolidayDialog(h: Holiday, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
        title = { Text(h.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(PtBr.longDate(h.date).replaceFirstChar(Char::uppercaseChar))
                Text(
                    h.classification,
                    style = MaterialTheme.typography.titleSmall,
                    color = kindColor(h.kind),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(explanation(h), style = MaterialTheme.typography.bodyMedium)
                Text("Abrangência: ${h.jurisdiction}", style = MaterialTheme.typography.bodyMedium)
                Text("Fundamento: ${h.law}", style = MaterialTheme.typography.bodyMedium)
                h.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        },
    )
}

fun explanation(h: Holiday): String = when (h.kind) {
    Kind.FERIADO -> "Feriado instituído em lei."
    Kind.PONTO_FACULTATIVO -> when (h.scope) {
        Scope.NACIONAL -> "Não é feriado. Ponto facultativo nos órgãos da administração pública federal; " +
            "outros órgãos e empresas decidem por conta própria."
        else -> "Não é feriado. Ponto facultativo definido pelo poder público local."
    }
    Kind.DATA_COMEMORATIVA -> "Data comemorativa: não é feriado nem ponto facultativo."
}

/** Texto discreto, centralizado, para avisos e rodapés. */
@Composable
fun MutedText(text: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = LocalCalendarColors.current.muted,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
fun Legend(kinds: Set<Kind>) {
    FlowRow(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        kinds.sorted().forEach { kind ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                LegendItem(
                    kind,
                    when (kind) {
                        Kind.FERIADO -> "Feriado"
                        Kind.PONTO_FACULTATIVO -> "Ponto facultativo"
                        Kind.DATA_COMEMORATIVA -> "Data comemorativa"
                    },
                )
            }
        }
    }
}

@Composable
private fun LegendItem(kind: Kind, label: String) {
    KindDot(kind)
    Spacer(Modifier.width(6.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = LocalCalendarColors.current.muted)
}

@Composable
fun VSpace(h: Int) = Spacer(Modifier.height(h.dp))
