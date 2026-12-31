// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.nucleo.codigoActivo
import com.dujani.fenxi.nucleo.formatoPrecio
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase193Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta").readText()

    @Test fun confirmacionSinUsdDuplicado() {
        val t = leer("analisis/MaquinaTiempo.kt")
        assertTrue(t.contains("CONFIRMACIÓN DE ENTRADA:"))
        assertTrue(leer("analisis/AnacroniaDecisionUnica.kt")
            .contains("textoConfirmacion204"))
        assertTrue(t.contains("formatoPrecio(plan.entrada"))
        assertFalse(t.contains("plan.entrada)) + \" USD\""))
        // formatoPrecio ya trae simbolo, monto y moneda
        // elegida una sola vez, por ejemplo $ 14.54 USD.
        val texto = formatoPrecio(14.54, 2)
        assertEquals(1, texto.split("USD").size - 1)
        assertFalse(texto.contains("USD USD"))
    }

    @Test fun equivalentesSinMonedaDuplicada() {
        assertFalse(leer("trading/TamanoTicket.kt")
            .contains("formatoPrecio(abs(v), 2) + \" USD\""))
        assertEquals("", codigoActivo("USD"))
        assertEquals("pts", codigoActivo("pts"))
        for (ruta in listOf(
            "alertas/AvisosExternos.kt",
            "alertas/ReglasAlerta.kt",
            "diseno/ComponentesPanelUi.kt")) {
            assertTrue(ruta, leer(ruta).contains("codigoActivo"))
        }
        val portafolio = leer(
            "mercados/DiezMercadosPortafolio.kt")
        assertFalse(portafolio.contains(
            "(if (def.unidad == \"USD\") \"$\" else \"\")"))
        assertFalse(portafolio.contains("\"+$\""))
        assertFalse(portafolio.contains("\"-$\""))
        assertFalse(portafolio.contains("A $\" +"))
    }

    @Test fun version193() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
