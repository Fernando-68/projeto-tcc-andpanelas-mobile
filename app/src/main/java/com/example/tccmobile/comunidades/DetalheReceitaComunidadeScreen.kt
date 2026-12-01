
package com.example.tccmobile.comunidades

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tccmobile.R
import com.example.tccmobile.home.NavegacaoInferiorHome
import com.example.tccmobile.ui.components.EtapaPreparoReceita
import com.example.tccmobile.ui.components.IngredienteReceita
import com.example.tccmobile.ui.components.InformacaoReceita
import com.example.tccmobile.ui.components.TituloSecaoReceita
import com.example.tccmobile.ui.components.DialogoDenuncia
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
private val FundoDetalhe = Color(0xFFFFFCF8)
val MarromDetalhe = Color(0xFF38251A)
private val VerdeDetalhe = Color(0xFF72C5A8)
private val TextoDetalhe = Color(0xFF9A887D)
private val BordaDetalhe = Color(0xFFEDE2D0)

private data class DadosReceitaComunidade(
    val id: String,
    val nome: String,
    val descricao: String,
    val autor: String,
    val iniciaisAutor: String,
    val imagem: Int,
    val tempo: String,
    val dificuldade: String,
    val porcoes: String,
    val categoria: String,
    val ingredientes: List<String>,
    val preparo: List<String>
)

private fun obterDadosReceita(
    receitaId: String
): DadosReceitaComunidade {

    val paoDeQueijo = DadosReceitaComunidade(
        id = "pao-de-queijo-vegano",
        nome = "Pão de Queijo Mineiro (Vegano)",
        descricao = "Uma versão vegana e deliciosa do tradicional pão de queijo mineiro, com casquinha crocante e interior macio.",
        autor = "Mariana Lima",
        iniciaisAutor = "ML",
        imagem = R.drawable.pao_de_queijo_vegano,
        tempo = "30 min",
        dificuldade = "Fácil",
        porcoes = "15 unidades",
        categoria = "Econômico",
        ingredientes = listOf(
            "1 xícara de polvilho doce",
            "1 xícara de polvilho azedo",
            "1 xícara de mandioquinha cozida e amassada",
            "1/4 de xícara de óleo vegetal",
            "1/2 xícara de água",
            "1 colher de chá de sal",
            "2 colheres de sopa de levedura nutricional (opcional)"
        ),
        preparo = listOf(
            "Preaqueça o forno a 180 °C e prepare uma assadeira, deixando-a levemente untada.",
            "Em uma panela, aqueça a água com o óleo até começar a levantar fervura.",
            "Em uma tigela, misture o polvilho doce, o polvilho azedo e o sal.",
            "Despeje a mistura quente sobre os polvilhos e mexa cuidadosamente até formar uma massa.",
            "Acrescente a mandioquinha amassada e a levedura nutricional. Misture até obter uma massa uniforme e modelável.",
            "Modele pequenas bolinhas e distribua na assadeira, deixando espaço entre elas.",
            "Leve ao forno por aproximadamente 20 a 25 minutos, até ficarem levemente douradas.",
            "Retire do forno e sirva ainda quentinhos."
        )
    )

    val risoto = DadosReceitaComunidade(
        id = "risoto-cogumelos-porcini",
        nome = "Risoto de Cogumelos Porcini",
        descricao = "Um risoto cremoso e aromático, preparado com cogumelos porcini e ingredientes de origem vegetal.",
        autor = "Mariana Lima",
        iniciaisAutor = "ML",
        imagem = R.drawable.risoto_cogumelos_porcini,
        tempo = "45 min",
        dificuldade = "Médio",
        porcoes = "2 porções",
        categoria = "Premium",
        ingredientes = listOf(
            "1 xícara de arroz arbóreo",
            "30 g de cogumelos porcini secos",
            "700 ml de caldo de legumes",
            "1/2 cebola picada",
            "2 dentes de alho picados",
            "2 colheres de sopa de azeite",
            "1/2 xícara de vinho branco seco (opcional)",
            "1 colher de sopa de manteiga vegetal",
            "2 colheres de sopa de levedura nutricional",
            "Sal e pimenta-do-reino a gosto",
            "Salsinha fresca para finalizar"
        ),
        preparo = listOf(
            "Coloque os cogumelos porcini secos em água morna por aproximadamente 20 minutos. Depois, escorra e reserve. Se desejar, coe e reserve parte da água da hidratação.",
            "Aqueça o caldo de legumes em uma panela e mantenha-o quente durante o preparo.",
            "Em outra panela, aqueça o azeite e refogue a cebola até ficar transparente. Acrescente o alho.",
            "Adicione o arroz arbóreo e mexa por aproximadamente 2 minutos para envolver os grãos no azeite.",
            "Se estiver utilizando vinho branco, acrescente-o e mexa até evaporar.",
            "Adicione o caldo de legumes aos poucos, uma concha por vez, mexendo frequentemente.",
            "Quando o arroz começar a ficar cremoso, acrescente os cogumelos porcini hidratados.",
            "Continue adicionando o caldo até o arroz ficar cozido, mas ainda levemente firme no centro.",
            "Desligue o fogo e misture a manteiga vegetal e a levedura nutricional.",
            "Acerte o sal e a pimenta, finalize com salsinha fresca e sirva imediatamente."
        )
    )

    return when (receitaId) {
        "pao-de-queijo-vegano" -> paoDeQueijo
        "risoto-cogumelos-porcini" -> risoto
        else -> paoDeQueijo
    }
}

