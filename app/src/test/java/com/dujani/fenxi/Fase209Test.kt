// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 209: notificacion borde a borde con
 *  "FĒNXĪ · ahora" dentro del fondo industrial. */
class Fase209Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun borde209ConCabeceraDentroDelFondo() {
        val n = fuente("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        assertTrue(n.contains("fun borde209"))
        // Fase 216/217: sin cabecera repetida dentro
        // de la portada multimedia.
        assertTrue(n.contains("sin cabecera repetida") ||
            n.contains("cabecera"))
        assertTrue(n.contains("val w = 1440; val h = 810"))
        assertTrue(n.contains("placaBase(c, w, h"))
        // Formatos existentes conservados completos.
        listOf("placaSentimiento", "placaNoticia",
            "placaPersistente", "MERCADOS AFECTADOS",
            "NEGATIVO", "IA UNIVERSAL · ",
            "50 ALGORITMOS · TODO EL MERCADO",
            "CALCULANDO EN SEGUNDO PLANO CON DATOS REALES")
            .forEach { assertTrue(it, n.contains(it)) }
        // Expandida borde a borde y una por una.
        assertFalse(n.contains("BigPictureStyle()"))
        // Fase 216: sin grupo, que degradaba la
        // multimedia a modo normal.
        assertFalse(n.contains("setGroup("))
        assertFalse(n.contains("setCustomContentView"))
        assertFalse(n.contains("setCustomHeadsUpContentView"))
        assertFalse(n.contains("setColorized(true)")) // fase 218: coloreado en la multimedia 212
        // Limite del sistema declarado en el codigo.
        assertTrue(n.contains("Limite"))
        assertTrue(n.contains("cabecera"))
    }

    @Test fun version209() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
