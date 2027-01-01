// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

import java.net.URI
import java.net.URLDecoder

/**
 * Fase 245: motor local reverse API dentro de la APK,
 * en Kotlin propio, sin servidor, sin Python ni Node.
 * La logica (observar las peticiones reales detras de
 * las paginas de un sitio autorizado, grabacion HAR,
 * endpoints descubiertos, cliente generado y verificado,
 * collector JSON/CSV, credenciales ocultas al modelo y
 * purge) se adapta de kalil0321/reverse-api-engineer
 * (https://github.com/kalil0321/reverse-api-engineer),
 * licencia MIT, Copyright (c) 2025 kalil0321. El codigo
 * de FENXI es propio; se cita la atribucion MIT como
 * pide su licencia. Solo sitios del usuario o con
 * autorizacion documentada dentro del alcance declarado.
 */
object ReverseApi245Core {

    const val FUENTE245 =
        "kalil0321/reverse-api-engineer · MIT · " +
            "Copyright (c) 2025 kalil0321"

    /** Una peticion real observada en el navegador
     *  interno de FENXI. Nunca de otras aplicaciones. */
    data class Captura245(
        val metodo: String,
        val url: String,
        val cabeceras: Map<String, String> = emptyMap(),
        val estado: Int = 0,
        val tipoContenido: String = "",
        val cuerpoRespuesta: String = "",
        val instanteMs: Long = 0L
    )

    data class Endpoint245(
        val metodo: String,
        val plantilla: String,
        val parametros: List<String>,
        val cabeceras: List<String>,
        val estados: List<Int>,
        val tipos: List<String>,
        val veces: Int,
        val ejemploUrl: String
    )

    private val sensibles245 = listOf(
        "authorization", "cookie", "set-cookie",
        "x-api-key", "api-key", "apikey", "token",
        "x-auth-token", "x-access-token", "password",
        "passwd", "secret", "session", "csrf",
        "x-csrf-token", "proxy-authorization")

    /** Credenciales ocultas: nunca al modelo ni a logs. */
    fun redactar245(nombre: String, valor: String): String =
        if (sensibles245.any { nombre.lowercase().contains(it) })
            "OCULTO" else valor

    fun redactarUrl245(url: String): String {
        val corte = url.indexOf('?')
        if (corte < 0) return url
        val base = url.substring(0, corte)
        val params = url.substring(corte + 1).split('&')
            .joinToString("&") { p ->
                val nombre = p.substringBefore('=')
                if (sensibles245.any {
                        nombre.lowercase().contains(it) })
                    "$nombre=OCULTO" else p
            }
        return "$base?$params"
    }

    /** Alcance autorizado obligatorio: la URL debe ser
     *  http(s) y su anfitrion debe estar declarado por
     *  el usuario como suyo o autorizado. Sin alcance
     *  no se captura nada. */
    fun dentroDeAlcance245(url: String,
                           anfitrionesAutorizados: Set<String>): Boolean {
        val uri = runCatching { URI(url) }.getOrNull()
            ?: return false
        if (uri.scheme !in listOf("http", "https")) return false
        val host = uri.host?.lowercase() ?: return false
        return anfitrionesAutorizados.any { a ->
            val limpio = a.trim().lowercase()
                .removePrefix("https://").removePrefix("http://")
                .substringBefore('/').substringBefore(':')
            limpio.isNotBlank() &&
                (host == limpio || host.endsWith(".$limpio"))
        }
    }

    fun plantilla245(url: String): String {
        val uri = runCatching { URI(url) }.getOrNull()
            ?: return url.substringBefore('?')
        val ruta = (uri.path ?: "/").split('/')
            .joinToString("/") { seg ->
                when {
                    seg.isBlank() -> seg
                    seg.all { it.isDigit() } -> "{id}"
                    seg.length >= 32 &&
                        seg.all { it.isLetterOrDigit() || it == '-' } ->
                        "{id}"
                    else -> seg
                }
            }
        return (uri.host ?: "") + ruta
    }

    fun parametros245(url: String): List<String> {
        val q = url.substringAfter('?', "")
        if (q.isBlank()) return emptyList()
        return q.split('&').map {
            runCatching {
                URLDecoder.decode(it.substringBefore('='),
                    "UTF-8")
            }.getOrDefault(it.substringBefore('='))
        }.filter { it.isNotBlank() }.distinct().sorted()
    }

