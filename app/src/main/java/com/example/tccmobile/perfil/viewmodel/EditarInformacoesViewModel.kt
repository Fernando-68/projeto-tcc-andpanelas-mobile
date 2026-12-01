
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

data class EditarInformacoesUiState(
    val email: String = "",
    val dataNascimento: String = "",
    val editandoData: Boolean = false,
    val salvando: Boolean = false,
    val erro: String? = null
)

class EditarInformacoesViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val _estado = MutableStateFlow(EditarInformacoesUiState())
    val estado: StateFlow<EditarInformacoesUiState> = _estado.asStateFlow()

    init {
        carregarInformacoes()
    }

    private fun carregarInformacoes() {
        viewModelScope.launch {
            try {
                val dados = PerfilRepository.carregarPerfilCompleto(
                    context,
                    null
                )

                _estado.update {
                    it.copy(
                        email = dados.perfil.email,
                        dataNascimento = dados.perfil.dataNascimento
                    )
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        erro = e.message ?: "Não foi possível carregar as informações."
                    )
                }
            }
        }
    }

    fun iniciarEdicaoData() {
        _estado.update {
            it.copy(editandoData = true, erro = null)
        }
    }

    fun alterarData(dataNascimento: String) {
        _estado.update {
            it.copy(dataNascimento = dataNascimento)
        }
    }

    fun salvarData() {
        val dataNascimento = _estado.value.dataNascimento.trim()

        viewModelScope.launch {
            _estado.update {
                it.copy(salvando = true, erro = null)
            }

            try {
                PerfilRepository.salvarDataNascimento(
                    context,
                    dataNascimento
                )

                _estado.update {
                    it.copy(
                        salvando = false,
                        editandoData = false
                    )
                }

            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        salvando = false,
                        erro = e.message ?: "Não foi possível salvar a data."
                    )
                }
            }
        }
    }
}
