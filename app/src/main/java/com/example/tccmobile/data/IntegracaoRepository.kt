package com.example.tccmobile.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

data class ReceitaMobile(
    val id: Long,
    val titulo: String,
    val foto: String,
    val descricao: String,
    val tempo: String,
    val categoria: String,
    val dificuldade: String,
    val autor: String,
    val autorId: Long,
    val curtidas: Int,
    val compatibilidade: Int,
    val salvo: Boolean
)

data class IngredienteGeladeiraMobile(
    val id: Long,
    val nome: String,
    val quantidade: String,
    val unidade: String,
    val idUnidade: Long
)

data class ComunidadeMobile(
    val id: Long,
    val nome: String,
    val descricao: String,
    val foto: String,
    val banner: String,
    val categoria: String,
    val membros: Int,
    val participa: Boolean,
    val criadorId: Long
)

data class CatalogoMobile(val id: Long, val nome: String)

data class ReceitaListaMobile(val id: Long, val titulo: String, val foto: String)

data class ItemListaMobile(
    val id: Long,
    val receitaId: Long?,
    val nome: String,
    val quantidade: String,
    val unidade: String,
    val comprado: Boolean
)

object IntegracaoRepository {

    private suspend fun request(context: Context, path: String, method: String = "GET", body: JSONObject? = null): JSONObject {
        val jwt = SessaoDataStore(context).obterToken()
        if (jwt.isBlank()) throw ApiException("Sua sessão expirou. Entre novamente.", 401)
        return ApiClient.request(ApiConfig.API_ENTRE_PANELAS, path, method, body, jwt)
    }

    private fun objeto(resposta: JSONObject): JSONObject = resposta.optJSONObject("response") ?: resposta

    private fun array(resposta: JSONObject, vararg chaves: String): JSONArray {
        val raiz = objeto(resposta)
        for (chave in chaves) {
            raiz.optJSONArray(chave)?.let { return it }
        }
        resposta.optJSONArray("response")?.let { return it }
        resposta.optJSONArray("dados")?.let { return it }
        return JSONArray()
    }

    private suspend fun carregarArray(context: Context, caminho: String, vararg chaves: String): JSONArray {
        val resposta = try {
            request(context, caminho)
        } catch (e: ApiException) {
            if (e.statusCode == 404) return JSONArray()
            throw e
        }
        return array(resposta, *chaves)
    }

    private fun texto(json: JSONObject, vararg chaves: String): String {
        for (chave in chaves) {
            val valor = json.opt(chave)
            if (valor != null && valor != JSONObject.NULL && valor.toString().isNotBlank()) return valor.toString()
        }
        return ""
    }

    private fun numero(json: JSONObject, vararg chaves: String): Long {
        for (chave in chaves) {
            val valor = json.optLong(chave)
            if (valor > 0L) return valor
        }
        return 0L
    }

    private fun textoRelacionado(json: JSONObject, vararg chaves: String): String {
        for (chave in chaves) {
            when (val valor = json.opt(chave)) {
                is JSONObject -> texto(valor, "unidade", "unidade_medida", "nome", "sigla", "abreviacao", "medida", "descricao").takeIf { it.isNotBlank() }?.let { return it }
                is JSONArray -> if (valor.length() > 0) return valor.optString(0)
                else -> if (valor != null && valor != JSONObject.NULL && valor.toString().isNotBlank()) return valor.toString()
            }
        }
        return ""
    }

    internal fun formatarTempo(valor: String): String {
        if (valor.isBlank()) return "Tempo não informado"
        val partes = valor.split(":")
        if (partes.size >= 2) {
            val horas = partes[0].toIntOrNull() ?: 0
            val minutos = partes[1].toIntOrNull() ?: 0
            val total = horas * 60 + minutos
            return if (total >= 60) "${total / 60}h ${total % 60}min" else "$total min"
        }
        return if (valor.contains("min") || valor.contains("h")) valor else "$valor min"
    }

