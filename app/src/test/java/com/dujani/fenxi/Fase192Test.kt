// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.trading.VelasActivoAbierto
import com.dujani.fenxi.trading.Habilidades183
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase192Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    private fun quote(id: String, serie: List<Double> =
        emptyList(), velas: List<Vela> = emptyList(),
        variacion1h: Double? = null,
        volumenRatio: Double? = null) = Quote(
        assetId = id, precio = 100.0, variacion24h = 1.0,
        serie = serie, velas = velas, fuente = "prueba",
        actualizadoEn = 0L, variacion1h = variacion1h,
        volumenRatio = volumenRatio)

    private fun velas(n: Int) = (0 until n).map { i ->
        val base = 100.0 + i
        Vela(i * 1000L, if (i % 5 == 0) base + 2 else base, base + 3, base - 1,
            base + 1, 10.0) }

    private val coin = AssetDef("m54-acciones-coin",
        "COIN", "Coinbase", Categoria.ACCIONES,
        "Yahoo Finance", "COIN", 2, "USD")

    @Test fun backtestOcultoCompletoSinTocarAnacronia() {
        val principales = leer(
            "pantallas/PantallasPrincipales.kt")
        assertFalse(principales.contains(
            "Backtest187(state)"))
        assertTrue(principales.contains(
            "PanelMaquinaTiempo149(state, def)"))
        assertFalse(principales.contains(
            "Ict187(state, def)")) // fase 195
        assertFalse(principales.contains(
            "Patrones187(state, def)")) // fase 195
        assertFalse(principales.contains(
            "DayTrading187(state)")) // fase 195
        val complementos = leer(
            "trading/ComplementosTrading.kt")
        assertFalse(complementos.contains(
            "fun Backtest187"))
    }

    @Test fun ictRecibeVelasRealesDeLaGrafica() {
        // Captura de Dujani: grafica 4H con 164 velas
        // reales y 151 activos cargados, pero ICT decia
        // COIN SIN DATO 0 minimo 12 porque leia la
        // cotizacion sin velas. Ahora recibe las de la
        // grafica del activo abierto.
        val texto = VelasActivoAbierto.ict192(
            mapOf("m54-acciones-coin" to
                quote("m54-acciones-coin")),
            coin, "4H" to velas(164))
        assertTrue(texto.contains("COIN"))
        assertTrue(texto.contains("164 velas reales"))
        assertTrue(texto.contains("temporalidad 4H"))
        assertTrue(texto.contains("Bloque de ordenes"))
        assertFalse(texto.contains("SIN DATO"))
        assertFalse(texto.contains("M54"))
    }

    @Test fun ictMotivoExactoSiDeVerdadFaltan() {
        val texto = VelasActivoAbierto.ict192(emptyMap(), coin,
            "4H" to velas(5))
        assertTrue(texto.contains("hay 5 velas reales"))
        assertTrue(texto.contains("faltan 7"))
        assertTrue(texto.contains("minimo de 12"))
    }

    @Test fun patronesRecibeSerieRealDeLaGrafica() {
        val texto = VelasActivoAbierto.patrones192(
            mapOf("m54-acciones-coin" to
                quote("m54-acciones-coin")),
            coin, "4H" to velas(164))
        assertTrue(texto.contains("164 puntos reales"))
        assertTrue(texto.contains(
            "Hombro-cabeza-hombro"))
        assertFalse(texto.contains("SIN DATO"))
        val corto = VelasActivoAbierto.patrones192(emptyMap(), coin,
            "4H" to velas(10))
        assertTrue(corto.contains("hay 10 puntos"))
        assertTrue(corto.contains("faltan 20"))
        assertTrue(corto.contains("minimo de 30"))
    }

    @Test fun nombresRealesSinClaveInterna() {
        assertEquals("NVDA", VelasActivoAbierto.nombreReal192(
            "m54-acciones-nvda"))
        assertEquals("IBIT", VelasActivoAbierto.nombreReal192(
            "m54-etf-ibit"))
        assertEquals("BTC", VelasActivoAbierto.nombreReal192(
            "m54-cripto-btc"))
        assertEquals("PLATA", VelasActivoAbierto.nombreReal192(
            "m54-materias-plata"))
        assertEquals("NASDAQ", VelasActivoAbierto.nombreReal192(
            "m54-indices-nasdaq"))
        assertEquals("S&P 500", VelasActivoAbierto.nombreReal192(
            "m54-indices-sp500"))
        assertEquals("S&P 500", VelasActivoAbierto.nombreReal192(
            "sp500"))
    }

    @Test fun dayTradingRenglonesSinDuplicados() {
        val quotes = mapOf(
            "nvda" to quote("nvda", variacion1h = 2.0,
                volumenRatio = 1.5),
            "m54-acciones-nvda" to quote(
                "m54-acciones-nvda", variacion1h = 2.0,
                volumenRatio = 1.5),
            "plata" to quote("plata", variacion1h = -1.0,
                volumenRatio = 0.8),
            "m54-materias-plata" to quote(
                "m54-materias-plata", variacion1h = -1.0,
                volumenRatio = 0.8),
            "nasdaq" to quote("nasdaq",
                variacion1h = 0.5),
            "m54-indices-nasdaq" to quote(
                "m54-indices-nasdaq", variacion1h = 0.5),
            "sp500" to quote("sp500", variacion1h = 0.4),
            "m54-indices-sp500" to quote(
                "m54-indices-sp500", variacion1h = 0.4))
        val filas = VelasActivoAbierto.filasDayTrading192(quotes)
        assertEquals(listOf("NVDA", "PLATA", "NASDAQ",
            "S&P 500"), filas.map { it.nombre })
        val texto = Habilidades183.dayTrading183(quotes)
        assertFalse(texto.contains("M54"))
        assertTrue(texto.contains("NVDA 1 h"))
        assertTrue(texto.contains("sin ordenes reales"))
        assertTrue(texto.contains(
            "dinero real sigue bloqueado"))
        // Cada activo en su renglon, no parrafo corrido.
        assertTrue(texto.lines().size >= 5)
    }

    @Test fun graficaEntregaVelasYVersion192() {
        assertTrue(leer("diseno/PrimitivasPantallasUi.kt")
            .contains("VelasGrafica192.guardar"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
