// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.nucleo.MotorRust115
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase182Test {
    private val cierres = (1..30).map { it.toDouble() }
    private val maximos = cierres.map { it + 1 }
    private val minimos = cierres.map { it - 1 }
    private val volumenes = List(30) { 10.0 }

    @Test fun indicadoresRestantesEnRust() {
        val e = MotorRust115.estocastico182(
            maximos, minimos, cierres)
        assertNotNull(e)
        assertTrue(e!![0] > 90 && e[1] > 90)
        assertEquals(290.0, MotorRust115.obv182(
            cierres, volumenes)!!, 1e-9)
        assertEquals(100.0, MotorRust115.mfi182(
            maximos, minimos, cierres, volumenes)!!, 1e-9)
        assertTrue(MotorRust115.cci182(
            maximos, minimos, cierres)!! > 100)
        assertTrue(MotorRust115.williams182(
            maximos, minimos, cierres)!! > -10)
        assertNull(MotorRust115.estocastico182(
            maximos.take(5), minimos.take(5),
            cierres.take(5)))
    }

    @Test fun consensoAnacroniaAprendizaje() {
        assertEquals(17.5, MotorRust115
            .promedioPonderado182(
                listOf(10.0, 20.0),
                listOf(1.0, 3.0))!!, 1e-9)
        val er = MotorRust115.esperanzaR182(0.5, 2.0, 1.0)
        assertArrayEquals(doubleArrayOf(0.5, 2.0), er!!, 1e-9)
        assertEquals(1.0, MotorRust115.knnVoto182(
            listOf(0.1, 0.2, 5.0),
            listOf(1.0, 1.0, -1.0), 2)!!, 1e-9)
        assertEquals(0.1, MotorRust115.calibracionEce182(
            listOf(0.9, 0.1), listOf(1.0, 0.0))!!, 1e-9)
    }

    @Test fun impactoBallenasOrdenVelasCache() {
        assertEquals(9.0, MotorRust115.impactoVivo182(
            9.0, 1.0, 0.0, 1.0), 1e-9)
        assertTrue(MotorRust115.impactoVivo182(
            9.0, 13.0, 0.0, 1.0) < 9.0)
        assertEquals(1.0, MotorRust115
            .ballenaPuntuacion182(1_000_000.0, 100_000.0)!!,
            1e-9)
        assertEquals(listOf(1, 3, 0, 2),
            MotorRust115.ordenarIndices182(
                listOf(1.0, 9.0, Double.NaN, 9.0)))
        val v = MotorRust115.comprimirVelas182(
            listOf(1.0, 2.0, 3.0, 4.0),
            listOf(2.0, 3.0, 4.0, 5.0),
            listOf(0.5, 1.5, 2.5, 3.5),
            listOf(1.5, 2.5, 3.5, 4.5),
            listOf(10.0, 20.0, 30.0, 40.0), 2)
        assertArrayEquals(doubleArrayOf(
            1.0, 3.0, 0.5, 2.5, 30.0,
            3.0, 5.0, 2.5, 4.5, 70.0), v, 1e-9)
        assertEquals(MotorRust115.claveCacheHash182("BTC-4H"),
            MotorRust115.claveCacheHash182("BTC-4H"), 0.0)
        assertNotEquals(MotorRust115.claveCacheHash182("BTC-4H"),
            MotorRust115.claveCacheHash182("ETH-4H"))
    }

    @Test fun cableadoYVersion() {
        val impacto = File(
            "src/main/java/com/dujani/fenxi/noticias/" +
                "TarjetaOficial156.kt").readText()
        assertTrue(impacto.contains("impactoVivo182"))
        val familias = File(
            "src/main/java/com/dujani/fenxi/analisis/" +
                "Familias157.kt").readText()
        assertTrue(familias.contains("promedioPonderado182"))
        val rust = File("../rust/fenxi-core/src/lib.rs")
            .readText()
        for (fn in listOf("estocastico", "obv", "mfi",
                "cci", "williams_r", "promedio_ponderado",
                "esperanza_r", "knn_voto",
                "calibracion_ece", "impacto_vivo",
                "ballena_puntuacion", "ordenar_indices_desc",
                "comprimir_velas", "clave_cache_hash"))
            assertTrue(fn, rust.contains("pub fn $fn"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
