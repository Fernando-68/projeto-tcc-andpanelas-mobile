package com.example.tccmobile.ui.theme.components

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

    LaunchedEffect(telaSelecionada) {
        if (telaSelecionada == TelaNavegacao.CHEFINHO) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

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

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
        ) {
            val larguraItem = maxWidth / 4

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .horizontalScroll(scrollState),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemNavegacao(larguraItem, R.drawable.home, "Início", telaSelecionada == TelaNavegacao.INICIO, onInicioClick)
                ItemNavegacao(larguraItem, R.drawable.lupa, "Buscar", telaSelecionada == TelaNavegacao.BUSCAR, onBuscarClick)
                ItemNavegacao(larguraItem, R.drawable.users_alter, "Comunidades", telaSelecionada == TelaNavegacao.COMUNIDADES, onComunidadesClick)
                ItemNavegacao(larguraItem, R.drawable.geladeira, "Geladeira", telaSelecionada == TelaNavegacao.GELADEIRA, onGeladeiraClick)
                ItemNavegacao(larguraItem, R.drawable.chat_hat, "Chefinho IA", telaSelecionada == TelaNavegacao.CHEFINHO, onChefinhoClick)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-30).dp)
                    .size(50.dp)
                    .background(VerdeNavegacao, CircleShape)
                    .clickable(onClick = onCriarClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    color = Color.White,
                    fontSize = 32.sp,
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
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(imagem),
            contentDescription = texto,
            modifier = Modifier.size(22.dp),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(cor)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = texto,
            color = cor,
            fontSize = 10.5.sp,
            fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
