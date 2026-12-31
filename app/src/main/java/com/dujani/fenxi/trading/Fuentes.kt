// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.dujani.fenxi.ballenas.BovedaProveedores
import com.dujani.fenxi.datos.Ajustes
import com.dujani.fenxi.ia.fmt
import com.dujani.fenxi.nucleo.campo
import com.dujani.fenxi.datos.Red

/**
 * Fase 188: ambas vias para corregir los PRÓXIMAMENTE de
 * ballenas en cadena, fundamental ganancias por empresa y
 * dividendos/ETF. Primero fuentes sin clave verificadas en
 * vivo el 2026-12-26 (mempool.space y Blockstream para
 * Bitcoin en cadena, Yahoo Finance eventos de dividendos
 * por simbolo, calendario Nasdaq intentado sin clave);
 * respaldo con clave gratuita oficial guardada por Dujani
 * en el campo cifrado de Ajustes, APIs (BovedaProveedores
 * AES-256-GCM + Keystore, nunca en chat ni en el
 * repositorio): Whale Alert y Etherscan para en cadena,
 * Alpha Vantage para ganancias y dividendos. Al guardar
 * la clave se activa el dato real y desaparece el
 * PRÓXIMAMENTE; si ninguna via responde, motivo exacto.
 * Complementa Ballenas, Noticias y Portafolio sin
 * inventar secciones; todo el mercado sin excepcion por
 * simbolo abierto, en Portafolio o buscado, por lotes.
 */
object Fuentes188 {

    data class Resultado188(val texto: String,
                            val proximamente: String?)

    private fun fmt(v: Double, dec: Int = 2): String =
        String.format(Locale.US, "%,.${dec}f", v)

