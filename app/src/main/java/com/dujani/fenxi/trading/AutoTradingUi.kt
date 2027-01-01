// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import com.dujani.fenxi.CryptoViewModel
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.analisis.MaquinaTiempo149
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.BotonPrecio221
import com.dujani.fenxi.diseno.Buscador43
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Cobre41
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.CuerpoPerezoso243
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.EtiquetaCentrada223
import com.dujani.fenxi.diseno.Fila43
import com.dujani.fenxi.diseno.Grafico43
import com.dujani.fenxi.diseno.IconoActivo43
import com.dujani.fenxi.diseno.Interruptor43
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Proximamente43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.SinDato43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.TemporalidadPersistente143
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.diseno.altoMinContorno69
import com.dujani.fenxi.diseno.cierres43
import com.dujani.fenxi.diseno.precio43
import com.dujani.fenxi.graficas.GraficosVelas
import com.dujani.fenxi.ia.Fase216Core
import com.dujani.fenxi.ia.PanelIaFuentes219
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.mercados.ItemCatalogo
import com.dujani.fenxi.mercados.Mercados54
import com.dujani.fenxi.mercados.SelectorMercadoCore
import com.dujani.fenxi.nucleo.ACTIVOS
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.formatoPrecio
import com.dujani.fenxi.pantallas.Nav43
import com.dujani.fenxi.senales.Motor70
import com.dujani.fenxi.senales.PantallaSenales70
import com.dujani.fenxi.datos.Ajustes

/** Fase 52: panel AUTO TRADING con el mismo diseño industrial
 *  de placas, relieve y colores. Paper real con precios de la
 *  app; dinero real bloqueado y declarado, nunca fingido. */