    /** Endpoints reales descubiertos: solo de capturas
     *  reales, agrupados, sin inventar ninguno. */
    fun endpoints245(capturas: List<Captura245>): List<Endpoint245> =
        capturas.groupBy { it.metodo.uppercase() to plantilla245(it.url) }
            .map { (clave, lista) ->
                Endpoint245(
                    metodo = clave.first,
                    plantilla = clave.second,
                    parametros = lista.flatMap {
                        parametros245(it.url) }.distinct().sorted(),
                    cabeceras = lista.flatMap {
                        it.cabeceras.keys }.distinct().sorted(),
                    estados = lista.map { it.estado }
                        .filter { it > 0 }.distinct().sorted(),
                    tipos = lista.map { it.tipoContenido }
                        .filter { it.isNotBlank() }
                        .distinct().sorted(),
                    veces = lista.size,
                    ejemploUrl = redactarUrl245(lista.first().url))
            }.sortedWith(compareBy({ it.plantilla }, { it.metodo }))

    private fun esc245(s: String): String = buildString {
        for (c in s) when (c) {
            '"' -> append("\\\""); '\\' -> append("\\\\")
            '\n' -> append("\\n"); '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (c.code < 0x20)
                append("\\u%04x".format(c.code)) else append(c)
        }
    }

    /** Grabacion HAR 1.2 local, credenciales redactadas,
     *  para regenerar el cliente sin volver a navegar. */
    fun har245(capturas: List<Captura245>,
               objetivo: String): String {
        val entradas = capturas.joinToString(",\n") { c ->
            val cab = c.cabeceras.entries.joinToString(",") {
                "{\"name\":\"${esc245(it.key)}\",\"value\":\"" +
                    esc245(redactar245(it.key, it.value)) + "\"}"
            }
            val qs = parametros245(c.url).joinToString(",") {
                "{\"name\":\"${esc245(it)}\",\"value\":\"\"}" }
            """{"startedDateTime":"${java.time.Instant.ofEpochMilli(c.instanteMs)}","time":0,"request":{"method":"${esc245(c.metodo)}","url":"${esc245(redactarUrl245(c.url))}","httpVersion":"HTTP/1.1","headers":[$cab],"queryString":[$qs],"cookies":[],"headersSize":-1,"bodySize":0},"response":{"status":${c.estado},"statusText":"","httpVersion":"HTTP/1.1","headers":[],"cookies":[],"content":{"size":${c.cuerpoRespuesta.length},"mimeType":"${esc245(c.tipoContenido)}","text":"${esc245(c.cuerpoRespuesta.take(200000))}"},"redirectURL":"","headersSize":-1,"bodySize":${c.cuerpoRespuesta.length}},"cache":{},"timings":{"send":0,"wait":0,"receive":0}}"""
        }
        return """{"log":{"version":"1.2","creator":{"name":"FENXI Reverse API 245","version":"1.14.9-fase245"},"comment":"objetivo: ${esc245(objetivo)} · $FUENTE245","pages":[],"entries":[$entradas]}}"""
    }

    private fun nombreFuncion245(e: Endpoint245): String {
        val partes = e.plantilla.substringAfter('/', "")
            .split('/').filter { it.isNotBlank() && it != "{id}" }
        val base = partes.joinToString("") {
            it.replace(Regex("[^A-Za-z0-9]"), " ")
                .split(' ').filter { p -> p.isNotBlank() }
                .joinToString("") { p ->
                    p.replaceFirstChar { ch -> ch.uppercase() } }
        }.ifBlank { "Raiz" }
        return e.metodo.lowercase() + base
    }

