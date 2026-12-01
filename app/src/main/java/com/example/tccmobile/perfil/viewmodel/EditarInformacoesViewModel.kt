package com.example.tccmobile.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.PerfilRepository
import com.example.tccmobile.data.dataNascimentoParaApi
import com.example.tccmobile.data.dataNascimentoParaExibicao
import com.example.tccmobile.data.mascararDataNascimento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditarInformacoesUiState(
    val email: String = "",
    val dataNascimento: String = "",
    val dataOriginal: String = "",
    val editandoData: Boolean = false,
    val salvando: Boolean = false,
    val erro: String? = null
)

class EditarInformacoesViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val _estado = MutableStateFlow(EditarInformacoesUiState())
    val estado: StateFlow<EditarInformacoesUiState> = _estado.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            try {
                val perfil = PerfilRepository.carregarPerfilCompleto(context, null).perfil
                val dataExibicao = dataNascimentoParaExibicao(perfil.dataNascimento)
                _estado.update {
                    it.copy(
                        email = perfil.email,
                        dataNascimento = dataExibicao,
                        dataOriginal = dataExibicao,
                        erro = null
                    )
                }
            } catch (e: Exception) {
                _estado.update { it.copy(erro = e.message ?: "Não foi possível carregar as informações.") }
            }
        }
    }

    fun iniciarEdicaoData() {
        _estado.update { it.copy(editandoData = true, erro = null) }
    }

    fun alterarData(texto: String) {
        _estado.update { it.copy(dataNascimento = mascararDataNascimento(texto)) }
    }

    fun cancelarEdicaoData() {
        _estado.update { it.copy(editandoData = false, dataNascimento = it.dataOriginal, erro = null) }
    }

    fun salvarData() {
        val dataApi = dataNascimentoParaApi(_estado.value.dataNascimento)
        if (dataApi == null) {
            _estado.update { it.copy(erro = "Informe uma data de nascimento válida no formato dd/mm/aaaa.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(salvando = true, erro = null) }
            try {
                PerfilRepository.salvarDataNascimento(context, dataApi)
                _estado.update {
                    it.copy(salvando = false, editandoData = false, dataOriginal = it.dataNascimento)
                }
            } catch (e: Exception) {
                _estado.update { it.copy(salvando = false, erro = e.message ?: "Não foi possível salvar a data.") }
            }
        }
    }

    fun limparErro() {
        _estado.update { it.copy(erro = null) }
    }
}
