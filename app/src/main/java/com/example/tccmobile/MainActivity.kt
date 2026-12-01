package com.example.tccmobile

import android.net.Uri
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
import com.example.tccmobile.comunidades.ComunidadesScreen
import com.example.tccmobile.comunidades.CriarComunidadeScreen
import com.example.tccmobile.comunidades.DenunciarComunidadeScreen
import com.example.tccmobile.comunidades.DetalheComunidadeScreen
import com.example.tccmobile.comunidades.DetalheReceitaComunidadeScreen
import com.example.tccmobile.data.EmailDataStore
import com.example.tccmobile.geladeira.GeladeiraScreen
import com.example.tccmobile.home.HomeScreen
import com.example.tccmobile.navigation.Routes
import com.example.tccmobile.perfil.EditarInformacoesScreen
import com.example.tccmobile.perfil.EditarPerfilScreen
import com.example.tccmobile.perfil.PerfilScreen
import com.example.tccmobile.ui.theme.PlayfairDisplay
import com.example.tccmobile.ui.theme.TCCMobileTheme
import kotlinx.coroutines.launch
import com.example.tccmobile.geladeira.DetalheReceitaGeladeiraScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TCCMobileTheme {

                val navController = rememberNavController()

                // NAVEGAÇÃO ENTRE AS QUATRO ÁREAS PRINCIPAIS

                fun navegarParaSecao(rota: String) {

                    navController.navigate(rota) {

                        popUpTo(Routes.HOME) {
                            saveState = true
                        }

                        launchSingleTop = true
                        restoreState = true
                    }
                }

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
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = Routes.CADASTRO
                    ) {
                        CadastroScreen(
                            onVoltarLogin = {
                                navController.popBackStack()
                            },
                            onCadastroConcluido = { email ->
                                navController.navigate(
                                    Routes.VERIFICACAO_CODIGO.replace(
                                        "{email}",
                                        Uri.encode(email)
                                    )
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
                        arguments = listOf(
                            navArgument("email") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val emailRecebido =
                            backStackEntry.arguments?.getString("email") ?: ""

                        VerificacaoCodigoScreen(
                            email = emailRecebido,
                            onVerificarClick = { codigo ->
                                if (codigo == "000000") {
                                    navController.navigate(Routes.HOME) {

                                        // Remove as telas de autenticação da pilha de navegação.

                                        popUpTo(Routes.LOGIN) {
                                            inclusive = true
                                        }

                                        launchSingleTop = true
                                    }
                                }
                            },
                            onReenviarCodigo = {
                                // Reenvio simulado.
                                // A integração com a API será implementada futuramente.
                            }
                        )
                    }

                    composable(Routes.ESQUECEU_SENHA) {
                        EsqueceuSenhaScreen(
                            onVoltarLogin = {
                                navController.popBackStack()
                            },
                            onEnviarCodigo = { email ->
                                navController.navigate(
                                    Routes.CODIGO_RECUPERACAO.replace(
                                        "{email}",
                                        Uri.encode(email)
                                    )
                                )
                            }
                        )
                    }

                    composable(
                        route = Routes.CODIGO_RECUPERACAO,
                        arguments = listOf(
                            navArgument("email") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val emailRecebido =
                            backStackEntry.arguments?.getString("email") ?: ""

                        CodigoRecuperacaoScreen(
                            email = emailRecebido,
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onVerificarCodigo = { codigo ->
                                if (codigo == "000000") {
                                    navController.navigate(Routes.NOVA_SENHA)
                                }
                            },
                            onReenviarCodigo = {
                                // O reenvio do código será implementado posteriormente.
                            }
                        )
                    }

                    composable(Routes.NOVA_SENHA) {
                        NovaSenhaScreen(
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onSalvarNovaSenha = { senha, confirmarSenha ->

                                // Simulação de redefinição de senha.
                                // A persistência real será implementada com a API.

                                Toast.makeText(
                                    this@MainActivity,
                                    "Senha redefinida com sucesso! (simulação)",
                                    Toast.LENGTH_LONG
                                ).show()

                                navController.navigate(Routes.LOGIN) {

                                    popUpTo(Routes.LOGIN) {
                                        inclusive = true
                                    }

                                    launchSingleTop = true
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
                            }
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
                            }
                        )
                    }



                    composable(Routes.COMUNIDADES) {
                        ComunidadesScreen(
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirGeladeira = {
                                navegarParaSecao(Routes.GELADEIRA)
                            },
                            onCriarComunidade = {
                                navController.navigate(Routes.CRIAR_COMUNIDADE)
                            },
                            onAbrirComunidade = {
                                navController.navigate(
                                    Routes.detalheComunidade("Veganos Criativos")
                                )
                            }
                        )
                    }



                    composable(Routes.CRIAR_COMUNIDADE) {

                        CriarComunidadeScreen(
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onCriarComunidade = { nome, descricao, categoria ->

                                // Criação simulada.
                                // Posteriormente, enviaremos os dados ao ViewModel e à API.

                                Toast.makeText(
                                    this@MainActivity,
                                    "Comunidade criada com sucesso!",
                                    Toast.LENGTH_LONG
                                ).show()

                                navController.popBackStack()
                            },
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirComunidades = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            },
                            onAbrirGeladeira = {
                                navegarParaSecao(Routes.GELADEIRA)
                            }
                        )
                    }


                    composable(
                        route = Routes.DETALHE_COMUNIDADE,
                        arguments = listOf(
                            navArgument("nomeComunidade") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val nomeComunidade =
                            backStackEntry.arguments?.getString("nomeComunidade")
                                ?: "Veganos Criativos"

                        DetalheComunidadeScreen(
                            nomeComunidade = nomeComunidade,

                            onVoltar = {
                                navController.popBackStack()
                            },

                            onAbrirReceita = { receitaId ->
                                navController.navigate(
                                    Routes.detalheReceitaComunidade(receitaId)
                                )
                            },

                            onDenunciar = {
                                navController.navigate(
                                    Routes.denunciarComunidade(nomeComunidade)
                                )
                            },

                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },

                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },

                            onAbrirGeladeira = {
                                navegarParaSecao(Routes.GELADEIRA)
                            }
                        )
                    }

                    composable(
                        route = Routes.DETALHE_RECEITA_COMUNIDADE,
                        arguments = listOf(
                            navArgument("receitaId") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val receitaId = backStackEntry.arguments
                            ?.getString("receitaId")
                            ?: "pao-de-queijo-vegano"

                        DetalheReceitaComunidadeScreen(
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
                            }
                        )
                    }


                    composable(
                        route = Routes.DENUNCIAR_COMUNIDADE,
                        arguments = listOf(
                            navArgument("nomeComunidade") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val nomeComunidade =
                            backStackEntry.arguments?.getString("nomeComunidade") ?: ""

                        DenunciarComunidadeScreen(
                            nomeComunidade = nomeComunidade,
                            onCancelar = {
                                navController.popBackStack()
                            },
                            onEnviarDenuncia = { motivo, detalhes ->

                                // Denúncia simulada.
                                // Posteriormente, enviaremos os dados ao ViewModel e à API.

                                Toast.makeText(
                                    this@MainActivity,
                                    "Denúncia enviada para análise.",
                                    Toast.LENGTH_LONG
                                ).show()

                                navController.popBackStack()
                            }
                        )
                    }


                    // TELA GELADEIRA

                    composable(Routes.GELADEIRA) {

                        GeladeiraScreen(
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirComunidades = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            },
                            onAbrirDetalheReceita = { receitaId ->
                                navController.navigate(
                                    Routes.detalheReceitaGeladeira(receitaId)
                                )
                            }
                        )
                    }


// DETALHE DA RECEITA DA GELADEIRA

                    composable(
                        route = Routes.DETALHE_RECEITA_GELADEIRA,
                        arguments = listOf(
                            navArgument("receitaId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->

                        val receitaId = backStackEntry.arguments
                            ?.getLong("receitaId") ?: 0L

                        DetalheReceitaGeladeiraScreen(
                            receitaId = receitaId,
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onAbrirInicio = {
                                navegarParaSecao(Routes.HOME)
                            },
                            onAbrirBusca = {
                                navegarParaSecao(Routes.BUSCA)
                            },
                            onAbrirComunidades = {
                                navegarParaSecao(Routes.COMUNIDADES)
                            }
                        )
                    }


// DETALHE DAS RECEITAS PRINCIPAIS

                    composable(
                        route = Routes.DETALHE_RECEITA,
                        arguments = listOf(
                            navArgument("receitaId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->

                        val receitaId = backStackEntry.arguments
                            ?.getLong("receitaId") ?: 0L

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
                            }
                        )
                    }


// PERFIL DO USUÁRIO

                    composable(Routes.PERFIL) {

                        PerfilScreen(
                            usuarioId = null,
                            onEditarPerfil = {
                                navController.navigate(Routes.EDITAR_PERFIL)
                            },
                            onAbrirConfiguracoes = {
                                navController.navigate(Routes.EDITAR_INFORMACOES)
                            },
                            onAbrirReceita = { receitaId ->
                                navController.navigate(
                                    Routes.detalheReceita(receitaId)
                                )
                            }
                        )
                    }


// PERFIL DE OUTRO USUÁRIO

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
                                navController.navigate(
                                    Routes.detalheReceita(receitaId)
                                )
                            }
                        )
                    }


// EDITAR PERFIL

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


// EDITAR INFORMAÇÕES

                    composable(Routes.EDITAR_INFORMACOES) {

                        EditarInformacoesScreen(
                            onVoltar = {
                                navController.popBackStack()
                            },
                            onConfirmarAlteracao = { email ->
                                navController.navigate(
                                    Routes.CONFIRMAR_ALTERACAO.replace(
                                        "{email}",
                                        Uri.encode(email)
                                    )
                                )
                            }
                        )
                    }


// CONFIRMAR ALTERAÇÃO

                    composable(
                        route = Routes.CONFIRMAR_ALTERACAO,
                        arguments = listOf(
                            navArgument("email") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        VerificacaoCodigoScreen(
                            email = backStackEntry.arguments?.getString("email") ?: "",
                            onVerificarClick = { codigo ->
                                if (codigo == "000000") {
                                    navController.popBackStack()
                                }
                            },
                            onReenviarCodigo = {}
                        )
                    }


// RECEITAS RÁPIDAS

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

        val emailFocusRequester = remember {
            FocusRequester()
        }

        val senhaFocusRequester = remember {
            FocusRequester()
        }

        val focusManager = LocalFocusManager.current


        // VALIDAÇÕES DE CAMPO

        val emailValido = validarEmail(email)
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

                                coroutineScope.launch {

                                    emailDataStore.salvarEmail(email.trim())

                                    onLoginSucesso()
                                }

                                //futuramente chamada para o ViewModel
                                //ViewModel -> API
                            }
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),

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
                        text = "Entrar",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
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