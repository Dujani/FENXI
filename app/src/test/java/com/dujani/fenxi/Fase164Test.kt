// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase164Test {
    @Test fun evidenciaTarjetaCorta() {
        val a = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos31.kt").readText()
        assertTrue(a.contains("tarjeta visual corta"))
        // Fase 177: ese texto va oculto, detalle al tocar.
        assertFalse(a.contains("TOCA PARA EL DETALLE DE FONDOS"))
        val m = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo149.kt").readText()
        assertTrue(m.contains("FALTA TRAER HISTÓRICO"))
    }

    @Test fun version164() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
