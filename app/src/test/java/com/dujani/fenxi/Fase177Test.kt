// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Familias157
import com.dujani.fenxi.nucleo.MotorRust115
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase177Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun indicadoresEnSuPropioContorno() {
        val ind = leer("analisis/IndicadoresVwap.kt")
        assertTrue(ind.contains(
            "PlacaAncha43 {"))
        assertTrue(ind.contains(
            "\"RSI · ÍNDICE DE FUERZA RELATIVA\""))
        assertTrue(ind.contains(
            "\"VWAP · PRECIO MEDIO PONDERADO POR VOLUMEN\""))
        // Causa COIN: velas de la temporalidad si la
        // serie guardada no alcanza.
        assertTrue(ind.contains("Red.velasTemporalidad"))
        assertTrue(ind.contains("serie177"))
    }

    @Test fun anacroniaEnMedioMitadHistorialUnaLinea() {
        val mt = leer("analisis/MaquinaTiempo.kt")
        assertTrue(mt.contains("textAlign = TextAlign.Center"))
        // Fase 250: botones tres columnas como
        // Secciones, ya no placas anchas fase 177.
        assertTrue(mt.contains("BotonSeccion52"))
        assertTrue(mt.contains(
            "Anacronia250Core.COLUMNAS250"))
        assertFalse(mt.contains(
            "alturaMinimaBase177 = 28f"))
    }

    @Test fun textosOcultosYEstadoDentroConsenso() {
        val prim = leer("diseno/PrimitivasPantallasUi.kt")
        assertFalse(prim.contains(
            "\"▸ TOCA PARA EL DETALLE DE FUENTES \""))
        val alg = leer("analisis/Algoritmos.kt")
        assertTrue(alg.contains("dentroContorno177 = true"))
        assertFalse(alg.contains(
            "TOCA PARA EL DETALLE TÉCNICO COMPLETO"))
        assertFalse(alg.contains(
            "\"TOCA PARA EL DETALLE DE FONDOS/ETF\""))
    }

    @Test fun familiasSinRepetir() {
        assertEquals(Familias157.familias.size,
            Familias157.familias.distinct().size)
        assertTrue(Familias157.familias.contains(
            "TENDENCIA Y PRECIO"))
        assertTrue(Familias157.familias.contains(
            "MOMENTO Y OSCILADORES"))
        assertTrue(Familias157.familias.contains(
            "VOLATILIDAD Y RIESGO"))
        val fam = leer("analisis/Familias.kt")
        assertTrue(fam.contains(
            "votos.distinctBy { it.familia }"))
    }

    @Test fun indicadoresEnRustConRespaldo() {
        val cierres = (1..60).map { it.toDouble() }
        assertEquals(35.5,
            MotorRust115.sma177(cierres, 50)!!, 1e-9)
        assertNull(MotorRust115.sma177(cierres.take(10), 50))
        val macd = MotorRust115.macd177(cierres)!!
        assertEquals(macd[0] - macd[1], macd[2], 1e-9)
        val maximos = cierres.map { it + 1 }
        val minimos = cierres.map { it - 1 }
        assertEquals(2.0, MotorRust115.atr177(
            maximos, minimos, cierres, 14)!!, 1e-9)
        val bb = MotorRust115.bollinger177(
            List(30) { 10.0 }, 20, 2.0)!!
        assertArrayEquals(
            doubleArrayOf(10.0, 10.0, 10.0, 50.0), bb, 1e-9)
        assertEquals(30.5, MotorRust115.vwap177(
            maximos, minimos, cierres,
            List(60) { 2.0 })!!, 1e-9)
        assertNull(MotorRust115.vwap177(
            maximos, minimos, cierres, List(60) { 0.0 }))
        val rust = File("../rust/fenxi-core/src/lib.rs")
            .readText()
        assertTrue(rust.contains("pub fn sma("))
        assertTrue(rust.contains("pub fn macd("))
        assertTrue(rust.contains("pub fn atr("))
        assertTrue(rust.contains("pub fn bollinger("))
        assertTrue(rust.contains("pub fn vwap("))
    }

    @Test fun version177() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
