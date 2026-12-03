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
    const val EDITAR_RECEITA = "editar-receita/{receitaId}"

    fun detalheReceita(receitaId: Long) = "detalhe-receita/$receitaId"
    fun editarReceita(receitaId: Long) = "editar-receita/$receitaId"

    const val BUSCA = "busca"

    const val RECEITAS_RAPIDAS = "receitas-rapidas"

    const val COMUNIDADES = "comunidades"

    const val CRIAR_COMUNIDADE = "criar-comunidade"
    const val EDITAR_COMUNIDADE = "editar-comunidade/{comunidadeId}"

    fun editarComunidade(comunidadeId: Long) = "editar-comunidade/$comunidadeId"
    const val CRIAR_RECEITA_ETAPA1 = "criar-receita/etapa1"
    const val CRIAR_RECEITA_ETAPA2 = "criar-receita/etapa2"
    const val CRIAR_RECEITA_ETAPA3 = "criar-receita/etapa3"

    const val DETALHE_COMUNIDADE = "detalhe-comunidade/{comunidadeId}"

    fun detalheComunidade(comunidadeId: Long) = "detalhe-comunidade/$comunidadeId"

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

    const val CONFIRMAR_ALTERACAO = "confirmar-alteracao/{email}"

    const val CHEFINHO = "chefinho"
}
