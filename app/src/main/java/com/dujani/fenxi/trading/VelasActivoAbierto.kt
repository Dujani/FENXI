// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.*
import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

/**
 * Fase 192: el apartado INVESTIGACION Y BACKTEST
 * AUDITADO se oculta completo de Detalle de Activo por
 * orden de Dujani (solamente es informacion: no compra,
 * no vende, no vota en el consenso, no cambia la senal
 * y no abre pantalla); ANACRONIA, Maquina del Tiempo,
 * consenso y senales no se tocan. ICT y Patrones reciben
 * las velas reales del activo abierto que ya cargo la
 * grafica (antes la grafica las guardaba solo dentro de
 * si misma y estos apartados leian una cotizacion sin
 * velas, por eso decian 0 aunque la grafica mostrara
 * 164 velas reales). Nombres reales sin clave interna
 * M54 y sin duplicados del mismo activo. Day Trading
 * cada activo en su renglon con nombre real, variacion
 * 1 h verde o roja y volumen real, sin ordenes reales.
 */
object VelasGrafica192 {
    // id del activo -> (temporalidad, velas reales que
    // la grafica ya descargo y esta mostrando).
    var estado by mutableStateOf<
        Map<String, Pair<String, List<Vela>>>>(emptyMap())
        private set

    fun guardar(id: String, temporalidad: String,
                velas: List<Vela>) {
        if (id.isBlank() || velas.isEmpty()) return
        val anterior = estado[id]
        if (anterior != null &&
            anterior.first == temporalidad &&
            anterior.second == velas) return
        estado = estado + (id to (temporalidad to velas))
    }

    fun de(id: String): Pair<String, List<Vela>>? =
        estado[id]
}

object VelasActivoAbierto {

    private val porId: Map<String, AssetDef> by lazy {
        (SelectorMercadoCore.universo71().map { it.second } +
            ACTIVOS).associateBy { it.id } }

    /** Nombre real visible, nunca la clave interna
     *  M54-ACCIONES-NVDA ni parecidas. */
    fun nombreReal192(assetId: String): String {
        porId[assetId]?.let { return it.simbolo }
        val limpio = assetId.lowercase()
            .removePrefix("m54-")
        val mercados = listOf("acciones-", "etf-",
            "cripto-", "materias-", "reits-", "indices-",
            "forex-", "bonos-", "derivados-",
            "monetario-")
        var resto = limpio
        for (m in mercados) if (resto.startsWith(m)) {
            resto = resto.removePrefix(m); break }
        return when (resto) {
            "sp500" -> "S&P 500"
            "nasdaq" -> "NASDAQ"
            else -> resto.uppercase()
        }
    }

    /** Misma clave para el mismo activo aunque llegue
     *  por dos caminos (NVDA y M54-ACCIONES-NVDA,
     *  PLATA y M54-MATERIAS-PLATA, NASDAQ, S&P 500). */
    fun claveDedupe192(assetId: String): String =
        nombreReal192(assetId).uppercase()
            .filter { it.isLetterOrDigit() }

    fun <T> sinDuplicados192(
        items: List<T>, id: (T) -> String): List<T> {
        val vistos = mutableSetOf<String>()
        return items.filter {
            vistos.add(claveDedupe192(id(it))) }
    }

    fun velasActivo192(quotes: Map<String, Quote>,
                       def: AssetDef,
                       grafica: Pair<String, List<Vela>>?):
            Pair<String, List<Vela>> {
        val deGrafica = grafica?.second ?: emptyList()
        val deCotizacion = quotes[def.id]?.velas
            ?: emptyList()
        return if (deGrafica.size >= deCotizacion.size)
            (grafica?.first ?: "") to deGrafica
        else "" to deCotizacion
    }

