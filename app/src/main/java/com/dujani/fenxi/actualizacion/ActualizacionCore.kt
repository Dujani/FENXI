// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.actualizacion

import com.dujani.fenxi.*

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
import com.dujani.fenxi.trading.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// ---------- Fase 10: consolidación, seguridad, rendimiento, manual y
// actualización desde repositorio ----------
// Sin datos inventados: la actualización solo existe si el repositorio
// Dujani/CryptoAlertAI publica una release con APK; si no hay release,
// la app lo declara y no inventa ninguna versión.

data class ReleaseRepo(
    val etiqueta: String,
    val nombre: String,
    val notas: String,
    val urlApk: String,
    val nombreApk: String,
    val tamanoBytes: Long,
    val digestSha256: String?,
    val urlPagina: String,
    val versionCode: Long = 0L
)


/**
 * Fase 176: novedades siempre en texto español limpio.
 * GitHub entrega las notas del Atom como HTML escapado;
 * antes se quitaban primero las etiquetas reales y
 * después se desescapaba, así que CODE, BR, P y H2
 * aparecían escritos en el diálogo. Ahora se desescapa
 * primero, se convierten saltos y párrafos, se quitan
 * HTML y marcas Markdown y se retiran la rama interna
 * y la frase antigua de trabajo solo local.
 */
fun novedadesLimpias176(bruto: String): String {
    var t = bruto
    repeat(3) {
        t = t.replace("&lt;", "<").replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'").replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("&#(\\d+);")) { m ->
                m.groupValues[1].toIntOrNull()
                    ?.toChar()?.toString() ?: " "
            }
            .replace("&amp;", "&")
    }
    t = t.replace(Regex("(?i)<br\\s*/?>"), "\n")
        .replace(Regex("(?i)</(p|h[1-6]|li|div)>"), "\n")
        .replace(Regex("(?i)<li[^>]*>"), "\n• ")
        .replace(Regex("<[^>]+>"), " ")
    t = t.replace(Regex("!\\[([^]]*)]\\([^)]*\\)"), "$1")
        .replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "$1")
        .replace(Regex("(?m)^\\s{0,3}#{1,6}\\s*"), "")
        .replace("**", "").replace("__", "")
        .replace("`", "")
    t = t.replace(Regex(
        "fase\\d+-[a-z0-9-]+\\s+desde la fase\\s*\\d+\\.?",
        RegexOption.IGNORE_CASE), " ")
        .replace(Regex(
            "Solo local:.*?nada instalado\\.?",
            setOf(RegexOption.IGNORE_CASE,
                RegexOption.DOT_MATCHES_ALL)), " ")
    val lineas = t.lines().map {
        it.replace(Regex("\\s+"), " ").trim()
    }.filter { linea ->
        linea.isNotBlank() &&
            !linea.contains("Solo local:", true) &&
            !linea.contains("sin push, sin publicar", true) &&
            !Regex("^fase\\d+-[a-z0-9-]+ desde la fase",
                RegexOption.IGNORE_CASE)
                .containsMatchIn(linea)
    }
    return lineas.joinToString("\n").trim()
}

sealed interface ResultadoActualizacion {
    data class Nueva(val release: ReleaseRepo) : ResultadoActualizacion
    data class AlDia(val etiquetaUltima: String?) : ResultadoActualizacion
    data class SinRelease(val motivo: String) : ResultadoActualizacion
    data class Error(val motivo: String) : ResultadoActualizacion
}

/** Compara versiones tipo 1.0.0-fase10 / v1.2.3 por sus números. */
fun compararVersiones(a: String, b: String): Int {
    fun partes(v: String): List<Int> =
        Regex("""\d+""").findAll(v.substringBefore("-").removePrefix("v").removePrefix("V"))
            .map { it.value.toInt() }.toList()
    val pa = partes(a); val pb = partes(b)
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val x = pa.getOrElse(i) { 0 }; val y = pb.getOrElse(i) { 0 }
        if (x != y) return x.compareTo(y)
    }
    return 0
}

/** Solo se acepta APK HTTPS del repositorio oficial de Dujani. */
fun urlApkValida(url: String): Boolean {
    val u = runCatching { URL(url) }.getOrNull() ?: return false
    return u.protocol == "https" &&
        (u.host == "github.com" || u.host.endsWith(".githubusercontent.com")) &&
        (url.contains("/Dujani/FENXI/") || url.contains("/Dujani/ALERTAS-DEL-MERCADO/")) &&
        url.substringBefore('?').endsWith(".apk", ignoreCase = true)
}

