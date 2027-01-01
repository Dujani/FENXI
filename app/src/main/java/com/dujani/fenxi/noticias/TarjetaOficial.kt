// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.ajustes.MayusculasCore
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.ia.senalIA39
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import com.dujani.fenxi.UiState
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Cobre41
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Dato43
import com.dujani.fenxi.diseno.IconoActivo43
import com.dujani.fenxi.diseno.IconoDiseno49
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Spark43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.TAMANO_ICONO_MERCADO103
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.formatoPrecio
import com.dujani.fenxi.nucleo.formatoVariacion

/**
 * Fase 156: tarjeta clasificada de noticia oficial con
 * EXACTAMENTE el mismo formato de TarjetaNoticiaImpacto92
 * (peso mexicano, China, impacto alto): contorno
 * industrial propio por tarjeta, punto y activo/hora,
 * impacto con decimales y barritas, icono oficial del
 * activo en su placa, titular, variacion y minigrafica
 * reales, PUBLICO/DECLARA, correlacion noticia-precio
 * con barra, tono y fuentes, ENTRADA/OBJETIVO/STOP ya
 * calculados y pie activo/hora/verificada. La usan el
 * rastreador del Congreso, los 8-K de SEC EDGAR y los
 * resultados XBRL, para que ninguna noticia nueva entre
 * con formato distinto. El detalle completo va dentro
 * de la tarjeta en renglones claros y el consenso se
 * despliega al tocar, sin pared repetida.
 */
@Composable
fun TarjetaOficial156(
    state: UiState,
    def: AssetDef?,
    simbolo: String,
    encabezado: String,
    titular: String,
    impacto: Double,
    publico: String,
    declara: String,
    tono: String,
    fuentes: String,
    verificada: String,
    color: Color,
    detalle: @Composable ColumnScope.() -> Unit,
    consenso: (@Composable () -> Unit)? = null,
    abrirFicha: ((AssetDef) -> Unit)? = null,
    botones: @Composable () -> Unit = {},
    /** Fase 224 agregado: fecha/hora reales de
     *  presentacion si la fuente las da (ya
     *  formateadas); null declara sin hora
     *  exacta de la fuente, sin inventarla. */
    fechaTexto224: String? = null
) {
    val quote = def?.let { state.quotes[it.id] }
    val correlacion = NoticiasImpacto92.correlacion(
        null, quote?.variacion24h)
    var abierto by remember(encabezado + titular) {
        mutableStateOf(false) }
    Placa43(Modifier.fillMaxWidth(), acento = color,
        alTocar = if (def != null && abrirFicha != null)
            ({ abrirFicha(def) }) else null) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape)
                    .background(color))
                Spacer(Modifier.width(6.dp))
                // Fase 217: abajo no se repite la fecha
                // de arriba; Congreso/SEC dan fecha sin
                // hora exacta y se declara, sin 00:00 falso.
                Text((simbolo + " · " +
                    (fechaTexto224 ?: "SIN HORA EXACTA " +
                        "DE LA FUENTE")).uppercase(),
                    color = color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                // Fase 240: numeros a la izquierda de
                // la barra roja de cuadritos.
                Text(String.format(Locale.US, "%.1f / 10",
                    impacto), color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
                Spacer(Modifier.width(6.dp))
                BarraSemaforo92((impacto / 10).toFloat(), color,
                    Modifier.width(86.dp))
            }
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.Top) {
                if (def != null) IconoActivo43(simbolo,
                    TAMANO_ICONO_MERCADO103)
                else IconoDiseno49(Icons.Filled.Newspaper,
                    TAMANO_ICONO_MERCADO103)
                Spacer(Modifier.width(10.dp))
                Text(titular.uppercase(), color = Crema42,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 19.sp,
                    modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.Start,
                    modifier = Modifier.width(132.dp)) {
                    if (quote != null) {
                        Text(formatoVariacion(quote.variacion24h),
                            color = if (quote.variacion24h >= 0)
                                Verde43 else Rojo43,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1, softWrap = false)
                        val serie = quote.serie.ifEmpty {
                            quote.velas.map { it.cierre } }
                        if (serie.size >= 2) Spark43(serie,
                            quote.variacion24h >= 0,
                            Modifier.fillMaxWidth(),
                            precioActual = quote.precio)
                        else Text("SIN SERIE REAL TODAVÍA",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false)
                    } else {
                        Text("SIN DATO", color = Rojo43,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1, softWrap = false)
                        Text("SIN SERIE REAL TODAVÍA",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false)
                    }
                    Text("$simbolo / USD · 24H", color = Suave43,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End,
                    modifier = Modifier.width(140.dp)) {
                    Text("PUBLICÓ:", color = Ambar41,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End, maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.fillMaxWidth())
                    Text(publico.uppercase(), color = Ambar41,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth())
                    Text("DECLARA: " + declara.uppercase(),
                        color = Cobre41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CORRELACIÓN NOTICIA-PRECIO: " +
                    (correlacion?.first ?: "SIN DATO REAL"),
                    color = Suave43, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                BarraSemaforo92(correlacion?.second ?: 0f,
                    if (correlacion == null) Rojo43 else Ambar41,
                    Modifier.width(86.dp))
            }
            Text("TONO " + tono.uppercase() + " · " +
                fuentes.uppercase(), color = Suave43,
                fontSize = 10.sp)
            val senal = def?.let { senalIA39(it, quote) }
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Dato43("ENTRADA", senal?.let {
                    formatoPrecio(it.entrada,
                        MayusculasCore.decimales63(it.entrada)) }
                    ?: "SIN DATO", Crema42, Modifier.weight(1f))
                Dato43("OBJETIVO", senal?.let {
                    formatoPrecio(it.objetivo,
                        MayusculasCore.decimales63(it.objetivo)) }
                    ?: "SIN DATO", Verde43, Modifier.weight(1f))
                Dato43("STOP", senal?.let {
                    formatoPrecio(it.stopLoss,
                        MayusculasCore.decimales63(it.stopLoss)) }
                    ?: "SIN DATO", Rojo43, Modifier.weight(1f))
            }
            Spacer(Modifier.height(5.dp))
            detalle()
            // Fase 160: boton Ver consenso oculto en
            // todas las tarjetas de Noticias; el consenso
            // sigue por dentro en el apartado de
            // algoritmos, sin boton repetido.
            Spacer(Modifier.height(5.dp))
            botones()
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape)
                    .background(color))
                Spacer(Modifier.width(6.dp))
                Text(encabezado.uppercase(), color = color,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                Text(verificada.uppercase() + "  ›",
                    color = Verde43, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
            }
        }
    }
}