    fun ict192(quotes: Map<String, Quote>, def: AssetDef,
               grafica: Pair<String, List<Vela>>?): String {
        val (temporalidad, velas) =
            velasActivo192(quotes, def, grafica)
        val utiles = velas.filter {
            it.maximo >= it.minimo && it.cierre > 0 }
        val conVelas = sinDuplicados192(
            quotes.values.filter { it.velas.size >= 12 }
        ) { it.assetId }.size
        val cabecera = "Activo abierto " +
            nombreReal192(def.id) + ": "
        val cierre = " Todo el mercado sin excepcion, " +
            "no solamente BTC: $conVelas activos con " +
            "velas reales cargadas ahora; al abrir o " +
            "buscar cualquier otro activo se calcula " +
            "con las velas reales de su grafica junto " +
            "a mini botones y mapa de calor."
        if (utiles.size < 12) return cabecera +
            "SIN DATO: hay ${utiles.size} velas reales " +
            "del activo abierto y faltan " +
            "${12 - utiles.size} para el minimo de 12" +
            (if (temporalidad.isNotBlank())
                " en temporalidad $temporalidad" else "") +
            "; en cuanto la grafica las cargue se " +
            "calcula solo, sin inventar." + cierre
        return cabecera + "con ${utiles.size} velas " +
            "reales" +
            (if (temporalidad.isNotBlank())
                " de temporalidad $temporalidad" else "") +
            " de la grafica: " +
            Habilidades183.ict183(utiles) + cierre
    }

    fun patrones192(quotes: Map<String, Quote>,
                    def: AssetDef,
                    grafica: Pair<String, List<Vela>>?):
            String {
        val (temporalidad, velas) =
            velasActivo192(quotes, def, grafica)
        val deVelas = velas.map { it.cierre }
            .filter { it > 0 }
        val deSerie = (quotes[def.id]?.serie
            ?: emptyList()).filter { it > 0 }
        val serie = if (deVelas.size >= deSerie.size)
            deVelas else deSerie
        if (serie.size < 30) return "SIN DATO: hay " +
            "${serie.size} puntos reales del activo " +
            "abierto " + nombreReal192(def.id) +
            " y faltan ${30 - serie.size} para el " +
            "minimo de 30" +
            (if (temporalidad.isNotBlank())
                " en temporalidad $temporalidad" else "") +
            "; en cuanto la grafica cargue su serie " +
            "real se detecta solo, sin inventar."
        return "Con ${serie.size} puntos reales" +
            (if (temporalidad.isNotBlank() &&
                deVelas.size >= deSerie.size)
                " de temporalidad $temporalidad" else "") +
            " de la grafica de " +
            nombreReal192(def.id) + ": " +
            Habilidades183.patrones183(serie)
    }

    data class FilaDay192(val nombre: String,
                          val variacion1h: Double,
                          val volumenRatio: Double?)

    fun filasDayTrading192(quotes: Map<String, Quote>):
            List<FilaDay192> =
        sinDuplicados192(
            quotes.values.filter { it.variacion1h != null }
                .sortedByDescending {
                    abs(it.variacion1h!!) }
        ) { it.assetId }.take(5).map {
            FilaDay192(nombreReal192(it.assetId),
                it.variacion1h!!, it.volumenRatio) }

    fun textoDayTrading192(quotes: Map<String, Quote>):
            String {
        val filas = filasDayTrading192(quotes)
        if (filas.isEmpty()) return "SIN DATO: la " +
            "fuente todavia no dio variacion de 1 h " +
            "real de ningun activo cargado; scalping " +
            "y momentum intradia esperan ese dato, " +
            "no se inventa."
        return filas.joinToString("\n") {
            it.nombre + " 1 h " +
            Habilidades183.fmt183(it.variacion1h) + "%" +
            (it.volumenRatio?.let { r ->
                ", volumen x" +
                Habilidades183.fmt183(r) } ?: "") } +
            "\nRupturas y scalping solo con " +
            "temporalidades reales de la grafica y " +
            "puerta de disciplina pasada; sin " +
            "ordenes reales: solo mira y avisa, no " +
            "compra ni vende y el dinero real sigue " +
            "bloqueado."
    }
}
