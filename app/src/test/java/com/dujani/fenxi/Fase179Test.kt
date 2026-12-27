// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.esVersionNueva179
import com.dujani.fenxi.actualizacion.parsearUpdateJson
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase179Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    // update.json real publicado en Latest v1.8.2
    // (medido 2026-12-26 contra el repositorio).
    private val updateReal182 =
        """{"version":"1.8.2","versionCode":179,"apk":"FENXI-v1.8.2-Alfa.apk","tamano":130515430,"sha256":"3b556cd2f3bd0a2eaae81fadd09c4d08e330edf9d3f53f17a53f9cd497eaf328"}"""

    @Test fun updateJsonRealSeDetectaSobreAnterior() {
        val r = parsearUpdateJson(updateReal182)
        assertNotNull(r)
        assertEquals(179L, r!!.versionCode)
        // Instalada 1.8.1 codigo 178: nueva.
        assertTrue(esVersionNueva179(
            r.etiqueta, r.versionCode,
            "1.8.1-fase177", 178L))
        // Instalada la misma 1.8.2 codigo 179: al dia.
        assertFalse(esVersionNueva179(
            r.etiqueta, r.versionCode,
            "1.8.2-fase178", 179L))
        // Mismo nombre pero codigo interno mayor: nueva.
        assertTrue(esVersionNueva179(
            "v1.8.2-alfa", 180L, "1.8.2-fase178", 179L))
    }

    @Test fun deteccionNoDependeSoloDelAtom() {
        val core = leer(
            "actualizacion/ActualizacionCore.kt")
        assertTrue(core.contains(
            "latest/download/update.json"))
        assertTrue(core.contains("esVersionNueva179"))
        assertTrue(core.contains("releases.atom"))
        // Sin cache en las consultas.
        assertTrue(core.contains("useCaches = false"))
        assertTrue(core.contains("no-cache, no-store"))
    }

    @Test fun avisoSiempreVisibleYDialogoAlAbrir() {
        val ui = leer("actualizacion/ActualizacionUi.kt")
        assertTrue(ui.contains("tarjetaVisible = true"))
        assertTrue(ui.contains(
            "consultar(forzar = true)"))
        assertTrue(ui.contains("delay(60_000L)"))
        assertTrue(ui.contains("dialogoDescartado179"))
        // Descarga solo si acepta, progreso 0-100.
        assertTrue(ui.contains("Descarga57.iniciar"))
        assertTrue(ui.contains("PROGRESO DE DESCARGA"))
    }

    @Test fun diagnosticoVisibleYVersion179() {
        val p = leer("pantallas/PantallasSecundarias.kt")
        assertTrue(p.contains("ULTIMA REVISION"))
        assertTrue(p.contains("codigoInstalado179"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
