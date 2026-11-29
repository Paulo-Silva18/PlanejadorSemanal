package br.edu.iftm.planejador.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.domain.LIMITE_PADRAO_MIN
import br.edu.iftm.planejador.domain.formatarDuracao
import br.edu.iftm.planejador.viewmodel.PlanejadorViewModel
import kotlin.math.roundToInt

@Composable
fun ResumoContent(vm: PlanejadorViewModel, modifier: Modifier = Modifier) {
    val resumo by vm.resumo.collectAsStateWithLifecycle()
    val limites by vm.limites.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Resumo da semana", style = MaterialTheme.typography.titleLarge)
        Indicador("Horas alocadas na semana", formatarDuracao(resumo.totalMin))
        Indicador("Compromissos realizados", "${resumo.percRealizados}%")
        Indicador(
            "Dia mais sobrecarregado",
            resumo.diaMaisCarregado?.let { "${it.rotulo} (${resumo.ocupacaoPct}% do limite)" } ?: "—"
        )

        HorizontalDivider()
        Text("Carga máxima por dia", style = MaterialTheme.typography.titleLarge)
        DiaSemana.entries.forEach { d ->
            LinhaLimite(d, limites[d] ?: LIMITE_PADRAO_MIN) { vm.definirLimite(d, it) }
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(valor, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun LinhaLimite(dia: DiaSemana, limiteMin: Int, onSalvar: (Int) -> Unit) {
    var horas by remember(limiteMin) { mutableFloatStateOf(limiteMin / 60f) }
    Column {
        Text("${dia.rotulo}: ${formatarDuracao((horas * 60).roundToInt())}")
        Slider(
            value = horas,
            onValueChange = { horas = it },
            onValueChangeFinished = { onSalvar((horas * 60).roundToInt()) },
            valueRange = 0.5f..16f,
            steps = 30
        )
    }
}
