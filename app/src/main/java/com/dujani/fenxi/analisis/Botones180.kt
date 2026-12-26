// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.graficas.Vela

/**
 * Fase 180: botones MAX 24H, MIN 24H, VOLUMEN y
 * VARIACION 1H con alto y ancho 40 % menos (factor
 * 0.6 sobre la placa normal) y dato real calculado
 * de las velas reales de 15 minutos de las ultimas
 * 24 horas, no solo de la cotizacion guardada, que
 * en activos no seguidos puede no haber cargado y
 * dejaba los cuatro botones en SIN DATO generico.
 * Sin velas o sin volumen en la fuente se declara
 * el motivo exacto; nunca se inventa el dato.
 */
object Botones180 {
    const val factor180 = 0.6f
    const val alturaBase180 = 33.6f
    const val rellenoVertical180 = 6.6f
    const val rellenoHorizontal180 = 7.8f

    data class Resultado180(
        val maximo24h: Double?,
        val minimo24h: Double?,
        val volumenRatio: Double?,
        val variacion1h: Double?,
        val motivoVolumen: String?,
        val velasUsadas: Int
    )

    fun calcular180(velas: List<Vela>): Resultado180? {
        val ordenadas = velas.filter {
            it.maximo > 0 && it.minimo > 0 && it.cierre > 0
        }.sortedBy { it.tiempoEn }
        if (ordenadas.size < 2) return null
        val fin = ordenadas.last().tiempoEn
        val ventana = ordenadas.filter {
            it.tiempoEn > fin - 86_400_000L
        }.ifEmpty { ordenadas }
        val maximo = ventana.maxOfOrNull { it.maximo }
        val minimo = ventana.minOfOrNull { it.minimo }
        // Variacion 1H: cierre actual contra la vela
        // real de hace una hora (la ultima que cierra
        // en o antes de fin-55min, tolerancia de una
        // vela de 15 minutos).
        val referencia = ordenadas.lastOrNull {
            it.tiempoEn <= fin - 3_300_000L
        }?.takeIf { fin - it.tiempoEn <= 5_400_000L }
        val variacion = referencia?.cierre
            ?.takeIf { it != 0.0 }?.let {
                (ordenadas.last().cierre - it) /
                    kotlin.math.abs(it) * 100.0
            }
        // Volumen: suma de la ultima hora real contra
        // la media de las horas previas con volumen.
        val porHora = ordenadas.groupBy {
            it.tiempoEn / 3_600_000L
        }.toSortedMap().mapValues { (_, lista) ->
            lista.sumOf { it.volumen.coerceAtLeast(0.0) }
        }.filterValues { it > 0 }
        val horas = porHora.values.toList()
        val ratio: Double?
        val motivo: String?
        when {
            horas.isEmpty() -> {
                ratio = null
                motivo = "FUENTE SIN VOLUMEN"
            }
            horas.size < 4 -> {
                ratio = null
                motivo = "VOLUMEN INSUFICIENTE"
            }
            else -> {
                val previas = horas.dropLast(1)
                    .takeLast(23)
                ratio = if (previas.average() > 0)
                    horas.last() / previas.average()
                else null
                motivo = if (ratio == null)
                    "FUENTE SIN VOLUMEN" else null
            }
        }
        return Resultado180(maximo, minimo, ratio,
            variacion, motivo, ventana.size)
    }
}

/**
 * Fase 184: la misma informacion de los botones de la
 * fase 180, ya sin tipo botones, en una sola fila de
 * izquierda a derecha debajo de los dos puntos
 * naranjas (tornillos) de abajo de la grafica:
 * MAX 24 H: monto, MIN 24 H: monto, VOLUMEN: % y
 * VARIACION: %. El volumen es el mismo ratio real de
 * la fase 180 (ultima hora contra la media previa)
 * expresado en porcentaje: x0.31 se lee 31 %.
 */
object FilaDatos184 {
    fun volumenPorcentaje184(ratio: Double?): String? =
        ratio?.let { "%.0f %%".format(it * 100.0) }

    fun texto184(maximo: String, minimo: String,
                 volumen: String, variacion: String): String =
        "MAX 24 H: " + maximo +
            " · MIN 24 H: " + minimo +
            " · VOLUMEN: " + volumen +
            " · VARIACIÓN: " + variacion
}
