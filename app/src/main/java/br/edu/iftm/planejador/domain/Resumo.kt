package br.edu.iftm.planejador.domain

import br.edu.iftm.planejador.data.Compromisso
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.data.Status

const val LIMITE_PADRAO_MIN = 8 * 60

data class ResumoSemana(
    val totalMin: Int,
    val percRealizados: Int,
    val diaMaisCarregado: DiaSemana?,
    val ocupacaoPct: Int
)

/** Dia mais sobrecarregado = maior razão (minutos alocados / limite do dia). */
fun calcularResumo(compromissos: List<Compromisso>, limites: Map<DiaSemana, Int>): ResumoSemana {
    val total = compromissos.sumOf { it.duracaoMin }
    val perc = if (compromissos.isEmpty()) 0
    else compromissos.count { it.status == Status.REALIZADO } * 100 / compromissos.size

    var melhorDia: DiaSemana? = null
    var melhorProp = -1f
    var melhorPct = 0
    for (d in DiaSemana.entries) {
        val usado = compromissos.filter { it.dia == d }.sumOf { it.duracaoMin }
        if (usado == 0) continue
        val limite = (limites[d] ?: LIMITE_PADRAO_MIN).coerceAtLeast(1)
        val prop = usado.toFloat() / limite
        if (prop > melhorProp) {
            melhorProp = prop
            melhorDia = d
            melhorPct = usado * 100 / limite
        }
    }
    return ResumoSemana(total, perc, melhorDia, melhorPct)
}
