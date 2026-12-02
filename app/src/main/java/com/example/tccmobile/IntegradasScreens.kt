package com.example.tccmobile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.tccmobile.data.ApiException
import com.example.tccmobile.data.CatalogoMobile
import com.example.tccmobile.data.ComunidadeMobile
import com.example.tccmobile.data.ImagemRepository
import com.example.tccmobile.data.IngredienteGeladeiraMobile
import com.example.tccmobile.data.IntegracaoRepository
import com.example.tccmobile.data.ItemListaMobile
import com.example.tccmobile.data.ReceitaListaMobile
import com.example.tccmobile.data.ReceitaMobile
import com.example.tccmobile.data.SessaoDataStore
import com.example.tccmobile.ui.components.BarraNavegacao
import com.example.tccmobile.ui.components.TelaNavegacao
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val FundoIntegrado = Color(0xFFFFFCF8)
private val MarromIntegrado = Color(0xFF38251A)
private val VerdeIntegrado = Color(0xFF72C5A8)
private val CinzaIntegrado = Color(0xFF9A887D)
private val BordaIntegrada = Color(0xFFEDE2D0)

@Composable
fun HomeIntegradaScreen(
    onAbrirDetalheReceita: (Long) -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit,
    onAbrirPerfil: () -> Unit,
    onCriarReceita: () -> Unit
) {
    val context = LocalContext.current
    var receitas by remember { mutableStateOf<List<ReceitaMobile>>(emptyList()) }
    var semana by remember { mutableStateOf<List<ReceitaMobile>>(emptyList()) }
    var idsSeguidos by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var aba by remember { mutableStateOf("Para você") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        carregando = true
        try {
            val dados = IntegracaoRepository.carregarReceitas(context)
            receitas = dados
            semana = runCatching { IntegracaoRepository.carregarReceitasDaSemana(context) }.getOrDefault(emptyList())
            idsSeguidos = runCatching { IntegracaoRepository.carregarIdsSeguidos(context) }.getOrDefault(emptySet())
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as receitas."
        } finally {
            carregando = false
        }
    }

    val exibidas = when (aba) {
        "Seguindo" -> receitas.filter { it.autorId in idsSeguidos }
        "Populares" -> receitas.sortedByDescending { it.curtidas }
        "Receitas da semana" -> semana
        else -> receitas
    }

    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Entre Panelas", fontSize = 24.sp, color = MarromIntegrado, fontWeight = FontWeight.Bold)
                Text("Receitas para inspirar sua cozinha", fontSize = 12.sp, color = CinzaIntegrado)
            }
            Text("Perfil", color = VerdeIntegrado, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onAbrirPerfil))
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Para você", "Seguindo", "Populares", "Receitas da semana").forEach {
                FilterChip(selected = aba == it, onClick = { aba = it }, label = { Text(it) })
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
            if (carregando) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = VerdeIntegrado)
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 8.dp))
            if (!carregando && exibidas.isEmpty()) {
                TextoEstadoVazio("Nenhuma receita encontrada nesta seção.")
            }
            exibidas.forEach { receita ->
                CartaoReceitaIntegrado(receita, onClick = { onAbrirDetalheReceita(receita.id) })
                Spacer(Modifier.height(12.dp))
            }
        }
        BarraNavegacao(
            telaSelecionada = TelaNavegacao.INICIO,
            onInicioClick = {},
            onBuscarClick = onAbrirBusca,
            onComunidadesClick = onAbrirComunidades,
            onGeladeiraClick = onAbrirGeladeira,
            onChefinhoClick = onAbrirChefinho,
            onCriarReceitaClick = onCriarReceita
        )
    }
}

