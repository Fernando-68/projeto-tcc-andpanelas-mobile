package com.example.tccmobile

import android.net.Uri
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tccmobile.cadastro.CadastroScreen
import com.example.tccmobile.data.EmailDataStore
import com.example.tccmobile.data.AutenticacaoRepository
import com.example.tccmobile.home.HomeScreen
import com.example.tccmobile.comunidades.ComunidadesScreen as ComunidadesScreenIntegrada
import com.example.tccmobile.comunidades.DetalheComunidadeScreen
import com.example.tccmobile.comunidades.CriarComunidadeScreen
import com.example.tccmobile.geladeira.GeladeiraScreen as GeladeiraScreenIntegrada
import com.example.tccmobile.criar_receita.NovaReceitaScreen
import com.example.tccmobile.criar_receita.NovaReceitaIngredientesScreen
import com.example.tccmobile.criar_receita.NovaReceitaPreparoScreen
import com.example.tccmobile.criar_receita.RascunhoReceita
import com.example.tccmobile.data.ConteudoRepository
import com.example.tccmobile.data.SessaoDataStore
import org.json.JSONArray
import org.json.JSONObject
import com.example.tccmobile.perfil.EditarInformacoesScreen
import com.example.tccmobile.perfil.EditarPerfilScreen
import com.example.tccmobile.perfil.PerfilScreen
import com.example.tccmobile.ui.theme.PlayfairDisplay
import com.example.tccmobile.ui.theme.TCCMobileTheme
import kotlinx.coroutines.launch
import com.example.tccmobile.chefinho.ChefinhoScreen
import com.example.tccmobile.viewmodel.AutenticacaoViewModel
import com.example.tccmobile.viewmodel.ModoVerificacao
import com.example.tccmobile.lista_compras.ListaComprasScreen
import com.example.tccmobile.navigation.Routes
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TCCMobileTheme {
                val navController = rememberNavController()
                val autenticacao: AutenticacaoViewModel = viewModel()
                val contexto = LocalContext.current
                val escopo = rememberCoroutineScope()
                var rascunhoReceita by remember { mutableStateOf(RascunhoReceita()) }
                var receitaEditandoId by remember { mutableStateOf<Long?>(null) }

                // NAVEGAÇÃO ENTRE AS QUATRO ÁREAS PRINCIPAIS

                fun navegarParaSecao(rota: String) {
                    navController.navigate(rota) {
                        popUpTo(Routes.HOME) {
                            this.saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                fun voltarParaInicio() {
                    val voltou = navController.popBackStack(Routes.HOME, false)
                    if (!voltou) navegarParaSecao(Routes.HOME)
                }

                Box(
                    modifier = Modifier.fillMaxSize().pointerInput(navController) {
                        var deslocamento = 0f
                        var iniciouNaBorda = false
                        detectHorizontalDragGestures(
                            onDragStart = { iniciouNaBorda = it.x <= 48.dp.toPx(); deslocamento = 0f },
                            onHorizontalDrag = { _, drag -> if (iniciouNaBorda) deslocamento += drag },
                            onDragEnd = { if (iniciouNaBorda && deslocamento > 100.dp.toPx()) navController.popBackStack(); iniciouNaBorda = false; deslocamento = 0f },
                            onDragCancel = { iniciouNaBorda = false; deslocamento = 0f }
                        )
                    }
                ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.LOGIN
                ) {
                    composable(
                        route = Routes.LOGIN
                    ) {
                        LoginScreen(
                            onCadastrarClick = {
                                navController.navigate(Routes.CADASTRO)
                            },
                            onEsqueceuSenhaClick = {
                                navController.navigate(Routes.ESQUECEU_SENHA)
                            },
                            onLoginSucesso = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.LOGIN) {
                                        this.inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.CADASTRO
                    ) {
                        CadastroScreen(
                            autenticacao = autenticacao,
                            onVoltarLogin = {
                                navController.popBackStack()
                            },
                            onCadastroConcluido = { email ->
                                navController.navigate(
                                    Routes.VERIFICACAO_CODIGO.replace("{email}", Uri.encode(email))
                                )
                            },
                            onAbrirTermos = {
                                navController.navigate(Routes.TERMOS_PRIVACIDADE)
                            }
                        )
                    }

                    composable(Routes.TERMOS_PRIVACIDADE) {
                        TermosPrivacidadeScreen(
                            onvoltar = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = Routes.VERIFICACAO_CODIGO,
                        arguments = listOf(navArgument("email") { type = NavType.StringType })
                    ) { entrada ->
                        VerificacaoCodigoScreen(
                            email = entrada.arguments?.getString("email") ?: "",
                            modo = ModoVerificacao.CADASTRO,
                            autenticacao = autenticacao,
                            onConfirmado = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.LOGIN) { this.inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.ESQUECEU_SENHA) {
                        EsqueceuSenhaScreen(
                            autenticacao = autenticacao,
                            onVoltarLogin = {
                                navController.popBackStack()
                            },
                            onEnviarCodigo = { email ->
                                navController.navigate(
                                    Routes.CODIGO_RECUPERACAO.replace("{email}", Uri.encode(email))
                                )
                            }
                        )
                    }

                    composable(
                        route = Routes.CODIGO_RECUPERACAO,
                        arguments = listOf(navArgument("email") { type = NavType.StringType })
                    ) { entrada ->
                        val emailRecebido = entrada.arguments?.getString("email") ?: ""
                        CodigoRecuperacaoScreen(
                            email = emailRecebido,
                            autenticacao = autenticacao,
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onVerificarCodigo = { codigo ->
                                navController.navigate(Routes.novaSenha(emailRecebido, codigo))
                            }
                        )
                    }

                    composable(
                        route = Routes.NOVA_SENHA,
                        arguments = listOf(
                            navArgument("email") { type = NavType.StringType },
                            navArgument("codigo") { type = NavType.StringType }
                        )
                    ) { entrada ->
                        NovaSenhaScreen(
                            email = entrada.arguments?.getString("email") ?: "",
                            codigo = entrada.arguments?.getString("codigo") ?: "",
                            autenticacao = autenticacao,
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onSucesso = {
                                if (!navController.popBackStack(Routes.LOGIN, false)) {
                                    navController.popBackStack(Routes.EDITAR_INFORMACOES, false)
                                }
                            }
                        )
                    }

                    composable(Routes.HOME) {

                        HomeScreen(
                            onAbrirDetalheReceita = { receitaId ->
                                navController.navigate(Routes.detalheReceita(receitaId))
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirComunidades = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            },
                            onAbrirGeladeira = {
                                navegarParaSecao(Routes.GELADEIRA)
                            },
                            onVerTodasReceitas = {
                                navController.navigate(Routes.RECEITAS_RAPIDAS)
                            },
                            onAbrirPerfil = {
                                navController.navigate(Routes.PERFIL)
                            },
                                onAbrirChefinho = {
                                navegarParaSecao(Routes.CHEFINHO)
                            },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) },
                            onAbrirUsuario = { id -> navController.navigate(Routes.perfilUsuario(id)) }
                        )
                    }

                    composable(Routes.BUSCA) {

                        BuscaScreen(
                            onAbrirDetalheReceita = { receitaId ->
                                navController.navigate(Routes.detalheReceita(receitaId))
                            },
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirComunidades = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            },
                            onAbrirGeladeira = {
                                navegarParaSecao(Routes.GELADEIRA)
                            },
                            onAbrirChefinho = {
                                navegarParaSecao(Routes.CHEFINHO)
                            },
                            onAbrirPerfil = { id -> navController.navigate(Routes.perfilUsuario(id)) },
                            onAbrirComunidade = { id -> navController.navigate(Routes.detalheComunidade(id)) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }

                    composable(Routes.COMUNIDADES) {

                        ComunidadesScreenIntegrada(
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirGeladeira = {
                                navegarParaSecao(Routes.GELADEIRA)
                            },
                            onCriarComunidade = { navController.navigate(Routes.CRIAR_COMUNIDADE) },
                            onAbrirComunidade = { id -> navController.navigate(Routes.detalheComunidade(id)) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }

                    composable(Routes.GELADEIRA) {

                        GeladeiraScreenIntegrada(
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirComunidades = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            },
                            onAbrirDetalheReceita = { id -> navController.navigate(Routes.detalheReceita(id)) },
                            onAbrirPerfil = { id -> navController.navigate(Routes.perfilUsuario(id)) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }

                    composable(
                        route = Routes.DETALHE_RECEITA,
                        arguments = listOf(
                            navArgument("receitaId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->

                        val receitaId = backStackEntry.arguments?.getLong("receitaId") ?: 0L

                        DetalheReceitaScreen(
                            receitaId = receitaId,
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onInicioClick = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onBuscarClick = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onComunidadesClick = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            },
                            onGeladeiraClick = {
                                navegarParaSecao(Routes.GELADEIRA)
                            },
                            onChefinhoClick = {
                                navegarParaSecao(Routes.CHEFINHO)
                            },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) },
                            onAbrirPerfil = { id -> navController.navigate(Routes.perfilUsuario(id)) },
                            onEditarReceita = { id -> navController.navigate(Routes.editarReceita(id)) }
                        )
                    }

                    composable(Routes.PERFIL) {
                        PerfilScreen(
                            usuarioId = null,
                            onEditarPerfil = {
                                navController.navigate(Routes.EDITAR_PERFIL)
                            },
                            onAbrirConfiguracoes = {
                                navController.navigate(Routes.EDITAR_INFORMACOES)
                            },
                            onAbrirListaCompras = {
                                navController.navigate(Routes.LISTA_COMPRAS)
                            },
                            onAbrirReceita = { receitaId ->
                                navController.navigate(Routes.detalheReceita(receitaId))
                            },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) },
                            onAbrirComunidade = { id -> navController.navigate(Routes.detalheComunidade(id)) },
                            onAbrirOutroPerfil = { id -> navController.navigate(Routes.perfilUsuario(id)) }
                        )
                    }

                    composable(
                        route = Routes.PERFIL_USUARIO,
                        arguments = listOf(
                            navArgument("usuarioId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->
                        PerfilScreen(
                            usuarioId = backStackEntry.arguments?.getLong("usuarioId"),
                            onEditarPerfil = {},
                            onAbrirConfiguracoes = {},
                            onAbrirReceita = { receitaId ->
                                navController.navigate(Routes.detalheReceita(receitaId))
                            },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) },
                            onAbrirComunidade = { id -> navController.navigate(Routes.detalheComunidade(id)) },
                            onAbrirOutroPerfil = { id -> navController.navigate(Routes.perfilUsuario(id)) }
                        )
                    }

                    composable(Routes.EDITAR_PERFIL) {
                        EditarPerfilScreen(
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onSalvo = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.EDITAR_INFORMACOES) {
                        EditarInformacoesScreen(
                            autenticacao = autenticacao,
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onAbrirCodigoSenha = { email ->
                                navController.navigate(
                                    Routes.CODIGO_RECUPERACAO.replace("{email}", Uri.encode(email))
                                )
                            },
                            onAbrirConfirmacaoEmail = { novoEmail ->
                                navController.navigate(
                                    Routes.CONFIRMAR_ALTERACAO.replace("{email}", Uri.encode(novoEmail))
                                )
                            }
                        )
                    }

                    composable(
                        route = Routes.CONFIRMAR_ALTERACAO,
                        arguments = listOf(navArgument("email") { type = NavType.StringType })
                    ) { entrada ->
                        VerificacaoCodigoScreen(
                            email = entrada.arguments?.getString("email") ?: "",
                            modo = ModoVerificacao.ALTERAR_EMAIL,
                            autenticacao = autenticacao,
                            onConfirmado = {
                                navController.popBackStack(Routes.EDITAR_INFORMACOES, false)
                            }
                        )
                    }

                    composable(Routes.LISTA_COMPRAS) {
                        ListaComprasScreen(
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }

                    composable(
                        route = Routes.DETALHE_COMUNIDADE,
                        arguments = listOf(navArgument("comunidadeId") { type = NavType.LongType })
                    ) { entrada ->
                        DetalheComunidadeScreen(
                            comunidadeId = entrada.arguments?.getLong("comunidadeId") ?: 0L,
                            onAbrirReceita = { id -> navController.navigate(Routes.detalheReceita(id)) },
                            onAbrirPerfil = { id -> navController.navigate(Routes.perfilUsuario(id)) },
                            onVoltar = { navController.popBackStack() },
                            onDenunciar = {},
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) },
                            onEditarComunidade = { navController.navigate(Routes.editarComunidade(entrada.arguments?.getLong("comunidadeId") ?: 0L)) },
                            onCompartilhar = {
                                val id = entrada.arguments?.getLong("comunidadeId") ?: 0L
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Comunidade Entre Panelas")
                                    putExtra(Intent.EXTRA_TEXT, "Confira a comunidade no Entre Panelas. ID: $id")
                                }
                                startActivity(Intent.createChooser(intent, "Compartilhar comunidade"))
                            }
                        )
                    }

                    composable(Routes.CRIAR_COMUNIDADE) {
                        CriarComunidadeScreen(
                            onVoltar = { navController.popBackStack() },
                            onCriarComunidade = { nome, descricao, categoria, foto, banner ->
                                escopo.launch {
                                    runCatching {
                                        val categorias = ConteudoRepository.carregarCategoriasComunidade(contexto)
                                        val categoriaId = categorias.firstOrNull { it.nome.equals(categoria, true) }?.id
                                            ?: error("Categoria da comunidade não encontrada.")
                                        ConteudoRepository.criarComunidade(contexto, nome, descricao, categoriaId, foto, banner)
                                    }.onSuccess { id ->
                                        navController.popBackStack()
                                        if (id > 0L) navController.navigate(Routes.detalheComunidade(id))
                                    }.onFailure {
                                        Toast.makeText(contexto, it.message ?: "Não foi possível criar a comunidade.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }


                    composable(
                        route = Routes.EDITAR_COMUNIDADE,
                        arguments = listOf(navArgument("comunidadeId") { type = NavType.LongType })
                    ) { entrada ->
                        val comunidadeId = entrada.arguments?.getLong("comunidadeId") ?: 0L
                        CriarComunidadeScreen(
                            comunidadeId = comunidadeId,
                            onVoltar = { navController.popBackStack() },
                            onCriarComunidade = { _, _, _, _, _ -> },
                            onSalvarEdicao = { id, nome, descricao, categoria, foto, banner ->
                                escopo.launch {
                                    runCatching {
                                        val categorias = ConteudoRepository.carregarCategoriasComunidade(contexto)
                                        val categoriaId = categorias.firstOrNull { it.nome.equals(categoria, true) }?.id
                                            ?: error("Categoria da comunidade não encontrada.")
                                        ConteudoRepository.atualizarComunidade(contexto, id, nome, descricao, categoriaId, foto, banner)
                                    }.onSuccess {
                                        navController.popBackStack()
                                        navController.navigate(Routes.detalheComunidade(comunidadeId))
                                    }.onFailure {
                                        Toast.makeText(contexto, it.message ?: "Não foi possível salvar a comunidade.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }

                    composable(
                        route = Routes.EDITAR_RECEITA,
                        arguments = listOf(navArgument("receitaId") { type = NavType.LongType })
                    ) { entrada ->
                        val id = entrada.arguments?.getLong("receitaId") ?: 0L
                        var carregando by remember(id) { mutableStateOf(true) }
                        LaunchedEffect(id) {
                            runCatching { ConteudoRepository.buscarReceita(contexto, id) }.onSuccess { receita ->
                                val numerosTempo = Regex("\\d+").findAll(receita.tempo).map { it.value.toInt() }.toList()
                                val minutos = when {
                                    receita.tempo.contains("h", true) && numerosTempo.size > 1 -> numerosTempo[0] * 60 + numerosTempo[1]
                                    receita.tempo.contains("h", true) && numerosTempo.isNotEmpty() -> numerosTempo[0] * 60
                                    numerosTempo.isNotEmpty() -> numerosTempo[0]
                                    else -> 30
                                }
                                rascunhoReceita = RascunhoReceita(
                                    etapa1 = com.example.tccmobile.criar_receita.DadosReceitaEtapa1(
                                        receita.titulo, receita.descricao, receita.categoria, receita.dificuldade, receita.custo,
                                        minutos.toString(), receita.porcoes.filter(Char::isDigit), receita.foto, receita.video
                                    ),
                                    ingredientes = receita.ingredientes.map { com.example.tccmobile.criar_receita.IngredienteReceitaForm(it.nome, it.unidade, it.quantidade) },
                                    etapa3 = com.example.tccmobile.criar_receita.DadosReceitaEtapa3(receita.etapas, receita.tags, receita.comunidade.ifBlank { "Nenhuma" })
                                )
                                receitaEditandoId = id
                                navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) { popUpTo(Routes.EDITAR_RECEITA) { inclusive = true } }
                            }.onFailure {
                                Toast.makeText(contexto, it.message ?: "Não foi possível carregar a receita.", Toast.LENGTH_LONG).show()
                                navController.popBackStack()
                            }
                            carregando = false
                        }
                        if (carregando) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.CircularProgressIndicator()
                            }
                        }
                    }

                    composable(Routes.CRIAR_RECEITA_ETAPA1) {
                        NovaReceitaScreen(
                            dadosIniciais = rascunhoReceita.etapa1,
                            onClose = { navController.popBackStack() },
                            onNext = { dados ->
                                rascunhoReceita = rascunhoReceita.copy(etapa1 = dados)
                                navController.navigate(Routes.CRIAR_RECEITA_ETAPA2)
                            },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) }
                        )
                    }

                    composable(Routes.CRIAR_RECEITA_ETAPA2) {
                        NovaReceitaIngredientesScreen(
                            ingredientesIniciais = rascunhoReceita.ingredientes,
                            onClose = { navController.popBackStack(Routes.HOME, false) },
                            onBack = { navController.popBackStack() },
                            onNext = { ingredientes ->
                                rascunhoReceita = rascunhoReceita.copy(ingredientes = ingredientes)
                                navController.navigate(Routes.CRIAR_RECEITA_ETAPA3)
                            },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) }
                        )
                    }

                    composable(Routes.CRIAR_RECEITA_ETAPA3) {
                        NovaReceitaPreparoScreen(
                            dadosIniciais = rascunhoReceita.etapa3,
                            modoEdicao = receitaEditandoId != null,
                            onClose = { navController.popBackStack(Routes.HOME, false) },
                            onBack = { navController.popBackStack() },
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirChefinho = { navegarParaSecao(Routes.CHEFINHO) },
                            onPublish = { etapa3 ->
                                rascunhoReceita = rascunhoReceita.copy(etapa3 = etapa3)
                                escopo.launch {
                                    runCatching {
                                        val dados = rascunhoReceita.etapa1 ?: error("Dados da receita não encontrados.")
                                        val finalizacao = rascunhoReceita.etapa3 ?: etapa3
                                        val tempoMinutos = dados.tempo.toIntOrNull()?.takeIf { it in 1..720 }
                                            ?: error("O tempo de preparo deve estar entre 1 e 720 minutos.")
                                        val categorias = ConteudoRepository.carregarCategoriasReceita(contexto)
                                        val dificuldades = ConteudoRepository.carregarDificuldades(contexto)
                                        val custos = ConteudoRepository.carregarCustos(contexto)
                                        val porcoes = ConteudoRepository.carregarPorcoes(contexto)
                                        val unidades = ConteudoRepository.carregarUnidades(contexto)
                                        val categoriaId = categorias.firstOrNull { it.nome.equals(dados.categoria, true) }?.id ?: error("Categoria inválida.")
                                        val dificuldadeId = dificuldades.firstOrNull { it.nome.equals(dados.dificuldade, true) }?.id ?: error("Dificuldade inválida.")
                                        val custoId = custos.firstOrNull { it.nome.equals(dados.custo, true) }?.id ?: error("Custo inválido.")
                                        val porcaoId = porcoes.firstOrNull { it.nome.filter(Char::isDigit).toIntOrNull() == dados.porcoes.toIntOrNull() }?.id
                                            ?: porcoes.firstOrNull { it.nome.equals(dados.porcoes, true) }?.id
                                            ?: error("Quantidade de porções inválida.")
                                        val userId = SessaoDataStore(contexto).obterIdUsuario()
                                        val ingredientesJson = JSONArray()
                                        rascunhoReceita.ingredientes.forEach { ingrediente ->
                                            val nomeIngrediente = ingrediente.nome.trim().takeIf { it.isNotBlank() && it.length <= 35 }
                                                ?: error("Informe um ingrediente com até 35 caracteres.")
                                            val quantidade = ingrediente.quantidade.toIntOrNull()?.takeIf { it in 1..1000 }
                                                ?: error("A quantidade dos ingredientes deve estar entre 1 e 1000.")
                                            val unidadeId = unidades.firstOrNull { it.nome.equals(ingrediente.unidade, true) }?.id
                                                ?: error("Unidade de medida não encontrada: ${ingrediente.unidade}")
                                            ingredientesJson.put(JSONObject().put("nome", nomeIngrediente).put("quantidade", quantidade.toString()).put("id_unidade_medida", unidadeId))
                                        }
                                        val etapasJson = JSONArray()
                                        finalizacao.etapas.forEachIndexed { index, texto ->
                                            etapasJson.put(JSONObject().put("metodo_preparo", texto).put("ordem_preparo", index + 1))
                                        }
                                        val payload = JSONObject()
                                            .put("titulo", dados.titulo)
                                            .put("descricao", dados.descricao)
                                            .put("tempo", "${(tempoMinutos / 60).toString().padStart(2, '0')}:${(tempoMinutos % 60).toString().padStart(2, '0')}:00")
                                            .put("foto", dados.foto)
                                            .put("video", dados.video)
                                            .put("id_porcao", porcaoId)
                                            .put("id_dificuldade", dificuldadeId)
                                            .put("id_custo", custoId)
                                            .put("id_usuario", userId)
                                            .put("ingredientes", ingredientesJson)
                                            .put("modo_preparo", etapasJson)
                                            .put("categoria", JSONArray().put(JSONObject().put("id", categoriaId)))
                                        val tags = JSONArray()
                                        finalizacao.tags.forEach { tags.put(JSONObject().put("nome_tag", it)) }
                                        payload.put("tags", tags)
                                        if (finalizacao.comunidade != "Nenhuma") {
                                            val comunidade = ConteudoRepository.listarMinhasComunidades(contexto).firstOrNull { it.nome == finalizacao.comunidade }
                                                ?: error("Comunidade selecionada não encontrada.")
                                            payload.put("comunidade", JSONArray().put(JSONObject().put("id", comunidade.id)))
                                        } else if (receitaEditandoId != null) {
                                            payload.put("comunidade", JSONArray())
                                        }
                                        val editando = receitaEditandoId
                                        if (editando != null) {
                                            ConteudoRepository.atualizarReceita(contexto, editando, payload)
                                            editando
                                        } else {
                                            ConteudoRepository.publicarReceita(contexto, payload)
                                        }
                                    }.onSuccess { receitaId ->
                                        Toast.makeText(contexto, if (receitaEditandoId != null) "Receita atualizada com sucesso." else "Receita publicada com sucesso.", Toast.LENGTH_SHORT).show()
                                        rascunhoReceita = RascunhoReceita()
                                        receitaEditandoId = null
                                        navController.navigate(Routes.detalheReceita(receitaId)) {
                                            popUpTo(Routes.CRIAR_RECEITA_ETAPA1) { this.inclusive = true }
                                        }
                                    }.onFailure {
                                        Toast.makeText(contexto, it.message ?: "Não foi possível salvar a receita.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        )
                    }

                    composable(Routes.CHEFINHO) {
                        ChefinhoScreen(
                            onAbrirInicio = { voltarParaInicio() },
                            onAbrirBusca = { navegarParaSecao(Routes.BUSCA) },
                            onAbrirComunidades = { navegarParaSecao(Routes.COMUNIDADES) },
                            onAbrirGeladeira = { navegarParaSecao(Routes.GELADEIRA) },
                            onAbrirReceita = { receitaId ->
                                navController.navigate(Routes.detalheReceita(receitaId))
                            },
                            onCriarReceita = { receitaEditandoId = null; rascunhoReceita = RascunhoReceita(); navController.navigate(Routes.CRIAR_RECEITA_ETAPA1) }
                        )
                    }

                    composable(Routes.RECEITAS_RAPIDAS) {
                        ReceitasRapidasScreen(
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onAbrirReceita = { receitaId ->
                                navController.navigate(
                                    Routes.detalheReceita(receitaId)
                                )
                            }
                        )
                    }
                }
                }
            }
        }
    }
}



private val Fundo = Color(0xFFFFFCF8)
private val Marrom = Color(0xFF38251A)
private val CinzaTexto = Color(0xFF9A887D)
private val Verde = Color(0xFF6BC2A5)
private val VerdeEscuro = Color(0xFF57AE91)
private val Borda = Color(0xFFEDE2D0)
private val Amarelo = Color(0xFFE7A52E)
private val VermelhoErro = Color(0xFFB3261E)

@Composable
fun LoginScreen(
    onCadastrarClick: () -> Unit,
    onEsqueceuSenhaClick: () -> Unit,
    onLoginSucesso: () -> Unit
) {

    var email by rememberSaveable { mutableStateOf("") }

    var senha by rememberSaveable { mutableStateOf("") }

    var senhaVisivel by rememberSaveable { mutableStateOf(false) }

    var tentouEntrar by rememberSaveable { mutableStateOf(false) }

    var emailFoiValidado by rememberSaveable { mutableStateOf(false) }

    var mensagemResultado by rememberSaveable { mutableStateOf("") }
    var carregandoLogin by rememberSaveable { mutableStateOf(false) }

    val emailFocusRequester = remember {
        FocusRequester()
    }

    val senhaFocusRequester = remember {
        FocusRequester()
    }

    val focusManager = LocalFocusManager.current


    // VALIDAÇÕES DE CAMPO

    val emailValido= validarEmail(email)
    val senhaValida = validarSenha(senha)


    val formularioValido = emailValido && senhaValida

    val mostrarErroEmail =
        email.isNotBlank() && (emailFoiValidado || tentouEntrar) && !emailValido

    val mostrarErroSenha =
        tentouEntrar && !senhaValida

    val context = LocalContext.current
    val emailDataStore = remember {
        EmailDataStore(context)
    }
    val coroutineScope = rememberCoroutineScope()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // HERO

        HeroArea()


        // FORMULÁRIO

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 30.dp,
                    end = 30.dp,
                    top = 18.dp,
                    bottom = 12.dp
                )
        ) {

            // TÍTULO

            Text(
                text = "Bem-vindo de volta!",
                color = Marrom,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Entre na sua conta para continuar",
                color = CinzaTexto,
                fontSize = 17.sp
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // E-MAIL

            Text(
                text = "E-mail",
                color = Marrom,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = email,

                onValueChange = {
                    email = it
                    mensagemResultado = ""
                },

                modifier = Modifier.fillMaxWidth()
                    .focusRequester(emailFocusRequester)
                    .onFocusChanged { foco ->
                        if (!foco.isFocused) {
                            emailFoiValidado = true
                        }
                    },

                placeholder = {
                    Text(
                        text = "seu@email",
                        color = CinzaTexto,
                        fontSize = 17.sp
                    )
                },

                singleLine = true,

                isError = mostrarErroEmail,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),

                keyboardActions = KeyboardActions(
                    onNext = {
                       emailFoiValidado = true

                        if (emailValido) {
                            senhaFocusRequester.requestFocus()
                        } else {
                            emailFocusRequester.requestFocus()
                        }
                    }
                ),

                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Borda,
                    focusedBorderColor = Verde,
                    errorBorderColor = VermelhoErro,
                    unfocusedContainerColor = Fundo,
                    focusedContainerColor = Fundo,
                    errorContainerColor = Fundo,
                    cursorColor = Verde
                ),

                supportingText = {
                    if (mostrarErroEmail) {
                        Text(
                            text = "E-mail inválido. Use apenas letras minúsculas e números antes de @gmail.com, seguindo as regras de cadastro.",
                            color = VermelhoErro,
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }
                }
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // SENHA

            Text(
                text = "Senha",
                color = Marrom,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            OutlinedTextField(
                value = senha,

                onValueChange = {
                    senha = it
                },

                modifier = Modifier.fillMaxWidth()
                    .focusRequester(senhaFocusRequester),

                placeholder = {
                    Text(
                        text = "Digite sua senha",
                        color = CinzaTexto,
                        fontSize = 17.sp
                    )
                },

                singleLine = true,

                isError = mostrarErroSenha,

                visualTransformation = if (senhaVisivel) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),

                keyboardActions = KeyboardActions(
                    onDone = {
                        tentouEntrar = true
                        focusManager.clearFocus()
                    }
                ),

                trailingIcon = {
                    TextButton(
                        onClick = {
                            senhaVisivel = !senhaVisivel
                        }
                    ) {
                        Text(
                            text = if (senhaVisivel) {
                                "Ocultar"
                            } else {
                                "Mostrar"
                            },
                            color = Verde,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },

                shape = androidx.compose.foundation.shape.RoundedCornerShape(
                    18.dp
                ),

                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Borda,
                    focusedBorderColor = Verde,
                    errorBorderColor = VermelhoErro,
                    unfocusedContainerColor = Fundo,
                    focusedContainerColor = Fundo,
                    errorContainerColor = Fundo,
                    cursorColor = Verde
                ),

                supportingText = {
                    if (mostrarErroSenha) {
                        Text(
                            text = "A senha deve possuir pelo menos 8 caracteres, uma letra maiúscula, um número e um caractere especial.",
                            color = VermelhoErro
                        )
                    }
                }
            )

            // ESQUECEU A SENHA

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        onEsqueceuSenhaClick()
                    }
                ) {
                    Text(
                        text = "Esqueci a senha",
                        color = Verde,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // BOTÃO ENTRAR

            Button(
                onClick = {
                    tentouEntrar = true
                    emailFoiValidado = true
                    mensagemResultado = ""

                    when {

                        !emailValido -> {
                            emailFocusRequester.requestFocus()
                        }

                        !senhaValida -> {
                            senhaFocusRequester.requestFocus()
                        }
                        else -> {
                            focusManager.clearFocus()
                            carregandoLogin = true

                            coroutineScope.launch {
                                try {
                                    AutenticacaoRepository.entrar(
                                        context = context,
                                        email = email.trim(),
                                        senha = senha
                                    )
                                    emailDataStore.salvarEmail(email.trim())
                                    onLoginSucesso()
                                } catch (erro: Exception) {
                                    mensagemResultado = erro.message ?: "Não foi possível entrar na sua conta."
                                } finally {
                                    carregandoLogin = false
                                }
                            }
                        }
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !carregandoLogin,

                shape = androidx.compose.foundation.shape.RoundedCornerShape(
                    18.dp
                ),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Verde,
                    disabledContentColor = Verde.copy(
                        alpha = 0.45f
                    ),
                    contentColor = Color.White,
                    disabledContainerColor = Color.White.copy(
                        alpha = 0.75f
                    )
                )
            ) {
                Text(
                    text = if (carregandoLogin) "Entrando..." else "Entrar",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (mensagemResultado.isNotBlank()) {
                Text(
                    text = mensagemResultado,
                    color = VermelhoErro,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            // CADASTRO

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Não tem conta?",
                    color = CinzaTexto,
                    fontSize = 17.sp
                )

                TextButton(
                    onClick = onCadastrarClick
                ) {
                    Text(
                        text = "Cadastre-se",
                        color = Verde,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}


// HERO DA TELA DE LOGIN


@Composable
fun HeroArea() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        // Imagem de fundo
        Image(
            painter = painterResource(id = R.drawable.hero_area),
            contentDescription = "Pessoa cozinhando",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Escurecimento da imagem
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.38f))
        )

        // Logo e frase na ordem do protótipo
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            // Logo original
            Image(
                painter = painterResource(
                    id = R.drawable.logo_panelas
                ),
                contentDescription = "Logo &Panelas",
                modifier = Modifier
                    .width(270.dp)
                    .height(70.dp),
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterStart
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Frase com as cores do protótipo
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("Conecte-se pela ")
                    }

                    withStyle(
                        SpanStyle(
                            color = Amarelo,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("cozinha.")
                    }
                },
                fontFamily = PlayfairDisplay,
                fontSize = 27.sp,
                lineHeight = 34.sp
            )
        }
    }
}


private fun validarEmail(email: String): Boolean {

    val emailNormalizado = email.trim()

    // Precisa terminar exatamente com @gmail.com
    if (!emailNormalizado.endsWith("@gmail.com")) {
        return false
    }

    // Separa o nome de usuário do domínio
    val nomeUsuario = emailNormalizado.substringBefore("@")

    // Permite somente letras minúsculas, números e pontos.
    // Não permite pontos no início, no final ou consecutivos.
    val padraoUsuario = Regex(
        "^[a-z0-9]+(\\.[a-z0-9]+)*$"
    )

    if (!padraoUsuario.matches(nomeUsuario)) {
        return false
    }

    // Os pontos não são considerados para o limite de caracteres.
    val usuarioSemPontos = nomeUsuario.replace(".", "")

    // Gmail exige entre 6 e 30 caracteres no nome de usuário.
    if (usuarioSemPontos.length !in 6..30) {
        return false
    }

    // Conta letras e números.
    val quantidadeLetras = usuarioSemPontos.count {
        it in 'a'..'z'
    }

    val quantidadeNumeros = usuarioSemPontos.count {
        it in '0'..'9'
    }

    // Não permite nomes de usuário compostos somente por números.
    if (quantidadeLetras == 0) {
        return false
    }

    // Não permite somente uma letra acompanhada de números.
    if (quantidadeLetras == 1 && quantidadeNumeros > 0) {
        return false
    }

    return true
}

private fun validarSenha(senha: String): Boolean {
    val temMaiuscula = senha.any { it.isUpperCase() }
    val temNumero = senha.any { it.isDigit() }
    val temEspecial = senha.any {
        !it.isLetterOrDigit() && !it.isWhitespace()
    }

    return senha.length >= 8 &&
            temMaiuscula &&
            temNumero &&
            temEspecial
}