// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.mercados


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.dujani.fenxi.CryptoViewModel
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.analisis.AnalisisIa10_95
import com.dujani.fenxi.analisis.PanelEvidenciaConsenso174
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.BotonPrecio221
import com.dujani.fenxi.diseno.Buscador43
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.IconoActivo43
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.SinDato43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.diseno.precio43
import com.dujani.fenxi.ia.AnalisisIA
import com.dujani.fenxi.ia.ModoIA
import com.dujani.fenxi.ia.PanelFuentesIa216
import com.dujani.fenxi.ia.PanelInventario216
import com.dujani.fenxi.nucleo.ACTIVOS
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.formatoPrecio
import com.dujani.fenxi.nucleo.formatoVariacion
import com.dujani.fenxi.datos.Ajustes

/**
 * Fase 71, Evidencias IA y Escenarios: el boton del activo
 * (BTC/USD y el que toque) abre la lista de todos los
 * mercados con diseno industrial, placas, relieve y colores;
 * al elegir, la IA analiza automaticamente el elegido y da
 * toda la informacion correspondiente. Local se ejecuta solo;
 * Online/Nube piden confirmacion con destino y coste exactos
 * antes de enviar nada, como en el resto de la aplicacion.
 */
object SelectorMercadoCore {
    // Fase 235: universo cacheado una sola vez;
    // antes se reconstruia en cada recomposicion
    // y trababa el scroll de Auto Trading y demas.
    private val universoCache235 by lazy {
        (Mercados54.lista.flatMap { m -> m.activos.map { m.titulo to it } } +
            ACTIVOS.map { it.categoria.name to it })
            .distinctBy { it.second.id } }
    fun universo71(): List<Pair<String, AssetDef>> =
        universoCache235

    fun filtrar71(universo: List<Pair<String, AssetDef>>,
                  mercado: String, busqueda: String):
            List<Pair<String, AssetDef>> {
        val delMercado = universo.filter {
            mercado.isEmpty() || it.first == mercado }
        if (busqueda.isBlank()) return delMercado
        // Fase 224 grupo 16: buscador en lote Rust
        // (Motor224.texto op 16, respaldo Kotlin) sobre
        // simbolo + nombre + mercado de cada candidato;
        // mismo orden y mismos textos, y se conserva el
        // contiene anterior como respaldo para no perder
        // ninguna coincidencia que ya salia.
        val consulta = busqueda.trim()
        val textos = arrayOf(consulta) + delMercado.map {
            it.second.simbolo + " " + it.second.nombre +
                " " + it.first }.toTypedArray()
        val puntos = if (delMercado.isEmpty())
            DoubleArray(0) else Motor224.texto(16, textos)
        return delMercado.filterIndexed { i, (m, d) ->
            (puntos.getOrElse(i) { 0.0 } > 0.0) ||
                d.simbolo.contains(busqueda, true) ||
                d.nombre.contains(busqueda, true) ||
                m.contains(busqueda, true)
        }
    }
}

