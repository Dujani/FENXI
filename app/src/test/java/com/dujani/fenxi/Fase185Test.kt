// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.OfertaDemanda185
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase185Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun demandaArribaOfertaAbajoConCantidades() {
        // Libro real: demanda = mejor compra (bid mas
        // alto), oferta = mejor venta (ask mas bajo),
        // con la cantidad de cuanto vale en ese momento.
        val libro = listOf(
            Indicadores121.NivelLibro(464.4, 2.0, true),
            Indicadores121.NivelLibro(464.5, 1.25, true),
            Indicadores121.NivelLibro(464.6, 0.75, false),
            Indicadores121.NivelLibro(464.9, 3.0, false))
        val placa = OfertaDemanda185.calcular(libro)
        assertEquals(464.5, placa.demandaPrecio!!, 0.001)
        assertEquals(1.25, placa.demandaCantidad!!, 0.001)
        assertEquals(464.6, placa.ofertaPrecio!!, 0.001)
        assertEquals(0.75, placa.ofertaCantidad!!, 0.001)
        assertEquals(0.1, placa.diferencia!!, 0.001)
        assertEquals("", placa.motivo)
        // Fase 191: con la cantidad real del nivel.
        assertEquals("Demanda 464.50",
            OfertaDemanda185.filaDemanda(placa))
        assertEquals("Oferta 464.60",
            OfertaDemanda185.filaOferta(placa))
    }

    @Test fun sinLibroMotivoExactoSinInventar() {
        // Fase 191: sin libro y sin precio vigente real,
        // motivo exacto en las filas, nunca guion pelado
        // ni monto inventado; con cierre real vigente va
        // la cantidad que vale en ese momento el activo.
        val placa = OfertaDemanda185.calcular(emptyList())
        assertFalse(placa.hayDato)
        assertEquals("SIN LIBRO", placa.motivo)
        assertEquals("Demanda SIN LIBRO",
            OfertaDemanda185.filaDemanda(placa))
        assertEquals("Oferta SIN LIBRO",
            OfertaDemanda185.filaOferta(placa))
        val conPrecio = OfertaDemanda185.calcular(
            emptyList(), 464.55)
        assertEquals("Demanda 464.55",
            OfertaDemanda185.filaDemanda(conPrecio))
        assertEquals("Oferta 464.55",
            OfertaDemanda185.filaOferta(conPrecio))
    }

    @Test fun placaIndustrialVelaActivaDerecha() {
        val graf = leer("diseno/GraficoIndicadores121.kt")
        assertTrue(graf.contains("OfertaDemanda185.calcular(libro199,"))
        // Fase 216: oferta roja arriba, demanda verde abajo, igual que el mapa de calor.
        val iVerde = graf.indexOf("0xFF16C784")
        val iPlaca = graf.indexOf("placa185")
        assertTrue(iPlaca >= 0)
        assertTrue(graf.indexOf("filaOferta185, x185", iPlaca) <
            graf.indexOf("filaDemanda185, x185", iPlaca))
        assertTrue(graf.contains("xDe(visibles.lastIndex)"))
        assertTrue(graf.contains("visibles.last().cierre"))
        assertTrue(iVerde >= 0)
    }

    @Test fun version185() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
