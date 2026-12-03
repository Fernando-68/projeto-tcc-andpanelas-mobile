package com.example.tccmobile.criar_receita

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.tccmobile.data.ConteudoRepository
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Cores ----------
private val Background = Color(0xFFF9F7F3)
private val Green = Color(0xFF8BC1A0)
private val Sand = Color(0xFFF5E1BD)
private val Brown = Color(0xFF4A2F23)
private val DarkButton = Color(0xFF4A3B30)
private val Red = Color(0xFFAB3040)
private val Border = Color(0xFF7A6A62)
private val BorderLight = Color(0xFFE6DFD8)
private val Hint = Color(0xFF9A918B)

// ---------- Modelo ----------
private data class PassoForm(
    val id: Int,
    val texto: String = "",
)

// ---------- Tela ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovaReceitaPreparoScreen(
    onClose: () -> Unit = {},
    onBack: () -> Unit = {},
    onPublish: (DadosReceitaEtapa3) -> Unit = {},
) {
    val context = LocalContext.current
    val passos = remember { mutableStateListOf(PassoForm(1)) }
    var nextId by remember { mutableIntStateOf(2) }

    var tagInput by remember { mutableStateOf("") }
    val tags = remember { mutableStateListOf<String>() }

    var comunidade by remember { mutableStateOf("Nenhuma") }
    var comunidades by remember { mutableStateOf(listOf("Nenhuma")) }

    LaunchedEffect(Unit) {
        runCatching {
            comunidades = listOf("Nenhuma") + ConteudoRepository.listarMinhasComunidades(context).map { it.nome }
        }
    }

    fun publicar() {
        val etapas = passos.map { it.texto.trim() }.filter { it.isNotBlank() }
        if (etapas.isNotEmpty()) onPublish(DadosReceitaEtapa3(etapas, tags.toList(), comunidade))
    }

    fun addTag() {
        val tag = tagInput.trim()
        if (tag.isNotEmpty() && tag !in tags) tags.add(tag)
        tagInput = ""
    }

    Scaffold(
        containerColor = Background,
        topBar = { TopBar(onClose = onClose) },
        bottomBar = { BottomBar() },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            StepIndicator(currentStep = 3, totalSteps = 3)
            Spacer(Modifier.height(24.dp))

            Text(
                "Modo de preparo",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Brown,
            )
            Spacer(Modifier.height(20.dp))

            // Passos
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                passos.toList().forEachIndexed { index, passo ->
                    key(passo.id) {
                        PassoRow(
                            numero = index + 1,
                            texto = passo.texto,
                            onTextoChange = { novo ->
                                val i = passos.indexOfFirst { it.id == passo.id }
                                if (i >= 0) passos[i] = passo.copy(texto = novo)
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AddDashedButton(
                text = "+ Adicionar passo",
                onClick = {
                    passos.add(PassoForm(id = nextId))
                    nextId++
                },
            )

            // Tags
            Spacer(Modifier.height(28.dp))
            FieldLabel("Tags (opcional)")
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SingleLineField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    placeholder = "Ex: bolo, cafe, facil...",
                    borderColor = BorderLight,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkButton)
                        .clickable(onClick = ::addTag),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(24.dp)) {
                        // TODO: ícone de "+" (branco)
                    }
                }
            }
            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tags.forEach { tag ->
                        Surface(
                            onClick = { tags.remove(tag) }, // toque remove a tag
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderLight),
                        ) {
                            Text(
                                "#$tag",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = Brown,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }

            // Comunidade
            Spacer(Modifier.height(24.dp))
            FieldLabel("Comunidade")
            DropdownField(
                value = comunidade,
                options = comunidades,
                onSelected = { comunidade = it },
            )

            // Ações
            Spacer(Modifier.height(36.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Border.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Border),
                ) {
                    Box(Modifier.size(18.dp)) {
                        // TODO: ícone de seta para a esquerda
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Voltar", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = ::publicar,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Color.White),
                ) {
                    Text("Publicar receita", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ---------- Passo ----------
@Composable
private fun PassoRow(
    numero: Int,
    texto: String,
    onTextoChange: (String) -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Green),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                numero.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                textAlign = TextAlign.Center,
            )
        }
        BasicTextField(
            value = texto,
            onValueChange = onTextoChange,
            textStyle = TextStyle(fontSize = 18.sp, color = Brown, lineHeight = 24.sp),
            cursorBrush = SolidColor(Green),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 92.dp)
                .background(Color.White, shape)
                .border(1.dp, BorderLight, shape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            decorationBox = { innerTextField ->
                Box {
                    if (texto.isEmpty()) {
                        Text("Descreva este passo...", color = Hint, fontSize = 18.sp)
                    }
                    innerTextField()
                }
            },
        )
    }
}

// ---------- Componentes ----------
@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = Brown,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun SingleLineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 18.sp, color = Brown),
        cursorBrush = SolidColor(Green),
        modifier = modifier
            .height(52.dp)
            .background(Color.White, shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 16.dp),
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(placeholder, color = Hint, fontSize = 18.sp, maxLines = 1)
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun AddDashedButton(text: String, onClick: () -> Unit) {
    val dashColor = Green
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Green, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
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
            border = BorderStroke(1.dp, Border),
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

// ---------- Top bar (sem botão "Próximo" na etapa final) ----------
@Composable
private fun TopBar(onClose: () -> Unit) {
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
                Text("Etapa 3 de 3", fontSize = 14.sp, color = Hint)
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

// ---------- Bottom bar ----------
@Composable
private fun BottomBar() {
    Box(Modifier.fillMaxWidth()) {
        Surface(color = Background, modifier = Modifier.fillMaxWidth()) {
            Column {
                HorizontalDivider(color = BorderLight)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BottomItem(Modifier.weight(1f), "Início") { /* TODO: ícone home */ }
                    BottomItem(Modifier.weight(1f), "Buscar") { /* TODO: ícone busca */ }
                    Spacer(Modifier.weight(0.8f)) // espaço do botão central
                    BottomItem(Modifier.weight(1.2f), "Comunidades") { /* TODO: ícone comunidades */ }
                    BottomItem(Modifier.weight(1f), "Geladeira") { /* TODO: ícone geladeira */ }
                }
            }
        }
        FloatingActionButton(
            onClick = { /* TODO: nova receita */ },
            shape = CircleShape,
            containerColor = Green,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-26).dp)
                .size(64.dp),
        ) {
            Box(Modifier.size(30.dp)) {
                // TODO: ícone de "+"
            }
        }
    }
}

@Composable
private fun BottomItem(
    modifier: Modifier,
    label: String,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(28.dp)) { icon() }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Hint, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NovaReceitaPreparoPreview() {
    MaterialTheme { NovaReceitaPreparoScreen() }
}