    internal fun separarQuantidadeUnidade(
        quantidadeValor: String,
        unidadeInformada: String,
        idUnidade: Long,
        unidades: List<CatalogoMobile>
    ): Pair<String, String> {
        var quantidade = quantidadeValor.trim()
        val unidadePorId = unidades.firstOrNull { it.id == idUnidade }?.nome
        var unidade = unidadePorId ?: unidadeInformada.toLongOrNull()?.let { id ->
            unidades.firstOrNull { it.id == id }?.nome
        } ?: unidades.firstOrNull { it.nome.equals(unidadeInformada.trim(), true) }?.nome.orEmpty()

        if (unidade.isBlank() && quantidade.isNotBlank()) {
            unidade = unidades.sortedByDescending { it.nome.length }
                .firstOrNull { quantidade.endsWith(it.nome, true) }?.nome.orEmpty()
        }

        if (unidade.isNotBlank()) {
            quantidade = quantidade.replace(Regex("\\s*${Regex.escape(unidade)}\\s*$", RegexOption.IGNORE_CASE), "").trim()
        }

        return (quantidade.ifBlank { "1" }) to unidade.ifBlank { "un" }
    }

    private fun receita(json: JSONObject): ReceitaMobile {
        val usuario = json.optJSONObject("usuario") ?: JSONObject()
        val categorias = json.optJSONArray("categoria") ?: json.optJSONArray("categorias")
        val dificuldadeJson = json.opt("dificuldade")
        val dificuldade = when (dificuldadeJson) {
            is JSONObject -> texto(dificuldadeJson, "dificuldade", "nome")
            is JSONArray -> dificuldadeJson.optJSONObject(0)?.let { texto(it, "dificuldade", "nome") }.orEmpty()
            else -> texto(json, "dificuldade")
        }
        val categoria = if (categorias != null && categorias.length() > 0) {
            val primeiro = categorias.optJSONObject(0)
            primeiro?.let { texto(it, "categoria", "nome") } ?: categorias.optString(0)
        } else {
            texto(json, "categoria", "nome_categoria")
        }
        return ReceitaMobile(
            id = numero(json, "id", "id_receita"),
            titulo = texto(json, "titulo", "nome").ifBlank { "Receita" },
            foto = texto(json, "foto", "imagem_url", "imagem", "foto_url"),
            descricao = texto(json, "descricao"),
            tempo = formatarTempo(texto(json, "tempo", "tempo_preparo")),
            categoria = categoria.ifBlank { "Receita" },
            dificuldade = dificuldade.ifBlank { "Fácil" },
            autor = texto(usuario, "nome").ifBlank { texto(json, "autor_nome", "nome_usuario") }.ifBlank { "Chef Entre Panelas" },
            autorId = numero(usuario, "id").takeIf { it > 0L } ?: numero(json, "id_usuario"),
            curtidas = json.optInt("qtd_curtidas", json.optInt("qtd_curtida")),
            compatibilidade = json.optInt("compatibilidade", json.optInt("porcentagem_compatibilidade", json.optInt("percentual_compatibilidade"))),
            salvo = json.optBoolean("salvo_pelo_usuario", json.optBoolean("eh_salva_pelo_usuario"))
        )
    }

    private fun comunidade(json: JSONObject, idUsuario: Long): ComunidadeMobile {
        val criador = numero(json, "criador_id", "id_usuario", "id_criador").takeIf { it > 0L }
            ?: numero(json.optJSONObject("criador") ?: JSONObject(), "id")
        return ComunidadeMobile(
            id = numero(json, "id", "id_comunidade"),
            nome = texto(json, "nome", "titulo").ifBlank { "Comunidade" },
            descricao = texto(json, "descricao"),
            foto = texto(json, "foto_url", "foto_perfil", "imagem_url", "icone"),
            banner = texto(json, "banner_url", "foto_capa", "imagem_capa"),
            categoria = texto(json, "categoria", "categoria_principal"),
            membros = json.optInt("qtd_membros", json.optInt("quantidade_pessoas", json.optInt("membros"))),
            participa = json.optBoolean("participa", json.optBoolean("eh_membro", json.optBoolean("participando"))) || json.optBoolean("sou_criador") || criador == idUsuario,
            criadorId = criador
        )
    }

    suspend fun carregarReceitas(context: Context, caminho: String = "receitas", query: String = ""): List<ReceitaMobile> {
        val sufixo = if (query.isBlank()) "" else "?$query"
        return carregarArray(context, "$caminho$sufixo", "receitas", "dados", "resultados", "items")
            .objects().map(::receita).filter { it.id > 0L }
    }

