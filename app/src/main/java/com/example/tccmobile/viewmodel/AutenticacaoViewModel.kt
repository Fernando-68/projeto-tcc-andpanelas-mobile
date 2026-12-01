package com.example.tccmobile.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.ApiException
import com.example.tccmobile.data.AutenticacaoRepository
import com.example.tccmobile.data.SessaoDataStore
import com.example.tccmobile.data.dataNascimentoParaApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ModoVerificacao { CADASTRO, ALTERAR_EMAIL }

data class ErroAutenticacao(
    val mensagem: String,
    val geradoEm: Long = System.nanoTime()
)

data class AutenticacaoUiState(
    val carregando: Boolean = false,
    val erro: ErroAutenticacao? = null
)

private data class CadastroPendente(
    val id: Long,
    val nome: String,
    val username: String,
    val email: String
)

class AutenticacaoViewModel(application: Application) : AndroidViewModel(application) {

    private val sessao = SessaoDataStore(application.applicationContext)
    private var cadastroPendente: CadastroPendente? = null
    private var alteracaoEmailPendente: Pair<String, String>? = null

    private val _estado = MutableStateFlow(AutenticacaoUiState())
    val estado: StateFlow<AutenticacaoUiState> = _estado.asStateFlow()

    fun limparErro() {
        _estado.update { it.copy(erro = null) }
    }

    fun registrar(
        nome: String,
        usuario: String,
        email: String,
        senha: String,
        dataNascimento: String,
        fotoUrl: String,
        onSucesso: () -> Unit
    ) {
        val nomeLimpo = nome.trim()
        val usuarioLimpo = usuario.trim().removePrefix("@")
        val emailLimpo = email.trim()
        val dataApi = dataNascimentoParaApi(dataNascimento)
            ?: return falhar("Informe uma data de nascimento válida.")
        if (senha.length > 15) return falhar("A senha deve ter no máximo 15 caracteres.")

        executar("Não foi possível criar a conta.", {
            AutenticacaoRepository.registrar(nomeLimpo, usuarioLimpo, emailLimpo, senha, dataApi, fotoUrl)
        }) { id ->
            cadastroPendente = CadastroPendente(id, nomeLimpo, usuarioLimpo, emailLimpo)
            onSucesso()
        }
    }

    fun verificarCodigo(modo: ModoVerificacao, codigo: String, onSucesso: () -> Unit) {
        when (modo) {
            ModoVerificacao.CADASTRO -> verificarCadastro(codigo, onSucesso)
            ModoVerificacao.ALTERAR_EMAIL -> confirmarAlteracaoEmail(codigo, onSucesso)
        }
    }

    fun reenviarCodigo(modo: ModoVerificacao, onSucesso: () -> Unit = {}) {
        when (modo) {
            ModoVerificacao.CADASTRO -> {
                val pendente = cadastroPendente
                    ?: return falhar("Sua sessão de cadastro expirou. Crie a conta novamente.")
                executar("Não foi possível reenviar o código.", {
                    AutenticacaoRepository.reenviarCodigo(pendente.id)
                }) { onSucesso() }
            }
            ModoVerificacao.ALTERAR_EMAIL -> {
                val (novoEmail, senhaAtual) = alteracaoEmailPendente
                    ?: return falhar("Solicite novamente a troca de e-mail.")
                executar("Não foi possível reenviar o código.", {
                    AutenticacaoRepository.solicitarAlteracaoEmail(sessao.obterToken(), senhaAtual, novoEmail)
                }) { onSucesso() }
            }
        }
    }

    fun solicitarCodigoRecuperacao(email: String, onSucesso: () -> Unit) {
        val emailLimpo = email.trim()
        executar("Não foi possível enviar o código.", {
            AutenticacaoRepository.solicitarRecuperacaoSenha(emailLimpo)
        }) { onSucesso() }
    }

    fun verificarCodigoRecuperacao(email: String, codigo: String, onSucesso: () -> Unit) {
        executar("Código inválido ou expirado.", {
            AutenticacaoRepository.verificarCodigoRecuperacao(email.trim(), codigo)
        }) { onSucesso() }
    }

    fun redefinirSenha(email: String, codigo: String, novaSenha: String, onSucesso: () -> Unit) {
        executar("Não foi possível redefinir a senha.", {
            AutenticacaoRepository.redefinirSenha(email.trim(), codigo, novaSenha)
        }) { onSucesso() }
    }

    fun solicitarAlteracaoEmail(senhaAtual: String, novoEmail: String, onSucesso: () -> Unit) {
        val emailLimpo = novoEmail.trim()
        executar("Não foi possível solicitar a troca de e-mail.", {
            AutenticacaoRepository.solicitarAlteracaoEmail(sessao.obterToken(), senhaAtual, emailLimpo)
        }) {
            alteracaoEmailPendente = emailLimpo to senhaAtual
            onSucesso()
        }
    }

    private fun verificarCadastro(codigo: String, onSucesso: () -> Unit) {
        val pendente = cadastroPendente
            ?: return falhar("Sua sessão de cadastro expirou. Crie a conta novamente.")
        executar("Não foi possível verificar o código.", {
            val token = AutenticacaoRepository.verificarEmail(pendente.id, codigo)
            sessao.salvarSessao(token, pendente.id, pendente.nome, pendente.username, pendente.email)
        }) {
            cadastroPendente = null
            onSucesso()
        }
    }

    private fun confirmarAlteracaoEmail(codigo: String, onSucesso: () -> Unit) {
        executar("Não foi possível confirmar o novo e-mail.", {
            val token = sessao.obterToken()
            val novoEmail = AutenticacaoRepository.confirmarAlteracaoEmail(token, codigo)
                .ifBlank { alteracaoEmailPendente?.first.orEmpty() }
            val usuario = sessao.obterUsuario()
            sessao.salvarSessao(token, usuario.id, usuario.nome, usuario.username, novoEmail)
            alteracaoEmailPendente = null
        }) { onSucesso() }
    }

    private fun falhar(mensagem: String) {
        _estado.update { it.copy(carregando = false, erro = ErroAutenticacao(mensagem)) }
    }

    private fun <T> executar(erroPadrao: String, acao: suspend () -> T, onSucesso: (T) -> Unit) {
        viewModelScope.launch {
            _estado.update { it.copy(carregando = true, erro = null) }
            try {
                val resultado = acao()
                _estado.update { it.copy(carregando = false) }
                onSucesso(resultado)
            } catch (erro: Exception) {
                _estado.update { it.copy(carregando = false, erro = ErroAutenticacao(mensagemDe(erro, erroPadrao))) }
            }
        }
    }

    private fun mensagemDe(erro: Exception, padrao: String): String =
        (erro as? ApiException)?.campo?.takeIf { it.isNotBlank() }
            ?: erro.message?.takeIf { it.isNotBlank() }
            ?: padrao
}
