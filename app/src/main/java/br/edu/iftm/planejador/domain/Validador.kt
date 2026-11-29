package br.edu.iftm.planejador.domain

import br.edu.iftm.planejador.data.Compromisso
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.data.fimMin

object Validador {
    const val MINUTOS_NO_DIA = 24 * 60

    /** Retorna a mensagem de erro, ou null se o compromisso é válido. */
    fun validarCompromisso(
        titulo: String,
        inicioMin: Int?,
        duracaoMin: Int?,
        dia: DiaSemana,
        existentes: List<Compromisso>,
        ignorarId: Long = 0
    ): String? {
        if (titulo.isBlank()) return "Informe um título."
        if (inicioMin == null || inicioMin !in 0 until MINUTOS_NO_DIA) return "Horário de início inválido."
        if (duracaoMin == null) return "Informe a duração em minutos (apenas números)."
        if (duracaoMin < 0) return "A duração não pode ser negativa."
        if (duracaoMin == 0) return "A duração deve ser maior que zero."
        val fim = inicioMin + duracaoMin
        if (fim > MINUTOS_NO_DIA) return "O compromisso não pode passar das 24:00."

        val conflito = existentes.firstOrNull {
            it.dia == dia && it.id != ignorarId && inicioMin < it.fimMin && it.inicioMin < fim
        }
        if (conflito != null) {
            return "Choque de horário com \"${conflito.titulo}\" " +
                "(${formatarHora(conflito.inicioMin)}–${formatarHora(conflito.fimMin)})."
        }
        return null
    }
}