    private fun fecha188(seg: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .format(Date(seg * 1000))

    // ---------- Analizadores puros (probados) ----------

    /** mempool.space /api/mempool/recent sin clave:
     * transacciones recientes con valor en satoshis. */
    fun parseMempool188(json: String,
                        minBtc: Double = 5.0): List<String> =
        runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i)
                    ?: return@mapNotNull null
                val btc = o.optLong("value", 0L) / 1e8
                if (btc < minBtc) null else btc to
                    "BTC ${fmt(btc)} en cadena " +
                    "(mempool.space sin clave, tx " +
                    o.optString("txid").take(10) + "…)"
            }.sortedByDescending { it.first }
                .take(5).map { it.second }
        }.getOrDefault(emptyList())

    /** Whale Alert con clave gratuita oficial. */
    fun parseWhaleAlert188(json: String): List<String> =
        runCatching {
            val arr = JSONObject(json)
                .optJSONArray("transactions")
                ?: return@runCatching emptyList()
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i)
                    ?: return@mapNotNull null
                val simbolo = o.optString("symbol")
                    .uppercase(Locale.US)
                if (simbolo.isBlank()) null else
                    "$simbolo ${fmt(o.optDouble("amount"))} " +
                    "(${fmt(o.optDouble("amount_usd"), 0)} " +
                    "USD) en ${o.optString("blockchain")} " +
                    "de ${o.optJSONObject("from")
                        ?.optString("owner_type")
                        ?.ifBlank { "desconocido" }
                        ?: "desconocido"} a " +
                    "${o.optJSONObject("to")
                        ?.optString("owner_type")
                        ?.ifBlank { "desconocido" }
                        ?: "desconocido"} (Whale Alert " +
                    "con tu clave gratuita)"
            }.take(5)
        }.getOrDefault(emptyList())

    /** Yahoo chart events=div sin clave por simbolo. */
    fun parseDividendosYahoo188(json: String,
                                simbolo: String): String? =
        runCatching {
            val resultado = JSONObject(json)
                .optJSONObject("chart")
                ?.optJSONArray("result")
                ?.optJSONObject(0)
                ?: return@runCatching null
            val dividendos = resultado
                .optJSONObject("events")
                ?.optJSONObject("dividends")
                ?: return@runCatching null
            val eventos = dividendos.keys().asSequence()
                .mapNotNull { k ->
                    val o = dividendos.optJSONObject(k)
                        ?: return@mapNotNull null
                    val monto = o.optDouble("amount", 0.0)
                    val fecha = o.optLong("date", 0L)
                    if (monto > 0 && fecha > 0)
                        fecha to monto else null
                }.sortedByDescending { it.first }.toList()
            if (eventos.isEmpty()) null else {
                val ultimo = eventos.first()
                val ultimos12 = eventos.count {
                    ultimo.first - it.first <=
                        366L * 24 * 3600 }
                "$simbolo: ultimo dividendo " +
                    "${fmt(ultimo.second, 4)} el " +
                    "${fecha188(ultimo.first)}, " +
                    "$ultimos12 pagos en 12 meses " +
                    "(Yahoo Finance sin clave)"
            }
        }.getOrNull()

    /** Alpha Vantage DIVIDENDS con clave gratuita. */
    fun parseDividendosAlpha188(json: String,
                                simbolo: String): String? =
        runCatching {
            val arr = JSONObject(json)
                .optJSONArray("data")
                ?: return@runCatching null
            if (arr.length() == 0) null else {
                val o = arr.optJSONObject(0)
                "$simbolo: dividendo " +
                    "${o?.optString("amount")} ex-fecha " +
                    "${o?.optString("ex_dividend_date")} " +
                    "pago ${o?.optString("payment_date")} " +
                    "(Alpha Vantage con tu clave gratuita)"
            }
        }.getOrNull()

    /** Calendario Nasdaq sin clave (si responde). */
    fun parseGananciasNasdaq188(json: String): List<String> =
        runCatching {
            val filas = JSONObject(json)
                .optJSONObject("data")
                ?.optJSONArray("rows")
                ?: return@runCatching emptyList()
            (0 until filas.length()).mapNotNull { i ->
                val o = filas.optJSONObject(i)
                    ?: return@mapNotNull null
                val simbolo = o.optString("symbol")
                if (simbolo.isBlank()) null else
                    "$simbolo ${o.optString("name")} " +
                    "${o.optString("time")} estimado " +
                    o.optString("epsForecast")
                        .ifBlank { "sin estimado" } +
                    " (Nasdaq sin clave)"
            }.take(8)
        }.getOrDefault(emptyList())

    /** Alpha Vantage EARNINGS con clave gratuita. */
    fun parseGananciasAlpha188(json: String,
                               simbolo: String): String? =
        runCatching {
            val arr = JSONObject(json)
                .optJSONArray("quarterlyEarnings")
                ?: return@runCatching null
            if (arr.length() == 0) null else {
                val o = arr.optJSONObject(0)
                "$simbolo: reporto " +
                    "${o?.optString("reportedDate")} " +
                    "EPS real ${o?.optString("reportedEPS")} " +
                    "contra estimado " +
                    "${o?.optString("estimatedEPS")} " +
                    "(sorpresa " +
                    "${o?.optString("surprisePercentage")}%)" +
                    " (Alpha Vantage con tu clave gratuita)"
            }
        }.getOrNull()

    // ---------- Red (ambas vias) ----------

    private fun pedir188(url: String,
                         cabeceras: Map<String, String> =
                             emptyMap()): String? =
        runCatching {
            val c = URL(url).openConnection()
                as HttpURLConnection
            c.connectTimeout = 5000
            c.readTimeout = 7000
            c.setRequestProperty("User-Agent",
                "Mozilla/5.0 FENXI")
            c.setRequestProperty("Accept",
                "application/json")
            cabeceras.forEach { (k, v) ->
                c.setRequestProperty(k, v) }
            if (c.responseCode !in 200..299) null
            else c.inputStream.bufferedReader()
                .use { it.readText() }
        }.getOrNull()

    private fun clave188(ctx: Context, id: String): String? =
        BovedaProveedores.leer(ctx, id)
            ?.takeIf { it.isNotBlank() }

    /** Ballenas en cadena: mempool.space sin clave
     * primero; Whale Alert con clave de respaldo. */
    fun cadena188(ctx: Context): Resultado188 {
        val sinClave = pedir188(
            "https://mempool.space/api/mempool/recent")
            ?.let { parseMempool188(it) }
            ?: emptyList()
        val claveWhale = clave188(ctx, "whalealert")
        val conClave = if (claveWhale != null) {
            val desde = System.currentTimeMillis() / 1000 -
                3600
            pedir188("https://api.whale-alert.io/v1/" +
                "transactions?api_key=" +
                URLEncoder.encode(claveWhale, "UTF-8") +
                "&min_value=500000&start=$desde")
                ?.let { parseWhaleAlert188(it) }
                ?: emptyList()
        } else emptyList()
        val lineas = (conClave + sinClave).take(6)
        return if (lineas.isNotEmpty()) Resultado188(
            " En cadena real ahora: " +
                lineas.joinToString("; ") +
                ". Todo el mercado sin excepcion: " +
                "Bitcoin sin clave por mempool.space" +
                (if (claveWhale != null)
                    " y todas las cadenas con tu clave " +
                    "gratuita de Whale Alert."
                 else "; guarda tu clave gratuita de " +
                    "Whale Alert o Etherscan en Ajustes, " +
                    "APIs, campo cifrado, para todas " +
                    "las cadenas."),
            null)
        else Resultado188(
            " En cadena: ninguna fuente respondio " +
                "ahora.",
            "PRÓXIMAMENTE analisis en cadena: " +
                "mempool.space sin clave no respondio " +
                "en este momento" +
                (if (claveWhale == null)
                    " y falta tu clave gratuita oficial " +
                    "de Whale Alert o Etherscan en " +
                    "Ajustes, APIs, campo cifrado; al " +
                    "guardarla se activa y desaparece " +
                    "este aviso."
                 else " y Whale Alert con tu clave " +
                    "tampoco respondio; revisa la " +
                    "clave guardada en Ajustes, APIs."))
    }

    /** Dividendos/ETF: Yahoo sin clave por simbolo
     * primero; Alpha Vantage con clave de respaldo. */
    fun dividendos188(ctx: Context,
                      simbolos: List<String>): Resultado188 {
        val lista = simbolos.map {
            it.uppercase(Locale.US) }.distinct()
            .filter { it.isNotBlank() }.take(8)
            .ifEmpty { listOf("SPY", "QQQ", "DIA",
                "IBIT", "GLD") }
        val claveAlpha = clave188(ctx, "alphavantage")
        val lineas = lista.mapNotNull { simbolo ->
            pedir188("https://query1.finance.yahoo.com" +
                "/v8/finance/chart/" +
                URLEncoder.encode(simbolo, "UTF-8") +
                "?range=5y&interval=1mo&events=div")
                ?.let { parseDividendosYahoo188(it,
                    simbolo) }
                ?: if (claveAlpha != null) pedir188(
                    "https://www.alphavantage.co/query" +
                    "?function=DIVIDENDS&symbol=" +
                    URLEncoder.encode(simbolo, "UTF-8") +
                    "&apikey=" +
                    URLEncoder.encode(claveAlpha,
                        "UTF-8"))
                    ?.let { parseDividendosAlpha188(it,
                        simbolo) }
                else null
        }
        return if (lineas.isNotEmpty()) Resultado188(
            " Dividendos y ETF reales: " +
                lineas.joinToString("; ") +
                ". Todo el mercado sin excepcion por " +
                "simbolo en Portafolio o buscado, por " +
                "lotes; primero sin clave y respaldo " +
                "con tu clave gratuita de Alpha " +
                "Vantage en Ajustes, APIs.",
            null)
        else Resultado188(
            " Dividendos: ninguna fuente respondio " +
                "para ${lista.joinToString()}.",
            "PRÓXIMAMENTE dividendos y datos de ETF: " +
                "Yahoo Finance sin clave no respondio " +
                "para esos simbolos" +
                (if (claveAlpha == null)
                    " y falta tu clave gratuita oficial " +
                    "de Alpha Vantage en Ajustes, APIs, " +
                    "campo cifrado; al guardarla se " +
                    "activa y desaparece este aviso."
                 else " y Alpha Vantage con tu clave " +
                    "tampoco respondio; revisa la " +
                    "clave guardada en Ajustes, APIs."))
    }

    /** Ganancias por empresa: Nasdaq sin clave primero;
     * Alpha Vantage con clave de respaldo. */
    fun ganancias188(ctx: Context,
                     simbolos: List<String>): Resultado188 {
        val hoy = SimpleDateFormat("yyyy-MM-dd",
            Locale.US).format(Date())
        val nasdaq = pedir188(
            "https://api.nasdaq.com/api/calendar/" +
            "earnings?date=$hoy",
            mapOf("Referer" to
                "https://www.nasdaq.com/market-activity" +
                "/earnings"))
            ?.let { parseGananciasNasdaq188(it) }
            ?: emptyList()
        val claveAlpha = clave188(ctx, "alphavantage")
        val lista = simbolos.map {
            it.uppercase(Locale.US) }.distinct()
            .filter { it.isNotBlank() }.take(5)
            .ifEmpty { listOf("AAPL", "MSFT", "NVDA",
                "AMZN", "GOOGL") }
        val alpha = if (claveAlpha != null)
            lista.mapNotNull { simbolo ->
                pedir188("https://www.alphavantage.co/" +
                    "query?function=EARNINGS&symbol=" +
                    URLEncoder.encode(simbolo, "UTF-8") +
                    "&apikey=" +
                    URLEncoder.encode(claveAlpha,
                        "UTF-8"))
                    ?.let { parseGananciasAlpha188(it,
                        simbolo) }
            } else emptyList()
        val lineas = (nasdaq + alpha).take(8)
        return if (lineas.isNotEmpty()) Resultado188(
            " Ganancias por empresa reales: " +
                lineas.joinToString("; ") +
                ". Todo el mercado sin excepcion por " +
                "simbolo en Portafolio o buscado; " +
                "primero sin clave y respaldo con tu " +
                "clave gratuita de Alpha Vantage en " +
                "Ajustes, APIs.",
            null)
        else Resultado188(
            " Ganancias: ninguna fuente respondio " +
                "ahora.",
            "PRÓXIMAMENTE calendario de ganancias " +
                "por empresa: el calendario Nasdaq sin " +
                "clave no respondio en este momento" +
                (if (claveAlpha == null)
                    " y falta tu clave gratuita oficial " +
                    "de Alpha Vantage en Ajustes, APIs, " +
                    "campo cifrado; al guardarla se " +
                    "activa y desaparece este aviso."
                 else " y Alpha Vantage con tu clave " +
                    "tampoco respondio; revisa la " +
                    "clave guardada en Ajustes, APIs."))
    }
}
