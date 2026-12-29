// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 211: BUSCAR SIMBOLO como boton de mercado. */
class Fase211Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun tarjetaMercadoYBuscadorUniversal() {
        val auto = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(auto.contains(
            "TOCA PARA ELEGIR MERCADO"))
        assertTrue(auto.contains("IconoActivo43(defActual.simbolo"))
        assertTrue(auto.contains("/USDT"))
        assertTrue(auto.contains(
            "BUSCAR SÍMBOLO · TODO EL MERCADO"))
        assertTrue(auto.contains("SIN LISTA FIJA"))
        assertTrue(auto.contains("buscarTradicional"))
        assertTrue(auto.contains("buscarCripto"))
        assertTrue(auto.contains("filtrar71"))
        assertTrue(auto.contains("FilaResultado211"))
        assertTrue(auto.contains("cargarMercado54"))
        // Fuera botones fijos de la ventana anterior.
        assertFalse(auto.contains("chunked(3).forEach { fila"))
        assertFalse(auto.contains(
            "Chip43(\"BUSCAR SÍMBOLO: \""))
        // Resto de Auto Trading intacto.
        listOf("INICIAR TRADING", "DETENER TODO AHORA",
            "PosicionesActivos208(", "ESTRATEGIAS IA")
            .forEach { assertTrue(it, auto.contains(it)) }
    }

    @Test fun version211() {
        assertEquals(213, VersionActual.CODIGO)
        assertEquals("1.11.6-fase212", VersionActual.NOMBRE)
    }
}
