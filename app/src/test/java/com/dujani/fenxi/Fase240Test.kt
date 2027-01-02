// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.Fase217NoticiasCore
import com.dujani.fenxi.nucleo.NewsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 240: IA Noticias de raiz, Fundamental
 *  fuera de Noticias, 7.1/10 a la izquierda,
 *  TradingAgents en ANACRONIA y fluidez scroll. */
class Fase240Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version240() {
        assertEquals("1.14.14-fase250",
            VersionActual.NOMBRE)
        assertEquals(251, VersionActual.CODIGO)
    }

    @Test fun motivoExacto240() {
        assertTrue(Fase217NoticiasCore
            .motivoNoUsable231(
                "MOTOR INTEGRADO NO RESPONDIO: " +
                    "TOCA INICIAR", true)
            .startsWith("MOTOR INTEGRADO"))
        assertTrue(Fase217NoticiasCore
            .motivoNoUsable231(
                "SIN MODELO PRINCIPAL: ELIGE UNO",
                true).startsWith("SIN MODELO"))
        val noticia = NewsItem("BTC sube",
            "https://ejemplo.test/2", "Prueba",
            "ES", "Mercado", 0L, "")
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(
                "Sentimiento optimista, impacto " +
                    "significativo", listOf(noticia))
        assertTrue(mapa.values.single()
            .contains("POSITIVO"))
        assertTrue(mapa.values.single()
            .contains("ALTO"))
    }

    @Test fun cableado240() {
        val principales = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "pantallas/PantallasPrincipales.kt")
        assertFalse(principales.contains(
            "Fundamental187(state)"))
        assertTrue(principales.contains(
            "remember(cubo240"))
        val auto = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "trading/AutoTradingUi.kt")
        assertFalse(auto.contains(
            "PanelTradingAgents237(state,"))
        val maquina = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "analisis/MaquinaTiempo.kt")
        // Fase 242: sin contorno aparte.
        assertFalse(maquina.contains(
            "PanelTradingAgents237(state, def,"))
        assertTrue(maquina.contains(
            "TRADINGAGENTS JUEZ"))
        val impacto = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "noticias/NoticiasImpacto.kt")
        assertTrue(impacto.indexOf(
            "numeros a la izquierda") <
            impacto.indexOf("BarraSemaforo92(",
                impacto.indexOf(
                    "numeros a la izquierda")))
        val main = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt")
        assertTrue(main.contains(
            "actualizarModelosRepo"))
        assertTrue(main.contains(
            "extrasRescate240"))
    }
}
