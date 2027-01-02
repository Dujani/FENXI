// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.datos


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.GZIPInputStream
import com.dujani.fenxi.analisis.EventoMacro
import com.dujani.fenxi.analisis.SerieActivo
import com.dujani.fenxi.analisis.parseCalendarioBea
import com.dujani.fenxi.analisis.parseCalendarioFomc
import com.dujani.fenxi.analisis.parseKrakenFuturos
import com.dujani.fenxi.analisis.parseKrakenOhlcDiario
import com.dujani.fenxi.analisis.parseKrakenProfundidad
import com.dujani.fenxi.analisis.parseYahooHistorico
import com.dujani.fenxi.ballenas.parseBlockchainCom117
import com.dujani.fenxi.ballenas.parseHorizon
import com.dujani.fenxi.ballenas.parseKrakenTrades
import com.dujani.fenxi.ballenas.parseMempoolRecientes
import com.dujani.fenxi.ballenas.parseXrplLedger
import com.dujani.fenxi.graficas.GraficosVelas
import com.dujani.fenxi.graficas.IdentidadSerieGrafica
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.MapaCalor194
import com.dujani.fenxi.graficas.MiedoCodicia
import com.dujani.fenxi.graficas.TemporalidadVelasCore
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.graficas.normalizarVelas224
import com.dujani.fenxi.graficas.parseBinanceVelas99
import com.dujani.fenxi.graficas.parseCoinGeckoVelas99
import com.dujani.fenxi.graficas.parseKrakenVelas
import com.dujani.fenxi.graficas.parseYahooVelas
import com.dujani.fenxi.mercados.Exchanges226
import com.dujani.fenxi.mercados.ItemCatalogo
import com.dujani.fenxi.mercados.parseBinance24h
import com.dujani.fenxi.mercados.parseBinanceKlines93
import com.dujani.fenxi.mercados.parseCoinGeckoChart
import com.dujani.fenxi.mercados.MercadosUnificados248
import com.dujani.fenxi.mercados.parseCoinGeckoMarkets
import com.dujani.fenxi.mercados.parseCoinGeckoMarketsQuotes
import com.dujani.fenxi.mercados.parseCoinGeckoPrecios
import com.dujani.fenxi.mercados.parseCoinGeckoSearch
import com.dujani.fenxi.mercados.parseCoinMarketCap92
import com.dujani.fenxi.mercados.parseTwelveData92
import com.dujani.fenxi.mercados.velasDesdePrecios
import com.dujani.fenxi.nucleo.ACTIVOS
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.nucleo.ProviderStatus
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.nucleo.parseKrakenOhlc
import com.dujani.fenxi.nucleo.parseYahooChart
import com.dujani.fenxi.analisis.FuenteVwap83
import com.dujani.fenxi.analisis.InteresAbierto
import com.dujani.fenxi.analisis.ProfundidadLibro
import com.dujani.fenxi.analisis.Stablecoins
import com.dujani.fenxi.analisis.fuentesVwap83
import com.dujani.fenxi.analisis.parseCalendarioBce
import com.dujani.fenxi.analisis.parseDefiLlamaStablecoins
import com.dujani.fenxi.analisis.vwap82
import com.dujani.fenxi.ballenas.DesequilibrioLibro
import com.dujani.fenxi.ballenas.FilingInsider
import com.dujani.fenxi.ballenas.MovimientoGrande
import com.dujani.fenxi.ballenas.parseBlockscout
import com.dujani.fenxi.ballenas.parseBlockstreamRecientes117
import com.dujani.fenxi.ballenas.parseHedera
import com.dujani.fenxi.ballenas.parseKrakenDepth
import com.dujani.fenxi.ballenas.parseSecForm4
import com.dujani.fenxi.graficas.GraficosVelasCore
import com.dujani.fenxi.graficas.LibroCompatibleGrafica
import com.dujani.fenxi.graficas.agregarVelas
import com.dujani.fenxi.graficas.parseMiedoCodicia
import com.dujani.fenxi.mercados.parseAlphaVantage92
import com.dujani.fenxi.mercados.parseKrakenOhlcSerie93
import com.dujani.fenxi.mercados.parseKrakenTickerDef
import com.dujani.fenxi.mercados.parseYahooScreener
import com.dujani.fenxi.mercados.parseYahooSearch
import com.dujani.fenxi.nucleo.PuntoGrafico
import com.dujani.fenxi.nucleo.deduplicar
import com.dujani.fenxi.nucleo.parseKrakenOhlcPuntos
import com.dujani.fenxi.nucleo.parseKrakenTicker
import com.dujani.fenxi.nucleo.parseNetflixOficial96
import com.dujani.fenxi.nucleo.parseOficialHtml96
import com.dujani.fenxi.nucleo.parseRss
import com.dujani.fenxi.nucleo.parseYahooPuntos

data class ResultadoRed(
    val quotes: List<Quote>, val news: List<NewsItem>,
    val estados: List<ProviderStatus>,
    val miedoCodicia: MiedoCodicia? = null
)

object Red {
    /** Fase 92: claves de Dujani (boveda) para CoinMarketCap,
     *  Twelve Data y Alpha Vantage. Sin clave guardada esas
     *  fuentes no se llaman y no se inventa su dato. */
    @Volatile var clavesPrecio92: Map<String, String> = emptyMap()

    // Corrección 0.4.1: antes todo era secuencial (30 peticiones de
    // precios+noticias y 12 de series, una tras otra, y la pantalla no
    // pintaba hasta terminar la última). Ahora cada fuente va en
    // paralelo con timeout corto y avisa en cuanto responde para que
    // la interfaz pinte por partes sobre la caché.
    internal fun getPublico(url: String): Pair<String, Long> = get(url)

    internal fun postPublico(url: String, cuerpoJson: String): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 6000
        con.readTimeout = 12000
        con.requestMethod = "POST"
        con.doOutput = true
        con.setRequestProperty("User-Agent", "FENXI/0.4 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty("Content-Type", "application/json")
        con.setRequestProperty("Accept-Encoding", "gzip")
        try {
            con.outputStream.use { it.write(cuerpoJson.toByteArray(Charsets.UTF_8)) }
            val codigo = con.responseCode
            val crudo = if (codigo in 200..299) con.inputStream else con.errorStream
            val flujo = if (con.contentEncoding?.contains("gzip", true) == true) {
                GZIPInputStream(crudo)
            } else crudo
            val texto = BufferedReader(InputStreamReader(flujo, Charsets.UTF_8))
                .use { it.readText() }
            if (codigo !in 200..299) throw IllegalStateException("HTTP $codigo")
            return texto to (System.currentTimeMillis() - inicio)
        } finally {
            con.disconnect()
        }
    }

