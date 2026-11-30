package com.example.tccmobile.chefinho

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tccmobile.R
import com.example.tccmobile.chefinho.viewmodel.ChefinhoViewModel
import com.example.tccmobile.data.ConversaChefinho
import com.example.tccmobile.data.MensagemChefinho
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.TelaNavegacao
import com.example.tccmobile.ui.theme.PlayfairDisplay

private val MarromChefinho = Color(0xFF4A3426)
private val FundoChefinho = Color(0xFFFAF8F4)
private val VerdeChefinho = Color(0xFF8BC5A8)
private val VerdeClaroChefinho = Color(0xFFD5EBE0)
private val BordaChefinho = Color(0xFFF3DDB8)
private val CinzaChefinho = Color(0xFFA39A92)
private val AmareloChefinho = Color(0xFFF2C46D)
private val VermelhoOffline = Color(0xFFE45A5A)

@Composable
fun ChefinhoScreen(
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirReceita: (Long) -> Unit,
    viewModel: ChefinhoViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val listaMensagens = rememberLazyListState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var conversaParaExcluir by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        viewModel.carregar(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.verificarStatus()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            // Ao sair desta tela, a próxima entrada começa com a mensagem de boas-vindas.
            viewModel.reiniciarChat()
        }
    }

    LaunchedEffect(estado.conversas, estado.excluindoConversa) {
        val idPendente = conversaParaExcluir
        if (idPendente != null &&
            estado.excluindoConversa == null &&
            estado.conversas.none { it.id == idPendente }
        ) {
            conversaParaExcluir = null
        }
    }

    LaunchedEffect(estado.mensagens.size) {
        if (estado.mensagens.isNotEmpty() && !estado.conversasAbertas) {
            listaMensagens.animateScrollToItem(estado.mensagens.lastIndex)
        }
    }

    if (conversaParaExcluir != null) {
        val idSelecionado = conversaParaExcluir!!
        val excluindo = estado.excluindoConversa == idSelecionado

        AlertDialog(
            onDismissRequest = {
                if (!excluindo) conversaParaExcluir = null
            },
            title = {
                Text(
                    text = "Excluir conversa?",
                    color = MarromChefinho,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Esta conversa será excluída do histórico da sua conta. Essa ação não pode ser desfeita.",
                        color = MarromChefinho
                    )
                    if (!estado.erro.isNullOrBlank()) {
                        Text(
                            text = estado.erro.orEmpty(),
                            color = VermelhoOffline,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !excluindo,
                    onClick = {
                        viewModel.excluirConversa(idSelecionado, context)
                    }
                ) {
                    Text(
                        text = if (excluindo) "Excluindo..." else "Excluir",
                        color = VermelhoOffline
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !excluindo,
                    onClick = { conversaParaExcluir = null }
                ) {
                    Text("Cancelar", color = MarromChefinho)
                }
            },
            containerColor = Color.White
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoChefinho)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MarromChefinho)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.chefinho),
                contentDescription = "Chefinho",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(AmareloChefinho),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chefinho IA",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Assistente culinário IA",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }

            val corStatus = if (estado.agenteOnline) VerdeChefinho else VermelhoOffline
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(corStatus, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (estado.agenteOnline) "Online" else "Offline",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .clickable { viewModel.alternarConversas() }
                .padding(horizontal = 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Conversas recentes",
                color = MarromChefinho,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (estado.conversasAbertas) {
                    Icons.Filled.KeyboardArrowDown
                } else {
                    Icons.Filled.KeyboardArrowRight
                },
                contentDescription = null,
                tint = CinzaChefinho
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BordaChefinho)
        )

        if (!estado.conversasAbertas && estado.conversaAtualId != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.novaConversa() }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "+ Nova conversa",
                    color = VerdeChefinho,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (estado.conversasAbertas) {
            if (!estado.erroHistorico.isNullOrBlank()) {
                Text(
                    text = "Não foi possível atualizar o histórico do servidor. Exibindo as conversas disponíveis neste aparelho. ${estado.erroHistorico}",
                    color = VermelhoOffline,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                if (estado.carregandoConversas && estado.conversas.isEmpty()) {
                    item {
                        Text(
                            text = "Carregando conversas...",
                            color = CinzaChefinho,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else if (estado.conversas.isEmpty()) {
                    item {
                        Text(
                            text = "Nenhuma conversa encontrada.",
                            color = CinzaChefinho,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    items(estado.conversas, key = { it.id }) { conversa ->
                        ItemConversaChefinho(
                            conversa = conversa,
                            menuAberto = estado.conversaComMenu == conversa.id,
                            onAbrirMenu = { viewModel.alternarMenuConversa(conversa.id) },
                            onFecharMenu = viewModel::fecharMenuConversa,
                            onSelecionar = { viewModel.abrirConversa(conversa.id, context) },
                            onExcluir = { conversaParaExcluir = conversa.id }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listaMensagens,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(estado.mensagens, key = { it.id }) { mensagem ->
                    BalaoChefinho(mensagem = mensagem, onAbrirReceita = onAbrirReceita)
                }
                if (estado.digitando) {
                    item {
                        Text(
                            text = "Chefinho está digitando...",
                            color = CinzaChefinho,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        if (!estado.erro.isNullOrBlank()) {
            Text(
                text = estado.erro.orEmpty(),
                color = VermelhoOffline,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(1.dp, BordaChefinho, RoundedCornerShape(28.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = estado.texto,
                    onValueChange = viewModel::alterarTexto,
                    enabled = !estado.digitando,
                    singleLine = true,
                    textStyle = TextStyle(color = MarromChefinho, fontSize = 16.sp),
                    cursorBrush = SolidColor(VerdeChefinho),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = { viewModel.enviarMensagem(estado.texto, context) }
                    ),
                    decorationBox = { campo ->
                        if (estado.texto.isEmpty()) {
                            Text(
                                text = "Pergunte algo para o Chefinho...",
                                color = CinzaChefinho,
                                fontSize = 16.sp
                            )
                        }
                        campo()
                    }
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (estado.texto.isBlank() || estado.digitando) VerdeClaroChefinho
                        else VerdeChefinho
                    )
                    .clickable(enabled = estado.texto.isNotBlank() && !estado.digitando) {
                        viewModel.enviarMensagem(estado.texto, context)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "→", color = Color.White, fontSize = 22.sp)
            }
        }

        BarraNavegacao(
            telaSelecionada = TelaNavegacao.CHEFINHO,
            onInicioClick = onAbrirInicio,
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = onAbrirComunidades,
            onGeladeiraClick = onAbrirGeladeira,
            onChefinhoClick = {}
        )
    }
}

@Composable
private fun BalaoChefinho(
    mensagem: MensagemChefinho,
    onAbrirReceita: (Long) -> Unit
) {
    if (mensagem.doUsuario) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = mensagem.texto,
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                    .background(VerdeChefinho)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    } else {
        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(R.drawable.chefinho),
                contentDescription = "Chefinho",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AmareloChefinho),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(
                    text = mensagem.texto,
                    color = MarromChefinho,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                        .background(Color.White)
                        .border(1.dp, BordaChefinho, RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                        .padding(16.dp)
                )

                mensagem.receita?.let { receita ->
                    Column(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, BordaChefinho, RoundedCornerShape(16.dp))
                    ) {
                        Image(
                            painter = painterResource(receita.imagem),
                            contentDescription = receita.titulo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentScale = ContentScale.Crop
                        )

                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = receita.titulo,
                                color = MarromChefinho,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = PlayfairDisplay
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row {
                                Text(text = receita.tempo, color = CinzaChefinho, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = receita.dificuldade, color = VerdeChefinho, fontSize = 14.sp)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VerdeChefinho)
                                    .clickable { onAbrirReceita(receita.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ver receita completa",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemConversaChefinho(
    conversa: ConversaChefinho,
    menuAberto: Boolean,
    onAbrirMenu: () -> Unit,
    onFecharMenu: () -> Unit,
    onSelecionar: () -> Unit,
    onExcluir: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = conversa.titulo,
                color = MarromChefinho,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSelecionar)
                    .padding(horizontal = 8.dp, vertical = 16.dp)
            )

            Box {
                IconButton(
                    onClick = onAbrirMenu,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Opções da conversa ${conversa.titulo}",
                        tint = CinzaChefinho
                    )
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = onFecharMenu
                ) {
                    DropdownMenuItem(
                        text = { Text("Excluir", color = VermelhoOffline) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = null,
                                tint = VermelhoOffline
                            )
                        },
                        onClick = {
                            onFecharMenu()
                            onExcluir()
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BordaChefinho)
        )
    }
}
