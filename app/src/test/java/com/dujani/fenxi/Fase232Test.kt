// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.Familias157
import com.dujani.fenxi.ia.Entrelazado232
import com.dujani.fenxi.ia.EstadoFuente216
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 232: todos los algoritmos y todas las IA
 *  entrelazados sin excepción, inventario uno por
 *  uno con motivo exacto y sin doble voto. */
class Fase232Test {

    @Test fun version232() {
        assertEquals("1.14.16-fase252", VersionActual.NOMBRE)
        assertEquals(253, VersionActual.CODIGO)
    }

    @Test fun catalogoCompletoSinExcepcion() {
        val lineas = Entrelazado232
            .lineasAlgoritmos232(emptyList(), emptyMap())
        assertEquals(Familias157.catalogo().size,
            lineas.size)
        assertEquals(68, lineas.size)
        // Sin dato: ninguno consta usado ni se inventa.
        assertTrue(lineas.none { it.usado })
        assertTrue(lineas.all {
            it.motivo.isNotBlank() })
    }

    @Test fun calculadoConstaUsadoConPuntuacion() {
        val nombre = Algoritmos31.nombres.first()
        val lineas = Entrelazado232
            .lineasAlgoritmos232(
                listOf(Algoritmos31.Resultado(
                    nombre, 42.0)), emptyMap())
        val linea = lineas.first {
            it.nombre.contains(nombre.uppercase()) }
        assertTrue(linea.usado)
        assertTrue(linea.motivo.contains("+42"))
    }

    @Test fun sinDatoMotivoExacto() {
        val nombre = Algoritmos31.nombres.first()
        val lineas = Entrelazado232
            .lineasAlgoritmos232(
                listOf(Algoritmos31.Resultado(
                    nombre, null, "FALTAN VELAS")),
                emptyMap())
        val linea = lineas.first {
            it.nombre.contains(nombre.uppercase()) }
        assertTrue(!linea.usado)
        assertTrue(linea.motivo.contains("FALTAN VELAS"))
    }

    @Test fun iaSinAnalisisCadaFuenteConMotivo() {
        val lineas = Entrelazado232.lineasIa232(
            emptyList())
        assertTrue(lineas.size >= 7)
        assertTrue(lineas.any {
            it.nombre.contains("FREELLMAPI") })
        assertTrue(lineas.any {
            it.nombre.contains("ONLINE") })
        assertTrue(lineas.any {
            it.nombre.contains("NUBE") })
        assertTrue(lineas.none { it.usado })
    }

    @Test fun iaDuplicadaSinDobleVoto() {
        val f = EstadoFuente216("ONLINE · X", true,
            "RESPONDIÓ", 1L, 10)
        val lineas = Entrelazado232.lineasIa232(
            listOf(f, f))
        assertEquals(2, lineas.size)
        assertTrue(lineas[0].usado)
        assertTrue(!lineas[1].usado)
        assertTrue(lineas[1].motivo
            .contains("SIN DOBLE VOTO"))
    }

    @Test fun todosLosApartadosDeclarados() {
        val lineas = Entrelazado232
            .lineasApartados232(hayAnalisis = true)
        assertEquals(Entrelazado232.apartados232.size,
            lineas.size)
        listOf("INICIO", "NOTICIAS", "AUTO TRADING",
            "ALERTAS").forEach { apartado ->
            val linea = lineas.first {
                it.nombre.contains(apartado) }
            assertTrue(apartado, linea.usado)
        }
        // Manual y Ajustes no analizan: motivo exacto.
        val ajustes = lineas.first {
            it.nombre.contains("AJUSTES") }
        assertTrue(!ajustes.usado)
        assertTrue(ajustes.motivo
            .contains("NO SE ANALIZA"))
    }

    @Test fun sinAnalisisApartadosNoConstanUsados() {
        val lineas = Entrelazado232
            .lineasApartados232(hayAnalisis = false)
        assertTrue(lineas.none { it.usado })
        assertTrue(lineas.all {
            it.motivo.isNotBlank() })
    }
}
