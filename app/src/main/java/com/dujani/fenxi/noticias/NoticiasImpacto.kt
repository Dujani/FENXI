// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.ajustes.MayusculasCore
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.runtime.Composable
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
import com.dujani.fenxi.diseno.Chip43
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
import com.dujani.fenxi.diseno.hora43
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.Patrones116
import com.dujani.fenxi.nucleo.formatoPrecio
import com.dujani.fenxi.nucleo.formatoVariacion
import com.dujani.fenxi.Tarjeta

/**
 * Fase 92: Noticias con el diseno de la imagen de impacto de
 * Dujani. La primera noticia es la de mayor impacto (no solo
 * la mas reciente), mas grande, con impacto sobre 10, barra
 * de semaforo segmentada y correlacion noticia-precio; las
 * demas van ordenadas de mayor a menor impacto con la misma
 * organizacion: activo/hora, titular, PUBLICO/DECLARA,
 * impacto/correlacion y abajo activo/hora/verificacion.
 * Colores de su imagen: verde positivo confirmado, amarillo
 * o naranja medio/atencion, rojo alto/riesgo/no verificada.
 * Sin dato real no se inventa: variacion y correlacion solo
 * aparecen con cotizacion o reaccion medida de la fuente.
 */
object NoticiasImpacto92 {
    // Fase 94: temas que mueven mercado. Cada grupo que
    // aparece en titular o resumen suma impacto propio de
    // la noticia, aunque el precio aun no se haya movido:
    // la noticia prioritaria no espera a la explosion.
    private val TEMAS_MUEVEN_MERCADO: List<List<String>> = listOf(
        // Regulacion / gobierno / legal
        listOf("regulacion", "regulation", "sec", "cftc",
            "demanda", "lawsuit", "sancion", "multa", "ley",
            "congreso", "senado", "gobierno", "government",
            "arancel", "tariff", "decreto", "prohibicion", "ban"),
        // Adopcion / uso real
        listOf("adopcion", "adoption", "adopta", "adopt",
            "acepta", "accepts", "pagos", "payments",
            "integracion", "integration", "alianza",
            "partnership", "acuerdo", "deal"),
        // ETF / flujos / institucional
        listOf("etf", "flujos", "inflows", "outflows",
            "blackrock", "fidelity", "institucional",
            "institutional", "tesoreria", "treasury",
            "reserva estrategica", "strategic reserve"),
        // Ballenas / movimientos grandes
        listOf("ballena", "ballenas", "whale", "whales",
            "millones", "million", "billion", "mil millones"),
        // Seguridad / hack / quiebra
        listOf("hack", "hackeo", "exploit", "robo", "stolen",
            "mt. gox", "mt gox", "arkham", "lookonchain",
            "vulneracion", "breach", "quiebra", "bankruptcy",
            "fraude", "fraud", "ataque", "attack"),
        // Empresas grandes / tecnologia que afecta al activo
        listOf("anthropic", "claude", "openai", "chatgpt",
            "nvidia", "apple", "microsoft", "google",
            "alphabet", "meta", "tesla", "amazon", "coinbase",
            "binance", "kraken", "microstrategy", "strategy",
            "inteligencia artificial", "artificial intelligence",
            "post-quantum", "post quantum", "postcuantico",
            "cuantico", "quantum", "chip", "semiconductor"),
        // Macro / bancos centrales
        listOf("reserva federal", "federal reserve", "fomc",
            "banxico", "banco central", "central bank",
            "inflacion", "inflation", "tasas de interes",
            "interest rate", "empleo", "jobs", "pib", "gdp",
            "recesion", "recession"),
        // Fase 242: pandemias/brotes pais o mundial
        listOf("pandemia", "pandemic", "covid",
            "coronavirus", "brote", "outbreak",
            "epidemia", "epidemic",
            "emergencia sanitaria",
            "health emergency", "cuarentena",
            "quarantine", "confinamiento",
            "lockdown", "gripe aviar", "ebola",
            "mpox"),
        // Hecho nuevo del activo: lanzamiento, actualizacion,
        // listado, resultados
        listOf("lanza", "lanzamiento", "launch", "launches",
            "actualizacion", "upgrade", "mainnet", "listado",
            "listing", "resultados", "earnings", "ingresos",
            "revenue", "guia", "guidance", "anuncia",
            "announces", "publica", "publishes", "presenta")
    )

