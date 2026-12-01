package com.example.tccmobile.chefinho.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.ChefinhoRepository
import com.example.tccmobile.data.ConversaChefinho
import com.example.tccmobile.data.MensagemChefinho
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val mensagemInicial = MensagemChefinho(
    id = 0L,
    texto = "Olá! Sou o Chefinho 👨‍🍳✨ Seu assistente culinário pessoal!\n\nPosso te ajudar a sugerir receitas com o que tem em casa, adaptar ingredientes ou planejar sua próxima refeição.\n\nO que vamos cozinhar hoje? 😊",
    doUsuario = false
)

data class ChefinhoUiState(
    val mensagens: List<MensagemChefinho> = listOf(mensagemInicial),
    val texto: String = "",
    val digitando: Boolean = false,
    val conversas: List<ConversaChefinho> = emptyList(),
    val conversasAbertas: Boolean = false,
    val conversaComMenu: Long? = null,
    val conversaAtualId: Long? = null,
    val erro: String? = null,
    val erroHistorico: String? = null,
    val carregandoConversas: Boolean = true,
    val agenteOnline: Boolean = false,
    val carregandoStatus: Boolean = false,
    val excluindoConversa: Long? = null
)

class ChefinhoViewModel : ViewModel() {

    private val _estado = MutableStateFlow(ChefinhoUiState())
    val estado: StateFlow<ChefinhoUiState> = _estado.asStateFlow()

    private var envioJob: Job? = null
    private var statusJob: Job? = null

    fun carregar(context: Context) {
        reiniciarChat()
        _estado.update {
            it.copy(
                carregandoConversas = true,
                erroHistorico = null,
                erro = null
            )
        }

        viewModelScope.launch {
            try {
                val conversas = ChefinhoRepository.listarConversas(context)
                _estado.update {
                    it.copy(
                        conversas = conversas,
                        carregandoConversas = false,
                        erroHistorico = null
                    )
                }
            } catch (erro: Exception) {
                val conversasLocais = ChefinhoRepository.listarConversasLocais(context)
                _estado.update {
                    it.copy(
                        conversas = conversasLocais,
                        carregandoConversas = false,
                        erroHistorico = erro.message
                            ?: "Não foi possível carregar as conversas do servidor."
                    )
                }
            }
        }
    }

    fun verificarStatus() {
        statusJob?.cancel()
        statusJob = viewModelScope.launch {
            _estado.update { it.copy(carregandoStatus = true, agenteOnline = false) }
            val online = try {
                ChefinhoRepository.verificarStatus()
            } catch (_: Exception) {
                false
            }
            _estado.update {
                it.copy(
                    agenteOnline = online,
                    carregandoStatus = false
                )
            }
        }
    }

    fun alterarTexto(texto: String) {
        _estado.update { it.copy(texto = texto, erro = null) }
    }

