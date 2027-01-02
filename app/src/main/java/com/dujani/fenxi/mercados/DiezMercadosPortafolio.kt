// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.mercados


import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import com.dujani.fenxi.CryptoViewModel
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.AlturaContornosCore
import com.dujani.fenxi.ajustes.MayusculasCore
import com.dujani.fenxi.ajustes.TemaAjustesCore
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Barra43
import com.dujani.fenxi.diseno.Boton43
import com.dujani.fenxi.diseno.Buscador43
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Cuerpo43
import com.dujani.fenxi.diseno.Dato43
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.IconoActivo43
import com.dujani.fenxi.diseno.IconoDiseno49
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.SinDato43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.diseno.activos43
import com.dujani.fenxi.diseno.altoMinContorno69
import com.dujani.fenxi.diseno.precio43
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.formatoPrecio
import com.dujani.fenxi.nucleo.formatoVariacion
import com.dujani.fenxi.pantallas.Nav43
import com.dujani.fenxi.pantallas.Submenu46
import com.dujani.fenxi.trading.Cartera187
import com.dujani.fenxi.nucleo.ACTIVOS

/** Fase 54: apartados faltantes y diez mercados completos con
 *  diseno industrial: Vulnerabilidades, Portafolio, Bonos,
 *  ETF, Derivados, REITs, Mercado monetario y modulos completos
 *  de Cripto, Acciones, Forex, Materias primas, Indices, Bonos,
 *  ETF, Derivados, REITs y Monetario. Precios reales Yahoo
 *  Finance por simbolo; sin respuesta se declara SIN DATO. */
data class Mercado54(val numero: String, val titulo: String,
    val subtitulo: String, val icono: ImageVector,
    val activos: List<AssetDef>)

private fun def54(mercado: String, simbolo: String, nombre: String,
                  clave: String = simbolo, decimales: Int = 2,
                  unidad: String = "USD") = AssetDef(
    "m54-" + mercado + "-" + simbolo.lowercase().replace(Regex("[^a-z0-9]"), ""),
    simbolo, nombre, Categoria.ACCIONES, "Yahoo Finance", clave,
    decimales, unidad)

object Mercados54 {
    // Fase 248: solo los mercados unificados listados
    // por Dujani, tal cual su archivo, con niveles
    // ULTRA/ALTO/MEDIO/BAJO y sin el nivel BAJO de
    // Acciones (small caps sin liquidez). Cripto
    // puestos 1 a 525 con icono oficial (521 a 525
    // fase 254, ecosistema Telegram/TON).
    private val iconos248 = mapOf(
        "CRIPTO" to Icons.Filled.Diamond,
        "ACCIONES" to Icons.Filled.TrendingUp,
        "FOREX" to Icons.Filled.CurrencyExchange,
        "MATERIAS PRIMAS" to Icons.Filled.Diamond,
        "INDICES" to Icons.Filled.ShowChart,
        "BONOS" to Icons.Filled.AccountBalance,
        "ETF" to Icons.Filled.PieChart,
        "DERIVADOS" to Icons.Filled.SwapHoriz,
        "REITS" to Icons.Filled.HomeWork,
        "MERCADO MONETARIO" to Icons.Filled.AccountBalance)
    private val numeros248 = mapOf(
        "BONOS" to "052", "ETF" to "053",
        "DERIVADOS" to "054", "REITS" to "055",
        "MERCADO MONETARIO" to "056")
    private val subtitulos248 = mapOf(
        "CRIPTO" to "Puestos 1 a 525 · niveles",
        "ACCIONES" to "Ultra, alto y medio · sin bajo",
        "FOREX" to "Divisas del mundo · niveles",
        "MATERIAS PRIMAS" to "Metales, energia y granos",
        "INDICES" to "Indices mundiales · niveles",
        "BONOS" to "Rendimientos y bonos",
        "ETF" to "Fondos cotizados · niveles",
        "DERIVADOS" to "Futuros y derivados",
        "REITS" to "Bienes raices cotizados",
        "MERCADO MONETARIO" to "Liquidez y letras del tesoro")
    val lista: List<Mercado54> =
        MercadosUnificados248.mercados.map { titulo ->
            Mercado54(numeros248[titulo] ?: "057", titulo,
                subtitulos248[titulo] ?: titulo,
                iconos248[titulo] ?: Icons.Filled.ShowChart,
                MercadosUnificados248.entradas
                    .filter { it.mercado == titulo }
                    .map { it.aDef() })
        }
    fun porTitulo(t: String) = lista.first { it.titulo == t }
    val todos: List<AssetDef> get() = lista.flatMap { it.activos }
}