@Composable
fun DetalheReceitaComunidadeScreen(
    receitaId: String,
    onVoltar: () -> Unit,
    onInicioClick: () -> Unit,
    onBuscarClick: () -> Unit,
    onComunidadesClick: () -> Unit,
    onGeladeiraClick: () -> Unit
) {
    val receita = remember(receitaId) {
        obterDadosReceita(receitaId)
    }

    var abaSelecionada by remember {
        mutableStateOf("Ingredientes")
    }

    var curtida by remember {
        mutableStateOf(false)
    }

    var salva by remember {
        mutableStateOf(false)
    }

    var mostrarDialogoDenuncia by remember {
        mutableStateOf(false)
    }

    var denunciaEnviada by remember {
        mutableStateOf(false)
    }

    var motivoDenuncia by remember {
        mutableStateOf("Conteúdo impróprio ou ofensivo")
    }

    var detalhesDenuncia by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoDetalhe)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // IMAGEM PRINCIPAL
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                Image(
                    painter = painterResource(receita.imagem),
                    contentDescription = receita.nome,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF8F5EF))
                        .clickable { onVoltar() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        color = MarromDetalhe,
                        fontSize = 32.sp,
                        modifier = Modifier.offset(y = (-2).dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {

                Text(
                    text = receita.categoria.uppercase(),
                    color = VerdeDetalhe,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = receita.nome,
                    color = MarromDetalhe,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = receita.descricao,
                    color = TextoDetalhe,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // AUTOR
                // AUTOR E DENÚNCIA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF8D9D8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = receita.iniciaisAutor,
                            color = MarromDetalhe,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = receita.autor,
                            color = MarromDetalhe,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Autora da receita",
                            color = TextoDetalhe,
                            fontSize = 11.sp
                        )
                    }

                    // DENUNCIAR À DIREITA
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                mostrarDialogoDenuncia = true
                                denunciaEnviada = false
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚑",
                            color = TextoDetalhe,
                            fontSize = 17.sp
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "Denunciar",
                            color = TextoDetalhe,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // INFORMAÇÕES DA RECEITA
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InformacaoReceita(
                        titulo = "Tempo",
                        valor = receita.tempo
                    )

                    InformacaoReceita(
                        titulo = "Dificuldade",
                        valor = receita.dificuldade
                    )

                    InformacaoReceita(
                        titulo = "Porções",
                        valor = receita.porcoes
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // AÇÕES: CURTIR E SALVAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // CURTIR À ESQUERDA
                    Row(
                        modifier = Modifier
                            .clickable {
                                curtida = !curtida
                            }
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        if (curtida) {
                            Text(
                                text = "♥",
                                color = Color(0xFFE91E4D),
                                fontSize = 27.sp,
                                lineHeight = 30.sp
                            )
                        } else {
                            Image(
                                painter = painterResource(
                                    id = R.drawable.heart
                                ),
                                contentDescription = "Curtir receita",
                                modifier = Modifier.size(25.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(7.dp))

                        Text(
                            text = "Curtir",
                            color = if (curtida) {
                                Color(0xFFE91E4D)
                            } else {
                                TextoDetalhe
                            },
                            fontSize = 14.sp
                        )
                    }

                    // ESPAÇO ENTRE OS BOTÕES
                    Spacer(modifier = Modifier.weight(1f))

                    // SALVAR À DIREITA
                    Row(
                        modifier = Modifier
                            .clickable {
                                salva = !salva
                            }
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconeSalvar(
                            salvo = salva,
                            cor = if (salva) VerdeDetalhe else TextoDetalhe,
                            modifier = Modifier.size(23.dp)
                        )

                        Spacer(modifier = Modifier.width(7.dp))

                        Text(
                            text = if (salva) "Salvo" else "Salvar",
                            color = if (salva) VerdeDetalhe else TextoDetalhe,
                            fontSize = 14.sp
                        )
                    }
                }

                HorizontalDivider(color = BordaDetalhe)

                Spacer(modifier = Modifier.height(20.dp))

                // ABAS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.White,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(5.dp)
                ) {
                    listOf(
                        "Ingredientes",
                        "Modo de preparo"
                    ).forEach { aba ->

                        val selecionada = abaSelecionada == aba

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selecionada) {
                                        MarromDetalhe
                                    } else {
                                        Color.White
                                    }
                                )
                                .clickable {
                                    abaSelecionada = aba
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = aba,
                                color = if (selecionada) {
                                    Color.White
                                } else {
                                    TextoDetalhe
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (abaSelecionada == "Ingredientes") {

                    TituloSecaoReceita("Ingredientes")

                    Spacer(modifier = Modifier.height(8.dp))

                    receita.ingredientes.forEach { ingrediente ->
                        IngredienteReceita(
                            ingrediente = ingrediente
                        )
                    }

                } else {

                    TituloSecaoReceita("Modo de preparo")

                    Spacer(modifier = Modifier.height(8.dp))

                    receita.preparo.forEachIndexed { index, etapa ->
                        EtapaPreparoReceita(
                            numero = index + 1,
                            descricao = etapa
                        )
                    }
                }
            }
        }

        NavegacaoInferiorHome(
            telaSelecionada = "Comunidades",
            onInicioClick = onInicioClick,
            onBuscarClick = onBuscarClick,
            onComunidadesClick = onComunidadesClick,
            onGeladeiraClick = onGeladeiraClick
        )
    }

    if (mostrarDialogoDenuncia) {
        DialogoDenuncia(
            motivo = motivoDenuncia,
            onMotivoChange = {
                motivoDenuncia = it
            },
            detalhes = detalhesDenuncia,
            onDetalhesChange = {
                detalhesDenuncia = it
            },
            enviado = denunciaEnviada,
            onEnviar = {
                denunciaEnviada = true
            },
            onFechar = {
                mostrarDialogoDenuncia = false
                detalhesDenuncia = ""
                motivoDenuncia = "Conteúdo impróprio ou ofensivo"
            }
        )
    }
}

@Composable
fun IconeSalvar(
    salvo: Boolean,
    modifier: Modifier = Modifier,
    cor: Color
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
    ) {
        val caminho = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.10f)
            lineTo(size.width * 0.78f, size.height * 0.10f)
            lineTo(size.width * 0.78f, size.height * 0.90f)
            lineTo(size.width * 0.50f, size.height * 0.70f)
            lineTo(size.width * 0.22f, size.height * 0.90f)
            close()
        }

        if (salvo) {
            drawPath(
                path = caminho,
                brush = SolidColor(cor)
            )
        } else {
            drawPath(
                path = caminho,
                color = cor,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}