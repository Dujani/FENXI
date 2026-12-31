// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.nucleo.Motor224
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.sqrt
import com.dujani.fenxi.Texto
import com.dujani.fenxi.alertas.Direccion
import com.dujani.fenxi.datos.Ajustes
import com.dujani.fenxi.trading.TamanoTicket150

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

    /** Fase 224 grupo 8: proyeccion ANACRONIA por
     *  horizonte en lote Rust (op 8) con respaldo
     *  Kotlin. Deriva y volatilidad diarias salen
     *  de los rendimientos reales de las velas
     *  (escalados a dia segun su resolucion real)
     *  y el impacto es la ventaja de sesiones con
     *  signo del plan. Null honesto sin precio o
     *  sin rendimientos suficientes. */
    data class Horizonte224(
        val dias: Double, val pSube: Double,
        val esperado: Double, val p5: Double,
        val p95: Double, val invalidacion: Double)

    data class Proyeccion224(
        val horizontes: List<Horizonte224>,
        val sensibilidadPrecio: Double,
        val sensibilidadVolatilidad: Double,
        val sensibilidadImpacto: Double)

    fun proyeccion224(
        precio: Double,
        rendimientosPorVela: List<Double>,
        velasPorDia: Double,
        impacto: Double,
        horizontesDias: List<Double> =
            listOf(1.0, 7.0, 30.0)): Proyeccion224? {
        if (precio <= 0 ||
            rendimientosPorVela.size < 10 ||
            horizontesDias.isEmpty()) return null
        val derivaVela = rendimientosPorVela.average()
        val volVela = sqrt(rendimientosPorVela.sumOf {
            (it - derivaVela) * (it - derivaVela) } /
            rendimientosPorVela.size)
        val porDia = if (velasPorDia > 0 &&
            velasPorDia.isFinite()) velasPorDia else 1.0
        val datos = DoubleArray(
            5 + horizontesDias.size)
        datos[0] = precio
        datos[1] = volVela * sqrt(porDia)
        datos[2] = derivaVela * porDia
        datos[3] = impacto.coerceIn(-1.0, 1.0)
        datos[4] = horizontesDias.size.toDouble()
        horizontesDias.forEachIndexed { i, h ->
            datos[5 + i] = h }
        val r = Motor224.lote(8, datos)
        if (r.size != 5 * horizontesDias.size + 3)
            return null
        val horizontes = horizontesDias.mapIndexed {
                i, dias ->
            val b = 5 * i
            Horizonte224(dias, r[b], r[b + 1], r[b + 2],
                r[b + 3], r[b + 4]) }
        val s = 5 * horizontesDias.size
        return Proyeccion224(horizontes, r[s],
            r[s + 1], r[s + 2])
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