/** Modulo completo de un mercado: resumen, buscador, orden,
 *  filas reales, seguir y detalle. Diseno industrial. */
@Composable
fun ModuloMercado54(state: UiState, vm: CryptoViewModel, nav: Nav43,
                    mercado: Mercado54, conCuerpo: Boolean = true) {
    var busqueda by remember { mutableStateOf("") }
    var orden by remember { mutableStateOf("VARIACION") }
    var mostrar248 by remember(mercado.titulo) { mutableStateOf(60) }
    LaunchedEffect(mercado.titulo) {
        vm.cargarMercado54(mercado.activos.take(60)) }
    val conDato = mercado.activos.mapNotNull { d ->
        state.quotes[d.id]?.let { d to it } }
    val contenido: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("ACTIVOS", "${mercado.activos.size}", Modifier.weight(1f))
            Dato43("SUBEN", "${conDato.count { it.second.variacion24h >= 0 }}",
                Verde43, Modifier.weight(1f))
            Dato43("BAJAN", "${conDato.count { it.second.variacion24h < 0 }}",
                Rojo43, Modifier.weight(1f))
            Dato43("MEDIA", if (conDato.isEmpty()) "SIN DATO" else
                formatoVariacion(MotorRust115.media(
                    conDato.map { it.second.variacion24h })),
                Modifier.weight(1f))
        }
        ListasAlcistasBajistas88(mercado.titulo, mercado.activos,
            state.quotes) { nav.abrirActivo(it) }
        Buscador43(busqueda, "BUSCAR EN " + mercado.titulo) { busqueda = it }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("VARIACION", "PRECIO", "NOMBRE").forEach { o ->
                Chip43(o, elegido = orden == o, modifier = Modifier.weight(1f)) {
                    orden = o } }
        }
        // Fase 224 grupo 16: buscador en lote (texto
        // op 16, con el contiene anterior de respaldo)
        // y orden PRECIO/VARIACION en Rust
        // (ordenarIndices182); NOMBRE y textos igual.
        val puntos224 = if (busqueda.isBlank() ||
            mercado.activos.isEmpty()) DoubleArray(0)
            else Motor224.texto(16,
                arrayOf(busqueda.trim()) +
                    mercado.activos.map {
                        it.simbolo + " " + it.nombre
                    }.toTypedArray())
        val filtradosBase = mercado.activos
            .filterIndexed { i, def ->
                busqueda.isBlank() ||
                    (puntos224.getOrElse(i) { 0.0 } > 0.0) ||
                    def.simbolo.contains(busqueda, true) ||
                    def.nombre.contains(busqueda, true) }
        val filtrados = when (orden) {
            "NOMBRE" -> filtradosBase.sortedBy { it.nombre }
            else -> {
                val valores = filtradosBase.map {
                    if (orden == "PRECIO")
                        state.quotes[it.id]?.precio ?: -1.0
                    else state.quotes[it.id]?.variacion24h
                        ?: -999.0 }
                val indices = MotorRust115
                    .ordenarIndices182(valores)
                if (indices.size == filtradosBase.size &&
                    indices.all { it in filtradosBase.indices })
                    indices.map { filtradosBase[it] }
                else filtradosBase.sortedByDescending {
                    if (orden == "PRECIO")
                        state.quotes[it.id]?.precio ?: -1.0
                    else state.quotes[it.id]?.variacion24h
                        ?: -999.0 }
            }
        }
        if (conDato.isEmpty())
            SinDato43("CARGANDO PRECIOS REALES DE " + mercado.titulo +
                " DESDE YAHOO FINANCE. SI NO RESPONDE SE DECLARA SIN DATO.")
        filtrados.take(mostrar248).forEach { def ->
            val q = state.quotes[def.id]
            val seguido = state.ajustes.seguidosExtraDefs().any { it.id == def.id }
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 46)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(def.simbolo, color = Crema42, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text((MercadosUnificados248.nivelDe248(def.id)
                            ?.etiqueta?.plus(" · ") ?: "") +
                            def.nombre.uppercase(), color = Suave43,
                            fontSize = 11.sp, maxLines = 1)
                        Text(q?.let { "SENAL IA " +
                            (senalIA39(def, q)?.let { s ->
                                (if (s.alcista) "ALCISTA " else "BAJISTA ") +
                                s.confianza + "%" } ?: "SIN DATO") }
                            ?: "SIN DATO", color = Ambar41, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(q?.let { formatoPrecio(it.precio, def.decimales) +
                            if (def.unidad.isNotBlank() && def.unidad != "USD")
                                " " + def.unidad else "" } ?: "SIN DATO",
                            color = Crema42, fontWeight = FontWeight.ExtraBold)
                        Text(q?.let { formatoVariacion(it.variacion24h) }
                            ?: "SIN DATO",
                            color = if ((q?.variacion24h ?: 0.0) >= 0)
                                Verde43 else Rojo43, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Chip43(if (seguido) "★" else "☆", elegido = seguido) {
                        vm.alternarSeguido(def) }
                }
            }
        }
        if (filtrados.size > mostrar248)
            Boton43("MOSTRAR MAS · " + mostrar248 + " DE " +
                filtrados.size) {
                mostrar248 += 60
                vm.cargarMercado54(
                    filtrados.take(mostrar248)) }
        Boton43("ACTUALIZAR " + mercado.titulo) {
            vm.cargarMercado54(filtrados.take(mostrar248)) }
    }
    if (conCuerpo) Cuerpo43 { contenido() } else contenido()
}

