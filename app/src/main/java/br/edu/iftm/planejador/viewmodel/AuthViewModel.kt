package br.edu.iftm.planejador.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthUiState(val carregando: Boolean = false, val erro: String? = null)

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _usuario = MutableStateFlow(auth.currentUser)
    val usuario: StateFlow<FirebaseUser?> = _usuario.asStateFlow()

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    private val listener = FirebaseAuth.AuthStateListener { _usuario.value = it.currentUser }

    init {
        auth.addAuthStateListener(listener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(listener)
    }

    fun entrar(email: String, senha: String) {
        validar(email, senha, senha)?.let { _ui.value = AuthUiState(erro = it); return }
        executar { auth.signInWithEmailAndPassword(email.trim(), senha).await() }
    }

    fun cadastrar(email: String, senha: String, confirmacao: String) {
        validar(email, senha, confirmacao, cadastro = true)?.let { _ui.value = AuthUiState(erro = it); return }
        executar { auth.createUserWithEmailAndPassword(email.trim(), senha).await() }
    }

    fun sair() = auth.signOut()

    fun limparErro() {
        _ui.value = _ui.value.copy(erro = null)
    }

    private fun validar(email: String, senha: String, confirmacao: String, cadastro: Boolean = false): String? {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) return "E-mail inválido."
        if (senha.length < 6) return "A senha deve ter ao menos 6 caracteres."
        if (cadastro && senha != confirmacao) return "As senhas não coincidem."
        return null
    }

    private fun executar(bloco: suspend () -> Unit) {
        viewModelScope.launch {
            _ui.value = AuthUiState(carregando = true)
            _ui.value = try {
                bloco()
                AuthUiState()
            } catch (e: Exception) {
                AuthUiState(erro = traduzir(e))
            }
        }
    }

    private fun traduzir(e: Exception): String = when (e) {
        // WeakPassword herda de InvalidCredentials: precisa vir primeiro.
        is FirebaseAuthWeakPasswordException -> "Senha fraca: use ao menos 6 caracteres."
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "E-mail ou senha incorretos."
        is FirebaseAuthUserCollisionException -> "Este e-mail já está cadastrado."
        is FirebaseNetworkException -> "Sem conexão com a internet."
        else -> "Erro inesperado: ${e.localizedMessage}"
    }
}
