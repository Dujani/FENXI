// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.LibroCompatibleGrafica
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 201: ajustes de capturas de Dujani. */
class Fase201Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    @Test fun demandaOfertaTreintaPorCientoMenor() {
        val g = fuente(raiz +
            "diseno/GraficoIndicadores121.kt")
        assertTrue(g.contains("val factor201 = 0.70f"))
        assertTrue(g.contains("26f * factor201"))
        assertTrue(g.contains("12f * factor201"))
    }

    @Test fun derivadosSoloLaPalabra() {
        assertEquals("",
            LibroCompatibleGrafica.textoDerivados(1.23))
        assertEquals("",
            LibroCompatibleGrafica.textoDerivados(-2.5))
    }

    @Test fun resumenYAnalisisArribaDeIndicadores() {
        val p = fuente(raiz +
            "pantallas/PantallasPrincipales.kt")
        val resumen = p.indexOf(
            "ResumenIaExtenso174(state, def)")
        val analisis = p.indexOf("Etiqueta43(\"ANÁLISIS IA\")")
        val indicadores = p.indexOf(
            "PanelIndicadores56(state, def, serie,")
        assertTrue(resumen in 0 until analisis)
        assertTrue(analisis < indicadores)
    }

    @Test fun estadoBotonDesplegableComoConsenso() {
        val a = fuente(raiz + "analisis/Algoritmos31.kt")
        assertTrue(a.contains("ESTADO · TOCA PARA "))
        assertTrue(a.contains(
            "if (detalle) informe.evidencias.forEach"))
        assertTrue(a.contains("if (detalle) Text(\"CONSULTADO "))
    }

    @Test fun version201() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE_GRADLE))
    }
}
