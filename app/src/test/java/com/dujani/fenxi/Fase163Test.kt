// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase163Test {
    @Test fun qrValidoYConversion() {
        val c = File("src/main/java/com/dujani/fenxi/" +
            "ajustes/Carinosa104.kt").readText()
        assertTrue(c.contains("qrVerificado163"))
        assertTrue(c.contains("QR VERIFICADO"))
        assertTrue(c.contains("REINTENTAR PRECIO"))
        assertFalse(c.contains("MONTO SUGERIDO"))
    }

    @Test fun version163() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
