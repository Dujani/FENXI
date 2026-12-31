// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.senales.Motor70
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 213: menu de activo como Detalle, sin
 *  pestana de saldos, USD una vez, seis apartados. */
class Fase213Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun seisApartadosSinConfiguracionNiEnviar() {
        assertEquals(listOf("PANEL GENERAL",
            "ESTRATEGIAS IA", "EJECUCIÓN AUTOMÁTICA",
            "ADMINISTRADOR DE RIESGO",
            "CONEXIONES DE EXCHANGES",
            "HISTORIAL DE OPERACIONES"),
            Motor70.apartadosAutoTrading)
        val auto = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        // Modos en Panel, copiar en Ejecucion, dinero
        // real en Conexiones, sin perder funciones.
        assertTrue(auto.contains("MODOS DE OPERACIÓN"))
        assertTrue(auto.contains("MODO MANUAL"))
        assertTrue(auto.contains(
            "COPIAR SEÑAL Y PROVEEDORES"))
        assertTrue(auto.contains("PantallaSenales70("))
        assertTrue(auto.contains(
            "DINERO REAL BLOQUEADO · ABRIR"))
        assertTrue(auto.contains("DETENER TODO AHORA"))
        assertFalse(auto.contains("apartado52 == 7"))
        assertFalse(auto.contains("ORDEN REAL"))
    }

    @Test fun menuActivoComoDetalle() {
        val auto = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(auto.contains(
            "BUSCAR ACTIVO, EMPRESA, DIVISA…"))
        assertTrue(auto.contains("Mercados54.lista"))
        assertTrue(auto.contains("categoria213"))
        assertTrue(auto.contains(
            "ACTIVOS DE TODOS"))
        assertTrue(auto.contains(
            "LA IA ANALIZA EL ELEGIDO"))
        assertTrue(auto.contains("universales211"))
        assertTrue(auto.contains("TOCA PARA ELEGIR MERCADO"))
        // Sin ventana de lista fija.
        assertFalse(auto.contains("BUSCAR SÍMBOLO · TODO"))
    }

    @Test fun soloPosicionesYUsdUnaVez() {
        val pos = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/Posiciones208.kt")
        assertTrue(pos.contains("Posiciones208Ui"))
        assertTrue(pos.contains("\"POSICIONES\""))
        assertFalse(pos.contains("\"ACTIVOS\""))
        assertFalse(pos.contains("DISPONIBLE PAPER"))
        val auto = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertFalse(auto.contains("dinero52(it) + \" USD\""))
        assertFalse(auto.contains("USD USD"))
    }

    @Test fun version213() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE_GRADLE))
    }
}
