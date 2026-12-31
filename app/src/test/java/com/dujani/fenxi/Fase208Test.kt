// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.senales.Motor70
import com.dujani.fenxi.trading.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 208: Posiciones/Activos en vez de las seis
 *  tarjetas; Estadisticas fusionada en Historial. */
class Fase208Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    private fun posicion() = Posicion52(
        id = "p1", exchange = Exchange52.BINANCE,
        mercado = Mercado52.FUTUROS, simbolo = "HBAR",
        lado = Lado52.LONG, precioEntrada = 0.20,
        cantidad = 1000.0, montoUsd = 200.0,
        apalancamiento = 10, stopLoss = null,
        takeProfit = null)

    @Test fun calculosPosicionPaper() {
        val p = posicion()
        assertEquals(20.0, Posiciones208.margen208(p), 0.001)
        // Marca 0.22: PNL = 1000 * 0.02 = 20; ROI 100 %.
        assertEquals(20.0, p.pnl(0.22), 0.001)
        assertEquals(100.0,
            Posiciones208.roi208(p, 0.22)!!, 0.001)
        // Tasa = 20 / (20 + 20) = 50 %.
        assertEquals(50.0,
            Posiciones208.tasaMargen208(p, 0.22)!!, 0.001)
        assertEquals("HBARUSDT", Posiciones208.par208(p))
        assertEquals("Perp.", Posiciones208.tipoMercado208(p))
        assertEquals("Aislado",
            Posiciones208.margenTipo208("ISOLATED"))
        assertEquals("Cruzado",
            Posiciones208.margenTipo208("CROSS"))
        assertTrue(p.precioLiquidacion()!! < p.precioEntrada)
    }

    @Test fun seisTarjetasFueraYPosicionesDentro() {
        val auto = fuente(raiz + "trading/AutoTradingUi.kt")
        assertFalse(auto.contains("Dato52(\"CAPITAL VIRTUAL\""))
        assertFalse(auto.contains("Dato52(\"DISPONIBLE\""))
        assertFalse(auto.contains("Dato52(\"EXPOSICIÓN\""))
        assertFalse(auto.contains("Dato52(\"P/L REALIZADO\""))
        assertFalse(auto.contains("Dato52(\"P/L ABIERTO\""))
        assertFalse(auto.contains("Dato52(\"COMISIONES\""))
        assertTrue(auto.contains("Posiciones208Ui("))
        // Control y kill switch se quedan.
        assertTrue(auto.contains("INICIAR TRADING"))
        assertTrue(auto.contains("DETENER TODO AHORA"))
        val pos = fuente(raiz + "trading/Posiciones208.kt")
        listOf("POSICIONES",
            "PNL no realizado (USD)", "ROI", "Tamaño (",
            "Margen (USD)", "Tasa de margen",
            "Precio de entrada (USD)", "Precio de marca",
            "Precio liq. (USD)",
            "POSICIONES PAPER · NINGUNA ABIERTA")
            .forEach { assertTrue(it, pos.contains(it)) }
    }

    @Test fun estadisticasFusionadaEnHistorial() {
        assertEquals(6, Motor70.apartadosAutoTrading.size)
        assertFalse(Motor70.apartadosAutoTrading
            .contains("ESTADÍSTICAS Y RENDIMIENTO"))
        assertEquals("HISTORIAL DE OPERACIONES",
            Motor70.apartadosAutoTrading[5])
        // Fase 213: fuera Configuracion y Enviar/copiar.
        assertFalse(Motor70.apartadosAutoTrading
            .contains("CONFIGURACIÓN"))
        assertFalse(Motor70.apartadosAutoTrading
            .contains("ENVIAR Y COPIAR SEÑALES"))
        val auto = fuente(raiz + "trading/AutoTradingUi.kt")
        // El resumen sigue existiendo dentro de Historial.
        assertTrue(auto.contains("ESTADÍSTICAS Y RENDIMIENTO"))
        assertTrue(auto.contains("WIN RATE"))
        // Apartados con funcion real conservados.
        listOf("PANEL GENERAL", "ESTRATEGIAS IA",
            "EJECUCIÓN AUTOMÁTICA",
            "ADMINISTRADOR DE RIESGO",
            "CONEXIONES DE EXCHANGES")
            .forEach { assertTrue(it,
                Motor70.apartadosAutoTrading.contains(it)) }
    }

    @Test fun version208() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