    suspend fun carregarReceitasDaSemana(context: Context): List<ReceitaMobile> =
        carregarArray(context, "receitas/populares/semana", "receitas", "dados", "resultados")
            .objects().map(::receita).filter { it.id > 0L }

    suspend fun buscarReceitas(context: Context, termo: String): List<ReceitaMobile> {
        val q = URLEncoder.encode(termo.trim(), "UTF-8")
        return carregarReceitas(context, "receitas/busca/nome", "nome=$q")
    }

    suspend fun buscarReceitasPorIngredientes(context: Context, ingredientes: List<String>): List<ReceitaMobile> {
        val query = ingredientes.filter { it.isNotBlank() }.joinToString("&") {
            "ingredientes=${URLEncoder.encode(it, "UTF-8")}"
        }
        if (query.isBlank()) return emptyList()
        return carregarReceitas(context, "receitas/ingrediente/buscar", query)
    }

    suspend fun buscarReceitasPorCategoria(context: Context, idCategoria: Long): List<ReceitaMobile> =
        carregarReceitas(context, "receitas/busca/categoria/$idCategoria")

    suspend fun carregarComunidades(context: Context): List<ComunidadeMobile> {
        val idUsuario = SessaoDataStore(context).obterIdUsuario()
        return carregarArray(context, "comunidades", "comunidade", "comunidades", "dados", "items")
            .objects().map { comunidade(it, idUsuario) }.filter { it.id > 0L }
    }

    suspend fun participarComunidade(context: Context, id: Long, participa: Boolean) {
        request(context, "comunidades/$id/${if (participa) "sair" else "entrar"}", if (participa) "DELETE" else "POST")
    }

    suspend fun carregarCategoriasComunidade(context: Context): List<CatalogoMobile> =
        carregarArray(context, "categoria_principal", "categoriaPrincipal", "categoria_principal", "dados")
            .objects().map { CatalogoMobile(numero(it, "id"), texto(it, "categoria_principal", "categoria", "nome")) }
            .filter { it.id > 0L && it.nome.isNotBlank() }

    suspend fun criarComunidade(
        context: Context,
        nome: String,
        descricao: String,
        categoria: CatalogoMobile,
        bannerUrl: String,
        fotoUrl: String
    ): Long {
        val body = JSONObject()
            .put("nome", nome.trim())
            .put("descricao", descricao.trim())
            .put("categoria", categoria.nome)
            .put("id_categoria_principal", categoria.id)
            .put("banner_url", bannerUrl)
            .put("foto_url", fotoUrl)
        val resposta = request(context, "comunidades", "POST", body)
        val dados = objeto(resposta)
        val comunidade = dados.optJSONObject("dados") ?: dados.optJSONObject("comunidade") ?: dados
        return numero(comunidade, "id", "id_comunidade")
    }

    suspend fun carregarGeladeira(context: Context): List<IngredienteGeladeiraMobile> =
        carregarArray(context, "geladeira/me/usuario", "geladeira_ingrediente", "geladeira", "ingredientes", "dados", "items")
            .objects().map {
                IngredienteGeladeiraMobile(
                    id = numero(it, "id", "id_geladeira", "id_geladeira_ingrediente"),
                    nome = texto(it, "nome_ingrediente", "nome"),
                    quantidade = texto(it, "quantidade").ifBlank { "1" },
                    unidade = textoRelacionado(it, "unidade_medida", "unidade").ifBlank { "un" },
                    idUnidade = numero(it, "id_unidade_medida")
                )
            }.filter { it.nome.isNotBlank() }

    suspend fun adicionarIngredienteGeladeira(context: Context, nome: String) {
        request(context, "geladeira/me/usuario", "POST", JSONObject().put("nome_ingrediente", nome.trim()))
    }

    suspend fun removerIngredienteGeladeira(context: Context, id: Long) {
        request(context, "geladeira/me/usuario/$id", "DELETE")
    }

    suspend fun carregarCompatibilidadeGeladeira(context: Context): List<ReceitaMobile> =
        carregarArray(context, "geladeira/me/usuario/receitas/compatibilidade", "receitas", "dados", "resultados", "items")
            .objects().map(::receita).filter { it.id > 0L }

