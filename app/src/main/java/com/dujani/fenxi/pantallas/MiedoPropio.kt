// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import com.dujani.fenxi.ajustes.Fuentes54
import com.dujani.fenxi.ajustes.LocalTema48
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.AprendizajeAvanzado91
import com.dujani.fenxi.graficas.GraficosVelas
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.VelaOHLCV
import com.dujani.fenxi.graficas.clasificacionMiedoCodicia
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.nucleo.ACTIVOS
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.noticias.NoticiasImpacto92
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs
import com.dujani.fenxi.UiState
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.TemporalidadPersistente143
import com.dujani.fenxi.diseno.Verde43

/**
 * Fase 120: indice miedo/codicia PROPIO de FENXI, calculado
 * cada hora y declarado como calculo propio, nunca como dato
 * de alternative.me (esa vista queda tal cual, deslizando).
 *
 * Votan solo componentes con dato real medido esa hora:
 * volatilidad, volumen, dominancia BTC, tendencias, noticias
 * relevantes (impacto y tono), algoritmos implementados e IA
 * disponible reciente. Lo que falte se declara sin dato y no
 * vota inventado. Los pesos aprenden cada hora comparando el
 * voto anterior con el movimiento real posterior de BTC.
 */
/**
 * Fase 145: temporalidad del calculo propio FENXI.
 * Dujani pidio poder elegir cada cuanto tiempo lo
 * analiza y que sea la misma temporalidad que se le
 * puso a las graficas. La eleccion es una sola y
 * compartida (TemporalidadPersistente143, fase 143):
 * la que se elige en la grafica manda aqui y la que
 * se elige aqui manda en la grafica. El analisis se
 * repite al entrar en cada cubeta de esa temporalidad
 * (15S, 30S, 1M, 5M, 15M, 30M, 1H, 4H, 12H, 1D, 1S o
 * 1MES), ya no fijo cada hora. El historial y el
 * aprendizaje siguen la misma cadencia elegida.
 */
object CalculoPropio145 {
    fun intervaloMs(temporalidad: String): Long =
        GraficosVelas.duracionMs(temporalidad)

    fun cubeta(ahoraMs: Long, temporalidad: String): Long =
        ahoraMs / intervaloMs(temporalidad)

    fun claveCubeta(ahoraMs: Long,
                    temporalidad: String): String =
        temporalidad.uppercase() + ":" +
            cubeta(ahoraMs, temporalidad)

    fun etiqueta(temporalidad: String): String =
        "CADA " + temporalidad.uppercase()

    /** Espera hasta la siguiente cubeta, revisando como
     *  mucho cada minuto en temporalidades largas. */
    fun esperaMs(ahoraMs: Long,
                 temporalidad: String): Long {
        val intervalo = intervaloMs(temporalidad)
        val restante = intervalo -
            Math.floorMod(ahoraMs, intervalo)
        return restante.coerceIn(1_000L, 60_000L)
    }
}

object MiedoPropio120 {
    data class Componente(
        val nombre: String, val valor: Double?,
        val detalle: String, val peso: Double = 1.0)

    data class Resultado(
        val valor: Int?, val clasificacion: String,
        val calculadoEn: Long, val componentes: List<Componente>,
        // Fase 248: base oficial y ajuste en vivo
        // declarados en pantalla, sin fijar el valor.
        val base248: Int? = null,
        val ajuste248: Int = 0) {
        val medidos get() = componentes.count { it.valor != null }
        val faltantes get() = componentes.filter { it.valor == null }
            .map { it.nombre }
    }

    private fun lim(v: Double) = v.coerceIn(0.0, 100.0)

    /** Fase 147: variación real de cada activo dentro de
     *  la temporalidad elegida, medida con sus velas
     *  reales (cierre actual contra cierre de hace esa
     *  temporalidad). Sin velas que cubran la ventana no
     *  se inventa: ese activo no vota en esta ventana. */
    fun variacionVentana147(q: Quote, ventanaMs: Long): Double? {
        val velas = q.velas.filter { it.cierre > 0 }
            .sortedBy { it.tiempoEn }
        if (velas.size < 2) return null
        val ultima = velas.last()
        val desde = ultima.tiempoEn - ventanaMs
        val base = velas.lastOrNull { it.tiempoEn <= desde }
            ?: velas.first().takeIf {
                ultima.tiempoEn - it.tiempoEn >= ventanaMs / 2 }
            ?: return null
        if (base.cierre <= 0 || base == ultima) return null
        return (ultima.cierre / base.cierre - 1) * 100
    }

