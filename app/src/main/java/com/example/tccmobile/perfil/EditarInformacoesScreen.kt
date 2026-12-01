package com.example.tccmobile.perfil

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tccmobile.viewmodel.AutenticacaoViewModel
import com.example.tccmobile.viewmodel.EditarInformacoesViewModel

@Composable
fun EditarInformacoesScreen(
    autenticacao: AutenticacaoViewModel,
    onVoltar: () -> Unit,
    onAbrirCodigoSenha: (String) -> Unit,
    onAbrirConfirmacaoEmail: (String) -> Unit,
    viewModel: EditarInformacoesViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val estadoAuth by autenticacao.estado.collectAsState()
    val contexto = LocalContext.current

    var dialogoEmailAberto by remember { mutableStateOf(false) }
    var novoEmail by remember { mutableStateOf("") }
    var senhaAtual by remember { mutableStateOf("") }
    var mensagemDialogo by remember { mutableStateOf("") }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.carregar()
    }

    LaunchedEffect(estado.erro) {
        estado.erro?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            viewModel.limparErro()
        }
    }

    LaunchedEffect(estadoAuth.erro) {
        estadoAuth.erro?.let {
            if (dialogoEmailAberto) {
                mensagemDialogo = it.mensagem
            } else {
                Toast.makeText(contexto, it.mensagem, Toast.LENGTH_LONG).show()
            }
            autenticacao.limparErro()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PerfilFundo)
    ) {
        CabecalhoPerfilEdicao(
            titulo = "Editar informações",
            subtitulo = "Altere seus dados de acesso e informações pessoais",
            onVoltar = onVoltar
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Dados de acesso", color = PerfilMarrom, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)

            CampoLeitura(
                rotulo = "E-mail",
                valor = estado.email,
                acao = "Alterar",
                onAcao = {
                    mensagemDialogo = ""
                    autenticacao.limparErro()
                    dialogoEmailAberto = true
                }
            )

            CampoLeitura(
                rotulo = "Senha",
                valor = "••••••••••••",
                acao = "Alterar",
                onAcao = {
                    autenticacao.solicitarCodigoRecuperacao(estado.email) {
                        onAbrirCodigoSenha(estado.email)
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(PerfilBorda)
            )

            Text(text = "Informações pessoais", color = PerfilMarrom, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)

            if (estado.editandoData) {
                CampoPerfil(
                    rotulo = "Data de nascimento (dd/mm/aaaa)",
                    valor = estado.dataNascimento,
                    onValorAlterado = viewModel::alterarData
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::cancelarEdicaoData,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Cancelar", color = PerfilCinza, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = viewModel::salvarData,
                        modifier = Modifier.weight(1f),
                        enabled = !estado.salvando,
                        colors = ButtonDefaults.buttonColors(containerColor = PerfilVerdeEscuro)
                    ) {
                        Text(text = "Salvar data", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                CampoLeitura(
                    rotulo = "Data de nascimento",
                    valor = estado.dataNascimento.ifBlank { "Não informada" },
                    acao = "Alterar",
                    onAcao = viewModel::iniciarEdicaoData
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF7F4EE))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Sua data de nascimento não aparece no seu perfil público. Usamos apenas para privacidade e verificação da conta.",
                    color = PerfilMarrom,
                    fontSize = 13.sp
                )
            }

            Text(
                text = "Para alterar e-mail ou senha, enviaremos um código de confirmação para o e-mail atual antes de concluir a mudança.",
                color = PerfilCinza,
                fontSize = 12.sp
            )
        }
    }

    if (dialogoEmailAberto) {
        AlertDialog(
            onDismissRequest = { dialogoEmailAberto = false },
            containerColor = Color.White,
            title = {
                Text(text = "Alterar e-mail", color = PerfilMarrom, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CampoPerfil(
                        rotulo = "Novo e-mail",
                        valor = novoEmail,
                        onValorAlterado = { novoEmail = it }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "Senha atual", color = PerfilMarrom, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = senhaAtual,
                            onValueChange = { senhaAtual = it },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                    if (mensagemDialogo.isNotEmpty()) {
                        Text(text = mensagemDialogo, color = PerfilVermelho, fontSize = 12.sp)
                    }
                    Text(
                        text = "Enviaremos um código para o novo e-mail para confirmar a troca.",
                        color = PerfilCinza,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val emailLimpo = novoEmail.trim()
                        when {
                            !emailValido(emailLimpo) -> {
                                mensagemDialogo = "Informe um e-mail válido."
                            }
                            emailLimpo.equals(estado.email, ignoreCase = true) -> {
                                mensagemDialogo = "Este já é o seu e-mail atual."
                            }
                            senhaAtual.isBlank() -> {
                                mensagemDialogo = "Informe sua senha atual."
                            }
                            else -> autenticacao.solicitarAlteracaoEmail(senhaAtual, emailLimpo) {
                                dialogoEmailAberto = false
                                novoEmail = ""
                                senhaAtual = ""
                                mensagemDialogo = ""
                                onAbrirConfirmacaoEmail(emailLimpo)
                            }
                        }
                    },
                    enabled = !estadoAuth.carregando,
                    colors = ButtonDefaults.buttonColors(containerColor = PerfilVerdeEscuro)
                ) {
                    Text(text = "Enviar código", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { dialogoEmailAberto = false }) {
                    Text(text = "Cancelar", color = PerfilCinza, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

private fun emailValido(email: String): Boolean =
    Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(email)
