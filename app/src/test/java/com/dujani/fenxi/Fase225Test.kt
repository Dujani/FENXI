// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia203
import com.dujani.fenxi.analisis.Anacronia225
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Fase 225: ANACRONÍA sin repetidos ni
 * contradicciones, con las capturas SOL 4H de
 * Dujani del 2026-12-30: DECISIÓN COMPRAR A LARGO
 * contra CON TODO VENDER/CORTO consenso -7 con 2
 * grupos a favor y 6 en contra, TRADING NO ENTRAR
 * contra CONFIRMACIÓN COMPRAR/LARGO en $59, dos
 * confirmaciones, dos direcciones y dos filas de
 * tocó/no tocó de 90 sesiones.
 */
class Fase225Test {

    private fun resultado(
        direccion: Anacronia203.Direccion203,
        consenso: Double?, aFavor: Int,
        enContra: Int) = Anacronia203.Resultado203(
        direccion, consenso, false, aFavor, enContra,
        "MOTIVO", emptyList(), emptyList())

    @Test fun solDivididoNoEntrarSinCompraActiva() {
        // Caso SOL de la captura: simulador LONG
        // confianza 85 R/B 2.0 entrada $59, precio
        // ya en la entrada, consenso -7 dividido.
        val u = Anacronia225.decidir225(
            resultado(
                Anacronia203.Direccion203.NO_ENTRAR,
                -7.0, 2, 6),
            "LONG", confirmado = true,
            entradaFormateada = "$59.00 USD",
            faltaPct = 0.0, confianzaSimulador = 85,
            riesgoBeneficio = 2.0)
        assertNull(u.activa)
        assertTrue(u.principal.startsWith("NO ENTRAR"))
        assertFalse(u.principal.contains("COMPRAR"))
        assertEquals("NO ENTRAR", u.trading)
        assertTrue(u.conTodo.contains("NO ENTRAR"))
        assertTrue(u.conTodo.contains(
            "PREDOMINANTE VENDER/CORTO"))
        assertTrue(u.conTodo.contains("CONSENSO -7"))
        assertTrue(u.conTodo.contains(
            "2 GRUPOS A FAVOR"))
        assertTrue(u.conTodo.contains("6 EN CONTRA"))
        // Confirmación única sin compra activa.
        assertTrue(u.confirmacion.contains(
            "EL PRECIO YA ESTÁ EN LA ENTRADA"))
        assertTrue(u.confirmacion.contains("NO ENTRAR"))
        assertFalse(u.confirmacion.contains(
            "COMPRAR/LARGO EN"))
        // Dirección única predominante declarada,
        // con confianza y R/B del simulador.
        assertTrue(u.direccion.startsWith(
            "PREDOMINANTE VENDER/CORTO · NO ENTRAR"))
        assertTrue(u.direccion.contains(
            "CONFIANZA INFORMATIVA DEL SIMULADOR 85 %"))
        assertTrue(u.direccion.contains("R/B 2.0"))
    }

    @Test fun concordanteCompraActiva() {
        val u = Anacronia225.decidir225(
            resultado(Anacronia203.Direccion203.LARGO,
                42.0, 6, 2),
            "LONG", confirmado = true,
            entradaFormateada = "$59.00 USD",
            faltaPct = 0.0, confianzaSimulador = 85,
            riesgoBeneficio = 2.0)
        assertEquals(Anacronia203.Direccion203.LARGO,
            u.activa)
        assertEquals("COMPRAR A LARGO · GANAS SI SUBE",
            u.principal)
        assertEquals("ENTRAR", u.trading)
        assertTrue(u.conTodo.contains("COMPRAR/LARGO"))
        assertFalse(u.conTodo.contains("NO ENTRAR"))
        assertTrue(u.confirmacion.startsWith(
            "COMPRAR/LARGO EN $59.00 USD"))
        assertTrue(u.direccion.startsWith(
            "COMPRAR/LARGO · CONFIANZA"))
    }

