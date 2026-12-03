package com.example.tccmobile

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import android.widget.Toast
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.tccmobile.data.ConteudoRepository
import com.example.tccmobile.data.SessaoDataStore
import kotlinx.coroutines.launch
import coil3.compose.AsyncImage
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.DialogoDenuncia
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
    onCriarReceita: () -> Unit = {},
    onAbrirPerfil: (Long) -> Unit = {},
    onEditarReceita: (Long) -> Unit = {}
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
    var usuarioLogadoId by remember { mutableStateOf(0L) }
    var comentarioEmEdicao by remember { mutableStateOf<ConteudoRepository.Comentario?>(null) }
    var textoComentarioEditado by remember { mutableStateOf("") }
    var comentarioParaExcluir by remember { mutableStateOf<ConteudoRepository.Comentario?>(null) }
    var confirmarExclusaoReceita by remember { mutableStateOf(false) }
    var enviandoDenuncia by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var receita by remember(receitaId) { mutableStateOf<ConteudoRepository.Receita?>(null) }
    var erroCarregamento by remember(receitaId) { mutableStateOf("") }
    var quantidadeCurtidas by remember(receitaId) { mutableStateOf(0) }

    LaunchedEffect(receitaId) {
        usuarioLogadoId = SessaoDataStore(context).obterIdUsuario()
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
                            .clickable { receitaAtual?.usuarioId?.takeIf { it > 0L && it != 1L }?.let(onAbrirPerfil) },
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
                            modifier = Modifier.clickable {
                                receitaAtual?.usuarioId?.takeIf { it > 0L && it != 1L }?.let(onAbrirPerfil)
                            }
                        )

                        if (receitaAtual?.usuarioId != usuarioLogadoId && receitaAtual?.usuarioId != 1L) {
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
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (receitaAtual?.usuarioId == usuarioLogadoId && usuarioLogadoId > 0L) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Editar Receita",
                                color = VerdeDetalhe,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable { onEditarReceita(receitaId) }
                            )
                            Text(
                                text = "Excluir Receita",
                                color = Color(0xFFB3261E),
                                fontSize = 12.sp,
                                modifier = Modifier.clickable { confirmarExclusaoReceita = true }
                            )
                        }
                    } else if (receitaAtual?.usuarioId != 1L) {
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
                }

                Spacer(modifier = Modifier.height(18.dp))

                // INFORMAÇÕES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    InformacaoReceita(
                        icone = R.drawable.relogio_receita,
                        valor = receitaAtual?.tempo.orEmpty(),
                        legenda = "Tempo",
                        modifier = Modifier.weight(1f)
                    )

                    InformacaoReceita(
                        icone = R.drawable.cafe_img,
                        valor = receitaAtual?.dificuldade.orEmpty(),
                        legenda = "Dificuldade",
                        modifier = Modifier.weight(1f)
                    )

                    InformacaoReceita(
                        icone = R.drawable.like_receita,
                        valor = receitaAtual?.custo.orEmpty(),
                        legenda = "Custo",
                        modifier = Modifier.weight(1f)
                    )

                    InformacaoReceita(
                        icone = R.drawable.porcao_img,
                        valor = receitaAtual?.porcoes.orEmpty(),
                        legenda = "Porções",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // ETIQUETAS

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    receitaAtual?.tags.orEmpty().chunked(4).forEach { grupo ->
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            grupo.forEach { tag -> EtiquetaReceita(if (tag.startsWith("#")) tag else "#$tag") }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // AÇÕES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    AcaoReceita(
                        texto = (quantidadeCurtidas + if (curtida == (receitaAtual?.curtiu ?: false)) 0 else if (curtida) 1 else -1).coerceAtLeast(0).toString(),
                        icone = R.drawable.heart,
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
                        icone = R.drawable.icone_salvar,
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

                if (!receitaAtual?.video.isNullOrBlank()) {
                    Text(
                        text = "Vídeo de passo a passo",
                        color = MarromDetalhe,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    VideoReceita(receitaAtual?.video.orEmpty())
                    Spacer(modifier = Modifier.height(22.dp))
                }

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
                        modifier = Modifier.weight(1f),
                        cantos = RoundedCornerShape(topStart = 12.dp)
                    ) {
                        abaSelecionada = "Ingredientes"
                    }

                    AbaDetalheReceita(
                        texto = "Modo De Preparo",
                        selecionada = abaSelecionada == "Modo de Preparo",
                        modifier = Modifier.weight(1f),
                        cantos = RoundedCornerShape(topEnd = 12.dp)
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
                        onValueChange = { comentario = it.take(250) },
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
                        podeEditar = item.usuarioId == usuarioLogadoId && item.id > 0L,
                        onAbrirPerfil = { item.usuarioId.takeIf { it > 0L }?.let(onAbrirPerfil) },
                        onEditar = {
                            comentarioEmEdicao = item
                            textoComentarioEditado = item.texto
                        },
                        onExcluir = { comentarioParaExcluir = item }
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
            onChefinhoClick = onChefinhoClick,
            onCriarClick = onCriarReceita
        )
    }

    if (mostrarDialogoDenuncia) {
        DialogoDenuncia(
            alvo = "receita",
            motivo = motivoDenuncia,
            onMotivoChange = { motivoDenuncia = it },
            detalhes = detalhesDenuncia,
            onDetalhesChange = { detalhesDenuncia = it.take(200) },
            enviado = denunciaEnviada,
            onEnviar = {
                if (!enviandoDenuncia) scope.launch {
                    enviandoDenuncia = true
                    runCatching { ConteudoRepository.denunciarReceita(context, receitaId, motivoDenuncia, detalhesDenuncia) }
                        .onSuccess { denunciaEnviada = true }
                    enviandoDenuncia = false
                }
            },
            onFechar = {
                mostrarDialogoDenuncia = false
                detalhesDenuncia = ""
                motivoDenuncia = "Conteúdo impróprio ou ofensivo"
            }
        )
    }

    comentarioEmEdicao?.let { item ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { comentarioEmEdicao = null },
            title = { Text("Editar comentário") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = textoComentarioEditado,
                    onValueChange = { textoComentarioEditado = it.take(250) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    scope.launch {
                        runCatching { ConteudoRepository.editarComentario(context, item.id, textoComentarioEditado) }
                            .onSuccess {
                                receita = runCatching { ConteudoRepository.buscarReceita(context, receitaId) }.getOrNull()
                                comentarioEmEdicao = null
                            }
                    }
                }) { Text("Salvar") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { comentarioEmEdicao = null }) { Text("Cancelar") }
            }
        )
    }

    comentarioParaExcluir?.let { item ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { comentarioParaExcluir = null },
            title = { Text("Excluir comentário?") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    scope.launch {
                        runCatching { ConteudoRepository.excluirComentario(context, item.id) }
                            .onSuccess {
                                receita = runCatching { ConteudoRepository.buscarReceita(context, receitaId) }.getOrNull()
                                comentarioParaExcluir = null
                            }
                    }
                }) { Text("Excluir") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { comentarioParaExcluir = null }) { Text("Cancelar") }
            }
        )
    }

    if (confirmarExclusaoReceita) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmarExclusaoReceita = false },
            title = { Text("Excluir receita?") },
            text = { Text("Esta ação não poderá ser desfeita.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    scope.launch {
                        runCatching { ConteudoRepository.excluirReceita(context, receitaId) }
                            .onSuccess { onVoltar() }
                            .onFailure { Toast.makeText(context, it.message ?: "Não foi possível excluir a receita.", Toast.LENGTH_LONG).show() }
                        confirmarExclusaoReceita = false
                    }
                }) { Text("Excluir") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmarExclusaoReceita = false }) { Text("Cancelar") }
            }
        )
    }
}