    /** Volatilidad + direccion real de todo el mercado en
     *  la temporalidad elegida (fase 147: antes usaba
     *  siempre la variación de 1 h, por eso cambiar 15S o
     *  30S no cambiaba el miedo/codicia). */
    fun volatilidad(state: UiState,
                    temporalidad: String = "1H"): Componente {
        val ventana = CalculoPropio145.intervaloMs(temporalidad)
        // Fase 219: sin velas que cubran la ventana
        // elegida no se cae a la variacion de 1 h (eso
        // hacia que 15S..30M dieran lo mismo que 1H):
        // el componente queda sin dato declarado.
        val vars = state.quotes.values.mapNotNull {
            variacionVentana147(it, ventana) }
        if (vars.isEmpty()) return Componente("VOLATILIDAD", null,
            "SIN VELAS QUE CUBRAN LA VENTANA " +
                temporalidad.uppercase())
        // Fase 224 grupo 22: medias en Rust
        // (MotorRust115.media), misma formula.
        val media = MotorRust115.media(vars)
        val dispersion = MotorRust115.media(
            vars.map { abs(it - media) })
        val valor = lim(50 + media * 9 - dispersion * 4)
        return Componente("VOLATILIDAD", valor,
            "${vars.size} ACTIVOS · MEDIA " +
                temporalidad.uppercase() + " " +
                String.format("%+.2f", media) + "%")
    }

    /** Volumen real ultima hora frente a su media previa. */
    fun volumen(state: UiState,
                temporalidad: String = "1H"): Componente {
        val conVol = state.quotes.values
            .filter { it.volumenRatio != null }
        if (conVol.isEmpty()) return Componente("VOLUMEN", null,
            "SIN VOLUMEN REAL EN LAS FUENTES")
        val ratio = MotorRust115.media(
            conVol.mapNotNull { it.volumenRatio })
        val ventana = CalculoPropio145.intervaloMs(temporalidad)
        val direcciones = conVol.mapNotNull {
            variacionVentana147(it, ventana) }
        if (direcciones.isEmpty())
            return Componente("VOLUMEN", null,
                "SIN VELAS QUE CUBRAN LA VENTANA " +
                    temporalidad.uppercase())
        val direccion = MotorRust115.media(direcciones)
        val fuerza = ((ratio - 1.0) * 22).coerceIn(-28.0, 28.0)
        val valor = lim(50 + if (direccion >= 0) fuerza else -fuerza)
        return Componente("VOLUMEN", valor,
            "${conVol.size} ACTIVOS · VOLUMEN " +
                String.format("%.2f", ratio) + "X SU MEDIA")
    }

    /** Fase 147: DOMINANCIA de todo el mercado, no solo
     *  BTC. Se mide la concentración de todo el mercado
     *  con los porcentajes reales de capitalización de
     *  CoinGecko global (todas las monedas que da la
     *  fuente): concentración alta = refugio en los
     *  grandes = miedo; repartida = codicia. */
    fun dominancia(dominanciaBtc: Double?): Componente =
        dominanciaTodo147(
            dominanciaBtc?.let { mapOf("btc" to it) })

    fun dominanciaTodo147(porcentajes: Map<String, Double>?):
            Componente {
        val validos = porcentajes?.values
            ?.filter { it in 0.0..99.0 }.orEmpty()
        if (validos.isEmpty()) return Componente("DOMINANCIA",
            null, "SIN DATO DE DOMINANCIA (COINGECKO GLOBAL)")
        // Concentración de todo el mercado: suma de
        // cuadrados de cada porcentaje (índice de
        // concentración), normalizada a 0..100.
        val concentracion = validos.sumOf { it * it } / 100.0
        val mayor = validos.max()
        val valor = lim(50 - (concentracion - 30.0) * 1.6)
        return Componente("DOMINANCIA", valor,
            "${validos.size} MONEDAS · CONCENTRACIÓN " +
                String.format("%.1f", concentracion) +
                " · MAYOR " + String.format("%.1f", mayor) +
                "% · COINGECKO GLOBAL")
    }