    private val FUENTES_CONOCIDAS = listOf(
        "the block", "coindesk", "cointelegraph", "decrypt",
        "reuters", "bloomberg", "bbc", "el economista",
        "el pais", "investing", "the guardian", "techcrunch",
        "ars technica", "reserva federal", "bce", "sec",
        "cftc", "anthropic oficial", "openai oficial",
        "google oficial", "microsoft oficial", "apple oficial",
        "nvidia oficial", "netflix oficial",
        "jpmorganchase oficial")

    /**
     * Impacto 0..10 con un decimal, fase 94: impacto PROPIO
     * de la noticia primero (activo afectado, importancia
     * del hecho, fuente, quien declara, novedad,
     * confirmacion de varias fuentes y temas que mueven
     * mercado: regulacion, adopcion, ETF, ballenas,
     * seguridad, empresas grandes y tecnologia). La
     * reaccion del precio solo CONFIRMA y suma; nunca es
     * requisito ni baja una noticia importante porque el
     * precio aun no se movio en ese instante.
     */
    // Fase 116: resultados de impacto reutilizados con
    // cache acotada; la clave incluye hora para que la
    // novedad se recalcule al pasar el tiempo.
    private val cacheImpacto116 =
        java.util.concurrent.ConcurrentHashMap<String, Double>()

    fun impacto10(e: Expediente,
                  variacionConfirmacion: Double? = null): Double {
        val clave = e.id + "|" + e.items.size + "|" +
            e.ultimaPublicacionEn + "|" + e.estado + "|" +
            (variacionConfirmacion?.let {
                kotlin.math.round(it * 10) } ?: "sin") + "|" +
            (System.currentTimeMillis() / 15_000L)
        cacheImpacto116[clave]?.let { return it }
        val resultado = impacto10SinCache116(
            e, variacionConfirmacion)
        if (cacheImpacto116.size > 300) cacheImpacto116.clear()
        cacheImpacto116[clave] = resultado
        return resultado
    }

    /** Fase 224: impacto base propio 0..10 sin
     *  antiguedad ni confirmacion de precio. */
    fun impactoBase224(e: Expediente): Double {
        val af = NoticiasUniversalesCore.afectados(e)
        val puntos = af.maxOfOrNull { it.puntos } ?: 0
        var base = minOf(puntos, 8) * 4
        val texto = sinAcentos(e.titulo + " " +
            e.items.joinToString(" ") {
                it.tituloMostrado + " " + it.resumenMostrado })
        val temas = TEMAS_MUEVEN_MERCADO.count { grupo ->
            // Fase 116: temas sin compilar patron por palabra.
            Patrones116.contieneAlguna(texto, grupo) }
        base += minOf(temas, 4) * 6
        base += when (e.clasificacion.acontecimiento) {
            TipoAcontecimiento.HACK_SEGURIDAD -> 14
            TipoAcontecimiento.REGULACION -> 14
            TipoAcontecimiento.ETF_FLUJOS -> 12
            TipoAcontecimiento.MACRO -> 12
            TipoAcontecimiento.RESULTADOS_GUIA -> 10
            TipoAcontecimiento.COMUNICADO -> 8
            TipoAcontecimiento.DECLARACION -> 6
            TipoAcontecimiento.OTRO -> 0
        }
        base += when (e.clasificacion.actor) {
            TipoActor.BANCO_CENTRAL, TipoActor.REGULADOR,
            TipoActor.PRESIDENTE_GOBIERNO -> 10
            TipoActor.EMPRESA, TipoActor.CEO_EMPRESARIO -> 7
            TipoActor.ANALISTA -> 3
            else -> 0
        }
        if (!e.clasificacion.quien.isNullOrBlank()) base += 5
        if (e.hayPrimaria) base += 10
        base += when {
            e.fuentes.size >= 3 -> 12
            e.fuentes.size == 2 -> 8
            e.fuentes.size == 1 -> 4
            else -> 0
        }
        if (e.fuentes.any { f ->
                FUENTES_CONOCIDAS.any {
                    sinAcentos(f).contains(it) } }) base += 6
        base += when (e.estado) {
            EstadoVerificacion.CONFIRMADA -> 12
            EstadoVerificacion.PARCIAL -> 7
            EstadoVerificacion.EN_DESARROLLO -> 4
            EstadoVerificacion.NO_VERIFICADA -> 0
            EstadoVerificacion.DESMENTIDA -> -20
        }
        // Fase 224 agregado NVDA: fuera las bandas
        // de antiguedad y el tope que clavaba lo
        // viejo en 0.5. La base es el impacto
        // propio sin edad (republicada sigue
        // bajando) y el impacto vivo sale del
        // continuo op 24 por fecha y hora reales:
        // lo viejo de NVDA y demas baja de verdad
        // sin suelo, y la reaccion del precio solo
        // confirma dentro del continuo.
        if (e.republicada) base -= 10
        // Novedad reciente (fecha217): hecho de hoy
        // sube; lo viejo no suma y el continuo op24
        // lo baja de verdad (decaimiento duro sin
        // suelo, impacto histórico no manda arriba).
        val edadMs224 = System.currentTimeMillis() -
            e.ultimaPublicacionEn
        base += when {
            e.republicada -> 0
            edadMs224 in 0..(2 * 3_600_000L) -> 8
            edadMs224 in 0..(6 * 3_600_000L) -> 5
            edadMs224 in 0..(24 * 3_600_000L) -> 2
            else -> 0
        }
        return base.coerceIn(0, 100) / 10.0
    }

