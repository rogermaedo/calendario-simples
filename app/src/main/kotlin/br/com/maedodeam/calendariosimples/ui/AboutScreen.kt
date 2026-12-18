package br.com.maedodeam.calendariosimples.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import br.com.maedodeam.calendariosimples.holidays.DataMeta
import br.com.maedodeam.calendariosimples.holidays.Locality
import br.com.maedodeam.calendariosimples.holidays.StateStatus

@Composable
fun AboutScreen(versionName: String, meta: DataMeta?, localities: List<Locality>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenTitleBar("Sobre", onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        ) {
            Text("Calendário Simples", style = MaterialTheme.typography.titleLarge)
            Text("Versão $versionName · Maedodeam", style = MaterialTheme.typography.bodyMedium)

            Heading("Dados de feriados")
            meta?.reviewed?.let { Body("Última atualização dos feriados: ${PtBr.date(it)}.") }
            meta?.let { m ->
                if (!m.coverage.isEmpty()) Body("Anos contemplados: ${m.coverage.first} a ${m.coverage.last}.")
                if (m.federalOptionalYears.isNotEmpty()) {
                    Body("Pontos facultativos federais: ${yearsText(m.federalOptionalYears)}.")
                }
            }
            Body("Feriados nacionais: todo o Brasil.")
            val withState = localities.filter { it.status != StateStatus.UNAVAILABLE }
            if (withState.isNotEmpty()) Body("Feriados estaduais: ${withState.joinToString(", ") { it.uf }}.")
            val withoutState = localities.filter { it.status == StateStatus.UNAVAILABLE }
            if (withoutState.isNotEmpty()) Body("Sem dados estaduais verificados: ${withoutState.joinToString(", ") { it.uf }}.")
            val munis = localities.flatMap { l -> l.municipalities.map { "${it.name} (${l.uf})" } }
            if (munis.isNotEmpty()) Body("Feriados municipais: ${munis.joinToString(", ")}.")
            Body(
                "Fontes: legislação federal, estadual e municipal e portarias federais anuais. " +
                    "Datas móveis são calculadas a partir da Páscoa. Os dados são atualizados somente " +
                    "por novas versões do aplicativo. Confirme datas importantes com o órgão responsável.",
            )

            Heading("Privacidade")
            Body(
                "O aplicativo funciona sem internet, não solicita permissões, não coleta, não armazena " +
                    "e não transmite dados pessoais. Não há anúncios, cadastro nem rastreamento. " +
                    "As preferências ficam somente neste aparelho.",
            )
            PrivacyPolicyLink()
            VSpace(24)
        }
    }
}

private fun yearsText(years: Set<Int>): String {
    val sorted = years.sorted()
    val contiguous = sorted.last() - sorted.first() + 1 == sorted.size
    return if (contiguous && sorted.size > 1) "${sorted.first()} a ${sorted.last()}" else sorted.joinToString(", ")
}

/** Política publicada (exigida pela Google Play). Abre no navegador; o app continua sem acesso à internet. */
const val PRIVACY_POLICY_URL = "https://github.com/rogermaedo/calendario-simples/blob/main/PRIVACY_POLICY.md"

@Composable
private fun PrivacyPolicyLink() {
    val uriHandler = LocalUriHandler.current
    Text(
        "Política de privacidade completa",
        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clickable(role = Role.Button) { runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) } }
            .padding(vertical = 12.dp),
    )
}

@Composable
private fun Heading(text: String) = Text(
    text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.secondary,
    modifier = Modifier.padding(top = 20.dp, bottom = 4.dp).semantics { heading() },
)

@Composable
private fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