    private fun get(url: String): Pair<String, Long> {
        val inicio = System.currentTimeMillis()
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 4000
        con.readTimeout = 6000
        con.setRequestProperty("User-Agent", "FENXI/0.4 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty("Accept", "application/json, application/rss+xml, text/xml")
        con.setRequestProperty("Accept-Encoding", "gzip")
        try {
            val codigo = con.responseCode
            val crudo = if (codigo in 200..299) con.inputStream else con.errorStream
            val flujo = if (con.contentEncoding?.contains("gzip", true) == true) {
                GZIPInputStream(crudo)
            } else crudo
            // Fase 114: tope de lectura. Una fuente lenta o
            // gigante ya no llena la memoria ni cierra la app.
            val texto = BufferedReader(InputStreamReader(flujo, Charsets.UTF_8)).use { lector ->
                val sb = StringBuilder()
                val bufer = CharArray(8192)
                while (sb.length < 2_000_000) {
                    val leidos = lector.read(bufer)
                    if (leidos < 0) break
                    sb.append(bufer, 0, leidos)
                }
                sb.toString()
            }
            if (codigo !in 200..299) throw IllegalStateException("HTTP $codigo")
            return texto to (System.currentTimeMillis() - inicio)
        } finally {
            con.disconnect()
        }
    }

    /** Yahoo: query1 y, si falla (429 visto en vivo), query2. */
    internal fun getYahoo(ruta: String): Pair<String, Long> {
        return try {
            get("https://query1.finance.yahoo.com$ruta")
        } catch (e: Exception) {
            get("https://query2.finance.yahoo.com$ruta")
        }
    }

    data class Feed(
        val nombre: String, val url: String, val idioma: String,
        val categoria: String, val primaria: Boolean = false,
        // Fase 96: publicacion oficial de la propia empresa:
        // empresa, pais y tipo de sala de prensa. Sin lista
        // fija cerrada: cada empresa de Mercados con fuente
        // oficial verificada entra aqui; la que no la tenga
        // se declara sin fuente oficial, no se inventa.
        val empresa: String = "", val pais: String = "",
        val tipo96: String = "RSS", val ruta96: String = ""
    )

    // Verificados en vivo el 2026-12-17 (docs/FUENTES.md). Solo RSS
    // públicos gratuitos sin clave; el contenido es de cada medio.
    private val feeds = listOf(
        Feed("Cointelegraph", "https://cointelegraph.com/rss", "EN", "Cripto"),
        // Fase 217: CriptoNoticias en espanol, RSS
        // verificado en vivo el 2026-12-29; por aqui
        // entra, por ejemplo, Mt. Gox en espanol.
        Feed("CriptoNoticias",
            "https://www.criptonoticias.com/feed/",
            "ES", "Cripto"),
        Feed("Decrypt", "https://decrypt.co/feed", "EN", "Cripto"),
        Feed("The Block", "https://www.theblock.co/rss.xml", "EN", "Cripto"),
        Feed("CoinDesk", "https://www.coindesk.com/arc/outboundfeeds/rss/", "EN", "Cripto"),
        Feed("BBC Mundo", "https://feeds.bbci.co.uk/mundo/rss.xml", "ES", "Mercados"),
        Feed("El Economista", "https://www.eleconomista.com.mx/rss/ultimas-noticias", "ES", "Mercados"),
        Feed(
            "El País Economía",
            "https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/section/economia/portada",
            "ES", "Mercados"
        ),
        Feed("Investing.com", "https://www.investing.com/rss/news.rss", "EN", "Mercados"),
        Feed("BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml", "EN", "Mercados"),
        Feed(
            "Reserva Federal", "https://www.federalreserve.gov/feeds/press_monetary.xml",
            "EN", "Macro", primaria = true
        ),
        Feed(
            "BCE", "https://www.ecb.europa.eu/rss/press.html",
            "EN", "Macro", primaria = true
        ),
        Feed(
            "SEC", "https://www.sec.gov/news/pressreleases.rss",
            "EN", "Regulación", primaria = true
        ),
        Feed(
            "CFTC", "https://www.cftc.gov/RSS/RSSGP/rssgp.xml",
            "EN", "Regulación", primaria = true
        ),
        Feed("BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "EN", "Geopolítica"),
        Feed("The Guardian", "https://www.theguardian.com/world/rss", "EN", "Geopolítica"),
        Feed("TechCrunch", "https://techcrunch.com/feed/", "EN", "Tecnología"),
        Feed("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "EN", "Tecnología"),
        // Fase 96: publicaciones oficiales de las propias
        // empresas (sala de prensa / sitio oficial), todas
        // primarias: suben por impacto propio aunque el
        // precio aun no se haya movido; el precio confirma.
        // IA: Anthropic no tiene RSS oficial, se lee su
        // pagina oficial de noticias; OpenAI si publica RSS.
        Feed("Anthropic oficial", "https://www.anthropic.com/news",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Anthropic", pais = "Estados Unidos",
            tipo96 = "HTML", ruta96 = "/news/"),
        Feed("OpenAI oficial", "https://openai.com/news/rss.xml",
            "EN", "Oficial empresas", primaria = true,
            empresa = "OpenAI", pais = "Estados Unidos"),
        Feed("Google oficial", "https://blog.google/rss/",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Google (Alphabet)",
            pais = "Estados Unidos"),
        Feed("Microsoft oficial",
            "https://blogs.microsoft.com/feed/",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Microsoft", pais = "Estados Unidos"),
        Feed("Apple oficial",
            "https://www.apple.com/newsroom/rss-feed.rss",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Apple", pais = "Estados Unidos"),
        Feed("NVIDIA oficial", "https://blogs.nvidia.com/feed/",
            "EN", "Oficial empresas", primaria = true,
            empresa = "NVIDIA", pais = "Estados Unidos"),
        Feed("Netflix oficial",
            "https://about.netflix.com/api/data/articles",
            "EN", "Oficial empresas", primaria = true,
            empresa = "Netflix", pais = "Estados Unidos",
            tipo96 = "NETFLIX"),
        Feed("JPMorganChase oficial",
            "https://www.jpmorganchase.com/ir/news",
            "EN", "Oficial empresas", primaria = true,
            empresa = "JPMorganChase", pais = "Estados Unidos",
            tipo96 = "HTML", ruta96 = "/ir/news/")
    )

    /** Fase 247: registro vivo de fuentes de
     *  Noticias para el motor automatico de
     *  ingenieria API inversa en toda la app:
     *  cada fuente nueva agregada arriba entra
     *  sola al escaneo, sin tocar el motor. */
    val fuentesNoticias247: List<Feed> get() = feeds

    private val paresKraken = mapOf(
        "btc" to "XBTUSD", "eth" to "ETHUSD", "xrp" to "XRPUSD",
        "xlm" to "XLMUSD", "hbar" to "HBARUSD", "sol" to "SOLUSD",
        "zec" to "ZECUSD"
    )

    private suspend fun krakenQuotes(
        ahora: Long,
        alRecibir: ((List<Quote>, ProviderStatus) -> Unit)? = null
    ): Pair<List<Quote>, ProviderStatus> =
        coroutineScope {
            try {
                val (json, ms) = get(
                    "https://api.kraken.com/0/public/Ticker?pair=" + paresKraken.values.joinToString(",")
                )
                val base = parseKrakenTicker(json, ahora)
                // 0.4.2: pintar precios YA con el ticker; las velas OHLC
                // llegan después y enriquecen sin bloquear la pantalla.
                alRecibir?.invoke(
                    base,
                    ProviderStatus(
                        "Kraken", true, ms, "Precios de 6 criptomonedas",
                        ahora, "${base.size}/6 activos"
                    )
                )
                val conSerie = base.map { q ->
                    async {
                        val par = paresKraken[q.assetId] ?: return@async q
                        try {
                            val (ohlc, _) = withTimeoutOrNull(8000) {
                                get("https://api.kraken.com/0/public/OHLC?pair=$par&interval=60")
                            } ?: return@async q
                            val serie = parseKrakenOhlc(ohlc)
                            // Fase 96: variacion 24 h REAL
                            // contra el cierre de hace 24 h de
                            // la serie horaria, no contra la
                            // apertura del dia UTC: ZEC subio
                            // de tarde y al cambiar el dia UTC
                            // su variacion se veia chica y la
                            // Senal Destacada no lo detectaba.
                            val cierre24h = serie.cierres
                                .getOrNull(serie.cierres.size - 25)
                            val variacionReal96 =
                                if (cierre24h != null && cierre24h > 0)
                                    (q.precio - cierre24h) /
                                        cierre24h * 100.0
                                else q.variacion24h
                            val enriquecida = q.copy(
                                variacion24h = variacionReal96,
                                serie = serie.cierres, variacion1h = serie.variacion1h,
                                volumenRatio = serie.volumenRatio,
                                velas = parseKrakenVelas(ohlc).takeLast(120) // Fase 99: 24 dejaba ADX/Ichimoku/ATR/Aroon sin velas
                            )
                            alRecibir?.invoke(
                                listOf(enriquecida),
                                ProviderStatus(
                                    "Kraken", true, ms,
                                    "Precios y velas de 6 criptomonedas",
                                    ahora, "${base.size}/6 activos"
                                )
                            )
                            enriquecida
                        } catch (_: Exception) { q }
                    }
                }.awaitAll()
                conSerie to ProviderStatus(
                    "Kraken", true, ms, "Precios y serie horaria de 6 criptomonedas",
                    ahora, "${conSerie.size}/6 activos"
                )
            } catch (e: Exception) {
                emptyList<Quote>() to ProviderStatus(
                    "Kraken", false, 0, "Error: ${e.message}", ahora, "0/6 activos"
                )
            }
        }

    private suspend fun yahooQuotes(
        ahora: Long,
        alRecibir: ((List<Quote>, ProviderStatus) -> Unit)? = null
    ): Pair<List<Quote>, ProviderStatus> =
        coroutineScope {
            val defs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
            val resultados = defs.map { def ->
                async {
                    try {
                        val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                        val (json, ms) = getYahoo(
                            "/v8/finance/chart/$simbolo?range=1mo&interval=60m"
                        )
                        val quote = parseYahooChart(json, def, ahora)
                        // 0.4.2: cada activo pinta en cuanto responde,
                        // sin esperar a los otros seis.
                        alRecibir?.invoke(
                            listOf(quote),
                            ProviderStatus(
                                "Yahoo Finance", true, ms,
                                "Metales, petróleo, índices y divisas (futuros e índices)",
                                ahora, "1/${defs.size} activos"
                            )
                        )
                        quote to ms
                    } catch (_: Exception) { null }
                }
            }.awaitAll()
            val quotes = resultados.mapNotNull { it?.first }
            val ok = quotes.size
            val msMedio = if (ok > 0) resultados.mapNotNull { it?.second }.average().toLong() else 0
            quotes to ProviderStatus(
                "Yahoo Finance", ok > 0, msMedio,
                if (ok == defs.size) "Metales, petróleo, índices y divisas (futuros e índices)"
                else "Parcial: $ok de ${defs.size} activos respondieron",
                ahora, "$ok/${defs.size} activos"
            )
        }

    /**
     * Actualización en paralelo e incremental: [alRecibirPrecios] se
     * llama en cuanto responde Kraken y en cuanto responde Yahoo, y
     * [alRecibirNoticias] con cada feed RSS que llega, para pintar sin
     * esperar a la fuente más lenta. Devuelve el total al terminar.
     */
    /** Miedo y codicia de alternative.me (verificado en vivo 2026-12-17). */
    suspend fun miedoCodicia(): Pair<MiedoCodicia?, ProviderStatus> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            try {
                val (json, ms) = get("https://api.alternative.me/fng/?limit=2")
                val indice = parseMiedoCodicia(json, ahora)
                indice to ProviderStatus(
                    "alternative.me", true, ms,
                    "Índice de miedo y codicia cripto, actualización diaria",
                    ahora, "${indice.valor}/100"
                )
            } catch (e: Exception) {
                null to ProviderStatus(
                    "alternative.me", false, 0,
                    "Error: ${e.message}", ahora, "sin dato"
                )
            }
        }

    suspend fun actualizar(
        incluirNoticias: Boolean = true,
        seguidos: List<AssetDef> = emptyList(),
        alRecibirPrecios: ((List<Quote>, ProviderStatus) -> Unit)? = null,
        alRecibirNoticias: ((List<NewsItem>, ProviderStatus) -> Unit)? = null,
        alRecibirMiedoCodicia: ((MiedoCodicia?, ProviderStatus) -> Unit)? = null
    ): ResultadoRed = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        coroutineScope {
            // 0.4.2: precios y miedo/codicia primero; los 17 RSS ya no
            // compiten por la red ni retrasan Inicio/Mercados.
            val kraken = async { krakenQuotes(ahora, alRecibirPrecios) }
            val yahoo = async { yahooQuotes(ahora, alRecibirPrecios) }
            val miedo = async {
                miedoCodicia().also {
                    alRecibirMiedoCodicia?.invoke(it.first, it.second)
                }
            }
            val seguidosAsync = async {
                quotesSeguidos(seguidos, ahora, alRecibirPrecios)
            }
            val (qKraken, eKraken) = kraken.await()
            val (qYahoo, eYahoo) = yahoo.await()
            val (indice, eMiedo) = miedo.await()
            val (qSeguidos, eSeguidos) = seguidosAsync.await()
            val semaforo = Semaphore(8)
            val rss = (if (incluirNoticias) feeds else emptyList()).map { feed ->
                async {
                    semaforo.withPermit {
                        val resultado = try {
                            // Fase 123: una fuente que falla
                            // una vez (429/timeout transitorio,
                            // verificado CoinDesk 429) se
                            // reintenta una vez antes de
                            // declararla sin respuesta; si
                            // sigue fallando se declara cual
                            // y por que, sin inventar.
                            val (xml, ms) = try { get(feed.url) }
                            catch (e1: Exception) {
                                Thread.sleep(600)
                                get(feed.url) }
                            val items = when (feed.tipo96) {
                                "HTML" -> parseOficialHtml96(xml,
                                    feed.url.substringBefore("/", "https://") +
                                        "//" + feed.url.removePrefix("https://")
                                            .substringBefore("/"),
                                    feed.ruta96, feed.nombre,
                                    feed.empresa, feed.pais,
                                    feed.categoria)
                                "NETFLIX" -> parseNetflixOficial96(xml)
                                else -> parseRss(
                                    xml, feed.nombre, feed.idioma,
                                    feed.categoria, feed.primaria,
                                    feed.empresa, feed.pais)
                            }.take(20)
                            items to ProviderStatus(
                                "RSS ${feed.nombre}", items.isNotEmpty(), ms,
                                "Titulares con enlace al original", ahora,
                                "${items.size} titulares"
                            )
                        } catch (e: Exception) {
                            emptyList<NewsItem>() to ProviderStatus(
                                "RSS ${feed.nombre}", false, 0,
                                "Error: ${e.message}", ahora, "0 titulares"
                            )
                        }
                        alRecibirNoticias?.invoke(resultado.first, resultado.second)
                        resultado
                    }
                }
            }
            val rssResultados = rss.awaitAll()
            ResultadoRed(
                qKraken + qYahoo + qSeguidos,
                deduplicar(
                    rssResultados.flatMap { it.first }
                        .sortedByDescending { it.publicadoEn }
                ).take(300),
                listOf(eKraken, eYahoo, eMiedo) + eSeguidos +
                    rssResultados.map { it.second },
                miedoCodicia = indice
            )
        }
    }

    /** Precio rápido de un solo activo para el detalle abierto
     *  (sondeo), fase 92 con fuentes de respaldo en orden. */
    suspend fun precioRapido(def: AssetDef): Quote? =
        withContext(Dispatchers.IO) {
            // Fase 181: una sola descarga compartida por
            // activo; grafica, indicadores y detalle ya
            // no piden el mismo precio varias veces.
            CargaRapida181.compartido181(
                "precio181:${def.id}", 2_000L) {
                cotizacionConRespaldo92(
                    def, System.currentTimeMillis())
            }
        }

    /**
     * Serie real para el gráfico grande del detalle, por rango.
     * Kraken OHLC por intervalo; Yahoo chart rango/intervalo. Se recorta
     * a la ventana pedida y se reduce a 240 puntos conservando extremos.
     */
    suspend fun serieDetalle(def: AssetDef, rango: String): List<PuntoGrafico> =
        CargaRapida181.cachePrimero181(
            "serie181:${def.id}:$rango",
            refrescarTrasMs = 60_000L) {
            serieDetalleDescarga181(def, rango)
        }

    private suspend fun serieDetalleDescarga181(
        def: AssetDef, rango: String): List<PuntoGrafico> =
        withContext(Dispatchers.IO) {
            val ventanaMs = when (rango) {
                "1H" -> 3_600_000L
                "24H" -> 86_400_000L
                "7D" -> 7 * 86_400_000L
                "30D" -> 30 * 86_400_000L
                "6M" -> 182 * 86_400_000L
                else -> 365 * 86_400_000L
            }
            val puntos = try {
                if (def.fuente == "CoinGecko") {
                    val dias = when (rango) {
                        "1H", "24H" -> 1; "7D" -> 7; "30D" -> 30
                        "6M" -> 180; else -> 365
                    }
                    val (json, _) = get(
                        "https://api.coingecko.com/api/v3/coins/${def.claveFuente}" +
                            "/market_chart?vs_currency=usd&days=$dias"
                    )
                    parseCoinGeckoChart(json)
                } else if (def.fuente == "Kraken") {
                    val par = paresKraken[def.id] ?: return@withContext emptyList()
                    val intervalo = when (rango) {
                        "1H" -> 1; "24H" -> 15; "7D" -> 60
                        "30D" -> 240; else -> 1440
                    }
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=$intervalo"
                    )
                    parseKrakenOhlcPuntos(json)
                } else {
                    val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                    val (r, i) = when (rango) {
                        "1H" -> "1d" to "1m"
                        "24H" -> "1d" to "5m"
                        "7D" -> "1mo" to "60m"
                        "30D" -> "3mo" to "1d"
                        "6M" -> "6mo" to "1d"
                        else -> "1y" to "1d"
                    }
                    val (json, _) = getYahoo(
                        "/v8/finance/chart/$simbolo?range=$r&interval=$i"
                    )
                    parseYahooPuntos(json)
                }
            } catch (_: Exception) { emptyList() }
            val desde = System.currentTimeMillis() - ventanaMs
            // Fase 224 grupo 17: preparacion LTTB en
            // lote (op 17) con el mismo objetivo 240.
            GraficosVelasCore.prepararPuntosLttb224(
                puntos.filter { it.tiempoEn >= desde }, 240)
        }


    /** Velas OHLC reales del detalle por rango (0.4.2). */
    suspend fun velasDetalle(def: AssetDef, rango: String): List<Vela> =
        CargaRapida181.cachePrimero181(
            "velasDetalle181:${def.id}:$rango",
            refrescarTrasMs = 60_000L) {
            velasDetalleDescarga181(def, rango)
        }

    private suspend fun velasDetalleDescarga181(
        def: AssetDef, rango: String): List<Vela> =
        withContext(Dispatchers.IO) {
            val ventanaMs = when (rango) {
                "1H" -> 3_600_000L
                "24H" -> 86_400_000L
                "7D" -> 7 * 86_400_000L
                "30D" -> 30 * 86_400_000L
                "6M" -> 182 * 86_400_000L
                else -> 365 * 86_400_000L
            }
            val velas = try {
                if (def.fuente == "CoinGecko") {
                    val dias = when (rango) {
                        "1H", "24H" -> 1; "7D" -> 7; "30D" -> 30
                        "6M" -> 180; else -> 365
                    }
                    val (json, _) = get(
                        "https://api.coingecko.com/api/v3/coins/${def.claveFuente}" +
                            "/market_chart?vs_currency=usd&days=$dias"
                    )
                    velasDesdePrecios(parseCoinGeckoChart(json), 110)
                } else if (def.fuente == "Kraken") {
                    val par = paresKraken[def.id] ?: return@withContext emptyList()
                    val intervalo = when (rango) {
                        "1H" -> 1; "24H" -> 15; "7D" -> 60
                        "30D" -> 240; else -> 1440
                    }
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=$intervalo"
                    )
                    parseKrakenVelas(json)
                } else {
                    val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                    val (r, i) = when (rango) {
                        "1H" -> "1d" to "1m"
                        "24H" -> "1d" to "5m"
                        "7D" -> "1mo" to "60m"
                        "30D" -> "3mo" to "1d"
                        "6M" -> "6mo" to "1d"
                        else -> "1y" to "1d"
                    }
                    val (json, _) = getYahoo(
                        "/v8/finance/chart/$simbolo?range=$r&interval=$i"
                    )
                    parseYahooVelas(json)
                }
            } catch (_: Exception) { emptyList() }
            val desde = System.currentTimeMillis() - ventanaMs
            normalizarVelas224(agregarVelas(
                velas.filter { it.tiempoEn >= desde }, 110))
        }

    /**
     * Fase 77: OHLC real de la temporalidad elegida. Kraken OHLC
     * por intervalo exacto (15S/30S desde operaciones reales),
     * Yahoo chart rango/intervalo, CoinGecko puntos reales.
     * Sin resolucion en la fuente devuelve vacio, nunca inventa.
     */
    suspend fun velasTemporalidad(def: AssetDef, tiempo: String,
        limite: Int = 240,
        precioReferencia: Double? = null): List<Vela> {
        // Fase 181: cache primero. Si estas velas ya se
        // descargaron (precarga o apartado anterior) se
        // devuelven al instante con su hora y se
        // actualizan detras cada 10 s; sin guardado se
        // descarga una sola vez compartida entre
        // grafica, indicadores y ANACRONIA.
        // Fase 197: clave nueva para no servir
        // velas guardadas de otro instrumento
        // (fondo BTC de Yahoo) de antes del
        // arreglo; la identidad se valida por
        // activo + temporalidad + escala.
        return CargaRapida181.cachePrimero181(
            "velas197:${def.id}:$tiempo:$limite",
            refrescarTrasMs = 10_000L) {
            velasTemporalidadDescarga181(
                def, tiempo, limite, precioReferencia)
        }
    }

    private suspend fun velasTemporalidadDescarga181(
        def: AssetDef, tiempo: String,
        limite: Int = 240,
        precioReferencia: Double? = null): List<Vela> =
        withContext(Dispatchers.IO) {
            // Fase 119: grafica del detalle para todos los
            // activos (ETH, XRP, CSCO...): cadena de fuentes
            // reales en orden y la primera que trae velas
            // manda; si una falla se prueba la siguiente en
            // vez de dejar la grafica vacia. Sin inventar.
            suspend fun deKraken(par: String): List<Vela> {
                val intervalo =
                    TemporalidadVelasCore.intervaloKraken77(tiempo)
                return if (intervalo == null) {
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/Trades?pair=$par")
                    TemporalidadVelasCore
                        .velasDesdeOperacionesKraken(json, tiempo)
                } else {
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/OHLC?pair=$par&interval=$intervalo")
                    TemporalidadVelasCore.ajustarResolucion77(
                        parseKrakenVelas(json), tiempo)
                }
            }
            suspend fun deYahoo(simboloY: String): List<Vela> {
                val ri = TemporalidadVelasCore.yahoo77(tiempo)
                    ?: return emptyList()
                val simbolo = URLEncoder.encode(simboloY, "UTF-8")
                val (json, _) = getYahoo(
                    "/v8/finance/chart/$simbolo?range=${ri.first}&interval=${ri.second}")
                return TemporalidadVelasCore.ajustarResolucion77(
                    parseYahooVelas(json), tiempo)
            }
            suspend fun deCoinGecko(): List<Vela> {
                val dias =
                    TemporalidadVelasCore.diasCoinGecko77(tiempo)
                val (json, _) = get(
                    "https://api.coingecko.com/api/v3/coins/${def.claveFuente}" +
                        "/market_chart?vs_currency=usd&days=$dias")
                return GraficosVelas.velasDesdePuntos(
                    parseCoinGeckoChart(json), tiempo)
            }
            val intentos = mutableListOf<suspend () -> List<Vela>>()
            val par = paresKraken[def.id]
                ?: TemporalidadVelasCore.parKraken119(def.simbolo)
            if (def.fuente == "Kraken" && par != null)
                intentos += { deKraken(par) }
            if (def.fuente == "CoinGecko")
                intentos += { deCoinGecko() }
            for (simboloY in TemporalidadVelasCore
                .simbolosYahoo119(def))
                intentos += { deYahoo(simboloY) }
            if (def.fuente != "Kraken" && par != null)
                intentos += { deKraken(par) }
            if (def.fuente != "CoinGecko" && par != null)
                intentos += { deCoinGecko() }
            // Fase 181: fuentes en paralelo con limite
            // de 4,5 s por fuente; manda la primera
            // respuesta valida y las demas se cancelan,
            // en vez de esperar una tras otra.
            // Fase 197: valida no es solo traer
            // velas; la serie debe ser del activo
            // abierto, en su escala real. Una
            // serie de otro instrumento (fondo
            // BTC $22 frente a Bitcoin $49,290)
            // se rechaza y manda la siguiente
            // fuente, nunca aplasta la grafica.
            val velas = CargaRapida181.primeraValida181(
                intentos, timeoutMs = 4_500L) {
                com.dujani.fenxi.graficas.IdentidadSerieGrafica
                    .escalaCompatible197(
                        it, precioReferencia)
            }
            // Fase 224 grupo 18: validacion en lote
            // (op 18) de la serie elegida, mismo limite.
            velas?.let { normalizarVelas224(it) }
                ?.takeLast(limite) ?: emptyList()
        }

    /**
     * Fase 149: historico real largo de la temporalidad
     * elegida para la maquina del tiempo. La grafica se
     * queda con 240 velas; aqui hacen falta sesiones
     * anteriores completas a la misma hora, asi que se
     * pide el rango largo real de Yahoo (15M un mes, 1H
     * tres meses y asi, el mismo rango ya probado de la
     * fase 77) sin truncar a 240, y si Yahoo no trae
     * suficiente se usa la cadena normal de fuentes con
     * limite amplio. Sin historico real devuelve lo que
     * haya o vacio; nunca se inventan velas.
     */
    suspend fun velasMaquina149(def: AssetDef,
        tiempo: String): List<Vela> =
        withContext(Dispatchers.IO) {
            val ri = TemporalidadVelasCore.yahoo77(tiempo)
            if (ri != null) {
                for (simboloY in TemporalidadVelasCore
                    .simbolosYahoo119(def)) {
                    val velas = runCatching {
                        val simbolo = URLEncoder.encode(
                            simboloY, "UTF-8")
                        val (json, _) = getYahoo(
                            "/v8/finance/chart/$simbolo" +
                                "?range=${ri.first}" +
                                "&interval=${ri.second}")
                        TemporalidadVelasCore
                            .ajustarResolucion77(
                                parseYahooVelas(json), tiempo)
                    }.getOrDefault(emptyList())
                    if (velas.size >= 100)
                        return@withContext normalizarVelas224(velas)
                            .takeLast(4000)
                }
            }
            velasTemporalidad(def, tiempo, 4000)
        }

    /** Fase 121: mapa de calor con el libro de ordenes real
     *  (Kraken Depth publico sin clave) donde el activo tiene
     *  par en Kraken. Sin libro en la fuente devuelve vacio y
     *  el grafico declara SIN DATO, nunca calor inventado. */
    suspend fun mapaCalor121(def: AssetDef):
            List<Indicadores121.NivelLibro> =
        mapaCalor194(def).libro

    /** Fase 194: libro real del Mapa de Calor buscando
     *  en orden Kraken Depth (par conocido y par
     *  dinamico SIMBOLOUSD, ya no solo 16 simbolos),
     *  OKX publico sin clave (SIMBOLO-USDT) y Coinbase
     *  Exchange publico sin clave (SIMBOLO-USD),
     *  verificados en vivo el 2026-12-26. Devuelve el
     *  libro con su fuente real o el motivo exacto de
     *  por que no hay libro, para declararlo en la
     *  grafica en lugar de dejar el fondo vacio. Nunca
     *  se inventa liquidez. */
    suspend fun mapaCalor194(def: AssetDef,
        precioReferencia: Double? = null):
            MapaCalor194.Resultado =
        withContext(Dispatchers.IO) {
            val intentos = mutableListOf<
                Pair<String, suspend () ->
                    List<Indicadores121.NivelLibro>>>()
            val pares = listOfNotNull(
                paresKraken[def.id],
                TemporalidadVelasCore.parKraken119(def.simbolo),
                MapaCalor194.parKrakenDinamico(def.simbolo))
                .distinct()
            pares.forEach { par ->
                intentos += "Kraken Depth $par" to {
                    val (json, _) = get(
                        "https://api.kraken.com/0/public/" +
                            "Depth?pair=$par&count=100")
                    Indicadores121.parseLibroKraken(json)
                }
            }
            MapaCalor194.instrumentoOkx(def.simbolo)
                ?.let { inst ->
                    intentos += "OKX $inst" to {
                        val (json, _) = get(
                            "https://www.okx.com/api/v5/" +
                                "market/books?instId=$inst" +
                                "&sz=100")
                        MapaCalor194.parseLibroOkx(json)
                    }
                }
            MapaCalor194.productoCoinbase(def.simbolo)
                ?.let { prod ->
                    intentos += "Coinbase $prod" to {
                        val (json, _) = get(
                            "https://api.exchange.coinbase." +
                                "com/products/$prod/book" +
                                "?level=2")
                        MapaCalor194.parseLibroCoinbase(json)
                            .take(200)
                    }
                }
            var incompatible199 = false
            for ((fuente, intento) in intentos) {
                val libro = runCatching { intento() }
                    .getOrDefault(emptyList())
                if (libro.isEmpty()) continue
                // Fase 199: identidad del libro contra
                // el precio real del activo abierto; un
                // libro de otro instrumento con el mismo
                // simbolo se rechaza y manda la siguiente
                // fuente, nunca se pinta fuera de tramo.
                if (com.dujani.fenxi.graficas.LibroCompatibleGrafica
                        .libroCompatible(libro,
                            precioReferencia))
                    return@withContext MapaCalor194
                        .Resultado(libro, fuente, "")
                incompatible199 = true
            }
            MapaCalor194.Resultado(emptyList(), "",
                if (incompatible199) MapaCalor194
                    .motivoLibroIncompatible(def.simbolo)
                else MapaCalor194.motivoSinZonas(
                    def.simbolo, hayLibro = false))
        }

    /** Fase 83: VWAP automatico para cualquier mercado: se
     *  prueban en orden las fuentes equivalentes con volumen
     *  real (propio simbolo negociable, futuro ICE DX=F y
     *  ETF UUP para DXY, etc.) y se devuelve el VWAP con la
     *  fuente que respondio, para declararla en pantalla.
     *  Null honesto si ninguna trae volumen. */
    suspend fun vwapAutomatico83(
        def: AssetDef): Pair<Double, FuenteVwap83>? =
        withContext(Dispatchers.IO) {
            for (fuente in fuentesVwap83(def)) {
                val vwap = try {
                    val cod = URLEncoder.encode(fuente.simbolo, "UTF-8")
                    val (json, _) = getYahoo(
                        "/v8/finance/chart/$cod?range=5d&interval=15m")
                    vwap82(parseYahooVelas(json))
                } catch (_: Exception) { null }
                if (vwap != null) return@withContext vwap to fuente
            }
            null
        }

    /**
     * Series históricas diarias reales (fase 4), ahora en paralelo:
     * Kraken OHLC diario y Yahoo chart 6 meses/1 día.
     */
    suspend fun descargarSeries(): Pair<List<SerieActivo>, List<ProviderStatus>> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            coroutineScope {
                val kraken = paresKraken.map { (assetId, par) ->
                    async {
                        try {
                            val (json, _) = get(
                                "https://api.kraken.com/0/public/OHLC?pair=$par&interval=1440"
                            )
                            val puntos = parseKrakenOhlcDiario(json)
                            if (puntos.isEmpty()) null
                            else SerieActivo(assetId, puntos, "Kraken OHLC diario", ahora)
                        } catch (_: Exception) { null }
                    }
                }
                val yahooDefs = ACTIVOS.filter { it.fuente == "Yahoo Finance" }
                val yahoo = yahooDefs.map { def ->
                    async {
                        try {
                            val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                            val (json, _) = getYahoo(
                                "/v8/finance/chart/$simbolo?range=6mo&interval=1d"
                            )
                            val puntos = parseYahooHistorico(json)
                            if (puntos.isEmpty()) null
                            else SerieActivo(def.id, puntos, "Yahoo Finance diario", ahora)
                        } catch (_: Exception) { null }
                    }
                }
                val seriesKraken = kraken.awaitAll().filterNotNull()
                val seriesYahoo = yahoo.awaitAll().filterNotNull()
                val estados = listOf(
                    ProviderStatus(
                        "Kraken histórico", seriesKraken.isNotEmpty(), 0,
                        if (seriesKraken.size == paresKraken.size)
                            "Serie diaria de 6 criptomonedas"
                        else "Parcial: ${seriesKraken.size} de ${paresKraken.size} series",
                        ahora, "${seriesKraken.size}/${paresKraken.size} series"
                    ),
                    ProviderStatus(
                        "Yahoo histórico", seriesYahoo.isNotEmpty(), 0,
                        if (seriesYahoo.size == yahooDefs.size)
                            "Serie diaria 6 meses: metales, petróleo, índices y divisas"
                        else "Parcial: ${seriesYahoo.size} de ${yahooDefs.size} series",
                        ahora, "${seriesYahoo.size}/${yahooDefs.size} series"
                    )
                )
                (seriesKraken + seriesYahoo) to estados
            }
        }


