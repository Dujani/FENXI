// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.LibroCompatibleGrafica
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.OfertaDemanda185
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 199: capturas de Dujani 2026-12-27. */
class Fase199Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun libroMetaDeOtroInstrumentoRechazado() {
        // Captura: META ~700, demanda 2.315 oferta 2.347.
        val ajeno = listOf(
            Indicadores121.NivelLibro(2.315, 91.28, true),
            Indicadores121.NivelLibro(2.347, 42.0, false))
        assertFalse(LibroCompatibleGrafica.libroCompatible(ajeno, 700.0))
        val propio = listOf(
            Indicadores121.NivelLibro(699.0, 10.0, true),
            Indicadores121.NivelLibro(701.0, 9.0, false))
        assertTrue(LibroCompatibleGrafica.libroCompatible(propio, 700.0))
        // Tramo ampliado solo lo justo al nivel cercano.
        val tramo = LibroCompatibleGrafica.tramoConLibro(
            690.0, 710.0, listOf(
                Indicadores121.NivelLibro(688.0, 5.0, true),
                Indicadores121.NivelLibro(712.0, 5.0, false)),
            700.0)
        assertEquals(688.0, tramo.first, 0.001)
        assertEquals(712.0, tramo.second, 0.001)
    }

    @Test fun derivadosClaroYDemandaSinCantidad() {
        // Fase 201: derivados solo la palabra.
        assertEquals("",
            LibroCompatibleGrafica.textoDerivados(1.23))
        val placa = OfertaDemanda185.calcular(listOf(
            Indicadores121.NivelLibro(2.315, 91.28, true),
            Indicadores121.NivelLibro(2.347, 42.0, false)))
        assertEquals("Demanda $ 2.32 USD",
            OfertaDemanda185.filaDemanda(placa) {
                "$ %.2f USD".format(it) })
        assertFalse(OfertaDemanda185.filaOferta(placa)
            .contains("×"))
    }

    @Test fun etiquetasYDenominador() {
        assertEquals("32 % DE 75 ACTIVADAS",
            LibroCompatibleGrafica.pctConDenominador(32.0, 75))
        val mt = fuente("src/main/java/com/dujani/" +
            "fenxi/analisis/MaquinaTiempo.kt")
        assertFalse(mt.contains(
            "\"HISTORIAL: \" + r.disparos"))
        assertFalse(mt.contains("ANÁLISIS: GANADORA"))
        assertTrue(mt.contains("fila159(\"GANADORA TOCÓ EL OBJETIVO\""))
        assertTrue(mt.contains("complemento199"))
        assertFalse(mt.contains("SIN CALCULO TODAVIA"))
        // Confirmacion del mismo plan activo+temporalidad.
        // Fase 225: vive en la unica decision.
        assertTrue(fuente("src/main/java/com/dujani/" +
            "fenxi/analisis/AnacroniaDecisionUnica.kt").contains(
            "textoConfirmacion204("))
        assertTrue(mt.contains("unica225.confirmacion"))
        assertTrue(mt.contains(
            "def.id + \"|\" + temporalidad"))
    }

    @Test fun volYSenalDestacadaSinAnacronia() {
        val pant = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(pant.contains("VOL: "))
        val destacada = pant.substringAfter(
            "SEÑAL DESTACADA IA")
            .substringBefore("ALERTAS RECIENTES")
        assertFalse(destacada.contains(
            "PanelMaquinaTiempo149"))
        // Detalle de Activo conserva ANACRONIA.
        assertTrue(pant.contains(
            "PanelMaquinaTiempo149(state, def)"))
    }

    @Test fun versionFase199() {
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