    suspend fun carregarListaCompras(context: Context): Pair<List<ReceitaListaMobile>, List<ItemListaMobile>> {
        val receitas = carregarArray(context, "lista-compras/me/usuario/receitas", "receitas", "dados", "items")
            .objects().map {
                ReceitaListaMobile(numero(it, "id", "id_receita"), texto(it, "titulo", "nome").ifBlank { "Receita" }, texto(it, "foto", "imagem_url"))
            }.filter { it.id > 0L }
        val unidades = runCatching { carregarCatalogo(context, "unidade_medida", "unidade_medida") }.getOrDefault(emptyList())
        val itens = mutableListOf<ItemListaMobile>()
        receitas.forEach { receita ->
            val itensResposta = carregarArray(context, "lista-compras/me/usuario/receitas/${receita.id}?status=Todos", "ingredientes", "lista_compra", "dados", "items")
            itensResposta.objects().forEach { item ->
                val unidadeJson = item.optJSONObject("unidade_medida") ?: item.optJSONObject("unidade")
                val unidadeRecebida = textoRelacionado(item, "unidade_medida", "unidade")
                val idUnidade = numero(item, "id_unidade_medida").takeIf { it > 0L }
                    ?: unidadeJson?.let { numero(it, "id") }
                    ?: unidadeRecebida.toLongOrNull()
                    ?: 0L
                val (quantidade, unidade) = separarQuantidadeUnidade(
                    texto(item, "quantidade").ifBlank { "1" },
                    unidadeRecebida,
                    idUnidade,
                    unidades
                )
                itens.add(
                    ItemListaMobile(
                        id = numero(item, "id", "id_lista_compra"),
                        receitaId = receita.id,
                        nome = texto(item, "nome", "nome_ingrediente"),
                        quantidade = quantidade,
                        unidade = unidade,
                        comprado = item.optInt("id_status", 2) == 1 || texto(item, "status").equals("comprado", true)
                    )
                )
            }
        }
        return receitas to itens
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

    suspend fun limparListaCompras(context: Context) {
        request(context, "lista-compras/me/usuario/todos", "DELETE")
    }

    suspend fun carregarCatalogo(context: Context, caminho: String, vararg chaves: String): List<CatalogoMobile> =
        carregarArray(context, caminho, *(chaves.toList() + listOf("dados", "items")).toTypedArray()).objects().map {
            CatalogoMobile(
                numero(it, "id"),
                texto(it, "categoria", "dificuldade", "tipo_custo", "custo", "numero_porcao", "numero_porcoes", "unidade", "unidade_medida", "nome", "nome_tag")
            )
        }.filter { it.id > 0L && it.nome.isNotBlank() }

    suspend fun carregarMinhasComunidades(context: Context): List<ComunidadeMobile> {
        val idUsuario = SessaoDataStore(context).obterIdUsuario()
        return carregarArray(context, "usuarios/comunidades/me", "comunidade", "comunidades", "dados")
            .objects().map { comunidade(it, idUsuario) }.filter { it.id > 0L }
    }

    suspend fun criarReceita(context: Context, payload: JSONObject): Long {
        val resposta = request(context, "receitas", "POST", payload)
        val dados = objeto(resposta)
        val receita = dados.optJSONObject("dados") ?: dados.optJSONObject("receita") ?: dados
        return numero(receita, "id", "id_receita")
    }

    suspend fun alternarSeguirUsuario(context: Context, id: Long, seguindo: Boolean) {
        request(context, "usuarios/${if (seguindo) "deixar-seguir" else "seguir"}/$id", if (seguindo) "DELETE" else "POST")
    }

    suspend fun carregarUsuarios(context: Context, termo: String = ""): List<JSONObject> {
        val path = if (termo.isBlank()) "usuarios" else "usuarios/busca/username?nome=${URLEncoder.encode(termo.trim(), "UTF-8")}"
        return carregarArray(context, path, "usuarios", "dados", "items").objects()
    }

    suspend fun carregarIdsSeguidos(context: Context): Set<Long> {
        val id = SessaoDataStore(context).obterIdUsuario()
        return carregarArray(context, "usuarios/seguindos/$id", "seguindo", "seguindos", "dados")
            .objects().map { numero(it, "id_usuario_seguido", "id_seguido", "id_usuario", "id") }.filter { it > 0L }.toSet()
    }
}

private fun JSONArray.objects(): List<JSONObject> = buildList {
    for (index in 0 until length()) optJSONObject(index)?.let(::add)
}
