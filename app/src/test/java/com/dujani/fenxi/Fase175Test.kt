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
        val maq = leer("analisis/MaquinaTiempo149.kt")
        // Fase 177: contornos a la mitad de altura.
        assertTrue(maq.contains("alturaMinimaBase177 = 28f"))
        assertTrue(maq.contains("ARRIESGAS: GANAS"))
        assertTrue(maq.contains("ARRIESGAS: PIERDES"))
        assertTrue(maq.contains("VECES TOCÓ EL PRECIO"))
        assertTrue(maq.contains("VECES NO TOCÓ EL PRECIO"))
        assertTrue(maq.contains("ANÁLISIS: GANADORA"))
        assertTrue(maq.contains("ANÁLISIS: PERDEDORA"))
        assertTrue(maq.contains("OPERACIÓN RECOMENDADA:"))
        assertTrue(maq.contains("CERRAR OPERACIÓN:"))
        assertTrue(maq.contains(
            "CONFIRMACIÓN DE ENTRADA:"))
        assertTrue(maq.contains("\"NO ENTRAR\""))
        assertTrue(maq.contains("softWrap = true"))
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
        assertTrue(gradle.contains("1.10.0-fase196"))
        assertTrue(gradle.contains("versionCode = 196"))
    }
}