@Composable
fun BuscaIntegradaScreen(
    onAbrirDetalheReceita: (Long) -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit,
    onCriarReceita: () -> Unit,
    onAbrirPerfilUsuario: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var aba by remember { mutableStateOf("Receitas") }
    var termo by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf("") }
    var receitas by remember { mutableStateOf<List<ReceitaMobile>>(emptyList()) }
    var comunidades by remember { mutableStateOf<List<ComunidadeMobile>>(emptyList()) }
    var usuarios by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var seguindo by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var usuarioLogadoId by remember { mutableStateOf(0L) }
    val ingredientes = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        runCatching { IntegracaoRepository.carregarReceitas(context) }.onSuccess { receitas = it }
        runCatching { IntegracaoRepository.carregarComunidades(context) }.onSuccess { comunidades = it }
        runCatching { IntegracaoRepository.carregarUsuarios(context) }.onSuccess { usuarios = it }
        seguindo = runCatching { IntegracaoRepository.carregarIdsSeguidos(context) }.getOrDefault(emptySet())
        usuarioLogadoId = SessaoDataStore(context).obterIdUsuario()
    }

    fun buscar() {
        scope.launch {
            carregando = true
            erro = ""
            try {
                when (aba) {
                    "Receitas" -> receitas = if (termo.isBlank()) IntegracaoRepository.carregarReceitas(context) else IntegracaoRepository.buscarReceitas(context, termo)
                    "Pessoas" -> {
                        usuarios = IntegracaoRepository.carregarUsuarios(context, termo)
                        seguindo = IntegracaoRepository.carregarIdsSeguidos(context)
                    }
                    "Comunidades" -> comunidades = IntegracaoRepository.carregarComunidades(context).filter { termo.isBlank() || it.nome.contains(termo, true) }
                    "Ingredientes" -> receitas = IntegracaoRepository.buscarReceitasPorIngredientes(context, ingredientes.toList())
                }
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível realizar a busca."
            } finally {
                carregando = false
            }
        }
    }

    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
            Text("Buscar", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = termo, onValueChange = { termo = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Pesquisar") })
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Pessoas", "Receitas", "Ingredientes", "Comunidades").forEach {
                    FilterChip(selected = aba == it, onClick = { aba = it; erro = "" }, label = { Text(it) })
                }
            }
            if (aba == "Ingredientes") {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = termo, onValueChange = { termo = it }, modifier = Modifier.weight(1f), label = { Text("Ingrediente") }, singleLine = true)
                    Button(onClick = { if (termo.isNotBlank() && ingredientes.none { it.equals(termo.trim(), true) }) ingredientes.add(termo.trim()); termo = "" }) { Text("+") }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ingredientes.forEach { item -> FilterChip(selected = true, onClick = { ingredientes.remove(item) }, label = { Text("$item ×") }) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = ::buscar, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("Buscar", color = Color.White) }
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 8.dp))
            if (carregando) CircularProgressIndicator(Modifier.padding(18.dp).align(Alignment.CenterHorizontally), color = VerdeIntegrado)
            when (aba) {
                "Receitas", "Ingredientes" -> {
                    val lista = receitas
                    if (!carregando && lista.isEmpty()) TextoEstadoVazio("Nenhuma receita encontrada.")
                    lista.forEach { receita -> CartaoReceitaIntegrado(receita) { onAbrirDetalheReceita(receita.id) } }
                }
                "Comunidades" -> {
                    comunidades.filter { termo.isBlank() || it.nome.contains(termo, true) }.forEach { comunidade ->
                        CartaoComunidadeIntegrado(comunidade, onParticipar = {
                            scope.launch {
                                runCatching { IntegracaoRepository.participarComunidade(context, comunidade.id, comunidade.participa) }
                                    .onSuccess {
                                        comunidades = comunidades.map { atual ->
                                            if (atual.id == comunidade.id) atual.copy(participa = !atual.participa, membros = (atual.membros + if (atual.participa) -1 else 1).coerceAtLeast(0)) else atual
                                        }
                                    }
                                    .onFailure { erro = it.message ?: "Não foi possível atualizar sua participação." }
                            }
                        })
                    }
                }
                "Pessoas" -> {
                    usuarios.forEach { usuario ->
                        val id = usuario.optLong("id")
                        if (id > 0L) {
                            val nome = usuario.optString("nome", "Usuário")
                            val username = usuario.optString("username")
                            Row(Modifier.fillMaxWidth().clickable { onAbrirPerfilUsuario(id) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(nome, color = MarromIntegrado, fontWeight = FontWeight.SemiBold)
                                    Text("@$username", color = CinzaIntegrado, fontSize = 12.sp)
                                }
                                if (id != usuarioLogadoId) {
                                    val segue = id in seguindo
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            runCatching { IntegracaoRepository.alternarSeguirUsuario(context, id, segue) }
                                                .onSuccess { seguindo = if (segue) seguindo - id else seguindo + id }
                                                .onFailure { erro = it.message ?: "Não foi possível atualizar o usuário." }
                                        }
                                    }) { Text(if (segue) "Seguindo" else "Seguir") }
                                }
                            }
                        }
                    }
                }
            }
        }
        BarraNavegacao(TelaNavegacao.BUSCAR, onAbrirInicio, {}, onAbrirComunidades, onAbrirGeladeira, onAbrirChefinho, onCriarReceita)
    }
}

