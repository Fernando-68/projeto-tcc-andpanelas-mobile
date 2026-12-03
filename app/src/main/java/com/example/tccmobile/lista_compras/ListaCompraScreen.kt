package com.example.tccmobile.lista_compras

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tccmobile.lista_compras.viewmodel.ListaComprasViewModel
import com.example.tccmobile.data.ConteudoRepository
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.TelaNavegacao
import com.example.tccmobile.lista_compras.BotaoCircular
import com.example.tccmobile.R


@Composable
fun ListaComprasScreen(
    viewModel: ListaComprasViewModel = viewModel(),
    onAbrirInicio: () -> Unit = {},
    onAbrirBusca: () -> Unit = {},
    onAbrirComunidades: () -> Unit = {},
    onAbrirGeladeira: () -> Unit = {},
    onAbrirChefinho: () -> Unit = {},
    onCriarReceita: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val unidades = remember { mutableStateOf(emptyList<ConteudoRepository.Catalogo>()) }
    val unidadeExpandida = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.carregar(context)
        runCatching { ConteudoRepository.carregarUnidades(context) }
            .onSuccess { unidades.value = it }
    }
    val state = viewModel.uiState

    // Receita selecionada atualmente
    val receitaAtual = state.receitas.firstOrNull {
        it.id == state.receitaSelecionadaId
    }


