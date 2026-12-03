package com.example.tccmobile.lista_compras

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.lista_compras.viewmodel.ItemCompra
import com.example.tccmobile.R

object ListaComprasCores {
    val fundo = Color(0xFFFAF8F6)
    val verde = Color(0xFF82C6A6)
    val verdeClaro = Color(0xFFE6F4EC)
    val marrom = Color(0xFF604D43)
    val texto = Color(0xFF33241E)
    val cinza = Color(0xFF99918C)
    val borda = Color(0xFFE9DDD5)
}

@Composable
fun ReceitaChip(
    nome: String,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(30.dp),
        color = if (selecionado) ListaComprasCores.verdeClaro else Color.White,
        border = BorderStroke(1.dp, ListaComprasCores.borda)
    ) {
        Text(
            text = nome,
            modifier = Modifier.padding(
                horizontal = 13.dp,
                vertical = 9.dp
            ),
            color = ListaComprasCores.texto,
            fontSize = 12.sp
        )
    }
}

@Composable
fun FiltroChip(
    nome: String,
    selecionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(30.dp),
        color = if (selecionado) ListaComprasCores.marrom else Color.White,
        border = BorderStroke(
            1.dp,
            if (selecionado) ListaComprasCores.marrom
            else ListaComprasCores.borda
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nome,
                color = if (selecionado) Color.White
                else ListaComprasCores.cinza,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun GrupoCompras(
    categoria: String,
    emoji: String,
    itens: List<ItemCompra>,
    totalCategoria: Int,
    compradosCategoria: Int,
    onAlternar: (Long) -> Unit,
    onRemover: (Long) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                top = 15.dp,
                bottom = 8.dp
            )
        ) {
            Text(
                text = "$emoji $categoria",
                color = ListaComprasCores.cinza,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = "($compradosCategoria/$totalCategoria)",
                color = ListaComprasCores.cinza,
                fontSize = 11.sp
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, ListaComprasCores.borda)
        ) {
            Column {

                itens.forEachIndexed { index, item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.comprado) ListaComprasCores.verde
                                    else Color.White
                                )
                                .border(
                                    1.5.dp,
                                    if (item.comprado) ListaComprasCores.verde
                                    else ListaComprasCores.borda,
                                    CircleShape
                                )
                                .clickable {
                                    onAlternar(item.id)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.comprado) {
                                Text("✓", color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = item.nome,
                            modifier = Modifier.weight(1f),
                            color = ListaComprasCores.texto,
                            fontSize = 13.sp,
                            textDecoration = if (item.comprado)
                                TextDecoration.LineThrough
                            else TextDecoration.None
                        )

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ListaComprasCores.verdeClaro
                        ) {
                            Text(
                                text = item.quantidade,
                                modifier = Modifier.padding(
                                    horizontal = 9.dp,
                                    vertical = 5.dp
                                ),
                                color = ListaComprasCores.verde,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Image(
                            painter = painterResource(id = R.drawable.trash__1),
                            contentDescription = "Remover ingrediente",
                            modifier = Modifier
                                .size(18.dp)
                                .clickable {
                                    onRemover(item.id)
                                }
                        )
                    }

                    if (index != itens.lastIndex) {
                        HorizontalDivider(
                            color = ListaComprasCores.borda
                        )
                    }
                }
            }
        }
    }
}