package com.example.tccmobile.criar_receita

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import com.example.tccmobile.data.ConteudoRepository
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Cores ----------
private val Background = Color(0xFFF9F7F3)
private val Green = Color(0xFF8BC1A0)
private val Sand = Color(0xFFF5E1BD)
private val Brown = Color(0xFF4A2F23)
private val Border = Color(0xFF7A6A62)
private val BorderLight = Color(0xFFE6DFD8)
private val Hint = Color(0xFF9A918B)

// ---------- Modelo ----------
private data class IngredienteForm(
    val id: Int,
    val nome: String = "",
    val unidade: String = "",
    val quantidade: String = "",
)

// ---------- Tela ----------
@Composable
fun NovaReceitaIngredientesScreen(
    onClose: () -> Unit = {},
    onBack: () -> Unit = {},
    onNext: (List<IngredienteReceitaForm>) -> Unit = {},
) {
    val ingredientes = remember { mutableStateListOf<IngredienteForm>() }
    var nextId by remember { mutableIntStateOf(1) }
    val context = LocalContext.current
    var unidades by remember { mutableStateOf(emptyList<String>()) }

    LaunchedEffect(Unit) {
        runCatching { unidades = ConteudoRepository.carregarUnidades(context).map { it.nome } }
    }
    fun avancar() {
        val preenchidos = ingredientes.filter { it.nome.isNotBlank() && it.unidade.isNotBlank() && it.quantidade.isNotBlank() }
        if (preenchidos.isNotEmpty()) onNext(preenchidos.map { IngredienteReceitaForm(it.nome.trim(), it.unidade.trim(), it.quantidade.trim()) })
    }

    Scaffold(
        containerColor = Background,
        topBar = { TopBar(onClose = onClose, onNext = ::avancar) },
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
            StepIndicator(currentStep = 2, totalSteps = 3)
            Spacer(Modifier.height(24.dp))

            Text(
                "Ingredientes",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Brown,
            )
            Spacer(Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ingredientes.toList().forEach { item ->
                    key(item.id) {
                        IngredienteRow(
                            item = item,
                            onChange = { updated ->
                                val index = ingredientes.indexOfFirst { it.id == updated.id }
                                if (index >= 0) ingredientes[index] = updated
                            },
                            onRemove = { ingredientes.removeAll { it.id == item.id } },
                            unidades = unidades
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            AddIngredientButton(
                onClick = {
                    ingredientes.add(IngredienteForm(id = nextId))
                    nextId++
                },
            )

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = BorderLight)
            Spacer(Modifier.height(24.dp))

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
                    onClick = ::avancar,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Text("Próximo: Preparo", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(18.dp)) {
                        // TODO: ícone de seta para a direita
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ---------- Linha de ingrediente ----------
@Composable
private fun IngredienteRow(
    item: IngredienteForm,
    onChange: (IngredienteForm) -> Unit,
    onRemove: () -> Unit,
    unidades: List<String>
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CompactField(
            value = item.nome,
            onValueChange = { onChange(item.copy(nome = it)) },
            modifier = Modifier.weight(1.5f),
            placeholder = "Ingrediente",
        )
        UnidadeField(
            value = item.unidade,
            options = unidades,
            onSelected = { onChange(item.copy(unidade = it)) },
            modifier = Modifier.weight(1f)
        )
        CompactField(
            value = item.quantidade,
            onValueChange = { onChange(item.copy(quantidade = it)) },
            modifier = Modifier.weight(1f),
            placeholder = "Qtd.",
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(24.dp)) {
                // TODO: ícone de lixeira
            }
        }
    }
}

@Composable
private fun UnidadeField(
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Border),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                Text(value.ifBlank { "Unidade" }, color = if (value.isBlank()) Hint else Brown, fontSize = 14.sp, maxLines = 1)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { unidade ->
                DropdownMenuItem(text = { Text(unidade) }, onClick = {
                    onSelected(unidade)
                    expanded = false
                })
            }
        }
    }
}

@Composable
private fun CompactField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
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
            .border(1.dp, Border, shape)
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
private fun AddIngredientButton(onClick: () -> Unit) {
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
        Text(
            "+ Adicionar ingrediente",
            color = Green,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// ---------- Top bar ----------
@Composable
private fun TopBar(onClose: () -> Unit, onNext: () -> Unit) {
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
                Text("Etapa 2 de 3", fontSize = 14.sp, color = Hint)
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
private fun NovaReceitaIngredientesPreview() {
    MaterialTheme { NovaReceitaIngredientesScreen() }
}