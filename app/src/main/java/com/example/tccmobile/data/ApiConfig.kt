package com.example.tccmobile.data

object ApiConfig {
    // Android Emulator: 10.0.2.2 aponta para o localhost do computador.
    // Em aparelho físico, substitua pelo IP local do computador na rede Wi-Fi.
    const val API_ENTRE_PANELAS = "http://10.0.2.2:8080/v1/entrepanelas"
    const val API_CHEFINHO_CONVERSAS = "http://10.0.2.2:8080/v1/chefinho/conversas"
    const val API_CHEFINHO_STATUS = "http://10.0.2.2:3001/v1/chefinho/status"
}
