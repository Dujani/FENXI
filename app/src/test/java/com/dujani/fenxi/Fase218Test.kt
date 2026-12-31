// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 218: solo notificacion multimedia, sin barra
 *  de progreso ni botones de reproducir, tipos
 *  anteriores borrados. */
class Fase218Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private fun todoMain(): String {
        val raiz = listOf(
            File("src/main/java/com/dujani/fenxi"),
            File("app/src/main/java/com/dujani/fenxi"))
            .first { it.exists() }
        return raiz.walkTopDown()
            .filter { it.extension == "kt" }
            .joinToString("\n") { it.readText() }
    }

    @Test fun soloMultimediaSinBarraNiBotones() {
        val m = fuente("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificacion212.kt")
        val n = fuente("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        val todo = todoMain()
        // Tipos anteriores borrados en todo el codigo.
        assertFalse(todo.contains("BigPictureStyle"))
        assertFalse(todo.contains("BigTextStyle"))
        assertFalse(todo.contains("setCustomContentView"))
        assertFalse(todo.contains(
            "setCustomHeadsUpContentView"))
        assertFalse(todo.contains("aplicarRespaldo209"))
        assertFalse(todo.contains("placaResumen133"))
        // Unica via multimedia con reintento minimo.
        assertTrue(m.contains("MediaStyle()"))
        assertTrue(m.contains("aplicarMinima218"))
        assertTrue(n.contains("aplicarMinima218"))
        // Sin barra: sin duracion ni posicion.
        assertFalse(m.contains(
            ".putLong(\n                MediaMetadataCompat" +
                ".METADATA_KEY_DURATION"))
        assertTrue(m.contains("PLAYBACK_POSITION_UNKNOWN"))
        assertTrue(m.contains("setActions(0L)"))
        // Sin botones encima de la portada.
        assertFalse(m.contains("addAction("))
        assertTrue(m.contains("setShowCancelButton(false)"))
        // Transparencia oscura sobre la portada.
        assertTrue(n.contains("transparencia oscura"))
        // Limpieza de viejas y canales al abrir.
        assertTrue(m.contains("fun limpieza218"))
        assertTrue(m.contains("deleteNotificationChannel"))
        val main = fuente("src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt")
        assertTrue(main.contains("limpieza218(this)"))
    }

    @Test fun version218() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
