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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * Fase 183: habilidades de operacion adaptadas de
 * tradermonty/claude-trading-skills (MIT) y
 * SKE-Labs/agent-trading-skills (Apache 2.0), citadas en
 * Acerca de. Codigo propio de FENXI: no se copia codigo de
 * esos repositorios, no son senales ni ejecutan ordenes
 * reales y no votan en el consenso (sin doble voto).
 * Todo se calcula con los datos reales ya cargados en la
 * aplicacion; donde falta una fuente verificada se declara
 * PROXIMAMENTE en rojo pulsable con el motivo, sin inventar.
 */
object Habilidades183 {

    data class Regimen183(
        val amplitudPct: Double?, val tendenciaPct: Double?,
        val techoExposicionPct: Int, val lectura: String)

    fun regimen183(quotes: Map<String, Quote>): Regimen183 {
        val qs = quotes.values.filter { it.precio > 0 }
        if (qs.isEmpty()) return Regimen183(null, null, 0,
            "SIN DATO: todavia no hay cotizaciones reales cargadas.")
        val verdes = qs.count { it.variacion24h > 0 } * 100.0 / qs.size
        val conSerie = qs.filter { it.serie.size >= 10 }
        val tendencia = if (conSerie.isEmpty()) null else
            conSerie.count {
                it.serie.last() >= it.serie.average() } *
                100.0 / conSerie.size
        val base = listOfNotNull(verdes, tendencia).average()
        val techo = when {
            base >= 65 -> 80; base >= 55 -> 65
            base >= 45 -> 50; base >= 35 -> 35
            else -> 20 }
        val lectura = when {
            base >= 65 -> "Regimen alcista amplio: la mayoria " +
                "de activos cargados sube y esta sobre su media."
            base >= 45 -> "Regimen mixto: amplitud dividida, " +
                "exposicion prudente."
            else -> "Regimen defensivo: minoria en verde, " +
                "techo de exposicion bajo." }
        return Regimen183(verdes, tendencia, techo, lectura)
    }

    data class Cartera183(
        val total: Double, val mayorPesoPct: Double?,
        val mayorSimbolo: String?, val rebalanceo: String)

    fun cartera183(posiciones: List<Posicion54>,
                   precios: Map<String, Double>): Cartera183 {
        val filas = posiciones.mapNotNull { p ->
            precios[p.simbolo]?.let { p.simbolo to p.cantidad * it } }
            .filter { it.second > 0 }
        val total = filas.sumOf { it.second }
        if (filas.isEmpty() || total <= 0) return Cartera183(0.0,
            null, null, "SIN DATO: sin posiciones de Portafolio " +
            "con precio real cargado.")
        val mayor = filas.maxByOrNull { it.second }!!
        val igual = 100.0 / filas.size
        val ajustes = filas.joinToString("; ") { (s, v) ->
            val peso = v * 100.0 / total
            "$s ${fmt183(peso)}% (igual ${fmt183(igual)}%, " +
                (if (peso > igual) "recortar " else "anadir ") +
                fmt183(abs(peso - igual)) + " pp)" }
        return Cartera183(total, mayor.second * 100.0 / total,
            mayor.first, ajustes)
    }

    fun swing183(quotes: Map<String, Quote>,
                 techoExposicionPct: Int): List<String> {
        if (techoExposicionPct < 50) return listOf(
            "Bloqueado por regimen: techo de exposicion " +
            "$techoExposicionPct% (<50%), el riesgo no permite " +
            "buscar candidatos swing ahora.")
        return quotes.values.filter {
            it.serie.size >= 20 && it.precio > 0 }
            .map { q ->
                val maximo = q.serie.max()
                val impulso = if (q.serie.first() > 0)
                    (q.serie.last() / q.serie.first() - 1) * 100
                    else 0.0
                val cercania = if (maximo > 0)
                    q.precio * 100.0 / maximo else 0.0
                Triple(q.assetId.uppercase(),
                    impulso + cercania / 10.0,
                    "impulso serie ${fmt183(impulso)}%, " +
                    "${fmt183(cercania)}% de su maximo, " +
                    "variacion 24 h ${fmt183(q.variacion24h)}%")
            }.sortedByDescending { it.second }.take(5)
            .map { "${it.first}: ${it.third}" }
            .ifEmpty { listOf("SIN DATO: series reales " +
                "insuficientes para buscar candidatos.") }
    }

