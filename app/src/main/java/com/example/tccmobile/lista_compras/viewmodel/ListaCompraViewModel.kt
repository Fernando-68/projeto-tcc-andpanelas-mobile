package com.example.tccmobile.lista_compras.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.ConteudoRepository
import kotlinx.coroutines.launch

data class ItemCompra(
    val id: Long,
    val idReceita: Long,
    val nome: String,
    val quantidade: String,
    val categoria: String,
    val comprado: Boolean = false
)

data class ReceitaCompra(
    val id: Long,
    val titulo: String,
    val foto: String? = null
)

data class ListaComprasUiState(
    val receitas: List<ReceitaCompra> = emptyList(),
    val receitaSelecionadaId: Long = 0,
    val filtro: String = "Todos",
    val nomeNovoItem: String = "",
    val unidadeNovoItem: String = "",
    val quantidadeNovoItem: String = "",
    val itens: List<ItemCompra> = emptyList(),
    val carregando: Boolean = true,
    val erro: String? = null
)

class ListaComprasViewModel : ViewModel() {

    var uiState by mutableStateOf(ListaComprasUiState())
        private set

    private var proximoIdLocal = -1L

    fun carregar(context: Context) {
        if (!uiState.carregando && uiState.receitas.isNotEmpty()) return
        viewModelScope.launch {
            uiState = uiState.copy(carregando = true, erro = null)
            runCatching {
                val receitas = ConteudoRepository.listarReceitasLista(context)
                val itens = receitas.flatMap { receita ->
                    ConteudoRepository.listarItensLista(context, receita.id).map { item ->
                        ItemCompra(
                            id = item.id,
                            idReceita = item.receitaId,
                            nome = item.nome,
                            quantidade = listOf(item.quantidade, item.unidade).filter(String::isNotBlank).joinToString(" "),
                            categoria = item.categoria.ifBlank { "Mercearia" },
                            comprado = item.comprado
                        )
                    }
                }
                receitas to itens
            }.onSuccess { (receitas, itens) ->
                uiState = uiState.copy(
                    receitas = receitas.map { ReceitaCompra(it.id, it.titulo, it.foto) },
                    receitaSelecionadaId = receitas.firstOrNull()?.id ?: 0L,
                    itens = itens,
                    carregando = false,
                    erro = null
                )
            }.onFailure {
                uiState = uiState.copy(carregando = false, erro = it.message ?: "Não foi possível carregar a lista.")
            }
        }
    }

    fun selecionarReceita(idReceita: Long) {
        uiState = uiState.copy(receitaSelecionadaId = idReceita)
    }

    fun selecionarFiltro(filtro: String) {
        uiState = uiState.copy(filtro = filtro)
    }

    fun atualizarNome(nome: String) {
        uiState = uiState.copy(nomeNovoItem = nome.take(35))
    }

    fun atualizarUnidade(unidade: String) {
        uiState = uiState.copy(unidadeNovoItem = unidade)
    }

    fun atualizarQuantidade(quantidade: String) {
        val valor = quantidade.filter(Char::isDigit).take(4)
        if (valor.isBlank() || valor.toIntOrNull()?.let { it in 1..1000 } == true) {
            uiState = uiState.copy(quantidadeNovoItem = valor)
        }
    }

    fun alternarItem(id: Long, context: Context) {
        val item = uiState.itens.firstOrNull { it.id == id } ?: return
        if (id < 0L) {
            uiState = uiState.copy(itens = uiState.itens.map { if (it.id == id) it.copy(comprado = !it.comprado) else it })
            return
        }
        viewModelScope.launch {
            runCatching { ConteudoRepository.atualizarItemLista(context, id, !item.comprado) }
                .onSuccess {
                    uiState = uiState.copy(itens = uiState.itens.map { atual -> if (atual.id == id) atual.copy(comprado = !item.comprado) else atual })
                }
                .onFailure { uiState = uiState.copy(erro = it.message ?: "Não foi possível atualizar o item.") }
        }
    }

    fun removerItem(id: Long, context: Context) {
        if (id < 0L) {
            uiState = uiState.copy(itens = uiState.itens.filterNot { it.id == id })
            return
        }
        viewModelScope.launch {
            runCatching { ConteudoRepository.removerItemLista(context, id) }
                .onSuccess { uiState = uiState.copy(itens = uiState.itens.filterNot { it.id == id }) }
                .onFailure { uiState = uiState.copy(erro = it.message ?: "Não foi possível remover o item.") }
        }
    }

    fun adicionarItem() {
        val nome = uiState.nomeNovoItem.trim()
        val quantidadeNumerica = uiState.quantidadeNovoItem.toIntOrNull()
        if (nome.isBlank() || uiState.unidadeNovoItem.isBlank() || (quantidadeNumerica == null || quantidadeNumerica !in 1..1000) || uiState.receitas.none { it.id == uiState.receitaSelecionadaId }) return
        val quantidade = "${quantidadeNumerica} ${uiState.unidadeNovoItem}"
        val novoItem = ItemCompra(
            id = proximoIdLocal--,
            idReceita = uiState.receitaSelecionadaId,
            nome = nome,
            quantidade = quantidade,
            categoria = "Mercearia"
        )
        uiState = uiState.copy(
            itens = uiState.itens + novoItem,
            nomeNovoItem = "",
            unidadeNovoItem = "",
            quantidadeNovoItem = ""
        )
    }

    fun limparLista(context: Context) {
        viewModelScope.launch {
            runCatching { ConteudoRepository.limparLista(context) }
                .onSuccess {
                    uiState = uiState.copy(itens = emptyList(), receitas = emptyList(), receitaSelecionadaId = 0L, erro = null)
                }
                .onFailure { uiState = uiState.copy(erro = it.message ?: "Não foi possível limpar a lista.") }
        }
    }
}
