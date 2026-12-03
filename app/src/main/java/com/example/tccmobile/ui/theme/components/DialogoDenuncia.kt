package com.example.tccmobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private val FundoDenuncia = Color(0xFFFFFCF8)
private val MarromDenuncia = Color(0xFF38251A)
private val VerdeDenuncia = Color(0xFF72C5A8)
private val CinzaDenuncia = Color(0xFF9A887D)
private val BordaDenuncia = Color(0xFFEDE2D0)

@Composable
fun DialogoDenuncia(
    alvo: String = "publicação",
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
        onDismissRequest = onFechar
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(
                    1.dp,
                    BordaDenuncia,
                    RoundedCornerShape(18.dp)
                )
                .padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (enviado) {
                        "Denúncia enviada"
                    } else {
                        "Denunciar $alvo"
                    },
                    color = MarromDenuncia,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(FundoDenuncia)
                        .clickable {
                            onFechar()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×",
                        color = CinzaDenuncia,
                        fontSize = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (enviado) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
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
                            color = VerdeDenuncia,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Obrigado por nos avisar!",
                        color = MarromDenuncia,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Sua denúncia foi registrada e será analisada.",
                        color = CinzaDenuncia,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onFechar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeDenuncia
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Fechar",
                        color = Color.White
                    )
                }

            } else {

                Text(
                    text = "Por que deseja denunciar $alvo?",
                    color = CinzaDenuncia,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                motivos.forEach { opcao ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onMotivoChange(opcao)
                            }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = motivo == opcao,
                            onClick = {
                                onMotivoChange(opcao)
                            }
                        )

                        Text(
                            text = opcao,
                            color = MarromDenuncia,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = detalhes,
                    onValueChange = { onDetalhesChange(it.take(200)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Descreva os detalhes (opcional)")
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onFechar,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Cancelar",
                            color = CinzaDenuncia
                        )
                    }

                    Button(
                        onClick = onEnviar,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeDenuncia
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Enviar denúncia",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
