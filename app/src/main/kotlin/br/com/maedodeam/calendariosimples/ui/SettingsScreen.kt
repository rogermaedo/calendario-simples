package br.com.maedodeam.calendariosimples.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.maedodeam.calendariosimples.holidays.Locality
import br.com.maedodeam.calendariosimples.holidays.StateStatus
import br.com.maedodeam.calendariosimples.settings.Preferences
import br.com.maedodeam.calendariosimples.settings.ThemeMode
import java.time.DayOfWeek

@Composable
fun SettingsScreen(
    prefs: Preferences,
    localities: List<Locality>,
    onChange: (Preferences) -> Unit,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var dialog by remember { mutableStateOf<String?>(null) }
    val state = localities.firstOrNull { it.uf == prefs.uf }
    val municipality = state?.municipalities?.firstOrNull { it.ibge == prefs.municipality }

    Column(Modifier.fillMaxSize()) {
        ScreenTitleBar("Ajustes", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Section("Tema")
            Choice("Seguir o sistema", prefs.theme == ThemeMode.SISTEMA) { onChange(prefs.copy(theme = ThemeMode.SISTEMA)) }
            Choice("Claro", prefs.theme == ThemeMode.CLARO) { onChange(prefs.copy(theme = ThemeMode.CLARO)) }
            Choice("Escuro", prefs.theme == ThemeMode.ESCURO) { onChange(prefs.copy(theme = ThemeMode.ESCURO)) }

            Section("Primeiro dia da semana")
            Choice("Domingo", prefs.firstDayOfWeek == DayOfWeek.SUNDAY) { onChange(prefs.copy(firstDayOfWeek = DayOfWeek.SUNDAY)) }
            Choice("Segunda-feira", prefs.firstDayOfWeek == DayOfWeek.MONDAY) { onChange(prefs.copy(firstDayOfWeek = DayOfWeek.MONDAY)) }

            Section("Feriados")
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(prefs.showOptional, role = Role.Switch) { onChange(prefs.copy(showOptional = it)) }
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Exibir pontos facultativos", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = prefs.showOptional, onCheckedChange = null)
            }
            Item("Estado", state?.name ?: "Nenhum (somente feriados nacionais)") { dialog = "uf" }
            Item(
                "Município",
                when {
                    state == null -> "Escolha primeiro o estado"
                    municipality != null -> municipality.name
                    state.municipalities.isEmpty() -> "Sem dados municipais para ${state.uf}"
                    else -> "Nenhum"
                },
                enabled = state != null && state.municipalities.isNotEmpty(),
            ) { dialog = "mun" }
            MutedText(
                "Feriados municipais disponíveis somente para os municípios listados. " +
                    "A localização do aparelho não é usada.",
                Modifier.padding(top = 4.dp),
            )

            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Item("Sobre", "Versão, dados de feriados e privacidade", onClick = onOpenAbout)
            VSpace(24)
        }
    }

    when (dialog) {
        "uf" -> OptionsDialog(
            title = "Estado",
            options = listOf<Pair<String?, String>>(null to "Nenhum (somente feriados nacionais)") +
                localities.map { l ->
                    l.uf to l.name + if (l.status == StateStatus.UNAVAILABLE) " · sem dados" else ""
                },
            selected = prefs.uf,
            onDismiss = { dialog = null },
        ) { uf -> if (uf != prefs.uf) onChange(prefs.copy(uf = uf, municipality = null)) }
        "mun" -> OptionsDialog(
            title = "Município",
            options = listOf<Pair<String?, String>>(null to "Nenhum") +
                state?.municipalities.orEmpty().map { it.ibge to it.name },
            selected = prefs.municipality,
            onDismiss = { dialog = null },
        ) { onChange(prefs.copy(municipality = it)) }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() },
    )
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Item(title: String, value: String, enabled: Boolean = true, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        val alpha = if (enabled) 1f else 0.5f
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = LocalCalendarColors.current.muted.copy(alpha = alpha))
    }
}

@Composable
private fun OptionsDialog(
    title: String,
    options: List<Pair<String?, String>>,
    selected: String?,
    onDismiss: () -> Unit,
    onSelect: (String?) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        title = { Text(title) },
        text = {
            LazyColumn {
                items(options, key = { it.first ?: "" }) { (value, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(value == selected, role = Role.RadioButton) { onSelect(value); onDismiss() }
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = value == selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
    )
}