    fun disciplina183(e: EstadoTrading52,
                      techoExposicionPct: Int): List<String> {
        val limiteDia = e.riesgo.capitalTotal *
            e.riesgo.perdidaDiariaPct / 100.0
        val puertas = listOf(
            "Regimen permite operar (techo >= 35%)" to
                (techoExposicionPct >= 35),
            "Kill switch apagado" to !e.killSwitch,
            "Perdida de hoy bajo el limite diario" to
                (e.perdidaHoy < limiteDia),
            "Posiciones abiertas bajo el maximo" to
                (e.posiciones.size < e.riesgo.maxSimultaneas),
            "Dinero real bloqueado (solo papel)" to
                !e.realAutorizado)
        val riesgoUsd = e.riesgo.capitalTotal *
            e.riesgo.riesgoOperacionPct / 100.0
        val tamano = "Tamano por riesgo: arriesgar " +
            "${fmt183(riesgoUsd)} " +
            "(${fmt183(e.riesgo.riesgoOperacionPct)}% de " +
            "${fmt183(e.riesgo.capitalTotal)}); con stop a 2% " +
            "la posicion maxima es ${fmt183(riesgoUsd / 0.02)}, " +
            "con stop a 5% es ${fmt183(riesgoUsd / 0.05)}. " +
            "Sin ejecutar ordenes reales."
        return puertas.map {
            (if (it.second) "PASA · " else "NO PASA · ") +
                it.first } + tamano
    }

    fun memoria183(e: EstadoTrading52): String {
        val r = e.resultados
        if (r.isEmpty()) return "Diario listo pero SIN DATO: " +
            "todavia no hay operaciones papel cerradas " +
            "guardadas; al cerrar la primera empieza el " +
            "postmortem y la revision mensual. Eventos en " +
            "auditoria: ${e.auditoria.size}."
        val ganadoras = r.count { it > 0 }
        val expectativa = r.average()
        val peor = r.min(); val mejor = r.max()
        return "Cerradas: ${r.size}; ganadoras $ganadoras " +
            "(${fmt183(ganadoras * 100.0 / r.size)}%); " +
            "expectativa por operacion ${fmt183(expectativa)}; " +
            "mejor ${fmt183(mejor)}, peor ${fmt183(peor)}; " +
            "realizado total ${fmt183(e.realizado)}; " +
            "comisiones ${fmt183(e.comisiones)}. Postmortem: " +
            "revisar las perdedoras contra su plan antes de " +
            "repetir el setup; revision mensual con estos " +
            "mismos numeros, sin inventar."
    }

    data class Backtest183(val texto: String,
                           val dentroMuestraPct: Double?,
                           val fueraMuestraPct: Double?)

    fun backtest183(serie: List<Double>,
                    costoPctPorOperacion: Double = 0.10):
            Backtest183 {
        val s = serie.filter { it > 0 }
        if (s.size < 40) return Backtest183(
            "SIN DATO: serie real insuficiente (${s.size} " +
            "puntos, minimo 40) para backtest auditado.",
            null, null)
        fun tramo(desde: Int, hasta: Int): Double {
            var capital = 1.0; var dentro = false
            for (i in maxOf(desde, 10) until hasta) {
                val media = s.subList(i - 10, i).average()
                val quiere = s[i] > media
                if (quiere && !dentro) {
                    capital *= 1 - costoPctPorOperacion / 100.0
                    dentro = true
                } else if (!quiere && dentro) {
                    capital *= 1 - costoPctPorOperacion / 100.0
                    dentro = false
                }
                if (dentro && i + 1 < hasta && s[i] > 0)
                    capital *= s[i + 1] / s[i]
            }
            return (capital - 1) * 100.0
        }
        val corte = (s.size * 0.7).toInt()
        val dentro = tramo(0, corte)
        val fuera = tramo(corte, s.size - 1)
        return Backtest183(
            "Hipotesis: estar dentro solo si el precio esta " +
            "sobre su media de 10. Calidad: ${s.size} puntos " +
            "reales de la serie cargada. Costo declarado " +
            "${fmt183(costoPctPorOperacion)}% por entrada y " +
            "salida. Dentro de muestra (70%): " +
            "${fmt183(dentro)}%. Fuera de muestra (30% final, " +
            "auditoria): ${fmt183(fuera)}%. Si fuera de " +
            "muestra no acompana, la hipotesis no se da por " +
            "buena aunque dentro brille.",
            dentro, fuera)
    }

