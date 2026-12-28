// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase168Test {
    @Test fun anacroniaSoloTexto() {
        val a = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos31.kt").readText()
        assertFalse(a.contains(
            "Etiqueta43(\"EVIDENCIA FONDOS/ETF"))
        val m = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo149.kt").readText()
        assertTrue(m.contains("botones"))
        assertTrue(m.contains("textoConfirmacion204"))
        assertTrue(m.contains("textoDireccion207"))
    }

    @Test fun version168() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