// Ingredientes pertencentes a essa receita
    val itensReceita = state.itens.filter {
        it.idReceita == state.receitaSelecionadaId
    }


    //Calcular Ingredientes comprados (barra verde)
    val total = itensReceita.size

    val comprados = itensReceita.count {
        it.comprado
    }

    val pendentes = total - comprados

    val progresso = if (total > 0) {
        comprados.toFloat() / total.toFloat()
    } else {
        0f
    }

    // Aplica o filtro escolhido
    val itensFiltrados = when (state.filtro) {
        "Pendentes" -> itensReceita.filter {
            !it.comprado
        }

        "Comprados" -> itensReceita.filter {
            it.comprado
        }

        else -> itensReceita
    }

    val categorias = listOf(
        "Carnes" to "🥩",
        "Frutas & Verduras" to "🥦",
        "Temperos & Ervas" to "🌿",
        "Laticínios" to "🧀",
        "Mercearia" to "🛒"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ListaComprasCores.fundo)
    ) {

        // CABEÇALHO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .padding(start = 15.dp, end = 15.dp, top = 16.dp, bottom = 15.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "←",
                    fontSize = 25.sp,
                    modifier = Modifier.padding(end = 15.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Lista de Compras",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ListaComprasCores.texto
                    )

                    Text(
                        text = "$comprados de $total itens comprados",
                        fontSize = 13.sp,
                        color = ListaComprasCores.cinza
                    )
                }

                BotaoCircular(
                    icone = R.drawable.share
                ) {
                    val texto = state.receitas.joinToString("\n\n") { receita ->
                        val itens = state.itens.filter { it.idReceita == receita.id }
                        buildString {
                            append(receita.titulo)
                            itens.forEach { item ->
                                append("\n- ${item.nome}: ${item.quantidade}")
                                append(if (item.comprado) " (comprado)" else "")
                            }
                        }
                    }
                    clipboard.setText(AnnotatedString(texto.ifBlank { "Minha lista de compras está vazia." }))
                }

                Spacer(modifier = Modifier.width(8.dp))

                BotaoCircular(vermelho = true, icone = R.drawable.trash) {
                    viewModel.limparLista(context)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BARRA DE PROGRESSO
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        ListaComprasCores.borda,
                        CircleShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progresso)
                        .fillMaxHeight()
                        .background(
                            ListaComprasCores.verde,
                            CircleShape
                        )
                )
            }
        }

        // CONTEÚDO DA LISTA
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {

            Spacer(modifier = Modifier.height(15.dp))

            // RECEITAS
            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.receitas.forEachIndexed { index, receita ->

                    ReceitaChip(
                        nome = receita.titulo,
                        selecionado = state.receitaSelecionadaId == receita.id,
                        onClick = {
                            viewModel.selecionarReceita(receita.id)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // FILTROS
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FiltroChip(
                    nome = "Todos ($total)",
                    selecionado = state.filtro == "Todos",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.selecionarFiltro("Todos")
                }

                FiltroChip(
                    nome = "Pendentes ($pendentes)",
                    selecionado = state.filtro == "Pendentes",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.selecionarFiltro("Pendentes")
                }

                FiltroChip(
                    nome = "Comprados ($comprados)",
                    selecionado = state.filtro == "Comprados",
                    modifier = Modifier.weight(1f)
                ) {
                    viewModel.selecionarFiltro("Comprados")
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // CAMPO PARA O NOME
            OutlinedTextField(
                value = state.nomeNovoItem,
                onValueChange = { novoTexto ->
                    viewModel.atualizarNome(novoTexto)
                },
                placeholder = {
                    Text("Adicionar item manualmente...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(13.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // CAMPO PARA UNIDADE
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.unidadeNovoItem,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Unidade medida") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(13.dp),
                    singleLine = true,
                    trailingIcon = { Text("⌄") }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { unidadeExpandida.value = true }
                )
                DropdownMenu(
                    expanded = unidadeExpandida.value,
                    onDismissRequest = { unidadeExpandida.value = false }
                ) {
                    unidades.value.forEach { unidade ->
                        DropdownMenuItem(
                            text = { Text(unidade.nome) },
                            onClick = {
                                viewModel.atualizarUnidade(unidade.nome)
                                unidadeExpandida.value = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // QUANTIDADE E BOTÃO DE ADICIONAR
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.quantidadeNovoItem,
                    onValueChange = { novaQuantidade ->
                        viewModel.atualizarQuantidade(novaQuantidade)
                    },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    placeholder = {
                        Text("Qtd")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(13.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        viewModel.adicionarItem()
                    },
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ListaComprasCores.verde
                    ),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("+", fontSize = 23.sp)
                }
            }

            // GRUPOS DE INGREDIENTES
            categorias.forEach { (categoria, emoji) ->

                val todosDaCategoria = itensReceita.filter {
                    it.categoria == categoria
                }

                val itensDaCategoria = itensFiltrados.filter {
                    it.categoria == categoria
                }

                if (itensDaCategoria.isNotEmpty()) {

                    GrupoCompras(
                        categoria = categoria,
                        emoji = emoji,
                        itens = itensDaCategoria,
                        totalCategoria = todosDaCategoria.size,
                        compradosCategoria = todosDaCategoria.count {
                            it.comprado
                        },
                        onAlternar = { id ->
                            viewModel.alternarItem(id, context)
                        },
                        onRemover = { id ->
                            viewModel.removerItem(id, context)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // DICA DO CHEFINHO
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(13.dp),
                color = Color(0xFFFAEED5)
            ) {
                Row(
                    modifier = Modifier.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("👨‍🍳", fontSize = 23.sp)

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Dica do Chefinho",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = ListaComprasCores.marrom
                        )

                        Text(
                            text = "Otimize suas compras e reduza o desperdício com IA →",
                            fontSize = 10.sp,
                            color = ListaComprasCores.marrom
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))
        }

        BarraNavegacao(
            telaSelecionada = null,
            onInicioClick = onAbrirInicio,
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = onAbrirComunidades,
            onGeladeiraClick = onAbrirGeladeira,
            onChefinhoClick = onAbrirChefinho,
            onCriarClick = onCriarReceita
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ListaComprasScreenPreview() {
    ListaComprasScreen()
}

@Composable
fun BotaoCircular(
    texto: String = "",
    vermelho: Boolean = false,
    icone: Int? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.size(38.dp),
        shape = CircleShape,
        color = if (vermelho) Color(0xFFE5232D) else Color.White,
        border = if (vermelho) null
        else androidx.compose.foundation.BorderStroke(
            1.dp,
            ListaComprasCores.borda
        ),
        onClick = onClick
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            if (icone != null) {
                Image(
                    painter = painterResource(id = icone),
                    contentDescription = "Excluir lista",
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = texto,
                    color = if (vermelho) Color.White
                    else ListaComprasCores.texto,
                    fontSize = 16.sp
                )
            }
        }
    }
}