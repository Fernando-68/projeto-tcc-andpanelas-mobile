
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.tccmobile.data.ConteudoRepository
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.TelaNavegacao
import com.example.tccmobile.ui.components.ReceitaCard
import com.example.tccmobile.ui.components.DialogoDenuncia
import com.example.tccmobile.data.SessaoDataStore

private val FundoComunidade = Color(0xFFFFFCF8)
private val MarromComunidade = Color(0xFF38251A)
private val VerdeComunidade = Color(0xFF72C5A8)
private val BordaComunidade = Color(0xFFEDE2D0)
private val TextoSecundarioComunidade = Color(0xFF9A887D)

private data class MembroComunidade(
    val id: Long,
    val nome: String,
    val iniciais: String,
    val foto: String,
    val funcao: String,
    val receitas: Int,
    val cor: Color,
    val moderador: Boolean = false
)

private data class ReceitaComunidade(
    val id: Long,
    val nome: String,
    val autorId: Long,
    val autor: String,
    val fotoAutor: String,
    val iniciaisAutor: String,
    val tempo: String,
    val porcoes: String,
    val categoria: String,
    val curtidas: Int,
    val comentarios: Int,
    val nivel: String,
    val imagem: Int,
    val imagemUrl: String
)

@Composable
fun DetalheComunidadeScreen(
    comunidadeId: Long,
    onAbrirReceita: (Long) -> Unit,
    onAbrirPerfil: (Long) -> Unit,
    onVoltar: () -> Unit,
    onDenunciar: () -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit = {},
    onCriarReceita: () -> Unit = {},
    onEditarComunidade: () -> Unit = {},
    onCompartilhar: () -> Unit = {}
) {
    var abaSelecionada by remember {
        mutableStateOf("Receitas")
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var comunidade by remember(comunidadeId) { mutableStateOf<ConteudoRepository.Comunidade?>(null) }
    var participando by remember(comunidadeId) { mutableStateOf(false) }
    var receitasSalvas by remember { mutableStateOf(setOf<Long>()) }
    var membros by remember(comunidadeId) { mutableStateOf(emptyList<MembroComunidade>()) }
    var receitas by remember(comunidadeId) { mutableStateOf(emptyList<ConteudoRepository.Receita>()) }
    var usuarioIdLogado by remember { mutableStateOf(0L) }
    var mostrarDialogoDenuncia by remember { mutableStateOf(false) }
    var motivoDenuncia by remember { mutableStateOf("Conteúdo impróprio ou ofensivo") }
    var detalhesDenuncia by remember { mutableStateOf("") }
    var denunciaEnviada by remember { mutableStateOf(false) }

    LaunchedEffect(comunidadeId) {
        usuarioIdLogado = SessaoDataStore(context).obterIdUsuario()
        runCatching { ConteudoRepository.buscarComunidade(context, comunidadeId) }.onSuccess {
            comunidade = it
            participando = it.participando
        }
        runCatching { ConteudoRepository.listarReceitasComunidade(context, comunidadeId) }.onSuccess { lista ->
            receitas = lista
            receitasSalvas = lista.filter { it.salvou }.map { it.id }.toSet()
        }
        runCatching { ConteudoRepository.listarMembrosComunidade(context, comunidadeId) }.onSuccess { lista ->
            membros = lista.map { item ->
                MembroComunidade(
                    id = item.usuario.id,
                    nome = item.usuario.nome,
                    iniciais = item.usuario.nome.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() },
                    foto = item.usuario.foto,
                    funcao = if (item.usuario.id == comunidade?.criadorId) "Criador" else "Membro",
                    receitas = item.receitas,
                    cor = Color(0xFFC8E8DF),
                    moderador = item.usuario.id == comunidade?.criadorId
                )
            }
        }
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

                    if (!comunidade?.banner.isNullOrBlank()) {
                        AsyncImage(model = comunidade?.banner, contentDescription = comunidade?.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Image(painter = painterResource(R.drawable.banner_veganos_criativos), contentDescription = comunidade?.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }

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
                            text = comunidade?.nome.orEmpty(),
                            color = Color.White,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = "♟ ${comunidade?.membros ?: 0} membros   •   ▫ ${comunidade?.receitas ?: 0} receitas",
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
                        text = comunidade?.descricao.orEmpty(),
                        color = TextoSecundarioComunidade,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    if (comunidade?.criadorId == usuarioIdLogado && usuarioIdLogado > 0L) {
                        Text(
                            text = "Editar comunidade",
                            color = VerdeComunidade,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable(onClick = onEditarComunidade)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { mostrarDialogoDenuncia = true }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚑", color = Color(0xFF9AA2B1), fontSize = 25.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Denunciar", color = Color(0xFF9AA2B1), fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // MEMBROS DA COMUNIDADE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        membros.take(4).forEach { membro ->
                            Box(
                                modifier = Modifier.size(25.dp).clip(CircleShape).background(membro.cor).border(1.dp, Color.White, CircleShape).clickable { onAbrirPerfil(membro.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (membro.foto.isNotBlank()) {
                                    AsyncImage(model = membro.foto, contentDescription = membro.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                } else {
                                    Text(membro.iniciais, color = MarromComunidade, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "+${((comunidade?.membros ?: 0) - membros.take(4).size).coerceAtLeast(0)} outros membros",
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
                                scope.launch {
                                    runCatching { ConteudoRepository.alternarParticipacaoComunidade(context, comunidadeId, participando) }
                                        .onSuccess { participando = !participando }
                                }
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

                    ReceitaCard(
                        receitaId = receita.id,
                        imagem = R.drawable.pao_de_queijo_vegano,
                        imagemUrl = receita.foto,
                        titulo = receita.titulo,
                        categoria = receita.categoria,
                        tempo = receita.tempo,
                        dificuldade = receita.dificuldade,
                        autorNome = receita.usuarioNome,
                        autorFoto = receita.usuarioFoto,
                        autorId = receita.usuarioId,
                        onClick = onAbrirReceita,
                        onAutorClick = { if (receita.usuarioId > 0L && receita.usuarioId != 1L) onAbrirPerfil(receita.usuarioId) },
                        salvo = receitasSalvas.contains(receita.id),
                        onSalvar = {
                            scope.launch {
                                val salvo = receitasSalvas.contains(receita.id)
                                runCatching { ConteudoRepository.alternarSalvo(context, receita.id, salvo) }
                                    .onSuccess { receitasSalvas = if (salvo) receitasSalvas - receita.id else receitasSalvas + receita.id }
                            }
                        }
                    )
                }

            } else {

                items(
                    items = membros,
                    key = { membro -> membro.nome }
                ) { membro ->

                    MembroComunidadeItem(
                        membro = membro,
                        onClick = { onAbrirPerfil(membro.id) }
                    )
                }
            }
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

    if (mostrarDialogoDenuncia) {
        DialogoDenuncia(
            alvo = "comunidade",
            motivo = motivoDenuncia,
            onMotivoChange = { motivoDenuncia = it },
            detalhes = detalhesDenuncia,
            onDetalhesChange = { detalhesDenuncia = it.take(200) },
            enviado = denunciaEnviada,
            onEnviar = {
                scope.launch {
                    runCatching { ConteudoRepository.denunciarComunidade(context, comunidadeId, motivoDenuncia, detalhesDenuncia) }
                        .onSuccess { denunciaEnviada = true }
                        .onFailure { android.widget.Toast.makeText(context, it.message ?: "Não foi possível enviar a denúncia.", android.widget.Toast.LENGTH_LONG).show() }
                }
            },
            onFechar = {
                mostrarDialogoDenuncia = false
                motivoDenuncia = "Conteúdo impróprio ou ofensivo"
                detalhesDenuncia = ""
                denunciaEnviada = false
            }
        )
    }
}

@Composable
private fun MembroComunidadeItem(
    membro: MembroComunidade,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 5.dp)
            .clickable { onClick() },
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
                if (membro.foto.isNotBlank()) {
                    AsyncImage(model = membro.foto, contentDescription = membro.nome, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text(membro.iniciais, color = MarromComunidade, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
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