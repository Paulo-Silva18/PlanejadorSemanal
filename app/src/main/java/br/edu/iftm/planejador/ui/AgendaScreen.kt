package br.edu.iftm.planejador.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.iftm.planejador.data.Compromisso
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.data.Status
import br.edu.iftm.planejador.data.fimMin
import br.edu.iftm.planejador.domain.LIMITE_PADRAO_MIN
import br.edu.iftm.planejador.domain.formatarDuracao
import br.edu.iftm.planejador.domain.formatarHora
import br.edu.iftm.planejador.ui.theme.CoresOcupacao
import br.edu.iftm.planejador.viewmodel.PlanejadorViewModel

@Composable
fun AgendaContent(vm: PlanejadorViewModel, onEditar: (Long) -> Unit, modifier: Modifier = Modifier) {
    val dia by vm.diaSelecionado.collectAsStateWithLifecycle()
    val todos by vm.compromissos.collectAsStateWithLifecycle()
    val limites by vm.limites.collectAsStateWithLifecycle()

    val doDia = todos.filter { it.dia == dia }.sortedBy { it.inicioMin }
    val usado = doDia.sumOf { it.duracaoMin }
    val limite = limites[dia] ?: LIMITE_PADRAO_MIN

    Column(modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = dia.ordinal, edgePadding = 8.dp) {
            DiaSemana.entries.forEach { d ->
                Tab(
                    selected = d == dia,
                    onClick = { vm.selecionarDia(d) },
                    text = { Text(d.abreviado) }
                )
            }
        }

        CartaoCarga(usado, limite)

        if (doDia.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhum compromisso em ${dia.rotulo}.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(doDia, key = { it.id }) { c ->
                    CartaoCompromisso(
                        c = c,
                        onClick = { onEditar(c.id) },
                        onAlternar = { vm.alternarStatus(c) },
                        onExcluir = { vm.excluir(c) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoCarga(usado: Int, limite: Int) {
    val prop = if (limite > 0) usado.toFloat() / limite else 0f
    // verde (< 75%) → amarelo (75% a 100%) → vermelho (acima do limite)
    val cor = when {
        prop > 1f -> CoresOcupacao.Vermelho
        prop >= 0.75f -> CoresOcupacao.Amarelo
        else -> CoresOcupacao.Verde
    }
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Carga do dia", style = MaterialTheme.typography.titleMedium)
            Text("${formatarDuracao(usado)} de ${formatarDuracao(limite)} (${(prop * 100).toInt()}%)")
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { prop.coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = cor,
                trackColor = cor.copy(alpha = 0.2f)
            )
            if (prop > 1f) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Limite excedido em ${formatarDuracao(usado - limite)}!",
                    color = CoresOcupacao.Vermelho,
                    fontWeight = FontWeight.Bold
                )
            } else if (prop >= 0.75f) {
                Spacer(Modifier.height(8.dp))
                Text("Atenção: agenda quase saturada.", color = Color(0xFF8D6E00))
            }
        }
    }
}

@Composable
private fun CartaoCompromisso(
    c: Compromisso,
    onClick: () -> Unit,
    onAlternar: () -> Unit,
    onExcluir: () -> Unit
) {
    val realizado = c.status == Status.REALIZADO
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${formatarHora(c.inicioMin)}–${formatarHora(c.fimMin)}  •  ${formatarDuracao(c.duracaoMin)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    c.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (realizado) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    "${c.categoria.rotulo} • ${c.status.rotulo}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Checkbox(checked = realizado, onCheckedChange = { onAlternar() })
            IconButton(onClick = onExcluir) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir")
            }
        }
    }
}
