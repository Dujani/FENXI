// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase244Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    @Test fun version244() {
        assertEquals("1.14.12-fase248",
            VersionActual.NOMBRE)
        assertEquals(249, VersionActual.CODIGO) }
    @Test fun fondoLimitado244() {
        val main = fuente("src/main/java/com/" +
            "dujani/fenxi/MainActivity.kt")
        assertTrue(main.contains("fondo244"))
        assertTrue(main.contains("carga244Job"))
        assertTrue(main.contains("cambio244"))
        val auto = fuente("src/main/java/com/" +
            "dujani/fenxi/trading/AutoTradingUi.kt")
        assertTrue(auto.contains("cubo244"))
        assertTrue(auto.contains(
            "limitedParallelism(1)"))
        val shader = fuente("src/main/java/com/" +
            "dujani/fenxi/diseno/" +
            "MotorVisualShader.kt")
        assertTrue(shader.contains(
            "LocalRelieveReducido243")) }
}
