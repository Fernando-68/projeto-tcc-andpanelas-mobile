package com.example.tccmobile.data

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private val formatoExibicao = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
private val formatoApi = DateTimeFormatter.ISO_LOCAL_DATE

fun mascararDataNascimento(texto: String): String {
    val digitos = texto.filter { it.isDigit() }.take(8)
    return buildString {
        digitos.forEachIndexed { indice, digito ->
            if (indice == 2 || indice == 4) append('/')
            append(digito)
        }
    }
}

fun dataNascimentoParaExibicao(valor: String?): String {
    if (valor.isNullOrBlank() || valor == "null") return ""
    return runCatching { LocalDate.parse(valor.take(10), formatoApi).format(formatoExibicao) }.getOrDefault("")
}

fun dataNascimentoParaApi(exibicao: String): String? {
    val data = runCatching { LocalDate.parse(exibicao.trim(), formatoExibicao) }.getOrNull() ?: return null
    val idade = Period.between(data, LocalDate.now()).years
    return if (idade in 10..140) data.format(formatoApi) else null
}
