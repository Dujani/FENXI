// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase243Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    @Test fun version243() {
        assertEquals("1.14.12-fase248",
            VersionActual.NOMBRE)
        assertEquals(249, VersionActual.CODIGO) }
    @Test fun scrollPerezoso243() {
        val auto = fuente("src/main/java/com/" +
            "dujani/fenxi/trading/AutoTradingUi.kt")
        assertTrue(auto.contains(
            "CuerpoPerezoso243"))
        assertTrue(auto.contains("senalPlan243"))
        assertTrue(auto.contains("datosTicket243"))
        assertFalse(auto.contains(
            "Cuerpo43(claveScroll217 = apartado52)"))
        val prim = fuente("src/main/java/com/" +
            "dujani/fenxi/diseno/" +
            "PrimitivasPantallasUi.kt")
        assertTrue(prim.contains("LazyColumn"))
        assertTrue(prim.contains(
            "LocalRelieveReducido243")) }
}