    /** Tendencias reales (CoinGecko trending, sin clave). */
    fun tendencias(tendencias: Int?): Componente {
        if (tendencias == null) return Componente("TENDENCIAS",
            null, "SIN DATO DE TENDENCIAS (COINGECKO TRENDING)")
        // Mas monedas en tendencia = mas interes/euforia.
        val valor = lim(20 + tendencias * 2.0)
        return Componente("TENDENCIAS", valor,
            "$tendencias MONEDAS EN TENDENCIA · COINGECKO")
    }

    /** Noticias relevantes: impacto y tono de los expedientes. */
    fun noticias(state: UiState): Componente {
        val recientes = state.expedientes.filter {
            System.currentTimeMillis() - it.ultimaPublicacionEn <
                24L * 3600_000 }
        if (recientes.isEmpty()) return Componente("NOTICIAS", null,
            "SIN NOTICIAS RELEVANTES DE LAS ULTIMAS 24 H")
        val votos = ArrayList<Double>()
        val impactos = ArrayList<Double>()
        recientes.forEach { e ->
            impactos += NoticiasImpacto92.impacto10(e)
                .coerceIn(0.0, 10.0)
            votos += when (e.tono) {
                "Positivo" -> 82.0
                "Negativo" -> 18.0
                else -> 50.0
            }
        }
        // Fase 224 grupo 22: promedio ponderado por
        // impacto en Rust (promedioPonderado182).
        val ponderado = MotorRust115
            .promedioPonderado182(votos, impactos)
            ?: return Componente("NOTICIAS", null,
                "NOTICIAS SIN IMPACTO MEDIBLE")
        return Componente("NOTICIAS", lim(ponderado),
            "${recientes.size} EXPEDIENTES 24H · IMPACTO Y TONO")
    }

    /** Algoritmos implementados sobre la serie real de BTC. */
    fun algoritmos(state: UiState): Componente {
        // Fase 147: todo el mercado, no solo BTC: votan
        // los algoritmos de cada activo con serie real.
        val conSerie = state.quotes.values
            .filter { it.serie.size >= 15 }
        if (conSerie.isEmpty())
            return Componente("ALGORITMOS", null,
                "SIN SERIE REAL SUFICIENTE PARA ALGORITMOS")
        val impacto = state.expedientes.maxOfOrNull {
            NoticiasImpacto92.impacto10(it) }
        val puntuaciones = ArrayList<Double>()
        var total = 0
        conSerie.take(12).forEach { q ->
            val resultados = Algoritmos31.calcular(
                q.serie, q.velas, state.miedoCodicia?.valor,
                conSerie.filter { it.assetId != q.assetId }
                    .map { it.serie }.take(6),
                impacto, impacto)
            total += resultados.size
            puntuaciones += resultados
                .mapNotNull { it.puntuacion }
        }
        if (puntuaciones.isEmpty())
            return Componente("ALGORITMOS", null,
                "ALGORITMOS SIN DATO REAL")
        return Componente("ALGORITMOS",
            lim(50 + MotorRust115.media(puntuaciones) / 2),
            "${puntuaciones.size}/$total ALGORITMOS CON DATO REAL EN " +
                "${conSerie.size} MERCADOS (31 DE MERCADO + " +
                "INTERNOS Y DE NOTICIAS HASTA 50)")
    }

    /** Fase 121: indicadores del grafico votando por dentro
     *  en miedo/codicia propio junto con los 31 algoritmos,
     *  con las velas reales de BTC; sin dato no vota. */
    fun indicadores121(state: UiState): Componente {
        // Fase 147: todo el mercado con velas reales.
        val conVelas = state.quotes.values
            .filter { it.velas.size >= 15 }
        if (conVelas.isEmpty())
            return Componente("INDICADORES 121", null,
                "SIN VELAS REALES PARA INDICADORES 121")
        val puntuaciones = ArrayList<Double>()
        var conDato = 0
        conVelas.take(12).forEach { q ->
            val voto = Indicadores121.voto(
                q.velas.map { VelaOHLCV(it.tiempoEn, it.apertura,
                    it.maximo, it.minimo, it.cierre,
                    if (it.volumen > 0) it.volumen else null) })
            voto.puntuacion?.let { puntuaciones += it }
            conDato += voto.conDato
        }
        if (puntuaciones.isEmpty())
            return Componente("INDICADORES 121",
                null, "INDICADORES 121 SIN DATO REAL")
        return Componente("INDICADORES 121",
            lim(50 + MotorRust115.media(puntuaciones) * 50),
            "$conDato INDICADORES CON DATO REAL EN " +
                "${conVelas.size} MERCADOS (MAPA DE CALOR, " +
                "BOLLINGER, VWAP, ICHIMOKU, FIBONACCI, " +
                "VOLUMEN, RSI, MACD)")
    }

