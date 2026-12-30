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
                "analisis/MaquinaTiempo149.kt")
        val rama = ui.substringAfter(
            "if (unaLinea177) {")
            .substringBefore("} else Row(")
        // Historial (nombre) primero, a la izquierda,
        // en blanco Crema42.
        val posHistorial = rama.indexOf(
            "Text(nombre, color = Crema42")
        // Sesiones (valor) despues, a la derecha, en
        // azul Cobre41 (azulTecnico), alineadas al fin.
        val posSesiones = rama.indexOf(
            "Text(valor, color = Cobre41")
        assertTrue(posHistorial >= 0)
        assertTrue(posSesiones > posHistorial)
        assertTrue(rama.contains(
            "textAlign = TextAlign.End"))
        // Ya no queda el orden anterior de la fase 189.
        assertFalse(rama.contains(
            "sesiones\n                    // muy a la izquierda"))
        // Fase 225: una sola placa historial con el
        // numero real de sesiones calculado, toco X
        // de Y sesiones y las que no tocaron en la
        // misma fila, sin repetir las sesiones.
        assertTrue(ui.contains(
            "\"TOCÓ EL PRECIO PARA ENTRAR\""))
        assertTrue(ui.contains("textoToco225(r.disparos"))
        assertTrue(ui.contains("r.sesionesReales"))
        assertTrue(ui.contains("r.noDispararon"))
        assertEquals(1, Regex("textoToco225")
            .findAll(ui).count())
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
