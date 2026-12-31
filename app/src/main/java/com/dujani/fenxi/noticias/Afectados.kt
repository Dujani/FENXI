// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.datos.Red
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import com.dujani.fenxi.alertas.Direccion

/**
 * Fase 223: mercados afectados con precio real.
 * Causa del SIN DATO en COIN: el afectado salia con un
 * id propio (m65-coin) que nunca estaba entre las
 * cotizaciones cargadas, asi que precio, variacion y
 * Entrada/Objetivo/Stop salian SIN DATO aunque la
 * fuente si cotiza COIN. Ahora cada afectado sin
 * cotizacion cargada se pide de verdad con respaldo
 * (Red.cotizacionConRespaldo92: CoinGecko, Binance,
 * Kraken y Yahoo en cripto; Yahoo, Twelve Data y
 * Alpha Vantage en tradicional), se guarda cinco
 * minutos y, si ninguna fuente responde, queda el
 * motivo exacto con las fuentes intentadas y la hora,
 * nunca un SIN DATO generico si el dato existe.
 */
object Afectados223 {
    private val cache =
        ConcurrentHashMap<String, Pair<Long, Quote>>()
    private val motivos = ConcurrentHashMap<String, String>()

    fun motivo223(def: AssetDef): String =
        motivos[def.id] ?: ""

    fun hora223(ms: Long): String {
        val f = SimpleDateFormat("HH:mm", Locale("es", "MX"))
        f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
        return f.format(Date(ms)) + " CDMX"
    }

    fun fechaHora223(ms: Long): String {
        val f = SimpleDateFormat("dd/MM HH:mm",
            Locale("es", "MX"))
        f.timeZone = TimeZone.getTimeZone("America/Mexico_City")
        return f.format(Date(ms)) + " CDMX"
    }

    /** Direccion del impacto: tono x impacto/10. */
    fun direccion223(tono: String, impacto: Double): Double {
        val t = tono.uppercase()
        val magnitud = (impacto / 10.0).coerceIn(0.0, 1.0)
        return when {
            t.contains("POSITIV") -> magnitud
            t.contains("NEGATIV") -> -magnitud
            else -> 0.0
        }
    }

    fun direccionTexto223(tono: String,
                          variacion: Double?): String {
        val t = tono.uppercase()
        return when {
            t.contains("POSITIV") -> "ALCISTA"
            t.contains("NEGATIV") -> "BAJISTA"
            variacion != null && variacion > 0 -> "ALCISTA"
            variacion != null && variacion < 0 -> "BAJISTA"
            else -> "NEUTRAL"
        }
    }

    private fun fuentesIntentadas223(def: AssetDef): String =
        if (def.categoria == Categoria.CRIPTO)
            "COINGECKO, BINANCE, KRAKEN Y YAHOO FINANCE"
        else "YAHOO FINANCE, TWELVE DATA Y ALPHA VANTAGE"

    /**
     * Cotizacion real del afectado: la cargada si existe,
     * la guardada de hace menos de cinco minutos o una
     * pedida ahora con respaldo. Null solo si ninguna
     * fuente respondio, con motivo exacto guardado.
     */
    suspend fun quote223(def: AssetDef,
                         cargada: Quote?): Quote? {
        if (cargada != null && cargada.precio > 0) {
            motivos.remove(def.id)
            return cargada
        }
        val ahora = System.currentTimeMillis()
        cache[def.id]?.let { (en, q) ->
            if (ahora - en < 5 * 60_000L) return q
        }
        val q = withContext(Dispatchers.IO) {
            runCatching {
                Red.cotizacionConRespaldo92(def, ahora)
            }.getOrNull()
        }
        if (q != null && q.precio > 0) {
            cache[def.id] = ahora to q
            motivos.remove(def.id)
            return q
        }
        motivos[def.id] = "SIN PRECIO REAL DE " +
            def.simbolo + ": " + fuentesIntentadas223(def) +
            " NO RESPONDIERON · " + hora223(ahora) +
            " · SE REINTENTA AL VOLVER A ENTRAR"
        return null
    }
}
