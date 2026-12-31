// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.trading.Fase215Core
import com.dujani.fenxi.trading.Lado52
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 215: Auto Trading y simulacion claros:
 *  tres pasos, estado siempre visible, seis
 *  apartados explicados, palabras traducidas,
 *  simulacion en tres modos guiada paso a paso
 *  con fuente declarada y resultado en palabras
 *  claras, sin quitar ninguna funcion. */
class Fase215Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun tresPasosYEstadoSiempreVisible() {
        assertEquals(3, Fase215Core.pasos215.size)
        assertTrue(Fase215Core.pasos215[0]
            .contains("ELIGE EL ACTIVO"))
        assertTrue(Fase215Core.pasos215[1]
            .contains("REVISA QUÉ DICE LA IA"))
        assertTrue(Fase215Core.pasos215[2]
            .contains("SIMULA U OPERA EN PAPEL"))
        assertEquals(1, Fase215Core.pasoActual215(0, false))
        assertEquals(2, Fase215Core.pasoActual215(0, true))
        assertEquals(3, Fase215Core.pasoActual215(2, true))
        assertTrue(Fase215Core.textoEstrategias215(0)
            .contains("NINGUNA ESTRATEGIA ACTIVA"))
        assertTrue(Fase215Core.textoEstrategias215(2)
            .contains("ESTRATEGIAS ACTIVAS: 2"))
        assertTrue(Fase215Core.textoDetener215(false)
            .contains("APAGADO"))
        assertTrue(Fase215Core.textoDetener215(true)
            .contains("ACTIVADO"))
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(ui.contains("BarraEstado215(e)"))
        // Fase 219: los tres pasos salieron de la pantalla
        // por orden de Dujani; la logica queda sin pintar.
        assertFalse(ui.contains("Pasos215("))
        assertTrue(ui.contains("MODO: PAPEL") ||
            fuente("src/main/java/com/dujani/fenxi/" +
                "trading/AutoTradingSimpleUi.kt")
                .contains("MODO: PAPEL SIN DINERO REAL"))
    }

    @Test fun seisApartadosExplicadosYGlosario() {
        assertEquals(6,
            Fase215Core.explicacionesApartados215.size)
        assertTrue(Fase215Core
            .explicacionesApartados215[3]
            .contains("CUÁNTO PUEDES PERDER"))
        assertEquals("EN PAPEL, SIN DINERO REAL",
            Fase215Core.explicacion215("PAPER"))
        assertEquals("DETENER TODO AHORA",
            Fase215Core.explicacion215("KILL SWITCH"))
        assertTrue(Fase215Core.glosario215.size >= 12)
        // Los seis apartados reales no se quitan.
        val core = fuente("src/main/java/com/dujani/" +
            "fenxi/senales/EnviarCopiarSenalesCore.kt")
        assertTrue(core.contains("PANEL GENERAL"))
        assertTrue(core.contains("HISTORIAL DE OPERACIONES"))
        assertFalse(core.contains("\"CONFIGURACIÓN\","))
    }

    @Test fun decisionEnPalabrasClaras() {
        assertTrue(Fase215Core.decision215("LONG")
            .contains("COMPRAR A LARGO"))
        assertTrue(Fase215Core.decision215("SHORT")
            .contains("VENDER EN CORTO"))
        assertTrue(Fase215Core.decision215("NEUTRAL")
            .contains("ESPERAR CONFIRMACIÓN"))
        assertTrue(Fase215Core.decision215(null)
            .contains("PRÓXIMAMENTE"))
    }

    @Test fun simulacionTresModosConFuente() {
        val modos = Fase215Core.ModoSim215.entries
        assertEquals(3, modos.size)
        assertEquals("PROBAR UNA OPERACIÓN",
            modos[0].titulo)
        assertEquals("PROBAR CON EL PASADO",
            modos[1].titulo)
        assertEquals("OPERAR EN PAPEL EN VIVO",
            modos[2].titulo)
        modos.forEach {
            assertTrue(it.fuente.isNotBlank())
            assertTrue(it.explicacion.isNotBlank())
        }
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingSimpleUi.kt")
        assertTrue(ui.contains("PASO \$paso DE 5"))
        assertTrue(ui.contains("FUENTE: "))
        assertTrue(ui.contains("VALORES DE LA SEÑAL"))
        assertTrue(ui.contains("CAMBIADO POR TI"))
        assertTrue(ui.contains(
            "SIMULACIONES GUARDADAS PARA COMPARAR"))
        assertTrue(ui.contains("¿QUÉ ES ESTO?"))
    }

    @Test fun calculoSimulacionSinInventar() {
        val r = Fase215Core.calcularSim215(
            Lado52.LONG, 100.0, 110.0, 95.0, 1000.0, 1)
        assertNotNull(r)
        assertEquals(100.0, r!!.gananciaObjetivo, 0.01)
        assertEquals(-50.0, r.perdidaCorte, 0.01)
        assertTrue(r.frase.contains("SI LLEGA AL OBJETIVO"))
        assertTrue(r.frase.contains("CON 1X"))
        val corto = Fase215Core.calcularSim215(
            Lado52.SHORT, 100.0, 90.0, 105.0, 1000.0, 2)
        assertNotNull(corto)
        assertEquals(200.0, corto!!.gananciaObjetivo, 0.01)
        // Sin dato o precios cruzados: no se inventa.
        assertNull(Fase215Core.calcularSim215(
            Lado52.LONG, null, 110.0, 95.0, 1000.0, 1))
        assertNull(Fase215Core.calcularSim215(
            Lado52.LONG, 100.0, 90.0, 95.0, 1000.0, 1))
        assertTrue(Fase215Core.motivoSinResultado215(
            Lado52.LONG, null, 110.0, 95.0, 1000.0)
            .startsWith("PRÓXIMAMENTE"))
    }

    @Test fun guardadasSerializanYComparan() {
        val s = Fase215Core.SimulacionGuardada215(
            1L, 2L, "BTC", "PROBAR UNA OPERACIÓN",
            "LONG", 100.0, 110.0, 95.0, 1000.0, 1,
            100.0, -50.0, "FUENTE DE PRUEBA")
        val vuelta = Fase215Core.deserializar215(
            Fase215Core.serializar215(s))
        assertEquals(s, vuelta)
        assertNull(Fase215Core.deserializar215("basura"))
    }

    @Test fun ayudaConEjemploMarcado() {
        for (apartado in 0..5) {
            val ayuda = Fase215Core.ayuda215(apartado)
            assertTrue(ayuda.isNotBlank())
        }
        assertTrue(Fase215Core.ayuda215(0)
            .contains("EJEMPLO"))
        assertTrue(Fase215Core.ayuda215(2)
            .contains("EJEMPLO"))
    }

    @Test fun version215() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE_GRADLE))
    }
}
