// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Fase 198: captura de Dujani 2026-12-27. Las dos
 * placas historial mostraban «91 SESIONES» azul a
 * la izquierda y el historial blanco a la derecha.
 * Su orden: historial a la izquierda y las sesiones
 * a la derecha en azul, mismo numero real.
 */
class Fase198Test {

    private fun fuente(ruta: String): String {
        val candidatos = listOf(
            File(ruta), File("app/$ruta"),
            File("../$ruta"))
        return candidatos.first { it.exists() }
            .readText()
    }

    @Test fun historialIzquierdaSesionesDerechaAzul() {
        val ui = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "analisis/MaquinaTiempo.kt")
        // Fase 250: ANACRONIA en botones de tres
        // columnas como Secciones; ya no placas
        // anchas historial/sesiones de una linea.
        // Titulo centrado y dato principal centrado
        // en su color, texto completo al tocar.
        assertTrue(ui.contains("BotonSeccion52"))
        assertTrue(ui.contains(
            "Anacronia250Core.COLUMNAS250"))
        assertTrue(ui.contains("Text(titulo250"))
        assertTrue(ui.contains("Text(principal250"))
        assertTrue(ui.contains(
            "textAlign = TextAlign.Center"))
        assertFalse(ui.contains("if (unaLinea177) {"))
        assertFalse(ui.contains(
            "\"TOCÓ EL PRECIO PARA ENTRAR\""))
        // Cobre41 es el azul tecnico actual.
        val acentos = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "diseno/AcentosCobreUi.kt")
        assertTrue(acentos.contains(
            "val Cobre41 = " +
                "IndustrialRetrofuturistaCore.azulTecnico"))
    }

    @Test fun versionFase198() {
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
