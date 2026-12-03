package com.example.tccmobile.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.Normalizer

object ConteudoRepository {
    data class Receita(
        val id: Long,
        val titulo: String,
        val descricao: String,
        val foto: String,
        val video: String,
        val tempo: String,
        val categoria: String,
        val dificuldade: String,
        val custo: String,
        val porcoes: String,
        val usuarioId: Long,
        val usuarioNome: String,
        val usuarioFoto: String,
        val curtidas: Int,
        val comentarios: List<Comentario>,
        val ingredientes: List<IngredienteReceita>,
        val etapas: List<String>,
        val tags: List<String>,
        val curtiu: Boolean,
        val salvou: Boolean,
        val compatibilidade: Int = 0,
        val comunidade: String = "",
        val categorias: List<String> = emptyList()
    )

    data class Comentario(val id: Long, val usuarioId: Long, val nome: String, val foto: String, val texto: String)
    data class IngredienteReceita(val nome: String, val quantidade: String, val unidade: String)
    data class Usuario(val id: Long, val nome: String, val username: String, val foto: String, val descricao: String, val seguidores: Int, val segue: Boolean)
    data class Membro(val usuario: Usuario, val receitas: Int)
    data class Comunidade(val id: Long, val nome: String, val descricao: String, val foto: String, val banner: String, val categoria: String, val membros: Int, val receitas: Int, val participando: Boolean, val criadorId: Long)
    data class IngredienteGeladeira(val id: Long, val nome: String)
    data class ReceitaLista(val id: Long, val titulo: String, val foto: String)
    data class ItemLista(val id: Long, val receitaId: Long, val nome: String, val quantidade: String, val unidade: String, val categoria: String, val comprado: Boolean)
    data class Catalogo(val id: Long, val nome: String)