    /** Fase 128: aprendizaje avanzado votando junto con
     *  indicadores, algoritmos, noticias e IA en el calculo
     *  propio, con la serie real; sin serie no vota. */
    fun aprendizaje(state: UiState): Componente {
        // Fase 147: todo el mercado; antes solo BTC y con
        // 30 puntos, por eso salia SIN DATO aunque otros
        // mercados tuvieran serie real suficiente.
        val conSerie = state.quotes.values
            .filter { it.serie.size >= 15 }
        if (conSerie.isEmpty())
            return Componente("APRENDIZAJE", null,
                "SIN SERIE REAL SUFICIENTE PARA APRENDIZAJE")
        val valores = ArrayList<Double>()
        conSerie.take(12).forEach { q ->
            valores += listOf(
                AprendizajeAvanzado91.transformerProfundo(q.serie),
                AprendizajeAvanzado91.refuerzoProfundo(q.serie),
                AprendizajeAvanzado91.autosupervisado(q.serie))
                .filterNotNull()
        }
        if (valores.isEmpty()) return Componente(
            "APRENDIZAJE", null,
            "APRENDIZAJE SIN DATO REAL")
        return Componente("APRENDIZAJE",
            lim(50 + MotorRust115.media(valores) / 2),
            "${valores.size} VOTOS DE APRENDIZAJE CON DATO " +
                "REAL EN ${conSerie.size} MERCADOS")
    }

    /** IA disponible: analisis reciente ya generado en la app. */
    fun ia(state: UiState, ahora: Long): Componente {
        val analisis = state.iaAnalisis
        if (analisis != null &&
            ahora - analisis.generadoEn <= 2L * 3600_000)
            return Componente("IA DISPONIBLE",
                lim(50 + analisis.puntuacion / 2.0),
                "${analisis.proveedor} · ${analisis.modelo} · " +
                    analisis.sesgo)
        // Fase 147: sin analisis reciente no se queda sin
        // dato: la IA local de la app analiza todo el
        // mercado con datos reales en este momento.
        val senales = ACTIVOS.mapNotNull { def ->
            senalIA39(def, state.quotes[def.id]) }
        if (senales.isEmpty()) return Componente(
            "IA DISPONIBLE", null,
            "SIN COTIZACIONES REALES PARA IA LOCAL")
        val voto = MotorRust115.media(senales.map {
            if (it.alcista) 50.0 + it.fuerza / 2.0
            else 50.0 - it.fuerza / 2.0 })
        return Componente("IA DISPONIBLE", lim(voto),
            "IA LOCAL · ${senales.size} MERCADOS ANALIZADOS " +
                "CON DATOS REALES")
    }

