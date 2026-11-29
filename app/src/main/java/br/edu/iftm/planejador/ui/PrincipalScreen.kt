package br.edu.iftm.planejador.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import br.edu.iftm.planejador.viewmodel.PlanejadorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrincipalScreen(
    vm: PlanejadorViewModel,
    email: String,
    onSair: () -> Unit,
    onNovo: () -> Unit,
    onEditar: (Long) -> Unit
) {
    var aba by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Planejador Semanal")
                        Text(email, style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = { TextButton(onClick = onSair) { Text("Sair") } }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = aba == 0,
                    onClick = { aba = 0 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Agenda") }
                )
                NavigationBarItem(
                    selected = aba == 1,
                    onClick = { aba = 1 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                    label = { Text("Resumo") }
                )
            }
        },
        floatingActionButton = {
            if (aba == 0) {
                FloatingActionButton(onClick = onNovo) {
                    Icon(Icons.Default.Add, contentDescription = "Novo compromisso")
                }
            }
        }
    ) { padding ->
        if (aba == 0) {
            AgendaContent(vm, onEditar, Modifier.padding(padding))
        } else {
            ResumoContent(vm, Modifier.padding(padding))
        }
    }
}