/**
 * Fase 172: impacto VIVO de tarjeta oficial. El impacto
 * historico (p.ej. trimestre XBRL 9.0) baja con la
 * antiguedad real de su fecha y solo confirma un poco
 * con reaccion/volumen actuales; tras >12 h ya no sigue
 * 9.0 y tras meses cae a impacto bajo. Recalculado al
 * recomponer (clave 15 s en Noticias) y noticias 60 s.
 */
// Antes impactoVivo182 (fase 182); fase 224
// continuo op24 sin suelo fijo.
fun impactoVivo172(base: Double, fechaMs: Long?,
        variacion24h: Double? = null,
        volumenRatio: Double? = null,
        ahoraMs: Long = System.currentTimeMillis()): Double {
    // Fase 224 agregado NVDA: impacto vivo continuo
    // op 24 en lote Rust con respaldo Kotlin, sin
    // suelo 0.5 ni topes por bandas: una noticia
    // vieja sigue bajando por fecha y hora reales
    // (30 dias ~0.45 de un 9.0, 90 dias ~0.01) y
    // nunca se clava arriba. Lo pintado se
    // redondea a un decimal como antes; el orden
    // usa impactoContinuo224 sin redondear.
    val continuo = impactoContinuo224(base, fechaMs,
        variacion24h, volumenRatio, ahoraMs)
    return kotlin.math.round(continuo * 10) / 10.0
}

/** Fase 224: impacto vivo continuo sin redondear
 *  para ordenar (op 24). Sin fecha real de la
 *  fuente la edad es un ano declarado en el
 *  calculo: baja al fondo, no se inventa fecha. */
fun impactoContinuo224(base: Double, fechaMs: Long?,
        variacion24h: Double? = null,
        volumenRatio: Double? = null,
        ahoraMs: Long = System.currentTimeMillis()):
        Double {
    val edadH = if (fechaMs == null || fechaMs <= 0)
        24.0 * 365
        else maxOf(0.0, (ahoraMs - fechaMs) / 3600000.0)
    val r = com.dujani.fenxi.nucleo.Motor224.lote(24,
        doubleArrayOf(base, edadH,
            variacion24h ?: 0.0, volumenRatio ?: 1.0))
    return r.firstOrNull() ?: 0.01
}

