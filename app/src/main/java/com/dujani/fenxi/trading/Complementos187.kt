// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.*
import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Fase 187: cada habilidad de la fase 183 complementa su
 * seccion o funcion que ya existe, no todo junto en Auto
 * Trading. Sin inventar botones, opciones extras ni
 * secciones nuevas; diseno industrial de placas, relieve
 * y colores; sin quitar informacion del panel anterior.
 * Backtest e ICT no solamente BTC: todo el mercado sin
 * excepcion, cada activo con su serie o velas reales
 * cargadas o al abrirlo/buscarlo, por lotes y bajo
 * demanda, sin inventar. Licencias MIT y Apache 2.0
 * citadas en Acerca de; sin senales ni ordenes reales y
 * sin votar en el consenso.
 */
object Complementos187 {

    fun backtestTodoMercado187(
        quotes: Map<String, Quote>): String {
        val conSerie = quotes.values.filter {
            it.serie.count { p -> p > 0 } >= 40 }
        if (conSerie.isEmpty()) return "SIN DATO: todavia " +
            "ningun activo cargado tiene serie real de 40 " +
            "puntos o mas; al abrir o buscar cualquier " +
            "activo de todo el mercado, sin excepcion, se " +
            "calcula con su serie real, no solamente BTC."
        val lineas = VelasActivoAbierto.sinDuplicados192(conSerie) {
            it.assetId }.map { q ->
            val b = Habilidades183.backtest183(q.serie)
            Triple(VelasActivoAbierto.nombreReal192(q.assetId),
                b.fueraMuestraPct ?: -9999.0,
                "dentro 70% " +
                Habilidades183.fmt183(
                    b.dentroMuestraPct ?: 0.0) +
                "%, fuera 30% " +
                Habilidades183.fmt183(
                    b.fueraMuestraPct ?: 0.0) + "%")
        }.sortedByDescending { it.second }
        return "Todo el mercado sin excepcion, no " +
            "solamente BTC: hipotesis media de 10, costo " +
            "0,10% por entrada y salida, 70% dentro y 30% " +
            "fuera de muestra, por lotes con las series " +
            "reales cargadas y bajo demanda al abrir o " +
            "buscar cualquier activo. Activos calculados " +
            "ahora: ${lineas.size}. " +
            lineas.joinToString("; ") {
                "${it.first}: ${it.third}" } +
            ". Si fuera de muestra no acompana, la " +
            "hipotesis no se da por buena en ese activo."
    }

    fun ictTodoMercado187(quotes: Map<String, Quote>,
                          def: AssetDef): String =
        // Fase 192: ICT recibe las velas reales del
        // activo abierto que ya cargo la grafica.
        VelasActivoAbierto.ict192(quotes, def,
            VelasGrafica192.de(def.id))
}

@Composable
fun PlacaComplemento187(titulo: String, cuerpo: String,
                        proximamente: String? = null) {
    var abierto by remember { mutableStateOf(false) }
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(titulo, color = Crema42, fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold)
        Text(cuerpo, color = Suave43, fontSize = 12.sp)
        if (proximamente != null) {
            Chip43("PRÓXIMAMENTE", color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                abierto = !abierto }
            if (abierto) Text(proximamente, color = Rojo43,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
    } }
}

@Composable
fun Regimen187(state: UiState) {
    val r = remember(state.quotes) {
        Habilidades183.regimen183(state.quotes) }
    PlacaComplemento187(
        "RÉGIMEN DE MERCADO Y EXPOSICIÓN",
        "Amplitud 24 h: " + (r.amplitudPct?.let {
            Habilidades183.fmt183(it) + "% en verde" }
            ?: "SIN DATO") +
        "; tendencia sobre media: " + (r.tendenciaPct?.let {
            Habilidades183.fmt183(it) + "%" } ?: "SIN DATO") +
        "; techo de exposición ${r.techoExposicionPct}%. " +
        r.lectura + " Complementa miedo/codicia y " +
        "consenso sin duplicar ni votar; si el techo es " +
        "bajo bloquea Oportunidad y disciplina, si es " +
        "alto las permite.")
}

@Composable
fun Cartera187(state: UiState) {
    val ctx = LocalContext.current
    val precios = remember(state.quotes) {
        ACTIVOS.mapNotNull { d -> state.quotes[d.id]?.let {
            d.simbolo to it.precio } }.toMap() }
    val c = remember(state.quotes) {
        Habilidades183.cartera183(
            Portafolio54.leer(ctx), precios) }
    var div188 by remember { mutableStateOf(
        Fuentes188.Resultado188(
            " Dividendos y ETF: CARGANDO fuentes " +
            "sin clave y con clave gratuita…",
            null)) }
    LaunchedEffect(Unit) {
        div188 = withContext(Dispatchers.IO) {
            Fuentes188.dividendos188(ctx,
                Portafolio54.leer(ctx)
                    .map { it.simbolo }) } }
    PlacaComplemento187(
        "CARTERA, DIVIDENDOS Y ETF",
        "Valor Portafolio con precio real: " +
        Habilidades183.fmt183(c.total) +
        (c.mayorSimbolo?.let { "; mayor peso $it " +
            Habilidades183.fmt183(c.mayorPesoPct ?: 0.0) +
            "%" } ?: "") + ". Rebalanceo: " +
        c.rebalanceo + div188.texto,
        div188.proximamente)
}

