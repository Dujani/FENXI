// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis


import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.datos.Red
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Barra43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.TemporalidadPersistente143
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.ia.ema
import com.dujani.fenxi.ia.macd
import com.dujani.fenxi.ia.mediaMovil
import com.dujani.fenxi.ia.rsi
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.formatoNumero
import com.dujani.fenxi.nucleo.formatoPrecio

/**
 * Fase 56 (anadido): siglas completas y funcionales.
 * RSI, MACD, ATR, EMA, SMA y BB con su nombre completo, valor real
 * calculado de la serie/velas descargadas y barra amplia
 * industrial. Fase 82: VWAP funcionando con el volumen real
 * por vela de las fuentes ya integradas (Kraken OHLC y Yahoo
 * chart, que ya lo traian y se descartaba); sin volumen en la
 * fuente se declara sin dato, nunca se inventa.
 * Sin la letra suelta de la puntuacion de anomalia en la interfaz.
 */

/** Nivel de sensibilidad: la letra cambia al mover el deslizador.
 *  Umbral bajo = detecta mas = mas sensible. */
fun nivelSensibilidad56(umbral: Double): String = when {
    umbral <= 2.0 -> "MUY SENSIBLE"
    umbral <= 2.8 -> "SENSIBLE"
    umbral <= 3.4 -> "NORMAL"
    else -> "POCO SENSIBLE"
}

/** Fase 82: VWAP real = suma(precio tipico x volumen) /
 *  suma(volumen), solo velas con volumen real de la fuente
 *  (Kraken/Yahoo). Null honesto si ninguna vela trae volumen. */
fun vwap82(velas: List<Vela>): Double? =
    // Fase 177: VWAP calcula en Rust por dentro con
    // respaldo Kotlin de la misma matematica.
    com.dujani.fenxi.nucleo.MotorRust115.vwap177(
        velas.map { it.maximo }, velas.map { it.minimo },
        velas.map { it.cierre }, velas.map { it.volumen })

/** Fase 83: fuente candidata con volumen real para VWAP.
 *  descripcion y unidad se declaran en pantalla: la fuente
 *  usada nunca se esconde ni se finge volumen del indice. */
data class FuenteVwap83(val simbolo: String,
                        val descripcion: String,
                        val unidad: String)

/** Fase 83: VWAP automatico para cualquier mercado. Si las
 *  velas del activo no traen volumen (indice o divisa al
 *  contado, que no se negocian en si mismos), se detecta
 *  sola la fuente equivalente que si se negocia y si publica
 *  volumen por vela, en orden: primero el propio simbolo en
 *  Yahoo si es negociable, despues su futuro (DX futuro ICE
 *  para DXY) y despues su ETF (UUP para DXY). Sin que Dujani
 *  elija nada; la fuente que responda con volumen se declara. */
