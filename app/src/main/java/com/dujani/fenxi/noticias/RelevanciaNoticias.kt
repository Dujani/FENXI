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
        "ballena", "whale", "flujos", "inflows", "outflows"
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
