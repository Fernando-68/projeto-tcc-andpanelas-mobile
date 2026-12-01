
package com.example.tccmobile.geladeira

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.home.NavegacaoInferiorHome

private val FundoDetalheGeladeira = Color(0xFFFFFCF8)
private val MarromDetalheGeladeira = Color(0xFF38251A)
private val VerdeDetalheGeladeira = Color(0xFF72C5A8)
private val TextoDetalheGeladeira = Color(0xFF9A887D)
private val BordaDetalheGeladeira = Color(0xFFEDE2D0)

@Composable
fun DetalheReceitaGeladeiraScreen(
    receitaId: Long,
    onVoltar: () -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit
) {

    val receita = obterReceitaPorId(receitaId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoDetalheGeladeira)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            if (receita != null) {

                // IMAGEM DA RECEITA

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {

                    Image(
                        painter = painterResource(
                            id = receita.imagem
                        ),
                        contentDescription = receita.nome,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // BOTÃO VOLTAR

                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                onVoltar()
                            },
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "‹",
                            color = MarromDetalheGeladeira,
                            fontSize = 30.sp,
                            lineHeight = 30.sp
                        )
                    }
                }

                // INFORMAÇÕES DA RECEITA

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = receita.nome,
                        color = MarromDetalheGeladeira,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        InformacaoGeladeira(
                            titulo = "Tempo",
                            valor = receita.tempo
                        )

                        InformacaoGeladeira(
                            titulo = "Porções",
                            valor = receita.porcoes
                        )

                        InformacaoGeladeira(
                            titulo = "Dificuldade",
                            valor = receita.dificuldade
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    // INGREDIENTES

                    Text(
                        text = "Ingredientes",
                        color = MarromDetalheGeladeira,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            BordaDetalheGeladeira
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            receita.ingredientes.forEach { ingrediente ->

                                Row(
                                    modifier = Modifier.padding(
                                        vertical = 7.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = "•",
                                        color = VerdeDetalheGeladeira,
                                        fontSize = 20.sp
                                    )

                                    Spacer(
                                        modifier = Modifier.width(10.dp)
                                    )

                                    Text(
                                        text = ingrediente.replaceFirstChar {
                                            it.uppercase()
                                        },
                                        color = MarromDetalheGeladeira,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    // INFORMAÇÕES ADICIONAIS

                    Text(
                        text = "Informações da receita",
                        color = MarromDetalheGeladeira,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Esta receita está cadastrada na categoria ${receita.refeicao}. Confira os ingredientes necessários antes de começar o preparo.",
                        color = TextoDetalheGeladeira,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }

            } else {

                // RECEITA NÃO ENCONTRADA

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = "Receita não encontrada.",
                        color = MarromDetalheGeladeira,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Não foi possível localizar os dados desta receita.",
                        color = TextoDetalheGeladeira,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(
                        text = "Voltar",
                        color = VerdeDetalheGeladeira,
                        modifier = Modifier.clickable {
                            onVoltar()
                        }
                    )
                }
            }
        }

        // NAVEGAÇÃO INFERIOR

        NavegacaoInferiorHome(
            telaSelecionada = "Geladeira",
            onInicioClick = onAbrirInicio,
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = onAbrirComunidades,
            onGeladeiraClick = onVoltar
        )
    }
}


// INFORMAÇÕES DE TEMPO, PORÇÕES E DIFICULDADE

@Composable
private fun InformacaoGeladeira(
    titulo: String,
    valor: String
) {

    Column {

        Text(
            text = titulo,
            color = TextoDetalheGeladeira,
            fontSize = 11.sp
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = valor,
            color = MarromDetalheGeladeira,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
