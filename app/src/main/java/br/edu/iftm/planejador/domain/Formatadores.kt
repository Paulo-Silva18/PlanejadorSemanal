package br.edu.iftm.planejador.domain

import java.util.Locale

fun formatarHora(minutos: Int): String =
    String.format(Locale.ROOT, "%02d:%02d", minutos / 60, minutos % 60)

fun formatarDuracao(minutos: Int): String {
    val h = minutos / 60
    val m = minutos % 60
    return when {
        h == 0 -> "${m}min"
        m == 0 -> "${h}h"
        else -> "${h}h${m.toString().padStart(2, '0')}"
    }
}