fun fechaMs172(texto: String): Long? {
    val t = texto.trim()
    for (f in listOf("yyyy-MM-dd", "MM/dd/yyyy", "dd/MM/yyyy")) {
        runCatching {
            return java.text.SimpleDateFormat(f, Locale.US)
                .apply { isLenient = false }.parse(t)?.time
        }
    }
    return null
}

/** Importe maximo del rango declarado, o null sin dato. */
fun importeMaximo156(rango: String): Double? =
    Regex("\\$([\\d,]+)").findAll(rango)
        .mapNotNull { it.groupValues[1]
            .replace(",", "").toDoubleOrNull() }
        .maxOrNull()

/**
 * Impacto 0..10 con un decimal de una operacion del
 * Congreso, declarado: importe declarado, atraso en
 * declararlo, si toca un activo seguido y reaccion
 * real del activo. Sin inventar: sin importe legible
 * el importe no suma.
 */
fun impactoCongreso156(fila: FilaPtr155, seguido: Boolean,
        variacion24h: Double?): Double {
    var puntos = 20.0
    val importe = importeMaximo156(fila.rangoImporte)
    // Fase 224 grupo 13: score SEC/Congreso en
    // lote Rust op 13 (monto declarado, dias de
    // atraso reales y tipo compra/venta); su
    // magnitud 0..1 sustituye la tabla de
    // importe por los mismos 30 puntos maximos.
    // Sin importe legible no suma, como antes.
    puntos += if (importe == null) 0.0 else {
        val tipo224 = if (fila.compraVenta
                .startsWith("VENTA")) -1.0 else 1.0
        val r224 = com.dujani.fenxi.nucleo.Motor224
            .lote(13, doubleArrayOf(1.0, importe,
                (fila.diasAtraso ?: 45).toDouble(),
                tipo224))
        val magnitud224 = r224.firstOrNull()
            ?.let { abs(it) }
        if (magnitud224 != null) magnitud224 * 30.0
        else when {
            importe >= 500_000 -> 30.0
            importe >= 100_000 -> 24.0
            importe >= 50_000 -> 18.0
            importe >= 15_000 -> 12.0
            else -> 6.0
        }
    }
    puntos += when {
        fila.diasAtraso == null -> 0.0
        fila.diasAtraso <= 7 -> 14.0
        fila.diasAtraso <= 20 -> 10.0
        fila.diasAtraso <= 35 -> 6.0
        else -> 3.0
    }
    if (seguido) puntos += 16.0
    if (fila.opciones.isNotBlank() ||
        fila.tipoActivo == "OP") puntos += 6.0
    if (variacion24h != null)
        puntos += minOf(abs(variacion24h), 10.0)
    return (puntos.coerceIn(5.0, 100.0) / 10.0)
}

/** Limpia el nombre del activo de una fila PTR: fuera
 *  fechas, importes, tipos y restos de filas vecinas. */
fun limpiarActivo156(activo: String): String {
    var limpio = activo
        .replace(Regex("\\d{2}/\\d{2}/\\d{4}"), " ")
        .replace(Regex("\\$[\\d,]+(\\s*-\\s*\\$[\\d,]+)?"), " ")
        .replace(Regex("(?i)\\(partial\\)"), " ")
        .replace(Regex("\\b(P|S|E)\\b(?=\\s|$)"), " ")
        .replace(Regex("\\s+"), " ").trim()
    // Ticker y tipo una sola vez al final.
    val ticker = Regex("\\(([A-Z][A-Z0-9.]{0,9})\\)")
        .find(limpio)?.value
    val tipo = Regex("\\[([A-Z]{2})\\]")
        .find(limpio)?.value
    limpio = limpio
        .replace(Regex("\\([A-Z][A-Z0-9.]{0,9}\\)"), " ")
        .replace(Regex("\\[[A-Z]{2}\\]"), " ")
        .replace(Regex("\\s+"), " ").trim()
        .trim('-', ' ')
    return listOf(limpio, ticker ?: "", tipo ?: "")
        .filter { it.isNotBlank() }
        .joinToString(" ").ifBlank { "SIN DATO" }
}
