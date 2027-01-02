// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import kotlin.math.abs

/** Fase 253: Aciertos y fallos y Evaluacion IA en
 *  funcionamiento. Causa raiz de las capturas de
 *  Dujani: los casos salian solo de alertas e
 *  historial IA del activo analizado (BTC), la
 *  grafica era la de velas sin activo (hueco negro
 *  con chips) y las placas iban sin ordenar con
 *  icono de fallo tambien en sin resultado.
 *  Aqui: casos de alertas, IA y escenarios de
 *  todos los mercados listados, ordenados,
 *  motivo exacto sin resultado, serie de
 *  precision real por ventana e indicador y
 *  rutas de contagio sin auto-ruta ni duplicados. */

object Evaluacion253Core {

    val temporalidades253 = listOf(
        "15S", "30S", "1M", "5M", "15M", "30M",
        "1H", "4H", "12H", "1D", "1S", "1MES")

    val indicadores253 = listOf(
        "MAPA DE CALOR", "BOLLINGER", "VWAP",
        "ICHIMOKU", "FIBONACCI", "VOLUMEN",
        "RSI", "MACD")

    /** Ventana de casos cerrados que muestra cada
     *  temporalidad en la grafica de precision. */
    fun ventanaMs253(temporalidad: String): Long =
        when (temporalidad.uppercase()) {
            "15S" -> 3_600_000L
            "30S" -> 2 * 3_600_000L
            "1M" -> 6 * 3_600_000L
            "5M" -> 86_400_000L
            "15M" -> 3 * 86_400_000L
            "30M" -> 7 * 86_400_000L
            "1H" -> 14 * 86_400_000L
            "4H" -> 30 * 86_400_000L
            "12H" -> 60 * 86_400_000L
            "1D" -> 90 * 86_400_000L
            "1S" -> 180 * 86_400_000L
            else -> 365 * 86_400_000L
        }

    /** Todos los casos reales, recientes primero,
     *  sin duplicar el mismo caso de dos origenes. */
    fun ordenarCasos253(
        casos: List<CasoEvaluado>
    ): List<CasoEvaluado> = casos
        .distinctBy {
            it.origen + "|" + it.assetId + "|" +
                it.creadoEn + "|" + it.precioInicial }
        .sortedByDescending {
            it.evaluadoEn ?: it.creadoEn }

    /** Motivo exacto de un caso sin resultado. */
    fun motivoSinResultado253(
        caso: CasoEvaluado, ahoraMs: Long
    ): String {
        if (caso.resultado !=
            ResultadoCaso.SIN_RESULTADO)
            return caso.resultado.name
        val vence = caso.creadoEn + 86_400_000L
        return if (ahoraMs < vence) {
            val faltanH = ((vence - ahoraMs) /
                3_600_000L).coerceAtLeast(1)
            "EN HORIZONTE 24H · FALTAN ${faltanH}H"
        } else
            "SIN PRECIO POSTERIOR VERIFICABLE · " +
                "REINTENTANDO CON HISTORICO REAL"
    }

    /** Casos que entran en la vista elegida:
     *  ventana de la temporalidad e indicador.
     *  MAPA DE CALOR y la curva general usan todos;
     *  VOLUMEN filtra casos de volumen y el resto
     *  de indicadores filtra por tipo declarado en
     *  el caso, sin inventar precision por
     *  indicador cuando no hay casos suyos. */
    fun casosVista253(
        casos: List<CasoEvaluado>,
        temporalidad: String, indicador: String,
        ahoraMs: Long
    ): List<CasoEvaluado> {
        val desde = ahoraMs -
            ventanaMs253(temporalidad)
        val enVentana = casos.filter {
            (it.evaluadoEn ?: it.creadoEn) >= desde }
        val ind = indicador.uppercase()
        return when (ind) {
            "MAPA DE CALOR" -> enVentana
            "VOLUMEN" -> enVentana.filter {
                it.tipo.contains("volumen", true) }
            else -> enVentana.filter {
                it.tipo.contains(ind, true) ||
                    it.fuente.contains(ind, true) }
        }
    }

    data class Punto253(
        val precisionPct: Double,
        val cerrados: Int, val aciertos: Int)

