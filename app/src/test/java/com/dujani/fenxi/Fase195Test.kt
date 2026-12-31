// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase195Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun apartadosOcultosDeLaVista() {
        // Orden de Dujani 2026-12-26: «En esa que se
        // vean estos apartados estos botones si no
        // son necesarios a la vista pues solamente
        // ocúltalos.» Capturas con INVESTIGACION Y
        // BACKTEST AUDITADO pared de 147 activos,
        // ICT DINERO INTELIGENTE, PATRONES DE
        // GRAFICA y DAY TRADING TEMPORALIDADES.
        val principales = leer(
            "pantallas/PantallasPrincipales.kt")
        assertFalse(principales.contains(
            "Backtest187(state)"))
        assertFalse(principales.contains(
            "Ict187(state, def)"))
        assertFalse(principales.contains(
            "Patrones187(state, def)"))
        assertFalse(principales.contains(
            "DayTrading187(state)"))
        assertTrue(principales.contains("Fase 195"))
    }

    @Test fun logicaDentroYAnacroniaIntacta() {
        // Solo se ocultan de la vista: la logica de
        // ICT, Patrones y Day Trading sigue dentro,
        // y ANACRONIA/Maquina del Tiempo no se toca.
        val complementos = leer(
            "trading/ComplementosTrading.kt")
        assertTrue(complementos.contains(
            "fun Ict187"))
        assertTrue(complementos.contains(
            "fun Patrones187"))
        assertTrue(complementos.contains(
            "fun DayTrading187"))
        val principales = leer(
            "pantallas/PantallasPrincipales.kt")
        assertTrue(principales.contains(
            "PanelMaquinaTiempo149(state, def)"))
    }

    @Test fun version195() {
        val gradle = File("build.gradle.kts")
            .readText()
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE))
    }
}