@Composable fun P052(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("BONOS"))
@Composable fun P053(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("ETF"))
@Composable fun P054(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("DERIVADOS"))
@Composable fun P055(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("REITS"))
@Composable fun P056(state: UiState, vm: CryptoViewModel, nav: Nav43) =
    ModuloMercado54(state, vm, nav, Mercados54.porTitulo("MERCADO MONETARIO"))

/** Diez mercados completos en un apartado con selector. */
@Composable fun P057(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    var elegido by remember { mutableStateOf(Mercados54.lista[0].titulo) }
    Cuerpo43 {
        Etiqueta43("DIEZ MERCADOS COMPLETOS", TemaAjustesCore.naranja, 13)
        Mercados54.lista.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                fila.forEach { m ->
                    Chip43(m.titulo, elegido = elegido == m.titulo,
                        modifier = Modifier.weight(1f).altoMinContorno69(56f)) { elegido = m.titulo } }
            }
        }
        val mercado = Mercados54.porTitulo(elegido)
        Etiqueta43(mercado.titulo + " · " + mercado.subtitulo, Ambar41, 12)
        ModuloMercado54(state, vm, nav, mercado, conCuerpo = false)
    }
}

/** Vulnerabilidades del mercado medidas con datos reales. */
@Composable fun P050(state: UiState, nav: Nav43) {
    val quotes = state.quotes.values.toList()
    val variaciones = quotes.map { it.variacion24h }
    // Fase 224 grupo 21: dispersion (desviacion
    // poblacional, misma formula) en Rust.
    val dispersion = if (variaciones.size > 1)
        MotorRust115.desviacion(variaciones) else 0.0
    val miedo = state.miedoCodicia?.valor ?: 50
    val bajistas = variaciones.count { it < 0 }
    val criticas = state.alertas.count { it.puntuacion >= 75 }
    data class Vul(val nombre: String, val nivel: Int, val evidencia: String,
                   val mitigacion: String, val destino: String)
    val vuls = listOf(
        Vul("MIEDO DEL MERCADO", 100 - miedo,
            "Indice miedo/codicia $miedo/100",
            "Reducir exposicion y revisar stop loss", "019"),
        Vul("DISPERSION / VOLATILIDAD", (dispersion * 18).toInt().coerceIn(0, 100),
            "Desviacion de variaciones 24 h: " +
                String.format(java.util.Locale.US, "%.2f", dispersion) + " %",
            "Diversificar entre los diez mercados", "057"),
        Vul("AMPLITUD BAJISTA",
            if (variaciones.isEmpty()) 0 else bajistas * 100 / variaciones.size,
            "$bajistas de ${variaciones.size} activos en rojo 24 h",
            "Esperar confirmacion o cubrir con bonos/monetario", "052"),
        Vul("ALERTAS CRITICAS", (criticas * 25).coerceIn(0, 100),
            "$criticas alertas criticas disparadas",
            "Revisar evidencias antes de operar", "006"),
        Vul("CONCENTRACION CRIPTO", 65,
            "El seguimiento principal es cripto; hay diez mercados",
            "Repartir en acciones, bonos, ETF y monetario", "051"),
        Vul("LIQUIDEZ Y APALANCAMIENTO", 50,
            "Derivados y futuros amplifican movimientos",
            "Apalancamiento inicial 3x y Kill Switch en Auto Trading", "049")
    )
    // Fase 224 grupo 21: orden y media en Rust
    // (ordenarIndices182 / media), mismos niveles.
    val vulsOrdenadas = MotorRust115.ordenarIndices182(
        vuls.map { it.nivel.toDouble() })
        .takeIf { it.size == vuls.size }
        ?.map { vuls[it] }
        ?: vuls.sortedByDescending { it.nivel }
    val global = if (vuls.isEmpty()) 0 else MotorRust115
        .media(vuls.map { it.nivel.toDouble() }).toInt()
    Cuerpo43 {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("VULNERABILIDAD", "$global/100",
                if (global >= 65) Rojo43 else Ambar41, Modifier.weight(1f))
            Dato43("ACTIVOS MEDIDOS", "${quotes.size}", Modifier.weight(1f))
            Dato43("CRITICAS", "$criticas", Rojo43, Modifier.weight(1f))
        }
        vulsOrdenadas.forEach { v ->
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.ir(v.destino) }) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoDiseno49(Icons.Filled.BugReport, 44)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(v.nombre, color = Crema42, fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text(v.evidencia.uppercase(), color = Suave43,
                                fontSize = 11.sp)
                        }
                        Text("${v.nivel}", color = if (v.nivel >= 65) Rojo43
                            else Ambar41, fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Barra43(v.nivel / 100f,
                        if (v.nivel >= 65) Rojo43 else Ambar41)
                    Text("MITIGACION: " + v.mitigacion.uppercase(),
                        color = Verde43, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
        Boton43("VER RIESGOS") { nav.ir("019") }
        Submenu46("050", nav)
    }
}

