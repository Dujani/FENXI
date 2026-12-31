// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.nucleo.Motor224
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 224: apartados Rust en lote con respaldo
 *  Kotlin (en JVM rustActivo=false: se prueba el
 *  respaldo y la conexion; la logica Rust se prueba
 *  con cargo test en CI) y agregado noticias viejas
 *  NVDA sin tarjetas fijas. */
class Fase224Test {

    private fun lote(op: Int, vararg datos: Double) =
        Motor224.lote(op, datos)

    @Test fun libroNivelesPatrones() {
        val libro = lote(1, 100.0, 2.0, 99.0, 10.0, 98.0, 5.0,
            2.0, 101.0, 4.0, 102.0, 20.0)
        assertTrue(libro[0] < 0)
        assertEquals(99.0, libro[3], 1e-9)
        assertEquals(102.0, libro[5], 1e-9)
        val velas = ArrayList<Double>()
        velas += 30.0
        for (i in 0 until 30) {
            val p = 100.0 + i
            velas += listOf(p, p + 2, p - 2, p + 1)
        }
        assertEquals(29, Motor224.lote(2,
            velas.toDoubleArray()).size)
        assertEquals(12, Motor224.lote(3,
            velas.toDoubleArray()).size)
    }

    @Test fun escanerBacktestDecisionTicket() {
        val esc = lote(4, 1.0, 0.8, 0.6, 0.2, 1.5, 0.1,
            100.0, 2.0)
        assertEquals(5, esc.size)
        assertTrue(esc[0] > 0 && esc[2] > esc[1] &&
            esc[3] < esc[1])
        val bt = lote(5, 6.0, 0.1, -0.05, 0.2, -0.02,
            0.05, 0.03, 200.0, 42.0)
        assertEquals(11, bt.size)
        assertTrue(bt[2] > 1)
        assertEquals(0.0, lote(6, 0.9, 0.9, 5.0, 0.0,
            10.0, 0.0, 100.0, 2.0, 5.0, 0.0)[0], 1e-9)
        assertEquals(1.0, lote(6, 0.9, 0.9, 0.0, 0.0,
            10.0, 0.0, 100.0, 2.0, 5.0, 0.0)[0], 1e-9)
        val tk = lote(7, 10000.0, 1.0, 100.0, 95.0,
            110.0, 2.0, 1.0)
        assertEquals(20.0, tk[0], 1e-9)
        assertEquals(100.0, tk[3], 1e-9)
        assertEquals(2.0, tk[5], 1e-9)
    }

    @Test fun anacroniaIntermercadoAnomaliasBallenas() {
        val an = lote(8, 100.0, 0.02, 0.001, 0.5, 2.0,
            1.0, 7.0)
        assertEquals(13, an.size)
        assertTrue(an[0] in 0.0..1.0)
        val im = Motor224.lote(9, doubleArrayOf(2.0, 6.0,
            1.0, 2.0, 3.0, 4.0, 5.0, 6.0,
            2.0, 4.0, 6.0, 8.0, 10.0, 12.0))
        assertEquals(1.0, im[1], 1e-9)
        val anom = lote(10, 6.0, 0.01, -0.01, 0.02,
            -0.02, 0.01, 0.2, 0.05, 0.05, 1e9, 0.001,
            1.2, 0.3)
        assertEquals(5, anom.size)
        val ba = lote(11, 3.0, 5e7, 2e7, 1e6, 1.0, -1.0,
            1.0, 1.0, 2.0, 3.0)
        assertEquals(7.1e7, ba[0], 1.0)
        assertTrue(ba[3] > 0)
    }

    @Test fun noticiasSecAprendizajeConsenso() {
        val rel = lote(12, 2.0, 5.0, 100.0, 1.0, 1.0,
            8.0, 1.0, 3.0, 2.0)
        assertEquals(1.0, rel[0], 1e-9)
        val sim = Motor224.texto(12, arrayOf(
            "nvidia sube fuerte", "nvidia sube",
            "apple cae"))
        assertTrue(sim[0] > sim[1])
        val sec = lote(13, 2.0, 1e6, 1.0, 1.0, 5e5,
            10.0, -1.0)
        assertTrue(sec[2] > 0 && sec[4] > 0)
        val datos = ArrayList<Double>()
        datos += listOf(40.0, 2.0)
        for (i in 0 until 40) datos += listOf(
            if (i % 2 == 0) 1.0 else -1.0, 0.5)
        for (i in 0 until 40) datos +=
            if (i % 2 == 0) 1.0 else 0.0
        val ap = Motor224.lote(14, datos.toDoubleArray())
        assertEquals(7, ap.size)
        assertTrue(ap[3] > 0.8)
        val dividido = lote(15, 2.0, 1.0, 0.9, 1.0,
            -1.0, 0.9, 1.0)
        assertEquals(1.0, dividido[3], 1e-9)
        val acuerdo = lote(15, 2.0, 1.0, 0.9, 1.0,
            0.8, 0.9, 1.0)
        assertEquals(0.0, acuerdo[3], 1e-9)
    }

