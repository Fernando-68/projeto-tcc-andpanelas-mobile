package com.example.tccmobile.navigation

object Routes {
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val VERIFICACAO_CODIGO = "verificacao-codigo/{email}"
    const val ESQUECEU_SENHA = "esqueceu-senha"

    const val CODIGO_RECUPERACAO = "codigo-recuperacao/{email}"

    const val NOVA_SENHA = "nova-senha/{email}/{codigo}"

    fun novaSenha(email: String, codigo: String) =
        "nova-senha/${android.net.Uri.encode(email)}/$codigo"

    const val HOME = "home"

    const val TERMOS_PRIVACIDADE = "termos-privacidade"

    const val DETALHE_RECEITA = "detalhe-receita/{receitaId}"

    fun detalheReceita(receitaId: Long) = "detalhe-receita/$receitaId"

    const val BUSCA = "busca"

    const val RECEITAS_RAPIDAS = "receitas-rapidas"

    const val COMUNIDADES = "comunidades"

    const val CRIAR_COMUNIDADE = "criar-comunidade"

    const val DETALHE_COMUNIDADE = "detalhe-comunidade/{nomeComunidade}"

    fun detalheComunidade(nomeComunidade: String) =
        "detalhe-comunidade/${android.net.Uri.encode(nomeComunidade)}"

    const val DETALHE_RECEITA_COMUNIDADE =
        "detalhe-receita-comunidade/{receitaId}"

    fun detalheReceitaComunidade(receitaId: String) =
        "detalhe-receita-comunidade/$receitaId"

    const val DENUNCIAR_COMUNIDADE = "denunciar-comunidade/{nomeComunidade}"

    fun denunciarComunidade(nomeComunidade: String) =
        "denunciar-comunidade/${android.net.Uri.encode(nomeComunidade)}"

    const val GELADEIRA = "geladeira"

    const val DETALHE_RECEITA_GELADEIRA =
        "detalhe-receita-geladeira/{receitaId}"

    fun detalheReceitaGeladeira(receitaId: Long) =
        "detalhe-receita-geladeira/$receitaId"

    const val PERFIL = "perfil"

    const val PERFIL_USUARIO = "perfil/{usuarioId}"

    fun perfilUsuario(usuarioId: Long) = "perfil/$usuarioId"

    const val EDITAR_PERFIL = "editar-perfil"

    const val EDITAR_INFORMACOES = "editar-informacoes"

    const val LISTA_COMPRAS = "lista-compras"

    const val CRIAR_RECEITA = "criar-receita"

    const val CONFIRMAR_ALTERACAO = "confirmar-alteracao/{email}"

    const val CHEFINHO = "chefinho"
}