    private fun impacto10SinCache116(
        e: Expediente,
        variacionConfirmacion: Double? = null): Double =
        kotlin.math.round(
            impactoContinuoExpediente224(
                e, impactoBase224(e),
                variacionConfirmacion) * 10) / 10.0

    /** Fase 224: impacto vivo continuo sin
     *  redondear de un expediente (op 24), para
     *  ordenar la lista mezclada de Noticias. */
    fun impactoContinuoExpediente224(
        e: Expediente,
        base10: Double? = null,
        variacionConfirmacion: Double? = null,
        volumenRatio: Double? = null,
        ahoraMs: Long = System.currentTimeMillis()):
        Double {
        val base = base10 ?: impactoBase224(e)
        return impactoContinuo224(base,
            e.ultimaPublicacionEn.takeIf { it > 0 },
            variacionConfirmacion, volumenRatio,
            ahoraMs)
    }

    fun textoImpacto(e: Expediente,
                     variacionConfirmacion: Double? = null): String =
        String.format(Locale.US, "%.1f / 10",
            impacto10(e, variacionConfirmacion))

    /** Semaforo de la imagen: VERDE, AMARILLO o ROJO. */
    fun semaforo(e: Expediente): String {
        val af = NoticiasUniversalesCore.afectados(e)
        return when {
            e.tono == "Positivo" &&
                e.estado == EstadoVerificacion.CONFIRMADA -> "VERDE"
            af.firstOrNull()?.semaforo == "ROJO" ||
                impacto10(e) >= 7.0 -> "ROJO"
            else -> "AMARILLO"
        }
    }

    /**
     * Correlacion noticia-precio por la reaccion medida tras
     * la noticia (o la variacion 24 h real si no hay serie
     * para medir reaccion). Sin dato: null, no se inventa.
     */
    fun correlacion(reaccion: Double?,
                    variacion24h: Double?): Pair<String, Float>? {
        val magnitud = abs(reaccion ?: variacion24h ?: return null)
        return when {
            magnitud >= 5.0 -> "ALTA" to 0.9f
            magnitud >= 2.0 -> "MEDIA-ALTA" to 0.65f
            magnitud >= 0.8 -> "MEDIA" to 0.45f
            magnitud >= 0.25 -> "BAJA" to 0.25f
            else -> "MUY BAJA" to 0.1f
        }
    }

