package com.example.tccmobile.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ApiException(message: String, val statusCode: Int? = null, val campo: String? = null) : Exception(message)

fun JSONObject.textoOuVazio(chave: String): String = if (isNull(chave)) "" else optString(chave, "")

object ApiClient {
    suspend fun request(
        baseUrl: String,
        path: String = "",
        method: String = "GET",
        body: JSONObject? = null,
        token: String? = null,
        timeoutMs: Int = 15000
    ): JSONObject = withContext(Dispatchers.IO) {
        val urlCompleta = baseUrl.trimEnd('/') + if (path.isBlank()) "" else "/${path.trimStart('/')}"
        val conexao = (URL(urlCompleta).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Accept", "application/json")
            if (!token.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
            }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }

        try {
            if (body != null) {
                conexao.outputStream.use { output ->
                    output.write(body.toString().toByteArray(Charsets.UTF_8))
                }
            }

            val statusCode = conexao.responseCode
            val stream = if (statusCode in 200..299) conexao.inputStream else conexao.errorStream
            val conteudo = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = if (conteudo.isBlank()) JSONObject() else runCatching { JSONObject(conteudo) }.getOrElse {
                throw ApiException("A API retornou uma resposta inválida.", statusCode)
            }

            val statusNegativo = json.has("status") && !json.optBoolean("status", true)
            val sucessoNegativo = json.has("success") && !json.optBoolean("success", true)

            if (statusCode !in 200..299 || statusNegativo || sucessoNegativo) {
                val campo = json.textoOuVazio("field").takeIf { it.isNotBlank() }
                val mensagem = json.textoOuVazio("message").ifBlank { campo.orEmpty() }
                    .ifBlank { "Não foi possível concluir a solicitação. Código: $statusCode" }
                throw ApiException(mensagem, statusCode, campo)
            }

            json
        } finally {
            conexao.disconnect()
        }
    }
}
