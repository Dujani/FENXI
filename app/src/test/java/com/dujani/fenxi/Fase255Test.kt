// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.mercados.Mercados54
import com.dujani.fenxi.mercados.MercadosUnificados248
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 255: iconos originales de todo el mercado
 *  centrados dentro del contorno, adaptados a ese
 *  contorno, tamano visual uniforme y sin siglas. */
class Fase255Test {
    private fun fuente(ruta: String) =
        listOf(File(ruta), File("app/$ruta"))
            .first { it.exists() }.readText()

    @Test fun version255() {
        assertEquals("1.14.19-fase255",
            VersionActual.NOMBRE)
        assertEquals(256, VersionActual.CODIGO)
    }

    @Test fun conteoMercado255() {
        assertEquals(819,
            Mercados54.todos.size)
        assertEquals(525,
            MercadosUnificados248.cripto.size)
    }

    @Test fun normalizacionCentrada255() {
        val s = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/IconosOriginales.kt")
        assertTrue(s.contains("fun normalizar255"))
        assertTrue(s.contains("val lado = 160"))
        assertTrue(s.contains("val aire = 8f"))
        assertTrue(s.contains("(lado - dw) / 2f"))
        assertTrue(s.contains("(lado - dh) / 2f"))
        assertTrue(s.contains("normalizar255(deAsset)"))
        assertTrue(s.contains("normalizar255(deDisco)"))
        assertTrue(s.contains("normalizar255(bmp)"))
        assertTrue(s.contains("\"iconos255\""))
    }

    @Test fun sinSiglasComoIcono255() {
        val oficial = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/IconoOficialUi.kt")
        assertFalse(oficial.contains("-> \"S&P\""))
        assertFalse(oficial.contains("-> \"MXN\""))
        assertTrue(oficial.contains("(tam * 0.03f).dp"))
        val panel = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/ComponentesPanelUi.kt")
        assertFalse(panel.contains("Text(simbolo.take(3)"))
        val volumen = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/DistribucionInternaUi.kt")
        assertFalse(volumen.contains("simbolo.take(3)"))
        assertTrue(volumen.contains(
            "recordarIconoOriginal227(simbolo)"))
        val notif = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/Notificaciones.kt")
        assertFalse(notif.contains(
            "simbolo.uppercase().take(4)"))
    }
}
