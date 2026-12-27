// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

import org.json.JSONObject

/**
 * Fase 194: el Mapa de Calor no aparecia en la captura
 * de Dujani (boton activo en rojo, leyenda MAPA DE CALOR
 * en rojo, fondo oscuro rojizo de la nube Ichimoku y
 * ninguna zona de liquidez). Causas exactas:
 *
 * 1. El libro solo venia de Kraken Depth y solo para 16
 *    simbolos fijos (parKraken119); un activo sin par en
 *    esa lista (acciones como COIN y la mayoria de
 *    criptomonedas) quedaba con libro vacio y el mapa
 *    no se pintaba, sin decir el motivo en la grafica.
 * 2. Cuando si habia libro, el resplandor era tan tenue
 *    (alfa maxima 0,15) que las zonas apenas se veian.
 *
 * Correccion: el libro real se busca en orden en Kraken
 * Depth (par conocido y par dinamico SIMBOLOUSD), OKX
 * publico sin clave (SIMBOLO-USDT) y Coinbase Exchange
 * publico sin clave (SIMBOLO-USD), verificados en vivo
 * el 2026-12-26. Si ninguna fuente trae libro real del
 * activo, la grafica declara el motivo exacto en una
 * placa industrial en lugar de dejar el fondo vacio, y
 * nunca se inventa liquidez ni manchas falsas. Con
 * libro, las zonas difuminadas se pintan con alfa
 * visible segun la intensidad real de cada fila.
 */
object MapaCalor194 {

    data class Resultado(
        val libro: List<Indicadores121.NivelLibro>,
        /** Fuente real que respondio, "" si ninguna. */
        val fuente: String,
        /** Motivo exacto si no hay libro, "" si hay. */
        val motivo: String)

    /** Alfa pico visible de cada zona difuminada segun
     *  la intensidad real 0..1 de su fila: antes
     *  0,02..0,15 (casi invisible); ahora 0,12..0,52,
     *  detras de las velas sin taparlas. */
    fun alfaPico(intensidad: Float): Float =
        .12f + .40f * intensidad.coerceIn(0f, 1f)

    /** Simbolo limpio para formar pares publicos: solo
     *  letras y numeros en mayusculas (BTC, PEPE...).
     *  Simbolos con guion, punto o indice no forman par
     *  de libro y devuelven null, sin inventar. */
    fun simboloPar(simbolo: String): String? {
        val s = simbolo.uppercase().trim()
            .removeSuffix("-USD").removeSuffix("USDT")
            .removeSuffix("USD")
        return s.takeIf {
            it.length in 2..12 &&
                it.all { c -> c.isLetterOrDigit() } }
    }

    /** Par Kraken dinamico SIMBOLOUSD (PEPEUSD existe
     *  aunque no estaba en la lista fija de 16). */
    fun parKrakenDinamico(simbolo: String): String? =
        simboloPar(simbolo)?.let { "${it}USD" }

    fun instrumentoOkx(simbolo: String): String? =
        simboloPar(simbolo)?.let { "$it-USDT" }

    fun productoCoinbase(simbolo: String): String? =
        simboloPar(simbolo)?.let { "$it-USD" }

    /** Libro OKX publico: data[0].bids/asks con
     *  [precio, cantidad, ...]. Vacio si la respuesta
     *  no es de libro (instrumento inexistente). */
    fun parseLibroOkx(json: String):
            List<Indicadores121.NivelLibro> =
        runCatching {
            val raiz = JSONObject(json)
            if (raiz.optString("code") != "0")
                return emptyList()
            val datos = raiz.optJSONArray("data")
                ?.optJSONObject(0) ?: return emptyList()
            fun niveles(nombre: String, compra: Boolean) =
                datos.optJSONArray(nombre)?.let { arr ->
                    (0 until arr.length()).mapNotNull { i ->
                        val n = arr.optJSONArray(i)
                            ?: return@mapNotNull null
                        val precio = n.optString(0)
                            .toDoubleOrNull()
                        val cantidad = n.optString(1)
                            .toDoubleOrNull()
                        if (precio == null || cantidad == null ||
                            precio <= 0 || cantidad <= 0) null
                        else Indicadores121.NivelLibro(
                            precio, cantidad, compra)
                    }
                } ?: emptyList()
            niveles("bids", true) + niveles("asks", false)
        }.getOrDefault(emptyList())

    /** Libro Coinbase Exchange publico nivel 2:
     *  bids/asks [precio, cantidad, ordenes]. */
    fun parseLibroCoinbase(json: String):
            List<Indicadores121.NivelLibro> =
        runCatching {
            val raiz = JSONObject(json)
            fun niveles(nombre: String, compra: Boolean) =
                raiz.optJSONArray(nombre)?.let { arr ->
                    (0 until arr.length()).mapNotNull { i ->
                        val n = arr.optJSONArray(i)
                            ?: return@mapNotNull null
                        val precio = n.optString(0)
                            .toDoubleOrNull()
                        val cantidad = n.optString(1)
                            .toDoubleOrNull()
                        if (precio == null || cantidad == null ||
                            precio <= 0 || cantidad <= 0) null
                        else Indicadores121.NivelLibro(
                            precio, cantidad, compra)
                    }
                } ?: emptyList()
            niveles("bids", true) + niveles("asks", false)
        }.getOrDefault(emptyList())

    /** Motivo exacto para la placa de la grafica cuando
     *  no hay zonas que pintar. Sin libro de ninguna
     *  fuente: se dice que el activo no tiene libro
     *  real en Kraken, OKX ni Coinbase (acciones,
     *  indices, divisas y materias primas no tienen
     *  libro publico sin clave); con libro pero fuera
     *  del tramo visible: se dice eso, sin fondo
     *  vacio que parezca mapa. */
    fun motivoSinZonas(simbolo: String,
                       hayLibro: Boolean,
                       cargando: Boolean = false): String =
        when {
            cargando ->
                "MAPA DE CALOR: CARGANDO LIBRO REAL DE " +
                    "${simbolo.uppercase()}..."
            hayLibro ->
                "MAPA DE CALOR: LIBRO REAL FUERA DEL " +
                    "TRAMO VISIBLE DE ${simbolo.uppercase()}"
            else ->
                "MAPA DE CALOR SIN LIBRO REAL: " +
                    "${simbolo.uppercase()} NO TIENE LIBRO " +
                    "PUBLICO SIN CLAVE EN KRAKEN, OKX NI " +
                    "COINBASE"
        }

    /** Fase 199: el libro que respondio era de otro
     *  instrumento con el mismo simbolo (META token
     *  ~2.3 frente a META accion ~700) y se rechazo
     *  por escala incompatible con el precio real. */
    fun motivoLibroIncompatible(simbolo: String): String =
        "MAPA DE CALOR SIN LIBRO COMPATIBLE: EL LIBRO " +
            "DE ${simbolo.uppercase()} EN KRAKEN, OKX Y " +
            "COINBASE ES DE OTRO INSTRUMENTO Y SE " +
            "RECHAZO POR ESCALA"
}
}
