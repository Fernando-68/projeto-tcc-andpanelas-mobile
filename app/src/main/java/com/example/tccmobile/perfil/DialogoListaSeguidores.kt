package com.example.tccmobile.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.example.tccmobile.data.UsuarioLista

@Composable
internal fun DialogoListaSeguidores(
    titulo: String,
    itens: List<UsuarioLista>,
    carregando: Boolean,
    erro: String?,
    textoVazio: String,
    onFechar: () -> Unit,
    onAbrirPerfil: (Long) -> Unit = {}
) {
    Dialog(onDismissRequest = onFechar) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = titulo, color = PerfilMarrom, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "✕",
                    color = PerfilCinza,
                    fontSize = 18.sp,
                    modifier = Modifier.clickable { onFechar() }
                )
            }

            when {
                carregando -> Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PerfilVerde)
                }
                erro != null -> Text(text = erro, color = PerfilVermelho, fontSize = 14.sp)
                itens.isEmpty() -> Text(text = textoVazio, color = PerfilCinza, fontSize = 14.sp)
                else -> LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(itens, key = { it.id }) { usuario ->
                        ItemUsuarioLista(usuario, onAbrirPerfil = { onAbrirPerfil(usuario.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemUsuarioLista(usuario: UsuarioLista, onAbrirPerfil: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onAbrirPerfil() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(PerfilAvatarFundo),
            contentAlignment = Alignment.Center
        ) {
            if (usuario.fotoPerfilUrl.isNotBlank()) {
                AsyncImage(
                    model = usuario.fotoPerfilUrl,
                    contentDescription = usuario.nome,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = iniciaisDoNome(usuario.nome),
                    color = PerfilVerdeEscuro,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = usuario.nome.ifBlank { "Usuário" },
                color = PerfilMarrom,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = "@${usuario.username}", color = PerfilCinza, fontSize = 13.sp)
        }
    }
}
