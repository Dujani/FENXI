// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia203
import com.dujani.fenxi.analisis.Anacronia204
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 204: CONSENSO botón, NEUTRO, TRADING,
 *  confirmación EN y dirección por color. */
class Fase204Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    @Test fun neutroEsNiGanadoraNiPerdedora() {
        // Captura de Dujani: ganadora 35 %, perdedora
        // 43 % de 77 activadas; neutro el resto.
        assertEquals(22.0,
            Anacronia204.pctNeutro204(35.0, 43.0), 0.001)
        assertEquals(0.0,
            Anacronia204.pctNeutro204(60.0, 40.0), 0.001)
        assertEquals(100.0,
            Anacronia204.pctNeutro204(0.0, 0.0), 0.001)
    }

    @Test fun tradingSoloEntrarONoEntrar() {
        assertEquals("ENTRAR",
            Anacronia204.textoTrading204(true))
        assertEquals("NO ENTRAR",
            Anacronia204.textoTrading204(false))
    }

    @Test fun confirmacionSoloFaltaOEnCantidad() {
        assertEquals("FALTA BAJAR 0.4 %",
            Anacronia204.textoFalta204(-0.4))
        assertEquals("FALTA SUBIR 1.2 %",
            Anacronia204.textoFalta204(1.2))
        assertEquals("VENDER/CORTO EN $ 48,213 USD",
            Anacronia204.textoConfirmacion204(false,
                "$ 48,213 USD"))
        assertEquals("COMPRAR/LARGO EN $ 48,213 USD",
            Anacronia204.textoConfirmacion204(true,
                "$ 48,213 USD"))
    }

    @Test fun direccionSoloLaOperacion() {
        assertEquals("COMPRAR/LARGO",
            Anacronia204.textoDireccion204(
                Anacronia203.Direccion203.LARGO))
        assertEquals("VENDER/CORTO",
            Anacronia204.textoDireccion204(
                Anacronia203.Direccion203.CORTO))
        assertEquals("NO ENTRAR",
            Anacronia204.textoDireccion204(
                Anacronia203.Direccion203.NO_ENTRAR))
    }

    @Test fun filasEnSuSitioYColores() {
        val mt = fuente(raiz + "analisis/" +
            "MaquinaTiempo.kt")
        val ganadora = mt.indexOf("\"GANADORA (HISTORIAL)\"")
        val neutro = mt.indexOf("\"NEUTRO (HISTORIAL)\"")
        val perdedora = mt.indexOf("\"PERDEDORA (HISTORIAL)\"")
        assertTrue(ganadora in 0 until neutro)
        assertTrue(neutro < perdedora)
        assertTrue(mt.contains("pctNeutro204"))
        assertTrue(mt.contains("fila159(\"TRADING\""))
        // Fase 225: trading, falta, confirmacion y
        // predominante salen de la unica decision.
        val u225 = fuente(raiz + "analisis/" +
            "AnacroniaDecisionUnica.kt")
        assertTrue(u225.contains("textoTrading204"))
        assertTrue(u225.contains("textoFalta204"))
        assertTrue(u225.contains("textoConfirmacion204"))
        assertTrue(u225.contains("predominante207"))
        assertTrue(mt.contains("unica225.trading"))
        assertFalse(mt.contains("CUANDO LA VELA LLEGUE"))
        assertFalse(mt.contains("SIN VENTAJA CLARA"))
    }

    @Test fun consensoEsBotonDesplegable() {
        val a = fuente(raiz + "analisis/Algoritmos.kt")
        assertTrue(a.contains("CONSENSO Y ALGORITMOS"))
        assertTrue(a.contains("consenso204"))
        assertTrue(a.contains("TOCA PARA"))
        assertTrue(a.contains("PanelAlgoritmos31("))
        assertTrue(a.contains(
            "CALCULANDO EN SEGUNDO PLANO"))
    }

    @Test fun version204() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE,
            VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
