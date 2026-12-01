package com.example.tccmobile.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.SeguidoresRepository
import com.example.tccmobile.data.UsuarioLista
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TipoListaSeguidores { SEGUIDORES, SEGUINDO }

data class ListaSeguidoresUiState(
    val aberta: Boolean = false,
    val tipo: TipoListaSeguidores = TipoListaSeguidores.SEGUIDORES,
    val itens: List<UsuarioLista> = emptyList(),
    val carregando: Boolean = false,
    val erro: String? = null
)

class ListaSeguidoresViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val _estado = MutableStateFlow(ListaSeguidoresUiState())
    val estado: StateFlow<ListaSeguidoresUiState> = _estado.asStateFlow()

    fun abrir(tipo: TipoListaSeguidores) {
        _estado.update { ListaSeguidoresUiState(aberta = true, tipo = tipo, carregando = true) }

        viewModelScope.launch {
            try {
                val itens = when (tipo) {
                    TipoListaSeguidores.SEGUIDORES -> SeguidoresRepository.listarSeguidores(context)
                    TipoListaSeguidores.SEGUINDO -> SeguidoresRepository.listarSeguindo(context)
                }
                _estado.update { it.copy(itens = itens, carregando = false) }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = e.message ?: "Não foi possível carregar a lista.")
                }
            }
        }
    }

    fun fechar() {
        _estado.update { it.copy(aberta = false) }
    }
}
