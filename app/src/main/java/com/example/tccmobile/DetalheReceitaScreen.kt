
package com.example.tccmobile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tccmobile.data.ConteudoRepository
import kotlinx.coroutines.launch
import coil3.compose.AsyncImage
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.theme.PlayfairDisplay

private val FundoDetalhe = Color(0xFFFFFCF8)
private val MarromDetalhe = Color(0xFF38251A)
private val VerdeDetalhe = Color(0xFF72C5A8)
private val CinzaDetalhe = Color(0xFF9A887D)
private val BordaDetalhe = Color(0xFFEDE2D0)

@Composable
fun DetalheReceitaScreen(
    receitaId: Long,
    onVoltar: () -> Unit,
    onInicioClick: () -> Unit,
    onBuscarClick: () -> Unit,
    onComunidadesClick: () -> Unit,
    onGeladeiraClick: () -> Unit,
    onChefinhoClick: () -> Unit,
    onAbrirPerfil: (Long) -> Unit = {}
) {

    var abaSelecionada by remember {
        mutableStateOf("Ingredientes")
    }

    var curtida by remember {
        mutableStateOf(false)
    }

    var salva by remember {
        mutableStateOf(false)
    }

    var seguindo by remember {
        mutableStateOf(false)
    }

    var comentario by remember {
        mutableStateOf("")
    }

    var mostrarDialogoDenuncia by remember {
        mutableStateOf(false)
    }

    var denunciaEnviada by remember {
        mutableStateOf(false)
    }

    var motivoDenuncia by remember {
        mutableStateOf("Conteúdo impróprio ou ofensivo")
    }

    var detalhesDenuncia by remember {
        mutableStateOf("")
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var receita by remember(receitaId) { mutableStateOf<ConteudoRepository.Receita?>(null) }
    var erroCarregamento by remember(receitaId) { mutableStateOf("") }
    var quantidadeCurtidas by remember(receitaId) { mutableStateOf(0) }

    LaunchedEffect(receitaId) {
        receita = null
        erroCarregamento = ""
        runCatching { ConteudoRepository.buscarReceita(context, receitaId) }
            .onSuccess {
                receita = it
                curtida = it.curtiu
                salva = it.salvou
                quantidadeCurtidas = it.curtidas
                if (it.usuarioId > 0L) {
                    runCatching { ConteudoRepository.buscarUsuario(context, it.usuarioId) }
                        .onSuccess { seguindo = it.segue }
                }
            }
            .onFailure { erroCarregamento = it.message.orEmpty() }
    }

    val receitaAtual = receita

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoDetalhe)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // CONTEÚDO ROLÁVEL

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // IMAGEM PRINCIPAL

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {

                if (!receitaAtual?.foto.isNullOrBlank()) {
                    AsyncImage(
                        model = receitaAtual?.foto,
                        contentDescription = receitaAtual?.titulo,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.frango_ao_limao_siciliano),
                        contentDescription = receitaAtual?.titulo ?: "Receita",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // VOLTAR

                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(FundoDetalhe)
                        .clickable { onVoltar() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        color = MarromDetalhe,
                        fontSize = 34.sp,
                        modifier = Modifier.offset(y = (-3).dp)
                    )
                }

                // CATEGORIA

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF5B83D))
                        .padding(
                            horizontal = 14.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        text = receitaAtual?.categoria?.uppercase().orEmpty(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                // TÍTULO

                Text(
                    text = receitaAtual?.titulo ?: if (erroCarregamento.isNotBlank()) "Não foi possível carregar a receita" else "Carregando receita...",
                    color = MarromDetalhe,
                    fontFamily = PlayfairDisplay,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = receitaAtual?.descricao.orEmpty(),
                    color = CinzaDetalhe,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // AUTORA

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFEFD4))
                            .clickable { receitaAtual?.usuarioId?.takeIf { it > 0L }?.let(onAbrirPerfil) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!receitaAtual?.usuarioFoto.isNullOrBlank()) {
                            AsyncImage(
                                model = receitaAtual?.usuarioFoto,
                                contentDescription = receitaAtual?.usuarioNome,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = receitaAtual?.usuarioNome.orEmpty().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "U" },
                                color = Color(0xFFFFB52E),
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = receitaAtual?.usuarioNome.orEmpty(),
                            color = MarromDetalhe,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { receitaAtual?.usuarioId?.takeIf { it > 0L }?.let(onAbrirPerfil) }
                        )

                        Text(
                            text = if (seguindo) "Seguindo" else "+ Seguir",
                            color = VerdeDetalhe,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable {
                                val idUsuario = receitaAtual?.usuarioId ?: 0L
                                if (idUsuario > 0L) {
                                    scope.launch {
                                        runCatching { ConteudoRepository.alternarSeguir(context, idUsuario, seguindo) }
                                            .onSuccess { seguindo = !seguindo }
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "⚑ Denunciar",
                        color = CinzaDetalhe,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable {
                            mostrarDialogoDenuncia = true
                            denunciaEnviada = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // INFORMAÇÕES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    InformacaoReceita(
                        simbolo = "◷",
                        valor = receitaAtual?.tempo.orEmpty(),
                        legenda = "Tempo",
                        modifier = Modifier.weight(1f)
                    )

                    InformacaoReceita(
                        simbolo = "♨",
                        valor = receitaAtual?.dificuldade.orEmpty(),
                        legenda = "Dificuldade",
                        modifier = Modifier.weight(1f)
                    )

                    InformacaoReceita(
                        simbolo = "♡",
                        valor = receitaAtual?.custo.orEmpty(),
                        legenda = "Custo",
                        modifier = Modifier.weight(1f)
                    )

                    InformacaoReceita(
                        simbolo = "♧",
                        valor = receitaAtual?.porcoes.orEmpty(),
                        legenda = "Porções",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // ETIQUETAS

                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    receitaAtual?.tags.orEmpty().take(4).forEach { EtiquetaReceita(it) }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // AÇÕES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    AcaoReceita(
                        texto = (quantidadeCurtidas + if (curtida == (receitaAtual?.curtiu ?: false)) 0 else if (curtida) 1 else -1).coerceAtLeast(0).toString(),
                        simbolo = if (curtida) "♥" else "♡",
                        modifier = Modifier.weight(1f),
                        selecionada = curtida,
                        onClick = {
                            val novoEstado = !curtida
                            scope.launch {
                                runCatching { ConteudoRepository.alternarCurtida(context, receitaId, curtida) }
                                    .onSuccess { curtida = novoEstado }
                            }
                        }
                    )

                    AcaoReceita(
                        texto = if (salva) "Salvo" else "Salvar",
                        simbolo = "▣",
                        modifier = Modifier.weight(1f),
                        selecionada = salva,
                        onClick = {
                            val novoEstado = !salva
                            scope.launch {
                                runCatching { ConteudoRepository.alternarSalvo(context, receitaId, salva) }
                                    .onSuccess { salva = novoEstado }
                            }
                        }
                    )

                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(VerdeDetalhe)
                            .clickable {
                                scope.launch { runCatching { ConteudoRepository.adicionarReceitaLista(context, receitaId) } }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+ Adicionar",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // VÍDEO

                Text(
                    text = "Vídeo de passo a passo",
                    color = MarromDetalhe,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                VideoReceita()

                Spacer(modifier = Modifier.height(22.dp))

                // ABAS INGREDIENTES / PREPARO

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = BordaDetalhe,
                            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                ) {

                    AbaDetalheReceita(
                        texto = "Ingredientes",
                        selecionada = abaSelecionada == "Ingredientes",
                        modifier = Modifier.weight(1f)
                    ) {
                        abaSelecionada = "Ingredientes"
                    }

                    AbaDetalheReceita(
                        texto = "Modo De Preparo",
                        selecionada = abaSelecionada == "Modo de Preparo",
                        modifier = Modifier.weight(1f)
                    ) {
                        abaSelecionada = "Modo de Preparo"
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (abaSelecionada == "Ingredientes") {

                    receitaAtual?.ingredientes.orEmpty().forEach { ingrediente ->
                        IngredienteReceita(
                            ingrediente.nome,
                            listOf(ingrediente.quantidade, ingrediente.unidade).filter { it.isNotBlank() }.joinToString(" ")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VerdeDetalhe)
                            .clickable {
                                scope.launch { runCatching { ConteudoRepository.adicionarReceitaLista(context, receitaId) } }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Adicionar tudo à lista de compras",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                } else {

                    val etapas = receitaAtual?.etapas.orEmpty()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        etapas.forEachIndexed { indice, etapa ->
                            CardPassoPreparo(
                                numero = indice + 1,
                                descricao = etapa
                            )
                        }
                    }
                }


                Spacer(modifier = Modifier.height(24.dp))

                // COMENTÁRIOS

                Text(
                    text = "Comentários (${receitaAtual?.comentarios?.size ?: 0})",
                    color = MarromDetalhe,
                    fontFamily = PlayfairDisplay,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(VerdeDetalhe)
                            .clickable {
                                if (comentario.isNotBlank()) {
                                    scope.launch {
                                        runCatching { ConteudoRepository.comentarReceita(context, receitaId, comentario) }
                                            .onSuccess {
                                                comentario = ""
                                                receita = runCatching { ConteudoRepository.buscarReceita(context, receitaId) }.getOrNull()
                                                quantidadeCurtidas = receita?.curtidas ?: quantidadeCurtidas
                                            }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "➤",
                            color = Color.White
                        )
                    }

                    androidx.compose.material3.OutlinedTextField(
                        value = comentario,
                        onValueChange = { comentario = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text("Escreva um comentário...")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                receitaAtual?.comentarios.orEmpty().forEach { item ->
                    ComentarioReceita(
                        iniciais = item.nome.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() },
                        foto = item.foto,
                        usuario = item.nome,
                        texto = item.texto,
                        onAbrirPerfil = { item.usuarioId.takeIf { it > 0L }?.let(onAbrirPerfil) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // NAVEGAÇÃO INFERIOR FIXA

        BarraNavegacao(
            telaSelecionada = null,
            onInicioClick = onInicioClick,
            onBuscarClick = onBuscarClick,
            onComunidadesClick = onComunidadesClick,
            onGeladeiraClick = onGeladeiraClick,
            onChefinhoClick = onChefinhoClick
        )
    }

    if (mostrarDialogoDenuncia) {
        DialogoDenuncia(
            motivo = motivoDenuncia,
            onMotivoChange = { motivoDenuncia = it },
            detalhes = detalhesDenuncia,
            onDetalhesChange = { detalhesDenuncia = it },
            enviado = denunciaEnviada,
            onEnviar = {
                denunciaEnviada = true
            },
            onFechar = {
                mostrarDialogoDenuncia = false
                detalhesDenuncia = ""
                motivoDenuncia = "Conteúdo impróprio ou ofensivo"
            }
        )
    }
}

// INFORMAÇÕES DA RECEITA

@Composable
private fun InformacaoReceita(
    simbolo: String,
    valor: String,
    legenda: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .height(76.dp)
            .border(1.dp, BordaDetalhe, RoundedCornerShape(13.dp))
            .padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = simbolo,
            color = VerdeDetalhe,
            fontSize = 19.sp
        )

        Text(
            text = valor,
            color = MarromDetalhe,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = legenda,
            color = CinzaDetalhe,
            fontSize = 10.sp
        )
    }
}

// ETIQUETAS

@Composable
private fun EtiquetaReceita(texto: String) {

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFFE8DDC8))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = texto,
            color = MarromDetalhe,
            fontSize = 11.sp
        )
    }
}

// BOTÕES DE AÇÃO

@Composable
private fun AcaoReceita(
    texto: String,
    simbolo: String,
    modifier: Modifier = Modifier,
    selecionada: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, BordaDetalhe, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 5.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = simbolo,
            color = if (selecionada) VerdeDetalhe else CinzaDetalhe,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.width(5.dp))

        Text(
            text = texto,
            color = MarromDetalhe,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

// ABAS DE CONTEÚDO

@Composable
private fun AbaDetalheReceita(
    texto: String,
    selecionada: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Box(
        modifier = modifier
            .height(44.dp)
            .background(
                if (selecionada) MarromDetalhe else FundoDetalhe
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = texto,
            color = if (selecionada) Color.White else CinzaDetalhe,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// INGREDIENTES

@Composable
private fun IngredienteReceita(
    nome: String,
    quantidade: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .border(1.dp, BordaDetalhe, RoundedCornerShape(10.dp))
            .background(Color.White, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = nome,
            color = MarromDetalhe,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = quantidade,
            color = VerdeDetalhe,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ETAPAS DO PREPARO

@Composable
private fun EtapaPreparoReceita(
    numero: Int,
    texto: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(VerdeDetalhe),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numero.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = texto,
            color = MarromDetalhe,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

// COMENTÁRIOS

@Composable
private fun ComentarioReceita(
    iniciais: String,
    foto: String = "",
    usuario: String,
    texto: String,
    onAbrirPerfil: () -> Unit = {}
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFEBD0))
                .clickable { onAbrirPerfil() },
            contentAlignment = Alignment.Center
        ) {
            if (foto.isNotBlank()) {
                AsyncImage(model = foto, contentDescription = usuario, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
            } else {
                Text(text = iniciais, color = Color(0xFFE66A25), fontSize = 14.sp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .border(
                    1.dp,
                    BordaDetalhe,
                    RoundedCornerShape(14.dp)
                )
                .background(Color.White, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {

            Text(
                text = usuario,
                color = VerdeDetalhe,
                fontSize = 12.sp,
                modifier = Modifier.clickable { onAbrirPerfil() }
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = texto,
                color = MarromDetalhe,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ÍCONE EDITAR
                Image(
                    painter = painterResource(R.drawable.lapis_editar),
                    contentDescription = "Editar comentário",
                    modifier = Modifier.size(18.dp)
                )

                // ÍCONE EXCLUIR
                Image(
                    painter = painterResource(R.drawable.excluir),
                    contentDescription = "Excluir comentário",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// PLAYER DO YOUTUBE



@Composable
private fun VideoReceita() {

    val contexto = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable {

                val enderecoVideo =
                    "https://www.youtube.com/watch?v=9zPc5lVEIQA"

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(enderecoVideo)
                )

                contexto.startActivity(intent)
            }
    ) {

        // IMAGEM DE CAPA

        Image(
            painter = painterResource(
                R.drawable.frango_ao_limao_siciliano
            ),
            contentDescription = "Assistir vídeo da receita",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // SOBREPOSIÇÃO ESCURA

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(alpha = 0.30f)
                )
        )

        // BOTÃO DE REPRODUÇÃO

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(62.dp)
                .background(
                    VerdeDetalhe,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {

            Canvas(
                modifier = Modifier
                    .size(25.dp)
            ) {
                val caminho = Path().apply {
                    moveTo(size.width * 0.20f, 0f)
                    lineTo(size.width * 0.20f, size.height)
                    lineTo(size.width, size.height / 2f)
                    close()
                }

                drawPath(
                    path = caminho,
                    color = Color.White
                )
            }
        }

        // INDICAÇÃO

        Text(
            text = "Assistir no YouTube",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun CardPassoPreparo(
    numero: Int,
    descricao: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = Color(0xFFE8DCC9),
                shape = RoundedCornerShape(13.dp)
            )
            .background(
                color = Color.White,
                shape = RoundedCornerShape(13.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    color = VerdeDetalhe,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numero.toString(),
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = descricao,
            color = Color(0xFF38251A),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            modifier = Modifier.weight(1f)
        )
    }
}


@Composable
private fun DialogoDenuncia(
    motivo: String,
    onMotivoChange: (String) -> Unit,
    detalhes: String,
    onDetalhesChange: (String) -> Unit,
    enviado: Boolean,
    onEnviar: () -> Unit,
    onFechar: () -> Unit
) {
    val motivos = listOf(
        "Conteúdo impróprio ou ofensivo",
        "Spam ou propaganda indesejada",
        "Não tem relação com culinária",
        "Violação de direitos autorais",
        "Outro motivo"
    )

    Dialog(
        onDismissRequest = onFechar,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(
                    1.dp,
                    BordaDetalhe,
                    RoundedCornerShape(18.dp)
                )
                .padding(18.dp)
        ) {

            // CABEÇALHO

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (enviado) "Denúncia enviada" else "Denunciar Publicação",
                    color = MarromDetalhe,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(FundoDetalhe)
                        .clickable { onFechar() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×",
                        color = CinzaDetalhe,
                        fontSize = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (enviado) {

                // CONFIRMAÇÃO DE ENVIO

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .background(
                                Color(0xFFE5F4EE),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            color = VerdeDetalhe,
                            fontSize = 34.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Denúncia Enviada!",
                        color = MarromDetalhe,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Obrigado por nos ajudar a manter a comunidade do Panelas limpa e segura para todos. Analisaremos seu reporte em breve.",
                        color = CinzaDetalhe,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(VerdeDetalhe)
                            .clickable { onFechar() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Entendi",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

            } else {

                // FORMULÁRIO DE DENÚNCIA

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "QUAL O MOTIVO DA DENÚNCIA?",
                        color = CinzaDetalhe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    motivos.forEach { opcao ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMotivoChange(opcao)
                                }
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(21.dp)
                                    .border(
                                        width = 1.8.dp,
                                        color = if (motivo == opcao)
                                            VerdeDetalhe
                                        else
                                            BordaDetalhe,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (motivo == opcao) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(
                                                VerdeDetalhe,
                                                CircleShape
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(11.dp))

                            Text(
                                text = opcao,
                                color = MarromDetalhe,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Detalhes adicionais (opcional)",
                        color = CinzaDetalhe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    androidx.compose.material3.OutlinedTextField(
                        value = detalhes,
                        onValueChange = onDetalhesChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Escreva aqui mais informações sobre a denúncia...",
                                fontSize = 12.sp,
                                color = CinzaDetalhe
                            )
                        },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Nossa equipe poderá analisar esta denúncia para garantir que as diretrizes da comunidade sejam mantidas.",
                        color = CinzaDetalhe,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // BOTÕES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .border(
                                1.dp,
                                BordaDetalhe,
                                RoundedCornerShape(10.dp)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onFechar() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cancelar",
                            color = CinzaDetalhe,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFD71930))
                            .clickable { onEnviar() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Enviar denúncia",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
