// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import com.dujani.fenxi.ajustes.Text
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.Interruptor43
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.nucleo.parseRss

/** Fase 102: redes sociales como alerta temprana.
 *  Telegram (vista publica de canales oficiales) y YouTube
 *  (RSS oficial del canal) responden sin clave, verificado.
 *  Reddit se intenta por RSS publico; si bloquea (403) se
 *  declara. Fase 205: todas las redes en botones, nombre a
 *  la izquierda y activar/configurar a la derecha. Con
 *  acceso real sin clave: Telegram, YouTube, Reddit (si no
 *  bloquea) y Mastodon (RSS publico de etiqueta). El resto
 *  PRÓXIMAMENTE rojo con motivo exacto, sin fingir. Todo
 *  aviso de red va NO VERIFICADA hasta confirmar en la
 *  pagina oficial. */
object Redes102 {
    data class Aviso(val red: String, val titulo: String,
        val tipo: String)

    val palabras = listOf(
        "HAKEO O SEGURIDAD" to listOf("hack", "exploit", "breach",
            "stolen", "security incident", "vulnerability"),
        "PAUSA O RETIROS" to listOf("pause", "paused", "suspend",
            "withdrawal", "maintenance", "halt"),
        "DESBLOQUEO DE TOKENS" to listOf("unlock", "vesting",
            "token release", "cliff"),
        "FINANCIAMIENTO" to listOf("funding rate", "financing"),
        "LIQUIDACIONES" to listOf("liquidation", "liquidated"))

    fun clasificar(texto: String): String {
        val t = texto.lowercase()
        return palabras.firstOrNull { (_, ps) ->
            ps.any { it in t } }?.first ?: "AVISO DE RED"
    }

    fun limpiar(html: String): String = html
        .replace(Regex("<[^>]+>"), " ")
        .replace("&amp;", "&").replace("&#036;", "$")
        .replace("&quot;", "\"").replace("&#39;", "'")
        .replace(Regex("\\s+"), " ").trim()

    fun parseTelegram(html: String, canal: String): List<Aviso> =
        Regex("tgme_widget_message_text[^\"]*\"[^>]*>(.*?)</div>",
            RegexOption.DOT_MATCHES_ALL).findAll(html)
            .map { limpiar(it.groupValues[1]) }
            .filter { it.length > 15 }.toList().takeLast(5)
            .map { Aviso("TELEGRAM · $canal", it.take(220),
                clasificar(it)) }