    private suspend fun request(context: Context, path: String, method: String = "GET", body: JSONObject? = null): JSONObject {
        val token = SessaoDataStore(context).obterToken()
        if (token.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        return ApiClient.request(
            baseUrl = ApiConfig.API_ENTRE_PANELAS,
            path = path,
            method = method,
            body = body,
            token = token
        )
    }

    private fun responseObject(json: JSONObject): JSONObject = json.optJSONObject("response") ?: json

    private fun responseArray(json: JSONObject, vararg keys: String): JSONArray {
        val response = json.opt("response")
        if (response is JSONArray) return response
        val roots = listOfNotNull(response as? JSONObject, json)
        roots.forEach { root ->
            keys.forEach { key -> root.optJSONArray(key)?.let { return it } }
        }
        return JSONArray()
    }

    private fun JSONObject.string(vararg keys: String): String {
        keys.forEach { key ->
            val value = opt(key)
            if (value != null && value != JSONObject.NULL && value.toString().isNotBlank() && value.toString() != "null") return value.toString()
        }
        return ""
    }

    private fun JSONObject.number(vararg keys: String): Long {
        keys.forEach { key ->
            val value = optLong(key)
            if (value > 0L) return value
        }
        return 0L
    }

    private fun relatedName(value: Any?): String = when (value) {
        is JSONObject -> value.string("unidade", "nome", "sigla", "abreviacao", "categoria", "dificuldade", "nome_dificuldade", "tipo_custo", "custo", "numero_porcao", "porcao")
        is JSONArray -> value.optJSONObject(0)?.let { relatedName(it) } ?: value.optString(0)
        null, JSONObject.NULL -> ""
        else -> value.toString()
    }

    private fun arrayObjects(array: JSONArray): List<JSONObject> = buildList {
        for (i in 0 until array.length()) array.optJSONObject(i)?.let(::add)
    }

    private fun tempo(valor: String): String {
        if (valor.isBlank()) return "Não informado"
        val match = Regex("^(\\d{1,3}):(\\d{2})(?::\\d{2})?$").matchEntire(valor.trim())
        if (match != null) {
            val total = (match.groupValues[1].toIntOrNull() ?: 0) * 60 + (match.groupValues[2].toIntOrNull() ?: 0)
            return if (total >= 60) "${total / 60}h ${total % 60}min" else "$total min"
        }
        return if (valor.contains("min", true) || valor.contains("h", true)) valor else "$valor min"
    }

    private fun mapReceita(json: JSONObject): Receita {
        val usuario = json.optJSONObject("usuario") ?: JSONObject()
        val categoriasJson = json.optJSONArray("categoria") ?: json.optJSONArray("categorias")
        val categoriasNomes = buildList {
            for (i in 0 until (categoriasJson?.length() ?: 0)) {
                val item = categoriasJson?.opt(i)
                val nome = if (item is JSONObject) item.string("categoria", "nome") else item?.toString().orEmpty()
                if (nome.isNotBlank()) add(nome)
            }
        }
        val categoria = categoriasNomes.firstOrNull().orEmpty()
        val dificuldade = relatedName(json.opt("dificuldade"))
        val custo = relatedName(json.opt("custo"))
        val porcao = relatedName(json.opt("porcao"))
        val ingredientes = arrayObjects(json.optJSONArray("ingredientes") ?: JSONArray()).map { item ->
            val unidade = relatedName(item.opt("unidade_medida")).ifBlank { relatedName(item.opt("unidade")) }
            IngredienteReceita(
                nome = item.string("nome", "nome_ingrediente"),
                quantidade = item.string("quantidade"),
                unidade = unidade
            )
        }
        val etapas = arrayObjects(json.optJSONArray("modo_preparo") ?: JSONArray())
            .sortedBy { it.optInt("ordem_preparo", Int.MAX_VALUE) }
            .map { it.string("metodo_preparo", "descricao", "etapa") }
            .filter { it.isNotBlank() }
        val comunidadeJson = json.optJSONArray("comunidade")?.optJSONObject(0) ?: json.optJSONObject("comunidade")
        val tagsArray = json.optJSONArray("tag") ?: json.optJSONArray("tags") ?: JSONArray()
        val tags = buildList {
            for (i in 0 until tagsArray.length()) {
                val item = tagsArray.opt(i)
                val nome = (if (item is JSONObject) item.string("nome_tag", "tag", "nome") else item?.toString().orEmpty())
                    .trim().removePrefix("#")
                if (nome.isNotBlank() && !nome.equals("undefined", ignoreCase = true) && !nome.equals("null", ignoreCase = true)) {
                    add(nome)
                }
            }
        }
        val comentarios = arrayObjects(json.optJSONArray("comentarios") ?: JSONArray()).map { item ->
            val autor = item.optJSONObject("usuario") ?: item.optJSONObject("autor") ?: JSONObject()
            Comentario(
                id = item.number("id", "id_comentario"),
                usuarioId = autor.number("id", "id_usuario"),
                nome = autor.string("nome", "username").ifBlank { "Usuário" },
                foto = autor.string("foto_perfil", "foto", "imagem_url"),
                texto = item.string("comentario", "texto", "mensagem")
            )
        }
        return Receita(
            id = json.number("id", "id_receita"),
            titulo = json.string("titulo", "nome").ifBlank { "Receita" },
            descricao = json.string("descricao"),
            foto = json.string("foto", "imagem_url", "foto_url", "imagem"),
            video = json.string("video", "video_url"),
            tempo = tempo(json.string("tempo", "tempo_preparo")),
            categoria = categoria.ifBlank { "Receita" },
            dificuldade = dificuldade.ifBlank { "Não informada" },
            custo = custo.ifBlank { "Não informado" },
            porcoes = porcao.ifBlank { "Não informado" },
            usuarioId = usuario.number("id", "id_usuario").takeIf { it > 0L } ?: json.number("id_usuario"),
            usuarioNome = usuario.string("nome", "username").ifBlank { json.string("nome_usuario", "autor_nome") }.ifBlank { "Usuário" },
            usuarioFoto = usuario.string("foto_perfil", "foto", "imagem_url"),
            curtidas = json.optInt("qtd_curtidas", json.optInt("qtd_curtida")),
            comentarios = comentarios,
            ingredientes = ingredientes,
            etapas = etapas,
            tags = tags,
            curtiu = json.optBoolean("curtida_pelo_usuario"),
            salvou = json.optBoolean("salvo_pelo_usuario"),
            compatibilidade = json.optInt("compatibilidade", json.optInt("percentual_compatibilidade")),
            comunidade = comunidadeJson?.string("nome", "titulo").orEmpty(),
            categorias = categoriasNomes
        )
    }

    private fun mapUsuario(json: JSONObject): Usuario = Usuario(
        id = json.number("id", "id_usuario"),
        nome = json.string("nome").ifBlank { "Usuário" },
        username = json.string("username", "usuario"),
        foto = json.string("foto_perfil", "foto", "imagem_url"),
        descricao = json.string("descricao", "bio"),
        seguidores = json.optInt("qtd_seguidores"),
        segue = json.optBoolean("segue_usuario")
    )

    private fun mapComunidade(json: JSONObject): Comunidade {
        val criador = json.optJSONObject("criador") ?: JSONObject()
        return Comunidade(
            id = json.number("id", "id_comunidade"),
            nome = json.string("nome", "titulo").ifBlank { "Comunidade" },
            descricao = json.string("descricao"),
            foto = json.string("foto_url", "foto_perfil", "imagem_url"),
            banner = json.string("banner_url", "foto_capa", "imagem_capa"),
            categoria = relatedName(json.opt("categoria_principal")).ifBlank { json.string("categoria") },
            membros = json.optInt("qtd_membros"),
            receitas = json.optInt("qtd_receitas"),
            participando = json.optBoolean("participando"),
            criadorId = criador.number("id", "id_usuario").takeIf { it > 0L } ?: json.number("id_criador", "criador_id")
        )
    }

    suspend fun listarReceitas(context: Context): List<Receita> =
        responseArray(request(context, "receitas"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }

    suspend fun listarPopulares(context: Context): List<Receita> =
        responseArray(request(context, "receitas/populares/semana"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }

    suspend fun buscarReceitasPorCategoria(context: Context, categoriaId: Long): List<Receita> {
        require(categoriaId > 0L)
        return responseArray(request(context, "receitas/busca/categoria/$categoriaId"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }
    }

    suspend fun buscarReceitas(context: Context, termo: String): List<Receita> {
        val query = URLEncoder.encode(termo.trim(), "UTF-8")
        return responseArray(request(context, "receitas/busca/nome?nome=$query"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }
    }

    suspend fun buscarReceitasPorIngredientes(context: Context, ingredientes: List<String>): List<Receita> {
        val query = ingredientes.filter { it.isNotBlank() }
            .joinToString("&") { "ingredientes=${URLEncoder.encode(it.trim(), "UTF-8")}" }
        if (query.isBlank()) return emptyList()
        return responseArray(request(context, "receitas/ingrediente/buscar?$query"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }
    }

    suspend fun buscarReceita(context: Context, id: Long): Receita {
        require(id > 0L)
        val json = request(context, "receitas/$id")
        val response = json.opt("response")
        val receitaJson = when (response) {
            is JSONArray -> response.optJSONObject(0)
            is JSONObject -> response.optJSONObject("receita") ?: response.optJSONArray("receita")?.optJSONObject(0) ?: response
            else -> null
        } ?: throw ApiException("A API não retornou os detalhes desta receita.")
        return mapReceita(receitaJson)
    }

    suspend fun alternarCurtida(context: Context, id: Long, curtiu: Boolean) {
        request(context, "receitas/$id/curtir", if (curtiu) "DELETE" else "POST")
    }

    suspend fun alternarSalvo(context: Context, id: Long, salvo: Boolean) {
        request(context, "receitas/$id/salvar", if (salvo) "DELETE" else "POST")
    }

    suspend fun comentarReceita(context: Context, id: Long, texto: String) {
        require(texto.isNotBlank() && texto.length <= 250)
        request(context, "receitas/$id/comentarios", "POST", JSONObject().put("comentario", texto.trim()))
    }

    suspend fun editarComentario(context: Context, id: Long, texto: String) {
        require(id > 0L && texto.isNotBlank() && texto.length <= 250)
        request(context, "receitas/comentarios/$id", "PUT", JSONObject().put("comentario", texto.trim()))
    }

    suspend fun excluirComentario(context: Context, id: Long) {
        require(id > 0L)
        request(context, "receitas/comentarios/$id", "DELETE")
    }

    suspend fun excluirReceita(context: Context, id: Long) {
        require(id > 0L)
        request(context, "receitas/$id", "DELETE")
    }

    suspend fun atualizarReceita(context: Context, id: Long, payload: JSONObject) {
        require(id > 0L)
        request(context, "receitas/$id", "PUT", payload)
    }

    suspend fun denunciarReceita(context: Context, id: Long, motivo: String, detalhe: String) {
        denunciar(context, "denuncia/receita/$id", motivo, detalhe)
    }

    suspend fun denunciarComunidade(context: Context, id: Long, motivo: String, detalhe: String) {
        denunciar(context, "denuncia/comunidade/$id", motivo, detalhe)
    }

    private suspend fun denunciar(context: Context, path: String, motivo: String, detalhe: String) {
        require(motivo.isNotBlank() && motivo.length <= 50 && detalhe.length <= 200)
        request(context, path, "POST", JSONObject().put("motivo", motivo.trim()).put("detalhe", detalhe.trim()))
    }

    suspend fun sugerirReceitaChefinho(context: Context, pesquisa: String, encontrados: JSONArray): JSONObject =
        responseObject(request(context, "receitas/busca/sugestao", "POST", JSONObject()
            .put("pesquisa_usuario", pesquisa.trim().take(50))
            .put("encontrados_db", JSONArray().also { destino ->
                for (i in 0 until minOf(encontrados.length(), 50)) destino.put(encontrados.opt(i))
            })))


    suspend fun salvarSugestaoChefinho(context: Context, sugestao: JSONObject): Long {
        val categorias = carregarCategoriasReceita(context)
        val dificuldades = carregarDificuldades(context)
        val custos = carregarCustos(context)
        val porcoes = carregarPorcoes(context)
        val unidades = carregarUnidades(context)
        require(categorias.isNotEmpty() && dificuldades.isNotEmpty() && custos.isNotEmpty() && porcoes.isNotEmpty() && unidades.isNotEmpty()) {
            "Não foi possível validar os catálogos da receita sugerida."
        }

        fun normalizar(valor: String): String = Normalizer.normalize(valor, Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .trim()
            .lowercase()

        fun valoresCatalogo(valor: Any?): List<Any?> = when (valor) {
            is JSONArray -> (0 until valor.length()).map { valor.opt(it) }
            null, JSONObject.NULL -> emptyList()
            else -> listOf(valor)
        }

        fun escolherCatalogo(lista: List<Catalogo>, valor: Any?, chaves: List<String>, aproximarNumero: Boolean = false): Catalogo {
            val valores = valoresCatalogo(valor)
            val porId = lista.firstOrNull { catalogo -> valores.any { recebido ->
                val id = if (recebido is JSONObject) recebido.optLong("id", recebido.optLong("id_${chaves.first()}")) else recebido.toString().toLongOrNull() ?: 0L
                id > 0L && id == catalogo.id
            } }
            if (porId != null) return porId
            val nomes = valores.mapNotNull { recebido ->
                when (recebido) {
                    is JSONObject -> recebido.string(*chaves.toTypedArray(), "nome")
                    null, JSONObject.NULL -> null
                    else -> recebido.toString()
                }
            }.filter(String::isNotBlank)
            val normalizarNome = fun(nome: String): String {
                val texto = normalizar(nome)
                return when (chaves.first()) {
                    "dificuldade" -> if (texto == "medio") "media" else texto
                    "tipo_custo", "custo" -> when (texto) {
                        "baixo", "baixa", "economico" -> "economico"
                        "medio", "media", "moderado" -> "moderado"
                        else -> texto
                    }
                    else -> texto
                }
            }
            val porNome = lista.firstOrNull { catalogo -> nomes.any { normalizarNome(it) == normalizarNome(catalogo.nome) } }
            if (porNome != null) return porNome
            if (aproximarNumero) {
                val numero = nomes.firstNotNullOfOrNull { Regex("\\d+(?:[.,]\\d+)?").find(it)?.value?.replace(',', '.')?.toDoubleOrNull() }
                numero?.let { valorNumero ->
                    lista.minByOrNull { catalogo ->
                        val numeroCatalogo = Regex("\\d+(?:[.,]\\d+)?").find(catalogo.nome)?.value?.replace(',', '.')?.toDoubleOrNull() ?: Double.MAX_VALUE
                        kotlin.math.abs(numeroCatalogo - valorNumero)
                    }?.let { return it }
                }
            }
            throw IllegalArgumentException("Não foi possível identificar '${chaves.first()}' em uma opção cadastrada.")
        }

        val categoriasRecebidas = sugestao.opt("categorias") ?: sugestao.opt("categoria")
        val categoriasSelecionadas = valoresCatalogo(categoriasRecebidas)
            .map { escolherCatalogo(categorias, it, listOf("categoria")) }
            .distinctBy { it.id }
        require(categoriasSelecionadas.isNotEmpty()) { "A sugestão não possui uma categoria cadastrada válida." }
        val dificuldade = escolherCatalogo(dificuldades, sugestao.opt("dificuldade"), listOf("dificuldade"))
        val custo = escolherCatalogo(custos, sugestao.opt("custo"), listOf("tipo_custo", "custo"))
        val porcao = escolherCatalogo(porcoes, sugestao.opt("porcao"), listOf("numero_porcao", "porcao", "quantidade"), aproximarNumero = true)
        val ingredientesRecebidos = sugestao.optJSONArray("ingredientes") ?: JSONArray()
        val ingredientes = JSONArray()
        for (i in 0 until ingredientesRecebidos.length()) {
            val item = ingredientesRecebidos.optJSONObject(i) ?: continue
            val nome = item.string("nome", "nome_ingrediente").trim().take(35)
            if (nome.isBlank()) continue
            val quantidadeOriginal = item.string("quantidade").trim()
            val unidadeRecebida = item.opt("unidade_medida") ?: item.opt("unidade") ?: item.opt("id_unidade_medida")
            val unidadeId = when (unidadeRecebida) {
                is JSONObject -> unidadeRecebida.optLong("id", unidadeRecebida.optLong("id_unidade_medida"))
                null, JSONObject.NULL -> 0L
                else -> unidadeRecebida.toString().toLongOrNull() ?: 0L
            }
            val unidadeNome = when (unidadeRecebida) {
                is JSONObject -> unidadeRecebida.string("unidade", "unidade_medida", "nome", "sigla")
                null, JSONObject.NULL -> ""
                else -> unidadeRecebida.toString()
            }
            val unidadeExplicita = unidades.firstOrNull { it.id == unidadeId && unidadeId > 0L }
                ?: unidades.firstOrNull { normalizar(it.nome) == normalizar(unidadeNome) && unidadeNome.isNotBlank() }
            val unidadePorSufixo = unidades.sortedByDescending { it.nome.length }.firstOrNull { catalogo ->
                catalogo.nome.isNotBlank() && Regex("\\s*${Regex.escape(catalogo.nome)}\\s*$", RegexOption.IGNORE_CASE).containsMatchIn(quantidadeOriginal)
            }
            val unidade = unidadeExplicita ?: unidadePorSufixo
                ?: unidades.firstOrNull { normalizar(it.nome) == "un" }
                ?: throw IllegalArgumentException("A unidade de '$nome' não corresponde a uma unidade cadastrada.")
            val quantidadeTexto = quantidadeOriginal.replace(Regex("\\s*${Regex.escape(unidade.nome)}\\s*$", RegexOption.IGNORE_CASE), "").trim()
            val quantidade = (quantidadeTexto.ifBlank { "1" }).toIntOrNull()
            require(quantidade != null && quantidade in 1..1000) { "A quantidade de '$nome' deve estar entre 1 e 1000." }
            ingredientes.put(JSONObject()
                .put("nome", nome)
                .put("quantidade", quantidade.toString())
                .put("id_unidade_medida", unidade.id))
        }
        require(ingredientes.length() > 0) { "A sugestão não contém ingredientes válidos." }

        val preparoRecebido = sugestao.optJSONArray("modo_preparo") ?: JSONArray()
        val preparo = JSONArray()
        for (i in 0 until preparoRecebido.length()) {
            val item = preparoRecebido.opt(i)
            val texto = if (item is JSONObject) item.string("metodo_preparo", "descricao", "etapa") else item?.toString().orEmpty()
            if (texto.isNotBlank()) preparo.put(JSONObject().put("metodo_preparo", texto.trim().take(250)).put("ordem_preparo", preparo.length() + 1))
        }
        require(preparo.length() > 0) { "A sugestão não contém etapas de preparo válidas." }

        val tempoInformado = sugestao.string("tempo").trim().lowercase()
        val tempoMatch = Regex("^(\\d{1,3}):(\\d{2})(?::(\\d{2}))?$").matchEntire(tempoInformado)
        val tempo = if (tempoMatch != null) {
            val horas = tempoMatch.groupValues[1].toInt().coerceAtMost(999)
            val minutos = tempoMatch.groupValues[2].toInt()
            val segundos = tempoMatch.groupValues[3].ifBlank { "0" }.toInt().coerceAtMost(59)
            val totalMinutos = horas * 60 + minutos
            "%02d:%02d:%02d".format((totalMinutos / 60).coerceAtMost(999), totalMinutos % 60, segundos)
        } else {
            val horasInformadas = Regex("(\\d+)\\s*(?:h|hora|horas)").find(tempoInformado)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val minutosInformados = Regex("(\\d+)\\s*(?:m|min|minuto|minutos)").find(tempoInformado)?.groupValues?.get(1)?.toIntOrNull()
                ?: tempoInformado.toIntOrNull() ?: 30
            val totalMinutos = horasInformadas * 60 + minutosInformados
            "%02d:%02d:00".format((totalMinutos / 60).coerceAtMost(999), totalMinutos % 60)
        }
        val fotoInformada = sugestao.string("foto").takeIf { it.startsWith("http://") || it.startsWith("https://") }
            ?: "https://images.unsplash.com/photo-1546069901-ba9599a7e63c"
        val tagsRecebidas = sugestao.optJSONArray("tags") ?: sugestao.optJSONArray("tag") ?: JSONArray()
        val tags = JSONArray()
        for (i in 0 until tagsRecebidas.length()) {
            val item = tagsRecebidas.opt(i)
            val tag = (if (item is JSONObject) item.string("nome_tag", "tag", "nome") else item?.toString().orEmpty())
                .trim().removePrefix("#").take(30)
            if (tag.isNotBlank() && !tag.equals("undefined", ignoreCase = true) && !tag.equals("null", ignoreCase = true)) {
                tags.put(tag)
            }
        }
        val payload = JSONObject()
            .put("titulo", sugestao.string("titulo").trim().take(50))
            .put("descricao", sugestao.string("descricao").trim().take(200))
            .put("tempo", tempo)
            .put("foto", fotoInformada.take(2048))
            .put("video", sugestao.string("video").take(2083))
            .put("id_porcao", porcao.id)
            .put("id_dificuldade", dificuldade.id)
            .put("id_custo", custo.id)
            .put("id_usuario", SessaoDataStore(context).obterIdUsuario())
            .put("ingredientes", ingredientes)
            .put("modo_preparo", preparo)
            .put("tags", tags)
            .put("categoria", JSONArray().also { array -> categoriasSelecionadas.forEach { array.put(JSONObject().put("id", it.id)) } })
        require(payload.optString("titulo").isNotBlank()) { "A sugestão não possui um título válido." }
        return publicarReceita(context, payload)
    }

    suspend fun obterMeuUsuario(context: Context): Usuario {
        val resposta = request(context, "usuarios/me")
        val dados = responseObject(resposta).optJSONObject("usuario") ?: responseObject(resposta)
        return mapUsuario(dados)
    }

    suspend fun buscarUsuario(context: Context, id: Long): Usuario {
        require(id > 0L)
        val resposta = request(context, "usuarios/$id")
        val dados = responseObject(resposta).optJSONObject("usuario") ?: responseObject(resposta)
        return mapUsuario(dados)
    }

    suspend fun buscarUsuarios(context: Context, termo: String = ""): List<Usuario> {
        val path = if (termo.isBlank()) "usuarios" else "usuarios/busca/username?nome=${URLEncoder.encode(termo.trim(), "UTF-8")}"
        return responseArray(request(context, path), "usuarios", "dados", "items")
            .let(::arrayObjects).map(::mapUsuario).filter { it.id > 1L }
    }

    suspend fun listarUsuariosSeguidos(context: Context, usuarioId: Long): List<Usuario> {
        require(usuarioId > 0L)
        return responseArray(request(context, "usuarios/seguindos/$usuarioId"), "seguindo", "usuarios", "dados", "items")
            .let(::arrayObjects).map(::mapUsuario).filter { it.id > 0L }
    }

    suspend fun alternarSeguir(context: Context, id: Long, seguindo: Boolean) {
        request(context, "usuarios/${if (seguindo) "deixar-seguir" else "seguir"}/$id", if (seguindo) "DELETE" else "POST")
    }

    suspend fun listarComunidades(context: Context): List<Comunidade> =
        responseArray(request(context, "comunidades"), "comunidade", "comunidades", "dados", "items")
            .let(::arrayObjects).map(::mapComunidade).filter { it.id > 0L }

    suspend fun listarMinhasComunidades(context: Context): List<Comunidade> =
        responseArray(request(context, "usuarios/comunidades/me"), "comunidade", "comunidades", "dados", "items")
            .let(::arrayObjects).map(::mapComunidade).filter { it.id > 0L }

    suspend fun buscarComunidade(context: Context, id: Long): Comunidade {
        require(id > 0L)
        val resposta = request(context, "comunidades/$id")
        val dados = responseObject(resposta).optJSONArray("comunidade")?.optJSONObject(0)
            ?: responseObject(resposta).optJSONObject("comunidade")
            ?: responseObject(resposta)
        return mapComunidade(dados)
    }

    suspend fun listarReceitasComunidade(context: Context, id: Long): List<Receita> =
        responseArray(request(context, "comunidades/$id/receitas"), "receitas", "receita", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }

    suspend fun listarMembrosComunidade(context: Context, id: Long): List<Membro> =
        responseArray(request(context, "comunidades/$id/membros"), "usuarios", "membros", "dados", "items")
            .let(::arrayObjects).map { Membro(mapUsuario(it), it.optInt("quantidade_receitas")) }.filter { it.usuario.id > 0L }

    suspend fun alternarParticipacaoComunidade(context: Context, id: Long, participa: Boolean) {
        request(context, "comunidades/$id/${if (participa) "sair" else "entrar"}", if (participa) "DELETE" else "POST")
    }

    suspend fun carregarCategoriasComunidade(context: Context): List<Catalogo> =
        responseArray(request(context, "categoria_principal"), "categoria_principal", "categoriaPrincipal", "categorias", "dados")
            .let(::arrayObjects).map { Catalogo(it.number("id"), it.string("categoria_principal", "categoria", "nome")) }
            .filter { it.id > 0L && it.nome.isNotBlank() }

    suspend fun atualizarComunidade(context: Context, id: Long, nome: String, descricao: String, categoriaId: Long, fotoUrl: String, bannerUrl: String) {
        require(id > 0L)
        val body = JSONObject()
            .put("nome", nome.trim().take(80))
            .put("descricao", descricao.trim().take(300))
            .put("id_categoria_principal", categoriaId)
            .put("foto_url", fotoUrl)
            .put("banner_url", bannerUrl)
        request(context, "comunidades/$id", "PUT", body)
    }

    suspend fun criarComunidade(context: Context, nome: String, descricao: String, categoriaId: Long, fotoUrl: String, bannerUrl: String): Long {
        val body = JSONObject()
            .put("nome", nome.trim().take(80))
            .put("descricao", descricao.trim().take(300))
            .put("id_categoria_principal", categoriaId)
            .put("foto_url", fotoUrl)
            .put("banner_url", bannerUrl)
        val resposta = request(context, "comunidades", "POST", body)
        val response = responseObject(resposta)
        return response.optJSONObject("comunidade")?.number("id")
            ?: response.optJSONArray("comunidade")?.optJSONObject(0)?.number("id")
            ?: response.optJSONObject("dados")?.number("id")
            ?: response.number("id", "id_comunidade")
    }

    suspend fun listarGeladeira(context: Context): List<IngredienteGeladeira> =
        responseArray(request(context, "geladeira/me/usuario"), "geladeira_ingrediente", "geladeira", "ingredientes", "dados")
            .let(::arrayObjects).map { IngredienteGeladeira(it.number("id"), it.string("nome_ingrediente", "nome")) }
            .filter { it.id > 0L && it.nome.isNotBlank() }

    suspend fun adicionarIngredienteGeladeira(context: Context, nome: String) {
        request(context, "geladeira/me/usuario", "POST", JSONObject().put("nome_ingrediente", nome.trim()))
    }

    suspend fun removerIngredienteGeladeira(context: Context, id: Long) {
        request(context, "geladeira/me/usuario/$id", "DELETE")
    }

    suspend fun limparGeladeira(context: Context) {
        listarGeladeira(context).forEach { removerIngredienteGeladeira(context, it.id) }
    }

    suspend fun receitasCompativeis(context: Context): List<Receita> =
        responseArray(request(context, "geladeira/me/usuario/receitas/compatibilidade"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }

    suspend fun listarReceitasLista(context: Context): List<ReceitaLista> = try {
        responseArray(request(context, "lista-compras/me/usuario/receitas"), "receitas", "dados", "items")
            .let(::arrayObjects).map { ReceitaLista(it.number("id", "id_receita"), it.string("titulo", "nome"), it.string("foto", "foto_url", "imagem_url")) }
            .filter { it.id > 0L }
    } catch (erro: ApiException) {
        if (erro.statusCode == 404) emptyList() else throw erro
    }

    suspend fun listarItensLista(context: Context, receitaId: Long): List<ItemLista> = try {
        responseArray(request(context, "lista-compras/me/usuario/receitas/$receitaId?status=Todos"), "ingredientes", "lista_compra", "dados", "items")
            .let(::arrayObjects).map { item ->
                val unidade = relatedName(item.opt("unidade_medida")).ifBlank { relatedName(item.opt("unidade")) }
                ItemLista(
                    id = item.number("id", "id_lista_compra"),
                    receitaId = receitaId,
                    nome = item.string("nome", "nome_ingrediente"),
                    quantidade = item.string("quantidade"),
                    unidade = unidade,
                    categoria = relatedName(item.opt("categoria")).ifBlank { item.string("categoria_ingrediente", "grupo") },
                    comprado = item.optInt("id_status", 2) == 1 || item.string("status").equals("comprado", true)
                )
            }.filter { it.id > 0L }
    } catch (erro: ApiException) {
        if (erro.statusCode == 404) emptyList() else throw erro
    }

    suspend fun adicionarReceitaLista(context: Context, receitaId: Long) {
        request(context, "lista-compras/me/usuario/receita/$receitaId", "POST")
    }

    suspend fun atualizarItemLista(context: Context, id: Long, comprado: Boolean) {
        request(context, "lista-compras/me/usuario/$id/${if (comprado) 1 else 2}", "PUT")
    }

    suspend fun removerItemLista(context: Context, id: Long) {
        request(context, "lista-compras/me/usuario/item/$id", "DELETE")
    }

    suspend fun limparLista(context: Context) {
        request(context, "lista-compras/me/usuario/todos", "DELETE")
    }

    suspend fun carregarCatalogo(context: Context, path: String, vararg keys: String): List<Catalogo> =
        responseArray(request(context, path), *keys, "dados", "items")
            .let(::arrayObjects).map { Catalogo(it.number("id"), it.string("categoria", "dificuldade", "tipo_custo", "custo", "numero_porcao", "unidade", "unidade_medida", "nome", "nome_tag")) }
            .filter { it.id > 0L && it.nome.isNotBlank() }

    suspend fun carregarCategoriasReceita(context: Context): List<Catalogo> = carregarCatalogo(context, "categoria", "categoria")
    suspend fun carregarDificuldades(context: Context): List<Catalogo> = carregarCatalogo(context, "dificuldade", "dificuldade")
    suspend fun carregarCustos(context: Context): List<Catalogo> = carregarCatalogo(context, "custo", "custo")
    suspend fun carregarPorcoes(context: Context): List<Catalogo> = carregarCatalogo(context, "porcao", "porcao")
    suspend fun carregarUnidades(context: Context): List<Catalogo> = carregarCatalogo(context, "unidade_medida", "unidade_medida")

    suspend fun publicarReceita(context: Context, payload: JSONObject): Long {
        val idsAntes = runCatching { listarMinhasReceitas(context).map { it.id }.toSet() }.getOrDefault(emptySet())
        val resposta = request(context, "receitas", "POST", payload)
        val response = responseObject(resposta)
        val receita = response.optJSONObject("receita")
            ?: response.optJSONArray("receita")?.optJSONObject(0)
            ?: response.optJSONObject("dados")
            ?: response
        val idDireto = receita.number("id", "id_receita")
        if (idDireto > 0L) return idDireto
        return listarMinhasReceitas(context).firstOrNull {
            it.id !in idsAntes && it.titulo.equals(payload.optString("titulo"), true)
        }?.id ?: throw ApiException("A receita foi enviada, mas a API não retornou o ID para abrir os detalhes.")
    }

    suspend fun listarMinhasReceitas(context: Context): List<Receita> = try {
        responseArray(request(context, "usuarios/me/receitas"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }
    } catch (erro: ApiException) {
        if (erro.statusCode == 404) emptyList() else throw erro
    }
}
