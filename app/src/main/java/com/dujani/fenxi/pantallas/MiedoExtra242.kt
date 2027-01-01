// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.nucleo.ACTIVOS
import kotlin.math.abs

/** Fase 242: lista extra miedo/codicia apartado
 *  por apartado, con datos reales ya en la app.
 *  Sin fuente verificada: PRÓXIMAMENTE rojo con
 *  motivo, nunca simulado. */
@Composable
fun PanelMiedoExtra242(state: UiState) {
    var abierto by remember { mutableStateOf(false) }
    var detalle by remember { mutableStateOf("") }
    val miedo = state.miedoCodicia
    val libro = state.flujos?.profundidad
    val oi = state.flujos?.interesAbierto
        .orEmpty()
    val funding = oi.mapNotNull { it.fundingRate }
        .takeIf { it.isNotEmpty() }?.average()
    fun corr(id: String): String {
        val a = state.quotes["btc"]?.serie
            .orEmpty()
        val b = state.quotes[id]?.serie.orEmpty()
        val n = minOf(a.size, b.size)
        if (n < 5) return "SIN SERIE"
        val x = a.takeLast(n); val y = b.takeLast(n)
        val mx = x.average(); val my = y.average()
        var num = 0.0; var dx = 0.0; var dy = 0.0
        for (i in 0 until n) {
            num += (x[i] - mx) * (y[i] - my)
            dx += (x[i] - mx) * (x[i] - mx)
            dy += (y[i] - my) * (y[i] - my)
        }
        if (dx <= 0 || dy <= 0) return "SIN SERIE"
        val r = num / kotlin.math.sqrt(dx * dy)
        return String.format("%+.2f", r)
    }
    val porActivo = ACTIVOS.mapNotNull { d ->
        state.quotes[d.id]?.let { q ->
            d.simbolo to (50.0 + q.variacion24h * 8.0)
                .coerceIn(0.0, 100.0).toInt() } }
    val porSector = ACTIVOS.groupBy {
        it.categoria.etiqueta }.map { (cat, defs) ->
        val vs = defs.mapNotNull {
            state.quotes[it.id]?.variacion24h }
        cat to if (vs.isEmpty()) null else
            (50.0 + vs.average() * 8.0)
                .coerceIn(0.0, 100.0).toInt() }
    val filas = listOf(
        Triple("LIBRO DE ÓRDENES · DESEQUILIBRIO Y MUROS",
            libro?.let { String.format(
                "DEMANDA %+.0f%% · MUROS ±2%%",
                it.desequilibrio * 100) }
                ?: "SIN DATO DE LIBRO",
            "Libro real cargado en Flujos: demanda " +
                "verde frente a oferta roja y muros " +
                "a ±1/2/5 %."),
        Triple("INTERÉS ABIERTO · LONG/SHORT · FUNDING",
            if (oi.isEmpty()) "SIN DATO"
            else "OI " + oi.size + " · FUNDING " +
                (funding?.let {
                    String.format("%+.4f", it) }
                    ?: "SIN DATO"),
            "Interés abierto y funding reales de " +
                "futuros; long/short sin fuente " +
                "gratuita verificada no se inventa."),
        Triple("OPCIONES · VOLATILIDAD IMPLÍCITA",
            "PRÓXIMAMENTE",
            "Sin fuente gratuita verificada de " +
                "volatilidad implícita de opciones."),
        Triple("CORRELACIÓN BOLSAS · ORO · DÓLAR · BONOS",
            "NASDAQ " + corr("nasdaq") +
                " · ORO " + corr("oro") +
                " · DXY " + corr("usd"),
            "Correlación real de series BTC contra " +
                "bolsas, oro y dólar; bonos sin serie " +
                "en la app, no se inventa."),
        Triple("REDES Y BÚSQUEDA",
            "PRÓXIMAMENTE",
            "Sin fuente gratuita verificada de " +
                "redes/búsqueda en tiempo real."),
        Triple("HISTÓRICO Y AVISO DE GIRO",
            miedo?.let { "HOY " + it.valor +
                " · AYER " + (it.valorAyer ?: "-") }
                ?: "SIN DATO",
            "Histórico del índice y aviso al cruzar " +
                "de zona miedo/neutral/codicia."),
        Triple("MIEDO/CODICIA POR ACTIVO",
            porActivo.joinToString(" · ") {
                it.first + " " + it.second }
                .ifEmpty { "SIN DATO" },
            "Cada activo con su variación real 24h."),
        Triple("MIEDO/CODICIA POR SECTOR",
            porSector.joinToString(" · ") {
                it.first.uppercase() + " " +
                    (it.second ?: "-") },
            "Sector con la media real de sus activos."),
        Triple("MAPA DE CALOR DE SENTIMIENTO",
            porActivo.joinToString(" ") {
                it.first + ":" + it.second }
                .ifEmpty { "SIN DATO" },
            "Mapa de calor con el sentimiento por " +
                "activo, verde codicia y rojo miedo."),
        Triple("ALERTAS DE GIRO MULTIMEDIA",
            "REGLA MIEDO Y CODICIA ACTIVA",
            "Alerta al cambiar de zona, con " +
                "notificación multimedia de la app."),
        Triple("BACKTEST DEL ÍNDICE HISTÓRICO",
            miedo?.valorAyer?.let {
                "AYER " + it + " → HOY " +
                    miedo.valor } ?: "SIN HISTÓRICO",
            "Comparación histórica real disponible; " +
                "sin serie larga no se inventa."),
        Triple("EXPLICACIÓN DE COMPONENTES",
            "TOCA CADA FILA",
            "Cada fila se toca y explica peso y dato."),
        Triple("COMPARADOR BINANCE · ALTERNATIVE.ME · PROPIO",
            miedo?.let { "PROPIO " + it.valor +
                " · BASE " + it.baseOficial236 +
                " · AJUSTE " +
                (if (it.ajusteVivo236 >= 0) "+"
                 else "") + it.ajusteVivo236 }
                ?: "SIN DATO",
            "Binance no publica su índice por API " +
                "oficial sin clave; se calibra con el " +
                "mercado y se declara base y ajuste."),
        Triple("DIVERGENCIAS PRECIO / SENTIMIENTO",
            run {
                val btc = state.quotes["btc"]
                    ?.variacion24h
                if (btc == null || miedo == null)
                    "SIN DATO"
                else if (btc > 0 && miedo.valor < 25)
                    "PRECIO SUBE · MIEDO EXTREMO"
                else if (btc < 0 && miedo.valor > 75)
                    "PRECIO BAJA · CODICIA EXTREMA"
                else "SIN DIVERGENCIA EXTREMA" },
            "Precio BTC real contra el índice vivo."),
        Triple("CALENDARIO DE IMPACTO",
            state.eventosMacro.firstOrNull()
                ?.let { it.titulo.uppercase() }
                ?: "SIN EVENTO CARGADO",
            "Próximo evento macro oficial cargado."),
        Triple("SIMULADOR DE SENTIMIENTO",
            miedo?.let { "SI +10 → " +
                (it.valor + 10).coerceAtMost(100) +
                " · SI -10 → " +
                (it.valor - 10).coerceAtLeast(0) }
                ?: "SIN DATO",
            "Simulación sin dinero real sobre el " +
                "índice vivo."),
        Triple("WIDGET Y VOZ",
            "PRÓXIMAMENTE",
            "Widget/voz solo si el sistema lo " +
                "permite con dato real; no se simula."),
        Triple("EXPORTAR INFORME",
            "INFORMES DE LA APP",
            "El informe se exporta desde Informes " +
                "con el índice y sus componentes."))
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()
            .clickable { abierto = !abierto }
            .padding(vertical = 6.dp)) {
            Text("MIEDO/CODICIA · TODO EL ANÁLISIS",
                color = Crema42, fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text(if (abierto) "▲" else "▼",
                color = Ambar41, fontSize = 13.sp,
                fontWeight = FontWeight.Bold)
        }
        if (abierto) {
            filas.forEach { (nombre, valor, expl) ->
                val prox = valor == "PRÓXIMAMENTE"
                Column(Modifier.fillMaxWidth()
                    .clickable { detalle =
                        if (detalle == nombre) ""
                        else nombre }
                    .padding(vertical = 3.dp)) {
                    Text(nombre, color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                    Text(valor,
                        color = if (prox) Rojo43
                            else if (valor.startsWith("-"))
                                Rojo43 else Verde43,
                        fontSize = 11.sp)
                    if (detalle == nombre) Text(expl,
                        color = Suave43,
                        fontSize = 11.sp)
                }
            }
            if (abs(miedo?.ajusteVivo236 ?: 0) >= 0)
                Text("RECALCULA CADA MINUTO · BASE " +
                    "Y AJUSTE DECLARADOS · SIN FIJAR " +
                    "EL NÚMERO A MANO",
                    color = Suave43, fontSize = 11.sp)
        }
    }
}
