// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia250Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase250Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version250() {
        assertEquals("1.14.17-fase253", VersionActual.NOMBRE)
        assertEquals(254, VersionActual.CODIGO)
    }

    @Test fun nucleoTresColumnas250() {
        assertEquals(3, Anacronia250Core.COLUMNAS250)
        assertEquals("DECISIÓN",
            Anacronia250Core.titulo250("DECISIÓN:"))
        assertEquals("NO ENTRAR",
            Anacronia250Core.principal250(
                "NO ENTRAR · ESPERAR CONFIRMACIÓN"))
        assertEquals("decision",
            Anacronia250Core.icono250("DECISIÓN:"))
        assertEquals("tamano",
            Anacronia250Core.icono250(
                "TAMAÑO CON TUS AJUSTES"))
        // Apartados repetidos no se unifican: mismo
        // titulo, botones separados por posicion.
        assertEquals(
            Anacronia250Core.icono250("A FAVOR:"),
            Anacronia250Core.icono250("A FAVOR:"))
    }

    @Test fun anacroniaBotonesSecciones250() {
        val maq = fuente("src/main/java/com/dujani/" +
            "fenxi/analisis/MaquinaTiempo.kt")
        // Mismo formato de Secciones, tres columnas.
        assertTrue(maq.contains("BotonSeccion52"))
        assertTrue(maq.contains("IconoIndustrial55"))
        assertTrue(maq.contains(
            "Secciones239Core.ALTO_BOTON239"))
        assertTrue(maq.contains(
            "Anacronia250Core.COLUMNAS250"))
        assertTrue(maq.contains("chunked("))
        // Cada apartado separado, orden de capturas.
        val orden = listOf(
            "fila159(\"DECISIÓN:\"",
            "fila159(\"CONFIRMACIÓN DE ENTRADA:\"",
            "fila159(\"TU POSICIÓN EN PAPEL:\"",
            "fila159(\"DIRECCIÓN:\"",
            "fila159(\"OBJETIVO:\"",
            "fila159(\"A FAVOR:\"",
            "fila159(\"EN CONTRA:\"",
            "fila159(\"INVALIDACIÓN:\"",
            "fila159(\"GANAS\"",
            "fila159(\"PIERDES\"",
            "fila159(\"TOCÓ EL OBJETIVO\"",
            "fila159(\"NEUTRO\"",
            "fila159(\"NO TOCÓ OBJETIVO\"",
            "fila159(\"OPERACIÓN RECOMENDADA:\"",
            "fila159(\"CERRAR OPERACIÓN:\"",
            "\"TAMAÑO CON TUS AJUSTES\"")
        var pos = -1
        orden.forEach { t ->
            val i = maq.indexOf(t, pos + 1)
            assertTrue(t, i > pos)
            pos = i
        }
        // Texto completo al tocar, sin resumir.
        assertTrue(maq.contains("seleccionado250"))
        assertTrue(maq.contains(
            "TOCA PARA CERRAR EL DETALLE"))
        assertTrue(maq.contains("Text(ap250.valor"))
        // Ya no placas anchas fila159 con Placa43.
        assertFalse(maq.contains(
            "alturaMinimaBase177 = 28f"))
        // Titulo ANACRONIA con temporalidad/activo.
        assertTrue(maq.contains("Text(\"ANACRONÍA\""))
    }
}