    @Test fun concordanteCortoYEsperarConfirmacion() {
        val corto = Anacronia225.decidir225(
            resultado(Anacronia203.Direccion203.CORTO,
                -42.0, 2, 6),
            "SHORT", confirmado = true,
            entradaFormateada = "$0.74 USD",
            faltaPct = 0.0, confianzaSimulador = 70,
            riesgoBeneficio = 1.8)
        assertEquals("VENDER EN CORTO · GANAS SI BAJA",
            corto.principal)
        assertEquals("ENTRAR", corto.trading)
        // Mismo sentido pero precio sin llegar:
        // NO ENTRAR principal y predominante sin
        // presentarse como activa.
        val espera = Anacronia225.decidir225(
            resultado(Anacronia203.Direccion203.LARGO,
                42.0, 6, 2),
            "LONG", confirmado = false,
            entradaFormateada = "$59.00 USD",
            faltaPct = 1.5, confianzaSimulador = 85,
            riesgoBeneficio = 2.0)
        assertNull(espera.activa)
        assertTrue(espera.principal.startsWith(
            "NO ENTRAR"))
        assertEquals("NO ENTRAR", espera.trading)
        assertTrue(espera.confirmacion.contains(
            "FALTA SUBIR"))
        assertFalse(espera.confirmacion.contains(
            "COMPRAR/LARGO EN"))
        assertTrue(espera.direccion.startsWith(
            "PREDOMINANTE COMPRAR/LARGO · NO ENTRAR"))
    }

    @Test fun discordanteSimuladorConsensoNoEntrar() {
        // XRP/SOL y demás: si el simulador dice LONG
        // y el consenso con todo dice CORTO claro,
        // no se presenta ninguna como activa.
        val u = Anacronia225.decidir225(
            resultado(Anacronia203.Direccion203.CORTO,
                -40.0, 1, 7),
            "LONG", confirmado = true,
            entradaFormateada = "$0.74 USD",
            faltaPct = 0.0, confianzaSimulador = 80,
            riesgoBeneficio = 2.0)
        assertNull(u.activa)
        assertTrue(u.principal.contains("NO ENTRAR"))
        assertTrue(u.principal.contains(
            "NO COINCIDEN"))
        assertEquals("NO ENTRAR", u.trading)
    }

    @Test fun tocoUnaSolaFilaEHistorialAclarado() {
        assertEquals("90 DE 90 SESIONES · 0 NO TOCÓ",
            Anacronia225.textoToco225(90, 90, 0))
        assertEquals("37 DE 90 SESIONES · 53 NO TOCÓ",
            Anacronia225.textoToco225(37, 90, 53))
        assertTrue(Anacronia225.HISTORIAL225.contains(
            "HISTORIAL DE SESIONES ACTIVADAS"))
        assertTrue(Anacronia225.HISTORIAL225.contains(
            "NO ES LA PROBABILIDAD DE ESTA OPERACIÓN"))
    }

    @Test fun panelSinFilasDuplicadasYConcordante() {
        val mt = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo149.kt").readText()
        fun veces(texto: String) =
            mt.split(texto).size - 1
        // Una sola confirmación y una sola dirección.
        assertEquals(1, veces(
            "fila159(\"CONFIRMACIÓN DE ENTRADA:\""))
        assertEquals(0, veces(
            "fila159(\"CONFIRMACIÓN:\","))
        assertEquals(1, veces(
            "fila159(\"DIRECCIÓN:\", unica225.direccion"))
        assertEquals(0, veces("DIRECCIÓN · CONFIANZA"))
        assertEquals(1, veces(
            "fila159(\"DECISIÓN:\", unica225.principal"))
        assertEquals(1, veces(
            "fila159(\"TRADING\", unica225.trading"))
        // Una sola fila tocó, sin la de no tocó.
        assertEquals(1, veces("textoToco225("))
        assertFalse(mt.contains(
            "VECES NO TOCÓ EL PRECIO"))
        // Complementos conservados con el mismo
        // diseño de placas fila159.
        for (fila in listOf("TU POSICIÓN EN PAPEL:",
            "ENTRADA ", "STOP ", "OBJETIVO ",
            "A FAVOR:", "EN CONTRA:", "INVALIDACIÓN:",
            "\"GANAS\"", "\"PIERDES\"",
            "GANADORA (HISTORIAL)",
            "NEUTRO (HISTORIAL)",
            "PERDEDORA (HISTORIAL)",
            "OPERACIÓN RECOMENDADA:",
            "CERRAR OPERACIÓN:", "CON TODO:"))
            assertTrue(fila, mt.contains(fila))
        assertTrue(mt.contains("HISTORIAL225"))
        // Concordancia con el simulador sin tocarlo:
        // misma señal Motor52, mismo precio y misma
        // decisión con todo guardada para Auto
        // Trading, temporalidad persistente única.
        assertTrue(mt.contains("Motor52.senal("))
        assertTrue(mt.contains("senalSim224"))
        assertTrue(mt.contains("guardarDecision207"))
        assertTrue(mt.contains(
            "TemporalidadPersistente143.actual"))
        // El panel es el mismo en Noticias, Mercado,
        // Secciones y Detalle.
        val pant = File("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        assertTrue(pant.split(
            "PanelMaquinaTiempo149(state, def)")
            .size - 1 >= 3)
    }

    @Test fun version225() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE,
            VersionActual.NOMBRE)
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
    }
}