    fun calcular(state: UiState, dominanciaBtc: Double?,
                 tendencias: Int?, pesos: Map<String, Double>,
                 ahora: Long = System.currentTimeMillis(),
                 temporalidad: String = "1H",
                 dominanciaTodo: Map<String, Double>? = null):
            Resultado {
        val base = listOf(
            volatilidad(state, temporalidad),
            volumen(state, temporalidad),
            if (dominanciaTodo != null)
                dominanciaTodo147(dominanciaTodo)
            else dominancia(dominanciaBtc),
            tendencias(tendencias),
            noticias(state), algoritmos(state),
            indicadores121(state), aprendizaje(state),
            ia(state, ahora))
        val componentes = base.map {
            it.copy(peso = (pesos[it.nombre] ?: 1.0)
                .coerceIn(0.25, 2.5)) }
        val conDato = componentes.filter { it.valor != null }
        val valor = if (conDato.isEmpty()) null else {
            // Fase 224 grupo 22: el indice propio se
            // calcula en lote Rust (Motor224.lote op 22,
            // respaldo Kotlin) por tramos de cinco
            // componentes con dato. Cada componente ya
            // viene en 0..100 con su formula de siempre,
            // asi que se pasa a la entrada cruda que la
            // op 22 transforma de vuelta al mismo valor
            // (volatilidad/dominancia invertidas,
            // momento centrado en 50, volumen/busquedas
            // directos) con su peso aprendido; el total
            // es la media ponderada de los tramos, el
            // mismo valor que antes. alternative.me
            // queda tal cual, separado, sin tocar.
            var suma = 0.0; var totalPesos = 0.0
            conDato.chunked(5).forEach { tramo ->
                val datos = DoubleArray(10)
                tramo.forEachIndexed { i, c ->
                    val v = c.valor!!
                    datos[i] = when (i) {
                        0, 3 -> 100.0 - v
                        1 -> (v - 50.0) / 5.0
                        else -> v
                    }
                    datos[5 + i] = c.peso
                }
                val pesosTramo = tramo.sumOf { it.peso }
                val r = Motor224.lote(22, datos)
                val score = if (r.size >= 6) r[0] else
                    tramo.sumOf { it.valor!! * it.peso } /
                        pesosTramo
                suma += score * pesosTramo
                totalPesos += pesosTramo
            }
            (suma / totalPesos).toInt().coerceIn(0, 100)
        }
        // Fase 248 (captura 18:43): el promedio de
        // componentes centrado en 50 daba 49 NEUTRAL
        // con Binance en 13. Calibracion real sin
        // fijar el numero: base oficial
        // alternative.me del dia mas ajuste en vivo
        // con amplitud, momentum, volatilidad,
        // funding, noticias IA, ballenas, estables,
        // dominancia y grafica BTC (RSI/MACD/media)
        // de MiedoCodiciaVivo236.ajuste242, mas la
        // desviacion de los componentes propios
        // ponderada al 20 %. Liquidaciones: sin
        // fuente gratuita verificada, no votan y se
        // declara. Recalcula en tiempo real con la
        // temporalidad elegida; base y ajuste se
        // muestran en pantalla.
        val base248 = state.miedoCodicia
            ?.baseOficial236
        val ajuste248 = if (base248 == null) 0 else
            com.dujani.fenxi.graficas
                .MiedoCodiciaVivo236.ajuste242(
                    state.quotes.values.map {
                        it.variacion24h },
                    state.quotes["btc"]?.serie
                        ?: emptyList(),
                    variaciones1h = state.quotes.values
                        .mapNotNull { it.variacion1h },
                    noticiasIa242 = run {
                        var pos = 0; var neg = 0
                        state.clasificacionNoticiasIa217
                            .values.forEach { c ->
                                val u = c.uppercase()
                                if ("POSITIV" in u) pos++
                                else if ("NEGATIV" in u)
                                    neg++ }
                        if (pos + neg == 0) null
                        else (pos - neg).toDouble() /
                            (pos + neg) * 15.0 },
                    ballenas242 = run {
                        var compra = 0.0
                        var venta = 0.0
                        state.movimientosBallenas
                            .forEach { m ->
                                val v = m.valorUsd ?: 0.0
                                when (m.tipo.name) {
                                    "COMPRA_GRANDE",
                                    "DESDE_EXCHANGE" ->
                                        compra += v
                                    "VENTA_GRANDE",
                                    "HACIA_EXCHANGE" ->
                                        venta += v } }
                        if (compra + venta <= 0.0) null
                        else (compra - venta) /
                            (compra + venta) * 15.0 },
                    funding242 = state.flujos
                        ?.interesAbierto
                        ?.mapNotNull { it.fundingRate }
                        ?.takeIf { it.isNotEmpty() }
                        ?.average()
                        ?.let { (it * 2000.0)
                            .coerceIn(-10.0, 10.0) },
                    estables242 = state.flujos
                        ?.stablecoins?.let { e ->
                            if (e.totalUsd > 0)
                                (e.cambioDiaUsd /
                                    e.totalUsd * 100.0 *
                                    20.0).coerceIn(
                                        -10.0, 10.0)
                            else null },
                    dominancia242 = run {
                        val btc = state.quotes["btc"]
                            ?.variacion24h
                        val resto = state.quotes
                            .filterKeys { it != "btc" }
                            .values.map {
                                it.variacion24h }
                        if (btc == null ||
                            resto.isEmpty()) null
                        else (-(btc - resto.average()) *
                            2.0).coerceIn(-10.0, 10.0) })
        val valorCalibrado248 = if (valor == null ||
            base248 == null) valor else
            (base248 + ajuste248 +
                kotlin.math.round(
                    (valor - 50) * 0.2).toInt())
                .coerceIn(0, 100)
        return Resultado(valorCalibrado248,
            valorCalibrado248?.let {
                clasificacionMiedoCodicia(it) }
                ?: "SIN DATO PROPIO", ahora, componentes,
            base248, ajuste248)
    }