fun fuentesVwap83(def: AssetDef): List<FuenteVwap83> {
    val clave = def.claveFuente.uppercase()
    fun f(simbolo: String, descripcion: String, unidad: String) =
        FuenteVwap83(simbolo, descripcion, unidad)
    val equivalentes = when (clave) {
        "DX-Y.NYB" -> listOf(
            f("DX=F", "FUTURO ICE DX=F", "PTS"),
            f("UUP", "ETF UUP", "USD"))
        "^GSPC" -> listOf(f("ES=F", "FUTURO ES=F", "PTS"),
            f("SPY", "ETF SPY", "USD"))
        "^IXIC", "^NDX" -> listOf(f("NQ=F", "FUTURO NQ=F", "PTS"),
            f("QQQ", "ETF QQQ", "USD"))
        "^DJI" -> listOf(f("YM=F", "FUTURO YM=F", "PTS"),
            f("DIA", "ETF DIA", "USD"))
        "^VIX" -> listOf(f("VX=F", "FUTURO VX=F", "PTS"),
            f("VIXY", "ETF VIXY", "USD"))
        "^FTSE" -> listOf(f("EWU", "ETF EWU", "USD"))
        "^N225" -> listOf(f("EWJ", "ETF EWJ", "USD"))
        "^HSI" -> listOf(f("EWH", "ETF EWH", "USD"))
        "^MXX" -> listOf(f("EWW", "ETF EWW", "USD"))
        "^TNX" -> listOf(f("ZN=F", "FUTURO ZN=F", "PTS"),
            f("TLT", "ETF TLT", "USD"))
        "^FVX" -> listOf(f("ZF=F", "FUTURO ZF=F", "PTS"),
            f("IEF", "ETF IEF", "USD"))
        "^TYX" -> listOf(f("ZB=F", "FUTURO ZB=F", "PTS"),
            f("TLT", "ETF TLT", "USD"))
        "^IRX" -> listOf(f("BIL", "ETF BIL", "USD"))
        "EURUSD=X" -> listOf(f("6E=F", "FUTURO CME 6E=F", ""))
        "GBPUSD=X" -> listOf(f("6B=F", "FUTURO CME 6B=F", ""))
        "AUDUSD=X" -> listOf(f("6A=F", "FUTURO CME 6A=F", ""))
        "USDJPY=X" -> listOf(f("6J=F", "FUTURO CME 6J=F", ""))
        "MXN=X", "USDMXN=X" -> listOf(
            f("6M=F", "FUTURO CME 6M=F", ""))
        "USDCAD=X" -> listOf(f("6C=F", "FUTURO CME 6C=F", ""))
        "USDCHF=X" -> listOf(f("6S=F", "FUTURO CME 6S=F", ""))
        else -> emptyList()
    }
    if (equivalentes.isNotEmpty()) return equivalentes
    // Negociable (accion, ETF, cripto, futuro, materia prima):
    // su propio simbolo en Yahoo, y en cripto Kraken el par
    // Yahoo equivalente, por si las velas cargadas no traian
    // volumen. Indice/divisa sin equivalente: ninguna, se
    // declara sin volumen propio.
    val propio = when {
        clave.startsWith("^") || clave.endsWith("=X") -> null
        def.fuente == "Kraken" ->
            f(def.simbolo.uppercase() + "-USD",
                def.simbolo.uppercase() + "-USD", "USD")
        else -> f(def.claveFuente, def.claveFuente,
            def.unidad.uppercase())
    }
    return listOfNotNull(propio)
}

/** Fase 83: texto honesto cuando no hay volumen: solo indices
 *  y divisas al contado carecen de volumen propio; en el resto
 *  es la fuente la que no lo dio en esas velas. */
fun textoSinVolumen83(def: AssetDef): String = when {
    def.categoria == Categoria.INDICES || def.unidad == "pts" ->
        "ÍNDICE SIN VOLUMEN PROPIO"
    def.categoria == Categoria.DIVISAS ->
        "DIVISA SIN VOLUMEN PROPIO"
    else -> "SIN VOLUMEN EN LA FUENTE"
}

/** ATR: rango verdadero medio de Wilder sobre velas reales. */
fun atr56(velas: List<Vela>, periodo: Int = 14): Double? =
    // Fase 177: ATR de Wilder en Rust con respaldo Kotlin.
    com.dujani.fenxi.nucleo.MotorRust115.atr177(
        velas.map { it.maximo }, velas.map { it.minimo },
        velas.map { it.cierre }, periodo)

data class Bollinger56(val superior: Double, val media: Double,
                       val inferior: Double, val posicionPct: Double)

/** BB: Bandas de Bollinger 20, 2 desviaciones, sobre cierres reales.
 *  posicionPct: 0 = banda inferior, 100 = banda superior. */
fun bollinger56(cierres: List<Double>, periodo: Int = 20,
                desviaciones: Double = 2.0): Bollinger56? =
    // Fase 177: Bandas de Bollinger en Rust con respaldo.
    com.dujani.fenxi.nucleo.MotorRust115.bollinger177(
        cierres, periodo, desviaciones)?.let {
        Bollinger56(it[0], it[1], it[2], it[3]) }