@Composable
fun GeladeiraIntegradaScreen(
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirChefinho: () -> Unit,
    onAbrirDetalheReceita: (Long) -> Unit,
    onCriarReceita: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var itens by remember { mutableStateOf<List<IngredienteGeladeiraMobile>>(emptyList()) }
    var receitas by remember { mutableStateOf<List<ReceitaMobile>>(emptyList()) }
    var nome by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf("") }
    var mostrandoReceitas by remember { mutableStateOf(false) }

    fun carregar() {
        scope.launch {
            carregando = true
            erro = ""
            try { itens = IntegracaoRepository.carregarGeladeira(context) }
            catch (e: Exception) { erro = e.message ?: "Não foi possível carregar sua geladeira." }
            finally { carregando = false }
        }
    }
    LaunchedEffect(Unit) { carregar() }

    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
            Text("Minha Geladeira", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
            Text("Adicione os ingredientes que você tem em casa", color = CinzaIntegrado, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Ingrediente") })
                Button(onClick = {
                    val novo = nome.trim()
                    if (novo.isNotBlank() && itens.none { it.nome.equals(novo, true) }) {
                        scope.launch {
                            runCatching { IntegracaoRepository.adicionarIngredienteGeladeira(context, novo) }
                                .onSuccess { nome = ""; carregar() }
                                .onFailure { erro = it.message ?: "Não foi possível adicionar o ingrediente." }
                        }
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("+") }
            }
            Spacer(Modifier.height(12.dp))
            Text("Na geladeira (${itens.size})", fontWeight = FontWeight.Bold, color = MarromIntegrado)
            if (carregando) CircularProgressIndicator(Modifier.padding(12.dp), color = VerdeIntegrado)
            itens.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.nome, fontWeight = FontWeight.SemiBold, color = MarromIntegrado)
                        Text("${item.quantidade} ${item.unidade}".trim(), color = CinzaIntegrado, fontSize = 12.sp)
                    }
                    Text("Remover", color = Color(0xFFB3261E), modifier = Modifier.clickable {
                        scope.launch {
                            runCatching { IntegracaoRepository.removerIngredienteGeladeira(context, item.id) }
                                .onSuccess { itens = itens.filterNot { it.id == item.id } }
                                .onFailure { erro = it.message ?: "Não foi possível remover o ingrediente." }
                        }
                    })
                }
            }
            if (itens.isNotEmpty()) {
                Button(onClick = {
                    scope.launch {
                        mostrandoReceitas = true
                        carregando = true
                        runCatching { IntegracaoRepository.carregarCompatibilidadeGeladeira(context) }
                            .onSuccess { receitas = it }
                            .onFailure { erro = it.message ?: "Não foi possível buscar receitas compatíveis." }
                        carregando = false
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("O que posso fazer?", color = Color.White) }
            }
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 8.dp))
            if (mostrandoReceitas) {
                Spacer(Modifier.height(16.dp))
                Text("Receitas compatíveis", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
                if (receitas.isEmpty() && !carregando) TextoEstadoVazio("Nenhuma receita compatível foi encontrada.")
                receitas.forEach { receita ->
                    CartaoReceitaIntegrado(receita, onClick = { onAbrirDetalheReceita(receita.id) })
                }
            }
        }
        BarraNavegacao(TelaNavegacao.GELADEIRA, onAbrirInicio, onAbrirBusca, onAbrirComunidades, {}, onAbrirChefinho, onCriarReceita)
    }
}

@Composable
fun ComunidadesIntegradaScreen(
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit,
    onCriarComunidade: () -> Unit,
    onCriarReceita: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var comunidades by remember { mutableStateOf<List<ComunidadeMobile>>(emptyList()) }
    var termo by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        runCatching { IntegracaoRepository.carregarComunidades(context) }
            .onSuccess { comunidades = it }
            .onFailure { erro = it.message ?: "Não foi possível carregar as comunidades." }
        carregando = false
    }
    val filtradas = comunidades.filter { termo.isBlank() || it.nome.contains(termo, true) }
    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Comunidades", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado, modifier = Modifier.weight(1f))
                Button(onClick = onCriarComunidade, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("Criar", color = Color.White) }
            }
            OutlinedTextField(value = termo, onValueChange = { termo = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Pesquisar comunidade") })
            if (carregando) CircularProgressIndicator(Modifier.padding(12.dp), color = VerdeIntegrado)
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 8.dp))
            if (!carregando && filtradas.isEmpty()) TextoEstadoVazio("Nenhuma comunidade encontrada.")
            filtradas.forEach { comunidade ->
                CartaoComunidadeIntegrado(comunidade, onParticipar = {
                    scope.launch {
                        runCatching { IntegracaoRepository.participarComunidade(context, comunidade.id, comunidade.participa) }
                            .onSuccess {
                                comunidades = comunidades.map { atual ->
                                    if (atual.id == comunidade.id) atual.copy(participa = !atual.participa, membros = (atual.membros + if (atual.participa) -1 else 1).coerceAtLeast(0)) else atual
                                }
                            }
                            .onFailure { erro = it.message ?: "Não foi possível atualizar sua participação." }
                    }
                })
            }
        }
        BarraNavegacao(TelaNavegacao.COMUNIDADES, onAbrirInicio, onAbrirBusca, {}, onAbrirGeladeira, onAbrirChefinho, onCriarReceita)
    }
}