    /**
     * Mayor impacto primero; a igual impacto, mas reciente.
     * [variaciones] es variacion 24 h real por id de activo
     * y solo confirma: una noticia importante sin movimiento
     * de precio todavia no baja por eso.
     */
    fun ordenadas(lista: List<Expediente>,
                  variaciones: Map<String, Double> =
                      emptyMap()): List<Expediente> {
        // Fase 162: orden estricto por impacto vivo con
        // decimales, una sola lista mezclada bajando
        // 9.0, 7.1, 7.0, 6.9... sin grupos fijados de
        // confirmadas, guardadas, relevantes ni bloque
        // SEC/Congreso rompiendo el orden (antes el
        // grupo mandaba y salian 6.5/6.8 antes que
        // 7.0/9.0). El impacto se recalcula cada 15
        // segundos con precio/volumen ya descargados,
        // fuentes que confirman y antiguedad: si una
        // 9.0 ya paso baja sola a su nuevo lugar sin
        // borrarse, y una nueva mayor sube. A igual
        // impacto, mas reciente primero.
        // Fase 224 agregado: orden por impacto
        // vivo CONTINUO op 24 sin redondear (lo
        // viejo baja de verdad, sin clavarse en
        // 0.5), despues fecha/hora reales de
        // publicacion y despues relevancia op 12
        // en lote (impacto base, edad, fuentes y
        // afectados) como desempate final.
        val ahora224 = System.currentTimeMillis()
        val bases224 = lista.map { impactoBase224(it) }
        val relevancia224 = RelevanciaNoticias114
            .puntuaciones224(
                bases224,
                lista.map { e ->
                    if (e.ultimaPublicacionEn > 0)
                        maxOf(0.0, (ahora224 -
                            e.ultimaPublicacionEn) /
                            3_600_000.0)
                    else 24.0 * 365 },
                lista.map { it.fuentes.size },
                lista.map {
                    NoticiasUniversalesCore
                        .afectados(it).size })
        return lista.mapIndexed { i, e ->
            val principal = NoticiasUniversalesCore
                .afectados(e).firstOrNull()
            val variacion = principal?.def?.id
                ?.let { variaciones[it] }
            Triple(e,
                impactoContinuoExpediente224(
                    e, bases224[i], variacion,
                    ahoraMs = ahora224),
                relevancia224.getOrNull(i) ?: 0.0)
        }.sortedWith(
            compareByDescending<Triple<Expediente,
                Double, Double>> { it.second }
                .thenByDescending {
                    it.first.ultimaPublicacionEn }
                .thenByDescending { it.third })
            .map { it.first }
    }

    /** Fase 186: una sola lista mezclada de Noticias
     *  (titulares, SEC 8-K, XBRL y Congreso) ordenada
     *  de mayor a menor impacto vivo; a igual impacto,
     *  mas reciente primero. Sin bandas ni bloques:
     *  2.2 va arriba y 0.5 abajo, nunca al reves. */
    fun <T> ordenarPorImpacto186(items: List<T>,
            impacto: (T) -> Double,
            fecha: (T) -> Long): List<T> =
        items.sortedWith(
            compareByDescending<T> { impacto(it) }
                .thenByDescending { fecha(it) })

    /** Fase 224 agregado: sin tarjetas historicas
     *  fijas ni repetidas en Noticias. Sobre la
     *  lista YA ordenada global se deduplica por
     *  documento oficial, por titular+activo+dia
     *  y por similitud de titular (texto op 12 en
     *  lote, primera contra las ya conservadas
     *  del mismo activo dentro de 72 h, umbral
     *  0.85), conservando la de mayor impacto y,
     *  a igual hecho, la que trae documento
     *  oficial. No se borra informacion: el
     *  expediente ya agrupa sus fuentes y el
     *  historial XBRL queda en el detalle. */
    fun deduplicarTarjetas224(
        tarjetas: List<TarjetaOficial186>):
        List<TarjetaOficial186> {
        val conservadas = ArrayList<TarjetaOficial186>()
        val documentos = HashSet<String>()
        val titulares = HashSet<String>()
        for (t in tarjetas) {
            val doc = t.documento224.trim().lowercase()
            if (doc.isNotBlank() &&
                !documentos.add(doc)) continue
            val titularNorm = sinAcentos(t.titular224)
                .replace(Regex("[^a-z0-9]+"), " ")
                .trim()
            val claveTitular = titularNorm + "|" +
                t.activo224.uppercase() + "|" +
                (t.fechaMs / 86_400_000L)
            if (titularNorm.isNotBlank() &&
                !titulares.add(claveTitular)) continue
            val parecidas = conservadas.filter { c ->
                c.activo224.equals(t.activo224, true) &&
                    t.activo224.isNotBlank() &&
                    c.titular224.isNotBlank() &&
                    t.titular224.isNotBlank() &&
                    kotlin.math.abs(c.fechaMs -
                        t.fechaMs) <= 72 * 3_600_000L }
            val esRepetida = if (parecidas.isEmpty())
                false else {
                val sims = com.dujani.fenxi.nucleo
                    .Motor224.texto(12,
                        (listOf(t.titular224) +
                            parecidas.map {
                                it.titular224 })
                            .toTypedArray())
                sims.any { it >= 0.85 } }
            if (esRepetida) {
                // Si la repetida trae documento y la
                // conservada no, se queda la oficial
                // en su lugar sin mover el orden.
                if (doc.isNotBlank()) {
                    val idx = conservadas.indexOfFirst {
                        it in parecidas &&
                            it.documento224.isBlank() }
                    if (idx >= 0) conservadas[idx] = t
                }
                continue
            }
            conservadas += t
        }
        return conservadas
    }
}

