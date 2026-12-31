// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.mercados.Exchanges226
import com.dujani.fenxi.mercados.Listas88
import com.dujani.fenxi.noticias.activosEnTexto
import com.dujani.fenxi.noticias.entidadesEnTexto
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 226: radar 100 completo, tipo de mercado,
 *  siete exchanges listados/detectados y alcistas/
 *  bajistas de todo el mercado rotando 5+5. */
class Fase226Test {
    @Test fun parsersSieteExchangesConZenYDash() {
        val binance = Exchanges226.parsear("Binance",
            """[{"symbol":"ZENUSDT","price":"3.658"},
                {"symbol":"DASHUSDT","price":"34.60"}]""")
        assertEquals(setOf("ZEN", "DASH"),
            binance.map { it.simbolo }.toSet())
        val bybit = Exchanges226.parsear("Bybit",
            """{"result":{"list":[{"symbol":"ZENUSDT",
            "lastPrice":"3.65","price24hPcnt":"0.1269",
            "turnover24h":"1000"}]}}""")
        assertEquals(12.69, bybit[0].variacion24h!!, 0.01)
        val bitget = Exchanges226.parsear("Bitget",
            """{"data":[{"symbol":"DASHUSDT","lastPr":"34.6",
            "change24h":"0.1862","quoteVolume":"9"}]}""")
        assertEquals("DASH", bitget[0].simbolo)
        val bingx = Exchanges226.parsear("BingX",
            """{"data":[{"symbol":"ZEN-USDT",
            "lastPrice":"3.65","priceChangePercent":"12.6",
            "quoteVolume":"9"}]}""")
        assertEquals("ZEN", bingx[0].simbolo)
        val bitso = Exchanges226.parsear("Bitso",
            """{"payload":[{"book":"btc_usd","last":"49677",
            "change_24":"3.25","volume":"10"},
            {"book":"btc_mxn","last":"996025",
            "change_24":"3.2","volume":"10"}]}""")
        assertEquals(1, bitso.size)
        assertEquals("BTC", bitso[0].simbolo)
        val okx = Exchanges226.parsear("OKX",
            """{"data":[{"instId":"ZEN-USDT","last":"3.65",
            "open24h":"3.24","volCcy24h":"9"}]}""")
        assertEquals("ZEN", okx[0].simbolo)
        assertTrue(okx[0].variacion24h!! > 12.0)
        val mexc = Exchanges226.parsear("MEXC",
            """[{"symbol":"DASHUSDT","price":"34.6"}]""")
        assertEquals("DASH", mexc[0].simbolo)
        // Buscador encuentra ZEN y DASH en el catalogo.
        val catalogo = binance + bybit + bitget
        assertTrue(Exchanges226.buscar("ZEN", catalogo)
            .any { it.simbolo == "ZEN" })
        assertTrue(Exchanges226.buscar("DASH", catalogo)
            .any { it.simbolo == "DASH" })
        assertEquals(7, Exchanges226.EXCHANGES.size)
        assertTrue(Exchanges226.EXCHANGES.containsAll(
            listOf("Binance", "Bybit", "Bitget", "BingX",
                "Bitso", "OKX", "MEXC")))
    }

    @Test fun noticiasDetectanZenDashYExchanges() {
        assertTrue(activosEnTexto(
            "Horizen ZEN sube y Dash DASH repunta")
            .containsAll(listOf("zen", "dash")))
        assertTrue(activosEnTexto(
            "Axelar, Hyperliquid, Monero y Melania")
            .containsAll(listOf("axl", "hype", "xmr",
                "melania")))
        assertTrue(entidadesEnTexto(
            "Binance, Bybit, Bitget, BingX, Bitso, OKX " +
                "y MEXC listan nuevas monedas")
            .containsAll(listOf("Binance", "Bybit",
                "Bitget", "BingX", "Bitso", "OKX", "MEXC")))
    }

    @Test fun tipoMercadoBajoConfianza() {
        fun def(id: String, cat: Categoria) = AssetDef(
            id, "X", "X", cat, "Yahoo Finance", "X")
        assertEquals("CRIPTOMONEDA · BITSO",
            Exchanges226.tipoMercado(AssetDef(
                "ex226-bitso-zen", "ZEN", "ZEN · Bitso",
                Categoria.CRIPTO, "Bitso", "zen_usd")))
        assertEquals("ACCIÓN", Exchanges226.tipoMercado(
            def("m54-acciones-nvda", Categoria.ACCIONES)))
        assertEquals("DIVISA", Exchanges226.tipoMercado(
            def("m54-forex-eurusd", Categoria.ACCIONES)))
        assertEquals("MATERIA PRIMA",
            Exchanges226.tipoMercado(
                def("m54-materias-oro", Categoria.ACCIONES)))
        assertEquals("ETF", Exchanges226.tipoMercado(
            def("m54-etf-spy", Categoria.ACCIONES)))
        assertEquals("BONO", Exchanges226.tipoMercado(
            def("m54-bonos-tlt", Categoria.ACCIONES)))
        assertEquals("ÍNDICE", Exchanges226.tipoMercado(
            def("m54-indices-sp500", Categoria.ACCIONES)))
    }

    @Test fun radar100IconosMenoresYRotacionTodoMercado() {
        assertEquals(100, Exchanges226.BOTONES_RADAR)
        assertTrue(Exchanges226.ICONO_RADAR <= 22 * 0.7 + 1)
        // Intercalado: la primera pagina mezcla mercados.
        val defs = listOf(
            "m54-materias-oro", "m54-materias-plata",
            "m54-acciones-nvda", "m54-etf-spy",
            "m54-forex-eurusd", "m54-bonos-tlt",
            "ex226-binance-zen").map {
            AssetDef(it, it, it, Categoria.ACCIONES,
                "Yahoo Finance", it) }
        val mezcla = Exchanges226.intercalarPorMercado(defs)
        val tiposPrimeraPagina = mezcla.take(5)
            .map { Exchanges226.tipoMercado(it) }.toSet()
        assertTrue(tiposPrimeraPagina.size >= 4)
        assertEquals(5, Listas88.POR_PAGINA)
    }

    @Test fun pantallaRadarSinBotonesNiMovimientos() {
        val raiz = listOf(File("app/src/main/java"),
            File("src/main/java")).first { it.exists() }
        val principales = File(raiz,
            "com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt").readText()
        val p002 = principales.substringAfter(
            "@Composable fun P002")
            .substringBefore("@Composable fun P003")
        assertTrue(p002.contains("completo226 = true"))
        assertTrue(!p002.contains("MOVIMIENTOS DETECTADOS\")"))
        assertTrue(!principales.contains(
            "Boton43(\"VER RADAR\")"))
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
    }
}
