// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

/**
 * Fase 247: ingenieria API inversa automatica en
 * TODA la aplicacion, no solo en Ballenas.
 *
 * El motor escanea en vivo los registros reales de
 * fuentes de la aplicacion (catalogo de APIs,
 * APIs personalizadas agregadas por el usuario,
 * proveedores ballenas y fuentes de Noticias):
 * cada fuente nueva que se agregue a cualquiera de
 * esos registros entra automaticamente en el
 * escaneo sin tocar este motor. Cada faltante se
 * lista uno por uno con su apartado, motivo exacto
 * y accion real: API publica sin clave verificada,
 * guardar tu clave en Keystore, o Descubrir API
 * (motor reverse245: captura, endpoints, cliente
 * Kotlin y collector) solo en sitio tuyo o con
 * autorizacion documentada. Nunca inventa claves
 * ni endpoints, nunca salta login, captcha ni
 * verificacion en dos pasos, nunca hace scraping
 * contra terminos.
 */
object MotorReverse247Core {

    /** Apartados que el motor vigila, uno por uno. */
    val apartados247 = listOf(
        "INICIO", "RADAR", "NOTICIAS", "BALLENAS",
        "MERCADO", "ALERTAS", "AUTO TRADING",
        "SIMULADOR", "ANACRONÍA", "IA",
        "SECCIONES", "AJUSTES")

    data class Fuente247(
        val id: String,
        val nombre: String,
        /** Apartado principal que la usa. */
        val apartado: String,
        /** Otros apartados que alimenta. */
        val alimenta: List<String>,
        val categoria: String,
        val url: String,
        val anfitrion: String,
        val estado: ApisFaltantes246Core.EstadoApi246,
        val endpointPublico: String,
        val motivoExacto: String,
        val objetivo: String
    )

    data class Faltante247(
        val fuente: Fuente247,
        val accion: ApisFaltantes246Core.AccionApi246
    )

    data class Resumen247(
        val total: Int,
        val publicas: Int,
        val conClaveGuardada: Int,
        val faltantes: List<Faltante247>
    ) {
        fun faltantesDe(apartado: String) =
            faltantes.filter {
                it.fuente.apartado == apartado ||
                    apartado in it.fuente.alimenta
            }
    }

    private fun anfitrionDe(url: String): String =
        url.removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/").substringBefore("?")

    /** Categoria del catalogo -> apartados que usa. */
    fun apartadosDeCategoria247(
        categoria: String
    ): Pair<String, List<String>> = when (categoria) {
        "Precios" -> "MERCADO" to listOf(
            "INICIO", "RADAR", "ALERTAS",
            "AUTO TRADING", "SIMULADOR", "ANACRONÍA")
        "Mercados" -> "MERCADO" to listOf(
            "INICIO", "RADAR", "SIMULADOR", "ANACRONÍA")
        "Exchanges" -> "AUTO TRADING" to listOf(
            "MERCADO", "RADAR", "ANACRONÍA")
        "Derivados" -> "MERCADO" to listOf(
            "AUTO TRADING", "ANACRONÍA", "ALERTAS")
        "Ballenas", "On-chain", "Exploradores" ->
            "BALLENAS" to listOf("ALERTAS", "ANACRONÍA")
        "Sentimiento" -> "INICIO" to listOf(
            "RADAR", "IA", "ANACRONÍA")
        "DeFi" -> "MERCADO" to listOf("BALLENAS")
        "Flujo ETF" -> "MERCADO" to listOf(
            "NOTICIAS", "ANACRONÍA")
        "Institucional" -> "NOTICIAS" to listOf(
            "MERCADO", "IA")
        "Notificaciones" -> "ALERTAS" to listOf("AJUSTES")
        "Inteligencia Artificial" -> "IA" to listOf(
            "NOTICIAS", "AUTO TRADING", "ANACRONÍA")
        "Servidor 24/7" -> "AJUSTES" to listOf(
            "ALERTAS", "AUTO TRADING")
        "Personalizadas" -> "SECCIONES" to listOf("AJUSTES")
        else -> "SECCIONES" to listOf("AJUSTES")
    }