@Composable
fun ListaComprasIntegradaScreen(
    onVoltar: () -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit,
    onCriarReceita: () -> Unit,
    onAbrirReceita: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var receitas by remember { mutableStateOf<List<ReceitaListaMobile>>(emptyList()) }
    var itens by remember { mutableStateOf<List<ItemListaMobile>>(emptyList()) }
    var locais by remember { mutableStateOf<List<ItemListaMobile>>(emptyList()) }
    var receitaSelecionada by remember { mutableStateOf<Long?>(null) }
    var filtro by remember { mutableStateOf("Todos") }
    var nomeNovo by remember { mutableStateOf("") }
    var quantidadeNova by remember { mutableStateOf("1") }
    var unidadeNova by remember { mutableStateOf("un") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf("") }

    fun carregar() {
        scope.launch {
            carregando = true
            erro = ""
            try {
                val resultado = IntegracaoRepository.carregarListaCompras(context)
                receitas = resultado.first
                itens = resultado.second
            } catch (e: Exception) {
                erro = e.message ?: "Não foi possível carregar a lista de compras."
            } finally { carregando = false }
        }
    }
    LaunchedEffect(Unit) { carregar() }
    val todos = itens + locais
    val base = todos.filter { receitaSelecionada == null || it.receitaId == receitaSelecionada }
    val filtrados = when (filtro) { "Pendentes" -> base.filterNot { it.comprado }; "Comprados" -> base.filter { it.comprado }; else -> base }
    val totalComprados = todos.count { it.comprado }

    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹", fontSize = 28.sp, color = MarromIntegrado, modifier = Modifier.clickable(onClick = onVoltar).padding(end = 12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Lista de Compras", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
                    Text("$totalComprados de ${todos.size} itens comprados", fontSize = 12.sp, color = CinzaIntegrado)
                }
                Text("Limpar", color = Color(0xFFB3261E), modifier = Modifier.clickable {
                    scope.launch {
                        runCatching { IntegracaoRepository.limparListaCompras(context) }
                            .onSuccess { itens = emptyList(); locais = emptyList(); receitas = emptyList(); receitaSelecionada = null }
                            .onFailure { erro = it.message ?: "Não foi possível limpar a lista." }
                    }
                })
            }
            Spacer(Modifier.height(12.dp))
            val progresso = if (todos.isEmpty()) 0f else totalComprados.toFloat() / todos.size
            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(BordaIntegrada)) {
                Box(Modifier.fillMaxWidth(progresso).height(6.dp).clip(CircleShape).background(VerdeIntegrado))
            }
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = receitaSelecionada == null, onClick = { receitaSelecionada = null }, label = { Text("Exibir tudo") })
                receitas.forEach { receita -> FilterChip(selected = receitaSelecionada == receita.id, onClick = { receitaSelecionada = receita.id }, label = { Text(receita.titulo, maxLines = 1) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Todos", "Pendentes", "Comprados").forEach { FilterChip(selected = filtro == it, onClick = { filtro = it }, label = { Text(it) }) }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = nomeNovo, onValueChange = { nomeNovo = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Adicionar item manualmente") })
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = quantidadeNova, onValueChange = { quantidadeNova = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Quantidade") })
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(value = unidadeNova, onValueChange = { unidadeNova = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Unidade") })
                Button(onClick = {
                    val nome = nomeNovo.trim()
                    if (nome.isNotBlank() && quantidadeNova.isNotBlank() && unidadeNova.isNotBlank()) {
                        locais = locais + ItemListaMobile(-System.currentTimeMillis(), null, nome, quantidadeNova.trim(), unidadeNova.trim(), false)
                        nomeNovo = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("+") }
            }
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 8.dp))
            if (carregando) CircularProgressIndicator(Modifier.padding(12.dp), color = VerdeIntegrado)
            if (!carregando && filtrados.isEmpty()) TextoEstadoVazio("Sua lista de compras está vazia.")
            filtrados.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.comprado, onCheckedChange = { checked ->
                        if (item.id > 0L) {
                            scope.launch {
                                runCatching { IntegracaoRepository.atualizarItemLista(context, item.id, checked) }
                                    .onSuccess { itens = itens.map { atual -> if (atual.id == item.id) atual.copy(comprado = checked) else atual } }
                                    .onFailure { erro = it.message ?: "Não foi possível atualizar o item." }
                            }
                        } else locais = locais.map { atual -> if (atual.id == item.id) atual.copy(comprado = checked) else atual }
                    })
                    Column(Modifier.weight(1f).clickable { item.receitaId?.let(onAbrirReceita) }) {
                        Text(item.nome, color = MarromIntegrado, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${item.quantidade} ${item.unidade}".trim(), color = CinzaIntegrado, fontSize = 12.sp)
                    }
                    Text("×", fontSize = 22.sp, color = Color(0xFFB3261E), modifier = Modifier.clickable {
                        if (item.id > 0L) scope.launch {
                            runCatching { IntegracaoRepository.removerItemLista(context, item.id) }
                                .onSuccess { itens = itens.filterNot { it.id == item.id } }
                                .onFailure { erro = it.message ?: "Não foi possível remover o item." }
                        } else locais = locais.filterNot { it.id == item.id }
                    }.padding(horizontal = 8.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onAbrirBusca, modifier = Modifier.fillMaxWidth()) { Text("Adicionar receita") }
        }
        BarraNavegacao(null, onAbrirInicio, onAbrirBusca, onAbrirComunidades, onAbrirGeladeira, onAbrirChefinho, onCriarReceita)
    }
}

