package com.example.tccmobile.criar_receita

data class DadosReceitaEtapa1(
    val titulo: String,
    val descricao: String,
    val categoria: String,
    val dificuldade: String,
    val custo: String,
    val tempo: String,
    val porcoes: String,
    val foto: String,
    val video: String = ""
)

data class IngredienteReceitaForm(
    val nome: String,
    val unidade: String,
    val quantidade: String
)

data class DadosReceitaEtapa3(
    val etapas: List<String>,
    val tags: List<String>,
    val comunidade: String
)

data class RascunhoReceita(
    val etapa1: DadosReceitaEtapa1? = null,
    val ingredientes: List<IngredienteReceitaForm> = emptyList(),
    val etapa3: DadosReceitaEtapa3? = null
)