    fun parseAtom(xml: String, red: String): List<Aviso> =
        Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).mapNotNull { e ->
                Regex("<title>(.*?)</title>",
                    RegexOption.DOT_MATCHES_ALL)
                    .find(e.groupValues[1])?.groupValues?.get(1)
            }.map { limpiar(it) }.filter { it.isNotBlank() }
            .take(5).map { Aviso(red, it.take(220), clasificar(it)) }
            .toList()

    /** Fase 205: catalogo completo de redes, en el orden
     *  pedido; motivo no vacio = PRÓXIMAMENTE rojo. */
    data class Red205(val nombre: String, val motivo: String)
    // Fase 223: solo redes indispensables para avisos
    // de mercado; fuera Facebook, Instagram, Threads,
    // TikTok, LinkedIn, Twitch, Kick, Mastodon,
    // Bluesky, Pinterest y Snapchat.
    val catalogo205 = listOf(
        Red205("X", "SU API ES DE PAGO Y SIN CLAVE NO SE LEE"),
        Red205("REDDIT", ""),
        Red205("TELEGRAM", ""),
        Red205("DISCORD", "EXIGE BOT Y TOKEN DEL SERVIDOR"),
        Red205("YOUTUBE", ""))
    val indispensables223 = catalogo205.map { it.nombre }
    fun puedeActivarse223(nombre: String): Boolean =
        catalogo205.firstOrNull { it.nombre == nombre }
            ?.motivo?.isEmpty() == true

    private const val PREFS205 = "redes_sociales_205"
    fun activa205(ctx: Context, nombre: String): Boolean =
        // Fase 223: sin configurar no se puede activar,
        // aunque una version anterior la dejara guardada.
        puedeActivarse223(nombre) &&
        ctx.getSharedPreferences(PREFS205, Context.MODE_PRIVATE)
            .getBoolean("activa-$nombre",
                nombre == "TELEGRAM" || nombre == "YOUTUBE")
    fun fijarActiva205(ctx: Context, nombre: String, v: Boolean) {
        ctx.getSharedPreferences(PREFS205, Context.MODE_PRIVATE)
            .edit().putBoolean("activa-$nombre", v).apply()
    }

    fun parseRss(xml: String, red: String): List<Aviso> =
        Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).mapNotNull { e ->
                Regex("<title>(.*?)</title>",
                    RegexOption.DOT_MATCHES_ALL)
                    .find(e.groupValues[1])?.groupValues?.get(1)
            }.map { limpiar(it) }.filter { it.length > 10 }
            .take(5).map { Aviso(red, it.take(220), clasificar(it)) }
            .toList()

    private fun bajar(url: String): Pair<Int, String> {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 12000; c.readTimeout = 12000
        c.setRequestProperty("User-Agent", "Mozilla/5.0 FENXI")
        val codigo = c.responseCode
        val cuerpo = runCatching {
            (if (codigo in 200..299) c.inputStream
             else c.errorStream)?.bufferedReader()
                ?.readText().orEmpty() }.getOrDefault("")
        c.disconnect()
        return codigo to cuerpo
    }

    /** Fase 205: busca de verdad en una red; devuelve
     *  avisos y estado real (operativo, bloqueo o motivo
     *  PRÓXIMAMENTE exacto), sin inventar. */
    fun buscarRed205(nombre: String): Pair<List<Aviso>, String> {
        val red = catalogo205.firstOrNull { it.nombre == nombre }
            ?: return emptyList<Aviso>() to "$nombre · NO CATALOGADA"
        if (red.motivo.isNotEmpty())
            return emptyList<Aviso>() to
                "$nombre · PRÓXIMAMENTE · ${red.motivo}, SIN FINGIR"
        val (url, etiqueta, rss) = when (nombre) {
            "TELEGRAM" -> Triple(
                "https://t.me/s/binance_announcements",
                "TELEGRAM · BINANCE_ANNOUNCEMENTS", false)
            "YOUTUBE" -> Triple("https://www.youtube.com/feeds/" +
                "videos.xml?channel_id=UCqK_GSMbpiV8spgD3ZGloSw",
                "YOUTUBE · COIN BUREAU", false)
            "REDDIT" -> Triple(
                "https://www.reddit.com/r/CryptoCurrency/new/.rss",
                "REDDIT · r/CryptoCurrency", true)
            else -> Triple(
                "https://www.reddit.com/r/CryptoCurrency/new/.rss",
                "REDDIT · r/CryptoCurrency", true)
        }
        return runCatching { bajar(url) }.fold(
            onSuccess = { (cod, cuerpo) ->
                if (cod == 200) {
                    val a = when (nombre) {
                        "TELEGRAM" -> parseTelegram(cuerpo,
                            "BINANCE_ANNOUNCEMENTS")
                        "YOUTUBE" -> parseAtom(cuerpo, etiqueta)
                        else -> parseRss(cuerpo, etiqueta)
                    }
                    a to "$nombre · OPERATIVO · ${a.size} AVISOS"
                } else emptyList<Aviso>() to
                    "$nombre · BLOQUEADO HTTP $cod SIN CLAVE, " +
                    "SE DECLARA SIN FINGIR"
            },
            onFailure = { emptyList<Aviso>() to
                "$nombre · SIN CONEXIÓN" })
    }

    /** Busca solo en las redes activadas; primero los de
     *  tipo critico, luego el resto. */
    fun buscar(activas: List<String> =
            listOf("TELEGRAM", "YOUTUBE", "REDDIT")):
            Pair<List<Aviso>, List<String>> {
        val avisos = mutableListOf<Aviso>()
        val estados = mutableListOf<String>()
        activas.forEach { nombre ->
            val (a, e) = buscarRed205(nombre)
            avisos += a; estados += e
        }
        val orden = avisos.sortedBy {
            if (it.tipo == "AVISO DE RED") 1 else 0 }
        return orden to estados
    }

}

