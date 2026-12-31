// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.nucleo.NewsItem
import java.text.Normalizer

/** Fase 217 correccion menor: hackeos y robos solo
 *  referentes al mercado y clasificacion de noticias
 *  con la IA disponible sin enviar datos fuera.
 *  Un robo comun sin relacion con exchange, protocolo,
 *  puente, billetera de empresa del mercado, fondos de
 *  una plataforma, activo o empresa cotizada queda
 *  fuera; no se inventa monto ni activo. */
object Fase217NoticiasCore {
    private fun norm(t: String): String =
        Normalizer.normalize(t.lowercase(),
            Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    private val DELITO = listOf("hack", "hackeo",
        "exploit", "robo", "robado", "robada", "stolen",
        "drained", "vulneracion", "breach", "ataque")
    private val MERCADO = listOf("exchange",
        "protocolo", "protocol", "puente", "bridge",
        "billetera", "wallet", "plataforma", "platform",
        "fondos", "funds", "cripto", "crypto", "bitcoin",
        "ethereum", "token", "defi", "binance",
        "coinbase", "kraken", "bybit", "okx", "banco",
        "bank", "bolsa", "acciones", "cotiza",
        "empresa", "company", "mercado", "market",
        "stablecoin", "usdt", "usdc", "solana", "xrp",
        "mt. gox", "mt gox", "arkham", "lookonchain")

    fun esDelito217(texto: String): Boolean {
        val t = norm(texto)
        return DELITO.any { it in t }
    }

    /** True solo si el hackeo/robo afecta al mercado. */
    fun esHackRoboMercado217(texto: String): Boolean {
        val t = norm(texto)
        return esDelito217(t) &&
            MERCADO.any { it in t }
    }

    fun promptClasificacion217(
        noticias: List<NewsItem>): String =
        "Clasifica cada noticia SOLO con lo que el " +
        "titular nombra, sin inventar activo, monto ni " +
        "causalidad. Una linea por noticia con este " +
        "formato exacto: N|ACTIVO O MERCADO|SECTOR|" +
        "SENTIMIENTO (POSITIVO, NEGATIVO O NEUTRO)|" +
        "IMPACTO (ALTO, MEDIO O BAJO). Si es hackeo o " +
        "robo, solo clasificalo si afecta a un " +
        "exchange, protocolo, puente, billetera de " +
        "empresa del mercado, fondos de una plataforma " +
        "o activo; un robo comun se marca FUERA.\n" +
        noticias.mapIndexed { i, n ->
            (i + 1).toString() + ". " + n.titulo
        }.joinToString("\n")

    fun leerClasificacion217(texto: String,
        noticias: List<NewsItem>): Map<String, String> {
        if (texto.startsWith("ERROR")) return emptyMap()
        val mapa = mutableMapOf<String, String>()
        texto.lineSequence().forEach { linea ->
            val partes = linea.trim().split("|")
            val n = partes.firstOrNull()?.trim()
                ?.toIntOrNull() ?: return@forEach
            val item = noticias.getOrNull(n - 1)
                ?: return@forEach
            if (partes.size >= 5)
                mapa[item.enlace] =
                    partes.drop(1).joinToString(" · ")
                        .uppercase().take(160)
        }
        return mapa
    }
}
