// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.MapaCalor146
import com.dujani.fenxi.graficas.MapaCalor194
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase194Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun causaLibroSoloKraken16Simbolos() {
        // Captura de Dujani: boton MAPA DE CALOR activo,
        // leyenda en rojo y ninguna zona de liquidez.
        // Causa: el libro solo venia de Kraken para 16
        // simbolos fijos; sin par, libro vacio y mapa
        // sin pintar ni motivo en la grafica.
        val datos = leer("datos/RedDescargas.kt")
        assertTrue(datos.contains("mapaCalor194"))
        assertTrue(datos.contains("parKrakenDinamico"))
        assertTrue(datos.contains("instrumentoOkx"))
        assertTrue(datos.contains("productoCoinbase"))
        // Par dinamico: PEPE no estaba en la lista fija
        // de 16 y su par Kraken PEPEUSD si existe.
        assertEquals("PEPEUSD",
            MapaCalor194.parKrakenDinamico("PEPE"))
        assertEquals("BTC-USDT",
            MapaCalor194.instrumentoOkx("BTC"))
        assertEquals("BTC-USD",
            MapaCalor194.productoCoinbase("BTC"))
        // Simbolos que no forman par de libro: sin
        // inventar par para indices o divisas.
        assertNull(MapaCalor194.parKrakenDinamico("^GSPC"))
        assertNull(MapaCalor194.instrumentoOkx("EUR=X"))
    }

    @Test fun parsersOkxYCoinbaseLibroReal() {
        val okx = MapaCalor194.parseLibroOkx(
            """{"code":"0","msg":"","data":[{"asks":
            [["101.0","2.0","0","1"]],"bids":
            [["100.0","3.0","0","1"]]}]}""")
        assertEquals(2, okx.size)
        assertTrue(okx.any { it.compra &&
            it.precio == 100.0 && it.cantidad == 3.0 })
        assertTrue(okx.any { !it.compra &&
            it.precio == 101.0 && it.cantidad == 2.0 })
        // Instrumento inexistente (COIN en OKX): vacio,
        // sin inventar libro.
        assertTrue(MapaCalor194.parseLibroOkx(
            """{"code":"51001","msg":"Instrument ID """ +
            """does not exist."}""").isEmpty())
        val coinbase = MapaCalor194.parseLibroCoinbase(
            """{"bids":[["100.0","1.5",2]],
            "asks":[["101.0","0.5",1]]}""")
        assertEquals(2, coinbase.size)
        assertTrue(coinbase.any { it.compra &&
            it.cantidad == 1.5 })
        assertTrue(MapaCalor194.parseLibroCoinbase(
            """{"message":"NotFound"}""").isEmpty())
    }

    @Test fun zonasVisiblesConLibroReal() {
        // Con libro real hay filas de liquidez en el
        // tramo visible y el alfa pico ya es visible,
        // no el 0,02..0,15 casi invisible de antes.
        val libro = listOf(
            Indicadores121.NivelLibro(99.0, 10.0, true),
            Indicadores121.NivelLibro(100.0, 5.0, true),
            Indicadores121.NivelLibro(101.0, 8.0, false),
            Indicadores121.NivelLibro(102.0, 2.0, false))
        val analisis = MapaCalor146.analizar(
            libro, 95.0, 105.0, 36, emptyList(), 100.5)
        assertTrue(analisis.filas.isNotEmpty())
        assertTrue(analisis.filas.any {
            it.tipo == MapaCalor146.Tipo.COMPRA })
        assertTrue(analisis.filas.any {
            it.tipo == MapaCalor146.Tipo.VENTA })
        assertEquals(.12f, MapaCalor194.alfaPico(0f),
            .001f)
        assertEquals(.52f, MapaCalor194.alfaPico(1f),
            .001f)
        val grafico = leer("diseno/GraficoIndicadores121.kt")
        assertTrue(grafico.contains(
            "MapaCalor194.alfaPico(intensidad)"))
        assertTrue(grafico.contains("Nucleo de la fila"))
    }

    @Test fun sinLibroMotivoExactoEnGrafica() {
        // Sin libro real de ninguna fuente, la grafica
        // declara el motivo exacto en placa industrial
        // en lugar de fondo vacio, sin manchas falsas.
        val motivo = MapaCalor194.motivoSinZonas(
            "COIN", hayLibro = false)
        assertTrue(motivo.contains(
            "MAPA DE CALOR SIN LIBRO REAL"))
        assertTrue(motivo.contains("COIN"))
        assertTrue(motivo.contains("KRAKEN"))
        assertTrue(motivo.contains("OKX"))
        assertTrue(motivo.contains("COINBASE"))
        assertTrue(MapaCalor194.motivoSinZonas(
            "BTC", hayLibro = true)
            .contains("FUERA DEL TRAMO VISIBLE"))
        assertTrue(MapaCalor194.motivoSinZonas(
            "BTC", hayLibro = false, cargando = true)
            .contains("CARGANDO LIBRO REAL"))
        val grafico = leer("diseno/GraficoIndicadores121.kt")
        assertTrue(grafico.contains("motivoMapaCalor194"))
        assertTrue(grafico.contains("sinZonas194"))
        val primitivas = leer(
            "diseno/PrimitivasPantallasUi.kt")
        assertTrue(primitivas.contains(
            "Red.mapaCalor194(def,"))
        // Fase 222: la llamada suma temporalidad222
        // para el temporizador; el motivo sigue.
        assertTrue(primitivas.contains(
            "motivoMapaCalor194,"))
    }

    @Test fun conservaIndicadoresYVersion() {
        // Bollinger, VWAP, Ichimoku, Fibonacci, Volumen
        // y mini ventanas se conservan tal cual.
        val grafico = leer("diseno/GraficoIndicadores121.kt")
        listOf("BOLLINGER", "VWAP", "ICHIMOKU",
            "FIBONACCI", "VOLUMEN").forEach {
            assertTrue(grafico.contains(it)) }
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
