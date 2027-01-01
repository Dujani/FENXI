// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias

import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.nucleo.Motor224

/**
 * Fase 114: solo noticias que afectan al mercado.
 * Fuera futbol, deportes, bienestar, entretenimiento y
 * demas temas sin efecto de mercado, aunque vengan de
 * fuentes generales (BBC Mundo, El Pais, The Guardian).
 * Una noticia de esos temas solo se queda si trae senal
 * fuerte de mercado: empresa que cotiza, acciones,
 * resultados, contrato o patrocinio con cifras, ETF,
 * regulacion o activo afectado. Sin inventar: es filtro
 * local transparente por palabras, declarado aqui.
 */
object RelevanciaNoticias114 {
    private val IRRELEVANTES = listOf(
        // Futbol y deportes
        "futbol", "football", "soccer", "liga mx", "champions",
        "mundial de futbol", "world cup", "gol", "goles",
        "delantero", "portero", "entrenador del", "fichaje",
        "deporte", "deportes", "sports", "olimpiadas",
        "olympics", "tenis", "tennis", "boxeo", "boxing",
        "formula 1", "formula one", "nba", "nfl", "beisbol",
        "baseball", "atleta", "maraton", "ciclismo",
        // Bienestar y salud sin mercado
        "bienestar", "wellness", "yoga", "meditacion",
        "mindfulness", "dieta", "nutricion", "receta",
        "recetas", "cocina", "horoscopo", "astrologia",
        "sueno", "dormir mejor", "ejercicio en casa",
        "salud mental", "autoayuda",
        // Entretenimiento y sociedad
        "celebridad", "celebrity", "famoso", "famosa",
        "reality show", "concierto", "cantante", "actor",
        "actriz", "pelicula", "serie de television",
        "videojuego", "gaming", "streamer", "influencer",
        "moda", "fashion", "belleza", "turismo", "viajes",
        "clima de hoy", "pronostico del tiempo", "weather forecast"
    )

    private val SENAL_MERCADO = listOf(
        "bitcoin", "btc", "ethereum", "cripto", "crypto",
        "bolsa", "mercado", "mercados", "market", "acciones",
        "stock", "stocks", "shares", "precio", "price",
        "inversion", "inversores", "investors", "trading",
        "etf", "banco", "bank", "inflacion", "inflation",
        "tasas", "interest rate", "reserva federal",
        "federal reserve", "banxico", "banco central",
        "central bank", "regulacion", "regulation", "sec",
        "cftc", "demanda", "lawsuit", "resultados",
        "earnings", "ingresos", "revenue", "ganancias",
        "perdidas", "contrato", "contract", "patrocinio",
        "sponsorship", "acuerdo", "deal", "fusion",
        "adquisicion", "acquisition", "quiebra", "bankruptcy",
        "arancel", "tariff", "petroleo", "oil", "oro",
        "gold", "dolar", "dollar", "peso mexicano",
        "nasdaq", "s&p", "dow jones", "indice bursatil",
        "empresa", "company", "companies", "cotiza", "wall street",
        "ipo", "tokenize", "tokeniza", "salida a bolsa",
        "economia", "economy", "pib", "gdp", "empleo",
        "jobs report", "desempleo", "recesion", "recession",
        "inteligencia artificial", "artificial intelligence",
        "semiconductor", "chip", "nvidia", "apple",
        "microsoft", "google", "amazon", "tesla", "meta",
        "netflix", "openai", "anthropic", "coinbase",
        "binance", "blackrock", "hack", "hackeo",
        "mt. gox", "mt gox", "arkham", "lookonchain",
        "ballena", "whale", "flujos", "inflows", "outflows",
        // Fase 242: pandemias/brotes con efecto mercado
        "pandemia", "pandemic", "covid", "brote",
        "outbreak", "emergencia sanitaria",
        "health emergency", "cuarentena", "quarantine",
        "confinamiento", "lockdown", "oms", "who"
    )

    // Fase 115 punto 3: filtrado de noticias en Rust.
    private fun contiene(texto: String, palabras: List<String>) =
        MotorRust115.contienePalabra(texto, palabras)

