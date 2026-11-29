package br.edu.iftm.planejador.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.iftm.planejador.data.Categoria
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.data.Status
import br.edu.iftm.planejador.domain.formatarHora
import br.edu.iftm.planejador.viewmodel.PlanejadorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(vm: PlanejadorViewModel, id: Long, onVoltar: () -> Unit) {
    val existente = remember(id) { vm.compromissoPorId(id) }
    val diaInicial = remember { vm.diaSelecionado.value }

    var titulo by rememberSaveable { mutableStateOf(existente?.titulo ?: "") }
    var dia by rememberSaveable { mutableStateOf(existente?.dia ?: diaInicial) }
    var categoria by rememberSaveable { mutableStateOf(existente?.categoria ?: Categoria.ACADEMICO) }
    var inicio by rememberSaveable { mutableIntStateOf(existente?.inicioMin ?: (8 * 60)) }
    var duracaoTxt by rememberSaveable { mutableStateOf((existente?.duracaoMin ?: 60).toString()) }
    var status by rememberSaveable { mutableStateOf(existente?.status ?: Status.AGENDADO) }
    var erro by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarRelogio by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (id == 0L) "Novo compromisso" else "Editar compromisso") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Dia da semana", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiaSemana.entries.forEach { d ->
                    FilterChip(selected = dia == d, onClick = { dia = d }, label = { Text(d.abreviado) })
                }
            }

            Text("Categoria", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Categoria.entries.forEach { c ->
                    FilterChip(selected = categoria == c, onClick = { categoria = c }, label = { Text(c.rotulo) })
                }
            }

            OutlinedButton(onClick = { mostrarRelogio = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Início: ${formatarHora(inicio)}")
            }

            OutlinedTextField(
                value = duracaoTxt,
                onValueChange = { duracaoTxt = it },
                label = { Text("Duração (minutos)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Status.entries.forEach { s ->
                    FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.rotulo) })
                }
            }

            erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    vm.salvarCompromisso(
                        id = id,
                        dia = dia,
                        titulo = titulo,
                        categoria = categoria,
                        inicioMin = inicio,
                        duracaoMin = duracaoTxt.trim().toIntOrNull(),
                        status = status
                    ) { resultado ->
                        if (resultado == null) onVoltar() else erro = resultado
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Salvar") }
        }
    }

    if (mostrarRelogio) {
        val estado = rememberTimePickerState(
            initialHour = inicio / 60,
            initialMinute = inicio % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { mostrarRelogio = false },
            confirmButton = {
                TextButton(onClick = {
                    inicio = estado.hour * 60 + estado.minute
                    mostrarRelogio = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { mostrarRelogio = false }) { Text("Cancelar") } },
            text = { TimePicker(state = estado) }
        )
    }
}
