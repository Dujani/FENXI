// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria

/**
 * Fase 197: la grafica no aparecia en las
 * temporalidades (video de Dujani 2026-12-26,
 * BTC $49,290.30 con MAX 24 H $22.08, MIN
 * $20.69 y VWAP de 20 a 23, velas aplastadas
 * abajo con vacio arriba).
 *
 * Causa raiz comprobada en el codigo: al
 * descargar las velas de la temporalidad se
 * prueban varias fuentes en paralelo y manda
 * la primera respuesta valida (fase 181), y
 * entre los simbolos Yahoo a probar iba el
 * simbolo pelado «BTC», que en Yahoo Finance
 * no es Bitcoin sino un fondo cotizado de
 * NYSE Arca de unos $21.92 con maximo del dia
 * $22.075, exactamente el $22.08 del video.
 * Cuando esa respuesta llegaba primero, la
 * grafica, el MAX/MIN, el VWAP y Bollinger
 * calculaban con velas de 20 a 23 dolares y
 * luego la vela activa se actualizaba con el
 * precio real de $49,290, estirando la escala
 * de 20 a 49,290 y aplastando todas las velas
 * anteriores casi planas en la parte baja.
 * No faltaban velas: eran velas de otro
 * instrumento con el mismo simbolo.
 *
 * Correccion: nunca probar el simbolo pelado
 * en Yahoo salvo que sea la clave oficial del
 * catalogo para ese activo (CSCO, NVDA); para
 * criptomonedas solo el par correcto
 * SIMBOLO-USD junto a Kraken y CoinGecko con
 * su identificador correcto; y validar la
 * identidad de la serie por activo,
 * temporalidad y fuente rechazando cualquier
 * serie cuya escala sea incompatible con el
 * precio real del activo abierto, en todo el
 * mercado sin excepcion.
 */
object IdentidadSerieGrafica {

    /** Factor maximo de escala entre el cierre
     *  reciente de la serie y el precio real del
     *  activo abierto. El fondo BTC de Yahoo
     *  (22 frente a 49,290) queda fuera por
     *  miles; un movimiento real, incluso en
     *  temporalidades largas, no llega a 4x
     *  entre la ultima vela y el precio vivo. */
    const val FACTOR_ESCALA_197 = 4.0

    /** ¿El activo es criptomoneda a efectos de
     *  simbolo Yahoo? Por categoria, por fuente
     *  (Kraken/CoinGecko) o porque su clave ya
     *  es el par SIMBOLO-USD (catalogo de diez
     *  mercados, donde la categoria dice
     *  ACCIONES pero la clave es BTC-USD). */
    fun esCripto197(def: AssetDef): Boolean {
        val clave = def.claveFuente.trim().uppercase()
        return def.categoria == Categoria.CRIPTO ||
            def.fuente == "Kraken" ||
            def.fuente == "CoinGecko" ||
            clave.endsWith("-USD") ||
            clave.endsWith("-USDT")
    }

    /**
     * Simbolos Yahoo seguros para el activo:
     * - Cripto: solo SIMBOLO-USD. Nunca el
     *   simbolo pelado (BTC, ETH o XRP pelados
     *   en Yahoo son fondos u otros
     *   instrumentos), nunca la clave Kraken
     *   (XXBTZUSD) ni el id CoinGecko (bitcoin).
     * - Tradicional: solo la clave oficial del
     *   catalogo (GC=F, ^IXIC, MXN=X, CSCO).
     *   Nunca el simbolo pelado si difiere de la
     *   clave (NASDAQ pelado no es el indice,
     *   ORO/WTI/USD pelados son otros
     *   instrumentos). Sin clave no se adivina:
     *   lista vacia y el motivo se declara.
     */
    fun simbolosYahoo197(def: AssetDef): List<String> {
        val s = def.simbolo.uppercase().trim()
        if (s.isBlank()) return emptyList()
        if (esCripto197(def)) return listOf("$s-USD")
        val clave = def.claveFuente.trim()
        return if (clave.isBlank()) emptyList()
        else listOf(clave)
    }

    /** Cierre reciente representativo de la
     *  serie: mediana de los ultimos tres
     *  cierres positivos, o null sin velas. */
    fun cierreReciente197(velas: List<Vela>): Double? {
        val cierres = velas.sortedBy { it.tiempoEn }
            .map { it.cierre }.filter { it > 0 }
            .takeLast(3).sorted()
        if (cierres.isEmpty()) return null
        return cierres[cierres.size / 2]
    }

    /**
     * Identidad de escala: la serie es del
     * activo abierto solo si su cierre reciente
     * esta en la misma escala que el precio
     * real. Sin precio de referencia no se
     * rechaza por escala (la proteccion de
     * simbolo ya impide el instrumento ajeno);
     * con referencia, una serie de otro
     * instrumento se rechaza siempre.
     */
    fun escalaCompatible197(
        velas: List<Vela>,
        precioReferencia: Double?
    ): Boolean {
        if (velas.size < 2) return false
        val ref = precioReferencia ?: return true
        if (ref <= 0) return true
        val cierre = cierreReciente197(velas)
            ?: return false
        val razon = cierre / ref
        return razon in
            (1.0 / FACTOR_ESCALA_197)..FACTOR_ESCALA_197
    }

    /** ¿Dos precios estan en la misma escala?
     *  Para no estirar la grafica inyectando el
     *  precio vivo en una serie ajena ni
     *  conservar una vela activa envenenada al
     *  fusionar con la descarga correcta. */
    fun mismaEscala197(a: Double, b: Double): Boolean {
        if (a <= 0 || b <= 0) return false
        val razon = a / b
        return razon in
            (1.0 / FACTOR_ESCALA_197)..FACTOR_ESCALA_197
    }
}