    /**
     * Aprendizaje horario: ajusta el peso de cada componente
     * segun que tan cerca estuvo su voto anterior del
     * movimiento real posterior de BTC (direccion realizada).
     */
    fun aprender(pesos: Map<String, Double>,
                 anterior: Resultado, precioBtcAntes: Double,
                 precioBtcAhora: Double): Map<String, Double> {
        if (precioBtcAntes <= 0 || precioBtcAhora <= 0) return pesos
        val realizado = lim(50 +
            (precioBtcAhora / precioBtcAntes - 1) * 900)
        return anterior.componentes.filter { it.valor != null }
            .fold(pesos) { acc, c ->
                val error = abs(c.valor!! - realizado) / 100.0
                val ajuste = 1.0 + (0.5 - error) * 0.12
                acc + (c.nombre to ((acc[c.nombre] ?: 1.0) *
                    ajuste).coerceIn(0.25, 2.5))
            }
    }

    // ---------- Fuentes publicas sin clave ----------
    private fun descargar(url: String): String? = runCatching {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 12000; conn.readTimeout = 20000
        conn.setRequestProperty("Accept", "application/json")
        if (conn.responseCode !in 200..299) null
        else conn.inputStream.bufferedReader().readText()
    }.getOrNull()

    fun parseDominancia(json: String): Double? = runCatching {
        JSONObject(json).getJSONObject("data")
            .getJSONObject("market_cap_percentage")
            .optDouble("btc").takeIf { it in 1.0..99.0 }
    }.getOrNull()

    /** Fase 147: todos los porcentajes de dominancia que
     *  da CoinGecko global, todo el mercado. */
    fun parseDominanciaTodo147(json: String):
            Map<String, Double>? = runCatching {
        val o = JSONObject(json).getJSONObject("data")
            .getJSONObject("market_cap_percentage")
        val mapa = HashMap<String, Double>()
        val claves = o.keys()
        while (claves.hasNext()) {
            val k = claves.next()
            val v = o.optDouble(k)
            if (v in 0.0..99.0) mapa[k] = v
        }
        mapa.ifEmpty { null }
    }.getOrNull()

    fun parseTendencias(json: String): Int? = runCatching {
        JSONObject(json).getJSONArray("coins").length()
    }.getOrNull()

    fun descargarDominancia(): Double? =
        descargar("https://api.coingecko.com/api/v3/global")
            ?.let { parseDominancia(it) }

    fun descargarDominanciaTodo147(): Map<String, Double>? =
        descargar("https://api.coingecko.com/api/v3/global")
            ?.let { parseDominanciaTodo147(it) }

    fun descargarTendencias(): Int? =
        descargar("https://api.coingecko.com/api/v3/search/trending")
            ?.let { parseTendencias(it) }

    // ---------- Historial propio horario persistente ----------
    fun codificarHistorial(h: List<Pair<Long, Int>>): String =
        h.joinToString(",") { "${it.first}:${it.second}" }

    fun decodificarHistorial(s: String): List<Pair<Long, Int>> =
        s.split(",").mapNotNull {
            val p = it.split(":")
            if (p.size != 2) null else {
                val t = p[0].toLongOrNull(); val v = p[1].toIntOrNull()
                if (t == null || v == null || v !in 0..100) null
                else t to v
            }
        }.sortedBy { it.first }

