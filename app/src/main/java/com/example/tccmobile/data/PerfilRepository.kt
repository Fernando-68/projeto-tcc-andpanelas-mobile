package com.example.tccmobile.data

import android.content.Context
import com.example.tccmobile.R
import org.json.JSONArray
import org.json.JSONObject

object PerfilRepository {

    suspend fun salvarPerfil(
        context: Context,
        nome: String,
        usuario: String,
        bio: String,
        bannerUrl: String? = null,
        fotoPerfilUrl: String? = null
    ) {
        val token = SessaoDataStore(context).obterToken()

        if (token.isBlank()) {
            throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        }

        val body = JSONObject()
            .put("nome", nome.trim())
            .put("username", usuario.trim().removePrefix("@"))
            .put("descricao", bio.trim())
        bannerUrl?.let { body.put("banner_url", it.take(2000)) }
        fotoPerfilUrl?.let { body.put("foto_perfil", it.take(2000)) }

        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/me",
            method = "PUT",
            body = body,
            token = token
        )
    }

    suspend fun salvarDataNascimento(
        context: Context,
        dataNascimento: String
    ) {
        val token = SessaoDataStore(context).obterToken()

        if (token.isBlank()) {
            throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        }

        val body = JSONObject()
            .put("data_nascimento", dataNascimento.trim())

        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/me",
            method = "PUT",
            body = body,
            token = token
        )
    }

    suspend fun carregarPerfilCompleto(context: Context, usuarioId: Long?): PerfilDados {
        val sessao = SessaoDataStore(context)
        val token = sessao.obterToken()
        if (token.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)

        val idLogado = sessao.obterIdUsuario()
        val caminhoPerfil = if (usuarioId == null) "usuarios/me" else "usuarios/$usuarioId"
        val respostaPerfil = ApiClient.request(ApiConfig.API_ENTRE_PANELAS, caminhoPerfil, token = token)
        val dadosPerfil = respostaPerfil.optJSONObject("response")?.optJSONObject("usuario")
            ?: respostaPerfil.optJSONObject("usuario")
            ?: respostaPerfil.optJSONObject("response")
            ?: throw ApiException("A API não retornou os dados do perfil.")

        val idPerfil = dadosPerfil.optLong("id").takeIf { it > 0L }
            ?: usuarioId
            ?: idLogado
        if (idPerfil <= 0L) throw ApiException("Não foi possível identificar o usuário do perfil.")

        val receitas = carregarLista(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/$idPerfil/receitas",
            "receitas",
            token
        ).map { receita ->
            ReceitaResumo(
                id = receita.optLong("id"),
                imagem = R.drawable.frango_ao_limao,
                titulo = receita.optString("titulo").ifBlank { receita.optString("nome", "Receita") },
                tempo = formatarTempo(receita.opt("tempo").takeUnless { it == JSONObject.NULL } ?: receita.opt("tempo_preparo")),
                imagemUrl = receita.optString("foto")
                    .ifBlank { receita.optString("imagem_url") }
                    .ifBlank { receita.optString("foto_url") }
                    .ifBlank { receita.optString("imagem") }
            )
        }.filter { it.id > 0L }

        val salvos = carregarLista(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/receitas/salvas/$idPerfil",
            "receitas",
            token
        ).map { receita ->
            ReceitaResumo(
                id = receita.optLong("id"),
                imagem = R.drawable.frango_ao_limao,
                titulo = receita.optString("titulo").ifBlank { receita.optString("nome", "Receita") },
                tempo = formatarTempo(receita.opt("tempo").takeUnless { it == JSONObject.NULL } ?: receita.opt("tempo_preparo")),
                imagemUrl = receita.optString("foto")
                    .ifBlank { receita.optString("imagem_url") }
                    .ifBlank { receita.optString("foto_url") }
                    .ifBlank { receita.optString("imagem") }
            )
        }.filter { it.id > 0L }

        val comunidades = carregarLista(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/comunidades/$idPerfil",
            "comunidade",
            token
        ).map { comunidade ->
            ComunidadeResumo(
                id = comunidade.optLong("id"),
                imagem = R.drawable.moqueca_baiana,
                nome = comunidade.optString("nome").ifBlank { comunidade.optString("titulo", "Comunidade") },
                membros = formatarContadorPerfil(comunidade.optLong("qtd_membros")),
                imagemUrl = comunidade.optString("foto_url")
                    .ifBlank { comunidade.optString("imagem_url") }
                    .ifBlank { comunidade.optString("foto_capa") }
            )
        }.filter { it.id > 0L }

        val perfil = PerfilUsuario(
            id = idPerfil,
            nome = dadosPerfil.textoOuVazio("nome").ifBlank { "Usuário" },
            usuario = dadosPerfil.textoOuVazio("username"),
            bio = dadosPerfil.textoOuVazio("descricao"),
            email = dadosPerfil.textoOuVazio("email"),
            dataNascimento = dadosPerfil.textoOuVazio("data_nascimento"),
            totalReceitas = dadosPerfil.optInt("qtd_receitas", receitas.size),
            seguidores = formatarContadorPerfil(dadosPerfil.optLong("qtd_seguidores")),
            totalSeguidores = dadosPerfil.optLong("qtd_seguidores"),
            seguindo = dadosPerfil.optInt("qtd_seguindo"),
            seguindoAgora = dadosPerfil.optBoolean("segue_usuario", false),
            fotoPerfilUrl = dadosPerfil.textoOuVazio("foto_perfil"),
            bannerUrl = dadosPerfil.textoOuVazio("banner_url")
        )

        return PerfilDados(perfil, receitas, salvos, comunidades)
    }

    suspend fun alternarSeguir(context: Context, usuarioId: Long, seguindo: Boolean): Boolean {
        val token = SessaoDataStore(context).obterToken()
        if (token.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)

        if (seguindo) {
            ApiClient.request(
                ApiConfig.API_ENTRE_PANELAS,
                "usuarios/deixar-seguir/$usuarioId",
                method = "DELETE",
                token = token
            )
            return false
        }

        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "usuarios/seguir/$usuarioId",
            method = "POST",
            token = token
        )
        return true
    }

    suspend fun enviarDenuncia(
        context: Context,
        usuarioId: Long,
        motivo: String,
        detalhes: String
    ) {
        val token = SessaoDataStore(context).obterToken()
        if (token.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)

        val body = JSONObject()
            .put("motivo", motivo.trim().take(50))
            .put("detalhe", detalhes.trim().take(200))

        ApiClient.request(
            ApiConfig.API_ENTRE_PANELAS,
            "denuncia/usuario/$usuarioId",
            method = "POST",
            body = body,
            token = token,
            timeoutMs = 65000
        )
    }

    private suspend fun carregarLista(
        baseUrl: String,
        path: String,
        chave: String,
        token: String
    ): List<JSONObject> {
        return try {
            val resposta = ApiClient.request(baseUrl, path, token = token)
            val objetoResposta = resposta.optJSONObject("response") ?: resposta
            val array = objetoResposta.optJSONArray(chave)
                ?: objetoResposta.optJSONArray("items")
                ?: objetoResposta.optJSONArray("resultados")
                ?: JSONArray()
            buildList {
                for (i in 0 until array.length()) {
                    array.optJSONObject(i)?.let { add(it) }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun formatarTempo(valor: Any?): String {
        if (valor == null || valor == JSONObject.NULL) return "Tempo não informado"
        if (valor is Number) return "${valor.toInt()} min"
        val texto = valor.toString().trim()
        val tempo = Regex("^(\\d{1,3}):(\\d{2})(?::\\d{2})?$").matchEntire(texto)
        if (tempo != null) {
            val total = (tempo.groupValues[1].toIntOrNull() ?: 0) * 60 + (tempo.groupValues[2].toIntOrNull() ?: 0)
            return if (total >= 60) "${total / 60}h ${total % 60}min" else "$total min"
        }
        return texto
    }

}

fun formatarContadorPerfil(valor: Long): String {
    return if (valor >= 1000L) {
        val numero = valor / 1000.0
        "${if (numero % 1.0 == 0.0) numero.toInt() else String.format("%.1f", numero)}k"
    } else {
        valor.toString()
    }
}

data class PerfilUsuario(
    val id: Long,
    val nome: String,
    val usuario: String,
    val bio: String,
    val email: String,
    val dataNascimento: String,
    val totalReceitas: Int,
    val seguidores: String,
    val seguindo: Int,
    val seguindoAgora: Boolean = false,
    val totalSeguidores: Long = 0L,
    val fotoPerfilUrl: String = "",
    val bannerUrl: String = ""
)

data class ComunidadeResumo(
    val id: Long,
    val imagem: Int,
    val nome: String,
    val membros: String,
    val imagemUrl: String = ""
)

data class PerfilDados(
    val perfil: PerfilUsuario,
    val receitas: List<ReceitaResumo>,
    val salvos: List<ReceitaResumo>,
    val comunidades: List<ComunidadeResumo>
)