@Composable
fun PantallaAutoTrading52(state: UiState, nav: Nav43,
    vm: CryptoViewModel? = null) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    val e = remember { AlmacenTrading.cargar(ctx) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var confirmacion by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var monto by remember { mutableStateOf("100") }
    var tipoOrden by remember { mutableStateOf(TipoOrden52.MARKET) }
    var precioOrden by remember { mutableStateOf("") }
    var stopTexto by remember { mutableStateOf("") }
    var takeTexto by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var apiSecret by remember { mutableStateOf("") }
    var passphrase by remember { mutableStateOf("") }
    var estrategiaSel by remember { mutableStateOf(e.estrategias.firstOrNull()?.id ?: "") }
    var backtest by remember { mutableStateOf<Backtest52?>(null) }
    var capitalTexto by remember { mutableStateOf(e.capitalVirtual.toInt().toString()) }
    var apartado52 by remember { mutableIntStateOf(0) }
    // Fase 150: lado del ticket en palabras claras.
    var ladoTicket150 by remember {
        mutableStateOf(Lado52.LONG) }
    var verSimbolos88 by remember { mutableStateOf(false) }
    // Fase 206: desplegables de Auto Trading unificado.
    var verExplicacion206 by remember { mutableStateOf(false) }
    var verRiesgo206 by remember { mutableStateOf(false) }
    var verAvanzadas206 by remember { mutableStateOf(false) }
    var verDineroReal206 by remember { mutableStateOf(false) }
    var buscarSimbolo206 by remember { mutableStateOf("") }
    // Fase 213: categoria del menu de activo y
    // desplegable de copiar senal en Ejecucion.
    var categoria213 by remember { mutableStateOf("") }
    // Fase 216: ajustes y ayuda en desplegable
    // cerrado y selector simulador/dinero real.
    var verAjustes216 by remember { mutableStateOf(false) }
    var verReal216 by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        TemporalidadPersistente143.cargar(ctx) }
    // Fase 239 fluidez Auto Trading: primero
    // pinta lo visible; los paneles pesados de
    // abajo (TradingAgents, IA y fuentes) entran
    // diferidos sin congelar la entrada. Causa
    // raiz: Cuerpo43 compone todo el panel en
    // una Column con scroll en el hilo
    // principal y cada tick de precio recompone
    // el arbol entero (state completo).
    var listo239 by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1_200L)
        listo239 = true }
    var verSenales213 by remember { mutableStateOf(false) }
    // Fase 211: activo elegido en el buscador universal.
    var defElegido211 by remember { mutableStateOf<AssetDef?>(null) }
    var universales211 by remember {
        mutableStateOf<List<ItemCatalogo>>(emptyList()) }
    var buscando211 by remember { mutableStateOf(false) }

    fun actualizar(bloque: () -> Unit) {
        bloque(); AlmacenTrading.guardar(ctx, e); tick++
    }
    // Fase 241: precios recordados por cotizaciones;
    // antes se reconstruia el mapa en cada llamada
    // y cada recomposicion (cada tick).
    val precios241 = remember(state.quotes) {
        ACTIVOS.mapNotNull { def ->
            state.quotes[def.id]?.let {
                def.simbolo to it.precio } }.toMap() }
    fun precios(): Map<String, Double> = precios241
    // Fase 235 fluidez: defActual, serie y senal con
    // remember por clave; antes universo71, cierres
    // y Motor52.senal corrian en cada recomposicion
    // (cada tick de precio) y trababan el scroll.
    val defActual = remember(defElegido211, e.simbolo) {
        defElegido211?.takeIf { it.simbolo == e.simbolo }
            ?: SelectorMercadoCore.universo71()
                .map { it.second }
                .firstOrNull { it.simbolo == e.simbolo }
            ?: ACTIVOS.firstOrNull { it.simbolo == e.simbolo }
            ?: ACTIVOS[0] }
    val precioActual = state.quotes[defActual.id]?.precio
        ?: precios()[e.simbolo]
    // Fase 239 fluidez: la serie solo depende de
    // la cotizacion del activo abierto; antes la
    // clave era state.series entero y cualquier
    // activo que actualizara invalidaba la serie,
    // la senal y todo el panel cada segundo.
    // Fase 244: serie por cubo de vela, no por
    // identidad de lista en cada tick de 1 s.
    val serie = remember(
        defActual.id,
        state.quotes[defActual.id]?.velas?.size,
        state.quotes[defActual.id]?.velas
            ?.lastOrNull()?.tiempoEn,
        state.series.firstOrNull {
            it.assetId == defActual.id }
            ?.puntos?.size) {
        cierres43(state, defActual.id) }
    // Fase 238 fluidez: la señal no se recalcula
    // con cada tick de precio, solo al cambiar
    // activo o serie de cierres.
    // Fase 244: calculo fuera de composicion,
    // fusionado por cubo de 15 s y cancelable;
    // se conserva el resultado anterior visible.
    var senalEstado244 by remember(e.simbolo) {
        mutableStateOf<Senal52?>(null) }
    val cubo244 = (state.quotes[defActual.id]
        ?.actualizadoEn ?: 0L) / 15_000L
    LaunchedEffect(e.simbolo, serie.size, cubo244) {
        val precio244 = precioActual
            ?: return@LaunchedEffect
        senalEstado244 = withContext(
            Dispatchers.Default
                .limitedParallelism(1)) {
            Motor52.senal(e.simbolo, serie, precio244) }
    }
    val senal = senalEstado244
    // Fase 217: al entrar a Auto Trading (y al cambiar
    // activo o temporalidad) se cargan velas, ballenas
    // y flujos y se calcula ANACRONIA/IA local sin
    // pulsar nada y sin enviar datos fuera.
    LaunchedEffect(defActual.id,
        TemporalidadPersistente143.actual) {
        // Fase 241 carga rapida: sin espera; la
        // pantalla ya pinto lo visible y la carga
        // va en paralelo en segundo plano.
        vm?.cargarAutoTrading217(defActual) }

    LaunchedEffect(buscarSimbolo206, verSimbolos88) {
        if (!verSimbolos88 ||
            buscarSimbolo206.trim().length < 2 || vm == null) {
            universales211 = emptyList(); return@LaunchedEffect
        }
        kotlinx.coroutines.delay(500)
        buscando211 = true
        universales211 = try {
            (vm.buscarTradicional(buscarSimbolo206.trim()) +
                vm.buscarCripto(buscarSimbolo206.trim()))
                .distinctBy { it.id }
        } catch (ex: kotlinx.coroutines.CancellationException) {
            throw ex
        } catch (_: Exception) { emptyList() }
        buscando211 = false
    }

    LaunchedEffect(precioActual, e.simbolo) {
        precioActual?.let { p ->
            val antes = e.posiciones.size + e.ordenes.count {
                it.estado == EstadoOrden52.PENDIENTE }
            Motor52.procesarPrecio(e, e.simbolo, p)
            val despues = e.posiciones.size + e.ordenes.count {
                it.estado == EstadoOrden52.PENDIENTE }
            if (antes != despues) { AlmacenTrading.guardar(ctx, e); tick++ }
        }
    }

    fun backend(ruta: String, metodo: String = "GET", cuerpo: JSONObject? = null,
                alTerminar: (Pair<Int, String>) -> Unit = {}) {
        mensaje = "Consultando tu backend…"
        alcance.launch {
            val r = withContext(Dispatchers.IO) {
                RedTrading52.backend(ctx, state.ajustes.urlServidor, ruta, metodo, cuerpo)
            }
            mensaje = if (r.first == 0) r.second
                else "Backend ${r.first}: ${r.second.take(500)}"
            alTerminar(r)
        }
    }

    // Fase 150: datos del plan para el ticket. La
    // entrada, el objetivo y el stop salen de los campos
    // que Dujani escribio o, si estan vacios y el lado
    // coincide con la senal, del plan ya implementado de
    // senalIA39 (el mismo de tarjetas, notificaciones y
    // simulador), declarandose la fuente. Si falta
    // entrada, stop u objetivo no se inventa nada: el
    // ticket dice SIN DATO / PROXIMAMENTE en rojo y
    // BLOQUEA.
    // Fase 243: senalIA39 recordada por activo y
    // serie; antes corria en cada recomposicion
    // del ticket con cada tick de precio.
    // Fase 244: senalIA39 (indicadores sobre
    // velas) fuera de composicion, un hilo,
    // cubo de 15 s, cancelando el calculo viejo.
    var senalPlan243 by remember(defActual.id) {
        mutableStateOf<
            com.dujani.fenxi.ia.SenalIA39?>(null) }
    LaunchedEffect(defActual.id, serie.size,
        cubo244) {
        val quote244 = state.quotes[defActual.id]
        senalPlan243 = withContext(
            Dispatchers.Default
                .limitedParallelism(1)) {
            senalIA39(defActual, quote244) }
    }
    val planGuardado243 = remember(defActual.id,
        tick) {
        PlanSalida152.elegido152(ctx, defActual.id) }
    fun datosTicket150(lado: Lado52):
            TamanoTicket150.Datos150 {
        val senalPlan = senalPlan243
        // Fase 152: el plan de salida elegible guardado
        // como un solo objeto manda en el tamano y el
        // riesgo cuando Dujani lo eligio y el lado
        // coincide; si difiere del de senalIA39 se
        // declara en la fuente del ticket.
        val planGuardado152 = planGuardado243
        val ladoSenal = senalPlan?.let {
            if (it.alcista) Lado52.LONG else Lado52.SHORT }
        val entradaCampo = precioOrden.toDoubleOrNull()
        val stopCampo = stopTexto.toDoubleOrNull()
        val objetivoCampo = takeTexto.toDoubleOrNull()
        val usaSenal = ladoSenal == lado
        val usaPlan152 = planGuardado152 != null &&
            (if (planGuardado152.alcista) Lado52.LONG
             else Lado52.SHORT) == lado
        val entrada = entradaCampo
            ?: if (usaPlan152) planGuardado152?.entrada
               else if (usaSenal) senalPlan?.entrada
               else precioActual
        val stop = stopCampo
            ?: if (usaPlan152) planGuardado152?.stop
               else if (usaSenal) senalPlan?.stopLoss
               else null
        val objetivo = objetivoCampo
            ?: if (usaPlan152) planGuardado152?.objetivo
               else if (usaSenal) senalPlan?.objetivo
               else null
        val fuente = when {
            stopCampo != null || objetivoCampo != null ||
                entradaCampo != null ->
                "LOS CAMPOS QUE TÚ ESCRIBISTE EN " +
                    "OPERACIONES PAPER"
            usaPlan152 && planGuardado152 != null ->
                "EL PLAN DE SALIDA ELEGIBLE GUARDADO " +
                    "COMO UN SOLO OBJETO (STOP " +
                    planGuardado152.tipoStop.nombre +
                    ", OBJETIVO " +
                    planGuardado152.objetivoR.toInt() +
                    "R EXACTO, CIERRE PLANO " +
                    planGuardado152.horaCierrePlano +
                    "); " + PlanSalida152
                        .difiereDeSenal152(
                            planGuardado152, senalPlan)
            usaSenal && senalPlan != null ->
                "LA SEÑAL IA YA IMPLEMENTADA " +
                    "(senalIA39), LA MISMA DE LAS " +
                    "TARJETAS, LAS NOTIFICACIONES Y " +
                    "EL SIMULADOR"
            else -> "SIN PLAN COMPLETO TODAVÍA"
        }
        return TamanoTicket150.Datos150(
            simbolo = e.simbolo, lado = lado,
            precioReal = precioActual,
            entrada = entrada, stop = stop,
            objetivo = objetivo,
            fraccionable = TamanoTicket150
                .fraccionable150(defActual),
            categoriaTexto = defActual.categoria.etiqueta
                .uppercase(),
            fuentePlan = fuente)
    }

    fun resultadoTicket150(lado: Lado52):
            TamanoTicket150.Resultado150 {
        val edad = state.quotes[defActual.id]?.let {
            System.currentTimeMillis() - it.actualizadoEn }
            ?: 0L
        return TamanoTicket150.evaluar150(e,
            datosTicket150(lado), edad)
    }

    fun ordenar(lado: Lado52) {
        ladoTicket150 = lado
        val precio = precioActual
        if (precio == null) {
            mensaje = "SIN DATO · PRÓXIMAMENTE: espera " +
                "el precio real de ${e.simbolo}"; return
        }
        // Fase 150: antes de confirmar cualquier
        // operacion en papel se calcula la cantidad
        // exacta que cabe con los cuatro limites y se
        // muestra el ticket completo en palabras; un
        // BLOQUEA no se confirma y la IA ni ningun
        // algoritmo puede convertirlo en PASA.
        val datos = datosTicket150(lado)
        val r = resultadoTicket150(lado)
        if (!r.pasa) {
            mensaje = "BLOQUEA: " +
                r.motivosBloqueo.joinToString(" · ")
            return
        }
        val referencia = if (tipoOrden ==
            TipoOrden52.MARKET) precio
            else datos.entrada ?: precio
        val textoTicket = r.lineasTicket
            .joinToString("\n") +
            "\nPROBABILIDAD CALCULADA DEL PLAN: " +
            MaquinaTiempo149.ultimoTexto149(e.simbolo) +
            "\nAL CONFIRMAR, TU SÍ EXPRESO QUEDA " +
            "GUARDADO CON ESTE TICKET (FECHA, " +
            "ACTIVO, CANTIDAD, ENTRADA, STOP, " +
            "OBJETIVO Y PÉRDIDA MÁXIMA) EN EL " +
            "REGISTRO PAPER."
        confirmacion = textoTicket to {
            var orden: Orden52? = null
            actualizar {
                TamanoTicket150.guardarSiExpreso150(
                    e, datos, r)
                orden = Motor52.ejecutarPaper(e, lado,
                    tipoOrden, referencia, r.montoUsd,
                    datos.stop, datos.objetivo,
                    "ui-${System.currentTimeMillis()}-" +
                        lado.name)
            }
            mensaje = orden?.let {
                "${it.estado.name}: ${it.motivo}" }
                ?: "Sin resultado"
        }
    }

    // Fase 243: LazyColumn por apartados; solo
    // lo visible se compone al hacer scroll.
    CuerpoPerezoso243(claveScroll243 = apartado52,
        visibles243 = listOf(true,
            apartado52 == 0, apartado52 == 0,
            apartado52 == 0, apartado52 == 0,
            apartado52 == 0 || apartado52 == 3,
            apartado52 == 0, apartado52 == 4,
            apartado52 == 2, apartado52 == 2,
            apartado52 == 5, apartado52 == 1,
            apartado52 == 3, apartado52 == 5),
        bloques243 = listOf({
        // Fase 235 fluidez: tick leido sin key(); key
        // destruia el remember de todos los hijos en
        // cada actualizacion y trababa el scroll.
        @Suppress("UNUSED_EXPRESSION") tick
        // Fase 215: estado siempre visible, tres pasos
        // numerados y ayuda dentro del apartado. En el
        // Panel los seis apartados van al final (punto
        // 18); en los demas apartados van arriba para
        // poder volver sin bajar toda la pantalla.
        BarraEstado215(e)
        // Fase 247: motor automatico APIs en
        // Auto Trading y ANACRONIA (boton compacto,
        // escaneo recordado una vez, sin trabar scroll).
        com.dujani.fenxi.apis.BotonMotorReverse247(nav, "AUTO TRADING")
        com.dujani.fenxi.apis.BotonMotorReverse247(nav, "ANACRONÍA")
        // Fase 217: guia y ayuda en desplegable cerrado
        // en el panel; una sola decision y las cuatro
        // acciones primero, sin pared de texto.
        if (apartado52 != 0)
            MenuApartados215(apartado52) {
                apartado52 = it }
        // Fase 206: cada apartado abre solo lo suyo.
        // Fase 223: titulo del apartado en medio.
        if (apartado52 != 0) EtiquetaCentrada223(
            Motor70.apartadosAutoTrading[apartado52],
            Ambar41, 15)
        // Resumen: solo PANEL GENERAL (fase 206).
        }, {
        if (apartado52 == 0)
            PlacaAncha43 { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SmartToy, null, tint = Ambar41,
                    modifier = Modifier.size(42.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("AUTO TRADING", color = Crema42, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("PAPER PRIMERO · DINERO REAL BLOQUEADO",
                        color = Rojo43, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold)
                }
                Chip43(if (e.killSwitch) "DETENIDO" else if (e.corriendo && !e.pausado)
                    "ACTIVO" else "PAUSADO", elegido = e.corriendo && !e.killSwitch)
            }
        } }
        // Fase 219: orden simple del panel: buscar
        // activo, temporalidad, grafica, decision y
        // ticket unidos, accion, modos y mercado,
        // posiciones, IA y fuentes cerrado, control y
        // ajustes y ayuda cerrado. Fuera SIGUE ESTOS
        // TRES PASOS, sus cinco botones y EL MISMO
        // CAMINO SIEMPRE; la ayuda vive en ajustes.
        }, {
        if (apartado52 == 0) {
        // Fase 211: BUSCAR SIMBOLO con el mismo diseno y
        // la misma funcion que el boton de mercado de la
        // tercera imagen (SOL/USDT, nombre, precio, TOCA
        // PARA ELEGIR MERCADO, icono a la izquierda y
        // placa de precio a la derecha). Fuera los
        // botones fijos y la ventana de lista fija, sin
        // esconderlos: al tocar se abre el buscador
        // universal de todo el mercado.
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { verSimbolos88 = true }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(defActual.simbolo, 52)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (defActual.categoria ==
                            Categoria.CRIPTO)
                        defActual.simbolo + "/USDT"
                        else defActual.simbolo,
                        color = Crema42, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                    Text(defActual.nombre.uppercase(),
                        color = Suave43, fontSize = 12.sp,
                        maxLines = 1)
                    Text((precioActual?.let {
                            dinero52(it) }
                            ?: "SIN PRECIO · PRÓXIMAMENTE") +
                        " · TOCA PARA ELEGIR MERCADO",
                        color = if (precioActual == null)
                            Rojo43 else Suave43,
                        fontSize = 12.sp, maxLines = 1)
                }
                // Fase 221: precio verde alcista o rojo
                // bajista segun variacion real 24 h.
                BotonPrecio221(precioActual?.let {
                        dinero52(it) } ?: "SIN PRECIO",
                    state.quotes[defActual.id]?.variacion24h,
                    modifier = Modifier.widthIn(max = 148.dp),
                    sinDato221 = precioActual == null)
            }
        }
        // Fase 213: al presionar la tarjeta se abre el
        // mismo menu completo de Detalle de Activo:
        // buscador, categorias completas sin cortarse,
        // conteo real y lista con precio real, mas el
        // buscador universal de la fase 211.
        if (verSimbolos88) {
            Buscador43(buscarSimbolo206,
                "BUSCAR ACTIVO, EMPRESA, DIVISA…") {
                buscarSimbolo206 = it }
            Mercados54.lista.map { it.titulo }
                .chunked(2).forEach { fila ->
                Row(horizontalArrangement =
                    Arrangement.spacedBy(6.dp)) {
                    fila.forEach { titulo ->
                        Chip43(titulo,
                            elegido = categoria213 == titulo,
                            tamanoSp = 11,
                            modifier = Modifier.weight(1f)) {
                            categoria213 =
                                if (categoria213 == titulo)
                                    "" else titulo }
                    }
                    repeat(2 - fila.size) {
                        Spacer(Modifier.weight(1f)) }
                }
            }
            val filtrados213 = SelectorMercadoCore
                .filtrar71(SelectorMercadoCore.universo71(),
                    categoria213, buscarSimbolo206.trim())
            Text("${filtrados213.size} ACTIVOS DE TODOS " +
                "LOS MERCADOS · LA IA ANALIZA EL ELEGIDO " +
                "AUTOMÁTICAMENTE",
                color = Suave43, fontSize = 11.sp)
            if (buscando211) Text(
                "BUSCANDO EN YAHOO FINANCE Y COINGECKO…",
                color = Ambar41, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
            Column(Modifier.heightIn(max = 430.dp)
                .verticalScroll(rememberScrollState()),
                verticalArrangement =
                    Arrangement.spacedBy(7.dp)) {
                filtrados213.forEach { (mercado, d) ->
                    FilaResultado211(d,
                        precio43(d, state.quotes[d.id]),
                        mercado,
                        state.quotes[d.id]?.variacion24h) {
                        defElegido211 = d
                        actualizar { e.simbolo = d.simbolo }
                        vm?.cargarMercado54(listOf(d))
                        verSimbolos88 = false
                    }
                }
                val ids213 = filtrados213
                    .map { it.second.claveFuente }.toSet()
                universales211.filter {
                    it.claveFuente !in ids213 }
                    .take(30).forEach { item ->
                    val d = item.aDef()
                    FilaResultado211(d,
                        state.quotes[d.id]?.let {
                            precio43(d, it) }
                            ?: item.precio?.let {
                                formatoPrecio(it,
                                    d.decimales) }
                            ?: "SIN PRECIO · PRÓXIMAMENTE",
                        item.fuente.uppercase() + " · " +
                            item.categoria.etiqueta
                                .uppercase(),
                        state.quotes[d.id]?.variacion24h) {
                        defElegido211 = d
                        actualizar { e.simbolo = d.simbolo }
                        vm?.cargarMercado54(listOf(d))
                        verSimbolos88 = false
                    }
                }
                if (buscarSimbolo206.isNotBlank() &&
                    filtrados213.isEmpty() &&
                    universales211.isEmpty() &&
                    !buscando211) Text(
                    "SIN RESULTADOS REALES PARA " +
                    buscarSimbolo206.trim().uppercase() +
                    " · PRÓXIMAMENTE",
                    color = Rojo43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
            // Temporalidad persistente global: misma
            // fuente guardada que grafica, Detalle,
            // ANACRONIA, Simulador y Enviar senales.
            Etiqueta43("TEMPORALIDAD · " +
                TemporalidadPersistente143.actual +
                " · SE GUARDA Y SIGUE AL REABRIR",
                Ambar41, 13)
            // Fase 222: diseno de la segunda imagen de
            // Dujani: botones octogonales pequenos
            // ajustados al tamano de la letra, en orden
            // 15S hasta 1MES, una sola temporalidad
            // persistente sin fila repetida.
            Row(horizontalArrangement =
                Arrangement.spacedBy(5.dp),
                modifier = Modifier.horizontalScroll(
                    rememberScrollState())) {
                GraficosVelas.temporalidades222.forEach { t ->
                    Chip43(t,
                        elegido =
                            TemporalidadPersistente143
                                .actual == t,
                        tamanoSp = 11, altoDp147 = 32f,
                        modifier = Modifier.width(
                            GraficosVelas.anchoBoton222(t).dp)) {
                        TemporalidadPersistente143
                            .elegir(ctx, t) }
                }
            }
            // Fase 219: grafica del activo arriba, tras
            // buscar y temporalidad; no se quita.
            // Fase 221: sin fila de temporalidad de la
            // grafica en Auto Trading; queda solo la
            // temporalidad unica 15S-1MES de arriba y los
            // indicadores siguen dentro de la grafica.
            // Fase 224: fuera la fila repetida de
            // temporalidad de abajo; queda la unica
            // persistente 15S-1MES de arriba.
            if (serie.size >= 2) Grafico43(serie,
                velas = true, conTiempos = false,
                def = defActual,
                precioActual = precioActual, estado = state)
            else Text("PRÓXIMAMENTE · SIN VELAS CARGADAS " +
                "TODAVÍA PARA LA GRÁFICA DE " + e.simbolo,
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        // Fase 215: decision en palabras claras,
        // direccion, cuanto falta para confirmar y un
        // solo boton principal en el Panel.
        Placa43(Modifier.fillMaxWidth(),
            acento = when (senal?.direccion) {
                "LONG" -> Verde43
                "SHORT" -> Rojo43
                else -> Ambar41 }) { Column {
            Text("DECISIÓN: " + Fase215Core.decision215(
                senal?.direccion),
                color = Crema42, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold)
            // Fase 235: fuera la linea CON TODO de
            // Auto Trading por orden de Dujani; queda
            // DIRECCION predominante abajo.
            if (senal != null && precioActual != null) {
                val falta215 = (senal.entrada -
                    precioActual) / precioActual * 100
                Text(if (kotlin.math.abs(falta215) < 0.05)
                    "CONFIRMACIÓN: EL PRECIO YA ESTÁ " +
                        "EN LA ENTRADA DE LA SEÑAL"
                    else if (falta215 > 0)
                    "CONFIRMACIÓN: FALTA SUBIR " +
                        "${"%.2f".format(falta215)} % " +
                        "HASTA LA ENTRADA"
                    else "CONFIRMACIÓN: FALTA BAJAR " +
                        "${"%.2f".format(
                            kotlin.math.abs(falta215))} % " +
                        "HASTA LA ENTRADA",
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            } else Text("CONFIRMACIÓN: SIN PRECIO O " +
                "SIN SEÑAL TODAVÍA · PRÓXIMAMENTE",
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            val posicion215 = e.posiciones
                .firstOrNull { it.simbolo == e.simbolo }
            Text(if (posicion215 == null)
                "TU POSICIÓN EN PAPEL: NINGUNA ABIERTA " +
                    "EN ${e.simbolo}"
                else "TU POSICIÓN EN PAPEL: " +
                    "${posicion215.simbolo} " +
                    "${posicion215.lado.name} · " +
                    "GANANCIA/PÉRDIDA " +
                    (precioActual?.let {
                        dinero52(posicion215.pnl(it)) }
                        ?: "SIN PRECIO"),
                color = Suave43, fontSize = 12.sp)
            // Fase 219: decision y ticket en UNA sola
            // tarjeta, sin repetir activo ni precio.
            if (senal == null) Text("SIN SERIE SUFICIENTE PARA SEÑAL",
                color = Rojo43, fontWeight = FontWeight.Bold)
            else {
                // Fase 235: DIRECCION solo VENDER/CORTO
                // rojo o COMPRAR/LARGO verde predominante
                // y SIMULADOR porcentaje R/B reales.
                Text(Fase215Core.textoDireccion235(
                        senal.predominante235,
                        senal.confianza,
                        senal.riesgoBeneficio),
                    color = if (senal.predominante235 ==
                        "LONG") Verde43 else Rojo43,
                    fontWeight = FontWeight.ExtraBold)
                Text("ENTRADA ${dinero52(senal.entrada)} · STOP " +
                    "${dinero52(senal.stopLoss)} · OBJETIVO ${dinero52(senal.takeProfit)}",
                    color = Suave43, fontSize = 12.sp)
                senal.favorables.forEach { Text("A FAVOR: $it",
                    color = Verde43, fontSize = 12.sp) }
                senal.contrarias.forEach { Text("EN CONTRA: $it",
                    color = Rojo43, fontSize = 12.sp) }
                Text(senal.invalidacion.uppercase(), color = Suave43, fontSize = 11.sp)
            }
            Botones52(listOf(
                "USAR STOP/OBJETIVO IA" to {
                    senal?.let { stopTexto = it.stopLoss.toString()
                        takeTexto = it.takeProfit.toString() } },
                "SEMI: PREPARAR ORDEN" to {
                    senal?.let {
                        stopTexto = it.stopLoss.toString()
                        takeTexto = it.takeProfit.toString()
                        mensaje = "Orden preparada con el " +
                            "ticket de tamaño exacto; " +
                            "falta tu sí expreso"
                    } },
                "AUTO PAPER: EVALUAR" to {
                    if (e.modo != Modo52.AUTOMATICO)
                        mensaje = "Activa AUTOMÁTICO para evaluar sin tocar"
                    else if (senal == null || senal.direccion == "NEUTRAL")
                        mensaje = "Sin oportunidad válida: no se opera"
                    else ordenar(if (senal.direccion == "LONG")
                        Lado52.LONG else Lado52.SHORT)
                }
            ))
        } }
        } }, {
        if (apartado52 == 0) {
        // Fase 240: TradingAgents NO va solo ni por
        // aparte en Auto Trading; es complementario
        // de ANACRONIA y su firma vive dentro de
        // ANACRONIA/Detalle (MaquinaTiempo), con un
        // solo voto sin doble voto. Quitarlo de aqui
        // tambien aligera el scroll de Auto Trading.
        // dinero real bloqueado, cuatro acciones
        // principales y el mismo camino corto en
        // ambos modos; nada se quita.
        if (apartado52 == 0) {
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Chip43("SIMULADOR · SIN DINERO REAL",
                    elegido = !verReal216, color = Verde43,
                    modifier = Modifier.weight(1f)) {
                    // Fase 217: activar el simulador lo
                    // abre visible de inmediato, no se
                    // queda en la grafica sin nada.
                    // Fase 238: el simulador vive
                    // solo en Secciones -> Simulador.
                    verReal216 = false; nav.ir("028") }
                Chip43("DINERO REAL · BLOQUEADO",
                    elegido = verReal216, color = Rojo43,
                    modifier = Modifier.weight(1f)) {
                    verReal216 = true }
            }
            if (verReal216) Text(
                Fase216Core.MOTIVO_REAL_BLOQUEADO216,
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            Etiqueta43("¿QUÉ QUIERES HACER?", Ambar41, 13)
            Fase216Core.acciones216
                .forEachIndexed { i, accion ->
                Placa43(Modifier.fillMaxWidth(),
                    acento = Verde43,
                    alTocar = { apartado52 =
                        Fase216Core
                            .apartadoDeAccion216(i) }) {
                    Column {
                        Text(accion.first, color = Crema42,
                            fontSize = 18.sp,
                            fontWeight =
                                FontWeight.ExtraBold)
                        Text(accion.second,
                            color = Suave43,
                            fontSize = 11.sp)
                    }
                }
            }
            }
        } }, {
        if (apartado52 == 0) {
        Etiqueta43("MODOS DE OPERACIÓN", Ambar41, 13)
        Botones52(listOf(
            "MODO MANUAL" to { actualizar { e.modo = Modo52.MANUAL } },
            "SEMIAUTOMÁTICO" to { actualizar { e.modo = Modo52.SEMIAUTOMATICO } },
            "AUTOMÁTICO" to { actualizar { e.modo = Modo52.AUTOMATICO
                e.registrar("MODO", "Automático solo Paper en esta fase") }
                mensaje = "Automático Paper: el riesgo puede rechazar todo" },
            "PAPER TRADING" to { actualizar { e.paperActivo = true }
                mensaje = "Paper activo con precios reales" }
        ))
        Text("MODO ACTUAL: " + e.modo.name + " · PAPER " +
            if (e.paperActivo) "ACTIVO" else "INACTIVO",
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)

        // Mercados y señal: sigue en PANEL GENERAL.
        Etiqueta43("MERCADO Y SEÑAL IA", Ambar41, 13)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Mercado52.entries.forEach { m ->
                Chip43(m.name, elegido = e.mercado == m,
                    modifier = Modifier.weight(1f)) {
                    actualizar { e.mercado = m } }
            }
        }
        }
        }, {
        // Fase 208: en el sitio de las seis tarjetas,
        // pestanas Posiciones/Activos con datos paper.
        if (apartado52 == 0) Posiciones208Ui(e, precios())
        mensaje?.let { Text(it.uppercase(), color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        // Fase 183: habilidades de operacion adaptadas de
        // tradermonty (MIT) y SKE-Labs (Apache 2.0), con
        // datos reales ya cargados, sin ordenes reales y
        // sin votar en el consenso.
        // Fase 187: solo disciplina queda en Auto
        // Trading; lo demas complementa su seccion.
        if (apartado52 == 3) Disciplina187(state, e)

        }, {
        if (apartado52 == 0 && listo239) {
            // Fase 219: IA usadas, persistentes e
            // inventario en UNA linea cerrada; detalle
            // una sola vez al abrir, sin repetir NO USADO.
            PanelIaFuentes219(state, defActual,
                state.iaAnalisis?.takeIf {
                    it.assetId == defActual.id },
                alResolver219 = { nav.ir("038") },
                alRecargar219 = { nombre ->
                    when {
                        nombre.startsWith("NOTICIAS") ->
                            nav.ir("010")
                        else -> {
                            vm?.cargarAutoTrading217(defActual)
                            mensaje = "CARGANDO Y CALCULANDO " +
                                "AHORA: " + nombre } } })
        Etiqueta43("CONTROL PRINCIPAL", Ambar41, 13)
        // Fase 219: un boton segun estado (iniciar
        // reanuda) mas DETENER; fuera PAUSAR/REANUDAR
        // repetidos. KILL SWITCH cerrado, se abre al
        // tocar, con su confirmacion exacta.
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Chip43(if (e.corriendo && !e.pausado && !e.killSwitch)
                    "PAUSAR" else "INICIAR TRADING",
                elegido = e.corriendo && !e.pausado,
                modifier = Modifier.weight(1f)) {
                if (e.corriendo && !e.pausado)
                    actualizar { e.pausado = true
                        e.registrar("PAUSA", "Trading pausado") }
                else { actualizar {
                    e.corriendo = true; e.pausado = false
                    e.killSwitch = false
                    e.registrar("INICIO", "Paper ${e.modo.name}") }
                    mensaje = "Paper iniciado en modo ${e.modo.name}" } }
            Chip43("DETENER", modifier = Modifier.weight(1f)) {
                actualizar { e.corriendo = false; e.pausado = true
                    e.registrar("DETENER", "Sin nuevas operaciones") } }
        }
        var verKill219 by remember { mutableStateOf(false) }
        Chip43(if (verKill219) "KILL SWITCH · DETENER TODO · CERRAR"
                else "KILL SWITCH · DETENER TODO · ABRIR",
            color = Rojo43, modifier = Modifier.fillMaxWidth()) {
            verKill219 = !verKill219 }
        if (verKill219) Placa43(Modifier.fillMaxWidth(), acento = Rojo43) { Column {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                PoliticaKill52.entries.forEach { p ->
                    Chip43(p.name, elegido = e.politicaKill == p,
                        modifier = Modifier.weight(1f)) {
                        actualizar { e.politicaKill = p } }
                }
            }
            Chip43("DETENER TODO AHORA", color = Rojo43, modifier = Modifier.fillMaxWidth()) {
                confirmacion = "Se detendrá todo ahora (KILL SWITCH): " +
                    "no se abrirán operaciones nuevas, se cancelarán " +
                    "las pendientes y se aplicará ${e.politicaKill.name} " +
                    "a tus posiciones en papel. Nada es dinero real." to {
                    actualizar { Motor52.killSwitch(e, precios()) }
                    mensaje = "Kill Switch activo"
                }
            }
        } }
        // Fase 219: ayuda, palabras y apartados en el
        // desplegable cerrado de ajustes y ayuda.
        Chip43(if (verAjustes216)
            "AJUSTES Y AYUDA DE AUTO TRADING · CERRAR"
            else
            "AJUSTES Y AYUDA DE AUTO TRADING · ABRIR",
            modifier = Modifier.fillMaxWidth()) {
            verAjustes216 = !verAjustes216 }
        if (verAjustes216) {
            MenuApartados215(apartado52) {
                apartado52 = it }
            Ayuda215(apartado52)
        }
        }

        }, {
        // Exchanges: solo CONEXIONES DE EXCHANGES.
        if (apartado52 == 4) {
        Etiqueta43("EXCHANGES CONECTADOS", Ambar41, 13)
        Exchange52.entries.forEach { ex ->
            Placa43(Modifier.fillMaxWidth(),
                alTocar = { actualizar { e.exchange = ex } }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(ex.titulo.uppercase(), color = Crema42, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("SPOT ${si52(ex.spot)} · FUTUROS ${si52(ex.futuros)} · " +
                            "MARGEN ${si52(ex.margen)} · APAL. MÁX. ${ex.apalMax}x",
                            color = Suave43, fontSize = 11.sp)
                        Text(if (state.ajustes.urlServidor.isBlank())
                            "PRÓXIMAMENTE · FALTA TU BACKEND PARA CUENTA REAL"
                            else "BACKEND CONFIGURADO · VALIDAR EN SERVIDOR",
                            color = if (state.ajustes.urlServidor.isBlank())
                                Rojo43 else Ambar41,
                            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Chip43(if (e.exchange == ex) "ELEGIDO" else "ELEGIR",
                        elegido = e.exchange == ex)
                }
            } }
        }
        PlacaAncha43 { Column {
            Text("CREDENCIALES ${e.exchange.titulo.uppercase()}",
                color = Crema42, fontWeight = FontWeight.ExtraBold)
            Text("Se envían solo a tu backend por HTTPS y se cifran allí. " +
                "Nunca se guardan en el APK. Sin permiso de retiro.",
                color = Suave43, fontSize = 12.sp)
            Campo52(apiKey, { apiKey = it }, "API KEY", secreto = true)
            Campo52(apiSecret, { apiSecret = it }, "API SECRET", secreto = true)
            if (e.exchange.passphrase)
                Campo52(passphrase, { passphrase = it }, "PASSPHRASE", secreto = true)
            Botones52(listOf(
                "CONECTAR EXCHANGE" to {
                    if (apiKey.isBlank() || apiSecret.isBlank())
                        mensaje = "Pega API Key y Secret para conectar en tu backend"
                    else backend("/api/v1/trading/exchanges/connect", "POST",
                        JSONObject().put("exchange", e.exchange.name.lowercase())
                            .put("api_key", apiKey).put("api_secret", apiSecret)
                            .put("passphrase", passphrase)
                            .put("sin_retiro_confirmado", true)) {
                        apiKey = ""; apiSecret = ""; passphrase = "" }
                },
                "VALIDAR API" to { backend(
                    "/api/v1/trading/exchanges/validate", "POST",
                    JSONObject().put("exchange", e.exchange.name.lowercase())) },
                "CONSULTAR BALANCES" to { backend(
                    "/api/v1/trading/balances?exchange=" +
                        e.exchange.name.lowercase()) },
                "CONSULTAR PERMISOS" to { backend(
                    "/api/v1/trading/exchanges/capabilities?exchange=" +
                        e.exchange.name.lowercase()) },
                "SINCRONIZAR CUENTA" to { backend(
                    "/api/v1/trading/exchanges/validate", "POST",
                    JSONObject().put("exchange", e.exchange.name.lowercase())) },
                "DESCONECTAR / REVOCAR" to {
                    confirmacion = "Revocar credenciales de ${e.exchange.titulo} " +
                        "en tu backend." to {
                        backend("/api/v1/trading/exchanges/" +
                            e.exchange.name.lowercase(), "DELETE") } },
                "MERCADO PÚBLICO REAL" to {
                    mensaje = "Consultando ${e.exchange.titulo}…"
                    alcance.launch {
                        val r = withContext(Dispatchers.IO) {
                            RedTrading52.precioPublico(e.exchange, e.simbolo) }
                        mensaje = r?.let { "${e.exchange.titulo} ${e.simbolo}: " +
                            dinero52(it.first) } ?: "Sin respuesta pública del exchange"
                    } },
                "DOCS API OFICIAL" to {
                    runCatching { ctx.startActivity(android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(e.exchange.docs))) } }
            ))
        } }

        // Fase 213: dinero real bloqueado una vez,
        // en Conexiones; seguridad en Ajustes.
        Chip43(if (verDineroReal206)
            "DINERO REAL BLOQUEADO · CERRAR"
            else "DINERO REAL BLOQUEADO · ABRIR",
            color = Rojo43,
            modifier = Modifier.fillMaxWidth()) {
            verDineroReal206 = !verDineroReal206 }
        if (verDineroReal206)
            Placa43(Modifier.fillMaxWidth(),
            acento = Rojo43) { Column {
            Proximamente43("DINERO REAL BLOQUEADO")
            Text("Infraestructura ${if (e.infraReal) "activada" else "desactivada"} · " +
                "autorización ${if (e.realAutorizado) "registrada" else "no dada"}. " +
                "Aun así no se ejecuta real sin backend desplegado, claves " +
                "validadas sin retiro y pruebas críticas aprobadas.",
                color = Suave43, fontSize = 12.sp)
            Botones52(listOf(
                "ACTIVAR INFRA REAL" to { actualizar { e.infraReal = true
                    e.registrar("REAL", "Infraestructura marcada; ejecución bloqueada") } },
                "AUTORIZAR REAL" to { confirmacion =
                    "Registrar autorización expresa. La ejecución seguirá " +
                    "bloqueada hasta backend + claves + pruebas." to {
                        actualizar { e.realAutorizado = true
                            e.registrar("REAL", "Autorización registrada; bloqueado") } } },
                "REVOCAR AUTORIZACIÓN" to { actualizar {
                    e.realAutorizado = false; e.infraReal = false
                    e.registrar("REAL", "Autorización revocada") } }
            ))
        } }
        }
        }, {
        // Operaciones Paper: solo EJECUCIÓN AUTOMÁTICA.
        if (apartado52 == 2) {
        // Fase 238: simulador quitado de Auto
        // Trading; vive complementado en
        // Secciones -> Simulador (028), una sola
        // entrada, sin perder funcionalidad.
        // Fase 213: copiar senal y proveedores viven
        // aqui, en Ejecucion; los canales de envio en
        // Alertas. Sin apartado repetido.
        Chip43(if (verSenales213)
            "COPIAR SEÑAL Y PROVEEDORES · CERRAR"
            else "COPIAR SEÑAL Y PROVEEDORES · ABRIR",
            modifier = Modifier.fillMaxWidth()) {
            verSenales213 = !verSenales213 }
        if (verSenales213) Box(
            Modifier.heightIn(max = 640.dp)) {
            PantallaSenales70(state, e) {
                AlmacenTrading.guardar(ctx, e) }
        }
        Etiqueta43("OPERACIONES PAPER", Ambar41, 13)
        PlacaAncha43 { Column {
            Campo52(monto, { monto = it },
                "MONTO USD MANUAL (SOLO REFERENCIA: " +
                    "EL TICKET CALCULA EL EXACTO)")
            Campo52(precioOrden, { precioOrden = it },
                "PRECIO LÍMITE / ACTIVACIÓN (SI APLICA)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { Campo52(stopTexto,
                    { stopTexto = it }, "STOP-LOSS") }
                Box(Modifier.weight(1f)) { Campo52(takeTexto,
                    { takeTexto = it }, "TAKE-PROFIT") }
            }
            // Fase 206: ordenes basicas visibles y
            // avanzadas en desplegable.
            listOf(TipoOrden52.MARKET, TipoOrden52.LIMIT,
                TipoOrden52.STOP_LOSS,
                TipoOrden52.TAKE_PROFIT).chunked(4)
                .forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fila.forEach { t ->
                        Chip43(t.name.replace("_", " "), elegido = tipoOrden == t,
                            modifier = Modifier.weight(1f)) { tipoOrden = t }
                    }
                }
            }
            Chip43(if (verAvanzadas206)
                "ÓRDENES AVANZADAS · TOCA PARA CERRAR"
                else "ÓRDENES AVANZADAS · TOCA PARA ABRIR",
                modifier = Modifier.fillMaxWidth()) {
                verAvanzadas206 = !verAvanzadas206 }
            if (verAvanzadas206)
                listOf(TipoOrden52.STOP_LIMIT,
                TipoOrden52.TRAILING_STOP,
                TipoOrden52.OCO).chunked(3)
                .forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fila.forEach { t ->
                        Chip43(t.name.replace("_", " "), elegido = tipoOrden == t,
                            modifier = Modifier.weight(1f)) { tipoOrden = t }
                    }
                }
            }
            // Fase 150: tamano exacto y ticket en
            // palabras claras antes de confirmar
            // cualquier operacion en papel.
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Lado52.entries.forEach { lado ->
                    Chip43("TICKET " + lado.name,
                        elegido = ladoTicket150 == lado,
                        modifier = Modifier.weight(1f)) {
                        ladoTicket150 = lado }
                }
            }
            // Fase 243: ticket recordado; solo se
            // recalcula si cambian lado, campos,
            // precio o estado paper.
            val datosTicket243 = remember(
                ladoTicket150, precioActual,
                precioOrden, stopTexto, takeTexto,
                tick, serie.size) {
                datosTicket150(ladoTicket150) }
            val resultadoTicket243 = remember(
                datosTicket243, tick) {
                resultadoTicket150(ladoTicket150) }
            PanelTicket150(state, defActual, e,
                datosTicket243,
                resultadoTicket243,
                { actualizar { } },
                parte206 = "TICKET",
                alAbrirDetalle206 = {
                    nav.abrirActivo(defActual) },
                alSimular216 = { apartado52 = 2 },
                alAbrirPapel216 = {
                    ordenar(ladoTicket150) })
            // Fase 206: un solo camino segun el lado
            // elegido en TICKET LONG/SHORT.
            Botones52(listOf(
                (if (ladoTicket150 == Lado52.LONG)
                    "ABRIR COMPRAR / LARGO"
                    else "ABRIR VENDER / CORTO") to {
                    val abierta = e.posiciones.firstOrNull { it.simbolo == e.simbolo }
                    if (ladoTicket150 == Lado52.SHORT &&
                        e.mercado == Mercado52.SPOT &&
                        abierta != null &&
                        precioActual != null) {
                        confirmacion = "Se cerrará tu posición en papel de ${abierta.simbolo} " +
                            "y se guardará en el historial." to {
                            actualizar { Motor52.cerrarPosicion(e, abierta.id,
                                precioActual) } }
                    } else ordenar(ladoTicket150)
                },
                "CERRAR POSICIÓN" to {
                    val p = e.posiciones.firstOrNull()
                    if (p == null || precios()[p.simbolo] == null)
                        mensaje = "Sin posición Paper o sin precio real"
                    else confirmacion = "Se cerrará tu posición en papel de ${p.simbolo} " +
                        "y se guardará en el historial." to {
                        actualizar { Motor52.cerrarPosicion(e, p.id,
                            precios().getValue(p.simbolo)) } }
                },
                "CERRAR PARCIAL 50 %" to {
                    val p = e.posiciones.firstOrNull()
                    if (p == null || precios()[p.simbolo] == null)
                        mensaje = "Sin posición Paper o sin precio real"
                    else actualizar { Motor52.cerrarPosicion(e, p.id,
                        precios().getValue(p.simbolo), 0.5) }
                },
                "CANCELAR PENDIENTES" to { actualizar {
                    e.ordenes.filter { it.estado == EstadoOrden52.PENDIENTE }
                        .forEach { Motor52.cancelarOrden(e, it.id) } } },
                "CONFIGURAR STOP/TAKE" to { actualizar {
                    e.posiciones.firstOrNull()?.let { p ->
                        stopTexto.toDoubleOrNull()?.let { p.stopLoss = it }
                        takeTexto.toDoubleOrNull()?.let { p.takeProfit = it }
                        e.registrar("PROTECCIÓN", "SL/TP actualizado en ${p.simbolo}")
                    } ?: run { mensaje = "Sin posición abierta" } } },
                "TRAILING STOP 2 %" to { actualizar {
                    e.posiciones.firstOrNull()?.let { p ->
                        p.trailingPct = 2.0
                        e.registrar("TRAILING", "${p.simbolo} 2 %")
                    } ?: run { mensaje = "Sin posición abierta" } } }
            ))
        } }

        } }, {
        if (apartado52 == 2) {
        // Posiciones, órdenes e historial
        Etiqueta43("POSICIONES ABIERTAS (${e.posiciones.size})", Ambar41, 13)
        if (e.posiciones.isEmpty()) SinDato43("SIN POSICIONES PAPER ABIERTAS")
        e.posiciones.forEach { p ->
            val precio = precios()[p.simbolo]
            PlacaAncha43 { Column {
                Text("${p.simbolo} ${p.lado.name} · ${p.mercado.name} · " +
                    "${p.exchange.titulo.uppercase()}",
                    color = Crema42, fontWeight = FontWeight.ExtraBold)
                Text("ENTRADA ${dinero52(p.precioEntrada)} · MONTO " +
                    "${dinero52(p.montoUsd)} · ${p.apalancamiento}x · P/L " +
                    (precio?.let { dinero52(p.pnl(it)) } ?: "N/D"),
                    color = Suave43, fontSize = 12.sp)
                Text("SL ${p.stopLoss?.let { dinero52(it) } ?: "SIN STOP"} · TP " +
                    "${p.takeProfit?.let { dinero52(it) } ?: "SIN OBJETIVO"} · " +
                    "LIQUIDACIÓN EST. ${p.precioLiquidacion()?.let { dinero52(it) } ?: "N/D"}",
                    color = Suave43, fontSize = 12.sp)
                if (precio != null) Botones52(listOf(
                    "CERRAR" to { actualizar {
                        Motor52.cerrarPosicion(e, p.id, precio) } },
                    "CERRAR 50 %" to { actualizar {
                        Motor52.cerrarPosicion(e, p.id, precio, 0.5) } }
                ))
            } }
        }
        }
        }, {
        if (apartado52 == 5) {
        // Fase 208: el resumen de Estadisticas vive
        // aqui, en Historial, sin apartado repetido.
        Etiqueta43("ESTADÍSTICAS Y RENDIMIENTO", Ambar41, 13)
        val ganadas208 = e.resultados.count { it > 0 }
        PlacaAncha43 { Column {
            Text("CERRADAS ${e.resultados.size} · WIN RATE " +
                if (e.resultados.isEmpty()) "N/D"
                else "${ganadas208 * 100 / e.resultados.size} %",
                color = Crema42, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("RENDIMIENTO PAPER " +
                if (e.capitalVirtual > 0)
                    "${"%.2f".format(e.realizado / e.capitalVirtual * 100)} %"
                else "N/D", color = Suave43, fontSize = 12.sp)
        } }
        Etiqueta43("ÓRDENES E HISTORIAL", Ambar41, 13)
        if (e.ordenes.isEmpty()) SinDato43("SIN ÓRDENES TODAVÍA")
        e.ordenes.take(20).forEach { o ->
            PlacaAncha43 { Column {
                Text("${o.simbolo} ${o.tipo.name} ${o.lado.name} · ${o.estado.name}",
                    color = Crema42, fontWeight = FontWeight.Bold)
                Text("${dinero52(o.montoUsd)} · EJECUTADO ${dinero52(o.ejecutadoUsd)} · " +
                    "COMISIÓN ${dinero52(o.comision)} · DESLIZ. " +
                    "${"%.3f".format(o.deslizamientoPct)} %",
                    color = Suave43, fontSize = 12.sp)
                if (o.motivo.isNotBlank()) Text(o.motivo.uppercase(),
                    color = if (o.estado == EstadoOrden52.RECHAZADA) Rojo43
                        else Suave43, fontSize = 11.sp)
                if (o.estado == EstadoOrden52.PENDIENTE)
                    Chip43("CANCELAR ORDEN", modifier = Modifier.fillMaxWidth()) {
                        actualizar { Motor52.cancelarOrden(e, o.id) } }
            } }
        }

        PanelTicket150(state, defActual, e,
            datosTicket150(ladoTicket150),
            resultadoTicket150(ladoTicket150),
            { actualizar { } }, parte206 = "TICKETS")
        }
        // Estrategias: solo ESTRATEGIAS IA.
        // Fase 210: cada estrategia en su tarjeta con
        // boton real de estado; INACTIVA tocable activa
        // solo Paper con confirmacion, ACTIVA tocable
        // pausa, PAUSADA tocable reactiva; botones
        // dentro de la tarjeta seleccionada, sin bajar
        // toda la lista; estado persistente con
        // AlmacenTrading.guardar en actualizar.
        }, {
        if (apartado52 == 1) {
        Spacer(Modifier.height(4.dp))
        Etiqueta43("ESTRATEGIAS IA", Ambar41, 15)
        Text("TOCA INACTIVA PARA ACTIVAR SOLO EN PAPER · " +
            "DINERO REAL BLOQUEADO",
            color = Suave43, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        e.estrategias.forEach { s ->
            val seleccionada210 = estrategiaSel == s.id
            Placa43(Modifier.fillMaxWidth(),
                acento = if (seleccionada210) Verde43
                    else Cobre41,
                alTocar = { estrategiaSel = s.id }) { Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.nombre.uppercase(), color = Crema42,
                            fontWeight = FontWeight.ExtraBold)
                        Text(s.descripcion.uppercase(), color = Suave43, fontSize = 11.sp)
                        Text("${s.mercado.name} · ${s.temporalidad} · CAPITAL " +
                            "${dinero52(s.capitalAsignado)} · RIESGO ${s.riesgoPct} %",
                            color = Suave43, fontSize = 11.sp)
                        if (seleccionada210) Text("SELECCIONADA",
                            color = Verde43, fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Chip43(when { s.activa && !s.pausada -> "ACTIVA"
                        s.pausada -> "PAUSADA"; else -> "INACTIVA" },
                        elegido = s.activa && !s.pausada,
                        color = if (s.activa && !s.pausada)
                            Verde43 else Ambar41) {
                        estrategiaSel = s.id
                        when {
                            s.activa && !s.pausada -> actualizar {
                                s.pausada = true
                                e.registrar("ESTRATEGIA",
                                    s.nombre + " pausada Paper") }
                            else -> confirmacion =
                                "Activar ${s.nombre} solo en Paper. " +
                                "Dinero real bloqueado." to {
                                    actualizar {
                                        s.activa = true
                                        s.pausada = false
                                        e.registrar("ESTRATEGIA",
                                            s.nombre +
                                            " activa Paper") } }
                        }
                    }
                }
                if (seleccionada210) {
                    Spacer(Modifier.height(8.dp))
                    Botones52(listOf(
                        "CREAR ESTRATEGIA" to { actualizar {
                            val id = "custom-" +
                                System.currentTimeMillis()
                            e.estrategias.add(Estrategia52(id,
                                "Personalizada " +
                                (e.estrategias.size + 1),
                                "Creada por ti; inactiva " +
                                "hasta autorizarla"))
                            estrategiaSel = id } },
                        "DUPLICAR" to { actualizar {
                            val id = "copia-" +
                                System.currentTimeMillis()
                            e.estrategias.add(s.copy(id = id,
                                nombre = s.nombre + " copia",
                                activa = false, pausada = false))
                            estrategiaSel = id } },
                        (if (s.activa && !s.pausada)
                            "PAUSAR ESTRATEGIA"
                            else "ACTIVAR") to {
                            if (s.activa && !s.pausada)
                                actualizar { s.pausada = true }
                            else confirmacion =
                                "Activar ${s.nombre} solo " +
                                "en Paper." to {
                                    actualizar {
                                        s.activa = true
                                        s.pausada = false
                                        e.registrar("ESTRATEGIA",
                                            s.nombre +
                                            " activa Paper") } } },
                        "DETENER ESTRATEGIA" to { actualizar {
                            s.activa = false; s.pausada = false
                            e.registrar("ESTRATEGIA",
                                s.nombre + " detenida") } },
                        "ELIMINAR" to { confirmacion =
                            "Se eliminará la estrategia ${s.nombre}. Tus posiciones " +
                                "en papel y tu historial no se tocan." to {
                                actualizar {
                                    e.estrategias.remove(s)
                                    estrategiaSel =
                                        e.estrategias
                                            .firstOrNull()?.id
                                            ?: "" } } },
                        "PROBAR / BACKTEST" to {
                            backtest = Motor52.backtest(serie,
                                e.capitalVirtual, s.riesgoPct)
                            actualizar { s.ejecuciones++
                                e.registrar("BACKTEST",
                                    s.nombre) } }
                    ))
                }
            } }
        }
        backtest?.let { b ->
            PlacaAncha43 { Column {
                Text("BACKTESTING · SERIE REAL CARGADA", color = Crema42,
                    fontWeight = FontWeight.ExtraBold)
                Text("OPERACIONES ${b.operaciones} · WIN RATE " +
                    "${"%.1f".format(b.winRate)} % · PROFIT FACTOR " +
                    "${"%.2f".format(b.profitFactor)}",
                    color = Suave43, fontSize = 12.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
                Text("NETO ${dinero52(b.beneficioNeto)} · EXPECTATIVA " +
                    "${dinero52(b.expectativa)} · DRAWDOWN " +
                    "${"%.1f".format(b.drawdownMax)} % · R/B " +
                    "${"%.2f".format(b.ratioRiesgoBeneficio)}",
                    color = Suave43, fontSize = 12.sp)
                Text(b.nota.uppercase(), color = Ambar41, fontSize = 11.sp)
            } }
        }

        // Fase 206: por que este plan y complemento IA
        // unificados en un desplegable de Estrategias.
        Chip43(if (verExplicacion206)
            "POR QUÉ ESTE PLAN Y COMPLEMENTO IA · CERRAR"
            else
            "POR QUÉ ESTE PLAN Y COMPLEMENTO IA · ABRIR",
            modifier = Modifier.fillMaxWidth()) {
            verExplicacion206 = !verExplicacion206 }
        if (verExplicacion206)
                PanelTicket150(state, defActual, e,
                datosTicket150(ladoTicket150),
                resultadoTicket150(ladoTicket150),
                { actualizar { } },
                parte206 = "EXPLICACION")
        }
        // Capital, riesgo y apalancamiento: solo
        // ADMINISTRADOR DE RIESGO, una sola fuente.
        }, {
        if (apartado52 == 3) {
        Etiqueta43("CAPITAL, RIESGO Y APALANCAMIENTO", Ambar41, 13)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("CONSERVADOR", "MODERADO", "AGRESIVO", "PERSONALIZADO")
                .forEach { p -> Chip43(p, elegido = e.riesgo.perfil == p,
                    modifier = Modifier.weight(1f)) {
                    actualizar { Motor52.aplicarPerfil(e, p) } } }
        }
        PlacaAncha43 { Column {
            Campo52(capitalTexto, { capitalTexto = it }, "CAPITAL VIRTUAL USD")
            Botones52(listOf(
                "GUARDAR CAPITAL" to { actualizar {
                    val c = capitalTexto.toDoubleOrNull()?.coerceAtLeast(0.0)
                        ?: e.capitalVirtual
                    e.disponible += c - e.capitalVirtual
                    e.capitalVirtual = c; e.riesgo.capitalTotal = c } },
                "REINICIAR PAPER" to { confirmacion =
                    "Se reiniciará el papel: se borrarán posiciones, órdenes e historial local en papel. No se toca dinero real." to {
                        actualizar {
                            e.posiciones.clear(); e.ordenes.clear()
                            e.tickets150.clear()
                            e.resultados.clear(); e.realizado = 0.0
                            e.comisiones = 0.0; e.perdidaHoy = 0.0
                            e.disponible = e.capitalVirtual
                            e.registrar("PAPER", "Reiniciado") } } },
                "RESTAURAR RIESGO" to { confirmacion =
                    "Restaurar riesgo al perfil " +
                    "CONSERVADOR." to { actualizar {
                    Motor52.aplicarPerfil(e, "CONSERVADOR") } } }
            ))
            TextoSlider52("RIESGO POR OPERACIÓN", e.riesgo.riesgoOperacionPct,
                0.1f..5f, "%") { v -> actualizar {
                    e.riesgo.riesgoOperacionPct = v.toDouble()
                    e.riesgo.perfil = "PERSONALIZADO" } }
            TextoSlider52("PÉRDIDA DIARIA MÁXIMA", e.riesgo.perdidaDiariaPct,
                0.5f..20f, "%") { v -> actualizar {
                    e.riesgo.perdidaDiariaPct = v.toDouble() } }
            TextoSlider52("EXPOSICIÓN MÁXIMA", e.riesgo.exposicionMaxPct,
                5f..100f, "%") { v -> actualizar {
                    e.riesgo.exposicionMaxPct = v.toDouble() } }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("APALANCAMIENTO", color = Crema42,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Interruptor43(e.apalActivo) { v -> actualizar { e.apalActivo = v } }
            }
            TextoSlider52("MULTIPLICADOR", e.apalancamiento.toDouble(),
                1f..20f, "x") { v -> actualizar {
                    e.apalancamiento = v.toInt().coerceAtLeast(1) } }
            TextoSlider52("LÍMITE GLOBAL AUTORIZADO",
                e.limiteApalGlobal.toDouble(), 1f..20f, "x") { v -> actualizar {
                    e.limiteApalGlobal = v.toInt().coerceAtLeast(1)
                    if (e.limiteApalGlobal > 3) e.registrar("APALANCAMIENTO",
                        "Límite mayor de 3x autorizado por el usuario") } }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("ISOLATED", "CROSS").forEach { tipo ->
                    Chip43(tipo, elegido = e.margenTipo == tipo,
                        modifier = Modifier.weight(1f)) {
                        actualizar { e.margenTipo = tipo } } }
            }
            Text("EFECTIVO ${Motor52.apalEfectivo(e)}x · MARGEN USADO " +
                "${dinero52(e.margenUsado())} · SPOT SIEMPRE 1x",
                color = Ambar41, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        } }

        PanelTicket150(state, defActual, e,
            datosTicket150(ladoTicket150),
            resultadoTicket150(ladoTicket150),
            { actualizar { } }, parte206 = "LIMITES")
        Chip43(if (verRiesgo206)
            "REGLAS DE RIESGO Y VENTANA · CERRAR"
            else "REGLAS DE RIESGO Y VENTANA · ABRIR",
            modifier = Modifier.fillMaxWidth()) {
            verRiesgo206 = !verRiesgo206 }
        if (verRiesgo206)
                PanelRiesgo154(state, defActual, e,
                datosTicket150(ladoTicket150)) {
                actualizar { } }
        }
        }, {
        if (apartado52 == 5) {
        Etiqueta43("REGISTRO DE ACTIVIDAD", Ambar41, 13)
        if (e.auditoria.isEmpty()) SinDato43("SIN ACTIVIDAD REGISTRADA")
        e.auditoria.take(25).forEach { a ->
            Fila43(Icons.Filled.History, a.tipo, a.detalle)
        }
        }
        }))
    confirmacion?.let { (texto, accion) ->
        // Fase 69: ventana industrial con contorno (Placa43),
        // sin dialogo generico; su altura sigue la barra
        // ALTURA DE CONTORNOS como todos los contornos.
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { confirmacion = null }) {
            PlacaAncha43 { Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Etiqueta43("CONFIRMAR", Ambar41, 15)
                // Fase 150: el ticket completo en
                // palabras se lee desplazando, sin
                // recortar ninguna linea.
                Column(Modifier.heightIn(max = 420.dp)
                    .verticalScroll(
                        rememberScrollState())) {
                    Text(texto, color = Crema42,
                        fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Chip43("CANCELAR", modifier = Modifier.weight(1f)) {
                        confirmacion = null }
                    Chip43("CONFIRMAR", modifier = Modifier.weight(1f)) {
                        confirmacion = null; accion() }
                }
            } }
        }
    }
}