    fun enviarMensagem(pergunta: String, context: Context) {
        val texto = pergunta.trim()
        if (texto.isEmpty() || _estado.value.digitando) return
        if (texto.length > 2000) {
            _estado.update { it.copy(erro = "A mensagem deve ter no máximo 2.000 caracteres.") }
            return
        }

        val mensagemUsuario = MensagemChefinho(System.currentTimeMillis(), texto, true)
        _estado.update {
            it.copy(
                mensagens = it.mensagens + mensagemUsuario,
                texto = "",
                digitando = true,
                erro = null
            )
        }

        envioJob = viewModelScope.launch {
            try {
                var conversaId = _estado.value.conversaAtualId

                if (conversaId == null) {
                    val conversaCriada = ChefinhoRepository.criarConversa(context, texto)
                    conversaId = conversaCriada.id
                    _estado.update {
                        it.copy(
                            conversaAtualId = conversaCriada.id,
                            conversas = listOf(conversaCriada) + it.conversas.filterNot { item ->
                                item.id == conversaCriada.id
                            }
                        )
                    }
                }

                val idConversa = conversaId
                    ?: throw IllegalStateException("Não foi possível identificar a conversa criada.")

                // A mensagem de boas-vindas (id 0) é exclusivamente visual e nunca é persistida.
                val mensagensDaConversa = _estado.value.mensagens.filterNot { it.id == 0L }
                val titulo = mensagensDaConversa.firstOrNull { it.doUsuario }?.texto?.take(100)
                    ?: texto.take(100)

                ChefinhoRepository.salvarConversa(
                    context,
                    ConversaChefinho(
                        id = idConversa,
                        titulo = titulo,
                        mensagens = mensagensDaConversa
                    )
                )

                val resposta = ChefinhoRepository.responder(
                    context = context,
                    conversaId = idConversa,
                    pergunta = texto,
                    mensagensAtuais = mensagensDaConversa
                )

                _estado.update {
                    it.copy(
                        mensagens = it.mensagens + resposta,
                        digitando = false,
                        erro = null
                    )
                }
                atualizarConversaLocal(context)
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (erro: Exception) {
                _estado.update {
                    it.copy(
                        digitando = false,
                        erro = erro.message ?: "Não foi possível enviar a mensagem ao Chefinho."
                    )
                }
            }
        }
    }

    fun abrirConversa(conversaId: Long, context: Context) {
        if (_estado.value.carregandoConversas || _estado.value.digitando) return

        _estado.update {
            it.copy(
                conversaAtualId = conversaId,
                mensagens = listOf(mensagemInicial),
                conversasAbertas = false,
                conversaComMenu = null,
                erro = null
            )
        }

        viewModelScope.launch {
            try {
                val conversa = ChefinhoRepository.buscarConversa(context, conversaId)
                _estado.update {
                    it.copy(
                        conversaAtualId = conversa.id,
                        mensagens = listOf(mensagemInicial) + conversa.mensagens,
                        conversas = listOf(conversa) + it.conversas.filterNot { item -> item.id == conversa.id },
                        erro = null
                    )
                }
            } catch (erro: Exception) {
                val local = ChefinhoRepository.listarConversasLocais(context)
                    .firstOrNull { it.id == conversaId }
                if (local != null) {
                    _estado.update {
                        it.copy(
                            mensagens = listOf(mensagemInicial) + local.mensagens,
                            erro = "Não foi possível atualizar a conversa pelo servidor. Exibindo a cópia local."
                        )
                    }
                } else {
                    _estado.update {
                        it.copy(
                            conversaAtualId = null,
                            mensagens = listOf(mensagemInicial),
                            erro = erro.message ?: "Não foi possível abrir esta conversa."
                        )
                    }
                }
            }
        }
    }

    fun novaConversa() {
        reiniciarChat()
        _estado.update {
            it.copy(
                conversasAbertas = false,
                conversaComMenu = null,
                erro = null
            )
        }
    }

    fun alternarConversas() {
        _estado.update {
            it.copy(
                conversasAbertas = !it.conversasAbertas,
                conversaComMenu = null
            )
        }
    }

    fun alternarMenuConversa(conversaId: Long) {
        _estado.update {
            it.copy(conversaComMenu = if (it.conversaComMenu == conversaId) null else conversaId)
        }
    }

    fun fecharMenuConversa() {
        _estado.update { it.copy(conversaComMenu = null) }
    }

    fun excluirConversa(conversaId: Long, context: Context) {
        if (_estado.value.excluindoConversa != null) return

        viewModelScope.launch {
            _estado.update { it.copy(excluindoConversa = conversaId, erro = null) }
            try {
                // Só remove do aparelho e da lista depois que o DELETE do servidor confirmar.
                ChefinhoRepository.excluirConversaServidor(context, conversaId)
                ChefinhoRepository.excluirConversaLocal(context, conversaId)

                _estado.update { estadoAtual ->
                    val eraConversaAtual = estadoAtual.conversaAtualId == conversaId
                    estadoAtual.copy(
                        conversas = estadoAtual.conversas.filterNot { it.id == conversaId },
                        conversaComMenu = null,
                        conversaAtualId = if (eraConversaAtual) null else estadoAtual.conversaAtualId,
                        mensagens = if (eraConversaAtual) listOf(mensagemInicial) else estadoAtual.mensagens,
                        excluindoConversa = null,
                        erro = null
                    )
                }
            } catch (erro: Exception) {
                _estado.update {
                    it.copy(
                        excluindoConversa = null,
                        erro = erro.message ?: "Não foi possível excluir a conversa no servidor."
                    )
                }
            }
        }
    }

    fun reiniciarChat() {
        envioJob?.cancel()
        envioJob = null
        _estado.update {
            it.copy(
                mensagens = listOf(mensagemInicial),
                texto = "",
                digitando = false,
                conversaAtualId = null,
                conversasAbertas = false,
                conversaComMenu = null,
                erro = null
            )
        }
    }

    private suspend fun atualizarConversaLocal(context: Context) {
        val estadoAtual = _estado.value
        val id = estadoAtual.conversaAtualId ?: return
        val mensagens = estadoAtual.mensagens.filterNot { it.id == 0L }
        val titulo = mensagens.firstOrNull { it.doUsuario }?.texto?.take(100) ?: "Nova conversa"
        val conversa = ConversaChefinho(id = id, titulo = titulo, mensagens = mensagens)
        ChefinhoRepository.salvarConversa(context, conversa)
        _estado.update {
            it.copy(conversas = listOf(conversa) + it.conversas.filterNot { item -> item.id == id })
        }
    }
}