    /** True solo si la noticia afecta al mercado. */
    fun afectaMercado(item: NewsItem): Boolean {
        // Fase 217: hackeo/robo solo si es de mercado;
        // un robo comun queda fuera aunque venga de una
        // fuente general.
        val texto217 = item.titulo + " " + item.resumen
        if (Fase217NoticiasCore.esDelito217(texto217))
            return Fase217NoticiasCore
                .esHackRoboMercado217(texto217) ||
                item.empresa.isNotBlank()
        if (item.primaria || item.empresa.isNotBlank())
            return true
        val texto = sinAcentos(item.titulo + " " +
            item.tituloTraducido + " " + item.resumen + " " +
            item.resumenTraducido)
        val mercado = contiene(texto, SENAL_MERCADO) ||
            activosEnTexto(texto).isNotEmpty()
        // Fase 242: pandemia/brote que afecta a un
        // pais o mundialmente entra por su impacto
        // real en mercados/sectores/activos; una
        // nota de salud sin efecto no entra.
        if (Pandemias242.esPandemia242(texto))
            return Pandemias242.afecta242(texto) ||
                mercado
        if (contiene(texto, IRRELEVANTES)) {
            // Deporte/bienestar solo entra con senal fuerte
            // de empresa o cifras de mercado, no por nombrar
            // una marca de paso.
            val fuerte = contiene(texto, listOf(
                "acciones", "shares", "stock", "resultados",
                "earnings", "contrato", "contract",
                "patrocinio", "sponsorship", "millones de dolares",
                "million dollars", "cotiza", "bolsa",
                "inversion de", "investment"))
            return fuerte && mercado
        }
        return mercado
    }

    fun filtrar(items: List<NewsItem>): List<NewsItem> =
        items.filter { afectaMercado(it) }

    /** Fase 224 grupo 12: relevancia en lote Rust
     *  (op 12) con respaldo Kotlin. Por noticia:
     *  impacto base, edad en horas reales,
     *  fuentes que la cuentan y activos
     *  afectados; devuelve los scores en el
     *  mismo orden de entrada (el lote tambien
     *  devuelve los indices ordenados, que aqui
     *  no mandan: el orden de Noticias es impacto
     *  vivo continuo y fecha, esto desempata). */
    fun puntuaciones224(
        impactos: List<Double>,
        edadesHoras: List<Double>,
        fuentes: List<Int>,
        afectados: List<Int>): List<Double> {
        val n = minOf(impactos.size, edadesHoras.size,
            fuentes.size, afectados.size)
        if (n == 0) return emptyList()
        val datos = DoubleArray(1 + 4 * n)
        datos[0] = n.toDouble()
        for (i in 0 until n) {
            datos[1 + 4 * i] = impactos[i]
            datos[2 + 4 * i] = edadesHoras[i]
            datos[3 + 4 * i] = fuentes[i].toDouble()
            datos[4 + 4 * i] = afectados[i].toDouble() }
        val r = com.dujani.fenxi.nucleo.Motor224
            .lote(12, datos)
        return if (r.size == 2 * n)
            r.drop(n) else List(n) { 0.0 }
    }
}


/** Fase 242: noticias de pandemias y brotes
 *  (covid u otro) que afectan a un pais o
 *  mundialmente, con impacto real en mercados,
 *  sectores y activos. Sin noticias sin efecto
 *  ni inventar: entra solo con alcance pais/
 *  mundial, emergencia, cuarentena/cierre o
 *  señal de mercado, y se clasifica tambien
 *  por la IA de Noticias ya existente. */
object Pandemias242 {
    private val CLAVES = listOf(
        "pandemia", "pandemic", "covid",
        "coronavirus", "brote", "outbreak",
        "epidemia", "epidemic", "virus",
        "emergencia sanitaria", "health emergency",
        "cuarentena", "quarantine",
        "confinamiento", "lockdown",
        "gripe aviar", "bird flu", "ebola",
        "viruela", "mpox", "sarampion", "measles")
    private val ALCANCE = listOf(
        "mundial", "global", "worldwide", "pais",
        "country", "nacional", "national",
        "emergencia", "emergency", "oms",
        "cuarentena", "quarantine",
        "confinamiento", "lockdown", "cierre",
        "closure", "frontera", "border",
        "hospitales", "hospitals", "muertes",
        "deaths", "contagios", "infections",
        "vacuna", "vaccine", "aerolineas",
        "airlines", "turismo", "tourism",
        "bolsa", "mercado", "market", "economia",
        "economy", "petroleo", "oil")
    fun esPandemia242(texto: String): Boolean {
        val t = texto.lowercase()
        return CLAVES.any { it in t }
    }
    fun afecta242(texto: String): Boolean {
        val t = texto.lowercase()
        return esPandemia242(t) &&
            ALCANCE.any { it in t }
    }
    fun etiqueta242(texto: String): String? =
        if (afecta242(texto))
            "PANDEMIA/BROTE · IMPACTO MERCADOS · " +
                "SECTORES VIAJES/SALUD/ENERGÍA/" +
                "BOLSAS/CRIPTO"
        else null
}