    fun ict183(velas: List<Vela>): String {
        val v = velas.filter { it.maximo >= it.minimo &&
            it.cierre > 0 }
        if (v.size < 12) return "SIN DATO: velas reales " +
            "insuficientes (${v.size}, minimo 12) para ICT."
        var fvg = "sin hueco de valor justo reciente"
        for (i in v.size - 1 downTo 2) {
            if (v[i].minimo > v[i - 2].maximo) {
                fvg = "hueco de valor justo alcista entre " +
                    "${fmt183(v[i - 2].maximo)} y " +
                    "${fmt183(v[i].minimo)}"; break }
            if (v[i].maximo < v[i - 2].minimo) {
                fvg = "hueco de valor justo bajista entre " +
                    "${fmt183(v[i].maximo)} y " +
                    "${fmt183(v[i - 2].minimo)}"; break }
        }
        val bloque = v.dropLast(6).lastOrNull {
            it.cierre < it.apertura }
        val maximo = v.maxOf { it.maximo }
        val minimo = v.minOf { it.minimo }
        val precio = v.last().cierre
        val posicion = if (maximo > minimo)
            (precio - minimo) * 100.0 / (maximo - minimo) else 50.0
        val liquidezArriba = v.count {
            abs(it.maximo - maximo) / maximo < 0.002 }
        return "Bloque de ordenes: ultima vela bajista " +
            "antes del impulso en " +
            (bloque?.let { fmt183(it.maximo) } ?: "SIN DATO") +
            "; $fvg; liquidez sobre maximos iguales: " +
            "$liquidezArriba toques cerca de ${fmt183(maximo)}; " +
            "precio en ${fmt183(posicion)}% del rango (" +
            (if (posicion >= 50) "zona prima" else
                "zona descuento") + "). Complementa mini " +
            "botones y mapa de calor, sin votar en consenso."
    }

    fun patrones183(serie: List<Double>): String {
        val s = serie.filter { it > 0 }
        if (s.size < 30) return "SIN DATO: serie real " +
            "insuficiente (${s.size}, minimo 30) para patrones."
        val tercio = s.size / 3
        val m1 = s.subList(0, tercio).max()
        val m2 = s.subList(tercio, 2 * tercio).max()
        val m3 = s.subList(2 * tercio, s.size).max()
        val l1 = s.subList(0, tercio).min()
        val l3 = s.subList(2 * tercio, s.size).min()
        val hombros = m2 > m1 && m2 > m3 &&
            abs(m1 - m3) / m2 < 0.05
        val triangulo = m3 < m1 && l3 > l1
        val impulso = (s[tercio] / s.first() - 1) * 100
        val bandera = impulso > 5 &&
            abs(s.last() / s[2 * tercio] - 1) < 0.03
        fun si(b: Boolean) = if (b) "detectado" else "no detectado"
        return "Hombro-cabeza-hombro: ${si(hombros)} " +
            "(maximos por tercio ${fmt183(m1)} / " +
            "${fmt183(m2)} / ${fmt183(m3)}). Triangulo: " +
            "${si(triangulo)} (maximos bajando y minimos " +
            "subiendo). Bandera: ${si(bandera)} (impulso " +
            "inicial ${fmt183(impulso)}% y consolidacion " +
            "final). Detectado no es certeza: es hipotesis " +
            "con la serie real cargada."
    }

