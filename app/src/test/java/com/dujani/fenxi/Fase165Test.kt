// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase165Test {
    @Test fun anacroniaBotones() {
        val m = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo.kt").readText()
        assertTrue(m.contains("sin contorno exterior"))
        assertTrue(m.contains("CONFIRMACIÓN DE ENTRADA"))
        // Fase 204: fila TRADING, solo ENTRAR o
        // NO ENTRAR a la derecha.
        assertTrue(m.contains("\"TRADING\""))
        assertTrue(m.contains("unica225.trading"))
        assertTrue(File("src/main/java/com/dujani/fenxi/" +
            "analisis/AnacroniaDecisionUnica.kt").readText()
            .contains("textoTrading204"))
    }

    @Test fun version165() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
