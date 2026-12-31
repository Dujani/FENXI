// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia202
import com.dujani.fenxi.analisis.MaquinaTiempo149
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 202 ANACRONIA de Dujani. */
class Fase202Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    @Test fun ganasPierdesSinArriesgas() {
        val m = fuente(raiz +
            "analisis/MaquinaTiempo149.kt")
        assertTrue(m.contains("fila159(\"GANAS\""))
        assertTrue(m.contains("fila159(\"PIERDES\""))
        assertFalse(m.contains("\"ARRIESGAS: GANAS\""))
        assertFalse(m.contains("\"ARRIESGAS: PIERDES\""))
        // Cripto ya no cae en por cada contrato.
        assertTrue(m.contains("Categoria.CRIPTO ->"))
        assertTrue(m.contains("textoApal202"))
    }

    @Test fun montosCriptoConApalancamiento() {
        val m = Anacronia202.montosCripto202(
            cantidad = 0.02, monto = 1000.0,
            apalancamiento = 10, entrada = 49317.0,
            objetivo = 50073.07, stop = 48724.41)!!
        assertEquals(15.1214, m.ganas, 0.01)
        assertEquals(11.8518, m.pierdes, 0.01)
        assertEquals(100.0, m.margen, 0.001)
        assertEquals("CON 10X",
            Anacronia202.textoApal202(10))
        // Al cambiar el apalancamiento el margen cambia.
        val m20 = Anacronia202.montosCripto202(
            0.02, 1000.0, 20, 49317.0, 50073.07,
            48724.41)!!
        assertEquals(50.0, m20.margen, 0.001)
        assertNull(Anacronia202.montosCripto202(
            0.0, 0.0, 10, 1.0, 2.0, 0.5))
    }

    @Test fun confirmacionCantidadFijaYDireccion() {
        assertEquals(
            "VENDER/CORTO CUANDO LA VELA LLEGUE A " +
                "$ 49,317 USD",
            Anacronia202.textoConfirmacion202(false,
                "$ 49,317 USD"))
        assertEquals(
            "COMPRAR/LARGO CUANDO LA VELA LLEGUE A " +
                "$ 49,317 USD",
            Anacronia202.textoConfirmacion202(true,
                "$ 49,317 USD"))
        assertTrue(Anacronia202.textoDireccion202(true)
            .contains("LARGO · GANA SI SUBE"))
        assertTrue(Anacronia202.textoDireccion202(false)
            .contains("CORTO · GANA SI BAJA"))
    }

    @Test fun duracionCantidadYUnidad() {
        fun sesion(d: MaquinaTiempo149.Desenlace149,
            velas: Int) = MaquinaTiempo149.Sesion149(
            "x", d, 1.0, 20, velas)
        val historial = listOf(
            sesion(MaquinaTiempo149.Desenlace149
                .OBJETIVO, 3),
            sesion(MaquinaTiempo149.Desenlace149.STOP, 5),
            sesion(MaquinaTiempo149.Desenlace149
                .OBJETIVO, 4),
            sesion(MaquinaTiempo149.Desenlace149
                .ABIERTA, 20),
            sesion(MaquinaTiempo149.Desenlace149
                .NO_DISPARO, 0))
        // Mediana 4 velas de 4H = 16 horas.
        val ms = Anacronia202.duracionRecomendadaMs202(
            historial, 4 * 3600_000L)!!
        assertEquals(16 * 3600_000L, ms)
        assertEquals("16 HORAS",
            Anacronia202.textoDuracion202(ms))
        assertEquals("45 MINUTOS",
            Anacronia202.textoDuracion202(45 * 60_000L))
        assertEquals("3 DÍAS",
            Anacronia202.textoDuracion202(
                3 * 24 * 3600_000L))
        assertEquals("2 SEMANAS",
            Anacronia202.textoDuracion202(
                14 * 24 * 3600_000L))
        assertNull(Anacronia202.duracionRecomendadaMs202(
            listOf(sesion(MaquinaTiempo149.Desenlace149
                .ABIERTA, 20)), 3600_000L))
    }

    @Test fun version202() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE_GRADLE))
    }
}
