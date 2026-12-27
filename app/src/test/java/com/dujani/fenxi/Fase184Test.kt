// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.FilaDatos184
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase184Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun filaIzquierdaADerechaSinBotones() {
        // Formato exacto pedido: MAX 24 H: monto,
        // MIN 24 H: monto, VOL: %, VARIACIÓN: %.
        assertEquals(
            "MAX 24 H: \$ 61.81 USD · MIN 24 H: " +
                "\$ 59.51 USD · VOL: 31 % · " +
                "VARIACIÓN: -0.43 %",
            FilaDatos184.texto184("\$ 61.81 USD",
                "\$ 59.51 USD", "31 %", "-0.43 %"))
        // Mismo ratio real fase 180: x0.31 = 31 %.
        assertEquals("31 %",
            FilaDatos184.volumenPorcentaje184(0.31))
        assertNull(FilaDatos184.volumenPorcentaje184(null))
    }

    @Test fun bajoPuntosNaranjasYSinBotonesGrandes() {
        val pant = leer("pantallas/PantallasPrincipales.kt")
        assertFalse(pant.contains("PanelBotones180"))
        assertTrue(pant.contains(
            "filaBajoPuntos184 = { FilaDatos184Ui(state, def) }"))
        assertTrue(pant.contains("MAX 24 H: "))
        assertTrue(pant.contains("MIN 24 H: "))
        assertTrue(pant.contains("VOL: "))
        assertTrue(pant.contains("VARIACIÓN: "))
        // Mismo dato real y motivo exacto fase 180.
        assertTrue(pant.contains("Botones180.calcular180"))
        // Fase 197: misma descarga 15M con el
        // precio real como referencia de escala.
        assertTrue(pant.contains(
            "Red.velasTemporalidad(def, \"15M\", 240,"))
        assertTrue(pant.contains(
            "precioReferencia = q?.precio"))
        assertTrue(pant.contains("FUENTE NO RESPONDIÓ"))
        assertTrue(pant.contains("CARGANDO…"))
        // Una sola linea, letra se achica sin cortar.
        assertTrue(pant.contains("maxLines = 1"))
        assertTrue(pant.contains("minFontSize = 6.sp"))
        val prim = leer("diseno/PrimitivasPantallasUi.kt")
        val iGrafico = prim.indexOf("GraficoIndicadores121(")
        val iFila = prim.indexOf("filaBajoPuntos184?.let")
        assertTrue(iGrafico >= 0 && iFila > iGrafico)
    }

    @Test fun version184() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
