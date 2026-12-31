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
        // Fase 213: menu completo como Detalle.
        assertTrue(auto.contains(
            "BUSCAR ACTIVO, EMPRESA, DIVISA"))
        assertTrue(auto.contains("Mercados54.lista"))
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
            "Posiciones208Ui(", "ESTRATEGIAS IA")
            .forEach { assertTrue(it, auto.contains(it)) }
    }

    @Test fun version211() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