    /** Cliente Kotlin tipado generado desde la captura
     *  real. Se revisa y aprueba antes de ejecutarlo;
     *  la credencial va por parametro, nunca escrita
     *  en el codigo generado. */
    fun clienteKotlin245(endpoints: List<Endpoint245>,
                         anfitrion: String): String {
        val funciones = endpoints.joinToString("\n\n") { e ->
            val ruta = e.plantilla.substringAfter('/', "")
            val params = e.parametros.joinToString(", ") {
                val limpio = it.replace(Regex("[^A-Za-z0-9_]"), "_")
                "$limpio: String? = null"
            }
            val query = if (e.parametros.isEmpty()) ""
            else "\n        val q = listOf(" +
                e.parametros.joinToString(", ") {
                    val limpio = it.replace(
                        Regex("[^A-Za-z0-9_]"), "_")
                    "\"$it\" to $limpio"
                } + ").filter { it.second != null }" +
                ".joinToString(\"&\") { it.first + \"=\" +" +
                " java.net.URLEncoder.encode(it.second!!, \"UTF-8\") }"
            val sufijo = if (e.parametros.isEmpty()) ""
            else " + if (q.isBlank()) \"\" else \"?\" + q"
            """    /** ${e.metodo} ${e.plantilla} · visto ${e.veces} veces · estados ${e.estados} */
    suspend fun ${nombreFuncion245(e)}(${if (params.isBlank()) "" else "$params, "}credencial: String? = null): Respuesta245 = withContext(Dispatchers.IO) {$query
        val url = "https://$anfitrion/$ruta"$sufijo
        val con = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        con.requestMethod = "${e.metodo}"
        con.connectTimeout = 15000; con.readTimeout = 30000
        if (!credencial.isNullOrBlank())
            con.setRequestProperty("Authorization", "Bearer " + credencial)
        val estado = con.responseCode
        val cuerpo = runCatching {
            (if (estado in 200..299) con.inputStream else con.errorStream)
                ?.bufferedReader()?.readText() ?: ""
        }.getOrDefault("")
        Respuesta245(estado, cuerpo)
    }"""
        }
        return """// Cliente generado por FENXI fase 245 desde captura HAR real.
// Revisar y aprobar antes de ejecutar. Sin credenciales escritas.
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Respuesta245(val estado: Int, val cuerpo: String)

class ClienteDescubierto245 {
$funciones
}

// Ejemplo de uso:
// val cliente = ClienteDescubierto245()
// val r = cliente.${endpoints.firstOrNull()?.let { nombreFuncion245(it) } ?: "getRaiz"}()
// println(r.estado)
"""
    }

    /** Collector: datos estructurados reales capturados
     *  en JSON o CSV, dentro del apartado que lo pidio. */
    fun collectorJson245(capturas: List<Captura245>): String =
        capturas.filter { it.cuerpoRespuesta.isNotBlank() }
            .joinToString(",\n", "[\n", "\n]") { c ->
                "{\"metodo\":\"${esc245(c.metodo)}\"," +
                    "\"url\":\"${esc245(redactarUrl245(c.url))}\"," +
                    "\"estado\":${c.estado}," +
                    "\"tipo\":\"${esc245(c.tipoContenido)}\"," +
                    "\"cuerpo\":${c.cuerpoRespuesta.trim()
                        .takeIf { it.startsWith("{") ||
                            it.startsWith("[") }
                        ?: "\"${esc245(c.cuerpoRespuesta.take(2000))}\""}}"
            }

    fun collectorCsv245(capturas: List<Captura245>): String {
        fun celda(s: String) =
            "\"" + s.replace("\"", "\"\"") + "\""
        val filas = capturas.map { c ->
            listOf(c.metodo, redactarUrl245(c.url),
                c.estado.toString(), c.tipoContenido,
                c.cuerpoRespuesta.take(500)
                    .replace('\n', ' '))
                .joinToString(",") { celda(it) }
        }
        return (listOf("metodo,url,estado,tipo,cuerpo") + filas)
            .joinToString("\n")
    }

    /** Apartados de FENXI que piden API y llevan boton
     *  Descubrir API. Los que no piden API (panel,
     *  tareas, hallazgos, ajustes, idiomas, preferencias,
     *  estados vacios/cargando/eliminar) quedan tal cual
     *  sin boton inventado. */
    val apartadosConApi245 = mapOf(
        "014" to "CLAVES API Y PROVEEDORES",
        "034" to "SERVIDOR Y API",
        "037" to "FUENTES Y CONEXIONES",
        "040" to "SEGURIDAD Y CREDENCIALES",
        "058" to "DESCUBRIR API")

    val limites245 = listOf(
        "Captura solo lo que pase por el navegador interno de FĒNXĪ, no trafico de otras aplicaciones.",
        "No inventa claves ni endpoints: solo peticiones reales observadas.",
        "No salta inicios de sesion, captchas ni verificacion en dos pasos: los haces tu en el navegador interno.",
        "Solo sitios tuyos o con autorizacion documentada dentro del alcance declarado.",
        "Sitio que bloquea automatizacion se declara con el motivo exacto, sin simular respuesta.")
}