@Composable
fun Dato52(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Placa43(modifier) { Column(Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(etiqueta, color = Suave43, fontSize = 10.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            maxLines = 1, softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 7.sp, maxFontSize = 10.sp),
            modifier = Modifier.fillMaxWidth())
        Text(valor, color = Crema42, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
            maxLines = 1, softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 8.sp, maxFontSize = 15.sp),
            modifier = Modifier.fillMaxWidth())
    } }
}

@Composable
fun Botones52(botones: List<Pair<String, () -> Unit>>) {
    // Fase 110: dos columnas uniformes sin huecos; si
    // sobra uno ocupa todo el ancho, misma altura por fila
    // adaptativa al texto mas alto.
    botones.chunked(2).forEach { fila ->
        Row(Modifier.height(
            androidx.compose.foundation.layout.IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fila.forEach { (texto, accion) ->
                Chip43(texto, modifier = Modifier.weight(1f)
                    .fillMaxHeight()) { accion() }
            }
        }
    }
}

@Composable
fun Campo52(valor: String, alCambiar: (String) -> Unit, etiqueta: String,
            secreto: Boolean = false) {
    OutlinedTextField(value = valor, onValueChange = alCambiar,
        label = { Text(etiqueta) }, singleLine = true,
        visualTransformation = if (secreto) PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
}

@Composable
fun TextoSlider52(etiqueta: String, valor: Double,
                  rango: ClosedFloatingPointRange<Float>, unidad: String,
                  alCambiar: (Float) -> Unit) {
    Text("$etiqueta: ${"%.1f".format(valor)}$unidad", color = Crema42,
        fontWeight = FontWeight.Bold, fontSize = 13.sp)
    Slider(value = valor.toFloat().coerceIn(rango.start, rango.endInclusive),
        onValueChange = alCambiar, valueRange = rango,
        modifier = Modifier.fillMaxWidth().altoMinContorno69(48f))
}

fun dinero52(v: Double): String =
    (if (v < 0) "-" else "") + formatoPrecio(kotlin.math.abs(v), 2)
fun si52(v: Boolean): String = if (v) "SÍ" else "NO"

/** Fase 211: resultado del buscador universal con
 *  icono oficial o monograma, nombre y precio real. */
@Composable
fun FilaResultado211(d: AssetDef, precio: String,
                     detalle: String,
                     variacion24h221: Double? = null,
                     alTocar: () -> Unit) {
    Placa43(Modifier.fillMaxWidth(), alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(d.simbolo, 42)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(d.simbolo + " · " + d.nombre,
                    color = Crema42, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1)
                Text(detalle, color = Suave43, fontSize = 11.sp,
                    maxLines = 1)
            }
            BotonPrecio221(precio, variacion24h221,
                sinDato221 = precio.contains("SIN"))
        }
    }
}
