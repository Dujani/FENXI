// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * Fase 199: ajustes de las capturas de Dujani del
 * 2026-12-27. Causa del mapa de calor de META: el libro
 * que llegaba era de otro instrumento con el mismo
 * simbolo (demanda 2.315 y oferta 2.347 frente a META
 * en torno a 700), igual que el fondo BTC de Yahoo de
 * la fase 197; por eso decia libro fuera del tramo
 * visible pese a haber demanda y oferta. Ahora el
 * libro se valida contra el precio real del activo
 * abierto y el tramo visible se amplia solo lo justo
 * para incluir los niveles cercanos al precio.
 */
object LibroCompatibleGrafica {

    /** Libro compatible solo si su precio medio esta en
     *  la escala real del activo abierto (factor 4,
     *  como la identidad de serie de la fase 197). Sin
     *  precio de referencia no se rechaza a ciegas. */
    fun libroCompatible(
        libro: List<Indicadores121.NivelLibro>,
        precioReferencia: Double?): Boolean {
        if (libro.isEmpty()) return false
        val ref = precioReferencia?.takeIf {
            it > 0 && it.isFinite() } ?: return true
        val medio = MapaCalor146.precioMedio(libro)
            ?: libro.map { it.precio }
                .filter { it > 0 }.average()
                .takeIf { it > 0 } ?: return false
        val factor = max(medio, ref) / min(medio, ref)
        return factor <= 4.0
    }

    /** Tramo visible ampliado solo lo justo para que los
     *  niveles del libro cercanos al precio actual
     *  queden dentro y sus zonas se pinten detras de
     *  las velas; la ampliacion se topa al 35 % del
     *  rango por lado para no aplastar las velas. */
    fun tramoConLibro(min0: Double, max0: Double,
        libro: List<Indicadores121.NivelLibro>,
        precioActual: Double?): Pair<Double, Double> {
        if (libro.isEmpty() || max0 <= min0)
            return min0 to max0
        val ref = precioActual?.takeIf { it > 0 }
            ?: MapaCalor146.precioMedio(libro)
            ?: return min0 to max0
        val rango = max0 - min0
        val tope = rango * 0.35
        val cercanos = libro.map { it.precio }
            .filter { it > 0 &&
                it >= min0 - tope && it <= max0 + tope &&
                max(it, ref) / min(it, ref) <= 4.0 }
        if (cercanos.isEmpty()) return min0 to max0
        return min(min0, cercanos.min()) to
            max(max0, cercanos.max())
    }

    /** Mini ventana de derivados en palabras claras: la
     *  puntuacion es fuerza de compra o venta de
     *  derivados, no un porcentaje ni una certeza. El
     *  calculo real no cambia. */
    fun textoDerivados(puntuacion: Double): String =
        "Fuerza " +
            (if (puntuacion > 0) "compra" else "venta") +
            " derivados " +
            "%.2f".format(Locale.US, puntuacion) +
            " · no es % ni certeza · hace 0 s"

    /** Porcentaje ganadora/perdedora con su denominador
     *  de sesiones activadas declarado. */
    fun pctConDenominador(pct: Double,
        activadas: Int): String =
        "%.0f %% DE %d ACTIVADAS".format(
            Locale.US, pct, activadas)
}
