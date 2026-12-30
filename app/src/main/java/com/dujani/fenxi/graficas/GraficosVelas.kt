// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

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
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
/**
 * Sistema universal de graficos (fase 75): velas japonesas en
 * tiempo real para todos los mercados. Motor OHLC unico:
 * agrega puntos/velas reales (Kraken, Yahoo, CoinGecko, ticks
 * en vivo) en la temporalidad elegida sin inventar precios.
 * 15S/30S se forman con ticks reales en vivo (ninguna fuente
 * gratuita da historico de segundos: se declara, no se finge).
 * Los demas graficos (linea, barras, velocimetro) intactos.
 */
object GraficosVelas {
    val temporalidades = listOf(
        "15S", "30S", "1M", "5M", "15M", "30M",
        "1H", "4H", "12H", "1D", "1S", "1MES")

    fun duracionMs(t: String): Long = when (t.uppercase()) {
        "15S" -> 15_000L
        "30S" -> 30_000L
        "1M" -> 60_000L
        "5M" -> 5 * 60_000L
        "15M" -> 15 * 60_000L
        "30M" -> 30 * 60_000L
        "1H" -> 3_600_000L
        "4H" -> 4 * 3_600_000L
        "12H" -> 12 * 3_600_000L
        "1D" -> 86_400_000L
        "1S" -> 7 * 86_400_000L
        "1MES" -> 30 * 86_400_000L
        else -> 15 * 60_000L
    }

    fun inicioVela(ahoraMs: Long, t: String): Long {
        val d = duracionMs(t)
        return ahoraMs - Math.floorMod(ahoraMs, d)
    }

    /** OHLC real desde puntos con hora, agrupados por vela. */
    fun velasDesdePuntos(puntos: List<PuntoGrafico>,
                         t: String): List<Vela> {
        val d = duracionMs(t)
        // Fase 224 grupo 18: salida validada en lote
        // (normalizarVelas224, op 18) sin cambiar velas.
        return normalizarVelas224(puntos.filter { it.precio > 0 }
            .sortedBy { it.tiempoEn }
            .groupBy { it.tiempoEn - Math.floorMod(it.tiempoEn, d) }
            .toSortedMap().map { (inicio, ps) ->
                Vela(inicio, ps.first().precio,
                    ps.maxOf { it.precio }, ps.minOf { it.precio },
                    ps.last().precio)
            })
    }

    /** Reagrupa velas reales a una temporalidad mayor. */
    fun reagrupar(velas: List<Vela>, t: String): List<Vela> {
        val d = duracionMs(t)
        // Fase 224 grupo 18: salida validada en lote
        // (normalizarVelas224, op 18) sin cambiar velas.
        return normalizarVelas224(velas.sortedBy { it.tiempoEn }
            .groupBy { it.tiempoEn - Math.floorMod(it.tiempoEn, d) }
            .toSortedMap().map { (inicio, vs) ->
                Vela(inicio, vs.first().apertura,
                    vs.maxOf { it.maximo }, vs.minOf { it.minimo },
                    vs.last().cierre, vs.sumOf { it.volumen })
            })
    }

    /** Vela en curso en tiempo real con un precio nuevo. */
    fun actualizarEnCurso(velas: List<Vela>, precio: Double,
                          ahoraMs: Long, t: String): List<Vela> {
        if (precio <= 0) return velas
        // Fase 197: nunca inyectar el precio vivo
        // en una serie de otro instrumento; eso
        // estiraba la escala de 20 a 49,290 y
        // aplastaba las velas del video. Sin
        // misma escala se conserva la serie tal
        // cual hasta que llegue la descarga
        // correcta del activo abierto.
        val cierre197 = IdentidadSerieGrafica.cierreReciente197(velas)
        if (cierre197 != null &&
            !IdentidadSerieGrafica.mismaEscala197(precio, cierre197))
            return velas
        val inicio = inicioVela(ahoraMs, t)
        val ultima = velas.lastOrNull()
        return if (ultima != null && ultima.tiempoEn >= inicio) {
            velas.dropLast(1) + ultima.copy(
                maximo = maxOf(ultima.maximo, precio),
                minimo = minOf(ultima.minimo, precio),
                cierre = precio)
        } else {
            (velas + Vela(inicio, precio, precio, precio, precio))
                .takeLast(240)
        }
    }

    /** Intervalo Kraken (minutos) mas cercano sin inventar. */
    fun intervaloKraken(t: String): Int = when (t.uppercase()) {
        "15S", "30S", "1M" -> 1
        "5M" -> 5; "15M" -> 15; "30M" -> 30
        "1H" -> 60; "4H" -> 240; "12H" -> 720
        else -> 1440
    }

    /** Intervalo Yahoo equivalente. */
    fun intervaloYahoo(t: String): String = when (t.uppercase()) {
        "15S", "30S", "1M" -> "1m"
        "5M" -> "5m"; "15M" -> "15m"; "30M" -> "30m"
        "1H" -> "60m"; "4H", "12H" -> "60m"
        "1D" -> "1d"; "1S" -> "1wk"; else -> "1mo"
    }

    /** Fase 222: orden unico de temporalidades de la
     *  segunda imagen de Dujani, de 15S a 1MES. */
    val temporalidades222 = temporalidades

    /** Fase 222: milisegundos que faltan para que
     *  concluya la vela en curso, alineados al mismo
     *  limite real con el que se agrupan las velas
     *  (inicioVela + duracion). Al llegar a cero la
     *  siguiente vela ya abrio y la cuenta reinicia. */
    fun restanteVela222(ahoraMs: Long, t: String): Long {
        val d = duracionMs(t)
        val fin = inicioVela(ahoraMs, t) + d
        return (fin - ahoraMs).coerceIn(0L, d)
    }

    /** Fase 222: temporizador legible segun la
     *  temporalidad: segundos, minutos, horas o dias. */
    fun formatoRestante222(restanteMs: Long): String {
        val seg = (restanteMs + 999L) / 1000L
        val dias = seg / 86_400L
        val horas = (seg % 86_400L) / 3_600L
        val min = (seg % 3_600L) / 60L
        val s = seg % 60L
        return when {
            dias > 0 -> "%dD %02d:%02d:%02d".format(
                dias, horas, min, s)
            horas > 0 -> "%d:%02d:%02d".format(horas, min, s)
            else -> "%02d:%02d".format(min, s)
        }
    }

    /** Fase 222: ancho pequeno del boton octogonal
     *  ajustado al tamano de su letra (15S corto,
     *  1MES un poco mas ancho), nunca placa ancha. */
    fun anchoBoton222(t: String): Int =
        if (t.length <= 2) 42 else if (t.length == 3) 50 else 58
}
