// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.radar

import com.dujani.fenxi.mercados.MercadosUnificados248
import com.dujani.fenxi.nucleo.AssetDef

/** Fase 252: solo Anomalias. Botoncitos flotantes
 *  30 % mas anchos (mismo alto), unos 200 visibles
 *  intercalandose cada 5 segundos en grupos de 200
 *  que envuelven al final de la lista para recorrer
 *  todos los mercados listados de la fase 248
 *  (diez mercados, 819 entradas, solo listados)
 *  sin dejar un grupo corto de 14. Sin numeros de
 *  grados 0, 90 y 270 en el panel. */
object Anomalias252Core {
    const val BOTONES_VISIBLES252 = 200
    const val ROTACION_MS252 = 5_000L
    /** Ancho actual aproximado del botoncito:
     *  icono 15 + separacion 3 + punto 6 + relleno
     *  horizontal 8 = 32 dp. */
    const val ANCHO_BASE_DP252 = 32f
    const val FACTOR_ANCHO252 = 1.3f
    const val ANCHO_DP252 =
        ANCHO_BASE_DP252 * FACTOR_ANCHO252

    /** Pool completo en el orden listado por Dujani,
     *  sin barajar y sin nada fuera de la lista. */
    fun pool252(): List<AssetDef> =
        MercadosUnificados248.entradas.map { it.aDef() }

    fun ventana252(pool: List<AssetDef>,
                   desplazamiento: Int): List<AssetDef> =
        RadarBotonesCore.ventana(pool, desplazamiento,
            BOTONES_VISIBLES252)

    fun siguiente252(poolSize: Int, actual: Int): Int =
        RadarBotonesCore.siguienteDesplazamiento(
            poolSize, actual, BOTONES_VISIBLES252)

    /** Desplazamientos de un ciclo completo: con 819
     *  entradas son 0, 200, 400, 600 y 800; la ventana
     *  de 800 envuelve al principio (800..813 y
     *  0..185), siempre 200 visibles y todos pasan. */
    fun desplazamientosCiclo252(poolSize: Int): List<Int> {
        if (poolSize <= BOTONES_VISIBLES252)
            return listOf(0)
        val lista = mutableListOf(0)
        var actual = 0
        while (true) {
            val siguiente = siguiente252(poolSize, actual)
            if (siguiente == 0) break
            lista += siguiente
            actual = siguiente
        }
        return lista
    }
}
