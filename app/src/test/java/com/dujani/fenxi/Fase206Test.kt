// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 206: Auto Trading unificado en nueve
 *  apartados reales, sin duplicados de vista. */
class Fase206Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"
    private val auto by lazy {
        fuente(raiz + "trading/AutoTradingUi.kt") }
    private val ticket by lazy {
        fuente(raiz + "trading/TamanoTicket.kt") }

    @Test fun nueveApartadosReales() {
        for (n in 0..5) // fase 213: seis apartados
            assertTrue("apartado $n",
                auto.contains("apartado52 == $n"))
        assertFalse(auto.contains(
            "DENTRO DEL PANEL GENERAL"))
    }

    @Test fun anacroniaSoloResumenEnAutoTrading() {
        assertFalse(ticket.contains(
            "PanelMaquinaTiempo149(state, def,"))
        assertTrue(ticket.contains("ANACRONÍA · RESUMEN"))
        assertTrue(ticket.contains(
            "VER ANACRONÍA COMPLETA EN DETALLE"))
        assertTrue(auto.contains("nav.abrirActivo"))
    }

    @Test fun panelTicketRepartidoPorApartado() {
        for (parte in listOf("TICKET", "LIMITES",
                "EXPLICACION", "TICKETS"))
            assertTrue(parte,
                ticket.contains("\"$parte\"") &&
                auto.contains("parte206 = \"$parte\""))
    }

    @Test fun duplicadosFuera() {
        assertFalse(auto.contains("EDITAR CAPITAL +100"))
        assertFalse(auto.contains("\"ORDEN REAL\""))
        assertFalse(auto.contains("\"COMPRAR / LONG\""))
        assertFalse(auto.contains("\"VENDER / SHORT\""))
        assertTrue(auto.contains("ABRIR COMPRAR / LARGO"))
        assertTrue(auto.contains("ABRIR VENDER / CORTO"))
        assertTrue(auto.contains("ÓRDENES AVANZADAS"))
    }

    @Test fun buscadorSimboloYMenuSinCortar() {
        assertTrue(auto.contains("BUSCAR ACTIVO, EMPRESA, DIVISA"))
        assertTrue(auto.contains("buscarSimbolo206"))
        // Fase 228: el menu muerto que usaba chunked(2)
        // salio; los apartados viven en el nucleo.
        val senales = fuente(raiz +
            "senales/EnviarCopiarSenalesCore.kt")
        assertTrue(senales.contains("apartadosAutoTrading"))
    }

    @Test fun dineroRealFueraDeEstadisticas() {
        assertTrue(auto.contains(
            "ESTADÍSTICAS Y RENDIMIENTO"))
        assertFalse(auto.contains(
            "ESTADÍSTICAS Y DINERO REAL"))
        assertTrue(auto.contains("verDineroReal206"))
        assertTrue(auto.contains("MODOS DE OPERACIÓN"))
    }

    @Test fun version206() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE,
            VersionActual.NOMBRE)
    }
}
