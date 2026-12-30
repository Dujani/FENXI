// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase159Test {
    @Test fun anacroniaTalCualImagen() {
        val mt = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo149.kt").readText()
        assertTrue(mt.contains("ANACRONÍA"))
        assertTrue(mt.contains("\"GANAS\""))
        assertTrue(mt.contains("\"PIERDES\""))
        assertTrue(mt.contains("TOCÓ EL PRECIO PARA ENTRAR"))
        assertTrue(mt.contains("textoToco225"))
        assertTrue(mt.contains("GANADORA"))
        assertTrue(mt.contains("OPERACIÓN RECOMENDADA:"))
        assertTrue(mt.contains("CERRAR OPERACIÓN:"))
        assertTrue(mt.contains("CONFIRMACIÓN DE ENTRADA"))
        assertFalse(mt.contains("MÁQUINA DEL TIEMPO\""))
        val pp = File("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt").readText()
        assertTrue(pp.contains("COBRAR GANANCIA"))
        assertTrue(pp.contains("CORTAR PÉRDIDA"))
        assertFalse(pp.contains(
            "PanelPlan152(state, defSenal,"))
    }

    @Test fun version159() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
