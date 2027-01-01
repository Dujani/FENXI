// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.nucleo.NewsItem
import java.text.Normalizer

/** Fase 217 correccion menor: hackeos y robos solo
 *  referentes al mercado y clasificacion de noticias
 *  con la IA disponible sin enviar datos fuera.
 *  Un robo comun sin relacion con exchange, protocolo,
 *  puente, billetera de empresa del mercado, fondos de
 *  una plataforma, activo o empresa cotizada queda
 *  fuera; no se inventa monto ni activo. */
object Fase217NoticiasCore {
    private fun norm(t: String): String =
        Normalizer.normalize(t.lowercase(),
            Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    private val DELITO = listOf("hack", "hackeo",
        "exploit", "robo", "robado", "robada", "stolen",
        "drained", "vulneracion", "breach", "ataque")
    private val MERCADO = listOf("exchange",
        "protocolo", "protocol", "puente", "bridge",
        "billetera", "wallet", "plataforma", "platform",
        "fondos", "funds", "cripto", "crypto", "bitcoin",
        "ethereum", "token", "defi", "binance",
        "coinbase", "kraken", "bybit", "okx", "banco",
        "bank", "bolsa", "acciones", "cotiza",
        "empresa", "company", "mercado", "market",
        "stablecoin", "usdt", "usdc", "solana", "xrp",
        "mt. gox", "mt gox", "arkham", "lookonchain")

    fun esDelito217(texto: String): Boolean {
        val t = norm(texto)
        return DELITO.any { it in t }
    }

    /** True solo si el hackeo/robo afecta al mercado. */
    fun esHackRoboMercado217(texto: String): Boolean {
        val t = norm(texto)
        return esDelito217(t) &&
            MERCADO.any { it in t }
    }

    fun promptClasificacion217(
        noticias: List<NewsItem>): String =
        "Clasifica cada noticia SOLO con lo que el " +
        "titular nombra, sin inventar activo, monto ni " +
        "causalidad. Una linea por noticia con este " +
        "formato exacto: N|ACTIVO O MERCADO|SECTOR|" +
        "SENTIMIENTO (POSITIVO, NEGATIVO O NEUTRO)|" +
        "IMPACTO (ALTO, MEDIO O BAJO). Si es hackeo o " +
        "robo, solo clasificalo si afecta a un " +
        "exchange, protocolo, puente, billetera de " +
        "empresa del mercado, fondos de una plataforma " +
        "o activo; un robo comun se marca FUERA.\n" +
        noticias.mapIndexed { i, n ->
            (i + 1).toString() + ". " + n.titulo
        }.joinToString("\n")

    /** Fase 231: prompt reforzado para el unico
     *  reintento cuando la IA responde razonamiento
     *  (muchas veces en ingles) en vez de las lineas
     *  pedidas. Sin razonamiento, sin explicaciones. */
    fun promptReintento231(
        noticias: List<NewsItem>): String =
        "Responde SOLO con las lineas del formato, " +
        "sin razonamiento, sin explicaciones y sin " +
        "texto antes ni despues. Una linea por " +
        "noticia, formato exacto: N|ACTIVO O " +
        "MERCADO|SECTOR|SENTIMIENTO (POSITIVO, " +
        "NEGATIVO O NEUTRO)|IMPACTO (ALTO, MEDIO O " +
        "BAJO).\n" +
        noticias.mapIndexed { i, n ->
            (i + 1).toString() + ". " + n.titulo
        }.joinToString("\n")

    /** Fase 239: prompt minimo de UNA noticia.
     *  Causa raiz de «IA NO USADA» tras 14 llamadas:
     *  los modelos de razonamiento responden prosa
     *  sin lineas numeradas y el parser exigia
     *  numero de noticia; pedir solo dos palabras
     *  hace la respuesta aprovechable casi siempre. */
    fun promptUna239(noticia: NewsItem): String =
        "Clasifica esta noticia de mercado solo con " +
        "lo que el titular nombra, sin inventar. " +
        "Responde SOLO con dos palabras separadas " +
        "por |: SENTIMIENTO (POSITIVO, NEGATIVO o " +
        "NEUTRO) y IMPACTO (ALTO, MEDIO o BAJO). " +
        "Ejemplo: NEGATIVO|ALTO. Sin razonamiento, " +
        "sin explicaciones.\nTitular: " + noticia.titulo

    private fun sentimiento231(t: String): String? =
        when {
            // Fase 236: tambien positively/negatively
            // y favorable/desfavorable del razonamiento.
            Regex("(?i)\\b(positive|positively|positivo|" +
                "positiva|bullish|alcista|favorable|" +
                "optimista|upward)\\b")
                .containsMatchIn(t) -> "POSITIVO"
            Regex("(?i)\\b(negative|negatively|negativo|" +
                "negativa|bearish|bajista|desfavorable|" +
                "pesimista|downward)\\b")
                .containsMatchIn(t) -> "NEGATIVO"
            Regex("(?i)\\b(neutral|neutro|neutra)\\b")
                .containsMatchIn(t) -> "NEUTRO"
            else -> null
        }

    private fun impacto231(t: String): String? = when {
        Regex("(?i)\\b(high|alto|alta|strong|fuerte|" +
            "significativo|significativa|severo|severa)\\b")
            .containsMatchIn(t) -> "ALTO"
        Regex("(?i)\\b(medium|moderate|medio|media|" +
            "moderado|moderada)\\b")
            .containsMatchIn(t) -> "MEDIO"
        Regex("(?i)\\b(low|bajo|baja|weak|debil|" +
            "leve|ligero|ligera|menor)\\b")
            .containsMatchIn(t) -> "BAJO"
        else -> null
    }

    private fun campo231(t: String,
        etiquetas: String): String? =
        Regex("(?i)(?:" + etiquetas + ")\\s*[:=]\\s*" +
            "([^|,;\\-\\n]{1,40})").find(t)
            ?.groupValues?.get(1)?.trim()
            ?.trim('.', '*', ' ')?.takeIf {
                it.isNotBlank() }

    /** Fase 231: lee la clasificacion aunque la IA
     *  responda razonamiento en ingles o espanol en
     *  vez del formato exacto. Acepta el formato
     *  N|ACTIVO|SECTOR|SENTIMIENTO|IMPACTO y rescata
     *  lineas numeradas con separadores variados
     *  (|, -, :, ;, comas) extrayendo sentimiento e
     *  impacto en ingles o espanol y activo/sector
     *  solo si la respuesta los nombra etiquetados o
     *  como campos separados; no se inventa ninguno.
     *  Una linea sin sentimiento ni impacto no es
     *  clasificacion aprovechable y no entra. */
    fun leerClasificacion217(texto: String,
        noticias: List<NewsItem>): Map<String, String> {
        if (texto.trim().uppercase()
                .startsWith("ERROR")) return emptyMap()
        val mapa = mutableMapOf<String, String>()
        // Fase 236: rescatar tambien clasificaciones
        // dentro del parrafo de razonamiento, en
        // vinetas, tabla markdown o JSON simple:
        // se trocea antes de cada numero de noticia
        // y se limpian marcas de lista/tabla/JSON.
        val trozos236 = texto
            .replace(Regex("(?i)\"(n|news|noticia|item)\"\\s*:\\s*"), "\n")
            .replace(Regex("(?m)^\\s*[-*•]\\s+"), "")
            .replace(Regex("(?m)^\\s*\\|\\s*"), "")
            .replace(Regex("(?<=[.;])\\s+(?=(?:news|noticia|item)?\\s*#?\\d{1,2}\\s*[.):|\\-])", RegexOption.IGNORE_CASE), "\n")
        trozos236.lineSequence().forEach { cruda ->
            val linea = cruda.trim()
                .trim('*', '#', ' ', '{', '}', '[', ']', ',')
            if (linea.isBlank()) return@forEach
            val num = Regex(
                "(?i)^(?:news|noticia|item|n)?\\s*" +
                    "#?(\\d{1,2})\\s*[.):|\\-]")
                .find(linea) ?: return@forEach
            val n = num.groupValues[1].toIntOrNull()
                ?: return@forEach
            val item = noticias.getOrNull(n - 1)
                ?: return@forEach
            if (item.enlace in mapa) return@forEach
            val resto = linea.substring(num.range.last + 1)
            val partes = resto.split("|")
                .map { it.trim() }
                .filter { it.isNotBlank() }
            if (partes.size >= 4 &&
                sentimiento231(resto) != null) {
                mapa[item.enlace] = partes
                    .joinToString(" · ").uppercase()
                    .replace("POSITIVELY", "POSITIVO")
                    .replace("NEGATIVELY", "NEGATIVO")
                    .replace("POSITIVE", "POSITIVO")
                    .replace("NEGATIVE", "NEGATIVO")
                    .replace("NEUTRAL", "NEUTRO")
                    .replace("HIGH", "ALTO")
                    .replace("MODERATE", "MEDIO")
                    .replace("MEDIUM", "MEDIO")
                    .replace("LOW", "BAJO").take(160)
                return@forEach
            }
            val sent = sentimiento231(resto)
            val imp = impacto231(resto)
            if (sent == null && imp == null)
                return@forEach
            val campos = resto.split(
                Regex("\\s*[|;,]\\s*|\\s+-\\s+"))
                .map { it.trim().trim('*', ' ') }
                .filter { it.isNotBlank() }
            val activo = campo231(resto,
                "asset|activo|ticker|symbol|simbolo")
                ?: campos.firstOrNull { c ->
                    sentimiento231(c) == null &&
                        impacto231(c) == null &&
                        c.length in 2..30 &&
                        !Regex("(?i)sentiment|impact|" +
                            "sector|classification|" +
                            "clasificacion")
                            .containsMatchIn(c) }
            val sector = campo231(resto, "sector")
                ?: campos.getOrNull(1)?.takeIf { c ->
                    activo != null &&
                        sentimiento231(c) == null &&
                        impacto231(c) == null &&
                        c.length in 2..30 }
            val salida = listOfNotNull(
                (activo ?: "MERCADO").uppercase(),
                sector?.uppercase(), sent, imp)
                .joinToString(" · ").take(160)
            mapa[item.enlace] = salida
        }
        // Fase 239: UNA sola noticia pedida: el
        // sentimiento/impacto que la IA nombre en
        // cualquier parte de su respuesta (aunque
        // sea razonamiento en prosa sin numerar)
        // clasifica esa noticia; no se inventa
        // correspondencia porque solo hay una.
        if (mapa.isEmpty() && noticias.size == 1) {
            val sent239 = sentimiento231(texto)
            val imp239 = impacto231(texto)
            if (sent239 != null || imp239 != null)
                mapa[noticias[0].enlace] = listOfNotNull(
                    "MERCADO", sent239, imp239)
                    .joinToString(" · ").take(160)
        }
        // Fase 236: lista sin numerar solo si el
        // numero de lineas con sentimiento cuadra
        // exactamente con las noticias pedidas; en
        // orden, sin inventar correspondencias.
        if (mapa.isEmpty()) {
            val lineas = trozos236.lineSequence()
                .map { it.trim().trim('*', '#', ' ') }
                .filter { it.isNotBlank() &&
                    sentimiento231(it) != null }
                .toList()
            if (lineas.size == noticias.size &&
                lineas.isNotEmpty()) {
                noticias.forEachIndexed { i, item ->
                    val l = lineas[i]
                    mapa[item.enlace] = listOfNotNull(
                        "MERCADO", sentimiento231(l),
                        impacto231(l))
                        .joinToString(" · ").take(160)
                }
            }
        }
        return mapa
    }

    /** Fase 231: motivo exacto en espanol cuando de
     *  verdad no hay clasificacion aprovechable; el
     *  razonamiento en ingles nunca se vuelca como
     *  resultado ni como motivo. */
    fun motivoNoUsable231(texto: String,
        reintentoHecho: Boolean): String {
        val t = texto.trim()
        return when {
            t.isBlank() ->
                "LA IA NO DEVOLVIÓ TEXTO"
            // Fase 240: causa raiz de que siguiera
            // «IA NO USADA» tras 14 llamadas: las
            // respuestas eran estados/errores del
            // motor (sin modelo, motor integrado sin
            // responder, sin alcance, pausado...) y
            // este motivo los disfrazaba de
            // «razonamiento». Ahora el motivo exacto
            // es el estado real que devolvio la IA.
            listOf("SIN MODELO", "MOTOR INTEGRADO",
                "SIN ALCANCE", "PAUSADO", "DETENIDO",
                "REPOSITORIO PRINCIPAL",
                "MODELO LOCAL YA NO",
                "SIN TEXTO UTILIZABLE",
                "RESPUESTA RECIBIDA",
                "INFERENCIA CANCELADA").any {
                t.uppercase().startsWith(it) } ->
                t.substringBefore("\n").trim()
                    .uppercase().take(140)
            t.uppercase().startsWith("ERROR") ->
                "LA IA RESPONDIÓ CON ERROR (" +
                    t.substringAfter(":", t)
                        .trim().take(80) + ")"
            reintentoHecho ->
                "LA IA RESPONDIÓ CON RAZONAMIENTO " +
                    "SIN CLASIFICACIÓN APROVECHABLE " +
                    "TRAS UN REINTENTO CON EL FORMATO " +
                    "EXACTO"
            else ->
                "LA IA RESPONDIÓ SIN CLASIFICACIÓN " +
                    "APROVECHABLE"
        }
    }
}
