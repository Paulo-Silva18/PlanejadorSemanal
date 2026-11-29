package br.edu.iftm.planejador.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.iftm.planejador.viewmodel.AuthViewModel
import br.edu.iftm.planejador.viewmodel.PlanejadorViewModel

@Composable
fun AppRoot(
    authVm: AuthViewModel = viewModel(),
    planVm: PlanejadorViewModel = viewModel()
) {
    val usuario by authVm.usuario.collectAsStateWithLifecycle()
    val uid = usuario?.uid
    LaunchedEffect(uid) { planVm.definirUsuario(uid) }

    val u = usuario
    if (u == null) {
        AuthScreen(authVm)
    } else {
        AppNavegacao(planVm, email = u.email ?: "", onSair = authVm::sair)
    }
}

@Composable
private fun AppNavegacao(vm: PlanejadorViewModel, email: String, onSair: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "principal") {
        composable("principal") {
            PrincipalScreen(
                vm = vm,
                email = email,
                onSair = onSair,
                onNovo = { nav.navigate("form/0") },
                onEditar = { id -> nav.navigate("form/$id") }
            )
        }
        composable(
            route = "form/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            FormScreen(
                vm = vm,
                id = entrada.arguments?.getLong("id") ?: 0L,
                onVoltar = { nav.popBackStack() }
            )
        }
    }
}
