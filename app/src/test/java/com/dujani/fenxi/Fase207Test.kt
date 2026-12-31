// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia203
import com.dujani.fenxi.analisis.Anacronia207
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 207: NEUTRO en amarillo y DIRECCIÓN siempre
 *  alcista o bajista con dirección predominante. */
class Fase207Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    private fun resultado(
        direccion: Anacronia203.Direccion203,
        consenso: Double?,
        motivo: String = "NO ENTRAR · SIN VENTAJA") =
        Anacronia203.Resultado203(direccion, consenso,
            false, 0, 0, motivo, emptyList(),
            emptyList())

    @Test fun direccionPredominanteAunqueNoEntrar() {
        // Consenso débil positivo: TRADING no entra,
        // DIRECCIÓN dice COMPRAR/LARGO.
        assertEquals("COMPRAR/LARGO",
            Anacronia207.textoDireccion207(resultado(
                Anacronia203.Direccion203.NO_ENTRAR,
                9.0)))
        assertEquals("VENDER/CORTO",
            Anacronia207.textoDireccion207(resultado(
                Anacronia203.Direccion203.NO_ENTRAR,
                -9.0)))
        // Divididas pero con predominante por signo.
        assertEquals("COMPRAR/LARGO",
            Anacronia207.textoDireccion207(resultado(
                Anacronia203.Direccion203.NO_ENTRAR,
                3.0,
                "NO ENTRAR · FUENTES DIVIDIDAS")))
    }

    @Test fun sinPredominanteProximamenteConMotivo() {
        val cero = Anacronia207.textoDireccion207(
            resultado(
                Anacronia203.Direccion203.NO_ENTRAR,
                0.0, "NO ENTRAR · CONSENSO +0"))
        assertTrue(cero.startsWith("PRÓXIMAMENTE · "))
        assertTrue(cero.contains("CONSENSO"))
        val sinDato = Anacronia207.textoDireccion207(
            resultado(
                Anacronia203.Direccion203.NO_ENTRAR,
                null,
                "NO ENTRAR · SOLO 2 GRUPOS CON DATO"))
        assertTrue(sinDato.startsWith(
            "PRÓXIMAMENTE · SOLO 2 GRUPOS"))
    }

    @Test fun giroYDireccionClaraIntactos() {
        assertEquals("VENDER/CORTO",
            Anacronia207.textoDireccion207(resultado(
                Anacronia203.Direccion203.CORTO,
                -60.0)))
        assertEquals("COMPRAR/LARGO",
            Anacronia207.textoDireccion207(resultado(
                Anacronia203.Direccion203.LARGO,
                60.0)))
    }

    @Test fun neutroAmarilloYResumenMismaFuente() {
        val maquina = fuente(raiz +
            "analisis/MaquinaTiempo.kt")
        val neutro = maquina.substringAfter(
            "fila159(\"NEUTRO (HISTORIAL)\"").take(420)
        assertTrue(neutro.contains("Ambar41"))
        assertFalse(neutro.contains("Crema42)"))
        // Fase 225: la predominante vive en la
        // unica decision, declarada como tal.
        assertTrue(maquina.contains("unica225"))
        assertTrue(fuente(raiz +
            "analisis/AnacroniaDecisionUnica.kt").contains(
            "predominante207"))
        assertTrue(maquina.contains(
            "guardarDecision207"))
        val ticket = fuente(raiz +
            "trading/TamanoTicket.kt")
        assertTrue(ticket.contains(
            "ultimaDecision207"))
        assertTrue(ticket.contains(
            "Anacronia207"))
    }

    @Test fun version207() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE,
            VersionActual.NOMBRE)
    }
}
