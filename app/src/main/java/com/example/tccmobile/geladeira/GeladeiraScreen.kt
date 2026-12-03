
package com.example.tccmobile.geladeira

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import com.example.tccmobile.data.ConteudoRepository
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.example.tccmobile.R
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.ReceitaCard
import com.example.tccmobile.ui.components.TelaNavegacao
import java.text.Normalizer

private val FundoGeladeira = Color(0xFFFFFCF8)
private val MarromGeladeira = Color(0xFF38251A)
private val VerdeGeladeira = Color(0xFF72C5A8)
private val TextoGeladeira = Color(0xFF9A887D)
private val BordaGeladeira = Color(0xFFEDE2D0)
private val FundoSucesso = Color(0xFFE5F5EF)

private val ingredientesRapidos = listOf(
    "frango",
    "ovo",
    "queijo",
    "tomate",
    "cebola",
    "alho",
    "arroz",
    "feijão",
    "batata",
    "cenoura",
    "leite",
    "manteiga"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeladeiraScreen(
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirDetalheReceita: (Long) -> Unit,
    onAbrirPerfil: (Long) -> Unit = {},
    onAbrirChefinho: () -> Unit = {},
    onCriarReceita: () -> Unit = {}
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ingredientes by remember { mutableStateOf(emptyList<ConteudoRepository.IngredienteGeladeira>()) }
    var receitas by remember { mutableStateOf(emptyList<ConteudoRepository.Receita>()) }

    suspend fun atualizarIngredientes() {
        ingredientes = ConteudoRepository.listarGeladeira(context)
    }

    LaunchedEffect(Unit) {
        runCatching { atualizarIngredientes() }
    }

    var ingredienteDigitado by remember {
        mutableStateOf("")
    }

    var mostrarResultados by remember {
        mutableStateOf(false)
    }


    var refeicaoSelecionada by remember {
        mutableStateOf("Café")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoGeladeira)
    ) {

        // CONTEÚDO ROLÁVEL
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 18.dp)
        ) {

            // CABEÇALHO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // BOTÃO VOLTAR
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            onAbrirInicio()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        color = MarromGeladeira,
                        fontSize = 29.sp,
                        lineHeight = 29.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Minha Geladeira",
                        color = MarromGeladeira,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Diga o que tem e sugerimos receitas compatíveis",
                        color = TextoGeladeira,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // INGREDIENTES ADICIONADOS
            if (ingredientes.isNotEmpty()) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Na geladeira (${ingredientes.size})",
                        color = MarromGeladeira,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Limpar tudo",
                        color = TextoGeladeira,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable {
                            scope.launch {
                                runCatching { ConteudoRepository.limparGeladeira(context) }
                                    .onSuccess { atualizarIngredientes(); mostrarResultados = false }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ingredientes.forEach { ingrediente ->
                        ChipIngrediente(
                            texto = ingrediente.nome,
                            selecionado = true,
                            onClick = {
                                scope.launch {
                                    runCatching { ConteudoRepository.removerIngredienteGeladeira(context, ingrediente.id) }
                                        .onSuccess { atualizarIngredientes(); mostrarResultados = false }
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
            }

            // CAMPO PARA ADICIONAR INGREDIENTES
            Text(
                text = "O que mais tem na sua geladeira?",
                color = MarromGeladeira,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = ingredienteDigitado,
                    onValueChange = {
                        ingredienteDigitado = it.take(35)
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "Digite um ingrediente...",
                            fontSize = 12.sp,
                            color = TextoGeladeira
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeGeladeira,
                        unfocusedBorderColor = BordaGeladeira,
                        focusedTextColor = MarromGeladeira,
                        unfocusedTextColor = MarromGeladeira,
                        cursorColor = VerdeGeladeira
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(VerdeGeladeira)
                        .clickable {

                            val novoIngrediente =
                                ingredienteDigitado.trim().lowercase()

                            if (novoIngrediente.isNotBlank() && ingredientes.none { it.nome.equals(novoIngrediente, true) }) {
                                scope.launch {
                                    runCatching { ConteudoRepository.adicionarIngredienteGeladeira(context, novoIngrediente) }
                                        .onSuccess { atualizarIngredientes(); ingredienteDigitado = ""; mostrarResultados = false }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // INGREDIENTES RÁPIDOS
            Text(
                text = "Toque para adicionar rapidamente:",
                color = TextoGeladeira,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ingredientesRapidos.forEach { ingrediente ->
                    val ingredienteExistente = ingredientes.firstOrNull {
                        it.nome.equals(ingrediente, ignoreCase = true)
                    }

                    ChipIngrediente(
                        texto = ingrediente,
                        selecionado = ingredienteExistente != null,
                        onClick = {
                            scope.launch {
                                runCatching {
                                    if (ingredienteExistente != null) {
                                        ConteudoRepository.removerIngredienteGeladeira(context, ingredienteExistente.id)
                                    } else {
                                        ConteudoRepository.adicionarIngredienteGeladeira(context, ingrediente)
                                    }
                                }.onSuccess {
                                    atualizarIngredientes()
                                    mostrarResultados = false
                                }
                            }
                        }
                    )
                }
            }

            // ESTADO VAZIO
            if (ingredientes.isEmpty()) {

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Na geladeira (0)",
                    color = MarromGeladeira,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(
                            width = 1.dp,
                            color = BordaGeladeira,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sua geladeira está vazia. Adicione itens acima!",
                        color = TextoGeladeira,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BOTÃO O QUE POSSO FAZER?
            Button(
                onClick = {
                    scope.launch {
                        runCatching {
                            val categoriasPorReceita = carregarCategoriasDasRefeicoes(context)
                            ConteudoRepository.receitasCompativeis(context).map { receita ->
                                receita.copy(categorias = categoriasPorReceita[receita.id].orEmpty())
                            }
                        }
                            .onSuccess { receitas = it; mostrarResultados = true }
                    }
                },
                enabled = ingredientes.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeGeladeira,
                    disabledContainerColor = Color(0xFFA5D8C5),
                    contentColor = Color.White,
                    disabledContentColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "O que posso fazer?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // RESULTADOS
            if (mostrarResultados) {

                Spacer(modifier = Modifier.height(16.dp))

                // AVISO DE RECEITAS COMPATÍVEIS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = FundoSucesso
                    ),
                    border = BorderStroke(
                        1.dp,
                        Color(0xFFD2EDE2)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "☆",
                                color = Color(0xFFFFA726),
                                fontSize = 20.sp
                            )

                            Spacer(modifier = Modifier.width(7.dp))

                            Text(
                                text = "Encontrei receitas compatíveis!",
                                color = MarromGeladeira,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Com base no que foi informado na sua geladeira",
                            color = VerdeGeladeira,
                            fontSize = 9.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ABAS DE REFEIÇÃO
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    listOf("Café", "Almoço", "Jantar").forEach { refeicao ->

                        val selecionada =
                            refeicaoSelecionada == refeicao

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selecionada) {
                                        MarromGeladeira
                                    } else {
                                        Color.White
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (selecionada) {
                                        MarromGeladeira
                                    } else {
                                        BordaGeladeira
                                    },
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    refeicaoSelecionada = refeicao
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = refeicao,
                                color = if (selecionada) {
                                    Color.White
                                } else {
                                    TextoGeladeira
                                },
                                fontSize = 11.sp,
                                fontWeight = if (selecionada) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))


                val receitasDaRefeicao = receitas.distinctBy { it.id }.filter { receita ->
                    refeicaoDaReceita(receita.categorias) == refeicaoSelecionada
                }

                if (receitasDaRefeicao.isNotEmpty()) {

                    receitasDaRefeicao.forEach { receita ->

                        ReceitaCard(
                            receitaId = receita.id,
                            imagem = R.drawable.card_em_alta,
                            imagemUrl = receita.foto,
                            titulo = receita.titulo,
                            categoria = if (receita.compatibilidade > 0) "${receita.compatibilidade}% COMPATÍVEL" else receita.categoria.uppercase(),
                            tempo = receita.tempo,
                            dificuldade = receita.dificuldade,
                            autorNome = receita.usuarioNome,
                            autorFoto = receita.usuarioFoto,
                            autorId = receita.usuarioId,
                            onClick = { onAbrirDetalheReceita(it) },
                            onAutorClick = { if (receita.usuarioId > 0L && receita.usuarioId != 1L) onAbrirPerfil(receita.usuarioId) },
                            salvo = receita.salvou,
                            onSalvar = {
                                scope.launch {
                                    runCatching { ConteudoRepository.alternarSalvo(context, receita.id, receita.salvou) }
                                        .onSuccess { receitas = receitas.map { atual -> if (atual.id == receita.id) atual.copy(salvou = !atual.salvou) else atual } }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                } else {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                BordaGeladeira,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhuma receita encontrada para esta refeição com os ingredientes informados.",
                            color = TextoGeladeira,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // NAVEGAÇÃO INFERIOR FIXA
        BarraNavegacao(
            telaSelecionada = TelaNavegacao.GELADEIRA,
            onInicioClick = onAbrirInicio,
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = onAbrirComunidades,
            onGeladeiraClick = {},
            onChefinhoClick = onAbrirChefinho,
            onCriarClick = onCriarReceita
        )
    }
}

// CHIP DE INGREDIENTE
@Composable
private fun ChipIngrediente(
    texto: String,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selecionado) FundoSucesso else Color.White
            )
            .border(
                width = 1.dp,
                color = if (selecionado) {
                    VerdeGeladeira
                } else {
                    BordaGeladeira
                },
                shape = RoundedCornerShape(20.dp)
            )
            .clickable {
                onClick()
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (selecionado) "$texto  ×" else "+  $texto",
            color = if (selecionado) {
                VerdeGeladeira
            } else {
                MarromGeladeira
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// CARTÃO DE RECEITA
@Composable
private fun CartaoReceitaGeladeira(
    receita: ConteudoRepository.Receita,
    favorita: Boolean,
    onFavoritar: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            BordaGeladeira
        )
    ) {
        Column {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                if (receita.foto.isNotBlank()) {
                    AsyncImage(model = receita.foto, contentDescription = receita.titulo, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Image(painter = painterResource(id = R.drawable.card_em_alta), contentDescription = receita.titulo, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }

                // PORCENTAGEM DE COMPATIBILIDADE
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(9.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(VerdeGeladeira)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${receita.compatibilidade}% compatível",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // FAVORITAR
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(9.dp)
                        .size(29.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            onFavoritar()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = R.drawable.coracao_laranja
                        ),
                        contentDescription = if (favorita) {
                            "Remover dos favoritos"
                        } else {
                            "Adicionar aos favoritos"
                        },
                        modifier = Modifier.size(19.dp),
                        colorFilter = if (favorita) {
                            null
                        } else {
                            ColorFilter.tint(Color(0xFFBDBDBD))
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.padding(11.dp)
            ) {
                Text(
                    text = receita.titulo,
                    color = MarromGeladeira,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(7.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "◷  ${receita.tempo}",
                        color = TextoGeladeira,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "♧  ${receita.porcoes}",
                        color = TextoGeladeira,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = receita.dificuldade,
                        color = TextoGeladeira,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .background(
                                FundoGeladeira,
                                RoundedCornerShape(5.dp)
                            )
                            .padding(
                                horizontal = 6.dp,
                                vertical = 4.dp
                            )
                    )
                }
            }
        }
    }
}

private val CategoriasPorRefeicao = listOf(
    "Café da manhã" to "Café",
    "Almoço" to "Almoço",
    "Jantar" to "Jantar",
    "Salada" to "Almoço",
    "Salgados" to "Almoço",
    "Sopa" to "Jantar",
    "Pães" to "Café",
    "Lanche" to "Café",
    "Bolos e tortas" to "Café"
)

private suspend fun carregarCategoriasDasRefeicoes(context: Context): Map<Long, List<String>> {
    val mapa = mutableMapOf<Long, MutableList<String>>()
    ConteudoRepository.carregarCategoriasReceita(context)
        .filter { categoria -> CategoriasPorRefeicao.any { it.first.equals(categoria.nome, ignoreCase = true) } }
        .forEach { categoria ->
            runCatching { ConteudoRepository.buscarReceitasPorCategoria(context, categoria.id) }
                .getOrDefault(emptyList())
                .forEach { receita -> mapa.getOrPut(receita.id) { mutableListOf() }.add(categoria.nome) }
        }
    return mapa
}

private fun refeicaoDaReceita(categorias: List<String>): String? =
    CategoriasPorRefeicao.firstOrNull { (categoria, _) -> categorias.any { it.equals(categoria, ignoreCase = true) } }?.second
