
package com.example.tccmobile.geladeira

import com.example.tccmobile.R

data class ReceitaGeladeira(
    val id: Long,
    val nome: String,
    val imagem: Int,
    val tempo: String,
    val porcoes: String,
    val dificuldade: String,
    val refeicao: String,
    val ingredientes: List<String>,
    val compatibilidade: Int = 0
)

// Retorna todas as receitas cadastradas na Geladeira.
fun obterTodasReceitasGeladeira(): List<ReceitaGeladeira> {
    return listOf(

        // CAFÉ DA MANHÃ
        ReceitaGeladeira(
            id = 1L,
            nome = "Pão de Queijo Mineiro",
            imagem = R.drawable.pao_queijo,
            tempo = "25 min",
            porcoes = "12 unidades",
            dificuldade = "Fácil",
            refeicao = "Café",
            ingredientes = listOf(
                "queijo",
                "leite",
                "ovo",
                "manteiga"
            )
        ),

        // ALMOÇO
        ReceitaGeladeira(
            id = 2L,
            nome = "Frango ao Limão Siciliano",
            imagem = R.drawable.frangolimao_siciliano,
            tempo = "40 min",
            porcoes = "4 porções",
            dificuldade = "Econômico",
            refeicao = "Almoço",
            ingredientes = listOf(
                "frango",
                "alho",
                "cebola",
                "manteiga",
                "tomate"
            )
        ),

        // JANTAR
        ReceitaGeladeira(
            id = 3L,
            nome = "Risoto de Cogumelos Porcini",
            imagem = R.drawable.risoto_cogumelos,
            tempo = "35 min",
            porcoes = "2 porções",
            dificuldade = "Médio",
            refeicao = "Jantar",
            ingredientes = listOf(
                "arroz",
                "alho",
                "cebola",
                "manteiga",
                "queijo"
            )
        )
    )
}

// Retorna uma receita específica pelo seu ID.
fun obterReceitaPorId(receitaId: Long): ReceitaGeladeira? {
    return obterTodasReceitasGeladeira().find { receita ->
        receita.id == receitaId
    }
}

// Filtra as receitas pela refeição e pelos ingredientes disponíveis.
fun obterReceitasGeladeira(
    refeicao: String,
    ingredientesDisponiveis: List<String>
): List<ReceitaGeladeira> {

    val ingredientesNormalizados = ingredientesDisponiveis.map {
        it.trim().lowercase()
    }

    return obterTodasReceitasGeladeira()
        .filter { receita ->
            receita.refeicao == refeicao &&
                    receita.ingredientes.any { ingrediente ->
                        ingredientesNormalizados.contains(ingrediente)
                    }
        }
        .map { receita ->

            val quantidadeEncontrada = receita.ingredientes.count {
                ingredientesNormalizados.contains(it)
            }

            val porcentagem = (
                    quantidadeEncontrada.toFloat() /
                            receita.ingredientes.size * 100
                    ).toInt()

            receita.copy(
                compatibilidade = porcentagem
            )
        }
        .sortedByDescending {
            it.compatibilidade
        }
}
