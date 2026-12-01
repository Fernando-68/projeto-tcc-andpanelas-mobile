
package com.example.tccmobile.comunidades

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.R
import com.example.tccmobile.home.NavegacaoInferiorHome

private val FundoComunidade = Color(0xFFFFFCF8)
private val MarromComunidade = Color(0xFF38251A)
private val VerdeComunidade = Color(0xFF72C5A8)
private val BordaComunidade = Color(0xFFEDE2D0)
private val TextoSecundarioComunidade = Color(0xFF9A887D)

private data class MembroComunidade(
    val nome: String,
    val iniciais: String,
    val funcao: String,
    val receitas: Int,
    val cor: Color,
    val moderador: Boolean = false
)

private data class ReceitaComunidade(
    val id: String,
    val nome: String,
    val autor: String,
    val iniciaisAutor: String,
    val tempo: String,
    val porcoes: String,
    val categoria: String,
    val curtidas: Int,
    val comentarios: Int,
    val nivel: String,
    val imagem: Int
)

@Composable
fun DetalheComunidadeScreen(
    nomeComunidade: String,
    onAbrirReceita: (String) -> Unit,
    onVoltar: () -> Unit,
    onDenunciar: () -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onEditarComunidade: () -> Unit = {},
    onCompartilhar: () -> Unit = {}
) {
    var abaSelecionada by remember {
        mutableStateOf("Receitas")
    }

    var participando by remember {
        mutableStateOf(false)
    }

    var receitasSalvas by remember {
        mutableStateOf(setOf<String>())
    }

    val membros = remember {
        listOf(
            MembroComunidade(
                "Mariana Lima",
                "ML",
                "Moderadora",
                89,
                Color(0xFFF8D9D8),
                true
            ),
            MembroComunidade(
                "Ana Costa",
                "AC",
                "Membro",
                47,
                Color(0xFFC8E8DF)
            ),
            MembroComunidade(
                "Pedro Souza",
                "PS",
                "Membro",
                31,
                Color(0xFFFBE8C2)
            ),
            MembroComunidade(
                "Beatriz Alves",
                "BA",
                "Membro",
                65,
                Color(0xFFD1E6EA)
            ),
            MembroComunidade(
                "Carlos Ferreira",
                "CF",
                "Membro",
                22,
                Color(0xFFE5E5E5)
            )
        )
    }

    val receitas = remember {
        listOf(
            ReceitaComunidade(
                id = "pao-de-queijo-vegano",
                nome = "Pão de Queijo Mineiro (Vegano)",
                autor = "Mariana Lima",
                iniciaisAutor = "ML",
                tempo = "30 min",
                porcoes = "15 porções",
                categoria = "Econômico",
                curtidas = 482,
                comentarios = 19,
                nivel = "Fácil",
                imagem = R.drawable.pao_de_queijo_vegano
            ),
            ReceitaComunidade(
                id = "risoto-cogumelos-porcini",
                nome = "Risoto de Cogumelos Porcini",
                autor = "Mariana Lima",
                iniciaisAutor = "ML",
                tempo = "45 min",
                porcoes = "2 porções",
                categoria = "Premium",
                curtidas = 312,
                comentarios = 14,
                nivel = "Médio",
                imagem = R.drawable.risoto_cogumelos_porcini
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoComunidade)
    ) {

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {

            // BANNER DA COMUNIDADE
            item {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                ) {

                    Image(
                        painter = painterResource(
                            R.drawable.banner_veganos_criativos
                        ),
                        contentDescription = "Banner da comunidade $nomeComunidade",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // DEGRADÊ PARA MANTER OS TEXTOS LEGÍVEIS
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.30f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )

                    // BOTÃO VOLTAR
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF8F5EF))
                            .clickable { onVoltar() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "‹",
                            color = MarromDetalhe,
                            fontSize = 32.sp,
                            lineHeight = 32.sp,
                            modifier = Modifier.offset(x = (-2).dp)
                        )
                    }

                    // NOME E INFORMAÇÕES DA COMUNIDADE
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(
                                start = 22.dp,
                                end = 18.dp,
                                bottom = 18.dp
                            )
                    ) {
                        Text(
                            text = nomeComunidade,
                            color = Color.White,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = "♟ 12.4k membros   •   ▫ 3.2k receitas",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // DESCRIÇÃO E AÇÕES DA COMUNIDADE
            item {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(
                            horizontal = 18.dp,
                            vertical = 16.dp
                        )
                ) {

                    Text(
                        text = "Receitas plant-based deliciosas para mostrar que vegano não come só salada! 🌱",
                        color = TextoSecundarioComunidade,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    // DENUNCIAR COMUNIDADE
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDenunciar()
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "⚑",
                            color = Color(0xFF9AA2B1),
                            fontSize = 25.sp
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text(
                            text = "Denunciar",
                            color = Color(0xFF9AA2B1),
                            fontSize = 14.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    // MEMBROS DA COMUNIDADE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        listOf(
                            "AC" to Color(0xFFC8E8DF),
                            "PS" to Color(0xFFFBE8C2),
                            "ML" to Color(0xFFF8D9D8),
                            "CF" to Color(0xFFE5E5E5)
                        ).forEach { (iniciais, cor) ->

                            Box(
                                modifier = Modifier
                                    .size(25.dp)
                                    .clip(CircleShape)
                                    .background(cor)
                                    .border(
                                        1.dp,
                                        Color.White,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = iniciais,
                                    color = MarromComunidade,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "+12.4k outros membros",
                            color = TextoSecundarioComunidade,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // BOTÕES PARTICIPAR E COMPARTILHAR
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Button(
                            onClick = {
                                participando = !participando
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerdeComunidade
                            )
                        ) {
                            Text(
                                text = if (participando) {
                                    "Participando da comunidade"
                                } else {
                                    "Participar da comunidade"
                                },
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(
                            modifier = Modifier.width(10.dp)
                        )

                        OutlinedButton(
                            onClick = onCompartilhar,
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(0.dp),
                            border = BorderStroke(
                                1.dp,
                                BordaComunidade
                            )
                        ) {
                            Image(
                                painter = painterResource(
                                    R.drawable.botao_compartilhar
                                ),
                                contentDescription = "Compartilhar comunidade",
                                modifier = Modifier.size(30.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = BordaComunidade,
                    thickness = 1.dp
                )
            }

            // ABAS RECEITAS E MEMBROS
            item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(
                            horizontal = 18.dp,
                            vertical = 12.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    listOf("Receitas", "Membros").forEach { aba ->

                        val selecionada = abaSelecionada == aba

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selecionada) {
                                        MarromComunidade
                                    } else {
                                        Color.White
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (selecionada) {
                                        MarromComunidade
                                    } else {
                                        BordaComunidade
                                    },
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable {
                                    abaSelecionada = aba
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = aba,
                                color = if (selecionada) {
                                    Color.White
                                } else {
                                    TextoSecundarioComunidade
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = BordaComunidade
                )
            }

            // CONTEÚDO DAS ABAS
            if (abaSelecionada == "Receitas") {

                items(
                    items = receitas,
                    key = { receita -> receita.id }
                ) { receita ->

                    ReceitaComunidadeCard(
                        receita = receita,
                        salvo = receitasSalvas.contains(receita.id),
                        onSalvar = {
                            receitasSalvas =
                                if (receitasSalvas.contains(receita.id)) {
                                    receitasSalvas - receita.id
                                } else {
                                    receitasSalvas + receita.id
                                }
                        },
                        onAbrir = {
                            onAbrirReceita(receita.id)
                        }
                    )
                }

            } else {

                items(
                    items = membros,
                    key = { membro -> membro.nome }
                ) { membro ->

                    MembroComunidadeItem(
                        membro = membro
                    )
                }
            }
        }

        // NAVEGAÇÃO INFERIOR FIXA
        NavegacaoInferiorHome(
            telaSelecionada = "Comunidades",
            onInicioClick = onAbrirInicio,
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = {},
            onGeladeiraClick = onAbrirGeladeira
        )
    }
}

@Composable
private fun ReceitaComunidadeCard(
    receita: ReceitaComunidade,
    salvo: Boolean,
    onSalvar: () -> Unit,
    onAbrir: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 18.dp,
                vertical = 9.dp
            ),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column {

            // FOTO DA RECEITA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {

                Image(
                    painter = painterResource(
                        id = receita.imagem
                    ),
                    contentDescription = receita.nome,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            onAbrir()
                        },
                    contentScale = ContentScale.Crop
                )

                // DEGRADÊ PARA DESTACAR O AUTOR
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                // NÍVEL DA RECEITA
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(VerdeComunidade)
                        .padding(
                            horizontal = 15.dp,
                            vertical = 6.dp
                        )
                ) {
                    Text(
                        text = receita.nivel,
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }

                // AUTOR DA RECEITA
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE91E4D)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = receita.iniciaisAutor,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(7.dp)
                    )

                    Text(
                        text = receita.autor,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }

            Column(
                modifier = Modifier.padding(15.dp)
            ) {

                Text(
                    text = receita.nome,
                    color = MarromComunidade,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "◷ ${receita.tempo}     ♙ ${receita.porcoes}     $ ${receita.categoria}",
                    color = TextoSecundarioComunidade,
                    fontSize = 12.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                HorizontalDivider(
                    color = Color(0xFFF2EEE9)
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // CURTIDAS, COMENTÁRIOS E SALVAR
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    // CURTIDAS
                    Image(
                        painter = painterResource(
                            R.drawable.heart
                        ),
                        contentDescription = "Curtidas",
                        modifier = Modifier.size(19.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(
                        modifier = Modifier.width(5.dp)
                    )

                    Text(
                        text = receita.curtidas.toString(),
                        color = Color(0xFFE91E4D),
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.width(18.dp)
                    )

                    // COMENTÁRIOS
                    Image(
                        painter = painterResource(
                            R.drawable.balao_comentario
                        ),
                        contentDescription = "Comentários",
                        modifier = Modifier.size(19.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(
                        modifier = Modifier.width(5.dp)
                    )

                    Text(
                        text = receita.comentarios.toString(),
                        color = TextoSecundarioComunidade,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.weight(1f)
                    )

                    // SALVAR RECEITA
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                onSalvar()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                R.drawable.icone_salvar
                            ),
                            contentDescription = if (salvo) {
                                "Remover receita dos salvos"
                            } else {
                                "Salvar receita"
                            },
                            modifier = Modifier.size(21.dp),
                            contentScale = ContentScale.Fit,
                            colorFilter = if (salvo) {
                                androidx.compose.ui.graphics.ColorFilter.tint(
                                    VerdeComunidade
                                )
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MembroComunidadeItem(
    membro: MembroComunidade
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 18.dp,
                vertical = 5.dp
            ),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            BordaComunidade
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
                    vertical = 11.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(membro.cor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = membro.iniciais,
                    color = MarromComunidade,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = membro.nome,
                    color = MarromComunidade,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                Text(
                    text = "${membro.funcao} · ${membro.receitas} receitas",
                    color = TextoSecundarioComunidade,
                    fontSize = 11.sp
                )
            }

            if (membro.moderador) {

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFE58A00))
                        .padding(
                            horizontal = 9.dp,
                            vertical = 4.dp
                        )
                ) {
                    Text(
                        text = "MOD",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}