@Composable
private fun FilaIndicador56(nombre: String, valor: String,
                            fraccion: Float, color: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(nombre, color = Crema42, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(valor, color = color, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(4.dp))
        // Barra amplia industrial, todo el ancho de la placa.
        Barra43(fraccion.coerceIn(0f, 1f), color, alto = 14)
    }
}

@Composable
fun PanelIndicadores56(state: UiState, def: AssetDef, serie: List<Double>,
                       incluirAlgoritmos173: Boolean = true) {
    val q = state.quotes[def.id]
    // Fase 177: causa del SIN DATO en COIN y otros
    // activos no seguidos: los indicadores usaban solo
    // la serie guardada de cierres, que puede venir
    // vacia aunque la grafica ya descargo velas reales
    // de la temporalidad. Ahora, si la serie no alcanza
    // para SMA 50, se descargan de inmediato las velas
    // reales de la temporalidad elegida (la misma de la
    // grafica) y los siete indicadores calculan de esos
    // cierres y velas; sin respuesta se declara SIN
    // DATO con el motivo, sin inventar.
    val temporalidad177 = TemporalidadPersistente143.actual
    var velas177 by remember(def.id, temporalidad177) {
        mutableStateOf<List<Vela>>(emptyList()) }
    LaunchedEffect(def.id, temporalidad177, serie.size) {
        if (serie.size < 50 && velas177.size < 50)
            velas177 = runCatching {
                Red.velasTemporalidad(def, temporalidad177)
            }.getOrDefault(emptyList())
    }
    val serie177 = if (serie.size >= 50) serie
        else velas177.map { it.cierre }
            .takeIf { it.size > serie.size } ?: serie
    val velasInd177 = q?.velas?.takeIf { it.size >= 15 }
        ?: velas177
    val precio = q?.precio ?: serie177.lastOrNull()
    val rsiV = rsi(serie177)
    val macdV = macd(serie177)
    val atrV = atr56(velasInd177)
    val emaV = ema(serie177, 21)
    val periodoSma = if (serie177.size >= 50) 50 else 20
    val smaV = mediaMovil(serie177, periodoSma)
    val bbV = bollinger56(serie177)
    fun dinero(v: Double?) = v?.let {
        formatoPrecio(it, def.decimales.coerceAtMost(2))
    } ?: "SIN DATO"
    fun fraccionPrecio(v: Double?): Float =
        if (v == null || precio == null || precio == 0.0) 0f
        else (v / precio).toFloat().coerceIn(0f, 1f)
    // Fase 177: todo, todo, todo lo que es RSI, MACD,
    // ATR, EMA, SMA, BB y VWAP, nombre completo y valor
    // real, dentro de su propio contorno de indicadores
    // ajustado a la letra y la fuente, sin cortar.
    Placa43(Modifier.fillMaxWidth()) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Etiqueta43("INDICADORES · NOMBRE COMPLETO Y VALOR REAL", Ambar41, 13)
        FilaIndicador56("RSI · ÍNDICE DE FUERZA RELATIVA",
            rsiV?.let { "%.1f".format(it) } ?: "SIN DATO",
            ((rsiV ?: 0.0) / 100).toFloat(),
            when { rsiV == null -> Suave43; rsiV > 70 -> Rojo43
                rsiV < 30 -> Verde43; else -> Ambar41 })
        FilaIndicador56("MACD · CONVERGENCIA Y DIVERGENCIA DE MEDIAS MÓVILES",
            macdV?.let { "%.4f".format(it.histograma) } ?: "SIN DATO",
            if (macdV == null || precio == null || precio == 0.0) 0f
            else (0.5 + macdV.histograma / precio * 20).toFloat(),
            if ((macdV?.histograma ?: 0.0) >= 0) Verde43 else Rojo43)
        FilaIndicador56("ATR · RANGO VERDADERO MEDIO", dinero(atrV),
            if (atrV == null || precio == null || precio == 0.0) 0f
            else (atrV / precio * 10).toFloat(), Ambar41)
        FilaIndicador56("EMA 21 · MEDIA MÓVIL EXPONENCIAL", dinero(emaV),
            fraccionPrecio(emaV),
            if (precio != null && emaV != null && precio >= emaV) Verde43 else Rojo43)
        FilaIndicador56("SMA $periodoSma · MEDIA MÓVIL SIMPLE", dinero(smaV),
            fraccionPrecio(smaV),
            if (precio != null && smaV != null && precio >= smaV) Verde43 else Rojo43)
        FilaIndicador56("BB · BANDAS DE BOLLINGER",
            bbV?.let { "${"%.0f".format(it.posicionPct)} % · " +
                dinero(it.inferior) + " / " + dinero(it.superior) } ?: "SIN DATO",
            ((bbV?.posicionPct ?: 0.0) / 100).toFloat(),
            when { bbV == null -> Suave43
                bbV.posicionPct > 100 -> Rojo43
                bbV.posicionPct < 0 -> Verde43
                else -> Ambar41 })
        // Fase 82/83: VWAP automatico para cualquier mercado.
        // Con volumen en sus velas, ese; sin volumen (indice
        // o divisa al contado), se detecta sola la fuente
        // equivalente con volumen real (futuro ICE DX=F y si
        // no ETF UUP para DXY, etc.), se calcula sin que
        // Dujani elija y se declara la fuente usada. Si
        // ninguna responde con volumen, se declara sin
        // volumen propio, sin inventar.
        val vwapPropio = vwap82(velasInd177)
        var vwapAuto by remember(def.id) {
            mutableStateOf<Pair<Double, FuenteVwap83>?>(null) }
        LaunchedEffect(def.id, vwapPropio == null) {
            if (vwapPropio == null)
                vwapAuto = Red.vwapAutomatico83(def)
        }
        val vwapV = vwapPropio ?: vwapAuto?.first
        val fuenteAuto = vwapAuto?.second
        // Barra/color solo comparables si el VWAP esta en la
        // misma escala que el precio (futuro DX=F si, ETF UUP
        // no): con otra escala, barra neutra y ambar.
        val mismaEscala = precio != null && vwapV != null &&
            precio > 0 && vwapV in precio * 0.5..precio * 2.0
        FilaIndicador56("VWAP · PRECIO MEDIO PONDERADO POR VOLUMEN" +
            when {
                fuenteAuto != null && vwapPropio == null ->
                    " · FUENTE AUTOMÁTICA: " +
                        fuenteAuto.descripcion + " · YAHOO FINANCE"
                else -> q?.fuente?.let { " · " + it.uppercase() } ?: ""
            },
            vwapV?.let {
                val unidad = if (vwapPropio == null && fuenteAuto != null)
                    fuenteAuto.unidad else def.unidad.uppercase()
                when {
                    unidad == "USD" -> dinero(it)
                    unidad.isBlank() ->
                        formatoNumero(it, def.decimales.coerceAtLeast(4))
                    else -> formatoNumero(it, def.decimales) +
                        " " + unidad
                }
            } ?: textoSinVolumen83(def),
            if (mismaEscala) fraccionPrecio(vwapV) else 0.5f,
            when {
                !mismaEscala -> Ambar41
                precio!! >= vwapV!! -> Verde43
                else -> Rojo43
            })
        // Fase 90: 31 algoritmos en 10 apartados, sin quitar
        // nada de lo anterior. Fase 173: en Detalle de
        // Activo van una sola vez en el consenso de
        // Analisis IA, no dentro de los indicadores.
        if (incluirAlgoritmos173)
            PanelAlgoritmos31(state, def, serie177)
    }
    }
}
