// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.mercados

import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.ProviderStatus
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/** Fase 226: radar completo de 100 mercados, tipo de
 *  mercado bajo confianza y todas las criptomonedas
 *  listadas en Binance, Bybit, Bitget, BingX, Bitso,
 *  OKX y MEXC dentro de Mercados y Noticias.
 *  Fuentes publicas sin clave de cada exchange; la
 *  cobertura real (conteo, fuente y hora, o el motivo
 *  si no responde) se declara en ProviderStatus, sin
 *  prometer cobertura no verificada. Por lotes: una
 *  llamada de tickers por exchange, cache 5 minutos. */
object Exchanges226 {
    const val BOTONES_RADAR = 100
    // Icono 22 -> 15: 30 % mas pequeno, mismo diseno.
    const val ICONO_RADAR = 15
    const val PUNTO_RADAR = 6
    const val CACHE_MS = 300_000L

    val EXCHANGES = listOf(
        "Binance", "Bybit", "Bitget", "BingX",
        "Bitso", "OKX", "MEXC")

    fun url(exchange: String): String = when (exchange) {
        "Binance" -> "https://data-api.binance.vision" +
            "/api/v3/ticker/price"
        "Bybit" -> "https://api.bybit.com/v5/market" +
            "/tickers?category=spot"
        "Bitget" -> "https://api.bitget.com/api/v2" +
            "/spot/market/tickers"
        "BingX" -> "https://open-api.bingx.com/openApi" +
            "/spot/v1/ticker/24hr"
        "Bitso" -> "https://api.bitso.com/v3/ticker/"
        "OKX" -> "https://www.okx.com/api/v5/market" +
            "/tickers?instType=SPOT"
        "MEXC" -> "https://api.mexc.com/api/v3/ticker/price"
        else -> ""
    }

    // Cache compartida Mercados/Radar/Noticias.
    @Volatile var items: List<ItemCatalogo> = emptyList()
    @Volatile var estados: List<ProviderStatus> = emptyList()
    @Volatile var cargadoEn: Long = 0L
    var version by mutableIntStateOf(0)

    fun vigente(ahora: Long): Boolean =
        items.isNotEmpty() && ahora - cargadoEn < CACHE_MS

    fun guardar(nuevos: List<ItemCatalogo>,
                nuevosEstados: List<ProviderStatus>,
                ahora: Long) {
        if (nuevos.isNotEmpty()) items = nuevos
        estados = nuevosEstados
        cargadoEn = ahora
        version++
    }

    /** Tipo de mercado real del activo, para ponerlo
     *  debajo de CONFIANZA en Senal Destacada y en
     *  cada tarjeta de Mercados. */
    fun tipoMercado(def: AssetDef): String {
        if (def.id.startsWith("ex226-")) {
            val ex = def.fuente.uppercase()
            return "CRIPTOMONEDA · $ex"
        }
        if (def.id.startsWith("m54-")) {
            return when (def.id.removePrefix("m54-")
                    .substringBefore("-")) {
                "cripto" -> "CRIPTOMONEDA"
                "acciones" -> "ACCIÓN"
                "forex" -> "DIVISA"
                "materias" -> "MATERIA PRIMA"
                "indices" -> "ÍNDICE"
                "bonos" -> "BONO"
                "etf" -> "ETF"
                "derivados" -> "DERIVADO"
                "reits" -> "REIT"
                "monetario" -> "MERCADO MONETARIO"
                else -> def.categoria.etiqueta.uppercase()
            }
        }
        return when (def.categoria) {
            Categoria.CRIPTO -> "CRIPTOMONEDA"
            Categoria.METALES, Categoria.ENERGIA ->
                "MATERIA PRIMA"
            Categoria.INDICES -> "ÍNDICE"
            Categoria.DIVISAS -> "DIVISA"
            Categoria.ACCIONES -> "ACCIÓN"
        }
    }

    private fun item(exchange: String, base: String,
                     par: String, precio: Double?,
                     variacion: Double?,
                     volumen: Double?): ItemCatalogo? {
        val simbolo = base.uppercase().trim()
        if (simbolo.isBlank() || precio == null ||
            precio <= 0.0) return null
        return ItemCatalogo(
            id = "ex226-" + exchange.lowercase() + "-" +
                simbolo.lowercase(),
            simbolo = simbolo,
            nombre = simbolo + " · " + exchange,
            precio = precio, variacion24h = variacion,
            volumen24h = volumen, capitalizacion = null,
            puesto = null, fuente = exchange,
            claveFuente = par, categoria = Categoria.CRIPTO)
    }

    private fun baseDe(par: String): String? {
        val p = par.uppercase().replace("-", "")
            .replace("_", "").replace("/", "")
        for (quote in listOf("USDT", "USDC", "USD")) {
            if (p.endsWith(quote) && p.length > quote.length)
                return p.removeSuffix(quote)
        }
        return null
    }

