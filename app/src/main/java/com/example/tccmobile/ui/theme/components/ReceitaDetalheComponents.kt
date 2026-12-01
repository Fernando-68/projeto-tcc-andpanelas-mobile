
package com.example.tccmobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MarromReceita = Color(0xFF38251A)
private val VerdeReceita = Color(0xFF72C5A8)
private val TextoReceita = Color(0xFF9A887D)
private val FundoReceita = Color(0xFFFFFCF8)

@Composable
fun RowScope.InformacaoReceita(
    titulo: String,
    valor: String
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .background(
                Color.White,
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            color = TextoReceita,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = valor,
            color = MarromReceita,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun TituloSecaoReceita(
    titulo: String
) {
    Text(
        text = titulo,
        color = MarromReceita,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun IngredienteReceita(
    ingrediente: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(
                    VerdeReceita,
                    RoundedCornerShape(50)
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = ingrediente,
            color = MarromReceita,
            fontSize = 14.sp
        )
    }
}

@Composable
fun EtapaPreparoReceita(
    numero: Int,
    descricao: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    VerdeReceita,
                    RoundedCornerShape(50)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numero.toString(),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = descricao,
            color = MarromReceita,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