@Composable
fun CriarComunidadeIntegradaScreen(
    onVoltar: () -> Unit,
    onConcluido: () -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit,
    onCriarReceita: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nome by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var categorias by remember { mutableStateOf<List<CatalogoMobile>>(emptyList()) }
    var categoria by remember { mutableStateOf<CatalogoMobile?>(null) }
    var bannerUri by remember { mutableStateOf<Uri?>(null) }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var enviando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf("") }
    val escolherBanner = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { bannerUri = it }
    val escolherFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUri = it }
    LaunchedEffect(Unit) {
        runCatching { IntegracaoRepository.carregarCategoriasComunidade(context) }
            .onSuccess { categorias = it; categoria = it.firstOrNull() }
            .onFailure { erro = it.message ?: "Não foi possível carregar as categorias." }
        carregando = false
    }

    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹", fontSize = 28.sp, modifier = Modifier.clickable(onClick = onVoltar).padding(end = 12.dp), color = MarromIntegrado)
                Text("Criar comunidade", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
            }
            OutlinedTextField(nome, { nome = it.take(80) }, modifier = Modifier.fillMaxWidth(), label = { Text("Nome da comunidade") })
            OutlinedTextField(descricao, { descricao = it.take(300) }, modifier = Modifier.fillMaxWidth().height(130.dp), label = { Text("Descrição") })
            SelecaoCatalogo("Categoria", categorias, categoria, { categoria = it })
            OutlinedButton(onClick = { escolherBanner.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(if (bannerUri == null) "Selecionar imagem de capa" else "Capa selecionada") }
            OutlinedButton(onClick = { escolherFoto.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(if (fotoUri == null) "Selecionar imagem da comunidade" else "Imagem selecionada") }
            if (carregando) CircularProgressIndicator(Modifier.padding(12.dp), color = VerdeIntegrado)
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 8.dp))
            Button(onClick = {
                if (nome.isBlank() || descricao.isBlank() || categoria == null || bannerUri == null || fotoUri == null || enviando) {
                    erro = "Preencha os campos e selecione as duas imagens."
                } else scope.launch {
                    enviando = true
                    erro = ""
                    try {
                        val banner = enviarImagem(context, bannerUri!!)
                        val foto = enviarImagem(context, fotoUri!!)
                        val id = IntegracaoRepository.criarComunidade(context, nome, descricao, categoria!!, banner, foto)
                        if (id <= 0L) throw ApiException("A API não retornou o ID da comunidade criada.")
                        onConcluido()
                    } catch (e: Exception) { erro = e.message ?: "Não foi possível criar a comunidade." }
                    finally { enviando = false }
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !enviando, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) {
                Text(if (enviando) "Publicando..." else "Criar comunidade", color = Color.White)
            }
        }
        BarraNavegacao(null, onAbrirInicio, onAbrirBusca, onAbrirComunidades, onAbrirGeladeira, onAbrirChefinho, onCriarReceita)
    }
}

private data class IngredienteFormulario(val nome: String, val quantidade: String, val unidade: CatalogoMobile)

