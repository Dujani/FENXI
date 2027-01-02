// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.AristaGrafo
import com.dujani.fenxi.analisis.CasoEvaluado
import com.dujani.fenxi.analisis.Evaluacion253Core
import com.dujani.fenxi.analisis.ResultadoCaso
import com.dujani.fenxi.analisis.TipoArista
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 253: Aciertos/Evaluacion en
 *  funcionamiento no solo BTC, grafica precision
 *  visible y rutas Contagio verificadas. */
class Fase253Test {
    private fun fuente(ruta: String) =
        listOf(File(ruta), File("app/$ruta"))
            .first { it.exists() }.readText()

    private fun caso(
        simbolo: String, resultado: ResultadoCaso,
        creado: Long, tipo: String = "Análisis IA"
    ) = CasoEvaluado(
        origen = "IA", assetId = simbolo.lowercase(),
        simbolo = simbolo, tipo = tipo,
        sesgo = "ALCISTA", confianza = 70,
        precioInicial = 100.0,
        precioPosterior = if (resultado ==
            ResultadoCaso.SIN_RESULTADO) null else 110.0,
        variacionPct = if (resultado ==
            ResultadoCaso.SIN_RESULTADO) null else 10.0,
        resultado = resultado, creadoEn = creado,
        evaluadoEn = creado + 1000,
        horizonte = "24 h", fuente = "prueba")

    @Test fun version253() {
        assertEquals("1.14.18-fase254",
            VersionActual.NOMBRE)
        assertEquals(255, VersionActual.CODIGO)
    }

    @Test fun casosOrdenadosNoSoloBtc253() {
        val ahora = 10_000_000_000L
        val casos = Evaluacion253Core.ordenarCasos253(
            listOf(
                caso("BTC", ResultadoCaso.FALLO,
                    ahora - 3000),
                caso("ETH", ResultadoCaso.ACIERTO,
                    ahora - 1000),
                caso("NVDA", ResultadoCaso.ACIERTO,
                    ahora - 2000)))
        assertEquals(listOf("ETH", "NVDA", "BTC"),
            casos.map { it.simbolo })
        val serie = Evaluacion253Core
            .seriePrecision253(casos)
        assertEquals(3, serie.size)
        assertEquals(2, serie.last().aciertos)
        assertEquals(3, serie.last().cerrados)
    }

    @Test fun motivoYVista253() {
        val ahora = 10_000_000_000L
        val sin = caso("BTC",
            ResultadoCaso.SIN_RESULTADO, ahora - 1000)
        assertTrue(Evaluacion253Core
            .motivoSinResultado253(sin, ahora)
            .contains("EN HORIZONTE"))
        val viejo = caso("ETH",
            ResultadoCaso.SIN_RESULTADO,
            ahora - 200_000_000L)
        assertTrue(Evaluacion253Core
            .motivoSinResultado253(viejo, ahora)
            .contains("REINTENTANDO"))
        val vol = caso("SOL", ResultadoCaso.ACIERTO,
            ahora - 1000, tipo = "Volumen")
        val vista = Evaluacion253Core.casosVista253(
            listOf(vol, sin), "4H", "VOLUMEN", ahora)
        assertEquals(listOf("SOL"),
            vista.map { it.simbolo })
        assertTrue(Evaluacion253Core.mapaCalor253(
            listOf(vol)).isNotEmpty())
    }

    @Test fun rutasContagio253() {
        fun arista(d: String, h: String, i: Double) =
            AristaGrafo(d, h, TipoArista.COMENCION, i,
                "evidencia", "alta", "ahora", 0L,
                listOf("e1"))
        val rutas = Evaluacion253Core.rutasContagio253(
            listOf(
                arista("btc", "btc", 1.0),
                arista("btc", "eth", 1.0),
                arista("eth", "btc", 0.9),
                arista("nvda", "msft", 1.0),
                arista("oro", "plata", 0.8),
                arista("eurusd", "gbpusd", 0.7)))
        assertTrue(rutas.none {
            it.desde.equals(it.hasta, true) })
        assertEquals(rutas.size, rutas.map {
            setOf(it.desde, it.hasta) }.distinct().size)
        assertTrue(rutas.map { it.desde }
            .distinct().size >= 3)
        assertTrue(Evaluacion253Core
            .mercadosEnRutas253(rutas) >= 6)
    }

    @Test fun ui253SinGraficoVelas() {
        val sec = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasSecundarias.kt")
        val p029 = sec.substringAfter("fun P029")
            .substringBefore("fun P031")
        assertTrue(p029.contains(
            "casosResueltos253"))
        assertTrue(p029.contains(
            "GraficaPrecision253"))
        assertFalse(p029.contains("Grafico43(serie"))
        val prim = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        assertTrue(prim.contains("rutasContagio253"))
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/Pantallas253Ui.kt")
        assertTrue(ui.contains("MAPA DE CALOR"))
        assertTrue(ui.contains("velasTemporalidad"))
    }
}