    fun dayTrading183(quotes: Map<String, Quote>): String {
        val conHora = quotes.values.filter {
            it.variacion1h != null }
        if (conHora.isEmpty()) return "SIN DATO: la fuente " +
            "todavia no dio variacion de 1 h real de ningun " +
            "activo cargado; scalping y momentum intradia " +
            "esperan ese dato, no se inventa."
        val ordenados = conHora.sortedByDescending {
            abs(it.variacion1h!!) }.take(5)
        return ordenados.joinToString("; ") {
            "${it.assetId.uppercase()} 1 h " +
            "${fmt183(it.variacion1h!!)}%" +
            (it.volumenRatio?.let { r ->
                ", volumen x${fmt183(r)}" } ?: "") } +
            ". Rupturas y scalping solo con temporalidades " +
            "reales de la grafica y puerta de disciplina " +
            "pasada; sin ordenes reales."
    }

    fun fundamental183(eventos: List<EventoMacro>,
                       noticias: List<NewsItem>,
                       ahora: Long): String {
        val proximos = eventos.filter { it.instanteEn >= ahora }
            .sortedBy { it.instanteEn }.take(3)
        val alcistas = noticias.count { n ->
            listOf("sube", "alza", "record", "gana")
                .any { it in n.titulo.lowercase() } }
        val bajistas = noticias.count { n ->
            listOf("cae", "baja", "perdida", "riesgo")
                .any { it in n.titulo.lowercase() } }
        val cal = if (proximos.isEmpty())
            "calendario economico SIN DATO cargado todavia"
            else proximos.joinToString("; ") {
                "${it.organismo}: ${it.titulo}" }
        return "Calendario: $cal. Sentimiento por titulares " +
            "cargados (conteo declarado, no certeza): " +
            "$alcistas alcistas y $bajistas bajistas de " +
            "${noticias.size} noticias. Ganancias por " +
            "empresa: PROXIMAMENTE, falta fuente de " +
            "calendario de ganancias sin clave verificada."
    }

    fun cripto183(precioBtc: Double?): String {
        val dca = precioBtc?.takeIf { it > 0 }?.let {
            "DCA: 100 al mes a precio real ${fmt183(it)} " +
            "compra ${fmt183(100.0 / it)} BTC al mes; en 12 " +
            "meses serian ${fmt183(1200.0 / it)} BTC si el " +
            "precio no cambiara (no es promesa)." }
            ?: "DCA SIN DATO: precio real de BTC no cargado."
        return "$dca Tasas de financiacion: ya se consultan " +
            "en fuentes externas (Deribit, OKX, Hyperliquid " +
            "sin clave) y se muestran en su apartado, sin " +
            "duplicar peticiones aqui. Analisis en cadena: " +
            "PROXIMAMENTE, falta fuente en cadena sin clave " +
            "verificada en la aplicacion; ballenas publicas " +
            "ya se muestran en Ballenas."
    }

    fun fmt183(x: Double): String =
        if (abs(x) >= 1000) "%,.0f".format(x)
        else "%.2f".format(x)
}

