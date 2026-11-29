package br.edu.iftm.planejador.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.iftm.planejador.data.AppDatabase
import br.edu.iftm.planejador.data.Categoria
import br.edu.iftm.planejador.data.Compromisso
import br.edu.iftm.planejador.data.DiaSemana
import br.edu.iftm.planejador.data.LimiteDia
import br.edu.iftm.planejador.data.PlanejadorRepository
import br.edu.iftm.planejador.data.Status
import br.edu.iftm.planejador.domain.LIMITE_PADRAO_MIN
import br.edu.iftm.planejador.domain.ResumoSemana
import br.edu.iftm.planejador.domain.Validador
import br.edu.iftm.planejador.domain.calcularResumo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class PlanejadorViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PlanejadorRepository(AppDatabase.obter(app).dao())
    private val usuarioId = MutableStateFlow<String?>(null)

    private val _diaSelecionado = MutableStateFlow(diaDeHoje())
    val diaSelecionado: StateFlow<DiaSemana> = _diaSelecionado

    val compromissos: StateFlow<List<Compromisso>> = usuarioId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repo.compromissos(uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val limites: StateFlow<Map<DiaSemana, Int>> = usuarioId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repo.limites(uid) }
        .map { lista ->
            DiaSemana.entries.associateWith { d ->
                lista.firstOrNull { it.dia == d }?.limiteMin ?: LIMITE_PADRAO_MIN
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, DiaSemana.entries.associateWith { LIMITE_PADRAO_MIN })

    val resumo: StateFlow<ResumoSemana> = combine(compromissos, limites) { c, l -> calcularResumo(c, l) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ResumoSemana(0, 0, null, 0))

    fun definirUsuario(uid: String?) {
        usuarioId.value = uid
    }

    fun selecionarDia(dia: DiaSemana) {
        _diaSelecionado.value = dia
    }

    fun compromissoPorId(id: Long): Compromisso? = compromissos.value.firstOrNull { it.id == id }

    /** Valida e salva. [onResultado] recebe null em caso de sucesso, ou a mensagem de erro. */
    fun salvarCompromisso(
        id: Long,
        dia: DiaSemana,
        titulo: String,
        categoria: Categoria,
        inicioMin: Int?,
        duracaoMin: Int?,
        status: Status,
        onResultado: (String?) -> Unit
    ) {
        val uid = usuarioId.value
        if (uid == null) {
            onResultado("Sessão expirada. Faça login novamente.")
            return
        }
        val erro = Validador.validarCompromisso(titulo, inicioMin, duracaoMin, dia, compromissos.value, ignorarId = id)
        if (erro != null) {
            onResultado(erro)
            return
        }
        viewModelScope.launch {
            val c = Compromisso(
                id = id,
                usuarioId = uid,
                dia = dia,
                titulo = titulo.trim(),
                categoria = categoria,
                inicioMin = inicioMin!!,
                duracaoMin = duracaoMin!!,
                status = status
            )
            if (id == 0L) repo.inserir(c) else repo.atualizar(c)
            onResultado(null)
        }
    }

    fun alternarStatus(c: Compromisso) {
        viewModelScope.launch {
            val novo = if (c.status == Status.REALIZADO) Status.AGENDADO else Status.REALIZADO
            repo.atualizar(c.copy(status = novo))
        }
    }

    fun excluir(c: Compromisso) {
        viewModelScope.launch { repo.excluir(c) }
    }

    fun definirLimite(dia: DiaSemana, minutos: Int) {
        val uid = usuarioId.value ?: return
        viewModelScope.launch { repo.salvarLimite(LimiteDia(uid, dia, minutos)) }
    }

    private fun diaDeHoje(): DiaSemana {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) // domingo = 1
        return DiaSemana.entries[(dow + 5) % 7]
    }
}
