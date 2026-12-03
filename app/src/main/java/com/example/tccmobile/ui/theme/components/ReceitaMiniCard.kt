package com.example.tccmobile.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.ui.theme.BordaMini
import com.example.tccmobile.ui.theme.CinzaMini
import com.example.tccmobile.ui.theme.MarromMini
import coil3.compose.AsyncImage

@Composable
fun ReceitaMiniCard(
    modifier: Modifier = Modifier,
    receitaId: Long,
    imagem: Int,
    imagemUrl: String = "",
    titulo: String,
    tempo: String,
    onClick: (Long) -> Unit
) {

    Column(
        modifier = modifier
            .height(190.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick(receitaId) }
            .background(Color.White)
            .border(
                width = 1.5.dp,
                color = BordaMini,
                shape = RoundedCornerShape(20.dp)
            )
    ) {

        if (imagemUrl.isNotBlank()) {
            AsyncImage(
                model = imagemUrl,
                contentDescription = titulo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(imagem),
                contentDescription = titulo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp),
                contentScale = ContentScale.Crop
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(75.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = titulo,
                color = MarromMini,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = tempo,
                color = CinzaMini,
                fontSize = 13.sp
            )
        }
    }
}