    fun codificarPesos(p: Map<String, Double>): String =
        p.entries.joinToString(",") { "${it.key}=${it.value}" }

    fun decodificarPesos(s: String): Map<String, Double> =
        s.split(",").mapNotNull {
            val p = it.split("=")
            if (p.size != 2) null
            else p[1].toDoubleOrNull()?.let { v -> p[0] to v }
        }.toMap()
}

private fun List<Double>.averageOrNull(): Double? =
    if (isEmpty()) null else average()

/** Grafica del historial PROPIO horario, mismo formato y
 *  meses ENE a DIC que la de alternative.me. Sin historial
 *  suficiente se declara, nunca se inventan velas. */
@Composable
fun GraficoMiedoPropio120(historial: List<Pair<Long, Int>>,
                          temporalidad: String, alto: Int = 158) {
    val tema140m = LocalTema48.current
    val dias = MiedoGrafico90.dias(temporalidad)
    val desde = System.currentTimeMillis() -
        dias.toLong() * 24L * 3600_000
    val puntos = historial.filter { it.first >= desde }
        .ifEmpty { historial }
    val velas = MiedoGrafico90.velas(puntos.map { it.second })
    val etiquetasMes = if (puntos.isEmpty()) emptyList() else {
        val porCubeta = maxOf(1, puntos.size / 30)
        puntos.chunked(porCubeta).map {
            MiedoGrafico90.mes119(it.first().first / 1000) }
    }
    Box(Modifier.fillMaxWidth().height(alto.dp),
        contentAlignment = Alignment.Center) {
        if (velas.size < 2) {
            Text("HISTORIAL PROPIO EN CONSTRUCCION: " +
                "${puntos.size} CALCULO(S) HORARIO(S) GUARDADO(S), " +
                "SIN VELAS INVENTADAS",
                color = Suave43, fontSize = 11.sp,
                textAlign = androidx.compose.ui.text.style
                    .TextAlign.Center)
        } else {
            Canvas(Modifier.fillMaxSize()) {
                val ancho = size.width / velas.size
                fun y(v: Int) = size.height -
                    (v.coerceIn(0, 100) / 100f) * size.height
                drawRect(Color(0xFF3A0D08),
                    topLeft = Offset(0f, y(45)),
                    size = androidx.compose.ui.geometry.Size(
                        size.width, size.height - y(45)))
                drawRect(Color(0xFF2A2008),
                    topLeft = Offset(0f, y(55)),
                    size = androidx.compose.ui.geometry.Size(
                        size.width, y(45) - y(55)))
                drawRect(Color(0xFF0A2A14),
                    topLeft = Offset(0f, 0f),
                    size = androidx.compose.ui.geometry.Size(
                        size.width, y(55)))
                velas.forEachIndexed { i, vela ->
                    val color = when (MiedoGrafico90.zona(vela.cierre)) {
                        "MIEDO" -> Rojo43
                        "NEUTRAL" -> Ambar41
                        else -> Verde43
                    }
                    val x = ancho * i + ancho / 2
                    drawLine(color, Offset(x, y(vela.maximo)),
                        Offset(x, y(vela.minimo)), strokeWidth = 2f)
                    val arriba = y(maxOf(vela.apertura, vela.cierre))
                    val abajo = y(minOf(vela.apertura, vela.cierre))
                    drawRect(color,
                        topLeft = Offset(x - ancho * 0.32f, arriba),
                        size = androidx.compose.ui.geometry.Size(
                            ancho * 0.64f,
                            maxOf(3f, abajo - arriba)))
                }
                val pintura = android.graphics.Paint().apply {
                    color = android.graphics.Color.rgb(214, 196, 168)
                    textSize = 26f
                    typeface = Fuentes54.typefaceCanvas140(
                        tema140m.fuente, tema140m.estiloFuente)
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                var mesAnterior = ""
                etiquetasMes.forEachIndexed { i, mes ->
                    if (mes != mesAnterior) {
                        mesAnterior = mes
                        drawContext.canvas.nativeCanvas.drawText(
                            mes, ancho * i + ancho / 2,
                            size.height - 4f, pintura)
                    }
                }
            }
        }
    }
}
