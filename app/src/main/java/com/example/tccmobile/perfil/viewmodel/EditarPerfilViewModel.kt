package com.example.tccmobile.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tccmobile.data.ImagemRepository
import com.example.tccmobile.data.PerfilRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EditarPerfilUiState(
    val nome: String = "",
    val usuario: String = "",
    val bio: String = "",
    val bannerUrl: String = "",
    val fotoPerfilUrl: String = "",
    val enviandoBanner: Boolean = false,
    val enviandoFoto: Boolean = false,
    val salvando: Boolean = false,
    val salvo: Boolean = false,
    val erro: String? = null
)

class EditarPerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val imagemRepositorio = ImagemRepository()

    private val _estado = MutableStateFlow(EditarPerfilUiState())
    val estado: StateFlow<EditarPerfilUiState> = _estado.asStateFlow()

    fun carregar() {
        viewModelScope.launch {
            try {
                val perfil = PerfilRepository.carregarPerfilCompleto(context, null).perfil
                _estado.update {
                    it.copy(
                        nome = perfil.nome,
                        usuario = perfil.usuario,
                        bio = perfil.bio,
                        bannerUrl = perfil.bannerUrl,
                        fotoPerfilUrl = perfil.fotoPerfilUrl,
                        erro = null
                    )
                }
            } catch (e: Exception) {
                _estado.update { it.copy(erro = e.message ?: "Erro ao carregar perfil.") }
            }
        }
    }

    fun alterarNome(nome: String) {
        _estado.update { it.copy(nome = nome.take(150)) }
    }

    fun alterarUsuario(usuario: String) {
        _estado.update { it.copy(usuario = usuario.removePrefix("@").take(20)) }
    }

    fun alterarBio(bio: String) {
        _estado.update { it.copy(bio = bio.take(200)) }
    }

    fun selecionarBanner(uri: Uri) {
        viewModelScope.launch {
            _estado.update { it.copy(enviandoBanner = true, erro = null) }
            try {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                } ?: throw IllegalStateException("Imagem indisponível.")
                val url = imagemRepositorio.enviarFoto(bytes)
                _estado.update { it.copy(bannerUrl = url.take(2000), enviandoBanner = false) }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(enviandoBanner = false, erro = "Não foi possível enviar a capa. Tente novamente.")
                }
            }
        }
    }


    fun selecionarFoto(uri: Uri) {
        viewModelScope.launch {
            _estado.update { it.copy(enviandoFoto = true, erro = null) }
            try {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                } ?: throw IllegalStateException("Imagem indisponível.")
                val url = imagemRepositorio.enviarFoto(bytes)
                _estado.update { it.copy(fotoPerfilUrl = url.take(2000), enviandoFoto = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(enviandoFoto = false, erro = "Não foi possível enviar a foto de perfil. Tente novamente.") }
            }
        }
    }

    fun salvar() {
        val atual = _estado.value

        if (atual.nome.isBlank() || atual.usuario.isBlank()) {
            _estado.update { it.copy(erro = "Preencha o nome e o nome de usuário.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(salvando = true, erro = null) }
            try {
                PerfilRepository.salvarPerfil(
                    context,
                    atual.nome,
                    atual.usuario,
                    atual.bio,
                    atual.bannerUrl.takeIf { it.isNotBlank() },
                    atual.fotoPerfilUrl.takeIf { it.isNotBlank() }
                )
                _estado.update { it.copy(salvando = false, salvo = true) }
            } catch (e: Exception) {
                _estado.update { it.copy(salvando = false, erro = e.message ?: "Erro ao atualizar perfil.") }
            }
        }
    }

    fun limparErro() {
        _estado.update { it.copy(erro = null) }
    }
}