/** Parsea la respuesta de GitHub Releases/latest; null si no hay APK válido. */
fun parsearRelease(json: String): ReleaseRepo? {
    val o = runCatching { JSONObject(json) }.getOrNull() ?: return null
    val etiqueta = o.optString("tag_name").ifBlank { return null }
    val activos = o.optJSONArray("assets") ?: return null
    for (i in 0 until activos.length()) {
        val a = activos.optJSONObject(i) ?: continue
        val nombre = a.optString("name")
        val url = a.optString("browser_download_url")
        if (!nombre.endsWith(".apk", ignoreCase = true) || !urlApkValida(url)) continue
        val digest = a.optString("digest").removePrefix("sha256:")
            .takeIf { it.matches(Regex("[0-9a-fA-F]{64}")) }?.lowercase()
        return ReleaseRepo(
            etiqueta = etiqueta,
            nombre = o.optString("name").ifBlank { etiqueta },
            notas = novedadesLimpias176(o.optString("body")),
            urlApk = url,
            nombreApk = nombre,
            tamanoBytes = a.optLong("size", 0L),
            digestSha256 = digest,
            urlPagina = o.optString("html_url")
        )
    }
    return null
}

fun decidirActualizacion(versionActual: String, release: ReleaseRepo?): ResultadoActualizacion =
    when {
        release == null -> ResultadoActualizacion.SinRelease(
            "El repositorio no tiene una release publicada con APK. No se inventa ninguna actualización."
        )
        compararVersiones(release.etiqueta, versionActual) > 0 ->
            ResultadoActualizacion.Nueva(release)
        else -> ResultadoActualizacion.AlDia(release.etiqueta)
    }

// ---------- Fase 15: mismo sistema que MicMask ----------
// Fuente robusta sin límite de API: Atom de releases (todas las
// publicadas, se elige la más reciente aunque se salten números) +
// update.json adjunto a esa release, siempre sin caché y con reintento.
// Sin release publicada no se inventa ninguna actualización.

data class EntradaAtom(val etiqueta: String, val titulo: String, val notas: String, val urlPagina: String)

private fun desescaparXml(t: String): String =
    novedadesLimpias176(t).replace(Regex("\\s+"), " ").trim()