@Composable
fun CriarReceitaIntegradaScreen(
    onVoltar: () -> Unit,
    onConcluido: (Long) -> Unit,
    onAbrirInicio: () -> Unit,
    onAbrirBusca: () -> Unit,
    onAbrirComunidades: () -> Unit,
    onAbrirGeladeira: () -> Unit,
    onAbrirChefinho: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var etapa by remember { mutableStateOf(1) }
    var titulo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var tempo by remember { mutableStateOf("30") }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var categorias by remember { mutableStateOf<List<CatalogoMobile>>(emptyList()) }
    var dificuldades by remember { mutableStateOf<List<CatalogoMobile>>(emptyList()) }
    var custos by remember { mutableStateOf<List<CatalogoMobile>>(emptyList()) }
    var porcoes by remember { mutableStateOf<List<CatalogoMobile>>(emptyList()) }
    var unidades by remember { mutableStateOf<List<CatalogoMobile>>(emptyList()) }
    var comunidades by remember { mutableStateOf<List<ComunidadeMobile>>(emptyList()) }
    var categoria by remember { mutableStateOf<CatalogoMobile?>(null) }
    var dificuldade by remember { mutableStateOf<CatalogoMobile?>(null) }
    var custo by remember { mutableStateOf<CatalogoMobile?>(null) }
    var porcao by remember { mutableStateOf<CatalogoMobile?>(null) }
    var comunidadeId by remember { mutableStateOf<Long?>(null) }
    val ingredientes = remember { mutableStateListOf<IngredienteFormulario>() }
    val passos = remember { mutableStateListOf("") }
    val tags = remember { mutableStateListOf<String>() }
    var nomeIngrediente by remember { mutableStateOf("") }
    var quantidadeIngrediente by remember { mutableStateOf("1") }
    var unidadeIngrediente by remember { mutableStateOf<CatalogoMobile?>(null) }
    var tagInput by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(true) }
    var enviando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf("") }
    val escolherFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { fotoUri = it }

    LaunchedEffect(Unit) {
        try {
            categorias = IntegracaoRepository.carregarCatalogo(context, "categoria", "categoria")
            dificuldades = IntegracaoRepository.carregarCatalogo(context, "dificuldade", "dificuldade")
            custos = IntegracaoRepository.carregarCatalogo(context, "custo", "custo")
            porcoes = IntegracaoRepository.carregarCatalogo(context, "porcao", "porcao")
            unidades = IntegracaoRepository.carregarCatalogo(context, "unidade_medida", "unidade_medida")
            comunidades = runCatching { IntegracaoRepository.carregarMinhasComunidades(context) }.getOrDefault(emptyList())
            categoria = categorias.firstOrNull()
            dificuldade = dificuldades.firstOrNull()
            custo = custos.firstOrNull()
            porcao = porcoes.firstOrNull()
            unidadeIngrediente = unidades.firstOrNull()
        } catch (e: Exception) { erro = e.message ?: "Não foi possível carregar os dados do formulário." }
        carregando = false
    }

    Column(Modifier.fillMaxSize().background(FundoIntegrado)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹", fontSize = 28.sp, modifier = Modifier.clickable(onClick = onVoltar).padding(end = 12.dp), color = MarromIntegrado)
                Text("Criar receita", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
            }
            Text("Etapa $etapa de 3", color = VerdeIntegrado, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            if (carregando) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = VerdeIntegrado)
            when (etapa) {
                1 -> {
                    OutlinedTextField(titulo, { titulo = it.take(50) }, modifier = Modifier.fillMaxWidth(), label = { Text("Nome da receita") })
                    OutlinedTextField(descricao, { descricao = it.take(200) }, modifier = Modifier.fillMaxWidth().height(120.dp), label = { Text("Descrição") })
                    OutlinedTextField(tempo, { tempo = it.filter(Char::isDigit).take(3) }, modifier = Modifier.fillMaxWidth(), label = { Text("Tempo em minutos (1 a 720)") })
                    SelecaoCatalogo("Categoria", categorias, categoria, { categoria = it })
                    SelecaoCatalogo("Dificuldade", dificuldades, dificuldade, { dificuldade = it })
                    SelecaoCatalogo("Custo", custos, custo, { custo = it })
                    SelecaoCatalogo("Porções", porcoes, porcao, { porcao = it })
                    OutlinedButton(onClick = { escolherFoto.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(if (fotoUri == null) "Selecionar foto da receita" else "Foto selecionada") }
                }
                2 -> {
                    Text("Ingredientes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
                    ingredientes.forEachIndexed { index, item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${item.quantidade} ${item.unidade.nome} • ${item.nome}", color = MarromIntegrado, modifier = Modifier.weight(1f))
                            Text("×", color = Color(0xFFB3261E), modifier = Modifier.clickable { ingredientes.removeAt(index) }.padding(8.dp))
                        }
                    }
                    OutlinedTextField(nomeIngrediente, { nomeIngrediente = it.take(35) }, modifier = Modifier.fillMaxWidth(), label = { Text("Ingrediente") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(quantidadeIngrediente, { quantidadeIngrediente = it.take(10) }, modifier = Modifier.weight(1f), label = { Text("Quantidade") })
                        Spacer(Modifier.width(8.dp))
                        SelecaoCatalogo("Unidade", unidades, unidadeIngrediente, { unidadeIngrediente = it }, Modifier.weight(1.3f))
                    }
                    Button(onClick = {
                        val qtd = quantidadeIngrediente.replace(',', '.').toDoubleOrNull()
                        if (nomeIngrediente.isNotBlank() && qtd != null && qtd > 0 && unidadeIngrediente != null) {
                            ingredientes.add(IngredienteFormulario(nomeIngrediente.trim(), quantidadeIngrediente, unidadeIngrediente!!))
                            nomeIngrediente = ""; quantidadeIngrediente = "1"
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("Adicionar ingrediente", color = Color.White) }
                }
                else -> {
                    Text("Modo de preparo", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
                    passos.forEachIndexed { index, passo ->
                        OutlinedTextField(passo, { passos[index] = it }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), label = { Text("Passo ${index + 1}") })
                    }
                    OutlinedButton(onClick = { passos.add("") }, modifier = Modifier.fillMaxWidth()) { Text("Adicionar passo") }
                    OutlinedTextField(tagInput, { tagInput = it.take(25) }, modifier = Modifier.fillMaxWidth(), label = { Text("Adicionar tag (opcional)") })
                    OutlinedButton(onClick = { val tag = tagInput.trim().removePrefix("#"); if (tag.isNotBlank() && tag !in tags) tags.add(tag); tagInput = "" }, modifier = Modifier.fillMaxWidth()) { Text("Adicionar tag") }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) { tags.forEach { tag -> FilterChip(selected = true, onClick = { tags.remove(tag) }, label = { Text("#$tag ×") }) } }
                    Text("Comunidade (opcional)", color = MarromIntegrado, fontWeight = FontWeight.SemiBold)
                    ComunidadeDropdown(comunidades, comunidadeId, { comunidadeId = it })
                }
            }
            if (erro.isNotBlank()) Text(erro, color = Color(0xFFB3261E), modifier = Modifier.padding(vertical = 8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (etapa > 1) OutlinedButton(onClick = { etapa-- }, modifier = Modifier.weight(1f)) { Text("Voltar") }
                Button(onClick = {
                    erro = ""
                    when (etapa) {
                        1 -> if (titulo.isBlank() || descricao.isBlank() || fotoUri == null || categoria == null || tempo.toIntOrNull()?.let { it in 1..720 } != true || dificuldade == null || custo == null || porcao == null) erro = "Preencha os dados, selecione uma foto e informe um tempo entre 1 e 720 minutos." else etapa = 2
                        2 -> if (ingredientes.isEmpty()) erro = "Adicione ao menos um ingrediente." else etapa = 3
                        else -> {
                            if (passos.isEmpty() || passos.any { it.isBlank() }) erro = "Preencha todas as etapas do modo de preparo."
                            else if (!enviando) scope.launch {
                                enviando = true
                                try {
                                    val fotoUrl = enviarImagem(context, fotoUri!!)
                                    val tempoMin = tempo.toInt()
                                    val body = JSONObject()
                                        .put("titulo", titulo.trim())
                                        .put("descricao", descricao.trim())
                                        .put("tempo", String.format("%02d:%02d:00", tempoMin / 60, tempoMin % 60))
                                        .put("foto", fotoUrl)
                                        .put("video", "")
                                        .put("id_custo", custo!!.id)
                                        .put("id_dificuldade", dificuldade!!.id)
                                        .put("id_porcao", porcao!!.id)
                                        .put("id_usuario", SessaoDataStore(context).obterIdUsuario())
                                    val ingredientesJson = JSONArray()
                                    ingredientes.forEach { ingredientesJson.put(JSONObject().put("nome", it.nome).put("quantidade", it.quantidade).put("id_unidade_medida", it.unidade.id)) }
                                    val passosJson = JSONArray()
                                    passos.forEachIndexed { index, texto -> passosJson.put(JSONObject().put("metodo_preparo", texto.trim()).put("ordem_preparo", index + 1)) }
                                    val categoriasJson = JSONArray().put(JSONObject().put("id", categoria!!.id))
                                    val comunidadesJson = JSONArray()
                                    comunidadeId?.let { comunidadesJson.put(JSONObject().put("id", it)) }
                                    val tagsJson = JSONArray()
                                    tags.forEach { tagsJson.put(JSONObject().put("nome_tag", it)) }
                                    body.put("ingredientes", ingredientesJson).put("modo_preparo", passosJson).put("categoria", categoriasJson).put("comunidade", comunidadesJson).put("tags", tagsJson)
                                    val id = IntegracaoRepository.criarReceita(context, body)
                                    if (id <= 0L) throw ApiException("A API não retornou o ID da receita criada.")
                                    onConcluido(id)
                                } catch (e: Exception) { erro = e.message ?: "Não foi possível publicar a receita." }
                                finally { enviando = false }
                            }
                        }
                    }
                }, modifier = Modifier.weight(1f), enabled = !enviando, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) {
                    Text(if (etapa < 3) "Próxima etapa" else if (enviando) "Publicando..." else "Publicar receita", color = Color.White)
                }
            }
        }
        BarraNavegacao(null, onAbrirInicio, onAbrirBusca, onAbrirComunidades, onAbrirGeladeira, onAbrirChefinho, {})
    }
}

@Composable
private fun SelecaoCatalogo(
    titulo: String,
    opcoes: List<CatalogoMobile>,
    selecionado: CatalogoMobile?,
    onSelecionar: (CatalogoMobile) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth(), enabled = opcoes.isNotEmpty()) {
            Text("$titulo: ${selecionado?.nome ?: "Selecione"}", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opcoes.forEach { item -> DropdownMenuItem(text = { Text(item.nome) }, onClick = { onSelecionar(item); expandido = false }) }
        }
    }
}

@Composable
private fun ComunidadeDropdown(
    comunidades: List<ComunidadeMobile>,
    selecionado: Long?,
    onSelecionar: (Long?) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth()) {
            Text(comunidades.firstOrNull { it.id == selecionado }?.nome ?: "Nenhuma")
        }
        DropdownMenu(expandido, onDismissRequest = { expandido = false }) {
            DropdownMenuItem(text = { Text("Nenhuma") }, onClick = { onSelecionar(null); expandido = false })
            comunidades.forEach { item -> DropdownMenuItem(text = { Text(item.nome) }, onClick = { onSelecionar(item.id); expandido = false }) }
        }
    }
}

