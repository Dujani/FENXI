// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase190Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta").readText()

    @Test fun bloqueDetalleOcultoEnNoticias() {
        val sec = leer("noticias/SecCongreso155.kt")
        // Congreso NVDA y todas: sin bloque ACTIVO /
        // TITULAR importe / OPCIONES / OPERACION
        // declarado atraso informe / reaccion.
        assertFalse(sec.contains("\"ACTIVO: \" + fila.activo"))
        assertFalse(sec.contains("\"TITULAR: \" + fila.titular"))
        assertFalse(sec.contains("IMPORTE DECLARADO"))
        assertFalse(sec.contains("DIAS DE ATRASO"))
        assertFalse(sec.contains("\"OPCIONES: \""))
        assertFalse(sec.contains("REACCION DE ARRIBA"))
        // Equivalentes 8-K: sin apartado/titular Yahoo
        // ni reaccion en el detalle de Noticias.
        assertFalse(sec.contains("TITULAR YAHOO ("))
        assertFalse(sec.contains("SIN TITULAR YAHOO"))
        // reaccionTexto155 solo queda su definicion y el
        // resumen breve de Analisis IA, no en tarjetas
        // de Noticias (Congreso, 8-K ni XBRL).
        assertEquals(2, sec.split("reaccionTexto155").size - 1)
        // Conservado: botones oficiales y resultados
        // XBRL (ingresos, margenes, beneficio).
        assertTrue(sec.contains(
            "ABRIR INFORME OFICIAL HOUSE CLERK"))
        assertTrue(sec.contains(
            "ABRIR DOCUMENTO OFICIAL SEC"))
        assertTrue(sec.contains("\"INGRESOS \""))
        assertTrue(sec.contains("\"MARGEN BRUTO \""))
        assertTrue(sec.contains(
            "\"BENEFICIO POR ACCION \""))
    }

    @Test fun tarjetaConservaLoPedidoYVersion() {
        val tarjeta = leer("noticias/TarjetaOficial156.kt")
        assertTrue(tarjeta.contains("titular.uppercase()"))
        assertTrue(tarjeta.contains("Spark43"))
        assertTrue(tarjeta.contains("\"PUBLICÓ:\""))
        assertTrue(tarjeta.contains("\"DECLARA: \""))
        assertTrue(tarjeta.contains(
            "CORRELACIÓN NOTICIA-PRECIO: "))
        assertTrue(tarjeta.contains("\"TONO \""))
        assertTrue(tarjeta.contains("\"ENTRADA\""))
        assertTrue(tarjeta.contains("\"OBJETIVO\""))
        assertTrue(tarjeta.contains("\"STOP\""))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
