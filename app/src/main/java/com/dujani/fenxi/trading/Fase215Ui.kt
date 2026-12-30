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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** Fase 215: Auto Trading y simulacion claros.
 *  Mismo diseno industrial de placas, relieve y
 *  colores; sin quitar ninguna funcion. */

/** Punto 8: estado siempre visible, tres placas. */
@Composable
fun BarraEstado215(e: EstadoTrading52) {
    val activas = e.estrategias.count {
        it.activa && !it.pausada }
    Placa43(Modifier.fillMaxWidth(),
        acento = if (e.killSwitch) Rojo43 else Verde43) {
        Column(Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("MODO: PAPEL SIN DINERO REAL",
                color = Verde43, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold)
            Text(Fase215Core.textoEstrategias215(activas),
                color = if (activas > 0) Verde43
                    else Ambar41,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            Text(Fase215Core.textoDetener215(e.killSwitch),
                color = if (e.killSwitch) Rojo43
                    else Suave43,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

/** Punto 4: tres pasos numerados y en orden. */
@Composable
fun Pasos215(pasoActual: Int, alTocarPaso: (Int) -> Unit) {
    Etiqueta43("SIGUE ESTOS TRES PASOS", Ambar41, 13)
    Fase215Core.pasos215.forEachIndexed { i, paso ->
        val numero = i + 1
        val hecho = numero < pasoActual
        Chip43((if (hecho) "✓ " else "") + paso,
            elegido = numero == pasoActual,
            color = if (hecho) Verde43 else Ambar41,
            modifier = Modifier.fillMaxWidth()) {
            alTocarPaso(numero) }
    }
}

/** Fase 216 (correccion de Dujani 2026-12-29):
 *  seis apartados con el mismo boton Chip43 que
 *  USAR STOP/OBJETIVO IA, SEMI: PREPARAR ORDEN y
 *  AUTO PAPER: EVALUAR (Botones52): misma placa
 *  oscura, contorno, esquinas cortadas, tornillos,
 *  relieve y letra ambar centrada. Ancho uniforme
 *  y menor (margen lateral parejo, dos columnas
 *  iguales), alto uniforme, sin descripciones:
 *  solo el titulo principal centrado. El elegido
 *  se marca con el estado elegido del propio chip,
 *  sin quitar ninguna funcion de los apartados. */
@Composable
fun MenuApartados215(seleccionado: Int,
                     alElegir: (Int) -> Unit) {
    EtiquetaCentrada223("APARTADOS DE AUTO TRADING")
    Column(Modifier.padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Motor70.apartadosAutoTrading.indices
            .chunked(2).forEach { fila ->
            Row(horizontalArrangement =
                Arrangement.spacedBy(8.dp)) {
                fila.forEach { idx ->
                    Chip43(Motor70
                        .apartadosAutoTrading[idx],
                        elegido = seleccionado == idx,
                        color = Ambar41,
                        modifier = Modifier.weight(1f)) {
                        alElegir(idx) }
                }
                repeat(2 - fila.size) {
                    Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Punto 16: ayuda ¿QUE ES ESTO? sin salir del
 *  apartado y sin perder lo ya elegido. */
@Composable
fun Ayuda215(apartado: Int) {
    var ver by remember { mutableStateOf(false) }
    var verGlosario by remember { mutableStateOf(false) }
    Row(horizontalArrangement =
        Arrangement.spacedBy(7.dp)) {
        Chip43("¿QUÉ ES ESTO?",
            modifier = Modifier.weight(1f)) {
            ver = !ver }
        Chip43(if (verGlosario)
            "PALABRAS EXPLICADAS · CERRAR"
            else "PALABRAS EXPLICADAS · ABRIR",
            modifier = Modifier.weight(1f)) {
            verGlosario = !verGlosario }
    }
    if (ver) Placa43(Modifier.fillMaxWidth()) {
        Text(Fase215Core.ayuda215(apartado),
            color = Crema42, fontSize = 12.sp)
    }
    if (verGlosario) Placa43(Modifier.fillMaxWidth()) {
        Column {
            Fase215Core.glosario215.forEach {
                    (termino, explicacion) ->
                Text("$termino = $explicacion",
                    color = Suave43, fontSize = 11.sp)
            }
        }
    }
}

/**
 * Puntos 9 a 14: simulacion separada en tres
 * modos, guiada una pregunta por pantalla,
 * valores de la senal marcados y restaurables,
 * resultado en palabras claras, fuente declarada
 * y simulaciones guardadas para comparar.
 */
@Composable
fun Simulacion215(
    e: EstadoTrading52,
    simbolo: String,
    precioActual: Double?,
    senal: Senal52?,
    serie: List<Double>,
    alCambiarActivo: () -> Unit,
    alOperarEnPapel: (Lado52) -> Unit,
    alConfirmar: (String, () -> Unit) -> Unit,
    alMensaje: (String) -> Unit
) {
    val ctx = LocalContext.current
    var modo by remember {
        mutableStateOf(
            Fase215Core.ModoSim215.UNA_OPERACION) }
    var paso by remember { mutableIntStateOf(1) }
    var lado by remember {
        mutableStateOf(
            if (senal?.direccion == "SHORT")
                Lado52.SHORT else Lado52.LONG) }
    var montoTexto by remember { mutableStateOf("100") }
    var maxPerdidaTexto by remember {
        mutableStateOf("") }
    // Punto 11: valores llenos desde la senal.
    var entradaTexto by remember(simbolo) {
        mutableStateOf(
            (senal?.entrada ?: precioActual)
                ?.toString() ?: "") }
    var objetivoTexto by remember(simbolo) {
        mutableStateOf(senal?.takeProfit?.toString()
            ?: "") }
    var corteTexto by remember(simbolo) {
        mutableStateOf(senal?.stopLoss?.toString()
            ?: "") }
    var verDetalle by remember { mutableStateOf(false) }
    var backtest by remember {
        mutableStateOf<Backtest52?>(null) }
    val prefs = remember {
        ctx.getSharedPreferences(
            "fenxi215_simulaciones", 0) }
    var guardadas by remember {
        mutableStateOf(
            (prefs.getStringSet("lista", emptySet())
                ?: emptySet())
                .mapNotNull {
                    Fase215Core.deserializar215(it) }
                .sortedByDescending { it.fecha }) }
    fun guardarLista(
        lista: List<Fase215Core.SimulacionGuardada215>) {
        guardadas = lista
        prefs.edit().putStringSet("lista",
            lista.map {
                Fase215Core.serializar215(it)
            }.toSet()).apply()
    }
    fun marca215(actual: String,
                 deSenal: Double?): String = when {
        deSenal == null -> "SIN VALOR DE LA SEÑAL"
        actual.toDoubleOrNull() == deSenal ->
            "VALOR DE LA SEÑAL"
        else -> "CAMBIADO POR TI"
    }

    Etiqueta43("SIMULACIÓN · ELIGE QUÉ QUIERES PROBAR",
        Ambar41, 13)
    Fase215Core.ModoSim215.entries.forEach { m ->
        Placa43(Modifier.fillMaxWidth(),
            acento = if (modo == m) Verde43 else Cobre41,
            alTocar = { modo = m; paso = 1 }) {
            Column {
                Text(m.titulo,
                    color = if (modo == m) Verde43
                        else Crema42,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(m.explicacion, color = Suave43,
                    fontSize = 11.sp)
            }
        }
    }
    Text("ESTÁS EN: " + modo.titulo,
        color = Ambar41, fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold)
    // Punto 13: fuente declarada siempre visible.
    Text("FUENTE: " + modo.fuente, color = Suave43,
        fontSize = 11.sp, fontWeight = FontWeight.Bold)

    if (modo == Fase215Core.ModoSim215.CON_EL_PASADO) {
        // Probar con el pasado: serie real cargada.
        if (serie.size < 30) {
            Text("PRÓXIMAMENTE · SIN SERIE HISTÓRICA " +
                "SUFICIENTE CARGADA DE $simbolo " +
                "(${serie.size} CIERRES)",
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
        } else {
            Chip43("PROBAR CON EL PASADO AHORA",
                modifier = Modifier.fillMaxWidth()) {
                backtest = Motor52.backtest(serie,
                    e.capitalVirtual,
                    e.riesgo.riesgoOperacionPct)
                alMensaje("Prueba con el pasado " +
                    "terminada: ${serie.size} cierres " +
                    "reales de $simbolo")
            }
            backtest?.let { b ->
                Placa43(Modifier.fillMaxWidth()) {
                    Column {
                        Text(if (b.beneficioNeto >= 0)
                            "CON EL PASADO HABRÍAS " +
                                "GANADO " +
                                dinero52(b.beneficioNeto)
                            else "CON EL PASADO HABRÍAS " +
                                "PERDIDO " +
                                dinero52(abs(
                                    b.beneficioNeto)),
                            color = if (b.beneficioNeto >= 0)
                                Verde43 else Rojo43,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("OPERACIONES " +
                            "${b.operaciones} · " +
                            "GANADORAS " +
                            "${"%.1f".format(b.winRate)} % " +
                            "(WIN RATE = PORCENTAJE DE " +
                            "OPERACIONES GANADORAS)",
                            color = Suave43,
                            fontSize = 12.sp)
                        Text("PEOR CAÍDA (DRAWDOWN) " +
                            "${"%.1f".format(
                                b.drawdownMax)} % · " +
                            b.nota.uppercase(),
                            color = Suave43,
                            fontSize = 11.sp)
                        Chip43("GUARDAR ESTA SIMULACIÓN",
                            modifier = Modifier
                                .fillMaxWidth()) {
                            val nueva = Fase215Core
                                .SimulacionGuardada215(
                                System.currentTimeMillis(),
                                System.currentTimeMillis(),
                                simbolo, modo.titulo,
                                lado.name,
                                precioActual ?: 0.0,
                                senal?.takeProfit ?: 0.0,
                                senal?.stopLoss ?: 0.0,
                                e.capitalVirtual, 1,
                                b.beneficioNeto
                                    .coerceAtLeast(0.0),
                                b.beneficioNeto
                                    .coerceAtMost(0.0),
                                modo.fuente)
                            guardarLista(
                                listOf(nueva) + guardadas)
                            alMensaje("Simulación " +
                                "guardada para comparar")
                        }
                    }
                }
            }
        }
    } else {
        // Punto 10: guiada, una pregunta por pantalla.
        Text("PASO $paso DE 5", color = Ambar41,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
        when (paso) {
            1 -> Placa43(Modifier.fillMaxWidth()) {
                Column {
                    Text("¿QUÉ ACTIVO?", color = Crema42,
                        fontWeight = FontWeight.ExtraBold)
                    // Fase 223: mismo boton tarjeta de
                    // activo que los demas apartados:
                    // icono, simbolo, nombre, precio en
                    // boton verde alcista o rojo bajista
                    // y toca para elegir mercado.
                    Placa43(Modifier.fillMaxWidth(),
                        alTocar = { alCambiarActivo() }) {
                        Row(verticalAlignment =
                            Alignment.CenterVertically) {
                            IconoActivo43(simbolo, 52)
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(simbolo + "/USDT",
                                    color = Crema42,
                                    fontSize = 24.sp,
                                    fontWeight =
                                        FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false)
                                Text(simbolo.uppercase(),
                                    color = Suave43,
                                    fontSize = 12.sp,
                                    maxLines = 1)
                                Text((precioActual?.let {
                                        dinero52(it) }
                                        ?: "SIN PRECIO") +
                                    " · TOCA PARA ELEGIR " +
                                    "MERCADO",
                                    color = Suave43,
                                    fontSize = 12.sp,
                                    maxLines = 1)
                            }
                            BotonPrecio221(
                                precioActual?.let {
                                    dinero52(it) }
                                    ?: "SIN PRECIO",
                                senal?.let {
                                    if (it.direccion ==
                                        "LONG") 1.0
                                    else if (it.direccion ==
                                        "SHORT") -1.0
                                    else null },
                                modifier = Modifier
                                    .widthIn(max = 148.dp),
                                sinDato221 =
                                    precioActual == null)
                        }
                    }
                }
            }
            2 -> Placa43(Modifier.fillMaxWidth()) {
                Column {
                    Text("¿COMPRAR A LARGO O VENDER " +
                        "EN CORTO?", color = Crema42,
                        fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement =
                        Arrangement.spacedBy(7.dp)) {
                        Chip43("COMPRAR A LARGO · " +
                            "GANO SI SUBE",
                            elegido = lado == Lado52.LONG,
                            color = Verde43,
                            modifier = Modifier.weight(1f)) {
                            lado = Lado52.LONG }
                        Chip43("VENDER EN CORTO · " +
                            "GANO SI BAJA",
                            elegido = lado == Lado52.SHORT,
                            color = Rojo43,
                            modifier = Modifier.weight(1f)) {
                            lado = Lado52.SHORT }
                    }
                    Text("LA SEÑAL DICE: " +
                        Fase215Core.decision215(
                            senal?.direccion),
                        color = Ambar41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
            3 -> Placa43(Modifier.fillMaxWidth()) {
                Column {
                    Text("¿CUÁNTO DINERO EN PAPEL " +
                        "QUIERES METER?",
                        color = Crema42,
                        fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement =
                        Arrangement.spacedBy(6.dp)) {
                        listOf("50", "100", "250",
                            "500", "1000").forEach { c ->
                            Chip43(c,
                                elegido = montoTexto == c,
                                modifier = Modifier
                                    .weight(1f)) {
                                montoTexto = c }
                        }
                    }
                    Campo52(montoTexto,
                        { montoTexto = it },
                        "OTRA CANTIDAD EN PAPEL")
                    Text("APALANCAMIENTO CON " +
                        "${Motor52.apalEfectivo(e)}X = " +
                        "MULTIPLICA GANANCIA Y " +
                        "PÉRDIDA POR " +
                        "${Motor52.apalEfectivo(e)} · " +
                        "SE CAMBIA EN ADMINISTRADOR " +
                        "DE RIESGO",
                        color = Suave43, fontSize = 11.sp)
                }
            }
            4 -> Placa43(Modifier.fillMaxWidth()) {
                Column {
                    Text("¿CUÁNTO ES LO MÁXIMO QUE " +
                        "ACEPTAS PERDER?",
                        color = Crema42,
                        fontWeight = FontWeight.ExtraBold)
                    Campo52(maxPerdidaTexto,
                        { maxPerdidaTexto = it },
                        "MÁXIMO QUE ACEPTO PERDER")
                    Text("EL ADMINISTRADOR DE RIESGO " +
                        "PERMITE " +
                        "${e.riesgo.riesgoOperacionPct} % " +
                        "DEL CAPITAL POR OPERACIÓN",
                        color = Suave43, fontSize = 11.sp)
                }
            }
            else -> {
                val entrada = entradaTexto.toDoubleOrNull()
                val objetivo = objetivoTexto.toDoubleOrNull()
                val corte = corteTexto.toDoubleOrNull()
                val monto = montoTexto.toDoubleOrNull()
                    ?: 0.0
                val apal = Motor52.apalEfectivo(e)
                val r = Fase215Core.calcularSim215(
                    lado, entrada, objetivo, corte,
                    monto, apal)
                Placa43(Modifier.fillMaxWidth()) {
                    Column {
                        Text("RESUMEN ANTES DE CONFIRMAR",
                            color = Crema42,
                            fontWeight = FontWeight.ExtraBold)
                        Text("VALORES DE LA SEÑAL · " +
                            "PUEDES CAMBIARLOS",
                            color = Ambar41,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold)
                        Campo52(entradaTexto,
                            { entradaTexto = it },
                            "ENTRADA · " + marca215(
                                entradaTexto,
                                senal?.entrada
                                    ?: precioActual))
                        Campo52(objetivoTexto,
                            { objetivoTexto = it },
                            "OBJETIVO · " + marca215(
                                objetivoTexto,
                                senal?.takeProfit))
                        Campo52(corteTexto,
                            { corteTexto = it },
                            "CORTE DE PÉRDIDA · " +
                                marca215(corteTexto,
                                    senal?.stopLoss))
                        Chip43("VOLVER A LOS VALORES " +
                            "DE LA SEÑAL",
                            modifier = Modifier
                                .fillMaxWidth()) {
                            entradaTexto =
                                (senal?.entrada
                                    ?: precioActual)
                                    ?.toString() ?: ""
                            objetivoTexto =
                                senal?.takeProfit
                                    ?.toString() ?: ""
                            corteTexto =
                                senal?.stopLoss
                                    ?.toString() ?: ""
                        }
                        if (r == null) {
                            Text(Fase215Core
                                .motivoSinResultado215(
                                    lado, entrada, objetivo,
                                    corte, monto),
                                color = Rojo43,
                                fontSize = 12.sp,
                                fontWeight =
                                    FontWeight.ExtraBold)
                        } else {
                            // Punto 12: palabras claras
                            // antes que numeros.
                            Text(r.frase, color = Crema42,
                                fontSize = 15.sp,
                                fontWeight =
                                    FontWeight.ExtraBold)
                            Text(Fase215Core
                                .limiteQueDecidio215(
                                    r.perdidaCorte,
                                    maxPerdidaTexto
                                        .toDoubleOrNull()
                                        ?: 0.0,
                                    e.capitalVirtual,
                                    e.riesgo
                                        .riesgoOperacionPct),
                                color = Ambar41,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold)
                            Chip43(if (verDetalle)
                                "DETALLE COMPLETO · CERRAR"
                                else
                                "DETALLE COMPLETO · ABRIR",
                                modifier = Modifier
                                    .fillMaxWidth()) {
                                verDetalle = !verDetalle }
                            if (verDetalle) {
                                Text("TAMAÑO EXACTO: " +
                                    "${"%.6f".format(
                                        r.cantidad)} " +
                                    "UNIDADES DE $simbolo",
                                    color = Suave43,
                                    fontSize = 11.sp)
                                Text("MARGEN APARTADO " +
                                    "(DINERO APARTADO COMO " +
                                    "GARANTÍA): " +
                                    dinero52(
                                        r.margenApartado),
                                    color = Suave43,
                                    fontSize = 11.sp)
                                Text("COMISIÓN ESTIMADA " +
                                    "EN PAPEL: " +
                                    dinero52(
                                        r.comisionEstimada),
                                    color = Suave43,
                                    fontSize = 11.sp)
                                Text("LIQUIDACIÓN ESTIMADA " +
                                    "(PRECIO DONDE SE " +
                                    "CIERRA SOLA): " +
                                    (r.liquidacionEstimada
                                        ?.let { dinero52(it) }
                                        ?: "SIN " +
                                            "APALANCAMIENTO " +
                                            "NO APLICA"),
                                    color = Suave43,
                                    fontSize = 11.sp)
                                Text("OBJETIVO " +
                                    "${"%.2f".format(
                                        r.pctObjetivo)} % · " +
                                    "CORTE " +
                                    "${"%.2f".format(
                                        r.pctCorte)} % · " +
                                    "CON ${apal}X",
                                    color = Suave43,
                                    fontSize = 11.sp)
                            }
                            Chip43("GUARDAR ESTA " +
                                "SIMULACIÓN",
                                modifier = Modifier
                                    .fillMaxWidth()) {
                                val nueva = Fase215Core
                                    .SimulacionGuardada215(
                                    System
                                        .currentTimeMillis(),
                                    System
                                        .currentTimeMillis(),
                                    simbolo, modo.titulo,
                                    lado.name,
                                    entrada ?: 0.0,
                                    objetivo ?: 0.0,
                                    corte ?: 0.0, monto,
                                    apal, r.gananciaObjetivo,
                                    r.perdidaCorte,
                                    modo.fuente)
                                guardarLista(
                                    listOf(nueva) +
                                        guardadas)
                                alMensaje("Simulación " +
                                    "guardada para " +
                                    "comparar")
                            }
                            if (modo == Fase215Core
                                    .ModoSim215
                                    .PAPEL_EN_VIVO) {
                                Chip43("ABRIR EN PAPEL " +
                                    "EN VIVO AHORA",
                                    color = Verde43,
                                    modifier = Modifier
                                        .fillMaxWidth()) {
                                    alOperarEnPapel(lado) }
                                Text("SE ABRIRÁ EL " +
                                    "RESUMEN (TICKET) " +
                                    "PARA TU SÍ EXPRESO " +
                                    "ANTES DE ABRIR NADA",
                                    color = Suave43,
                                    fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        // Punto 15: un boton principal por pantalla;
        // atras secundario.
        Row(horizontalArrangement =
            Arrangement.spacedBy(7.dp)) {
            if (paso > 1) Chip43("ATRÁS",
                modifier = Modifier.weight(1f)) {
                paso-- }
            if (paso < 5) Chip43("SIGUIENTE",
                color = Verde43,
                modifier = Modifier.weight(1f)) {
                paso++ }
        }
    }

    // Punto 14: comparar simulaciones guardadas,
    // separadas del historial de posiciones.
    // Fase 217: guardadas en desplegable cerrado.
    var verGuardadas217 by remember {
        mutableStateOf(false) }
    Chip43(if (verGuardadas217)
        "SIMULACIONES GUARDADAS · CERRAR"
        else "SIMULACIONES GUARDADAS (" +
            guardadas.size + ") · ABRIR",
        modifier = Modifier.fillMaxWidth()) {
        verGuardadas217 = !verGuardadas217 }
    if (verGuardadas217) {
    Etiqueta43("SIMULACIONES GUARDADAS PARA COMPARAR",
        Ambar41, 13)
    if (guardadas.isEmpty())
        Text("SIN SIMULACIONES GUARDADAS TODAVÍA",
            color = Suave43, fontSize = 11.sp)
    val formatoFecha = remember {
        SimpleDateFormat("dd/MM HH:mm",
            Locale.getDefault()) }
    guardadas.take(20).forEach { s ->
        Placa43(Modifier.fillMaxWidth()) {
            Column {
                Text("${s.simbolo} · ${s.modo} · " +
                    "${s.lado} · " +
                    formatoFecha.format(Date(s.fecha)),
                    color = Crema42, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
                Text("GANANCIA " + dinero52(s.ganancia) +
                    " · PÉRDIDA " + dinero52(s.perdida) +
                    " · CON ${s.apalancamiento}X",
                    color = if (s.ganancia +
                        s.perdida >= 0) Verde43
                        else Rojo43,
                    fontSize = 11.sp)
                Text("FUENTE: " + s.fuente,
                    color = Suave43, fontSize = 10.sp)
                Row(horizontalArrangement =
                    Arrangement.spacedBy(6.dp)) {
                    Chip43("VER",
                        modifier = Modifier.weight(1f)) {
                        alMensaje("${s.simbolo} " +
                            "${s.modo}: entrada " +
                            "${dinero52(s.entrada)}, " +
                            "objetivo " +
                            "${dinero52(s.objetivo)}, " +
                            "corte " +
                            "${dinero52(s.corte)}, " +
                            "monto ${dinero52(s.monto)}")
                    }
                    Chip43("REPETIR CON OTROS NÚMEROS",
                        modifier = Modifier.weight(1f)) {
                        lado = if (s.lado == "SHORT")
                            Lado52.SHORT else Lado52.LONG
                        montoTexto = s.monto.toInt()
                            .toString()
                        entradaTexto = s.entrada.toString()
                        objetivoTexto =
                            s.objetivo.toString()
                        corteTexto = s.corte.toString()
                        paso = 5
                    }
                    Chip43("BORRAR", color = Rojo43,
                        modifier = Modifier.weight(1f)) {
                        alConfirmar(
                            "Se borrará solo esta " +
                                "simulación guardada de " +
                                "${s.simbolo}. Tus " +
                                "posiciones y tu " +
                                "historial no se tocan.") {
                            guardarLista(guardadas
                                .filter { it.id != s.id })
                        }
                    }
                }
            }
        }
    }
    }
}