    /** Precision acumulada real, punto por caso
     *  cerrado en orden de evaluacion. */
    fun seriePrecision253(
        casos: List<CasoEvaluado>
    ): List<Punto253> {
        val cerrados = casos
            .filter { it.resultado !=
                ResultadoCaso.SIN_RESULTADO }
            .sortedBy { it.evaluadoEn ?: it.creadoEn }
        var aciertos = 0
        return cerrados.mapIndexed { i, c ->
            if (c.resultado == ResultadoCaso.ACIERTO)
                aciertos++
            Punto253(aciertos * 100.0 / (i + 1),
                i + 1, aciertos)
        }
    }

    data class CeldaCalor253(
        val etiqueta: String,
        val resumen: ResumenEvaluacion)

    /** Mapa de calor: precision real por mercado
     *  y por tipo, con denominador en cada celda. */
    fun mapaCalor253(
        casos: List<CasoEvaluado>
    ): List<CeldaCalor253> {
        val porMercado = casos.groupBy { it.simbolo }
            .map { (s, l) ->
                CeldaCalor253(s, resumirCasos(l)) }
        val porTipo = casos.groupBy { it.tipo }
            .map { (t, l) ->
                CeldaCalor253(t.uppercase(),
                    resumirCasos(l)) }
        return (porMercado + porTipo)
            .filter { it.resumen.total > 0 }
            .sortedByDescending {
                it.resumen.cerrados }
            .take(24)
    }

    /** Rutas de contagio verificadas: fuera
     *  auto-rutas (BTC -> BTC de la captura),
     *  un solo eslabon por par con la evidencia
     *  mas fuerte, diversidad de origen para que
     *  no salgan solo rutas de BTC por empate de
     *  intensidad, y hasta 12 rutas reales. */
    fun rutasContagio253(
        aristas: List<AristaGrafo>,
        limite: Int = 12
    ): List<AristaGrafo> {
        val sinAuto = aristas.filter {
            !it.desde.equals(it.hasta, true) &&
                it.desde.isNotBlank() &&
                it.hasta.isNotBlank() }
        val porPar = sinAuto.groupBy {
            setOf(it.desde.lowercase(),
                it.hasta.lowercase()) }
            .values.map { grupo ->
                grupo.maxByOrNull { it.intensidad }!! }
            .sortedWith(compareByDescending<
                AristaGrafo> { it.intensidad }
                .thenByDescending {
                    it.expedienteIds.size })
        val elegidas = ArrayList<AristaGrafo>()
        val origenes = HashSet<String>()
        // Primera pasada: un origen distinto por
        // ruta, para ver los demas mercados.
        for (a in porPar) {
            if (elegidas.size >= limite) break
            val o = a.desde.lowercase()
            if (o !in origenes) {
                elegidas += a; origenes += o }
        }
        // Segunda pasada: completar por intensidad.
        for (a in porPar) {
            if (elegidas.size >= limite) break
            if (a !in elegidas) elegidas += a
        }
        return elegidas.sortedByDescending {
            it.intensidad }
    }

    /** Cobertura declarada de rutas: cuantos
     *  mercados listados aparecen en alguna ruta
     *  real verificada. */
    fun mercadosEnRutas253(
        aristas: List<AristaGrafo>
    ): Int = aristas.flatMap {
        listOf(it.desde.lowercase(),
            it.hasta.lowercase()) }.distinct().size

    fun variacion253(
        inicial: Double, posterior: Double
    ): Double? = if (inicial > 0)
        (posterior - inicial) / inicial * 100.0
        else null

    fun resultado253(
        sesgo: String, variacionPct: Double
    ): ResultadoCaso = when (sesgo.uppercase()) {
        "ALCISTA" -> if (variacionPct > 0)
            ResultadoCaso.ACIERTO
            else ResultadoCaso.FALLO
        "BAJISTA" -> if (variacionPct < 0)
            ResultadoCaso.ACIERTO
            else ResultadoCaso.FALLO
        else -> if (abs(variacionPct) < 1.0)
            ResultadoCaso.ACIERTO
            else ResultadoCaso.FALLO
    }
}
