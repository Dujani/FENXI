// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.novedadesLimpias176
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase176Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun compraDeDerivadosSinFuentesDebajo() {
        val botones = leer("graficas/BotonesFlotantes130.kt")
        assertTrue(botones.contains(
            "DERIVADOS_COMPRA(\"COMPRA DE DERIVADOS\""))
        assertTrue(botones.contains(
            "DERIVADOS_VENTA(\"VENTA DE DERIVADOS\""))
        assertFalse(botones.contains("\"DERIVADOS COMPRA\""))
        assertTrue(botones.contains("\"COMPRA MINORISTA\""))
        val fuentes = leer("graficas/FuentesExternas148.kt")
        assertTrue(fuentes.contains(
            "\"Puntuación \" +"))
        assertTrue(fuentes.contains(
            "\" probable · hace 0 s\")"))
        assertFalse(fuentes.contains("$" + "fuentes puntuacion"))
    }

    @Test fun novedadesSinHtmlNiSoloLocal() {
        val bruto = "&lt;code&gt;fase175-anacronia-" +
            "botones-evidencia&lt;/code&gt; desde la fase" +
            "&lt;br&gt; 174. Solo local: sin push, sin " +
            "publicar, sin firmar y&lt;br&gt; nada " +
            "instalado.&lt;/p&gt; &lt;h2&gt;1. " +
            "ANACRONÍA&lt;/h2&gt; &lt;p&gt;Cada renglón " +
            "es un botón.&lt;/p&gt;"
        val limpio = novedadesLimpias176(bruto)
        assertFalse(limpio.contains("<code>", true))
        assertFalse(limpio.contains("<br>", true))
        assertFalse(limpio.contains("<p>", true))
        assertFalse(limpio.contains("<h2>", true))
        assertFalse(limpio.contains("Solo local", true))
        assertFalse(limpio.contains("fase175-", true))
        assertTrue(limpio.contains("1. ANACRONÍA"))
        assertTrue(limpio.contains("Cada renglón es un botón."))
        val core = leer(
            "actualizacion/ActualizacionCore.kt")
        assertTrue(core.contains(
            "notas = novedadesLimpias176(notas)"))
        val ui = leer("actualizacion/ActualizacionUi.kt")
        assertTrue(ui.contains(
            "novedadesLimpias176(rel.notas)"))
    }

    @Test fun version176() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains("1.10.0-fase196"))
        assertTrue(gradle.contains("versionCode = 197"))
    }
}
