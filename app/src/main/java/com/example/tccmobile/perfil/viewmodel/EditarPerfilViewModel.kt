
package com.example.tccmobile.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.PerfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditarPerfilUiState(
    val nome: String = "",
    val usuario: String = "",
    val bio: String = "",
    val salvando: Boolean = false,
    val salvo: Boolean = false,
    val erro: String? = null
)

class EditarPerfilViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val _estado = MutableStateFlow(EditarPerfilUiState())
    val estado: StateFlow<EditarPerfilUiState> = _estado.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            try {
                val dados = PerfilRepository.carregarPerfilCompleto(
                    context,
                    null
                )

                val perfil = dados.perfil

                _estado.update {
                    it.copy(
                        nome = perfil.nome,
                        usuario = perfil.usuario,
                        bio = perfil.bio
                    )
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        erro = e.message ?: "Erro ao carregar perfil."
                    )
                }
            }
        }
    }

    fun alterarNome(nome: String) {
        _estado.update {
            it.copy(nome = nome)
        }
    }

    fun alterarUsuario(usuario: String) {
        _estado.update {
            it.copy(usuario = usuario)
        }
    }

    fun alterarBio(bio: String) {
        _estado.update {
            it.copy(bio = bio)
        }
    }

    fun salvar() {
        val dados = _estado.value

        if (dados.nome.isBlank() || dados.usuario.isBlank()) {
            _estado.update {
                it.copy(erro = "Preencha o nome e o nome de usuário.")
            }
            return
        }

        viewModelScope.launch {
            _estado.update {
                it.copy(salvando = true, erro = null)
            }

            try {
                PerfilRepository.salvarPerfil(
                    context,
                    dados.nome,
                    dados.usuario,
                    dados.bio
                )

                _estado.update {
                    it.copy(
                        salvando = false,
                        salvo = true
                    )
                }

            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        salvando = false,
                        erro = e.message ?: "Erro ao atualizar perfil."
                    )
                }
            }
        }
    }
}