@Composable
fun SelectorMercado71(state: UiState, vm: CryptoViewModel,
                      def: AssetDef, cambiarDef: (AssetDef) -> Unit,
                      etiquetaDerecha: String, sufijo: String = "/USD",
                      mostrarInfo: Boolean = false,
                      alResolver216: () -> Unit = {}) {
    var verLista by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var mercadoFiltro by remember { mutableStateOf("") }
    var analizando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var preparacion by remember {
        mutableStateOf<CryptoViewModel.PreparacionIA?>(null) }
    val alcance = rememberCoroutineScope()
    var universales by remember { mutableStateOf<List<ItemCatalogo>>(emptyList()) }
    var buscandoUniversal by remember { mutableStateOf(false) }
    LaunchedEffect(busqueda, verLista) {
        if (!verLista || busqueda.trim().length < 2) {
            universales = emptyList(); return@LaunchedEffect
        }
        // Fase 92: espera letras y cancela busqueda anterior.
        delay(500)
        buscandoUniversal = true
        universales = try {
            (vm.buscarTradicional(busqueda.trim()) +
                vm.buscarCripto(busqueda.trim()))
                .distinctBy { it.id }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) { emptyList() }
        buscandoUniversal = false
    }
    val q = state.quotes[def.id]
    val universo = remember { SelectorMercadoCore.universo71() }

    fun analizar(d: AssetDef) {
        analizando = true; error = null; preparacion = null
        alcance.launch {
            try {
                vm.cargarMercado54(listOf(d))
                val prep = vm.prepararIA(d)
                if (prep.modoResuelto == ModoIA.LOCAL ||
                    prep.modoResuelto == ModoIA.AUTOMATICO) {
                    vm.ejecutarIA(prep)
                } else {
                    // Online/Nube: nada sale sin su confirmacion.
                    preparacion = prep
                }
            } catch (e: Exception) {
                error = e.message ?: "No se pudo analizar el elegido."
            } finally { analizando = false }
        }
    }

    Placa43(Modifier.fillMaxWidth(), alTocar = { verLista = !verLista }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(def.simbolo, 52); Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                // Fase 89: simbolo siempre horizontal en Detalle,
                // nunca partido en vertical letra a letra.
                Text("${def.simbolo}$sufijo", color = Crema42, fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1,
                    softWrap = false, overflow = TextOverflow.Ellipsis)
                // Boton activo tal cual: imagen/icono a la
                // izquierda, simbolo, nombre y precio, y al
                // tocar abre la lista. Misma informacion, sin
                // recortar nombre ni precio en una sola linea.
                Text(def.nombre, color = Suave43, fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(precio43(def, q) +
                    " · TOCA PARA ELEGIR MERCADO",
                    color = Suave43, fontSize = 12.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
            // Fase 93: precio a la derecha en su contorno
            // sin aplastar simbolo, nombre y toca para; el
            // boton de arriba de la grafica conserva icono,
            // simbolo grande, nombre, precio y toca en
            // horizontal en todos los apartados.
            // Fase 221: placa de precio verde alcista o
            // roja bajista segun la variacion real 24 h.
            if (!analizando && q != null)
                BotonPrecio221(etiquetaDerecha, q.variacion24h,
                    modifier = Modifier.widthIn(max = 148.dp))
            else Chip43(if (analizando) "ANALIZANDO…"
                else etiquetaDerecha, elegido = true,
                modifier = Modifier.widthIn(max = 148.dp))
        }
    }
    if (verLista) {
        Buscador43(busqueda, "BUSCAR ACTIVO, EMPRESA, DIVISA…") {
            busqueda = it }
        Mercados54.lista.map { it.titulo }.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                fila.forEach { titulo ->
                    Chip43(titulo, elegido = mercadoFiltro == titulo,
                        tamanoSp = 10, modifier = Modifier.weight(1f)) {
                        mercadoFiltro =
                            if (mercadoFiltro == titulo) "" else titulo }
                }
                repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        val filtrados = SelectorMercadoCore.filtrar71(
            universo, mercadoFiltro, busqueda)
        Text("${filtrados.size} ACTIVOS DE TODOS LOS MERCADOS · " +
            "LA IA ANALIZA EL ELEGIDO AUTOMÁTICAMENTE",
            color = Suave43, fontSize = 11.sp)
        if (buscandoUniversal) Text(
            "BUSCANDO EN YAHOO FINANCE Y COINGECKO…",
            color = Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        val localesIds = filtrados.map { it.second.claveFuente }
            .toSet()
        val externos = universales.filter {
            it.claveFuente !in localesIds }
        if (externos.isNotEmpty()) Text(
            externos.size.toString() +
                " RESULTADOS UNIVERSALES YAHOO/COINGECKO · " +
                "SIN INVENTAR: SOLO LO QUE DEVUELVE LA FUENTE",
            color = Suave43, fontSize = 11.sp)
        // Fase 92: precio real de cada resultado universal
        // con fuentes de respaldo, tambien en el selector.
        LaunchedEffect(externos.map { it.id }) {
            val sinDato92 = externos.take(50).map { it.aDef() }
                .filter { state.quotes[it.id] == null }
            if (sinDato92.isNotEmpty())
                vm.cargarMercado54(sinDato92)
        }
        externos.take(50).forEach { item ->
            val d = item.aDef()
            Placa43(Modifier.fillMaxWidth(), alTocar = {
                cambiarDef(d); verLista = false; analizar(d)
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(d.simbolo, 42)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(d.simbolo + " · " + d.nombre,
                            color = Crema42, fontSize = 15.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text(item.fuente.uppercase() + " · " +
                            item.categoria.etiqueta.uppercase(),
                            color = Suave43, fontSize = 11.sp)
                    }
                    val q92 = state.quotes[d.id]
                    BotonPrecio221(q92?.let {
                        precio43(d, it) + " · " +
                            formatoVariacion(it.variacion24h) +
                            " · " + it.fuente.uppercase() }
                        ?: item.precio?.let {
                            formatoPrecio(it, d.decimales) }
                        ?: "CARGANDO PRECIO…",
                        q92?.variacion24h, tamanoSp = 11,
                        modifier = Modifier.widthIn(max = 190.dp))
                }
            }
        }
        Column(Modifier.heightIn(max = 430.dp)
            .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            filtrados.take(80).forEach { (mercado, d) ->
                Placa43(Modifier.fillMaxWidth(), alTocar = {
                    cambiarDef(d); verLista = false; analizar(d)
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoActivo43(d.simbolo, 42)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.simbolo + " · " + d.nombre,
                                color = Crema42, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text(mercado, color = Suave43, fontSize = 11.sp)
                        }
                        BotonPrecio221(
                            precio43(d, state.quotes[d.id]),
                            state.quotes[d.id]?.variacion24h)
                    }
                }
            }
        }
    }
    if (mostrarInfo) state.iaAnalisis?.takeIf { it.assetId == def.id }
        ?.let { InfoAnalisis71(it, state, def, alResolver216) }
    if (analizando) SinDato43(
        "LA IA ESTÁ ANALIZANDO ${def.simbolo} CON DATOS REALES…")
    error?.let { SinDato43("ERROR DE ANÁLISIS: $it") }
    preparacion?.let { prep ->
        PlacaAncha43 { Column {
            Etiqueta43("CONFIRMAR ENVÍO A LA IA")
            Text("Destino: " + prep.destino, color = Crema42,
                fontSize = 14.sp)
            Text("Coste estimado: " + (prep.costeEstimado?.let {
                "$" + "%.4f".format(it) + " USD" } ?: "SIN COSTE DECLARADO") +
                " · " + prep.tokensEstimados + " tokens estimados",
                color = Suave43, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip43("CONFIRMAR Y ANALIZAR", elegido = true,
                    modifier = Modifier.weight(1f)) {
                    analizando = true; error = null
                    alcance.launch {
                        try { vm.ejecutarIA(prep); preparacion = null }
                        catch (e: Exception) {
                            error = e.message ?:
                                "No se pudo completar el análisis."
                        } finally { analizando = false }
                    }
                }
                Chip43("CANCELAR", modifier = Modifier.weight(1f)) {
                    preparacion = null }
            }
        } }
    }
}

/** Toda la informacion del analisis IA del elegido. */
@Composable
fun InfoAnalisis71(ia: AnalisisIA, state: UiState? = null,
                   def: AssetDef? = null,
                   alResolver216: () -> Unit = {}) {
    // Fase 174: todo Analisis IA a 12 sp como el
    // resumen noticia; contorno propio aparte.
    PlacaAncha43 { Column {
        Etiqueta43("ANÁLISIS IA · " + ia.simbolo)
        Text(ia.sesgo + " · PUNTUACIÓN " + ia.puntuacion +
            " · CONFIANZA " + ia.confianza + "%",
            color = if (ia.puntuacion >= 0) Verde43 else Rojo43,
            fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        Text(ia.resumen, color = Crema42, fontSize = 12.sp)
        ia.riesgos.forEach { r ->
            Text("RIESGO: $r", color = Suave43, fontSize = 12.sp) }
        Text("INVALIDACIÓN: " + ia.invalidacion,
            color = Suave43, fontSize = 12.sp)
        Text("MODO " + ia.modoUsado + " · " + ia.proveedor +
            " · " + ia.modelo, color = Suave43, fontSize = 12.sp)
        ia.textoRemoto?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = Crema42, fontSize = 12.sp) }
        // Fase 216: que IA se usaron de verdad en
        // este analisis y cuales no, con motivo
        // exacto y boton para resolverlo en Ajustes.
        PanelFuentesIa216(ia.fuentesIa216, alResolver216)
        if (state != null)
            PanelInventario216(state, def, ia)
        if (state != null) AnalisisIa10_95(state, def)
    } }
    if (state != null && def != null)
        PanelEvidenciaConsenso174(state, def)
}