@Composable
fun PanelRedes102() {
    val ctx = LocalContext.current
    var buscando by remember { mutableStateOf(false) }
    var avisos by remember { mutableStateOf<List<Redes102.Aviso>>(
        emptyList()) }
    var estados by remember { mutableStateOf<Map<String, String>>(
        emptyMap()) }
    val alcance = rememberCoroutineScope()
    Etiqueta43("REDES SOCIALES · ALERTA TEMPRANA", Ambar41, 13)
    Text("TODAS LAS REDES EN BOTONES: NOMBRE A LA IZQUIERDA " +
        "Y ACTIVAR O CONFIGURAR A LA DERECHA. AVISO TEMPRANO " +
        "DE HACKEO, PAUSA, DESBLOQUEO, FINANCIAMIENTO Y " +
        "LIQUIDACIONES, NO VERIFICADA HASTA CONFIRMAR EN LA " +
        "PÁGINA OFICIAL; SIN ACCESO REAL, PRÓXIMAMENTE EN " +
        "ROJO CON EL MOTIVO.", color = Suave43, fontSize = 12.sp)
    Redes102.catalogo205.forEach { red ->
        var activa by remember(red.nombre) { mutableStateOf(
            Redes102.activa205(ctx, red.nombre)) }
        var configurar by remember(red.nombre) {
            mutableStateOf(false) }
        Placa43(Modifier.fillMaxWidth()) { Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(red.nombre, color = Crema42, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                // Fase 223: CONFIGURAR tamano medio,
                // ajustado al tamano de la letra.
                Chip43(if (configurar) "CERRAR" else "CONFIGURAR",
                    tamanoSp = 11, altoDp147 = 34f) {
                    configurar = !configurar }
                Spacer(Modifier.width(8.dp))
                // Fase 223: sin configurar no se activa;
                // tocar abre CONFIGURAR con el motivo.
                Interruptor43(activa &&
                    Redes102.puedeActivarse223(red.nombre)) {
                    if (Redes102.puedeActivarse223(red.nombre)) {
                        activa = it
                        Redes102.fijarActiva205(
                            ctx, red.nombre, it)
                    } else configurar = true
                }
            }
            Text(when {
                    red.motivo.isNotEmpty() ->
                        "PRÓXIMAMENTE · " + red.motivo
                    activa -> "ACTIVA · BUSCA AVISOS REALES"
                    else -> "DESACTIVADA · ACTÍVALA PARA BUSCAR" },
                color = if (red.motivo.isNotEmpty()) Rojo43
                    else if (activa) Verde43 else Suave43,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
            estados[red.nombre]?.let { e ->
                Text(e, color = if (e.contains("PRÓXIMAMENTE") ||
                    e.contains("BLOQUEADO")) Rojo43 else Verde43,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            if (configurar) {
                // Fase 219: el motivo PRÓXIMAMENTE va
                // una sola vez, en la linea roja de
                // arriba; aqui no se repite.
                Text(if (red.motivo.isNotEmpty())
                        "SIN ESE ACCESO NO SE LEE NI SE FINGE."
                    else "SE LEE DE SU FUENTE PÚBLICA REAL SIN " +
                        "CLAVE; TODO AVISO VA NO VERIFICADA " +
                        "HASTA CONFIRMAR EN LA PÁGINA OFICIAL.",
                    color = Suave43, fontSize = 12.sp)
                Chip43("BUSCAR AHORA EN " + red.nombre,
                    modifier = Modifier.fillMaxWidth()) {
                    if (!buscando) {
                        buscando = true
                        alcance.launch {
                            val (a, e) = withContext(
                                Dispatchers.IO) {
                                Redes102.buscarRed205(red.nombre) }
                            avisos = a
                            estados = estados + (red.nombre to e)
                            buscando = false
                        }
                    }
                }
            }
        } }
    }
    Chip43(if (buscando) "BUSCANDO EN REDES…"
        else "BUSCAR AHORA EN REDES ACTIVAS",
        modifier = Modifier.fillMaxWidth()) {
        if (!buscando) {
            buscando = true
            val activas = Redes102.catalogo205
                .filter { Redes102.activa205(ctx, it.nombre) }
                .map { it.nombre }
            alcance.launch {
                val (a, e) = withContext(Dispatchers.IO) {
                    Redes102.buscar(activas) }
                avisos = a
                estados = e.associateBy { it.substringBefore(" ·") }
                buscando = false
            }
        }
    }
    avisos.forEach { a ->
        Text(a.tipo + " · " + a.red + " · NO VERIFICADA",
            color = Ambar41, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        Text(a.titulo, color = Crema42, fontSize = 12.sp)
    }
    if (estados.isNotEmpty() && avisos.isEmpty())
        Text("SIN AVISOS DE RED EN ESTA BÚSQUEDA.",
            color = Suave43, fontSize = 11.sp)
}
