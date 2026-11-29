package br.edu.iftm.planejador.data

import kotlinx.coroutines.flow.Flow

class PlanejadorRepository(private val dao: PlanejadorDao) {
    fun compromissos(uid: String): Flow<List<Compromisso>> = dao.observarCompromissos(uid)
    fun limites(uid: String): Flow<List<LimiteDia>> = dao.observarLimites(uid)

    suspend fun inserir(c: Compromisso) = dao.inserir(c)
    suspend fun atualizar(c: Compromisso) = dao.atualizar(c)
    suspend fun excluir(c: Compromisso) = dao.excluir(c)
    suspend fun salvarLimite(l: LimiteDia) = dao.salvarLimite(l)
}