    /** Parser por exchange del JSON publico de tickers.
     *  Solo pares contra USDT/USDC/USD con precio real;
     *  sin precio no se inventa y no entra. */
    fun parsear(exchange: String, json: String):
            List<ItemCatalogo> {
        val salida = mutableListOf<ItemCatalogo>()
        fun agregar(par: String, precio: String?,
                    variacion: String?, volumen: String?) {
            val base = baseDe(par) ?: return
            item(exchange, base, par,
                precio?.toDoubleOrNull(),
                variacion?.toDoubleOrNull(),
                volumen?.toDoubleOrNull())?.let { salida += it }
        }
        try {
            when (exchange) {
                "Binance", "MEXC" -> {
                    val arr = JSONArray(json)
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        agregar(o.optString("symbol"),
                            o.optString("lastPrice")
                                .ifBlank { o.optString("price") },
                            o.optString("priceChangePercent")
                                .ifBlank { null },
                            o.optString("quoteVolume")
                                .ifBlank { null })
                    }
                }
                "Bybit" -> {
                    val arr = JSONObject(json)
                        .optJSONObject("result")
                        ?.optJSONArray("list") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val pct = o.optString("price24hPcnt")
                            .toDoubleOrNull()?.times(100)
                        agregar(o.optString("symbol"),
                            o.optString("lastPrice"),
                            pct?.toString(),
                            o.optString("turnover24h"))
                    }
                }
                "Bitget" -> {
                    val arr = JSONObject(json)
                        .optJSONArray("data") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val pct = o.optString("change24h")
                            .toDoubleOrNull()?.times(100)
                        agregar(o.optString("symbol"),
                            o.optString("lastPr"),
                            pct?.toString(),
                            o.optString("quoteVolume"))
                    }
                }
                "BingX" -> {
                    val arr = JSONObject(json)
                        .optJSONArray("data") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        agregar(o.optString("symbol"),
                            o.optString("lastPrice")
                                .ifBlank { o.optString("price") },
                            o.optString("priceChangePercent")
                                .ifBlank { null },
                            o.optString("quoteVolume")
                                .ifBlank { null })
                    }
                }
                "Bitso" -> {
                    val arr = JSONObject(json)
                        .optJSONArray("payload") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        // book: btc_usd, zen_mxn... solo USD
                        // para precio en dolares comparable.
                        val book = o.optString("book")
                        if (!book.endsWith("_usd")) continue
                        agregar(book, o.optString("last"),
                            o.optString("change_24"),
                            o.optString("volume"))
                    }
                }
                "OKX" -> {
                    val arr = JSONObject(json)
                        .optJSONArray("data") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val last = o.optString("last")
                            .toDoubleOrNull()
                        val open = o.optString("open24h")
                            .toDoubleOrNull()
                        val pct = if (last != null &&
                            open != null && open > 0)
                            (last - open) / open * 100 else null
                        agregar(o.optString("instId"),
                            o.optString("last"),
                            pct?.toString(),
                            o.optString("volCcy24h"))
                    }
                }
            }
        } catch (_: Exception) {
            return emptyList()
        }
        // Fase 230: unir/deduplicar catalogo en Rust
        // (op 31, respaldo Kotlin identico); red Kotlin.
        val reps = com.dujani.fenxi.nucleo.Motor224
            .deduplicarCatalogo230(salida.map { it.id })
        return salida.filterIndexed { i, _ -> reps[i] == i }
    }

    /** Buscador: coincidencias en el catalogo de los
     *  siete exchanges (ZEN, DASH y demas listadas). */
    fun buscar(texto: String,
               catalogo: List<ItemCatalogo> = items):
            List<ItemCatalogo> {
        val q = texto.trim().uppercase()
        if (q.length < 2) return emptyList()
        return catalogo.filter {
            it.simbolo.contains(q) ||
                it.nombre.uppercase().contains(q)
        }.sortedWith(compareByDescending<ItemCatalogo> {
            it.simbolo == q
        }.thenByDescending { it.volumen24h ?: 0.0 })
            .take(50)
    }

    /** Intercala por tipo de mercado para que la
     *  rotacion 5+5 recorra todos los mercados y no
     *  solo materias primas ni siempre los mismos. */
    fun intercalarPorMercado(
            defs: List<AssetDef>): List<AssetDef> {
        val grupos = defs.groupBy { tipoMercado(it) }
            .values.map { ArrayDeque(it) }
        val salida = mutableListOf<AssetDef>()
        var quedan = true
        while (quedan) {
            quedan = false
            for (g in grupos) {
                if (g.isNotEmpty()) {
                    salida += g.removeFirst(); quedan = true
                }
            }
        }
        return salida
    }
}