@Composable
private fun CartaoReceitaIntegrado(receita: ReceitaMobile, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column {
            if (receita.foto.isNotBlank()) AsyncImage(model = receita.foto, contentDescription = receita.titulo, modifier = Modifier.fillMaxWidth().height(170.dp), contentScale = ContentScale.Crop)
            Column(Modifier.padding(14.dp)) {
                Text(receita.titulo, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MarromIntegrado)
                Text("${receita.categoria} • ${receita.tempo} • ${receita.dificuldade}", color = CinzaIntegrado, fontSize = 12.sp)
                Text("Por ${receita.autor} • ${receita.curtidas} curtidas", color = CinzaIntegrado, fontSize = 11.sp)
                if (receita.compatibilidade > 0) Text("${receita.compatibilidade}% compatível", color = VerdeIntegrado, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CartaoComunidadeIntegrado(
    comunidade: ComunidadeMobile,
    onParticipar: () -> Unit,
    onClick: () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.clickable(onClick = onClick).padding(14.dp)) {
            Text(comunidade.nome, color = MarromIntegrado, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(comunidade.descricao, color = CinzaIntegrado, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text("${comunidade.membros} membros${if (comunidade.categoria.isNotBlank()) " • ${comunidade.categoria}" else ""}", color = CinzaIntegrado, fontSize = 11.sp)
            if (comunidade.foto.isNotBlank()) AsyncImage(comunidade.foto, comunidade.nome, Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
            if (!comunidade.participa) Button(onClick = onParticipar, colors = ButtonDefaults.buttonColors(containerColor = VerdeIntegrado)) { Text("Participar", color = Color.White) }
            else OutlinedButton(onClick = onParticipar) { Text("Sair da comunidade") }
        }
    }
}

@Composable
private fun TextoEstadoVazio(texto: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = CinzaIntegrado, fontSize = 13.sp)
    }
}

private suspend fun enviarImagem(context: android.content.Context, uri: Uri): String {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw ApiException("Não foi possível ler a imagem selecionada.")
    if (bytes.isEmpty()) throw ApiException("A imagem selecionada está vazia.")
    return ImagemRepository().enviarFoto(bytes)
}
