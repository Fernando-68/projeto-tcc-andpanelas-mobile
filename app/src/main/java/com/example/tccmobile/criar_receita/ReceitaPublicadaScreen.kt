package com.example.tccmobile.criar_receita

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Cores ----------
private val Green = Color(0xFF8BC1A0)
private val GreenSoft = Color(0xFFE6F2EB)
private val Brown = Color(0xFF5A3E2B)
private val BodyText = Color(0xFF8C7B6E)
private val LinkText = Color(0xFFA89684)
private val BorderLight = Color(0xFFE6DFD8)
private val Hint = Color(0xFF9A918B)

// ---------- Tela ----------
@Composable
fun ReceitaPublicadaScreen(
    onViewRecipe: () -> Unit = {},
    onGoToFeed: () -> Unit = {},
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { BottomBar() },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SuccessBadge()

            Spacer(Modifier.height(40.dp))
            Text(
                "Receita publicada!",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                color = Brown,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))
            Text(
                "Sua receita foi compartilhada com a comunidade. Agora é esperar os elogios! 😊",
                fontSize = 20.sp,
                lineHeight = 30.sp,
                color = BodyText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(56.dp))
            Button(
                onClick = onViewRecipe,
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White),
            ) {
                Text("Ver minha receita", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(18.dp)) {
                    // TODO: ícone de check (branco)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Ir para o feed",
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onGoToFeed)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                color = LinkText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}

// ---------- Selo de sucesso ----------
@Composable
private fun SuccessBadge() {
    Box(
        modifier = Modifier
            .size(124.dp)
            .clip(CircleShape)
            .background(GreenSoft)
            .then(Modifier.padding(0.dp)),
        contentAlignment = Alignment.Center,
    ) {
        // Anel externo
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, Green),
        ) {}

        // Círculo interno sólido
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Green),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(40.dp)) {
                // TODO: ícone de check (branco)
            }
        }
    }
}

// ---------- Bottom bar ----------
@Composable
private fun BottomBar() {
    Box(Modifier.fillMaxWidth()) {
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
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
private fun ReceitaPublicadaPreview() {
    MaterialTheme { ReceitaPublicadaScreen() }
}