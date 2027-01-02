// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.pantallas.Secciones239Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase249Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version249() {
        assertEquals("1.14.19-fase255", VersionActual.NOMBRE)
        assertEquals(256, VersionActual.CODIGO)
    }

    @Test fun reglasAlertaEnSecciones249() {
        val lista = Secciones239Core.secciones239
        val reglas = lista.single { it.numero == "007" }
        assertEquals("REGLAS DE ALERTA", reglas.titulo)
        assertEquals("CONFIGURA CUANDO AVISARTE",
            reglas.subtitulo)
        // Fase 251: 26 - 7 entradas con otra
        // puerta = 19; 029 queda de puerta.
        assertEquals(19, lista.size)
        assertEquals(lista.size,
            lista.map { it.numero }.distinct().size)
    }

    @Test fun bloqueSegundaImagenSoloEnReglas249() {
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        val p006 = ui.substringAfter(
            "@Composable fun P006").substringBefore(
            "@Composable fun P007")
        val p007 = ui.substringAfter(
            "@Composable fun P007").substringBefore(
            "@Composable fun P008")
        // Fuera de Alertas: filtros, conteos, aviso,
        // lista de reglas y NUEVA ALERTA.
        assertFalse(p006.contains("SIN REGLAS EN ESTE FILTRO"))
        assertFalse(p006.contains("Boton43(\"NUEVA ALERTA\")"))
        assertFalse(p006.contains("\"Disparadas\""))
        assertFalse(p006.contains("Dato43(\"CRÍTICAS\""))
        // Dentro de Reglas, abajo de repetir/silencio.
        val repetir = p007.indexOf("REPETIR CADA")
        assertTrue(repetir >= 0)
        listOf("Todas", "Activas", "Disparadas",
            "Pausadas", "SIN REGLAS EN ESTE FILTRO",
            "NUEVA ALERTA", "GUARDAR REGLA",
            "ELIMINAR TODAS LAS REGLAS").forEach { t ->
            assertTrue(t, p007.indexOf(t, repetir) > repetir)
        }
        assertTrue(p007.contains("CONFIRMACIÓN IA"))
        assertTrue(p007.contains("vm.guardarRegla"))
        assertTrue(p007.contains("vm.borrarRegla"))
    }
}
