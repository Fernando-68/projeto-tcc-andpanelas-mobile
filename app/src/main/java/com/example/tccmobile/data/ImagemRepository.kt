package com.example.tccmobile.data

import com.example.tccmobile.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ImagemRepository {

    suspend fun enviarFoto(bytes: ByteArray): String = enviar(bytes, "image", "foto.jpg", "image/jpeg")

    suspend fun enviarVideo(bytes: ByteArray): String = enviar(bytes, "video", "video.mp4", "video/mp4")

    private suspend fun enviar(bytes: ByteArray, tipo: String, nomeArquivo: String, mimeType: String): String = withContext(Dispatchers.IO) {
        val limite = "limite${System.currentTimeMillis()}"
        val conexao = URL("https://api.cloudinary.com/v1_1/${BuildConfig.CLOUDINARY_CLOUD_NAME}/$tipo/upload")
            .openConnection() as HttpURLConnection
        conexao.requestMethod = "POST"
        conexao.doOutput = true
        conexao.setRequestProperty("Content-Type", "multipart/form-data; boundary=$limite")
        conexao.outputStream.use { saida ->
            saida.write("--$limite\r\nContent-Disposition: form-data; name=\"upload_preset\"\r\n\r\n${BuildConfig.CLOUDINARY_PRESET}\r\n".toByteArray())
            saida.write("--$limite\r\nContent-Disposition: form-data; name=\"file\"; filename=\"$nomeArquivo\"\r\nContent-Type: $mimeType\r\n\r\n".toByteArray())
            saida.write(bytes)
            saida.write("\r\n--$limite--\r\n".toByteArray())
        }
        val resposta = if (conexao.responseCode in 200..299) conexao.inputStream else conexao.errorStream
        val json = JSONObject(resposta.bufferedReader().readText())
        if (conexao.responseCode !in 200..299) throw IllegalStateException(json.optString("error", "Falha ao enviar arquivo."))
        json.getString("secure_url")
    }
}