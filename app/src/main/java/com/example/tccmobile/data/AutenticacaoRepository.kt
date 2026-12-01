package com.example.tccmobile.data

import android.content.Context
import org.json.JSONObject

object AutenticacaoRepository {
    suspend fun entrar(context: Context, email: String, senha: String) {
        val body = JSONObject()
            .put("email", email)
            .put("senha", senha)

        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_ENTRE_PANELAS,
            path = "auth/login",
            method = "POST",
            body = body
        )

        val usuario = resposta.optJSONObject("response") ?: JSONObject()
        val token = usuario.optString("token")
        val idUsuario = usuario.optLong("id")

        if (token.isBlank() || idUsuario <= 0L) {
            throw ApiException("A API não retornou os dados necessários para iniciar a sessão.")
        }

        SessaoDataStore(context).salvarSessao(
            token = token,
            idUsuario = idUsuario,
            nome = usuario.optString("nome"),
            username = usuario.optString("username"),
            email = usuario.optString("email", email)
        )
    }
}
