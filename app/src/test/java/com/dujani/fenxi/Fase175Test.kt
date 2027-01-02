// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase175Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun anacroniaBotonesUniformes() {
        val maq = leer("analisis/MaquinaTiempo.kt")
        // Fase 250: ANACRONIA en botones de tres
        // columnas como Secciones, ya no placas
        // anchas de altura reducida fase 177.
        assertTrue(maq.contains("BotonSeccion52"))
        assertTrue(maq.contains(
            "Anacronia250Core.COLUMNAS250"))
        assertTrue(maq.contains("\"GANAS\""))
        assertTrue(maq.contains("\"PIERDES\""))
        // Fase 225: una sola fila toco de sesiones.
        assertFalse(maq.contains("TOCÓ EL PRECIO PARA ENTRAR"))
        assertTrue(maq.contains("GANADORA"))
        assertTrue(maq.contains("\"NO TOCÓ OBJETIVO\""))
        assertTrue(maq.contains("OPERACIÓN RECOMENDADA:"))
        assertTrue(maq.contains("CERRAR OPERACIÓN:"))
        assertTrue(maq.contains(
            "CONFIRMACIÓN DE ENTRADA:"))
        assertFalse(maq.contains("fila159(\"TRADING\""))
        // Fase 250: texto completo al tocar el boton.
        assertTrue(maq.contains("TOCA PARA CERRAR EL DETALLE"))
    }

    @Test fun evidenciaOcultaYAnacroniaFuera() {
        val graf = leer("diseno/PrimitivasPantallasUi.kt")
        // Fase 177: ese texto va oculto, detalle al tocar.
        assertFalse(graf.contains(
            "\"▸ TOCA PARA EL DETALLE DE FUENTES \""))
        assertTrue(graf.contains(
            "ANACRONIA ya no va dentro del"))
        // La grafica ya no encierra la maquina.
        val iGrafico = graf.indexOf("fun Grafico43")
        val iSpark = graf.indexOf("fun Spark43")
        assertFalse(graf.substring(iGrafico, iSpark)
            .contains("PanelMaquinaTiempo149("))
        val pant = leer("pantallas/PantallasPrincipales.kt")
        val iGrafica = pant.indexOf(
            "Grafico43(q?.serie?.takeIf")
        val iAnacronia = pant.indexOf(
            "PanelMaquinaTiempo149(state, def)",
            iGrafica)
        val iIndicadores = pant.indexOf(
            "PanelIndicadores56(state, def, serie,",
            iGrafica)
        assertTrue(iAnacronia > iGrafica)
        assertTrue(iIndicadores > iAnacronia)
    }

    @Test fun version175() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
