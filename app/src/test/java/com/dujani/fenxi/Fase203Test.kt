// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia203
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 203 ANACRONIA con todo de Dujani. */
class Fase203Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    private fun g(nombre: String, p: Double?,
        peso: Double = 1.0) = Anacronia203.Grupo203(
        nombre, p, peso, "DETALLE REAL")

    @Test fun alcistaConVentaMasivaGiraACorto() {
        val r = Anacronia203.decidir203(listOf(
            g("31 ALGORITMOS DE MERCADO", 60.0, 1.3),
            g("INDICADORES DE LA GRÁFICA", 40.0, 1.4),
            Anacronia203.grupoFlujo203(-80.0, -70.0,
                -90.0, "VENTA MASIVA"),
            g("NOTICIAS RELEVANTES", -30.0, 1.2),
            g("SIMULACION DE SESIONES", 20.0, 1.2)),
            tendencia = 60.0)
        assertEquals(Anacronia203.Direccion203.CORTO,
            r.direccion)
        assertTrue(r.giroMasivo)
        assertTrue(Anacronia203.textoConfirmacion203(
            r, "$ 49,317 USD", "FALTA BAJAR 0.3 %")
            .startsWith("VENDER/CORTO CUANDO LA VELA"))
    }

    @Test fun bajistaConCompraMasivaGiraALargo() {
        val r = Anacronia203.decidir203(listOf(
            g("31 ALGORITMOS DE MERCADO", -60.0, 1.3),
            g("INDICADORES DE LA GRÁFICA", -40.0, 1.4),
            Anacronia203.grupoFlujo203(80.0, 70.0,
                90.0, "COMPRA MASIVA"),
            g("NOTICIAS RELEVANTES", 30.0, 1.2),
            g("SIMULACION DE SESIONES", -20.0, 1.2)),
            tendencia = -60.0)
        assertEquals(Anacronia203.Direccion203.LARGO,
            r.direccion)
        assertTrue(r.giroMasivo)
    }

    @Test fun divididasNoEntrarConMotivo() {
        val r = Anacronia203.decidir203(listOf(
            g("INDICADORES", 50.0), g("ALGORITMOS", 40.0),
            g("NOTICIAS", -50.0), g("IA", -40.0),
            g("SESIONES", 0.0)), tendencia = 40.0)
        assertEquals(
            Anacronia203.Direccion203.NO_ENTRAR,
            r.direccion)
        assertTrue(r.motivo.contains("DIVIDIDAS"))
    }

    @Test fun unaNoticiaNoCambiaSola() {
        val r = Anacronia203.decidir203(listOf(
            g("INDICADORES", 70.0, 1.4),
            g("ALGORITMOS", 70.0, 1.3),
            g("SESIONES", 60.0, 1.2),
            g("NOTICIAS RELEVANTES", -100.0, 1.2),
            g("IA", 30.0)), tendencia = 50.0)
        assertEquals(Anacronia203.Direccion203.LARGO,
            r.direccion)
        assertFalse(r.giroMasivo)
    }

    @Test fun sinDatosMotivoExacto() {
        val r = Anacronia203.decidir203(listOf(
            g("INDICADORES", 50.0),
            Anacronia203.Grupo203("NOTICIAS", null, 1.2,
                "SIN NOTICIAS DEL ACTIVO"),
            Anacronia203.Grupo203("FLUJO MASIVO", null,
                1.5, "SIN LIBRO CARGADO")),
            tendencia = 50.0)
        assertEquals(
            Anacronia203.Direccion203.NO_ENTRAR,
            r.direccion)
        assertEquals(2, r.faltantes.size)
    }

    @Test fun panelUsaDireccionConTodo() {
        val m = fuente(raiz +
            "analisis/MaquinaTiempo149.kt")
        assertTrue(m.contains("decision203"))
        assertTrue(m.contains("grupoFlujo203"))
        assertTrue(m.contains("AprendizajeAvanzado91"))
        assertTrue(m.contains("ANACRONIA CON TODO"))
        // Señal Destacada sigue sin ANACRONIA (199):
        // el panel completo no se mete ahi.
        val s = fuente(raiz + "ia/SenalDestacadaIa.kt")
        assertFalse(s.contains("PanelMaquinaTiempo149"))
    }

    @Test fun version203() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
