package com.example.tccmobile.lista_compras.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class ItemCompra(
    val id: Int,
    val idReceita: Int,
    val nome: String,
    val quantidade: String,
    val categoria: String,
    val comprado: Boolean = false
)
data class ReceitaCompra(
    val id: Int,
    val titulo: String,
    val foto: String? = null
)

data class ListaComprasUiState(

    val receitas: List<ReceitaCompra> = listOf(
        ReceitaCompra(1, "Frango ao Limão"),
        ReceitaCompra(2, "Bolo de Cenoura"),
        ReceitaCompra(3, "Risoto de Cogumelos")
    ),

    val receitaSelecionadaId: Int = 1,

    val filtro: String = "Todos",

    val nomeNovoItem: String = "",
    val unidadeNovoItem: String = "",
    val quantidadeNovoItem: String = "",

    val itens: List<ItemCompra> = listOf(

        // Receita 1 - Frango ao Limão
        ItemCompra(1, 1, "Filé de frango", "800g", "Carnes"),
        ItemCompra(2, 1, "Limão", "3 un", "Frutas & Verduras"),
        ItemCompra(4, 1, "Alho", "1 un", "Frutas & Verduras", true),
        ItemCompra(5, 1, "Tomilho", "2 ramos", "Temperos & Ervas"),

        // Receita 2 - Bolo de Cenoura
        ItemCompra(3, 2, "Cenoura", "3 méd", "Frutas & Verduras", true),
        ItemCompra(7, 2, "Manteiga", "200g", "Laticínios"),
        ItemCompra(8, 2, "Leite condensado", "1 lata", "Mercearia", true),

        // Receita 3 - Risoto de Cogumelos
        ItemCompra(6, 3, "Azeite", "1 garrafa", "Temperos & Ervas", true)
    )
)

class ListaComprasViewModel : ViewModel() {

    var uiState by mutableStateOf(ListaComprasUiState())
        private set

    private var proximoId = 9

    fun selecionarReceita(idReceita: Int) {
        uiState = uiState.copy(
            receitaSelecionadaId = idReceita
        )
    }

    fun selecionarFiltro(filtro: String) {
        uiState = uiState.copy(
            filtro = filtro
        )
    }

    fun atualizarNome(nome: String) {
        uiState = uiState.copy(
            nomeNovoItem = nome
        )
    }

    fun atualizarUnidade(unidade: String) {
        uiState = uiState.copy(
            unidadeNovoItem = unidade
        )
    }

    fun atualizarQuantidade(quantidade: String) {
        uiState = uiState.copy(
            quantidadeNovoItem = quantidade
        )
    }

    fun alternarItem(id: Int) {
        uiState = uiState.copy(
            itens = uiState.itens.map { item ->
                if (item.id == id) {
                    item.copy(comprado = !item.comprado)
                } else {
                    item
                }
            }
        )
    }

    fun removerItem(id: Int) {
        uiState = uiState.copy(
            itens = uiState.itens.filter { it.id != id }
        )
    }

    fun adicionarItem() {

        val nome = uiState.nomeNovoItem.trim()

        if (nome.isBlank()) return

        // Verifica se existe uma receita selecionada
        if (uiState.receitas.none {
                it.id == uiState.receitaSelecionadaId
            }) return

        val quantidade = listOf(
            uiState.quantidadeNovoItem.trim(),
            uiState.unidadeNovoItem.trim()
        ).filter { it.isNotBlank() }
            .joinToString(" ")

        val novoItem = ItemCompra(
            id = proximoId,
            idReceita = uiState.receitaSelecionadaId,
            nome = nome,
            quantidade = quantidade,
            categoria = "Mercearia"
        )

        proximoId++

        uiState = uiState.copy(
            itens = uiState.itens + novoItem,
            nomeNovoItem = "",
            unidadeNovoItem = "",
            quantidadeNovoItem = ""
        )
    }

    fun limparLista() {
        uiState = uiState.copy(
            itens = emptyList(),
            receitas = emptyList(),
            receitaSelecionadaId = 0
        )
    }
}