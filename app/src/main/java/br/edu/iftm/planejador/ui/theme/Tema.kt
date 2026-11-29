package br.edu.iftm.planejador.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF3F51B5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF00105C),
    secondary = Color(0xFF5A5D72),
    surface = Color(0xFFFBF8FF),
    background = Color(0xFFFBF8FF),
    error = Color(0xFFBA1A1A)
)

/** Cores semânticas da barra de ocupação do dia. */
object CoresOcupacao {
    val Verde = Color(0xFF2E7D32)
    val Amarelo = Color(0xFFF9A825)
    val Vermelho = Color(0xFFC62828)
}

@Composable
fun PlanejadorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaClaro, content = content)
}
