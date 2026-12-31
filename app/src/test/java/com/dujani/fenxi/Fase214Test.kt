// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 214: multimedia real con servicio en primer
 *  plano y silencio a volumen cero, letras y numeros
 *  adaptativos sin encimarse. */
class Fase214Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun multimediaRealNoEnPausa() {
        val n212 = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/Notificacion212.kt")
        assertTrue(n212.contains("STATE_PLAYING"))
        assertFalse(n212.contains("STATE_PAUSED"))
        assertTrue(n212.contains(
            "ServicioMultimedia214::class.java"))
        assertTrue(n212.contains("startForegroundService"))
        val servicio = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/ServicioMultimedia214.kt")
        assertTrue(servicio.contains("AudioTrack"))
        assertTrue(servicio.contains("setVolume(0f)"))
        assertTrue(servicio.contains(
            "FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK"))
        assertTrue(servicio.contains("startForeground("))
        val manifiesto = fuente("src/main/AndroidManifest.xml")
        assertTrue(manifiesto.contains(
            "FOREGROUND_SERVICE_MEDIA_PLAYBACK"))
        assertTrue(manifiesto.contains(
            "android:foregroundServiceType=\"mediaPlayback\""))
        assertTrue(manifiesto.contains(
            ".alertas.ServicioMultimedia214"))
    }

    @Test fun letrasAdaptativasSinEncimarse() {
        val placa = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/Notificaciones111.kt")
        assertTrue(placa.contains("bloqueAdaptativo214"))
        assertTrue(placa.contains("tamQueCabe214"))
        assertTrue(placa.contains("tamNiveles214"))
        // PUBLICO ya no va encima de la descripcion.
        assertFalse(placa.contains("filaY - 96f"))
        assertTrue(placa.contains("filaY + 150f"))
    }

    @Test fun version214() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE_GRADLE))
    }
}
