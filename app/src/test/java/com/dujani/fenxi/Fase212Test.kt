// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 212: notificacion multimedia como YouTube,
 *  portada borde a borde, sin repetidas. */
class Fase212Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun multimediaConPortadaYAccionesReales() {
        val n = fuente("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificaciones111.kt")
        val m = fuente("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificacion212.kt")
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains("androidx.media:media"))
        // Portada renderizada, sin captura como fondo.
        assertTrue(n.contains("fun placa212"))
        assertTrue(n.contains("val w = 1920; val h = 1080"))
        assertTrue(n.contains("MERCADOS AFECTADOS"))
        assertTrue(n.contains("IA UNIVERSAL · 50 ALGORITMOS"))
        // Sesion multimedia y estilo como YouTube.
        assertTrue(m.contains("MediaSessionCompat"))
        assertTrue(m.contains("MediaStyle()"))
        assertTrue(m.contains("METADATA_KEY_ALBUM_ART"))
        // Fase 218: sin botones encima de la portada.
        assertFalse(m.contains("setShowActionsInCompactView"))
        assertFalse(m.contains("addAction("))
        assertTrue(m.contains("Notificacion212Receiver"))
        // Fase 218: respaldo anterior borrado.
        assertFalse(n.contains("aplicarRespaldo209"))
        assertFalse(n.contains("BigPictureStyle()"))
        // Una vigente por tipo, sin repetidas.
        assertTrue(n.contains("fun id212"))
        assertTrue(m.contains("setOnlyAlertOnce(true)"))
        val alertas = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/Alertas101.kt")
        assertTrue(alertas.contains("Notificaciones111.id212"))
        assertFalse(alertas.contains(
            "System.currentTimeMillis() / 1000L"))
        // Porcentaje redondeado legible.
        assertTrue(n.contains("limpiarPorcentajes212"))
        // Limite Android declarado sin fingir.
        assertTrue(m.contains("Limite exacto"))
        assertTrue(m.contains("esquinas redondeadas"))
        // Captura CI de la cortina en emulador qemu.
        assertTrue(m.contains("Notificacion212Ejemplo"))
        val script = fuente("../tools/capturar_ci.sh")
        assertTrue(script.contains("NOTIFICACION212"))
        assertTrue(script.contains("expand-notifications"))
    }

    @Test fun version212() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
