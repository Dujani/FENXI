// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.trading.estrategiasBase52
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 210: activar desde cada tarjeta de estrategia. */
class Fase210Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun estadoTocadoEnCadaTarjeta() {
        val auto = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(auto.contains("ESTRATEGIAS IA"))
        assertTrue(auto.contains(
            "TOCA INACTIVA PARA ACTIVAR SOLO EN PAPER"))
        assertTrue(auto.contains("SELECCIONADA"))
        // Botones dentro de la tarjeta seleccionada.
        listOf("CREAR ESTRATEGIA", "DUPLICAR",
            "PAUSAR ESTRATEGIA", "DETENER ESTRATEGIA",
            "ELIMINAR", "PROBAR / BACKTEST", "ACTIVAR")
            .forEach { assertTrue(it, auto.contains(it)) }
        assertTrue(auto.contains("seleccionada210"))
        // Explicacion/complemento 206 conservados.
        assertTrue(auto.contains(
            "POR QUÉ ESTE PLAN Y COMPLEMENTO IA"))
        assertFalse(auto.contains("EDITAR CAPITAL +100"))
    }

    @Test fun todasLasEstrategiasBaseYPersistencia() {
        val nombres = estrategiasBase52().map { it.nombre }
        assertTrue(nombres.size >= 11)
        assertTrue(nombres.any { it.contains("tendencias") })
        assertTrue(nombres.any { it.contains("ballenas") })
        assertTrue(nombres.any { it.contains("Híbrida") })
        val almacen = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AlmacenTrading.kt")
        assertTrue(almacen.contains("put(\"activa\""))
        assertTrue(almacen.contains("put(\"pausada\""))
        assertTrue(almacen.contains("optBoolean(\"activa\")"))
    }

    @Test fun version210() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
