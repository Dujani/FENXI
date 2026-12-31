// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase168Test {
    @Test fun anacroniaSoloTexto() {
        val a = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos.kt").readText()
        assertFalse(a.contains(
            "Etiqueta43(\"EVIDENCIA FONDOS/ETF"))
        val m = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo.kt").readText()
        assertTrue(m.contains("botones"))
        // Fase 225: confirmacion y direccion
        // predominante viven en la unica decision.
        val u = File("src/main/java/com/dujani/fenxi/" +
            "analisis/AnacroniaDecisionUnica.kt").readText()
        assertTrue(u.contains("textoConfirmacion204"))
        assertTrue(u.contains("predominante207"))
        assertTrue(m.contains("unica225"))
    }

    @Test fun version168() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