private fun colorSemaforo92(e: Expediente): Color =
    when (NoticiasImpacto92.semaforo(e)) {
        "VERDE" -> Verde43
        "ROJO" -> Rojo43
        else -> Ambar41
    }

/** Barra de semaforo segmentada de la imagen (10 segmentos). */
@Composable
fun BarraSemaforo92(fraccion: Float, color: Color,
                    modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val encendidos = (fraccion.coerceIn(0f, 1f) * 10).toInt()
            .coerceIn(0, 10)
        repeat(10) { i ->
            Box(Modifier.weight(1f).height(9.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (i < encendidos) color
                    else color.copy(alpha = 0.18f))
                .border(0.5.dp, Color.Black.copy(alpha = 0.45f),
                    RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
private fun PublicoDeclara92(e: Expediente) {
    // Ancho fijo suficiente: PUBLICO, fuente y DECLARA en
    // horizontal, nunca letra a letra en vertical.
    Column(horizontalAlignment = Alignment.End,
        modifier = Modifier.width(116.dp)) {
        Text("PUBLICÓ:", color = Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
            maxLines = 1, softWrap = false,
            modifier = Modifier.fillMaxWidth())
        Text(e.fuentes.joinToString(" · ").ifBlank { "SIN FUENTE" }
            .uppercase(), color = Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth())
        e.clasificacion.quien?.takeIf { it.isNotBlank() }?.let { quien ->
            Text("DECLARA: " + quien.uppercase(), color = Cobre41,
                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth())
        }
    }
}

/**
 * Tarjeta de noticia fase 92, mismo diseno, informacion,
 * organizacion, colores y barras de semaforo de la imagen
 * de impacto. [destacada] es la primera, mas grande.
 */
@Composable
fun TarjetaNoticiaImpacto92(e: Expediente, state: UiState,
                            destacada: Boolean,
                            alTocar: () -> Unit) {
    val af = NoticiasUniversalesCore.afectados(e)
    val principal = af.firstOrNull()
    val simbolo = principal?.simbolo ?: "SIN MERCADO CLARO"
    val color = colorSemaforo92(e)
    val quote = principal?.def?.let { state.quotes[it.id] }
    // Fase 94: impacto propio primero; la variacion real
    // del activo principal solo confirma y suma.
    val impacto = NoticiasImpacto92.impacto10(e,
        quote?.variacion24h)
    val reaccion = reaccionDeExpediente(state, e)
    val correlacion = NoticiasImpacto92.correlacion(
        reaccion, quote?.variacion24h)
    val hora = hora43(e.ultimaPublicacionEn) + " CDMX"
    // Fase 217: fecha arriba junto al activo y hora
    // abajo, sin repetir la hora dos veces.
    val fecha217 = java.text.SimpleDateFormat(
        "dd/MM/yyyy", Locale.US)
        .format(java.util.Date(e.ultimaPublicacionEn))
    Placa43(Modifier.fillMaxWidth(), acento = color,
        alTocar = alTocar) { Column {
        // Arriba: punto, activo y hora; derecha impacto.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape)
                .background(color))
            Spacer(Modifier.width(6.dp))
            Text("$simbolo · $fecha217", color = color,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            if (destacada) {
                Box(Modifier.clip(RoundedCornerShape(6.dp))
                    .background(if (impacto >= 7.0) Rojo43
                        else Ambar41)
                    .padding(horizontal = 8.dp, vertical = 3.dp)) {
                    Text(if (impacto >= 7.0) "🔥 IMPACTO ALTO"
                        else "IMPACTO " +
                            NoticiasImpacto92.textoImpacto(e, quote?.variacion24h),
                        color = Color.White, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                }
            } else {
                // Fase 240: numeros a la izquierda de
                // la barra roja de cuadritos.
                Text(NoticiasImpacto92.textoImpacto(e, quote?.variacion24h),
                    color = Ambar41, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, softWrap = false)
                Spacer(Modifier.width(6.dp))
                BarraSemaforo92((impacto / 10).toFloat(), color,
                    Modifier.width(86.dp))
            }
        }
        Spacer(Modifier.height(7.dp))
        // Fase 242: etiqueta pandemia/brote con
        // impacto en mercados y sectores.
        Pandemias242.etiqueta242(e.titulo + " " +
            e.items.joinToString(" ") {
                it.titulo + " " + it.resumen })
            ?.let { Text(it, color = Rojo43,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold) }
        // Fase 93: titular y descripcion en horizontal con
        // ancho completo (antes icono + titular + variacion
        // + PUBLICO en una fila apretaban el titular y el
        // texto bajaba palabra por palabra en vertical).
        // Icono y titular arriba; debajo variacion, mini
        // grafica y PUBLICO/DECLARA, sin quitar informacion.
        Row(verticalAlignment = Alignment.Top) {
            if (principal != null) {
                IconoActivo43(principal.simbolo,
                    TAMANO_ICONO_MERCADO103)
            } else {
                IconoDiseno49(Icons.Filled.Newspaper,
                    TAMANO_ICONO_MERCADO103)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                // Fase 236: titular del item actual
                // traducido al idioma de Ajustes, no
                // el congelado al agrupar.
                Text((e.items.firstOrNull { it.primaria }
                    ?: e.items.firstOrNull())
                    ?.tituloMostrado?.uppercase()
                    ?: e.titulo.uppercase(),
                    color = Crema42,
                    fontSize = if (destacada) 17.sp else 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = if (destacada) 21.sp else 19.sp,
                    modifier = Modifier.fillMaxWidth())
                // Fase 236: clasificacion IA de esta
                // noticia pintada en su tarjeta (antes
                // solo el banner con el conteo).
                e.items.firstNotNullOfOrNull { item ->
                    state.clasificacionNoticiasIa217[
                        item.enlace] }?.let { clasif236 ->
                    Text("CLASIFICACIÓN IA: " +
                        clasif236,
                        color = Verde43,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()) }
                if (destacada) {
                    e.items.firstOrNull()?.resumenMostrado
                        ?.takeIf { it.isNotBlank() }?.let { resumen ->
                            Text(resumen, color = Suave43,
                                fontSize = 12.sp, maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth())
                        }
                    if (af.size > 1) Text("TAMBIÉN AFECTA: " +
                        af.drop(1).joinToString(", ") { it.simbolo },
                        color = Ambar41, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
        // Fase 96: publicacion oficial de la empresa:
        // empresa, pais y activo que mas afecta.
        e.items.firstOrNull { it.empresa.isNotBlank() }?.let { of ->
            Text("OFICIAL · " + of.empresa.uppercase() +
                if (of.pais.isNotBlank())
                    " · " + of.pais.uppercase() else "",
                color = Verde43, fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold, maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Top) {
            // Fase 96: mini grafica de velas reales con su
            // variacion en TODAS las tarjetas, igual que la
            // primera, mismo lugar y tamano, sin quitar
            // impacto, correlacion, publico, declara, tono
            // ni fuentes. Sin serie real se declara, no se
            // inventan velas.
            Column(horizontalAlignment = Alignment.Start,
                modifier = Modifier.width(132.dp)) {
                if (quote != null) {
                    Text(formatoVariacion(quote.variacion24h),
                        color = if (quote.variacion24h >= 0)
                            Verde43 else Rojo43,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false)
                    val serie96 = quote.serie.ifEmpty {
                        quote.velas.map { it.cierre } }
                    if (serie96.size >= 2) {
                        Spark43(serie96, quote.variacion24h >= 0,
                            Modifier.fillMaxWidth(),
                            precioActual = quote.precio)
                    } else {
                        Text("SIN SERIE REAL TODAVÍA",
                            color = Rojo43, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false)
                    }
                    Text("$simbolo / USD · 24H", color = Suave43,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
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
                    Text("$simbolo / USD · 24H", color = Suave43,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, softWrap = false)
                }
            }
            Spacer(Modifier.weight(1f))
            PublicoDeclara92(e)
        }
        Spacer(Modifier.height(7.dp))
        // Impacto y correlacion con barras de semaforo.
        if (destacada) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("IMPACTO", color = Suave43, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold)
                    Text(NoticiasImpacto92.textoImpacto(e, quote?.variacion24h),
                        color = color, fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold)
                    BarraSemaforo92((impacto / 10).toFloat(), color,
                        Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f)) {
                    Text("CORRELACIÓN NOTICIA-PRECIO",
                        color = Suave43, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis)
                    Text(correlacion?.first
                        ?: "SIN DATO REAL DE PRECIO",
                        color = if (correlacion == null) Rojo43
                            else Verde43,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false,
                        overflow = TextOverflow.Ellipsis)
                    BarraSemaforo92(correlacion?.second ?: 0f,
                        if (correlacion == null) Rojo43 else Verde43,
                        Modifier.fillMaxWidth())
                }
            }
        } else {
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
        }
        Text("TONO " + e.tono.uppercase() + " · " +
            e.fuentes.size + " FUENTE(S)" +
            if (e.hayPrimaria) " · PRIMARIA OFICIAL" else "",
            color = Suave43, fontSize = 10.sp)
        // Fase 100: debajo del tono, Entrada/Objetivo/Stop
        // sin contorno, solo letras con cantidad (Dato43),
        // sin modificar lo existente; sin senal se declara.
        val senal100 = principal?.def?.let { senalIA39(it, quote) }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Dato43("ENTRADA", senal100?.let { formatoPrecio(it.entrada,
                MayusculasCore.decimales63(it.entrada)) } ?: "SIN DATO",
                Crema42, Modifier.weight(1f))
            Dato43("OBJETIVO", senal100?.let { formatoPrecio(it.objetivo,
                MayusculasCore.decimales63(it.objetivo)) } ?: "SIN DATO",
                Verde43, Modifier.weight(1f))
            Dato43("STOP", senal100?.let { formatoPrecio(it.stopLoss,
                MayusculasCore.decimales63(it.stopLoss)) } ?: "SIN DATO",
                Rojo43, Modifier.weight(1f))
        }
        Spacer(Modifier.height(5.dp))
        // Fase 160: Abrir titular con nombre de quien
        // lo publico en todas; Abrir documento oficial
        // a la izquierda solo si hay fuente primaria
        // oficial con enlace real, titular a la derecha;
        // sin documento, solo titular en medio. Sin
        // inventar documento ni titular.
        val ctx160 = androidx.compose.ui.platform
            .LocalContext.current
        val oficial160 = e.items.firstOrNull {
            it.primaria && it.enlace.isNotBlank() }
        val titular160 = e.items.firstOrNull {
            it.enlace.isNotBlank() && it !== oficial160 }
            ?: e.items.firstOrNull {
                it.enlace.isNotBlank() }
        if (oficial160 != null && titular160 != null &&
            oficial160.enlace != titular160.enlace) {
            Row(horizontalArrangement =
                Arrangement.spacedBy(7.dp)) {
                Chip43("ABRIR DOCUMENTO OFICIAL",
                    modifier = Modifier.weight(1f)) {
                    abrirEnlace155(ctx160,
                        oficial160.enlace) }
                Chip43("ABRIR TITULAR " +
                    titular160.fuente.uppercase(),
                    modifier = Modifier.weight(1f)) {
                    abrirEnlace155(ctx160,
                        titular160.enlace) }
            }
        } else if (titular160 != null) {
            Chip43("ABRIR TITULAR " +
                titular160.fuente.uppercase(),
                modifier = Modifier.fillMaxWidth()) {
                abrirEnlace155(ctx160, titular160.enlace) }
        }
        Spacer(Modifier.height(5.dp))
        // Abajo: activo y hora; derecha verificacion.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape)
                .background(color))
            Spacer(Modifier.width(6.dp))
            Text("$simbolo · $hora", color = color,
                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            val noVerificada = e.estado ==
                EstadoVerificacion.NO_VERIFICADA
            Text(e.estado.etiqueta.uppercase() + "  ›",
                color = if (noVerificada) Rojo43 else Verde43,
                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, softWrap = false)
        }
    } }
}