// INFORMAÇÕES DA RECEITA

@Composable
private fun InformacaoReceita(
    icone: Int,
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

        Image(
            painter = painterResource(icone),
            contentDescription = legenda,
            modifier = Modifier.size(22.dp),
            colorFilter = ColorFilter.tint(VerdeDetalhe)
        )

        Spacer(modifier = Modifier.height(4.dp))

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
    icone: Int,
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

        Image(
            painter = painterResource(icone),
            contentDescription = when (icone) {
                R.drawable.heart -> "Curtir receita"
                else -> if (selecionada) "Remover dos salvos" else "Salvar receita"
            },
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(
                when (icone) {
                    R.drawable.heart -> if (selecionada) Color(0xFFE45B66) else CinzaDetalhe
                    else -> if (selecionada) VerdeDetalhe else MarromDetalhe
                }
            )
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
    cantos: RoundedCornerShape,
    onClick: () -> Unit
) {

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(cantos)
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
            .clip(RoundedCornerShape(10.dp))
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
    podeEditar: Boolean = false,
    onAbrirPerfil: () -> Unit = {},
    onEditar: () -> Unit = {},
    onExcluir: () -> Unit = {}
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

            if (podeEditar) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.lapis_editar),
                        contentDescription = "Editar comentário",
                        modifier = Modifier.size(18.dp).clickable(onClick = onEditar)
                    )
                    Image(
                        painter = painterResource(R.drawable.excluir),
                        contentDescription = "Excluir comentário",
                        modifier = Modifier.size(18.dp).clickable(onClick = onExcluir)
                    )
                }
            }
        }
    }
}

// PLAYER DO YOUTUBE



@Composable
private fun VideoReceita(url: String) {
    val context = LocalContext.current
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { contexto ->
            VideoView(contexto).apply {
                val controller = MediaController(contexto)
                controller.setAnchorView(this)
                setMediaController(controller)
                tag = url
                setVideoURI(Uri.parse(url))
            }
        },
        update = { video ->
            if (video.tag != url) {
                video.tag = url
                video.setVideoURI(Uri.parse(url))
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(13.dp))
    )
}

@Composable
private fun CardPassoPreparo(
    numero: Int,
    descricao: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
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
