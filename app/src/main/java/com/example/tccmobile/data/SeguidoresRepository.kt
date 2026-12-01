package com.example.tccmobile.data

import android.content.Context
import org.json.JSONArray

data class UsuarioLista(
    val id: Long,
    val nome: String,
    val username: String,
    val fotoPerfilUrl: String
)

object SeguidoresRepository {

    suspend fun listarSeguidores(context: Context): List<UsuarioLista> =
        listar(context, "seguidores", "seguidores")

    suspend fun listarSeguindo(context: Context): List<UsuarioLista> =
        listar(context, "seguindos", "seguindo")

    private suspend fun listar(context: Context, caminho: String, chave: String): List<UsuarioLista> {
        val idUsuario = SessaoDataStore(context).obterIdUsuario()
        if (idUsuario <= 0L) throw ApiException("Sua sessão expirou. Entre novamente.", 401)

        val resposta = ApiClient.request(ApiConfig.API_ENTRE_PANELAS, "usuarios/$caminho/$idUsuario")
        val array = resposta.optJSONObject("response")?.optJSONArray(chave) ?: JSONArray()

        return buildList {
            for (i in 0 until array.length()) {
                val usuario = array.optJSONObject(i) ?: continue
                add(
                    UsuarioLista(
                        id = usuario.optLong("id"),
                        nome = usuario.textoOuVazio("nome"),
                        username = usuario.textoOuVazio("username"),
                        fotoPerfilUrl = usuario.textoOuVazio("foto_perfil")
                    )
                )
            }
        }
    }
}
