package com.example.tccmobile.criar_receita

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.example.tccmobile.data.ConteudoRepository
import com.example.tccmobile.data.ImagemRepository
import com.example.tccmobile.R
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.TelaNavegacao
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Cores ----------
private val Background = Color(0xFFF9F7F3)
private val Green = Color(0xFF8BC1A0)
private val Sand = Color(0xFFF5E1BD)
private val Brown = Color(0xFF4A2F23)
private val Orange = Color(0xFFE8A84C)
private val Border = Color(0xFF7A6A62)
private val BorderLight = Color(0xFFE6DFD8)
private val Hint = Color(0xFF9A918B)
private val Required = Color(0xFFD94F3D)

// ---------- Tela ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovaReceitaScreen(
    onClose: () -> Unit = {},
    onNext: (DadosReceitaEtapa1) -> Unit = {},
    dadosIniciais: DadosReceitaEtapa1? = null,
    onAbrirInicio: () -> Unit = {},
    onAbrirBusca: () -> Unit = {},
    onAbrirComunidades: () -> Unit = {},
    onAbrirGeladeira: () -> Unit = {},
    onAbrirChefinho: () -> Unit = {},
    onCriarReceita: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nome by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.titulo.orEmpty()) }
    var descricao by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.descricao.orEmpty()) }
    var categoria by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.categoria.orEmpty()) }
    var dificuldade by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.dificuldade.orEmpty()) }
    var custo by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.custo.orEmpty()) }
    var tempo by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.tempo.orEmpty()) }
    var porcoes by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.porcoes.orEmpty()) }
    var foto by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.foto.orEmpty()) }
    var video by remember(dadosIniciais) { mutableStateOf(dadosIniciais?.video.orEmpty()) }
    var porcoesOptions by remember { mutableStateOf(emptyList<String>()) }
    var enviandoVideo by remember { mutableStateOf(false) }
    var categorias by remember { mutableStateOf(emptyList<String>()) }
    var dificuldades by remember { mutableStateOf(emptyList<String>()) }
    var custos by remember { mutableStateOf(emptyList<String>()) }
    var enviandoFoto by remember { mutableStateOf(false) }
    val seletorFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            enviandoFoto = true
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Não foi possível ler a imagem.")
                ImagemRepository().enviarFoto(bytes)
            }.onSuccess { foto = it.take(2048) }
                .onFailure { Toast.makeText(context, it.message ?: "Falha ao enviar a imagem.", Toast.LENGTH_LONG).show() }
            enviandoFoto = false
        }
    }

    val seletorVideo = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            enviandoVideo = true
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Não foi possível ler o vídeo.")
                ImagemRepository().enviarVideo(bytes)
            }.onSuccess { video = it.take(2083) }
                .onFailure { Toast.makeText(context, it.message ?: "Falha ao enviar o vídeo.", Toast.LENGTH_LONG).show() }
            enviandoVideo = false
        }
    }

    LaunchedEffect(Unit) {
        runCatching { categorias = ConteudoRepository.carregarCategoriasReceita(context).map { it.nome } }
        runCatching { dificuldades = ConteudoRepository.carregarDificuldades(context).map { it.nome } }
        runCatching { custos = ConteudoRepository.carregarCustos(context).map { it.nome } }
        runCatching { porcoesOptions = ConteudoRepository.carregarPorcoes(context).map { it.nome } }
        if (categoria.isBlank()) categoria = categorias.firstOrNull().orEmpty()
        if (dificuldade.isBlank()) dificuldade = dificuldades.firstOrNull().orEmpty()
        if (custo.isBlank()) custo = custos.firstOrNull().orEmpty()
        porcoes = porcoesOptions.firstOrNull { it.equals(porcoes, true) }
            ?: porcoesOptions.firstOrNull { Regex("\\d+").find(it)?.value == Regex("\\d+").find(porcoes)?.value && Regex("\\d+").containsMatchIn(porcoes) }
            ?: porcoesOptions.firstOrNull().orEmpty()
    }

    fun avancar() {
        if (nome.isBlank() || descricao.isBlank() || categoria.isBlank() || dificuldade.isBlank() || custo.isBlank() || tempo.toIntOrNull()?.let { it in 1..720 } != true || porcoes !in porcoesOptions || foto.isBlank()) {
            Toast.makeText(context, "Preencha os campos e adicione uma foto da receita.", Toast.LENGTH_LONG).show()
            return
        }
        onNext(DadosReceitaEtapa1(nome.trim().take(50), descricao.trim().take(200), categoria, dificuldade, custo, tempo, porcoes, foto, video))
    }

    Scaffold(
        containerColor = Background,
        topBar = { NovaReceitaTopBar(onClose, ::avancar) },
        bottomBar = {
            BarraNavegacao(
                telaSelecionada = null,
                onInicioClick = onAbrirInicio,
                onBuscarClick = onAbrirBusca,
                onComunidadesClick = onAbrirComunidades,
                onGeladeiraClick = onAbrirGeladeira,
                onChefinhoClick = onAbrirChefinho,
                onCriarClick = onCriarReceita
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            StepIndicator(currentStep = 1, totalSteps = 3)
            Spacer(Modifier.height(24.dp))

            Text(
                "Informações da receita",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Brown,
            )
            Spacer(Modifier.height(20.dp))

            // Foto / vídeo
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MediaPicker(
                    modifier = Modifier.weight(1f),
                    label = when { enviandoFoto -> "Enviando imagem..."; foto.isNotBlank() -> "Foto adicionada"; else -> "Toque para adicionar foto" },
                    mediaUrl = foto,
                    defaultIconRes = R.drawable.camera,
                    defaultIconDesc = "Adicionar foto",
                    onClick = { seletorFoto.launch("image/*") }
                )
                MediaPicker(
                    modifier = Modifier.weight(1f),
                    label = when { enviandoVideo -> "Enviando vídeo..."; video.isNotBlank() -> "Vídeo adicionado"; else -> "Adicionar vídeo" },
                    mediaUrl = video,
                    defaultIconRes = R.drawable.icon_video,
                    defaultIconDesc = "Adicionar vídeo",
                    onClick = { seletorVideo.launch("video/*") }
                )
            }

            Spacer(Modifier.height(24.dp))
            FieldLabel("Nome da receita", required = true)
            AppTextField(
                value = nome,
                onValueChange = { nome = it.take(50) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))
            FieldLabel("Descrição")
            AppTextField(
                value = descricao,
                onValueChange = { descricao = it.take(200) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                placeholder = "Uma receita clássica, fofinha e muito fácil de fazer no café da tarde...",
                borderColor = BorderLight,
                singleLine = false,
            )

            Spacer(Modifier.height(24.dp))
            FieldLabel("Categoria")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                categorias.forEach { item ->
                    CategoryChip(
                        text = item,
                        selected = item == categoria,
                        onClick = { categoria = item },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Dificuldade")
                    DropdownField(
                        value = dificuldade,
                        options = dificuldades,
                        onSelected = { dificuldade = it },
                    )
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Custo")
                    DropdownField(
                        value = custo,
                        options = custos,
                        onSelected = { custo = it },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Tempo (min)")
                    AppTextField(
                        value = tempo,
                        onValueChange = { valor ->
                            val novoTempo = valor.filter(Char::isDigit).take(3)
                            if (novoTempo.isBlank() || novoTempo.toIntOrNull()?.let { it in 1..720 } == true) tempo = novoTempo
                        },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardType = KeyboardType.Number,
                    )
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Porções")
                    DropdownField(
                        value = porcoes,
                        options = porcoesOptions,
                        onSelected = { porcoes = it },
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = ::avancar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White),
            ) {
                Text("Próximo: Ingredientes", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(20.dp)) {
                    // TODO: ícone de seta para a direita
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ---------- Top bar ----------
@Composable
private fun NovaReceitaTopBar(onClose: () -> Unit, onNext: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clickable(onClick = onClose),
            ) {
                // TODO: ícone de fechar (X)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text("Nova Receita", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Brown)
                Text("Etapa 1 de 3", fontSize = 14.sp, color = Hint)
            }
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text("Próximo", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        repeat(totalSteps) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(if (index < currentStep) Green else Sand)
            )
        }
    }
}

// ---------- Componentes ----------
@Composable
private fun MediaPicker(
    modifier: Modifier,
    label: String,
    mediaUrl: String = "",
    defaultIconRes: Int,
    defaultIconDesc: String,
    onClick: () -> Unit
) {
    val dashColor = BorderLight
    Box(
        modifier = modifier
            .height(122.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .drawBehind {
                if (mediaUrl.isBlank()) {
                    drawRoundRect(
                        color = dashColor,
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
                        ),
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (mediaUrl.isNotBlank()) {
            AsyncImage(
                model = mediaUrl,
                contentDescription = label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(defaultIconRes),
                        contentDescription = label,
                        modifier = Modifier.size(24.dp),
                        colorFilter = ColorFilter.tint(Color.White)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(defaultIconRes),
                    contentDescription = defaultIconDesc,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label,
                    color = Hint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String, required: Boolean = false) {
    Row(Modifier.padding(bottom = 8.dp)) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Brown)
        if (required) {
            Text(" *", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Required)
        }
    }
}

@Composable
private fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    borderColor: Color = Border,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        textStyle = TextStyle(fontSize = 18.sp, color = Brown),
        placeholder = placeholder?.let { { Text(it, color = Hint, fontSize = 18.sp) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Green,
            unfocusedBorderColor = borderColor,
            cursorColor = Green,
        ),
    )
}

@Composable
private fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) Orange else Color.White,
        border = if (selected) null else BorderStroke(1.dp, BorderLight),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 30.dp, vertical = 14.dp),
            color = if (selected) Color.White else Brown,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
        )
    }
}

@Composable
private fun DropdownField(
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(value, fontSize = 18.sp, color = Brown, modifier = Modifier.weight(1f))
                Box(Modifier.size(24.dp)) {
                    // TODO: ícone de seta para baixo
                }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NovaReceitaPreview() {
    MaterialTheme { NovaReceitaScreen() }
}