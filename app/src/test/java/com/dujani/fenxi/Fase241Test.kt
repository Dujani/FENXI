// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 241: Auto Trading carga rapido sin
 *  congelar la app. */
class Fase241Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version241() {
        assertEquals("1.14.6-fase242",
            VersionActual.NOMBRE)
        assertEquals(243, VersionActual.CODIGO)
    }

    @Test fun cargaParalela241() {
        val main = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt")
        assertTrue(main.contains("velasFrescas241"))
        assertTrue(main.contains("ballenasFrescas241"))
        assertTrue(main.contains("iaFresca241"))
        assertTrue(main.contains("async(Dispatchers.IO)"))
        val auto = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "trading/AutoTradingUi.kt")
        assertTrue(auto.contains("precios241"))
        assertFalse(auto.contains("delay(350L)"))
    }
}
