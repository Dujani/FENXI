// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.OfertaDemanda185
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase191Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun libroRealDemandaBidOfertaAskConCantidad() {
        // Con libro real: demanda verde arriba es el mejor
        // bid real y oferta roja abajo el mejor ask real,
        // cada uno con la cantidad real de su nivel, dos
        // cantidades reales visibles al mismo tiempo.
        val libro = listOf(
            Indicadores121.NivelLibro(464.4, 2.0, true),
            Indicadores121.NivelLibro(464.5, 1.25, true),
            Indicadores121.NivelLibro(464.6, 0.75, false),
            Indicadores121.NivelLibro(464.9, 3.0, false))
        val placa = OfertaDemanda185.calcular(libro, 464.55)
        assertEquals(464.5, placa.demandaPrecio!!, 0.001)
        assertEquals(464.6, placa.ofertaPrecio!!, 0.001)
        assertTrue(placa.demandaDeLibro)
        assertTrue(placa.ofertaDeLibro)
        assertEquals("", placa.motivo)
        assertEquals(0.1, placa.diferencia!!, 0.001)
        assertEquals("Demanda 464.50",
            OfertaDemanda185.filaDemanda(placa))
        assertEquals("Oferta 464.60",
            OfertaDemanda185.filaOferta(placa))
        assertFalse(OfertaDemanda185.filaDemanda(placa)
            .contains("—"))
        assertFalse(OfertaDemanda185.filaOferta(placa)
            .contains("—"))
    }

    @Test fun sinLibroPrecioVigenteRealAmbasSinGuion() {
        // Captura de Dujani: guion en ambas y SIN LIBRO.
        // Sin libro no se inventa bid ni ask: en lugar del
        // guion en ambos va la cantidad que vale en ese
        // momento el activo, el cierre real vigente de la
        // vela activa, y el motivo exacto sigue visible.
        val placa = OfertaDemanda185.calcular(
            emptyList(), 464.55)
        assertEquals("SIN LIBRO", placa.motivo)
        assertFalse(placa.demandaDeLibro)
        assertFalse(placa.ofertaDeLibro)
        assertNull(placa.diferencia)
        assertEquals("Demanda 464.55",
            OfertaDemanda185.filaDemanda(placa))
        assertEquals("Oferta 464.55",
            OfertaDemanda185.filaOferta(placa))
        assertFalse(OfertaDemanda185.filaDemanda(placa)
            .contains("—"))
        assertFalse(OfertaDemanda185.filaOferta(placa)
            .contains("—"))
        // Si la vela sube, la demanda verde vale mas; si
        // baja, la oferta roja vale menos: ambos montos
        // se mueven con el cierre real vigente.
        val sube = OfertaDemanda185.calcular(
            emptyList(), 470.0)
        assertEquals("Demanda 470.00",
            OfertaDemanda185.filaDemanda(sube))
        assertEquals("Oferta 470.00",
            OfertaDemanda185.filaOferta(sube))
        val baja = OfertaDemanda185.calcular(
            emptyList(), 460.0)
        assertEquals("Demanda 460.00",
            OfertaDemanda185.filaDemanda(baja))
        assertEquals("Oferta 460.00",
            OfertaDemanda185.filaOferta(baja))
    }

    @Test fun ladoFaltanteUsaPrecioVigenteYMotivoExacto() {
        // Solo demanda real en el libro: la demanda es su
        // bid real con cantidad y la oferta lleva el
        // precio vigente real sin inventar ask, con
        // SIN OFERTA visible.
        val soloDemanda = OfertaDemanda185.calcular(
            listOf(Indicadores121.NivelLibro(
                464.5, 1.25, true)), 464.55)
        assertEquals("SIN OFERTA", soloDemanda.motivo)
        assertEquals("Demanda 464.50",
            OfertaDemanda185.filaDemanda(soloDemanda))
        assertEquals("Oferta 464.55",
            OfertaDemanda185.filaOferta(soloDemanda))
        // Solo oferta real en el libro: la oferta es su
        // ask real con cantidad y la demanda lleva el
        // precio vigente real sin inventar bid, con
        // SIN DEMANDA visible.
        val soloOferta = OfertaDemanda185.calcular(
            listOf(Indicadores121.NivelLibro(
                464.6, 0.75, false)), 464.55)
        assertEquals("SIN DEMANDA", soloOferta.motivo)
        assertEquals("Demanda 464.55",
            OfertaDemanda185.filaDemanda(soloOferta))
        assertEquals("Oferta 464.60",
            OfertaDemanda185.filaOferta(soloOferta))
    }

    @Test fun sinPrecioVigenteMotivoEnFilasNuncaGuion() {
        // Si ni precio vigente real existe, motivo exacto
        // y texto de motivo en las filas, nunca guion
        // pelado ni monto inventado.
        val placa = OfertaDemanda185.calcular(emptyList())
        assertFalse(placa.hayDato)
        assertEquals("SIN LIBRO", placa.motivo)
        assertEquals("Demanda SIN LIBRO",
            OfertaDemanda185.filaDemanda(placa))
        assertEquals("Oferta SIN LIBRO",
            OfertaDemanda185.filaOferta(placa))
        // Precio vigente invalido tampoco inventa monto.
        val invalido = OfertaDemanda185.calcular(
            emptyList(), 0.0)
        assertEquals("Demanda SIN LIBRO",
            OfertaDemanda185.filaDemanda(invalido))
        assertEquals("Oferta SIN LIBRO",
            OfertaDemanda185.filaOferta(invalido))
        // Lado faltante y sin precio: motivo de ese lado.
        val soloDemanda = OfertaDemanda185.calcular(
            listOf(Indicadores121.NivelLibro(
                464.5, 1.25, true)))
        assertEquals("SIN OFERTA", soloDemanda.motivo)
        assertEquals("Oferta SIN OFERTA",
            OfertaDemanda185.filaOferta(soloDemanda))
    }

    @Test fun graficaPasaCierreVelaActivaYPlacaIndustrial() {
        val graf = leer("diseno/GraficoIndicadores121.kt")
        assertTrue(graf.contains(
            "OfertaDemanda185.calcular(libro199,"))
        assertTrue(graf.contains(
            "visibles.lastOrNull()?.cierre"))
        // Fase 216: oferta roja arriba, demanda verde abajo, igual que el mapa de calor, diseno
        // industrial de placas con relieve y colores.
        val iPlaca = graf.indexOf("placa185")
        assertTrue(iPlaca >= 0)
        assertTrue(graf.indexOf("filaOferta185, x185", iPlaca) <
            graf.indexOf("filaDemanda185, x185", iPlaca))
        assertTrue(graf.contains("0xFF16C784"))
        assertTrue(graf.contains("0xFFEA3943"))
        assertTrue(graf.contains("placa185.motivo"))
        // La causa del guion y del SIN LIBRO queda
        // declarada: libro solo Kraken Depth si hay par.
        val datos = leer("datos/RedDescargas.kt")
        assertTrue(datos.contains("mapaCalor121"))
        assertTrue(datos.contains("api.kraken.com"))
    }

    @Test fun version191() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
