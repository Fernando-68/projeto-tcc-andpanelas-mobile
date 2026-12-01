package com.example.tccmobile.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

 data class ReceitaChefinho(
    val id: Long,
    val imagem: Int,
    val titulo: String,
    val tempo: String,
    val dificuldade: String
)

data class MensagemChefinho(
    val id: Long,
    val texto: String,
    val doUsuario: Boolean,
    val receita: ReceitaChefinho? = null
)

data class ConversaChefinho(
    val id: Long,
    val titulo: String,
    val mensagens: List<MensagemChefinho> = emptyList()
)

object ChefinhoRepository {

    suspend fun verificarStatus(): Boolean {
        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_CHEFINHO_STATUS,
            method = "GET",
            timeoutMs = 8000
        )

        return resposta.optBoolean("success", false)
    }

    suspend fun listarConversas(context: Context): List<ConversaChefinho> {
        val sessao = SessaoDataStore(context)
        val token = sessao.obterToken()
        val idUsuario = sessao.obterIdUsuario()

        if (token.isBlank() || idUsuario <= 0L) {
            throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        }

        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_CHEFINHO_CONVERSAS,
            path = "?id_usuario=$idUsuario",
            method = "GET",
            token = token,
            timeoutMs = 15000
        )

        val dados = resposta.optJSONObject("response") ?: resposta
        val listaJson = dados.optJSONArray("conversas")
            ?: dados.optJSONArray("dados")
            ?: resposta.optJSONArray("conversas")
            ?: resposta.optJSONArray("dados")
            ?: throw ApiException("A API não retornou a lista de conversas.")

        val conversasApi = parseConversas(listaJson)
        val conversasLocais = listarConversasLocais(context).associateBy { it.id }

        val conversasComCache = conversasApi.map { conversaApi ->
            val local = conversasLocais[conversaApi.id]
            if (conversaApi.mensagens.isEmpty() && local != null) {
                conversaApi.copy(mensagens = local.mensagens)
            } else {
                conversaApi
            }
        }

        salvarConversasLocais(context, conversasComCache)
        return conversasComCache
    }

    suspend fun listarConversasLocais(context: Context): List<ConversaChefinho> {
        val textoSalvo = SessaoDataStore(context).obterConversasChefinho()
        if (textoSalvo.isBlank()) return emptyList()

        return runCatching {
            parseConversas(JSONArray(textoSalvo), incluirMensagens = true)
        }.getOrDefault(emptyList())
    }

    suspend fun buscarConversa(context: Context, conversaId: Long): ConversaChefinho {
        val sessao = SessaoDataStore(context)
        val token = sessao.obterToken()
        val idUsuario = sessao.obterIdUsuario()

        if (token.isBlank() || idUsuario <= 0L) {
            throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        }

        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_CHEFINHO_CONVERSAS,
            path = "$conversaId?id_usuario=${Uri.encode(idUsuario.toString())}",
            method = "GET",
            token = token,
            timeoutMs = 15000
        )

        val dados = resposta.optJSONObject("response") ?: resposta
        val conversaJson = dados.optJSONObject("conversa") ?: dados.optJSONObject("dados") ?: dados
        val mensagensJson = conversaJson.optJSONArray("mensagens")
            ?: dados.optJSONArray("mensagens")
            ?: JSONArray()

        val tituloServidor = conversaJson.optString("titulo")
        val tituloLocal = if (tituloServidor.isBlank()) {
            listarConversasLocais(context).firstOrNull { it.id == conversaId }?.titulo
        } else {
            tituloServidor
        }

        val conversa = ConversaChefinho(
            id = conversaId,
            titulo = tituloLocal?.ifBlank { "Conversa" } ?: "Conversa",
            mensagens = parseMensagens(mensagensJson)
        )

        salvarConversa(context, conversa)
        return conversa
    }

    suspend fun criarConversa(context: Context, primeiraMensagem: String): ConversaChefinho {
        val sessao = SessaoDataStore(context)
        val token = sessao.obterToken()
        val idUsuario = sessao.obterIdUsuario()
        if (token.isBlank() || idUsuario <= 0L) {
            throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        }

        // O backend limita o título a 100 caracteres.
        val titulo = primeiraMensagem.trim().take(100)
        val body = JSONObject()
            .put("titulo", titulo)
            .put("id_usuario", idUsuario)

        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_CHEFINHO_CONVERSAS,
            method = "POST",
            body = body,
            token = token,
            timeoutMs = 20000
        )

        val dados = resposta.optJSONObject("response") ?: JSONObject()
        val idConversa = dados.optLong("id")
            .takeIf { it > 0L }
            ?: dados.optJSONObject("dados")?.optLong("id")?.takeIf { it > 0L }
            ?: dados.optJSONObject("conversa")?.optLong("id")?.takeIf { it > 0L }
            ?: resposta.optLong("id").takeIf { it > 0L }
            ?: throw ApiException("A API não retornou o ID da conversa criada.")

        return ConversaChefinho(idConversa, titulo)
    }

    suspend fun responder(
        context: Context,
        conversaId: Long,
        pergunta: String,
        mensagensAtuais: List<MensagemChefinho>
    ): MensagemChefinho {
        val token = SessaoDataStore(context).obterToken()
        if (token.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)

        val body = JSONObject().put("mensagem", pergunta.trim().take(2000))
        val resposta = ApiClient.request(
            baseUrl = ApiConfig.API_CHEFINHO_CONVERSAS,
            path = "$conversaId/mensagens",
            method = "POST",
            body = body,
            token = token,
            timeoutMs = 65000
        )

        val dados = resposta.optJSONObject("response") ?: JSONObject()
        val textoResposta = dados.optString("mensagem")
            .ifBlank { resposta.optString("mensagem") }
            .ifBlank { throw ApiException("O Chefinho não retornou uma resposta.") }

        val mensagem = MensagemChefinho(
            id = System.currentTimeMillis(),
            texto = textoResposta,
            doUsuario = false
        )

        val mensagensSalvas = mensagensAtuais + mensagem
        val titulo = mensagensAtuais.firstOrNull { it.doUsuario }?.texto?.take(100)
            ?: pergunta.trim().take(100)

        salvarConversa(
            context,
            ConversaChefinho(
                id = conversaId,
                titulo = titulo,
                mensagens = mensagensSalvas
            )
        )

        return mensagem
    }

    suspend fun excluirConversaServidor(context: Context, conversaId: Long) {
        val sessao = SessaoDataStore(context)
        val token = sessao.obterToken()
        if (token.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)

        ApiClient.request(
            baseUrl = ApiConfig.API_CHEFINHO_CONVERSAS,
            path = conversaId.toString(),
            method = "DELETE",
            token = token,
            timeoutMs = 15000
        )
    }

    suspend fun salvarConversa(context: Context, conversa: ConversaChefinho) {
        val conversas = listarConversasLocais(context)
            .filterNot { it.id == conversa.id }
        salvarConversasLocais(context, listOf(conversa) + conversas)
    }

    suspend fun excluirConversaLocal(context: Context, conversaId: Long) {
        val conversas = listarConversasLocais(context).filterNot { it.id == conversaId }
        salvarConversasLocais(context, conversas)
    }

    private suspend fun salvarConversasLocais(
        context: Context,
        conversas: List<ConversaChefinho>
    ) {
        SessaoDataStore(context).salvarConversasChefinho(paraJson(conversas))
    }

    private fun parseConversas(
        array: JSONArray,
        incluirMensagens: Boolean = true
    ): List<ConversaChefinho> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optLong("id")
                if (id <= 0L) continue

                val mensagens = if (incluirMensagens) {
                    parseMensagens(item.optJSONArray("mensagens") ?: JSONArray())
                } else {
                    emptyList()
                }

                add(
                    ConversaChefinho(
                        id = id,
                        titulo = item.optString("titulo").ifBlank { "Conversa" },
                        mensagens = mensagens
                    )
                )
            }
        }
    }

    private fun parseMensagens(array: JSONArray): List<MensagemChefinho> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val tipoRemetente = item.optString("tipo_remetente")
                    .ifBlank { item.optString("remetente") }
                    .ifBlank { item.optString("papel") }
                    .lowercase()
                val doUsuario = tipoRemetente == "user" ||
                    tipoRemetente == "usuario" ||
                    item.optBoolean("doUsuario", false)

                add(
                    MensagemChefinho(
                        id = item.optLong("id", System.currentTimeMillis() + i),
                        texto = item.optString("conteudo")
                            .ifBlank { item.optString("mensagem") }
                            .ifBlank { item.optString("texto") },
                        doUsuario = doUsuario
                    )
                )
            }
        }
    }

    private fun paraJson(conversas: List<ConversaChefinho>): String {
        val array = JSONArray()
        conversas.forEach { conversa ->
            val mensagens = JSONArray()
            conversa.mensagens.forEach { mensagem ->
                mensagens.put(
                    JSONObject()
                        .put("id", mensagem.id)
                        .put("texto", mensagem.texto)
                        .put("doUsuario", mensagem.doUsuario)
                )
            }
            array.put(
                JSONObject()
                    .put("id", conversa.id)
                    .put("titulo", conversa.titulo)
                    .put("mensagens", mensagens)
            )
        }
        return array.toString()
    }
}