    private fun getCabecera92(url: String, cabecera: String,
                              valor: String): String {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 6000; con.readTimeout = 8000
        con.setRequestProperty("User-Agent",
            "FENXI/0.4 (Android; github.com/Dujani/FENXI)")
        con.setRequestProperty(cabecera, valor)
        con.setRequestProperty("Accept", "application/json")
        try {
            val codigo = con.responseCode
            val flujo = if (codigo in 200..299) con.inputStream
                else con.errorStream
            val texto = BufferedReader(InputStreamReader(
                flujo, Charsets.UTF_8)).use { it.readText() }
            if (codigo !in 200..299)
                throw IllegalStateException("HTTP $codigo")
            return texto
        } finally { con.disconnect() }
    }

    /**
     * Fase 92: precio y variacion reales con fuentes de
     * respaldo en orden, declarando la fuente que respondio.
     * Cripto: CoinGecko principal, CoinMarketCap complemento,
     * Binance y Kraken pares reales, Yahoo al final.
     * Tradicional: Yahoo, Twelve Data y Alpha Vantage
     * complemento. Si ninguna responde, null y SIN DATO
     * honesto, sin inventar.
     */
    /**
     * Fase 93: si la fuente que dio el precio no trae serie
     * (CoinMarketCap, Binance ticker, Kraken ticker, Twelve,
     * Alpha), se pide la serie real de cierres a Binance
     * klines, Kraken OHLC o Yahoo chart, en ese orden, para
     * que el boton muestre su mini grafica sin inventarla.
     * La fuente del precio se conserva declarada tal cual.
     */
    private fun conSerieReal93(def: AssetDef, q: Quote?): Quote? {
        // Fase 99: tambien velas OHLC reales (120) para que
        // ADX, Ichimoku, ATR y Aroon no queden en rojo por
        // falta de velas cuando Binance, Kraken, CoinGecko o
        // Yahoo si las dan. Sin velas en ninguna fuente se
        // declara, sin inventar.
        if (q == null) return q
        if (q.serie.size >= 2 && q.velas.size >= 52) return q
        val simbolo = def.simbolo.uppercase()
            .substringBefore("/").substringBefore(" ")
        fun intento(bloque: () -> List<Double>): List<Double> =
            try { bloque() } catch (_: Exception) { emptyList() }
        var serie = emptyList<Double>()
        if (def.categoria == Categoria.CRIPTO) {
            serie = intento {
                parseBinanceKlines93(get(
                    "https://api.binance.com/api/v3/klines" +
                        "?symbol=${simbolo}USDT&interval=1h&limit=48").first)
            }
            if (serie.size < 2) serie = intento {
                val par = if (simbolo == "BTC") "XBTUSD"
                    else simbolo + "USD"
                parseKrakenOhlcSerie93(get(
                    "https://api.kraken.com/0/public/OHLC" +
                        "?pair=$par&interval=60").first)
            }
        }
        if (serie.size < 2) serie = intento {
            val sim = URLEncoder.encode(
                if (def.categoria == Categoria.CRIPTO)
                    "$simbolo-USD" else def.claveFuente, "UTF-8")
            parseYahooChart(getYahoo(
                "/v8/finance/chart/$sim?range=1mo&interval=60m").first,
                def, q.actualizadoEn).serie
        }
        var velas99 = q.velas
        fun intentoVelas(bloque: () -> List<Vela>): List<Vela> =
            try { bloque() } catch (_: Exception) { emptyList() }
        if (velas99.size < 52) {
            if (def.categoria == Categoria.CRIPTO) {
                velas99 = intentoVelas {
                    parseBinanceVelas99(get(
                        "https://api.binance.com/api/v3/klines" +
                            "?symbol=${simbolo}USDT&interval=1h&limit=120").first)
                }
                if (velas99.size < 52) velas99 = intentoVelas {
                    val par = if (simbolo == "BTC") "XBTUSD"
                        else simbolo + "USD"
                    parseKrakenVelas(get(
                        "https://api.kraken.com/0/public/OHLC" +
                            "?pair=$par&interval=60").first).takeLast(120)
                }
                if (velas99.size < 52 && def.fuente == "CoinGecko")
                    velas99 = intentoVelas {
                        parseCoinGeckoVelas99(get(
                            "https://api.coingecko.com/api/v3/coins/" +
                                def.claveFuente +
                                "/ohlc?vs_currency=usd&days=30").first)
                    }
            }
            if (velas99.size < 52) velas99 = intentoVelas {
                val sim = URLEncoder.encode(
                    if (def.categoria == Categoria.CRIPTO)
                        "$simbolo-USD" else def.claveFuente, "UTF-8")
                parseYahooVelas(getYahoo(
                    "/v8/finance/chart/$sim?range=1mo&interval=60m").first)
                    .takeLast(120)
            }
            if (velas99.size < q.velas.size) velas99 = q.velas
        }
        val serieFinal = if (serie.size >= 2) serie
            else if (q.serie.size >= 2) q.serie
            else velas99.map { it.cierre }.takeLast(48)
        return q.copy(serie = serieFinal, velas = velas99)
    }