    /** Fuente del catalogo de APIs (incluye las
     *  personalizadas: fuente nueva = escaneo nuevo). */
    fun desdeCatalogo247(
        id: String, nombre: String, categoria: String,
        urlVerificacion: String, pideClave: Boolean,
        docs: String, aporta: String
    ): Fuente247 {
        val (apartado, alimenta) =
            apartadosDeCategoria247(categoria)
        val sitio = docs.ifBlank { urlVerificacion }
        return Fuente247(
            id, nombre, apartado, alimenta, categoria,
            sitio, anfitrionDe(sitio),
            if (pideClave)
                ApisFaltantes246Core.EstadoApi246
                    .FALTA_TU_CLAVE
            else ApisFaltantes246Core.EstadoApi246
                .PUBLICA_SIN_CLAVE,
            if (pideClave) "" else urlVerificacion,
            if (pideClave)
                "PRÓXIMAMENTE · FALTA TU CLAVE API de " +
                    "$nombre; guardala en Keystore o usa " +
                    "Descubrir API solo en sitio tuyo o " +
                    "autorizado"
            else "API publica sin clave: $aporta",
            "Datos de $nombre ($aporta) para $apartado")
    }

    /** Proveedor ballenas ya verificado en fase 246. */
    fun desdeBallenas247(
        p: ApisFaltantes246Core.Proveedor246
    ): Fuente247 = Fuente247(
        p.id, p.nombre, "BALLENAS",
        listOf("ALERTAS", "ANACRONÍA"),
        "Ballenas", p.sitio, p.anfitrion, p.estado,
        p.endpointPublico, p.motivoExacto, p.objetivo)

    /**
     * Fuente de Noticias: RSS publico sin clave es
     * API publica verificada (feeds verificados en
     * vivo, docs/FUENTES.md); pagina HTML oficial
     * sin RSS no tiene API publica: Descubrir API
     * solo en sitio tuyo o autorizado.
     */
    fun desdeNoticias247(
        nombre: String, url: String,
        categoria: String, tipo: String
    ): Fuente247 {
        val id = "noticia-" + nombre.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
        val esRss = tipo == "RSS" || tipo == "NETFLIX"
        return Fuente247(
            id, nombre, "NOTICIAS",
            listOf("IA", "ALERTAS", "ANACRONÍA"),
            "Noticias · $categoria", url,
            anfitrionDe(url),
            if (esRss)
                ApisFaltantes246Core.EstadoApi246
                    .PUBLICA_SIN_CLAVE
            else ApisFaltantes246Core.EstadoApi246
                .SIN_API_PUBLICA,
            if (esRss) url else "",
            if (esRss)
                "Fuente publica sin clave verificada " +
                    "($tipo): titulares reales de $nombre"
            else "Sin RSS ni API publica oficial: " +
                "se lee su pagina oficial; Descubrir " +
                "API solo en sitio tuyo o autorizado",
            "Titulares y datos de $nombre para NOTICIAS")
    }

    /**
     * Escaneo automatico completo: deduplica por id
     * (catalogo y ballenas comparten proveedores),
     * publica sin clave no es faltante, con clave
     * guardada en Keystore tampoco; el resto es
     * faltante uno por uno con accion real.
     */
    fun escanear247(
        fuentes: List<Fuente247>,
        clavesGuardadas: Set<String>
    ): Resumen247 {
        val unicas = fuentes.distinctBy { it.id }
        var publicas = 0
        var conClave = 0
        val faltantes = unicas.mapNotNull { f ->
            when {
                f.estado == ApisFaltantes246Core
                    .EstadoApi246.PUBLICA_SIN_CLAVE -> {
                    publicas++; null }
                f.id in clavesGuardadas -> {
                    conClave++; null }
                f.estado == ApisFaltantes246Core
                    .EstadoApi246.SIN_API_PUBLICA ->
                    Faltante247(f, ApisFaltantes246Core
                        .AccionApi246
                        .DESCUBRIR_API_SITIO_AUTORIZADO)
                else -> Faltante247(f,
                    ApisFaltantes246Core.AccionApi246
                        .GUARDAR_CLAVE_KEYSTORE)
            }
        }
        return Resumen247(unicas.size, publicas,
            conClave, faltantes)
    }

    val limites247 = listOf(
        "Automatico en toda la aplicacion: cada fuente nueva entra sola al escaneo.",
        "No inventa claves ni endpoints.",
        "No salta inicios de sesion, captchas ni verificacion en dos pasos.",
        "Descubrir API solo en sitio tuyo o con autorizacion documentada.",
        "Sin clave donde la API la pide: PRÓXIMAMENTE rojo con motivo exacto.",
        "Las claves viven en Keystore, nunca en logs ni repositorio."
    )
}
