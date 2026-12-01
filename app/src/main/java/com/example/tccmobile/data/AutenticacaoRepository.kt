package com.example.tccmobile.data

import android.content.Context
import org.json.JSONObject

object AutenticacaoRepository {

    suspend fun entrar(context: Context, email: String, senha: String) {
        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_ENTRE_PANELAS,
            path = "auth/login",
            method = "POST",
            body = JSONObject().put("email", email).put("senha", senha)
        )

        val usuario = resposta.optJSONObject("response") ?: JSONObject()
        val token = usuario.textoOuVazio("token")
        val idUsuario = usuario.optLong("id")

        if (token.isBlank() || idUsuario <= 0L) {
            throw ApiException("A API não retornou os dados necessários para iniciar a sessão.")
        }

        SessaoDataStore(context).salvarSessao(
            token = token,
            idUsuario = idUsuario,
            nome = usuario.textoOuVazio("nome"),
            username = usuario.textoOuVazio("username"),
            email = usuario.textoOuVazio("email").ifBlank { email }
        )
    }

    suspend fun registrar(
        nome: String,
        usuario: String,
        email: String,
        senha: String,
        dataNascimento: String,
        fotoUrl: String
    ): Long {
        val body = JSONObject()
            .put("nome", nome)
            .put("username", usuario)
            .put("email", email)
            .put("senha", senha)
            .put("data_nascimento", dataNascimento)
        if (fotoUrl.isNotBlank()) body.put("foto_perfil", fotoUrl)

        val resposta = ApiClient.request(ApiConfig.API_ENTRE_PANELAS, "auth/registro", "POST", body)
        val id = resposta.optJSONObject("response")?.optLong("id") ?: 0L
        if (id <= 0L) throw ApiException("A API não retornou o usuário cadastrado.")
        return id
    }

    suspend fun verificarEmail(idUsuario: Long, codigo: String): String {
        val resposta = ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "auth/$idUsuario/verificar-email/",
            "POST",
            JSONObject().put("codigo", codigo)
        )
        val token = resposta.optJSONObject("response")?.textoOuVazio("token").orEmpty()
        if (token.isBlank()) throw ApiException("A API não retornou a sessão após verificar o e-mail.")
        return token
    }

    suspend fun reenviarCodigo(idUsuario: Long) {
        ApiClient.request(ApiConfig.API_ENTRE_PANELAS, "auth/$idUsuario/reenviar-codigo", "POST")
    }

    suspend fun solicitarRecuperacaoSenha(email: String) {
        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "auth/recuperar-senha",
            "POST",
            JSONObject().put("email", email)
        )
    }

    suspend fun verificarCodigoRecuperacao(email: String, codigo: String) {
        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "auth/verificar-codigo-reset",
            "POST",
            JSONObject().put("email", email).put("codigo", codigo)
        )
    }

    suspend fun redefinirSenha(email: String, codigo: String, novaSenha: String) {
        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "auth/redefinir-senha",
            "POST",
            JSONObject().put("email", email).put("codigo", codigo).put("nova_senha", novaSenha)
        )
    }

    suspend fun solicitarAlteracaoEmail(token: String, senha: String, novoEmail: String) {
        val resposta = ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/me/alterar-email",
            "POST",
            JSONObject().put("senha", senha).put("email", novoEmail),
            token
        )
        if (resposta.optJSONObject("response")?.optBoolean("email_enviado", true) == false) {
            throw ApiException("Não foi possível enviar o código para o novo e-mail.")
        }
    }

    suspend fun confirmarAlteracaoEmail(token: String, codigo: String): String {
        val resposta = ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/me/confirmar-alteracao-email",
            "POST",
            JSONObject().put("codigo", codigo),
            token
        )
        return resposta.optJSONObject("response")?.textoOuVazio("email").orEmpty()
    }
}