    fun cotizacionConRespaldo92(def: AssetDef, ahora: Long): Quote? {
        val simbolo = def.simbolo.uppercase()
            .substringBefore("/").substringBefore(" ")
        fun intento(bloque: () -> Quote?): Quote? =
            try { bloque() } catch (_: Exception) { null }
        if (def.categoria == Categoria.CRIPTO) {
            // 1. CoinGecko principal (id conocido o buscado).
            intento {
                val idCg = if (def.fuente == "CoinGecko")
                    def.claveFuente else null
                // Fase 254: id CoinGecko exacto del
                // ecosistema Telegram/TON; buscar DOGS
                // por simbolo puede dar un homonimo.
                val idExacto254 = mapOf(
                    "GRAM" to "the-open-network",
                    "NOT" to "notcoin",
                    "DOGS" to "dogs-2",
                    "HMSTR" to "hamster-kombat",
                    "CATI" to "catizen",
                    "STON" to "ston-2",
                    "TSTON" to "tonstakers")[simbolo]
                val id = idCg ?: idExacto254 ?: run {
                    val q = URLEncoder.encode(simbolo, "UTF-8")
                    val (json, _) = get(
                        "https://api.coingecko.com/api/v3/search?query=$q")
                    parseCoinGeckoSearch(json).firstOrNull {
                        it.simbolo.equals(simbolo, true) }?.claveFuente
                } ?: return@intento null
                // Fase 93: coins/markets con sparkline real
                // para la mini grafica de todos los botones.
                val defCg = def.copy(claveFuente = id)
                val (json, _) = get(
                    "https://api.coingecko.com/api/v3/coins/markets" +
                        "?vs_currency=usd&ids=$id&sparkline=true" +
                        "&price_change_percentage=24h")
                parseCoinGeckoMarketsQuotes(json, listOf(defCg), ahora)
                    .firstOrNull() ?: run {
                        val (json2, _) = get(
                            "https://api.coingecko.com/api/v3/simple/price" +
                                "?ids=$id&vs_currencies=usd" +
                                "&include_24hr_change=true" +
                                "&include_last_updated_at=true")
                        parseCoinGeckoPrecios(json2, listOf(defCg), ahora)
                            .firstOrNull()
                    }
            }?.let { return conSerieReal93(def, it) }
            // 2. CoinMarketCap complemento con clave de Dujani.
            clavesPrecio92["coinmarketcap"]?.let { clave ->
                intento {
                    parseCoinMarketCap92(getCabecera92(
                        "https://pro-api.coinmarketcap.com/v1/" +
                            "cryptocurrency/quotes/latest?symbol=" +
                            URLEncoder.encode(simbolo, "UTF-8"),
                        "X-CMC_PRO_API_KEY", clave), def, ahora)
                }?.let { return conSerieReal93(def, it) }
            }
            // 3. Binance par real publico.
            intento {
                val (json, _) = get(
                    "https://api.binance.com/api/v3/ticker/24hr" +
                        "?symbol=${simbolo}USDT")
                parseBinance24h(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
            // 4. Kraken par real publico.
            intento {
                val par = if (simbolo == "BTC") "XBTUSD"
                    else simbolo + "USD"
                val (json, _) = get(
                    "https://api.kraken.com/0/public/Ticker?pair=$par")
                parseKrakenTickerDef(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
            // 5. Yahoo cripto.
            return conSerieReal93(def, intento {
                val sim = URLEncoder.encode("$simbolo-USD", "UTF-8")
                val (json, _) = getYahoo(
                    "/v8/finance/chart/$sim?range=1mo&interval=60m")
                parseYahooChart(json, def, ahora)
                    .copy(fuente = "Yahoo Finance")
            })
        }
        // Tradicional: Yahoo principal (futuros ZC=F incluidos).
        intento {
            val sim = URLEncoder.encode(def.claveFuente, "UTF-8")
            val (json, _) = getYahoo(
                "/v8/finance/chart/$sim?range=1mo&interval=60m")
            parseYahooChart(json, def, ahora)
        }?.let { return conSerieReal93(def, it) }
        // Twelve Data complemento con clave de Dujani.
        clavesPrecio92["twelvedata"]?.let { clave ->
            intento {
                val sim = URLEncoder.encode(def.claveFuente, "UTF-8")
                val (json, _) = get(
                    "https://api.twelvedata.com/quote?symbol=$sim" +
                        "&apikey=$clave")
                parseTwelveData92(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
        }
        // Alpha Vantage complemento con clave de Dujani.
        clavesPrecio92["alphavantage"]?.let { clave ->
            intento {
                val sim = URLEncoder.encode(def.claveFuente, "UTF-8")
                val (json, _) = get(
                    "https://www.alphavantage.co/query" +
                        "?function=GLOBAL_QUOTE&symbol=$sim" +
                        "&apikey=$clave")
                parseAlphaVantage92(json, def, ahora)
            }?.let { return conSerieReal93(def, it) }
        }
        return null
    }

    /** Cotizaciones de activos seguidos del mercado completo, por lotes. */
    suspend fun quotesSeguidos(
        seguidos: List<AssetDef>, ahora: Long,
        alRecibir: ((List<Quote>, ProviderStatus) -> Unit)? = null
    ): Pair<List<Quote>, List<ProviderStatus>> = withContext(Dispatchers.IO) {
        if (seguidos.isEmpty()) return@withContext emptyList<Quote>() to emptyList()
        coroutineScope {
            val cripto = seguidos.filter { it.fuente == "CoinGecko" }
            val tradicional = seguidos.filter { it.fuente == "Yahoo Finance" }
            val estados = ArrayList<ProviderStatus>()
            val quotes = ArrayList<Quote>()
            val loteCripto = async {
                if (cripto.isEmpty()) return@async emptyList<Quote>()
                try {
                    // CoinGecko admite muchos ids por petición: un lote.
                    val ids = cripto.joinToString(",") { it.claveFuente }
                    // Fase 93: markets con sparkline para que
                    // todos los botones tengan mini grafica.
                    val (json, ms) = get(
                        "https://api.coingecko.com/api/v3/coins/markets" +
                            "?vs_currency=usd&ids=$ids&sparkline=true" +
                            "&price_change_percentage=24h&per_page=250"
                    )
                    var qs = parseCoinGeckoMarketsQuotes(
                        json, cripto, ahora)
                    if (qs.isEmpty()) {
                        val (json2, _) = get(
                            "https://api.coingecko.com/api/v3/simple/price?ids=$ids" +
                                "&vs_currencies=usd&include_24hr_change=true" +
                                "&include_last_updated_at=true")
                        qs = parseCoinGeckoPrecios(json2, cripto, ahora)
                    }
                    val estado = ProviderStatus(
                        "CoinGecko", qs.isNotEmpty(), ms,
                        "Criptomonedas seguidas del mercado completo",
                        ahora, "${qs.size}/${cripto.size} activos"
                    )
                    alRecibir?.invoke(qs, estado)
                    synchronized(estados) { estados += estado }
                    qs
                } catch (e: Exception) {
                    synchronized(estados) {
                        estados += ProviderStatus(
                            "CoinGecko", false, 0, "Error: ${e.message}",
                            ahora, "0/${cripto.size} activos"
                        )
                    }
                    emptyList()
                }
            }
            // Fase 73: maximo 16 peticiones Yahoo a la vez; los
            // diez mercados son 82 simbolos y lanzarlos todos a
            // la vez dejaba cotizaciones sin cargar.
            val semaforoYahoo73 = Semaphore(16)
            val loteTradicional = tradicional.map { def ->
                async {
                  semaforoYahoo73.withPermit {
                    try {
                        val simbolo = URLEncoder.encode(def.claveFuente, "UTF-8")
                        val (json, ms) = getYahoo(
                            "/v8/finance/chart/$simbolo?range=1mo&interval=60m"
                        )
                        val q = parseYahooChart(json, def, ahora)
                        alRecibir?.invoke(
                            listOf(q),
                            ProviderStatus(
                                "Yahoo Finance", true, ms,
                                "Activos tradicionales seguidos", ahora,
                                "1/${tradicional.size} activos"
                            )
                        )
                        q
                    } catch (_: Exception) { null }
                  }
                }
            }
            quotes += loteCripto.await()
            quotes += loteTradicional.awaitAll().filterNotNull()
            // Fase 92: todo activo sin cotizacion (Kraken del
            // catalogo, buscador universal, fuente que fallo)
            // intenta la siguiente fuente antes de SIN DATO.
            val conDato92 = quotes.map { it.assetId }.toSet()
            val faltantes92 = seguidos.filter {
                it.id !in conDato92 }.distinctBy { it.id }
            if (faltantes92.isNotEmpty()) {
                val semaforo92 = Semaphore(8)
                val respaldo92 = faltantes92.map { def ->
                    async {
                        semaforo92.withPermit {
                            val q = cotizacionConRespaldo92(def, ahora)
                            if (q != null) alRecibir?.invoke(
                                listOf(q), ProviderStatus(
                                    q.fuente, true, 0,
                                    "Respaldo fase 92: " + def.simbolo,
                                    ahora, "1 activo"))
                            q
                        }
                    }
                }.awaitAll().filterNotNull()
                quotes += respaldo92
                synchronized(estados) {
                    estados += ProviderStatus(
                        "Respaldo CoinGecko/Yahoo/Binance/Kraken",
                        respaldo92.isNotEmpty(), 0,
                        "Siguiente fuente si la primera no responde",
                        ahora,
                        "${respaldo92.size}/${faltantes92.size} activos")
                }
            }
            quotes.toList() to estados.toList()
        }
    }

    // ---------- Mercado completo (bajo demanda, por lotes) ----------

    suspend fun mercadoCripto(pagina: Int): Pair<List<ItemCatalogo>, ProviderStatus> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            try {
                val (json, ms) = get(
                    "https://api.coingecko.com/api/v3/coins/markets" +
                        "?vs_currency=usd&order=market_cap_desc&per_page=100" +
                        "&page=$pagina&sparkline=true&price_change_percentage=24h"
                )
                val items = MercadosUnificados248.filtrarCatalogo248(
                    parseCoinGeckoMarkets(json))
                items to ProviderStatus(
                    "CoinGecko", items.isNotEmpty(), ms,
                    "Mercado cripto completo por capitalización, página $pagina",
                    ahora, "${items.size} criptomonedas"
                )
            } catch (e: Exception) {
                emptyList<ItemCatalogo>() to ProviderStatus(
                    "CoinGecko", false, 0, "Error: ${e.message}", ahora, "sin datos"
                )
            }
        }

    /** Fase 224 grupo 16: los resultados reales del
     *  buscador remoto se ordenan por puntuacion en
     *  lote (Motor224.texto op 16 + ordenarIndices182),
     *  sin quitar ni inventar ninguno; a igual
     *  puntuacion manda el orden de la fuente. */
    private fun ordenarBusqueda224(
            items: List<ItemCatalogo>,
            texto: String): List<ItemCatalogo> {
        if (items.size < 2 || texto.isBlank()) return items
        val puntos = Motor224.texto(16,
            arrayOf(texto.trim()) + items.map {
                it.simbolo + " " + it.nombre }.toTypedArray())
        if (puntos.size != items.size) return items
        val indices = MotorRust115.ordenarIndices182(
            puntos.toList())
        return if (indices.size == items.size &&
            indices.all { it in items.indices })
            indices.map { items[it] } else items
    }

    /** Fase 226: catalogo completo de los siete
     *  exchanges (Binance, Bybit, Bitget, BingX, Bitso,
     *  OKX, MEXC), una llamada publica sin clave por
     *  exchange en paralelo, cache 5 minutos. Cobertura
     *  real por exchange con conteo y hora, o motivo. */
    suspend fun catalogoExchanges226():
            Pair<List<ItemCatalogo>, List<ProviderStatus>> =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            if (Exchanges226.vigente(ahora))
                return@withContext Exchanges226.items to
                    Exchanges226.estados
            val resultados = Exchanges226.EXCHANGES.map { ex ->
                async {
                    try {
                        val (json, ms) = get(Exchanges226.url(ex))
                        val items = Exchanges226.parsear(ex, json)
                        items to ProviderStatus(ex,
                            items.isNotEmpty(), ms,
                            "Criptomonedas listadas en $ex " +
                                "(fuente publica sin clave)",
                            ahora, "${items.size} criptomonedas")
                    } catch (e: Exception) {
                        emptyList<ItemCatalogo>() to
                            ProviderStatus(ex, false, 0,
                                "Error: ${e.message}", ahora,
                                "sin datos")
                    }
                }
            }.awaitAll()
            val items = MercadosUnificados248.filtrarCatalogo248(
                resultados.flatMap { it.first })
            val estados = resultados.map { it.second }
            Exchanges226.guardar(items, estados, ahora)
            items to estados
        }

    suspend fun buscarCripto(texto: String): List<ItemCatalogo> =
        withContext(Dispatchers.IO) {
            // Fase 226: primero el catalogo de los siete
            // exchanges (ZEN/DASH listadas ahi aunque
            // CoinGecko no las devuelva al buscar).
            val deExchanges = try {
                Exchanges226.buscar(texto,
                    catalogoExchanges226().first)
            } catch (_: Exception) { emptyList() }
            val deCoinGecko = try {
                val q = URLEncoder.encode(texto, "UTF-8")
                val (json, _) = get(
                    "https://api.coingecko.com/api/v3/search?query=$q"
                )
                ordenarBusqueda224(parseCoinGeckoSearch(json), texto)
            } catch (_: Exception) { emptyList() }
            MercadosUnificados248.filtrarCatalogo248(
                deExchanges + deCoinGecko).distinctBy {
                it.simbolo.uppercase() + "|" + it.fuente }
        }

    suspend fun mercadoTradicional(
        lista: String
    ): Pair<List<ItemCatalogo>, ProviderStatus> = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        try {
            val (json, ms) = getYahoo(
                "/v1/finance/screener/predefined/saved?scrIds=$lista&count=100"
            )
            val items = MercadosUnificados248.filtrarCatalogo248(
                parseYahooScreener(json))
            items to ProviderStatus(
                "Yahoo Finance", items.isNotEmpty(), ms,
                "Mercado tradicional: $lista", ahora, "${items.size} activos"
            )
        } catch (e: Exception) {
            emptyList<ItemCatalogo>() to ProviderStatus(
                "Yahoo Finance", false, 0, "Error: ${e.message}", ahora, "sin datos"
            )
        }
    }

    suspend fun buscarTradicional(texto: String): List<ItemCatalogo> =
        withContext(Dispatchers.IO) {
            try {
                val q = URLEncoder.encode(texto, "UTF-8")
                val (json, _) = getYahoo(
                    "/v1/finance/search?q=$q&quotesCount=50&newsCount=0"
                )
                ordenarBusqueda224(MercadosUnificados248
                    .filtrarCatalogo248(parseYahooSearch(json)), texto)
            } catch (_: Exception) { emptyList() }
        }

    // ---------- Grandes movimientos / ballenas (bajo demanda) ----------

    data class ResultadoBallenas(
        val movimientos: List<MovimientoGrande>,
        val desequilibrios: Map<String, DesequilibrioLibro>,
        val filings: List<FilingInsider>,
        val estados: List<ProviderStatus>
    )

    /**
     * Fuentes públicas verificadas en vivo el 2026-12-17. Solo se llama
     * al abrir Ballenas: XRPL (~1 MB) y Blockscout no cargan al arranque.
     */
    suspend fun ballenas(
        precios: Map<String, Double>, umbralUsd: Double
    ): ResultadoBallenas = withContext(Dispatchers.IO) {
        val ahora = System.currentTimeMillis()
        coroutineScope {
            val estados = java.util.Collections.synchronizedList(
                ArrayList<ProviderStatus>()
            )
            suspend fun <T> fuente(
                nombre: String, cobertura: String, bloque: () -> T
            ): T? {
                val inicio = System.currentTimeMillis()
                return try {
                    val r = bloque()
                    estados += ProviderStatus(
                        nombre, true, System.currentTimeMillis() - inicio,
                        cobertura, ahora, "ok"
                    )
                    r
                } catch (e: Exception) {
                    estados += ProviderStatus(
                        nombre, false, 0, "Error: ${e.message}", ahora, "sin datos"
                    )
                    null
                }
            }
            val pares = mapOf(
                "btc" to ("BTC" to "XBTUSD"), "eth" to ("ETH" to "ETHUSD"),
                "xrp" to ("XRP" to "XRPUSD"), "xlm" to ("XLM" to "XLMUSD"),
                "hbar" to ("HBAR" to "HBARUSD")
            )
            val trades = pares.map { (id, par) ->
                async {
                    fuente("Kraken operaciones", "Compras/ventas grandes ${par.first}") {
                        val (json, _) = get(
                            "https://api.kraken.com/0/public/Trades?pair=${par.second}"
                        )
                        parseKrakenTrades(json, id, par.first, umbralUsd)
                    } ?: emptyList()
                }
            }
            val libros = pares.map { (id, par) ->
                async {
                    val d = fuente("Kraken libro", "Desequilibrio ${par.first}") {
                        val (json, _) = get(
                            "https://api.kraken.com/0/public/Depth?pair=${par.second}&count=100"
                        )
                        parseKrakenDepth(json)
                    }
                    if (d == null) null else id to d
                }
            }
            val btc = async {
                fuente("mempool.space", "Transferencias BTC grandes sin confirmar") {
                    val (json, _) = get("https://mempool.space/api/mempool/recent")
                    parseMempoolRecientes(json, precios["btc"], umbralUsd)
                } ?: emptyList()
            }
            // Fase 117: Blockchain.com y Blockstream publicos
            // sin clave alimentan de verdad Ultimos Movimientos
            // (verificado en vivo 2026-12-24, HTTP 200 sin clave).
            val blockstream = async {
                fuente("Blockstream", "Transferencias BTC grandes sin clave") {
                    val (json, _) = get(
                        "https://blockstream.info/api/mempool/recent"
                    )
                    parseBlockstreamRecientes117(
                        json, precios["btc"], umbralUsd, ahora)
                } ?: emptyList()
            }
            val blockchainCom = async {
                fuente("Blockchain.com", "BTC sin confirmar sin clave") {
                    val (json, _) = get(
                        "https://blockchain.info/" +
                            "unconfirmed-transactions?format=json"
                    )
                    parseBlockchainCom117(json, precios["btc"], umbralUsd)
                } ?: emptyList()
            }
            val eth = async {
                fuente("Blockscout", "Transferencias ETH grandes") {
                    val (json, _) = get(
                        "https://eth.blockscout.com/api/v2/transactions?filter=validated"
                    )
                    parseBlockscout(json, precios["eth"], umbralUsd)
                } ?: emptyList()
            }
            val xlm = async {
                fuente("Horizon", "Pagos XLM grandes") {
                    val (json, _) = get(
                        "https://horizon.stellar.org/payments?limit=200&order=desc"
                    )
                    parseHorizon(json, precios["xlm"], umbralUsd)
                } ?: emptyList()
            }
            val hbar = async {
                fuente("Hedera mirror", "Transferencias HBAR grandes") {
                    val (json, _) = get(
                        "https://mainnet-public.mirrornode.hedera.com" +
                            "/api/v1/transactions?limit=100&order=desc" +
                            "&transactiontype=CRYPTOTRANSFER"
                    )
                    parseHedera(json, precios["hbar"], umbralUsd)
                } ?: emptyList()
            }
            val xrp = async {
                fuente("XRPL", "Pagos XRP grandes del último ledger") {
                    val (json, _) = postPublico(
                        "https://xrplcluster.com",
                        """{"method":"ledger","params":[{"ledger_index":"validated","transactions":true,"expand":true}]}"""
                    )
                    parseXrplLedger(json, precios["xrp"], umbralUsd, ahora)
                } ?: emptyList()
            }
            val sec = async {
                fuente("SEC EDGAR", "Formularios 4 de insiders, con retraso") {
                    val (json, _) = get(
                        "https://www.sec.gov/cgi-bin/browse-edgar" +
                            "?action=getcurrent&type=4&output=atom"
                    )
                    parseSecForm4(json)
                } ?: emptyList()
            }
            val movimientos = (
                trades.awaitAll().flatten() + btc.await() +
                    blockstream.await() + blockchainCom.await() +
                    eth.await() +
                    xlm.await() + hbar.await() + xrp.await()
                ).distinctBy { it.id }
                .sortedByDescending { it.horaEn }
            ResultadoBallenas(
                movimientos = movimientos,
                desequilibrios = libros.awaitAll().filterNotNull().toMap(),
                filings = sec.await(),
                estados = estados.toList()
            )
        }
    }

    // ----- Fase 5: flujos/liquidez y calendario macro -----
    // Fuentes gratuitas verificadas en vivo el 2026-12-17: libro de
    // Kraken, stablecoins de DefiLlama, futuros de Kraken, calendarios
    // oficiales de la Fed, el BCE y la BEA. Banxico, BLS e INEGI no
    // ofrecen calendario legible por máquina (verificado: páginas con
    // JavaScript o 403); se declaran no disponibles, sin inventar fechas.

    data class ResultadoFlujos(
        val profundidad: ProfundidadLibro?,
        val stablecoins: Stablecoins?,
        val interesAbierto: List<InteresAbierto>,
        val estados: List<ProviderStatus>,
        val obtenidoEn: Long
    )

    suspend fun flujos(parKraken: String, etiquetaPar: String): ResultadoFlujos =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            coroutineScope {
                val estados = java.util.Collections.synchronizedList(
                    ArrayList<ProviderStatus>()
                )
                suspend fun <T> fuente(
                    nombre: String, cobertura: String, bloque: () -> T
                ): T? {
                    val inicio = System.currentTimeMillis()
                    return try {
                        val r = bloque()
                        estados += ProviderStatus(
                            nombre, true, System.currentTimeMillis() - inicio,
                            cobertura, ahora, "ok"
                        )
                        r
                    } catch (e: Exception) {
                        estados += ProviderStatus(
                            nombre, false, 0, "Error: ${e.message}", ahora,
                            "sin datos"
                        )
                        null
                    }
                }
                val profundidad = async {
                    fuente("Kraken libro", "Profundidad y spread $etiquetaPar") {
                        val (json, _) = get(
                            "https://api.kraken.com/0/public/Depth" +
                                "?pair=$parKraken&count=500"
                        )
                        parseKrakenProfundidad(json, etiquetaPar)
                    }
                }
                val stable = async {
                    fuente("DefiLlama", "Stablecoins en circulación") {
                        val (json, _) = get(
                            "https://stablecoins.llama.fi/stablecoins" +
                                "?includePrices=false"
                        )
                        parseDefiLlamaStablecoins(json)
                    }
                }
                val oi = async {
                    fuente("Kraken futuros", "Interés abierto y funding") {
                        val (json, _) = get(
                            "https://futures.kraken.com/derivatives/api/v3/tickers"
                        )
                        parseKrakenFuturos(json)
                    }
                }
                ResultadoFlujos(
                    profundidad = profundidad.await(),
                    stablecoins = stable.await(),
                    interesAbierto = oi.await() ?: emptyList(),
                    estados = estados.toList(),
                    obtenidoEn = ahora
                )
            }
        }

    data class ResultadoCalendario(
        val eventos: List<EventoMacro>,
        val estados: List<ProviderStatus>
    )

    suspend fun calendarioMacro(): ResultadoCalendario =
        withContext(Dispatchers.IO) {
            val ahora = System.currentTimeMillis()
            coroutineScope {
                val estados = java.util.Collections.synchronizedList(
                    ArrayList<ProviderStatus>()
                )
                suspend fun fuente(
                    nombre: String, cobertura: String,
                    bloque: () -> List<EventoMacro>
                ): List<EventoMacro> {
                    val inicio = System.currentTimeMillis()
                    return try {
                        val r = bloque()
                        estados += ProviderStatus(
                            nombre, r.isNotEmpty(),
                            System.currentTimeMillis() - inicio,
                            if (r.isEmpty()) "Sin eventos legibles" else cobertura,
                            ahora, if (r.isEmpty()) "sin datos" else "ok"
                        )
                        r
                    } catch (e: Exception) {
                        estados += ProviderStatus(
                            nombre, false, 0, "Error: ${e.message}", ahora,
                            "sin datos"
                        )
                        emptyList()
                    }
                }
                val fed = async {
                    fuente("Reserva Federal", "Calendario oficial del FOMC") {
                        parseCalendarioFomc(
                            get(
                                "https://www.federalreserve.gov/monetarypolicy/" +
                                    "fomccalendars.htm"
                            ).first
                        )
                    }
                }
                val bce = async {
                    fuente("Banco Central Europeo", "Calendario oficial del BCE") {
                        parseCalendarioBce(
                            get(
                                "https://www.ecb.europa.eu/press/calendars/" +
                                    "mgcgc/html/index.en.html"
                            ).first
                        )
                    }
                }
                val bea = async {
                    fuente("BEA", "Calendario oficial PIB/PCE") {
                        parseCalendarioBea(
                            get("https://www.bea.gov/news/schedule").first
                        )
                    }
                }
                val eventos = (fed.await() + bce.await() + bea.await())
                    .distinctBy { it.id }
                    .sortedBy { it.instanteEn }
                // Organismos sin calendario legible por máquina,
                // verificado en vivo el 2026-12-17: se declara, no se
                // inventan fechas.
                estados += ProviderStatus(
                    "Banxico", false, 0,
                    "Sin calendario legible por máquina (sitio con " +
                        "JavaScript); verificado 2026-12-17",
                    ahora, "no disponible"
                )
                estados += ProviderStatus(
                    "BLS", false, 0,
                    "Calendario CPI/empleo bloqueado (403) al acceso " +
                        "automático; verificado 2026-12-17",
                    ahora, "no disponible"
                )
                estados += ProviderStatus(
                    "INEGI", false, 0,
                    "Calendario bloqueado (403) al acceso automático; " +
                        "verificado 2026-12-17",
                    ahora, "no disponible"
                )
                ResultadoCalendario(eventos, estados.toList())
            }
        }
}
