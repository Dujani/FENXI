// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Fase 202 ANACRONIA, por orden de Dujani del
 * 2026-12-27 con su captura: GANAS y PIERDES sin la
 * palabra ARRIESGAS; en criptomonedas el monto va con
 * el apalancamiento elegido en Ajustes (tamano, margen
 * y moneda elegida) y recalcula al cambiarlo, porque
 * en cripto no hay contrato como en acciones;
 * confirmacion con una sola cantidad fija a la que la
 * vela debe llegar; direccion largo o corto en claro;
 * y operacion recomendada con cantidad y unidad
 * (minutos, horas, dias o semanas) segun la duracion
 * real de las sesiones simuladas, no solo la unidad.
 */
object Anacronia202 {

    /** Montos de una posicion cripto con apalancamiento:
     *  la cantidad y el monto salen del tamano ya
     *  implementado (TamanoTicket150) con los ajustes
     *  reales; el margen es monto entre apalancamiento. */
    data class Montos202(val ganas: Double,
        val pierdes: Double, val margen: Double,
        val monto: Double, val cantidad: Double,
        val apalancamiento: Int)

    fun montosCripto202(cantidad: Double, monto: Double,
        apalancamiento: Int, entrada: Double,
        objetivo: Double, stop: Double): Montos202? {
        if (cantidad <= 0 || monto <= 0 || entrada <= 0)
            return null
        val apal = apalancamiento.coerceAtLeast(1)
        return Montos202(
            ganas = cantidad * abs(objetivo - entrada),
            pierdes = cantidad * abs(entrada - stop),
            margen = monto / apal, monto = monto,
            cantidad = cantidad, apalancamiento = apal)
    }

    /** Texto del apalancamiento tal cual se lee:
     *  CON 10X, recalcula al cambiar el ajuste. */
    fun textoApal202(apalancamiento: Int): String =
        "CON " + apalancamiento.coerceAtLeast(1) + "X"

    /** Confirmacion con la cantidad fija unica: la vela
     *  debe llegar a ese precio para la operacion. El
     *  precio ya viene formateado en la moneda elegida
     *  una sola vez. */
    fun textoConfirmacion202(alcista: Boolean,
        precioFormateado: String): String =
        (if (alcista) "COMPRAR/LARGO" else "VENDER/CORTO") +
            " CUANDO LA VELA LLEGUE A " + precioFormateado

    /** Direccion en claro: largo gana si sube tras tocar
     *  la cantidad fija (cobro arriba, corte abajo);
     *  corto gana si baja (cobro abajo, corte arriba). */
    fun textoDireccion202(alcista: Boolean): String =
        if (alcista)
            "LARGO · GANA SI SUBE · COBRO ARRIBA · " +
                "CORTE ABAJO"
        else
            "CORTO · GANA SI BAJA · COBRO ABAJO · " +
                "CORTE ARRIBA"

    /**
     * Duracion recomendada real en milisegundos: mediana
     * de velas desde que la entrada se toco hasta el
     * desenlace (objetivo o stop) en las sesiones reales
     * simuladas, por la duracion de cada vela de la
     * resolucion usada. Null honesto si ninguna sesion
     * activada llego a objetivo o stop: no se inventa.
     */
    fun duracionRecomendadaMs202(
        historial: List<MaquinaTiempo149.Sesion149>,
        duracionVelaMs: Long): Long? {
        if (duracionVelaMs <= 0) return null
        val velas = historial.filter {
            it.desenlace ==
                MaquinaTiempo149.Desenlace149.OBJETIVO ||
                it.desenlace ==
                MaquinaTiempo149.Desenlace149.STOP
        }.map { it.velasHastaDesenlace }
            .filter { it > 0 }.sorted()
        if (velas.isEmpty()) return null
        val mediana = if (velas.size % 2 == 1)
            velas[velas.size / 2].toDouble()
        else (velas[velas.size / 2 - 1] +
            velas[velas.size / 2]) / 2.0
        return (mediana * duracionVelaMs).roundToLong()
            .coerceAtLeast(duracionVelaMs)
    }

    /** Cantidad y unidad completas: 45 MINUTOS,
     *  12 HORAS, 3 DIAS, 2 SEMANAS; nunca solo HORAS. */
    fun textoDuracion202(ms: Long): String {
        val minutos = (ms / 60_000.0)
        return when {
            minutos < 60 ->
                minutos.roundToLong().coerceAtLeast(1)
                    .toString() + " MINUTOS"
            minutos < 1440 -> {
                val h = (minutos / 60).roundToLong()
                    .coerceAtLeast(1)
                h.toString() +
                    if (h == 1L) " HORA" else " HORAS" }
            minutos < 10080 -> {
                val d = (minutos / 1440).roundToLong()
                    .coerceAtLeast(1)
                d.toString() +
                    if (d == 1L) " DÍA" else " DÍAS" }
            else -> {
                val s = (minutos / 10080).roundToLong()
                    .coerceAtLeast(1)
                s.toString() +
                    if (s == 1L) " SEMANA" else " SEMANAS" }
        }
    }
}