@Composable
fun PanelHabilidades183(state: UiState, e: EstadoTrading52) {
    val ctx = LocalContext.current
    var motivoAbierto by remember { mutableStateOf<String?>(null) }
    val regimen = remember(state.quotes) {
        Habilidades183.regimen183(state.quotes) }
    val precios = remember(state.quotes) {
        ACTIVOS.mapNotNull { d -> state.quotes[d.id]?.let {
            d.simbolo to it.precio } }.toMap() }
    val cartera = remember(state.quotes) {
        Habilidades183.cartera183(Portafolio54.leer(ctx), precios) }
    val serieBtc = state.quotes["btc"]?.serie ?: emptyList()
    val velasBtc = state.quotes["btc"]?.velas ?: emptyList()

    Etiqueta43("HABILIDADES DE OPERACIÓN 183", Ambar41, 13)
    Text("Adaptadas de tradermonty (MIT) y SKE-Labs " +
        "(Apache 2.0), citadas en Acerca de. No son " +
        "señales, no ejecutan órdenes reales y no votan " +
        "en el consenso.", color = Suave43, fontSize = 12.sp)

    val filas: List<Triple<String, String, String?>> = listOf(
        Triple("1 · RÉGIMEN DE MERCADO Y EXPOSICIÓN",
            "Amplitud 24 h: " +
            (regimen.amplitudPct?.let {
                Habilidades183.fmt183(it) + "% en verde" }
                ?: "SIN DATO") + "; tendencia sobre media: " +
            (regimen.tendenciaPct?.let {
                Habilidades183.fmt183(it) + "%" } ?: "SIN DATO") +
            "; techo de exposición " +
            "${regimen.techoExposicionPct}%. " + regimen.lectura +
            " Complementa miedo/codicia y consenso sin duplicar.",
            null),
        Triple("2 · CARTERA, DIVIDENDOS Y ETF",
            "Valor Portafolio con precio real: " +
            Habilidades183.fmt183(cartera.total) +
            (cartera.mayorSimbolo?.let { "; mayor peso $it " +
                Habilidades183.fmt183(cartera.mayorPesoPct ?: 0.0) +
                "%" } ?: "") + ". Rebalanceo: " +
            cartera.rebalanceo,
            "PRÓXIMAMENTE dividendos y datos de ETF: falta " +
            "fuente de dividendos sin clave verificada; " +
            "algunas fuentes de los repositorios piden API " +
            "pagada y eso se declara antes de usarlas."),
        Triple("3 · OPORTUNIDADES SWING Y BUSCADORES",
            Habilidades183.swing183(state.quotes,
                regimen.techoExposicionPct).joinToString("\n"),
            null),
        Triple("4 · PLAN DE OPERACIÓN Y DISCIPLINA",
            Habilidades183.disciplina183(e,
                regimen.techoExposicionPct).joinToString("\n"),
            null),
        Triple("5 · MEMORIA DE OPERACIONES Y APRENDIZAJE",
            Habilidades183.memoria183(e), null),
        Triple("6 · INVESTIGACIÓN Y BACKTEST AUDITADO",
            Habilidades183.backtest183(serieBtc).texto, null),
        Triple("7 · ICT DINERO INTELIGENTE",
            Habilidades183.ict183(velasBtc), null),
        Triple("8 · PATRONES DE GRÁFICA",
            Habilidades183.patrones183(serieBtc), null),
        Triple("9 · DAY TRADING",
            Habilidades183.dayTrading183(state.quotes), null),
        Triple("10 · FUNDAMENTAL Y CALENDARIO",
            Habilidades183.fundamental183(state.eventosMacro,
                state.news, System.currentTimeMillis()),
            "PRÓXIMAMENTE calendario de ganancias por " +
            "empresa: falta fuente sin clave verificada."),
        Triple("11 · CRIPTO ESPECÍFICO",
            Habilidades183.cripto183(
                state.quotes["btc"]?.precio),
            "PRÓXIMAMENTE análisis en cadena: falta fuente " +
            "en cadena sin clave verificada en la aplicación."),
        Triple("12 · LICENCIAS Y LÍMITES",
            "tradermonty/claude-trading-skills MIT y " +
            "SKE-Labs/agent-trading-skills Apache 2.0: se " +
            "adapta la idea citando licencia en Acerca de, " +
            "con código propio. No son señales ni ejecutan " +
            "órdenes; algunos skills piden API pagada y eso " +
            "se declara antes, nunca se cobra en silencio.",
            null),
        Triple("13 · CITAR LICENCIAS EN ACERCA DE",
            "Las dos licencias con enlaces a los repositorios " +
            "están en Ajustes, apartado Acerca de, junto a " +
            "las demás licencias de la aplicación.", null)
    )
    filas.forEach { (titulo, cuerpo, proximamente) ->
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(titulo, color = Crema42, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold)
            Text(cuerpo, color = Suave43, fontSize = 12.sp)
            if (proximamente != null) {
                Chip43("PRÓXIMAMENTE", color = Rojo43,
                    modifier = Modifier.fillMaxWidth()) {
                    motivoAbierto = if (motivoAbierto == titulo)
                        null else titulo }
                if (motivoAbierto == titulo) Text(proximamente,
                    color = Rojo43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
        } }
    }
}
