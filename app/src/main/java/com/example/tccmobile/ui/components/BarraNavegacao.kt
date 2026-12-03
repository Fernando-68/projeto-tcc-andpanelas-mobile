package com.example.tccmobile.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.R

enum class TelaNavegacao { INICIO, BUSCAR, COMUNIDADES, GELADEIRA, CHEFINHO }

private val FundoNavegacao = Color(0xFFFFFCF8)
private val VerdeNavegacao = Color(0xFF72C5A8)
private val CinzaNavegacao = Color(0xFF9A887D)
private val BordaNavegacao = Color(0xFFEDE2D0)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun BarraNavegacao(
    telaSelecionada: TelaNavegacao?,
    onInicioClick: () -> Unit,
    onBuscarClick: () -> Unit,
    onComunidadesClick: () -> Unit,
    onGeladeiraClick: () -> Unit,
    onChefinhoClick: () -> Unit,
    onCriarClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FundoNavegacao)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BordaNavegacao)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .horizontalScroll(scrollState),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val larguraItem = 90.dp
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Grupo 1: Início e Buscar
                ItemNavegacao(larguraItem, R.drawable.home, "Início", telaSelecionada == TelaNavegacao.INICIO, onInicioClick)
                ItemNavegacao(larguraItem, R.drawable.lupa, "Buscar", telaSelecionada == TelaNavegacao.BUSCAR, onBuscarClick)
                
                // Espaço central muito largo para o botão verde fixo não cobrir as Comunidades
                Spacer(modifier = Modifier.width(130.dp))
                
                // Grupo 2: Comunidades e Geladeira
                ItemNavegacao(larguraItem, R.drawable.users_alter, "Comunidades", telaSelecionada == TelaNavegacao.COMUNIDADES, onComunidadesClick)
                ItemNavegacao(larguraItem, R.drawable.geladeira, "Geladeira", telaSelecionada == TelaNavegacao.GELADEIRA, onGeladeiraClick)
                
                // Espaço extra grande para "empurrar" o Chefinho IA para fora da tela inicial à direita
                // Aumentado para 300dp para garantir que fique escondido em telas padrão
                Spacer(modifier = Modifier.width(300.dp))
                
                ItemNavegacao(larguraItem, R.drawable.chat_hat, "Chefinho IA", telaSelecionada == TelaNavegacao.CHEFINHO, onChefinhoClick)
                
                Spacer(modifier = Modifier.width(40.dp))
            }

            // O botão verde "+" fica fixo no centro horizontal da TELA (independente do scroll)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-32).dp)
                    .size(54.dp)
                    .background(VerdeNavegacao, CircleShape)
                    .clickable(onClick = onCriarClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}

@Composable
private fun ItemNavegacao(
    largura: Dp,
    imagem: Int,
    texto: String,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    val cor = if (selecionado) VerdeNavegacao else CinzaNavegacao

    Column(
        modifier = Modifier
            .width(largura)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(imagem),
            contentDescription = texto,
            modifier = Modifier.size(24.dp),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(cor)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = texto,
            color = cor,
            fontSize = 11.sp,
            fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
