// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.UiState
import com.dujani.fenxi.analisis.CasoEvaluado
import com.dujani.fenxi.analisis.Evaluacion253Core
import com.dujani.fenxi.analisis.ResultadoCaso
import com.dujani.fenxi.analisis.resumirCasos
import com.dujani.fenxi.datos.Red
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.diseno.casos43
import com.dujani.fenxi.diseno.def43
import com.dujani.fenxi.diseno.forma42Chica
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Fase 253: casos con precio posterior real
 *  resuelto tambien desde historico cuando el
 *  caso ya vencio y no hay cotizacion actual en
 *  memoria. Sin historico verificable queda
 *  SIN_RESULTADO con motivo exacto, sin inventar. */
@Composable
fun casosResueltos253(state: UiState): List<CasoEvaluado> {
    val base = casos43(state)
    var resueltos by remember(base.size) {
        mutableStateOf<Map<String, CasoEvaluado>>(
            emptyMap()) }
    LaunchedEffect(base.size) {
        val ahora = System.currentTimeMillis()
        val pendientes = base.filter {
            it.resultado == ResultadoCaso.SIN_RESULTADO &&
                ahora - it.creadoEn >= 86_400_000L &&
                it.origen != "ALERTA" }
            .distinctBy { it.assetId }.take(12)
        if (pendientes.isEmpty()) return@LaunchedEffect
        val nuevos = HashMap<String, CasoEvaluado>()
        for (caso in pendientes) {
            val def = def43(state, caso.assetId)
            val velas = withContext(Dispatchers.IO) {
                runCatching {
                    Red.velasTemporalidad(def, "1D",
                        limite = 120)
                }.getOrDefault(emptyList()) }
            val objetivo = caso.creadoEn + 86_400_000L
            val vela = velas
                .filter { it.tiempoEn >= objetivo }
                .minByOrNull { it.tiempoEn }
                ?: velas.maxByOrNull { it.tiempoEn }
            if (vela != null && vela.cierre > 0) {
                val variacion = Evaluacion253Core
                    .variacion253(caso.precioInicial,
                        vela.cierre)
                if (variacion != null) {
                    val clave = caso.origen + "|" +
                        caso.assetId + "|" + caso.creadoEn
                    nuevos[clave] = caso.copy(
                        precioPosterior = vela.cierre,
                        variacionPct = variacion,
                        resultado = Evaluacion253Core
                            .resultado253(caso.sesgo,
                                variacion),
                        evaluadoEn = vela.tiempoEn,
                        fuente = "historico real 1D")
                }
            }
        }
        if (nuevos.isNotEmpty()) resueltos = nuevos
    }
    if (resueltos.isEmpty()) return base
    return Evaluacion253Core.ordenarCasos253(
        base.map { c ->
            resueltos[c.origen + "|" + c.assetId +
                "|" + c.creadoEn] ?: c })
}

/** Grafica de precision real fase 253: chips de
 *  temporalidad e indicador tocables que cambian
 *  ventana y vista, curva con ejes y puntos o
 *  mapa de calor por mercado/tipo, y declaracion
 *  honesta cuando no hay casos cerrados en la
 *  vista elegida. Nunca hueco negro sin texto. */