/** Portafolio manual real: posiciones guardadas en el telefono,
 *  valoradas con precios reales de los diez mercados. */
data class Posicion54(val simbolo: String, val cantidad: Double,
                      val precioMedio: Double)

object Portafolio54 {
    fun leer(ctx: Context): List<Posicion54> =
        ctx.getSharedPreferences("portafolio54", Context.MODE_PRIVATE)
            .getString("posiciones", "")!!.split(";")
            .mapNotNull { trozo ->
                val p = trozo.split("|")
                if (p.size == 3) Posicion54(p[0],
                    p[1].toDoubleOrNull() ?: return@mapNotNull null,
                    p[2].toDoubleOrNull() ?: return@mapNotNull null)
                else null }
    fun guardar(ctx: Context, lista: List<Posicion54>) {
        ctx.getSharedPreferences("portafolio54", Context.MODE_PRIVATE).edit()
            .putString("posiciones", lista.joinToString(";") {
                it.simbolo + "|" + it.cantidad + "|" + it.precioMedio })
            .apply()
    }
    fun defDe(simbolo: String): AssetDef =
        Mercados54.todos.firstOrNull {
            it.simbolo.equals(simbolo, true) } ?: def54(
            "portafolio", simbolo.uppercase(), simbolo.uppercase(),
            simbolo.uppercase())
    fun valor(pos: Posicion54, precio: Double?) =
        if (precio == null) null else pos.cantidad * precio
    fun pnl(pos: Posicion54, precio: Double?) =
        if (precio == null) null else pos.cantidad * (precio - pos.precioMedio)
}