@Composable
fun Swing187(state: UiState) {
    val r = remember(state.quotes) {
        Habilidades183.regimen183(state.quotes) }
    PlacaComplemento187(
        "OPORTUNIDADES SWING Y BUSCADORES",
        Habilidades183.swing183(state.quotes,
            r.techoExposicionPct).joinToString("\n") +
        "\nComplementa Oportunidad; solo con techo de " +
        "exposición de 50% o más.")
}

@Composable
fun Disciplina187(state: UiState, e: EstadoTrading52) {
    val r = remember(state.quotes) {
        Habilidades183.regimen183(state.quotes) }
    PlacaComplemento187(
        "PLAN DE OPERACIÓN Y DISCIPLINA",
        Habilidades183.disciplina183(e,
            r.techoExposicionPct).joinToString("\n"))
}

@Composable
fun Memoria187() {
    val ctx = LocalContext.current
    val e = remember { AlmacenTrading.cargar(ctx) }
    PlacaComplemento187(
        "MEMORIA DE OPERACIONES Y APRENDIZAJE",
        Habilidades183.memoria183(e) +
        " Complementa aprendizaje y memoria que ya " +
        "existen, alimentando el aprendizaje.")
}

// Fase 192: INVESTIGACION Y BACKTEST AUDITADO oculto
// completo de Detalle de Activo por orden de Dujani,
// porque solamente es informacion. La logica queda
// dentro sin mostrarse; ANACRONIA, Maquina del
// Tiempo, consenso y senales no se tocan.

@Composable
fun Ict187(state: UiState, def: AssetDef) {
    // Fase 192: leer el puente de velas de la grafica
    // para recalcular en cuanto lleguen las velas
    // reales del activo abierto, todo el mercado sin
    // excepcion al abrir o buscar cualquier activo.
    val grafica = VelasGrafica192.estado[def.id]
    PlacaComplemento187(
        "ICT DINERO INTELIGENTE · TODO EL MERCADO",
        VelasActivoAbierto.ict192(state.quotes, def, grafica))
}

@Composable
fun Patrones187(state: UiState, def: AssetDef) {
    val grafica = VelasGrafica192.estado[def.id]
    PlacaComplemento187(
        "PATRONES DE GRÁFICA · " +
            VelasActivoAbierto.nombreReal192(def.id),
        VelasActivoAbierto.patrones192(state.quotes, def, grafica))
}

@Composable
fun DayTrading187(state: UiState) {
    // Fase 192: cada activo en su renglon o placa
    // industrial, nombre real sin clave interna,
    // variacion 1 h verde o roja y volumen real; sin
    // duplicados y sin ordenes reales.
    val filas = VelasActivoAbierto.filasDayTrading192(state.quotes)
    Placa43(Modifier.fillMaxWidth()) { Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("DAY TRADING · TEMPORALIDADES",
            color = Crema42, fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold)
        if (filas.isEmpty()) Text(
            VelasActivoAbierto.textoDayTrading192(state.quotes),
            color = Suave43, fontSize = 12.sp)
        filas.forEach { fila ->
            Placa43(Modifier.fillMaxWidth()) { Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween) {
                Text(fila.nombre, color = Crema42,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("1 H " +
                    Habilidades183.fmt183(
                        fila.variacion1h) + "%",
                    color = if (fila.variacion1h >= 0)
                        Verde43 else Rojo43,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(fila.volumenRatio?.let {
                    "VOLUMEN x" +
                    Habilidades183.fmt183(it) }
                    ?: "VOLUMEN SIN DATO",
                    color = Suave43, fontSize = 12.sp)
            } }
        }
        if (filas.isNotEmpty()) Text(
            "Rupturas y scalping solo con " +
            "temporalidades reales de la grafica y " +
            "puerta de disciplina pasada; sin " +
            "ordenes reales: solo mira y avisa, no " +
            "compra ni vende y el dinero real sigue " +
            "bloqueado.",
            color = Suave43, fontSize = 12.sp)
    } }
}

@Composable
fun Fundamental187(state: UiState) {
    val ctx = LocalContext.current
    var gan188 by remember { mutableStateOf(
        Fuentes188.Resultado188(
            " Ganancias por empresa: CARGANDO " +
            "fuentes sin clave y con clave " +
            "gratuita…", null)) }
    LaunchedEffect(Unit) {
        gan188 = withContext(Dispatchers.IO) {
            Fuentes188.ganancias188(ctx,
                Portafolio54.leer(ctx)
                    .map { it.simbolo }) } }
    // Fase 196: calendario oficial sin clave con
    // fecha y hora o motivo exacto, sentimiento
    // conservado y ganancias en un solo texto
    // (el de la fase 188), sin el duplicado
    // PROXIMAMENTE + CARGANDO de la captura.
    PlacaComplemento187(
        "FUNDAMENTAL Y CALENDARIO",
        CalendarioFundamental.textoFundamental196(
            state.eventosMacro, state.news,
            System.currentTimeMillis(),
            state.cargandoCalendario,
            state.estados) + gan188.texto,
        gan188.proximamente)
}

@Composable
fun Cripto187(state: UiState) {
    val ctx = LocalContext.current
    var cad188 by remember { mutableStateOf(
        Fuentes188.Resultado188(
            " En cadena: CARGANDO fuentes sin " +
            "clave y con clave gratuita…", null)) }
    LaunchedEffect(Unit) {
        cad188 = withContext(Dispatchers.IO) {
            Fuentes188.cadena188(ctx) } }
    PlacaComplemento187(
        "CRIPTO ESPECÍFICO",
        Habilidades183.cripto183(
            state.quotes["btc"]?.precio) + cad188.texto,
        cad188.proximamente)
}