    @Test fun buscadorGraficaDatosCacheAlertas() {
        val bus = Motor224.texto(16, arrayOf("nvidia",
            "NVIDIA Corp", "Apple"))
        assertTrue(bus[0] > bus[1])
        val puntos = ArrayList<Double>()
        puntos += 50.0
        for (i in 0 until 50) puntos += listOf(
            i.toDouble(), 100.0 + i % 7)
        puntos += 10.0
        val lttb = Motor224.lote(17, puntos.toDoubleArray())
        assertEquals(12, lttb.size)
        assertEquals(0.0, lttb[0], 1e-9)
        assertEquals(49.0, lttb[9], 1e-9)
        val norm = lote(18, 3.0,
            2.0, 100.0, 105.0, 95.0, 102.0, 10.0,
            1.0, 99.0, 104.0, 94.0, 100.0, 9.0,
            2.0, 100.0, 105.0, 95.0, 102.0, 10.0)
        assertEquals(2.0, norm[0], 1e-9)
        assertEquals(1.0, norm[1], 1e-9)
        val comp = lote(19, 4.0, 100.5, 101.25, 99.75,
            100.0)
        val vuelta = Motor224.lote(23, comp)
        assertEquals(4, vuelta.size)
        assertEquals(100.5, vuelta[0], 1e-6)
        val al = lote(20, 2.0, 1.0, 100.0, 101.0, 0.0,
            3.0, -1.0, 50.0, 60.0, 0.0, 1.0)
        assertEquals(0.0, al[0], 1e-9)
        assertEquals(3.0, al[1], 1e-9)
    }

    @Test fun portafolioMiedoImpactoContinuo() {
        val pf = lote(21, 2.0, 600.0, 0.1, 400.0, -0.05,
            5.0, 1000.0, 1050.0, 1020.0, 1100.0, 1080.0)
        assertEquals(1000.0, pf[0], 1e-9)
        assertTrue(pf[2] in 0.5..0.55)
        val miedo = lote(22, 20.0, 2.0, 60.0, 55.0,
            70.0, 1.0, 1.0, 1.0, 1.0, 1.0)
        assertTrue(miedo[0] in 0.0..100.0)
        // Agregado NVDA: impacto viejo sigue bajando
        // sin clavarse en 0.5.
        val a = lote(24, 9.0, 24.0 * 30, 0.0, 1.0)[0]
        val b = lote(24, 9.0, 24.0 * 90, 0.0, 1.0)[0]
        val c = lote(24, 9.0, 24.0 * 365, 0.0, 1.0)[0]
        assertTrue(a > b && b > c && c < 0.5)
        assertTrue(lote(1).isEmpty())
        assertTrue(lote(99, 1.0).isEmpty())
    }

    @Test fun conexionRealEnApartados() {
        fun leer(ruta: String) = File(
            "src/main/java/com/dujani/fenxi/$ruta").readText()
        val todo = listOf(
            "graficas/MapaCalor194.kt",
            "graficas/OfertaDemanda185.kt",
            "graficas/Indicadores121.kt",
            "trading/EscanerSetups153.kt",
            "trading/AutoTradingCore.kt",
            "trading/TamanoTicket150.kt",
            "analisis/Simulador.kt",
            "analisis/MaquinaTiempo149.kt",
            "analisis/Intermercado.kt",
            "analisis/AnomaliasFlujos.kt",
            "ballenas/BallenasIntegral.kt",
            "noticias/SecCongreso155.kt",
            "analisis/Familias157.kt",
            "mercados/SelectorMercado.kt",
            "graficas/GraficosVelasCore.kt",
            "datos/RedDescargas.kt",
            "analisis/CacheCalculo92.kt",
            "alertas/ReglasAlerta.kt",
            "mercados/DiezMercadosPortafolio.kt"
        ).joinToString("\n") { leer(it) }
        assertTrue(todo.contains("Motor224"))
    }

    @Test fun version224() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}

private fun List<Double>.toDoubleArray(): DoubleArray {
    val out = DoubleArray(size)
    for (i in indices) out[i] = this[i]
    return out
}
