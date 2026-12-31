// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.trading.Fuentes188
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase188Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun cadenaSinClaveMempoolYConClaveWhale() {
        val mempool = """[{"txid":"abc1234567890","value":2500000000},{"txid":"def","value":100000}]"""
        val lineas = Fuentes188.parseMempool188(mempool)
        assertEquals(1, lineas.size)
        assertTrue(lineas[0].contains("BTC 25.00"))
        assertTrue(lineas[0].contains("sin clave"))
        val whale = """{"transactions":[{"blockchain":"ethereum","symbol":"eth","amount":12000.5,"amount_usd":36000000,"from":{"owner_type":"unknown"},"to":{"owner_type":"exchange"}}]}"""
        val w = Fuentes188.parseWhaleAlert188(whale)
        assertTrue(w[0].contains("ETH"))
        assertTrue(w[0].contains("Whale Alert"))
        assertTrue(Fuentes188.parseMempool188("[]")
            .isEmpty())
    }

    @Test fun dividendosYahooSinClaveYAlphaConClave() {
        val yahoo = """{"chart":{"result":[{"events":{"dividends":{"1740805200":{"amount":1.696,"date":1742563800},"1730000000":{"amount":1.5,"date":1731000000}}}}]}}"""
        val d = Fuentes188.parseDividendosYahoo188(
            yahoo, "SPY")
        assertNotNull(d)
        assertTrue(d!!.contains("SPY"))
        assertTrue(d.contains("1.6960"))
        assertTrue(d.contains("sin clave"))
        val alpha = """{"data":[{"ex_dividend_date":"2026-11-13","payment_date":"2026-11-26","amount":"0.26"}]}"""
        val a = Fuentes188.parseDividendosAlpha188(
            alpha, "AAPL")
        assertTrue(a!!.contains("Alpha Vantage"))
        assertNull(Fuentes188.parseDividendosYahoo188(
            "{}", "SPY"))
    }

    @Test fun gananciasNasdaqSinClaveYAlphaConClave() {
        val nasdaq = """{"data":{"rows":[{"symbol":"AAPL","name":"Apple","time":"time-after-hours","epsForecast":"$1.50"}]}}"""
        val n = Fuentes188.parseGananciasNasdaq188(nasdaq)
        assertTrue(n[0].contains("AAPL"))
        assertTrue(n[0].contains("Nasdaq sin clave"))
        val alpha = """{"quarterlyEarnings":[{"reportedDate":"2026-10-30","reportedEPS":"1.85","estimatedEPS":"1.74","surprisePercentage":"6.32"}]}"""
        val a = Fuentes188.parseGananciasAlpha188(
            alpha, "AAPL")
        assertTrue(a!!.contains("1.85"))
        assertTrue(a.contains("Alpha Vantage"))
        assertTrue(Fuentes188
            .parseGananciasNasdaq188("{}").isEmpty())
    }

    @Test fun ambasViasEnSusSeccionesSinInventar() {
        val comp = leer("trading/ComplementosTrading.kt")
        assertTrue(comp.contains("Fuentes188.dividendos188"))
        assertTrue(comp.contains("Fuentes188.ganancias188"))
        assertTrue(comp.contains("Fuentes188.cadena188"))
        assertFalse(comp.contains(
            "falta fuente de dividendos sin clave"))
        assertFalse(comp.contains(
            "falta fuente sin clave verificada"))
        val fuentes = leer("trading/Fuentes.kt")
        assertTrue(fuentes.contains("mempool.space"))
        assertTrue(fuentes.contains("query1.finance.yahoo.com"))
        assertTrue(fuentes.contains("api.nasdaq.com"))
        assertTrue(fuentes.contains("whale-alert.io"))
        assertTrue(fuentes.contains("alphavantage.co"))
        assertTrue(fuentes.contains("BovedaProveedores"))
        assertTrue(fuentes.contains("campo cifrado"))
        assertTrue(fuentes.contains("PRÓXIMAMENTE"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
