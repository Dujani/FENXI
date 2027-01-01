// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.trading.Complementos187
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase187Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta").readText()

    private fun quote(id: String, serie: List<Double>,
                      velas: List<Vela> = emptyList()) = Quote(
        assetId = id, precio = serie.lastOrNull() ?: 100.0,
        variacion24h = 1.0, serie = serie, velas = velas,
        fuente = "prueba", actualizadoEn = 0L)

    @Test fun backtestTodoElMercadoNoSoloBtc() {
        val serie = (1..80).map { 100.0 + it }
        val texto = Complementos187.backtestTodoMercado187(
            mapOf("btc" to quote("btc", serie),
                "eth" to quote("eth", serie.reversed()),
                "sol" to quote("sol", serie)))
        assertTrue(texto.contains("Todo el mercado"))
        assertTrue(texto.contains("BTC"))
        assertTrue(texto.contains("ETH"))
        assertTrue(texto.contains("SOL"))
        assertTrue(texto.contains("70%"))
        assertTrue(Complementos187
            .backtestTodoMercado187(emptyMap())
            .contains("SIN DATO"))
    }

    @Test fun ictTodoElMercadoNoSoloBtc() {
        val velas = (1..20).map {
            Vela(it * 1000L, 100.0 + it, 102.0 + it,
                99.0 + it, 101.0 + it, 1.0) }
        val def = AssetDef("eth", "ETH", "ETHEREUM",
            Categoria.CRIPTO, "Kraken", "ETH", 2, "USD")
        val texto = Complementos187.ictTodoMercado187(
            mapOf("eth" to quote("eth",
                (1..30).map { 100.0 + it }, velas),
                "btc" to quote("btc",
                    (1..30).map { 100.0 + it }, velas)), def)
        assertTrue(texto.contains("ETH"))
        assertTrue(texto.contains("Todo el mercado"))
        assertTrue(texto.contains("no solamente"))
    }

    @Test fun cadaComplementoEnSuSeccionSinPanelJunto() {
        val principales = leer(
            "pantallas/PantallasPrincipales.kt")
        assertFalse(principales.contains("Regimen187(state)")) // fase 196: oculto de la vista
        assertFalse(principales.contains("Backtest187(state)")) // fase 192: oculto por orden de Dujani
        assertFalse(principales.contains("Ict187(state, def)")) // fase 195: oculto de la vista
        assertFalse(principales.contains(
            "Patrones187(state, def)")) // fase 195
        assertFalse(principales.contains("DayTrading187(state)")) // fase 195
        // Fase 240: fuera de Noticias por orden
        // de Dujani; vive en su apartado.
        assertFalse(principales.contains(
            "Fundamental187(state)"))
        assertTrue(principales.contains("Cripto187(state)"))
        assertTrue(leer("mercados/DiezMercadosPortafolio.kt")
            .contains("Cartera187(state)"))
        assertTrue(leer("diseno/ComponentesPanelUi.kt")
            .contains("Swing187(state)"))
        assertTrue(leer("pantallas/PantallasSecundarias.kt")
            .contains("Memoria187()"))
        val auto = leer("trading/AutoTradingUi.kt")
        assertTrue(auto.contains("Disciplina187(state, e)"))
        assertFalse(auto.contains("PanelHabilidades183"))
        assertFalse(leer("trading/Habilidades.kt")
            .contains("PanelHabilidades183"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
