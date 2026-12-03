package com.example.tccmobile.comunidades

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.TelaNavegacao
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import com.example.tccmobile.R
import com.example.tccmobile.data.ConteudoRepository
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch

private val FundoComunidades = Color(0xFFFFFCF8)
private val MarromComunidades = Color(0xFF38251A)
private val VerdeComunidades = Color(0xFF72C5A8)
private val BordaComunidades = Color(0xFFEDE2D0)
private val TextoSecundarioComunidades = Color(0xFF9A887D)

@Composable
fun ComunidadesScreen(
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onCriarComunidade: () -> Unit = {},
    onAbrirComunidade: (Long) -> Unit = {},
    onAbrirChefinho: () -> Unit = {},
    onCriarReceita: () -> Unit = {}
) {
    var textoPesquisa by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var comunidades by remember { mutableStateOf(emptyList<ConteudoRepository.Comunidade>()) }

    LaunchedEffect(Unit) {
        runCatching { comunidades = ConteudoRepository.listarComunidades(context) }
    }

    val filtradas = comunidades.filter { it.nome.contains(textoPesquisa, true) || it.descricao.contains(textoPesquisa, true) }
    val destaque = filtradas.firstOrNull()
    val minhasComunidades = filtradas.filter { it.participando }
    val explorar = filtradas.filterNot { it.participando }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoComunidades)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(18.dp))

            // CABEÇALHO
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Comunidades",
                    color = MarromComunidades,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .background(VerdeComunidades, RoundedCornerShape(20.dp))
                        .clickable { onCriarComunidade() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Criar",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // PESQUISA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(
                        1.dp,
                        BordaComunidades,
                        RoundedCornerShape(10.dp)
                    )
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⌕",
                    color = TextoSecundarioComunidades,
                    fontSize = 23.sp
                )

                Spacer(modifier = Modifier.width(8.dp))

                BasicTextField(
                    value = textoPesquisa,
                    onValueChange = { textoPesquisa = it.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MarromComunidades,
                        fontSize = 13.sp
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (textoPesquisa.isEmpty()) {
                                Text(
                                    text = "Pesquisar comunidade pelo nome...",
                                    color = TextoSecundarioComunidades,
                                    fontSize = 12.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // DESTAQUE DA SEMANA
            TituloSecaoComunidades("Destaque da semana")

            Spacer(modifier = Modifier.height(10.dp))


            destaque?.let { comunidade ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onAbrirComunidade(comunidade.id) }
                ) {
                    if (comunidade.banner.isNotBlank()) {
                        AsyncImage(model = comunidade.banner, contentDescription = comunidade.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else if (comunidade.foto.isNotBlank()) {
                        AsyncImage(model = comunidade.foto, contentDescription = comunidade.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Image(painter = painterResource(R.drawable.card_em_alta), contentDescription = comunidade.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)))
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                        Text(text = "🔥 Em destaque", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(30.dp))
                        Text(text = comunidade.nome, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${comunidade.membros} membros  •  ${comunidade.receitas} receitas", color = Color.White, fontSize = 10.sp)
                    }
                }
            } ?: Text("Nenhuma comunidade encontrada.", color = TextoSecundarioComunidades, fontSize = 12.sp)


            Spacer(modifier = Modifier.height(20.dp))

            // MINHAS COMUNIDADES
            TituloSecaoComunidades("Minhas comunidades")

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                minhasComunidades.forEach { comunidade ->
                    ComunidadeMiniatura(
                        imagem = R.drawable.bolos_e_conf,
                        imagemUrl = comunidade.foto,
                        nome = comunidade.nome,
                        onClick = { onAbrirComunidade(comunidade.id) }
                    )
                }
            }


            Spacer(modifier = Modifier.height(22.dp))

            // EXPLORAR COMUNIDADES
            TituloSecaoComunidades("Explorar comunidades")

            Spacer(modifier = Modifier.height(10.dp))

            explorar.forEach { comunidade ->
                ComunidadeListaItem(
                    emoji = "🍲",
                    imagem = R.drawable.icon_cozinha_brasileira,
                    imagemUrl = comunidade.foto,
                    nome = comunidade.nome,
                    informacoes = "${comunidade.membros} membros • ${comunidade.receitas} receitas",
                    participando = comunidade.participando,
                    onClick = { onAbrirComunidade(comunidade.id) },
                    onParticipar = {
                        scope.launch {
                            runCatching {
                                ConteudoRepository.alternarParticipacaoComunidade(context, comunidade.id, comunidade.participando)
                            }.onSuccess {
                                comunidades = comunidades.map { atual ->
                                    if (atual.id == comunidade.id) atual.copy(participando = !atual.participando) else atual
                                }
                            }
                        }
                    }
                )
            }
            if (explorar.isEmpty()) Text("Não há outras comunidades para explorar.", color = TextoSecundarioComunidades, fontSize = 11.sp)


            Spacer(modifier = Modifier.height(20.dp))
        }

        // NAVEGAÇÃO INFERIOR FIXA
        BarraNavegacao(
            telaSelecionada = TelaNavegacao.COMUNIDADES,
            onInicioClick = onAbrirInicio,
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = {},
            onGeladeiraClick = onAbrirGeladeira,
            onChefinhoClick = onAbrirChefinho,
            onCriarClick = onCriarReceita
        )
    }
}

@Composable
private fun TituloSecaoComunidades(texto: String) {
    Text(
        text = texto,
        color = MarromComunidades,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
}


@Composable
private fun ComunidadeMiniatura(
    imagem: Int,
    imagemUrl: String,
    nome: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .border(
                1.dp,
                BordaComunidades,
                RoundedCornerShape(12.dp)
            )
            .background(Color.White, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (imagemUrl.isNotBlank()) {
            AsyncImage(model = imagemUrl, contentDescription = nome, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)), contentScale = ContentScale.Crop)
        } else {
            Image(painter = painterResource(id = imagem), contentDescription = nome, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)), contentScale = ContentScale.Crop)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = nome,
            color = MarromComunidades,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2
        )
    }
}



@Composable
private fun ComunidadeListaItem(
    emoji: String,
    nome: String,
    informacoes: String,
    participando: Boolean,
    onClick: () -> Unit,
    imagem: Int? = null,
    imagemUrl: String = "",
    onParticipar: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp)
            .border(
                1.dp,
                BordaComunidades,
                RoundedCornerShape(12.dp)
            )
            .background(Color.White, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE3F5EC)),
            contentAlignment = Alignment.Center
        ) {
            if (imagemUrl.isNotBlank()) {
                AsyncImage(model = imagemUrl, contentDescription = nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else if (imagem != null) {
                Image(painter = painterResource(id = imagem), contentDescription = nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text(
                    text = emoji,
                    fontSize = 21.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nome,
                color = MarromComunidades,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = informacoes,
                color = TextoSecundarioComunidades,
                fontSize = 9.sp
            )
        }

        Box(
            modifier = Modifier
                .background(
                    if (participando) Color(0xFFE3F5EC)
                    else VerdeComunidades,
                    RoundedCornerShape(20.dp)
                )
                .clickable { onParticipar() }
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (participando) "✓ Participando" else "+ Entrar",
                color = if (participando) Color(0xFF459B7E) else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}