/** Parsea releases.atom; la etiqueta sale del enlace /releases/tag/<tag>. */
fun parsearAtomReleases(xml: String): List<EntradaAtom> =
    Regex("(?s)<entry>(.*?)</entry>").findAll(xml).mapNotNull { m ->
        val e = m.groupValues[1]
        val enlace = Regex("""href="([^"]*/releases/tag/([^"/]+))"""").find(e) ?: return@mapNotNull null
        val titulo = Regex("(?s)<title>(.*?)</title>").find(e)?.groupValues?.get(1) ?: enlace.groupValues[2]
        val notas = Regex("(?s)<content[^>]*>(.*?)</content>").find(e)?.groupValues?.get(1) ?: ""
        EntradaAtom(
            etiqueta = java.net.URLDecoder.decode(enlace.groupValues[2], "UTF-8"),
            titulo = desescaparXml(titulo),
            notas = novedadesLimpias176(notas),
            urlPagina = enlace.groupValues[1]
        )
    }.toList()

/** La más reciente publicada, aunque se salten números de versión. */
fun releaseMasReciente(entradas: List<EntradaAtom>): EntradaAtom? =
    entradas.filter { Regex("^[vV]?\\d").containsMatchIn(it.etiqueta) }
        .maxWithOrNull { a, b -> compararVersiones(a.etiqueta, b.etiqueta) }

/** update.json adjunto a la release (formato MicMask): tag/version,
 *  notes y assets[{name,url,size,sha256}] o campos apk directos. */
fun parsearUpdateJson(json: String, entrada: EntradaAtom? = null): ReleaseRepo? {
    val o = runCatching { JSONObject(json) }.getOrNull() ?: return null
    val etiqueta = o.optString("tag").ifBlank {
        o.optString("version").takeIf { it.isNotBlank() }
            ?.let { if (it.startsWith("v")) it else "v$it" } ?: ""
    }.ifBlank { entrada?.etiqueta ?: return null }
    val notas = novedadesLimpias176(
        o.optString("notes").ifBlank { o.optString("body") }
            .ifBlank { entrada?.notas ?: "" })
    val nombre = o.optString("name").ifBlank { entrada?.titulo ?: etiqueta }
    val pagina = o.optString("html_url").ifBlank { entrada?.urlPagina ?: "" }
    val codigoRepo = o.optLong("versionCode", o.optLong("version_code", 0L))
    fun repo(nombreApk: String, url: String, tamano: Long, sha: String?) =
        if (nombreApk.endsWith(".apk", true) && urlApkValida(url)) ReleaseRepo(
            etiqueta, nombre, notas, url, nombreApk, tamano,
            sha?.removePrefix("sha256:")?.takeIf { it.matches(Regex("[0-9a-fA-F]{64}")) }?.lowercase(),
            pagina, codigoRepo
        ) else null
    val activos = o.optJSONArray("assets")
    if (activos != null && activos.length() > 0 &&
        o.optString("apk").isBlank()) {
        // Assets declarados pero ninguno oficial valido:
        // se rechaza, no se construye URL inventada.
        var alguno = false
        for (i in 0 until activos.length()) {
            val a = activos.optJSONObject(i) ?: continue
            if (repo(a.optString("name"),
                    a.optString("url").ifBlank {
                        a.optString("browser_download_url") },
                    a.optLong("size", 0L),
                    a.optString("sha256").ifBlank {
                        a.optString("digest") }) != null)
                alguno = true
        }
        if (!alguno) return null
    }
    if (activos != null) for (i in 0 until activos.length()) {
        val a = activos.optJSONObject(i) ?: continue
        repo(a.optString("name"), a.optString("url").ifBlank { a.optString("browser_download_url") },
            a.optLong("size", 0L), a.optString("sha256").ifBlank { a.optString("digest") })?.let { return it }
    }
    // Fase 161 causa medida: el update.json corto de
    // las releases recientes trae {"version",
    // "versionCode","apk":"FENXI-vX-Alfa.apk","tamano",
    // "sha256"} sin apk_url; el parser anterior lo
    // rechazaba y v1.6.0/v1.6.1 publicadas no se
    // detectaban. Ahora el nombre en "apk" construye
    // la URL oficial de descarga de esa etiqueta y
    // "tamano" es el tamano real.
    val nombreCorto = o.optString("apk_name")
        .ifBlank { o.optString("apk") }
        .ifBlank { "FENXI.apk" }
    val urlCorta = o.optString("apk_url")
        .ifBlank { o.optString("url") }
        .ifBlank {
            if (nombreCorto.endsWith(".apk", true))
                "https://github.com/Dujani/FENXI/" +
                    "releases/download/" +
                    (if (etiqueta.endsWith("-alfa"))
                        etiqueta else etiqueta + "-alfa") +
                    "/" + nombreCorto
            else "" }
    return repo(
        nombreCorto,
        urlCorta,
        o.optLong("apk_size",
            o.optLong("size", o.optLong("tamano", 0L))),
        o.optString("sha256").ifBlank { o.optString("digest") }
    )
}

private fun bajarTextoSinCache(url: String): Pair<Int, String> {
    var con: HttpURLConnection? = null
    return try {
        val sep = if (url.contains('?')) "&" else "?"
        con = (URL("$url${sep}t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000; readTimeout = 8_000; useCaches = false
            setRequestProperty("Cache-Control", "no-cache, no-store")
            setRequestProperty("Pragma", "no-cache")
            setRequestProperty("User-Agent", "FENXI")
        }
        val codigo = con.responseCode
        codigo to if (codigo in 200..299) con.inputStream.bufferedReader().readText() else ""
    } finally { con?.disconnect() }
}

private fun bajarConReintento(url: String, intentos: Int = 3): Pair<Int, String> {
    var ultimo: Exception? = null
    repeat(intentos) { i ->
        try {
            val r = bajarTextoSinCache(url)
            if (r.first in 200..299 || r.first == 404) return r
            ultimo = Exception("HTTP ${r.first}")
        } catch (e: Exception) { ultimo = e }
        if (i < intentos - 1) Thread.sleep(400L * (i + 1))
    }
    throw ultimo ?: Exception("sin conexión")
}

/**
 * Fase 179: es nueva si la version publicada es mayor
 * O si su versionCode interno es mayor que el instalado.
 * Antes solo se comparaba el nombre de version y la
 * deteccion dependia unicamente del Atom: si el Atom
 * llegaba cacheado, tardaba o cambiaba de formato, la
 * actualizacion subida no se detectaba aunque el
 * update.json de Latest ya fuera mas nuevo.
 */
fun esVersionNueva179(
    etiquetaRepo: String, codigoRepo: Long,
    versionActual: String, codigoActual: Long
): Boolean =
    compararVersiones(etiquetaRepo, versionActual) > 0 ||
        (codigoRepo > 0 && codigoActual > 0 &&
            codigoRepo > codigoActual)

/** Consulta update.json de Latest y Atom, sin cache. */
fun consultarActualizacion(
    versionActual: String, codigoActual: Long = 0L
): ResultadoActualizacion {
    var ultimoError: String? = null
    // 1) Directo: update.json de la release Latest.
    //    No depende del Atom ni de su cache.
    runCatching {
        val (c, texto) = bajarConReintento(
            "https://github.com/Dujani/FENXI/releases/" +
                "latest/download/update.json")
        if (c in 200..299) {
            val release = parsearUpdateJson(texto)
            if (release != null && esVersionNueva179(
                    release.etiqueta, release.versionCode,
                    versionActual, codigoActual))
                return ResultadoActualizacion.Nueva(release)
        }
    }.onFailure { ultimoError = it.message }
    // 2) Atom de releases + update.json de esa etiqueta.
    return try {
        val (codigo, atom) = bajarConReintento(
            "https://github.com/Dujani/FENXI/releases.atom")
        if (codigo == 404) return ResultadoActualizacion.SinRelease(
            "El repositorio Dujani/FENXI aún no publica releases. Sin release no hay actualización que ofrecer."
        )
        val entradas = parsearAtomReleases(atom)
        val reciente = releaseMasReciente(entradas)
            ?: return ResultadoActualizacion.SinRelease(
            "El repositorio no tiene una release publicada con APK. No se inventa ninguna actualización."
        )
        val urls = listOf(
            "https://github.com/Dujani/FENXI/releases/download/${reciente.etiqueta}/update.json",
            "https://github.com/Dujani/FENXI/releases/latest/download/update.json"
        )
        for (u in urls) {
            val (c, texto) = runCatching {
                bajarConReintento(u) }.getOrNull() ?: continue
            if (c !in 200..299) continue
            val release = parsearUpdateJson(texto, reciente)
                ?: continue
            if (esVersionNueva179(
                    release.etiqueta, release.versionCode,
                    versionActual, codigoActual))
                return ResultadoActualizacion.Nueva(release)
        }
        if (compararVersiones(
                reciente.etiqueta, versionActual) > 0)
            ResultadoActualizacion.Error(
            "Hay una release más reciente (${reciente.etiqueta}) pero sin update.json con APK válido adjunto; no se ofrece descarga sin verificar."
        ) else ResultadoActualizacion.AlDia(reciente.etiqueta)
    } catch (e: Exception) {
        ResultadoActualizacion.Error(
            "No se pudo consultar el repositorio: " +
            (e.message ?: ultimoError ?: "sin conexión"))
    }
}

fun progresoDescarga(descargados: Long, total: Long): Int =
    if (total <= 0) 0 else ((descargados * 100) / total).toInt().coerceIn(0, 100)

// ---------- Auditoría de seguridad y rendimiento (medida, no decorativa) ----------

data class ChequeoSistema(
    val nombre: String,
    val descripcion: String,
    val ok: Boolean,
    val detalle: String
)

fun puntuacionSalud(chequeos: List<ChequeoSistema>): Int =
    if (chequeos.isEmpty()) 0
    else (chequeos.count { it.ok } * 100 / chequeos.size).coerceIn(0, 100)

// ---------- Manual completo en español ----------

data class TemaManual(
    val seccion: String,
    val titulo: String,
    val descripcion: String,
    val nivel: String, // Básicos, Avanzado, FAQ
    val pasos: List<String>
)

val MANUAL_FASE10: List<TemaManual> = listOf(
    TemaManual("Inicio", "Inicio", "Resumen del mercado, señales destacadas y acceso rápido.", "Básicos",
        listOf("El termómetro y el velocímetro miedo/codicia muestran datos reales con fuente y hora.", "Toca cualquier activo para ver su gráfico de velas y crearle una alerta.", "Ballenas y Todo el mercado abren esas herramientas directamente.")),
    TemaManual("Radar", "Radar", "Escaneo en tiempo real, niveles y oportunidades.", "Básicos",
        listOf("El radar resume variaciones reales de tus activos seguidos.", "Las mini-velas se mueven con el WebSocket de Kraken cuando está conectado.", "Toca un activo para abrir su detalle.")),
    TemaManual("Alertas", "Alertas", "Crear, gestionar y recibir alertas inteligentes.", "Básicos",
        listOf("Crea reglas por precio, variación o volumen solo donde hay volumen real.", "La puntuación 0–100 se desglosa: magnitud, volumen, amplitud y frescura.", "El seguimiento mide +5/15/30/60 min, +4 h y +24 h con precio real o «sin dato».")),
    TemaManual("Mercados", "Mercados", "BTC, ETH y altcoins, gráficos, tickers y filtros.", "Básicos",
        listOf("Todo el mercado sin excepción: busca cualquier criptomoneda o acción.", "Sigue cualquiera con ★ y créale alertas igual que a los demás.", "Las velas verdes son alcistas y las rojas bajistas.")),
    TemaManual("Secciones", "Secciones", "Rankings, calendario, noticias y herramientas.", "Básicos",
        listOf("Noticias agrupa expedientes por acontecimiento con estado de verificación.", "Intermercado muestra correlaciones calculadas, nunca causalidad.", "Anomalías, Flujos y Calendario usan fuentes oficiales y públicas reales.")),
    TemaManual("Análisis IA", "Análisis IA", "Local, Online, Nube y Automático con evidencias.", "Avanzado",
        listOf("Local funciona sin clave y sin conexión.", "Online exige tu clave cifrada, vista previa exacta y consentimiento por destino.", "El límite de gasto mensual bloquea llamadas al alcanzarlo.")),
    TemaManual("Vigilancia 24/7", "Vigilancia 24/7", "Backend propio, push y autodiagnóstico.", "Avanzado",
        listOf("Sin tu servidor Casa/Rentado encendido no hay 24/7 real con la app cerrada.", "Sin tu proyecto Firebase no hay push real; la app lo declara en pantalla.", "Autodiagnóstico mide latencia y último error de cada fuente.")),
    TemaManual("Escenarios", "Escenarios y simulador", "Probabilidades estimadas y ventanas históricas reales.", "Avanzado",
        listOf("La probabilidad es estimación por reglas visibles, no certeza.", "El simulador resume el pasado cargado; no proyecta ni garantiza.", "Guarda escenarios en memoria y mídelos después en Evaluación.")),
    TemaManual("Evaluación", "Evaluación", "Aciertos, fallos y calibración medidos.", "Avanzado",
        listOf("Sin precio posterior real el caso queda Sin resultado.", "La calibración compara probabilidad predicha contra frecuencia real con n visible.", "El aprendizaje solo propone ajustes con muestra suficiente y son reversibles.")),
    TemaManual("Actualización", "Actualización desde repositorio", "Diálogo al abrir y descarga solo si aceptas.", "FAQ",
        listOf("Al abrir se consulta el repositorio; solo si hay release nueva aparece el diálogo.", "Nada se descarga ni instala sin tu aceptación, con progreso 0–100.", "Si no hay release publicada, la app lo dice y no inventa ninguna.")),
    TemaManual("Seguridad", "Seguridad y privacidad", "Claves cifradas y permisos mínimos.", "FAQ",
        listOf("Tu clave IA y token de servidor se guardan cifrados con Android Keystore.", "La app no pide contactos, cámara ni ubicación.", "Ningún secreto va en el repositorio ni en los registros."))
)

fun buscarManual(consulta: String, nivel: String): List<TemaManual> =
    MANUAL_FASE10.filter { tema ->
        (nivel == "Todos" || tema.nivel == nivel) &&
            (consulta.isBlank() ||
                tema.titulo.contains(consulta, true) ||
                tema.descripcion.contains(consulta, true) ||
                tema.seccion.contains(consulta, true))
    }