@Composable
fun GraficaPrecision253(
    titulo: String, casos: List<CasoEvaluado>
) {
    var temporalidad by remember {
        mutableStateOf("4H") }
    var indicador by remember {
        mutableStateOf("MAPA DE CALOR") }
    val ahora = System.currentTimeMillis()
    val vista = Evaluacion253Core.casosVista253(
        casos, temporalidad, indicador, ahora)
    val resumen = resumirCasos(vista)
    val serie = Evaluacion253Core
        .seriePrecision253(vista)
    PlacaAncha43 { Column {
        Etiqueta43(titulo)
        Row(Modifier.horizontalScroll(
            rememberScrollState()),
            horizontalArrangement =
                Arrangement.spacedBy(6.dp)) {
            Evaluacion253Core.temporalidades253
                .forEach { t ->
                    Chip43(t,
                        elegido = t == temporalidad) {
                        temporalidad = t } }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.horizontalScroll(
            rememberScrollState()),
            horizontalArrangement =
                Arrangement.spacedBy(6.dp)) {
            Evaluacion253Core.indicadores253
                .forEach { ind ->
                    Chip43(ind,
                        elegido = ind == indicador,
                        color = if (ind ==
                            "MAPA DE CALOR") Rojo43
                            else Ambar41) {
                        indicador = ind } }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "$temporalidad · $indicador · " +
                "${resumen.aciertos} aciertos de " +
                "${resumen.cerrados} cerrados · " +
                "${resumen.sinResultado} sin resultado" +
                (resumen.precisionPct?.let {
                    " · precision " +
                        "${"%.0f".format(it)}%" }
                    ?: " · sin denominador todavia"),
            color = Crema42, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        if (indicador == "MAPA DE CALOR") {
            val celdas = Evaluacion253Core
                .mapaCalor253(vista)
            if (celdas.isEmpty()) Text(
                "SIN CASOS EN ESTA VENTANA: EL MAPA " +
                    "DE CALOR SE LLENA CON CASOS " +
                    "REALES CERRADOS, SIN INVENTAR.",
                color = Suave43, fontSize = 13.sp)
            else celdas.chunked(4).forEach { fila ->
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(6.dp)) {
                    fila.forEach { celda ->
                        val p = celda.resumen
                            .precisionPct
                        Column(
                            Modifier.weight(1f)
                                .clip(forma42Chica)
                                .background(when {
                                    p == null ->
                                        Color(0xFF241C15)
                                    p >= 60 ->
                                        Color(0xFF14532D)
                                    p >= 40 ->
                                        Color(0xFF5E3A10)
                                    else ->
                                        Color(0xFF5E1408) })
                                .border(.7.dp, Ambar41,
                                    forma42Chica)
                                .padding(6.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally) {
                            Text(celda.etiqueta,
                                color = Crema42,
                                fontSize = 11.sp,
                                fontWeight =
                                    FontWeight.ExtraBold,
                                maxLines = 1)
                            Text(p?.let {
                                "${"%.0f".format(it)}%" }
                                ?: "sin cerrar",
                                color = Ambar41,
                                fontSize = 12.sp,
                                fontWeight =
                                    FontWeight.Bold)
                            Text("${celda.resumen.aciertos}" +
                                "/${celda.resumen.cerrados}",
                                color = Suave43,
                                fontSize = 10.sp)
                        }
                    }
                    repeat(4 - fila.size) {
                        Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(6.dp))
            }
        } else if (serie.isEmpty()) {
            Text(
                "SIN CASOS CERRADOS DE $indicador EN " +
                    "LA VENTANA $temporalidad: " +
                    "${vista.size} caso(s) en la vista, " +
                    "${resumen.sinResultado} sin " +
                    "resultado. La curva aparece al " +
                    "cerrar casos reales de este " +
                    "indicador, sin grafica falsa.",
                color = Suave43, fontSize = 13.sp)
        } else {
            Canvas(Modifier.fillMaxWidth()
                .height(180.dp)) {
                val w = size.width; val h = size.height
                // Ejes 0, 50 y 100 %.
                listOf(0f, .5f, 1f).forEach { f ->
                    val y = h - f * h
                    drawLine(
                        if (f == .5f) Ambar41
                        else Suave43,
                        Offset(0f, y), Offset(w, y),
                        strokeWidth = 1.5f)
                }
                val puntos = serie.mapIndexed { i, p ->
                    Offset(
                        if (serie.size == 1) w / 2
                        else i * w / (serie.size - 1),
                        h - (p.precisionPct / 100.0)
                            .toFloat() * h) }
                for (i in 1 until puntos.size)
                    drawLine(Verde43, puntos[i - 1],
                        puntos[i], strokeWidth = 3f)
                puntos.forEach {
                    drawCircle(Ambar41, 5f, it) }
            }
            Row(Modifier.fillMaxWidth()) {
                Text("0%", color = Suave43,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f))
                Text("precision acumulada real · " +
                    "${serie.size} punto(s)",
                    color = Suave43, fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(2f))
                Text("100%", color = Suave43,
                    fontSize = 10.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f))
            }
        }
    } }
}
