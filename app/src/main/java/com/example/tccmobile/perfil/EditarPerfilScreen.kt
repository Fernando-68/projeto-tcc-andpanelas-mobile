package com.example.tccmobile.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tccmobile.viewmodel.EditarPerfilViewModel
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import coil3.compose.AsyncImage

@Composable
fun EditarPerfilScreen(
    onVoltar: () -> Unit,
    onSalvo: () -> Unit,
    viewModel: EditarPerfilViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val contexto = LocalContext.current

    val seletorCapa = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::selecionarBanner)
    }
    val seletorFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::selecionarFoto)
    }

    LaunchedEffect(estado.erro) {
        estado.erro?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            viewModel.limparErro()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.carregar()
    }

    LaunchedEffect(estado.salvo) {
        if (estado.salvo) onSalvo()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PerfilFundo)
    ) {
        CabecalhoPerfilEdicao(
            titulo = "Editar perfil",
            subtitulo = "Atualize as informações que aparecem no seu perfil",
            onVoltar = onVoltar
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(text = "Imagem de capa", color = PerfilMarrom, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .drawBehind {
                        drawRoundRect(
                            color = PerfilBorda,
                            cornerRadius = CornerRadius(14.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                            )
                        )
                    }
                    .clickable {
                        seletorCapa.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (estado.bannerUrl.isNotBlank()) {
                    AsyncImage(
                        model = estado.bannerUrl,
                        contentDescription = "Capa do perfil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (estado.enviandoBanner) {
                        CircularProgressIndicator(color = PerfilVerdeEscuro)
                    } else {
                        Text(text = if (estado.bannerUrl.isBlank()) "Adicionar banner" else "🖼", fontSize = 22.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF7F4EE))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(text = "Alterar capa", color = PerfilMarrom, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(PerfilAvatarFundo)
                        .border(2.dp, PerfilVerde, CircleShape)
                    .clickable { seletorFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center
                ) {
                    if (estado.fotoPerfilUrl.isNotBlank()) {
                        AsyncImage(model = estado.fotoPerfilUrl, contentDescription = "Foto de perfil", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Text(
                            text = iniciaisDoNome(estado.nome),
                            color = PerfilVerdeEscuro,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (estado.enviandoFoto) CircularProgressIndicator(color = PerfilVerdeEscuro)
                }
            }

            CampoPerfil(
                rotulo = "Nome de exibição",
                valor = estado.nome,
                onValorAlterado = viewModel::alterarNome
            )

            CampoPerfil(
                rotulo = "Nome de usuário",
                valor = estado.usuario,
                onValorAlterado = viewModel::alterarUsuario
            )

            CampoPerfil(
                rotulo = "Bio",
                valor = estado.bio,
                onValorAlterado = viewModel::alterarBio,
                minLinhas = 3
            )

            Text(
                text = "Sua bio aparecerá abaixo do nome no seu perfil público.",
                color = PerfilCinza,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onVoltar, modifier = Modifier.weight(1f)) {
                    Text(text = "Cancelar", color = PerfilCinza, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = viewModel::salvar,
                    modifier = Modifier.weight(1f),
                    enabled = !estado.salvando,
                    colors = ButtonDefaults.buttonColors(containerColor = PerfilVerdeEscuro)
                ) {
                    Text(text = "Salvar", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}