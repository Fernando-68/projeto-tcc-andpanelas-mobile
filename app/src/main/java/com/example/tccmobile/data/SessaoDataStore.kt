package com.example.tccmobile.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessaoDataStore by preferencesDataStore(name = "sessao_entrepanelas")

class SessaoDataStore(context: Context) {
    private val dataStore = context.applicationContext.sessaoDataStore

    suspend fun salvarSessao(
        token: String,
        idUsuario: Long,
        nome: String,
        username: String,
        email: String
    ) {
        dataStore.edit { preferencias ->
            preferencias[CHAVE_TOKEN] = token
            preferencias[CHAVE_ID_USUARIO] = idUsuario
            preferencias[CHAVE_NOME] = nome
            preferencias[CHAVE_USERNAME] = username
            preferencias[CHAVE_EMAIL] = email
        }
    }

    suspend fun obterToken(): String = dataStore.data.first()[CHAVE_TOKEN].orEmpty()

    suspend fun obterIdUsuario(): Long = dataStore.data.first()[CHAVE_ID_USUARIO] ?: 0L

    suspend fun obterUsuario(): UsuarioSessao {
        val preferencias = dataStore.data.first()
        return UsuarioSessao(
            id = preferencias[CHAVE_ID_USUARIO] ?: 0L,
            nome = preferencias[CHAVE_NOME].orEmpty(),
            username = preferencias[CHAVE_USERNAME].orEmpty(),
            email = preferencias[CHAVE_EMAIL].orEmpty()
        )
    }

    suspend fun salvarConversasChefinho(json: String) {
        dataStore.edit { preferencias ->
            val idUsuario = preferencias[CHAVE_ID_USUARIO] ?: return@edit
            preferencias[chaveConversasChefinho(idUsuario)] = json
        }
    }

    suspend fun obterConversasChefinho(): String {
        val preferencias = dataStore.data.first()
        val idUsuario = preferencias[CHAVE_ID_USUARIO] ?: return ""
        return preferencias[chaveConversasChefinho(idUsuario)].orEmpty()
    }

    suspend fun limparSessao() {
        dataStore.edit {
            it.remove(CHAVE_TOKEN)
            it.remove(CHAVE_ID_USUARIO)
            it.remove(CHAVE_NOME)
            it.remove(CHAVE_USERNAME)
            it.remove(CHAVE_EMAIL)
        }
    }

    companion object {
        private val CHAVE_TOKEN = stringPreferencesKey("token_jwt")
        private val CHAVE_ID_USUARIO = longPreferencesKey("id_usuario")
        private val CHAVE_NOME = stringPreferencesKey("nome_usuario")
        private val CHAVE_USERNAME = stringPreferencesKey("username_usuario")
        private val CHAVE_EMAIL = stringPreferencesKey("email_usuario")
        private fun chaveConversasChefinho(idUsuario: Long) =
            stringPreferencesKey("conversas_chefinho_$idUsuario")
    }
}

data class UsuarioSessao(
    val id: Long,
    val nome: String,
    val username: String,
    val email: String
)