@Composable fun P051(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val ctx = LocalContext.current
    var posiciones by remember { mutableStateOf(Portafolio54.leer(ctx)) }
    var simbolo by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var precioMedio by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    LaunchedEffect(posiciones) {
        if (posiciones.isNotEmpty())
            vm.cargarMercado54(posiciones.map { Portafolio54.defDe(it.simbolo) })
    }
    val filas = posiciones.map { pos ->
        val def = Portafolio54.defDe(pos.simbolo)
        Triple(pos, def, state.quotes[def.id]?.precio) }
    // Fase 224 grupo 21: portafolio/riesgo en lote
    // Rust (Motor224.lote op 21, respaldo Kotlin):
    // valor y retorno real de cada posicion y serie
    // total ponderada por cantidad alineada por el
    // final; el total mostrado es el del lote y la
    // exposicion/concentracion/Sharpe/Sortino/VaR/DD
    // se calculan sin anadir apartados ni textos.
    val resumen224 = remember(posiciones, state.quotes) {
        if (posiciones.isEmpty()) DoubleArray(0) else {
            val conSerie = posiciones.mapNotNull { pos ->
                val serie = state.quotes[
                    Portafolio54.defDe(pos.simbolo).id]
                    ?.serie?.filter { it > 0 }.orEmpty()
                if (serie.size >= 2) pos to serie else null }
            val largo = conSerie.minOfOrNull {
                it.second.size } ?: 0
            val serieTotal = if (largo >= 2)
                (0 until largo).map { i ->
                    conSerie.sumOf { (pos, serie) ->
                        pos.cantidad *
                            serie[serie.size - largo + i] } }
                else emptyList()
            val datos = ArrayList<Double>()
            datos += posiciones.size.toDouble()
            posiciones.forEach { pos ->
                val precio = state.quotes[
                    Portafolio54.defDe(pos.simbolo).id]?.precio
                datos += Portafolio54.valor(pos, precio) ?: 0.0
                datos += if (precio != null &&
                    pos.precioMedio > 0)
                    precio / pos.precioMedio - 1 else 0.0
            }
            datos += serieTotal.size.toDouble()
            datos += serieTotal
            Motor224.lote(21, datos.toDoubleArray())
        }
    }
    val valorTotal = if (resumen224.size >= 7 &&
        filas.all {
            (Portafolio54.valor(it.first, it.third) ?: 0.0) >= 0 })
        resumen224[0]
        else filas.sumOf {
            Portafolio54.valor(it.first, it.third) ?: 0.0 }
    val costeTotal = posiciones.sumOf { it.cantidad * it.precioMedio }
    val pnlTotal = filas.sumOf { Portafolio54.pnl(it.first, it.third) ?: 0.0 }
    Cuerpo43 {
        // Fase 187: cartera complementa Portafolio.
        Cartera187(state)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Dato43("VALOR", formatoPrecio(valorTotal, 2), Modifier.weight(1f))
            Dato43("COSTE", formatoPrecio(costeTotal, 2), Modifier.weight(1f))
            Dato43("P/L", (if (pnlTotal >= 0) "+" else "-") +
                formatoPrecio(abs(pnlTotal), 2),
                if (pnlTotal >= 0) Verde43 else Rojo43, Modifier.weight(1f))
        }
        if (posiciones.isEmpty())
            SinDato43("SIN POSICIONES. AGREGA TU PRIMERA POSICION ABAJO " +
                "CON SIMBOLO DE CUALQUIERA DE LOS DIEZ MERCADOS.")
        filas.forEach { (pos, def, precio) ->
            val valor = Portafolio54.valor(pos, precio)
            val pnl = Portafolio54.pnl(pos, precio)
            Placa43(Modifier.fillMaxWidth(), alTocar = { nav.abrirActivo(def) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoActivo43(def.simbolo, 46)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(def.simbolo, color = Crema42, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("${pos.cantidad} A " +
                            formatoPrecio(pos.precioMedio, 2) + " · AHORA " +
                            (precio?.let { formatoPrecio(it, 2) }
                                ?: "SIN DATO"),
                            color = Suave43, fontSize = 11.sp)
                        if (valorTotal > 0 && valor != null) {
                            Spacer(Modifier.height(4.dp))
                            Barra43((valor / valorTotal).toFloat(), Ambar41)
                            Text("PESO " + String.format(java.util.Locale.US,
                                "%.1f", valor * 100 / valorTotal) + " %",
                                color = Suave43, fontSize = 11.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(valor?.let { formatoPrecio(it, 2) }
                            ?: "SIN DATO", color = Crema42,
                            fontWeight = FontWeight.ExtraBold)
                        Text(pnl?.let { (if (it >= 0) "+" else "-") +
                            formatoPrecio(abs(it), 2) } ?: "SIN DATO",
                            color = if ((pnl ?: 0.0) >= 0) Verde43 else Rojo43,
                            fontWeight = FontWeight.Bold)
                        Chip43("QUITAR") {
                            posiciones = posiciones - pos
                            Portafolio54.guardar(ctx, posiciones) }
                    }
                }
            }
        }
        PlacaAncha43 { Column {
            Etiqueta43("AGREGAR POSICION", TemaAjustesCore.naranja, 13)
            OutlinedTextField(simbolo, { simbolo = it.uppercase() },
                label = { Text("SIMBOLO (BTC, AAPL, SPY, TLT...)") },
                singleLine = true, modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cantidad, { cantidad = it },
                    label = { Text("CANTIDAD") }, singleLine = true,
                    modifier = Modifier.weight(1f).altoMinContorno69(56f))
                OutlinedTextField(precioMedio, { precioMedio = it },
                    label = { Text("PRECIO MEDIO $") }, singleLine = true,
                    modifier = Modifier.weight(1f).altoMinContorno69(56f))
            }
            Spacer(Modifier.height(8.dp))
            Chip43("AGREGAR AL PORTAFOLIO", modifier = Modifier.fillMaxWidth()) {
                val c = cantidad.toDoubleOrNull()
                val p = precioMedio.toDoubleOrNull()
                if (simbolo.isBlank() || c == null || c <= 0 ||
                    p == null || p <= 0) {
                    mensaje = "COMPLETA SIMBOLO, CANTIDAD Y PRECIO MEDIO VALIDOS."
                } else {
                    posiciones = posiciones + Posicion54(simbolo.trim(), c, p)
                    Portafolio54.guardar(ctx, posiciones)
                    simbolo = ""; cantidad = ""; precioMedio = ""
                    mensaje = "POSICION AGREGADA Y GUARDADA EN EL TELEFONO."
                }
            }
            if (mensaje.isNotBlank()) Text(mensaje, color = Verde43,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
        } }
        Boton43("VER DIEZ MERCADOS") { nav.ir("057") }
        Submenu46("051", nav)
    }
}

/** Fase 68: analisis completo de TODO el mercado sin
 *  excepcion. Los botones de activos se reemplazan por
 *  botones con los nombres de los Mercados (mismo diseno
 *  Chip43 de Noticias) acomodados en cuatro columnas.
 *  La tarjeta (antes BTC BAJISTA fija) cambia cada 10
 *  segundos aleatoriamente por todo el mercado con toda su
 *  informacion; tocar un mercado acota la rotacion a ese
 *  mercado y tocarlo otra vez vuelve a todo el mercado. */
@Composable
fun CompletarIA54(state: UiState, vm: CryptoViewModel, nav: Nav43) {
    val todos68 = (Mercados54.lista.flatMap { m ->
        m.activos.map { it to m.titulo } } +
        activos43(state).map { it to "SEGUIDOS" })
        .distinctBy { it.first.simbolo }
    // Cotizaciones reales de los diez mercados sin excepcion.
    LaunchedEffect(Unit) {
        vm.cargarMercado54(Mercados54.lista.flatMap { it.activos })
    }
    var mercado68 by remember { mutableStateOf<String?>(null) }
    val pool68 = todos68
        .filter { mercado68 == null || it.second == mercado68 }
        .filter { state.quotes.containsKey(it.first.id) }
    var orden68 by remember(pool68.map { it.first.id }) {
        mutableStateOf(pool68.shuffled()) }
    var indice68 by remember { mutableStateOf(0) }
    LaunchedEffect(pool68.size, mercado68) {
        while (pool68.size > 1) {
            kotlinx.coroutines.delay(MayusculasCore.rotacionTarjetasMs)
            val siguiente = indice68 + 1
            if (siguiente >= pool68.size) {
                orden68 = pool68.shuffled(); indice68 = 0
            } else indice68 = siguiente
        }
    }
    val actual68 = orden68.getOrNull(
        if (orden68.isEmpty()) 0 else indice68 % orden68.size)
    Etiqueta43("ANALISIS DE SENALES IA COMPLETO", TemaAjustesCore.naranja, 13)
    Text("TODO EL MERCADO SIN EXCEPCION: " + pool68.size +
        " ACTIVOS CON COTIZACION REAL DE " + todos68.size +
        " EN LOS DIEZ MERCADOS" +
        (mercado68?.let { " · SOLO " + it } ?: ""),
        color = Suave43, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Mercados54.lista.chunked(AlturaContornosCore.columnasMercados68)
        .forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                fila.forEach { m ->
                    Chip43(m.titulo, elegido = mercado68 == m.titulo,
                        modifier = Modifier.weight(1f), tamanoSp = 11) {
                        mercado68 =
                            if (mercado68 == m.titulo) null else m.titulo
                        indice68 = 0
                    } }
                repeat(AlturaContornosCore.columnasMercados68 - fila.size) {
                    Spacer(Modifier.weight(1f)) }
            }
        }
    val def = actual68?.first
    if (def != null) {
        val q = state.quotes[def.id]
        val senal = senalIA39(def, q)
        Placa43(Modifier.fillMaxWidth(),
            alTocar = { nav.abrirActivo(def) }) { Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoActivo43(def.simbolo, 48)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(def.simbolo + " · " + (senal?.let {
                        if (it.alcista) "ALCISTA" else "BAJISTA" }
                        ?: "SIN DATO"), color = Crema42, fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(def.nombre.uppercase() + " · " +
                        (actual68?.second ?: "") + " · " +
                        precio43(def, q) + " · " +
                        (q?.let { formatoVariacion(it.variacion24h) }
                            ?: "SIN DATO"), color = Suave43, fontSize = 12.sp)
                }
                Text(senal?.let { it.confianza.toString() + "%" } ?: "N/D",
                    color = Ambar41, fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            if (senal != null) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Dato43("ENTRADA", formatoPrecio(senal.entrada, MayusculasCore.decimales63(senal.entrada)),
                        Modifier.weight(1f))
                    Dato43("OBJETIVO", formatoPrecio(senal.objetivo, MayusculasCore.decimales63(senal.objetivo)),
                        Verde43, Modifier.weight(1f))
                    Dato43("STOP LOSS", formatoPrecio(senal.stopLoss, MayusculasCore.decimales63(senal.stopLoss)),
                        Rojo43, Modifier.weight(1f))
                }
                Text("FUERZA " + senal.fuerzaEtiqueta + " " + senal.fuerza +
                    "/100 · INVALIDACION: CIERRE CONTRA EL STOP LOSS. " +
                    "HIPOTESIS CON EVIDENCIAS, NO RECOMENDACION.",
                    color = Suave43, fontSize = 11.sp)
                val noticias = state.expedientes.count { def.id in it.activos }
                Text("EVIDENCIAS: VARIACION 24 H " +
                    formatoVariacion(senal.variacion24h) + ", TENDENCIA DE " +
                    "LA SERIE REAL Y $noticias EXPEDIENTES DE NOTICIAS " +
                    "RELACIONADOS.",
                    color = Crema42, fontSize = 12.sp)
            } else SinDato43("SIN COTIZACION REAL PARA ANALIZAR " + def.simbolo)
        } }
    } else SinDato43("CARGANDO COTIZACIONES REALES DE TODO EL " +
        "MERCADO. SI NO RESPONDEN SE DECLARA SIN DATO.")
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Chip43("ESCENARIOS", modifier = Modifier.weight(1f)) { nav.ir("026") }
        Chip43("OPORTUNIDADES", modifier = Modifier.weight(1f)) { nav.ir("027") }
        Chip43("EVIDENCIAS", modifier = Modifier.weight(1f)) { nav.ir("025") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Chip43("PORTAFOLIO", modifier = Modifier.weight(1f)) { nav.ir("051") }
        Chip43("VULNERABILIDADES", modifier = Modifier.weight(1f)) { nav.ir("050") }
        Chip43("DIEZ MERCADOS", modifier = Modifier.weight(1f)) { nav.ir("057") }
    }
}
