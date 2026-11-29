package br.edu.iftm.planejador.domain

import br.edu.iftm.planejador.data.Categoria
import br.edu.iftm.planejador.data.Compromisso
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.data.Status
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorTest {
    private val existente = Compromisso(
        id = 1, usuarioId = "u", dia = DiaSemana.SEGUNDA, titulo = "Aula",
        categoria = Categoria.ACADEMICO, inicioMin = 8 * 60, duracaoMin = 60
    )

    private fun validar(inicio: Int?, duracao: Int?, dia: DiaSemana = DiaSemana.SEGUNDA, ignorar: Long = 0) =
        Validador.validarCompromisso("Estudar", inicio, duracao, dia, listOf(existente), ignorar)

    @Test fun duracaoNegativaEhRejeitada() = assertNotNull(validar(10 * 60, -30))
    @Test fun duracaoNulaEhRejeitada() = assertNotNull(validar(10 * 60, 0))
    @Test fun duracaoNaoNumericaEhRejeitada() = assertNotNull(validar(10 * 60, null))
    @Test fun choqueDeHorarioEhRejeitado() = assertNotNull(validar(8 * 60 + 30, 60))
    @Test fun horariosAdjacentesSaoPermitidos() = assertNull(validar(9 * 60, 60))
    @Test fun mesmoHorarioEmOutroDiaEhPermitido() = assertNull(validar(8 * 60, 60, DiaSemana.TERCA))
    @Test fun editarOProprioCompromissoNaoConflita() = assertNull(validar(8 * 60, 90, ignorar = 1))
    @Test fun passarDaMeiaNoiteEhRejeitado() = assertNotNull(validar(23 * 60, 120))

    @Test fun resumoCalculaDiaMaisSobrecarregado() {
        val c2 = existente.copy(id = 2, dia = DiaSemana.QUARTA, duracaoMin = 120, status = Status.REALIZADO)
        val limites = DiaSemana.entries.associateWith { 240 }
        val r = calcularResumo(listOf(existente, c2), limites)
        assertEquals(180, r.totalMin)
        assertEquals(50, r.percRealizados)
        assertEquals(DiaSemana.QUARTA, r.diaMaisCarregado)
        assertEquals(50, r.ocupacaoPct)
    }
}
