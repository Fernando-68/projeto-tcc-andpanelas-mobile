package com.example.tccmobile.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.ComunidadeResumo
import com.example.tccmobile.data.PerfilDados
import com.example.tccmobile.data.PerfilRepository
import com.example.tccmobile.data.formatarContadorPerfil
import com.example.tccmobile.data.PerfilUsuario
import com.example.tccmobile.data.ReceitaResumo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AbaPerfil { RECEITAS, SALVOS, COMUNIDADES }

val MOTIVOS_DENUNCIA = listOf(
    "Conteúdo impróprio ou ofensivo",
    "Spam ou propaganda indesejada",
    "Não tem relação com culinária",
    "Violação de direitos autorais",
    "Outro motivo"
)

data class DenunciaPerfilState(
    val aberta: Boolean = false,
    val motivo: String = MOTIVOS_DENUNCIA.first(),
    val detalhes: String = "",
    val enviada: Boolean = false
)

data class PerfilUiState(
    val perfil: PerfilUsuario? = null,
    val ehMeuPerfil: Boolean = true,
    val abaSelecionada: AbaPerfil = AbaPerfil.RECEITAS,
    val receitas: List<ReceitaResumo> = emptyList(),
    val salvos: List<ReceitaResumo> = emptyList(),
    val comunidades: List<ComunidadeResumo> = emptyList(),
    val denuncia: DenunciaPerfilState = DenunciaPerfilState(),
    val carregando: Boolean = true,
    val erro: String? = null,
    val processandoSeguir: Boolean = false,
    val enviandoDenuncia: Boolean = false
)

class PerfilViewModel : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    fun carregar(usuarioId: Long?, context: Context) {
        viewModelScope.launch {
            _estado.update {
                it.copy(
                    ehMeuPerfil = usuarioId == null,
                    carregando = true,
                    erro = null,
                    perfil = null,
                    receitas = emptyList(),
                    salvos = emptyList(),
                    comunidades = emptyList(),
                    abaSelecionada = AbaPerfil.RECEITAS
                )
            }

            try {
                val dados: PerfilDados = PerfilRepository.carregarPerfilCompleto(context, usuarioId)
                _estado.update {
                    it.copy(
                        perfil = dados.perfil,
                        receitas = dados.receitas,
                        salvos = dados.salvos,
                        comunidades = dados.comunidades,
                        carregando = false,
                        erro = null
                    )
                }
            } catch (erro: Exception) {
                _estado.update {
                    it.copy(
                        carregando = false,
                        erro = erro.message ?: "Não foi possível carregar este perfil."
                    )
                }
            }
        }
    }

    fun selecionarAba(aba: AbaPerfil) {
        _estado.update { it.copy(abaSelecionada = aba) }
    }

    fun alternarSeguir(context: Context) {
        val estadoAtual = _estado.value
        val perfil = estadoAtual.perfil ?: return
        if (estadoAtual.processandoSeguir || estadoAtual.ehMeuPerfil) return

        viewModelScope.launch {
            _estado.update { it.copy(processandoSeguir = true, erro = null) }
            try {
                val novoEstado = PerfilRepository.alternarSeguir(
                    context = context,
                    usuarioId = perfil.id,
                    seguindo = perfil.seguindoAgora
                )
                _estado.update { atual ->
                    val perfilAtualizado = atual.perfil ?: return@update atual
                    val totalSeguidores = (perfilAtualizado.totalSeguidores + if (novoEstado) 1L else -1L).coerceAtLeast(0L)
                    atual.copy(
                        perfil = perfilAtualizado.copy(
                            seguindoAgora = novoEstado,
                            totalSeguidores = totalSeguidores,
                            seguidores = formatarContadorPerfil(totalSeguidores)
                        ),
                        processandoSeguir = false
                    )
                }
            } catch (erro: Exception) {
                _estado.update {
                    it.copy(
                        processandoSeguir = false,
                        erro = erro.message ?: "Não foi possível atualizar o status de seguidor."
                    )
                }
            }
        }
    }

    fun abrirDenuncia() {
        _estado.update { it.copy(denuncia = it.denuncia.copy(aberta = true), erro = null) }
    }

    fun fecharDenuncia() {
        _estado.update { it.copy(denuncia = DenunciaPerfilState()) }
    }

    fun selecionarMotivo(motivo: String) {
        _estado.update { it.copy(denuncia = it.denuncia.copy(motivo = motivo)) }
    }

    fun alterarDetalhes(detalhes: String) {
        _estado.update { it.copy(denuncia = it.denuncia.copy(detalhes = detalhes)) }
    }

    fun enviarDenuncia(context: Context) {
        val estadoAtual = _estado.value
        val perfil = estadoAtual.perfil ?: return
        if (estadoAtual.enviandoDenuncia) return

        viewModelScope.launch {
            _estado.update { it.copy(enviandoDenuncia = true, erro = null) }
            try {
                PerfilRepository.enviarDenuncia(
                    context = context,
                    usuarioId = perfil.id,
                    motivo = estadoAtual.denuncia.motivo,
                    detalhes = estadoAtual.denuncia.detalhes
                )
                _estado.update {
                    it.copy(
                        enviandoDenuncia = false,
                        denuncia = DenunciaPerfilState(enviada = true)
                    )
                }
            } catch (erro: Exception) {
                _estado.update {
                    it.copy(
                        enviandoDenuncia = false,
                        erro = erro.message ?: "Não foi possível enviar a denúncia."
                    )
                }
            }
        }
    }
}
