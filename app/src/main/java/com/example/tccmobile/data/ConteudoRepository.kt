package com.example.tccmobile.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object ConteudoRepository {
    data class Receita(
        val id: Long,
        val titulo: String,
        val descricao: String,
        val foto: String,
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
        val compatibilidade: Int = 0
    )

    data class Comentario(val usuarioId: Long, val nome: String, val foto: String, val texto: String)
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
        val categorias = json.optJSONArray("categoria") ?: json.optJSONArray("categorias")
        val categoria = categorias?.optJSONObject(0)?.string("categoria", "nome")
            ?: categorias?.optString(0).orEmpty()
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
        val tagsArray = json.optJSONArray("tag") ?: json.optJSONArray("tags") ?: JSONArray()
        val tags = buildList {
            for (i in 0 until tagsArray.length()) {
                val item = tagsArray.opt(i)
                val nome = if (item is JSONObject) item.string("nome_tag", "tag", "nome") else item?.toString().orEmpty()
                if (nome.isNotBlank()) add(nome)
            }
        }
        val comentarios = arrayObjects(json.optJSONArray("comentarios") ?: JSONArray()).map { item ->
            val autor = item.optJSONObject("usuario") ?: item.optJSONObject("autor") ?: JSONObject()
            Comentario(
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
            compatibilidade = json.optInt("compatibilidade", json.optInt("percentual_compatibilidade"))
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

    suspend fun buscarReceitas(context: Context, termo: String): List<Receita> {
        val query = URLEncoder.encode(termo.trim(), "UTF-8")
        return responseArray(request(context, "receitas/busca/nome?nome=$query"), "receitas", "dados", "items")
            .let(::arrayObjects).map(::mapReceita).filter { it.id > 0L }
    }

    suspend fun buscarReceitasPorIngredientes(context: Context, ingredientes: List<String>): List<Receita> {
        val query = ingredientes.filter { it.isNotBlank() }.joinToString(",") { URLEncoder.encode(it.trim(), "UTF-8") }
        if (query.isBlank()) return emptyList()
        return responseArray(request(context, "receitas/ingrediente/buscar?ingredientes=$query"), "receitas", "dados", "items")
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
        request(context, "receitas/$id/comentarios", "POST", JSONObject().put("comentario", texto.trim()))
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
            .let(::arrayObjects).map(::mapUsuario).filter { it.id > 0L }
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

    suspend fun criarComunidade(context: Context, nome: String, descricao: String, categoriaId: Long, fotoUrl: String, bannerUrl: String): Long {
        val body = JSONObject()
            .put("nome", nome.trim())
            .put("descricao", descricao.trim())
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
