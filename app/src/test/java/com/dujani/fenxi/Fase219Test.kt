// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.EstadoFuente216
import com.dujani.fenxi.ajustes.Carinosa104
import com.dujani.fenxi.ia.Fase216Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 219: Auto Trading simple, IA y fuentes en una
 *  linea, FreeLLMAPI una sola fuente de verdad y
 *  miedo/codicia con temporalidad aparte. */
class Fase219Test {
    private fun leer(ruta: String): String {
        val f = listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }
        return f?.readText() ?: ""
    }
    private val raiz = "src/main/java/com/dujani/fenxi/"

    @Test fun autoTradingSinTresPasos219() {
        val auto = leer(raiz + "trading/AutoTradingUi.kt")
        assertFalse(auto.contains("EL MISMO CAMINO SIEMPRE ·"))
        assertFalse(auto.contains("Pasos215("))
        assertTrue(auto.contains("TOCA PARA ELEGIR MERCADO"))
        assertTrue(auto.contains("PanelIaFuentes219"))
        assertTrue(auto.contains("KILL SWITCH · DETENER TODO · ABRIR"))
        assertTrue(auto.contains("Ayuda215(apartado52)"))
    }

    @Test fun freellmapiUnaFuente219() {
        val adm = leer(raiz + "ia/AdministradoresIa.kt")
        assertTrue(adm.contains("una sola fuente de verdad"))
        assertTrue(adm.contains("sel.\$conexionId"))
        assertTrue(adm.contains("temporalidad_miedo219")
            .not())
        val main = leer(raiz + "MainActivity.kt")
        assertFalse(main.contains("\"IA ONLINE"))
        assertFalse(main.contains("\"IA NUBE"))
        assertFalse(main.contains("REPOSITORIO PRINCIPAL\""))
    }

    @Test fun disponibleNoNoUsada219() {
        val e = EstadoFuente216("ONLINE · OPENAI", false,
            "NO USADA AHORA: NECESITA TU CONFIRMACIÓN DE ENVÍO")
        assertTrue(Fase216Core.textoEstado216(e)
            .startsWith("DISPONIBLE"))
        val sin = EstadoFuente216("ONLINE · OPENAI", false,
            "SIN CLAVE GUARDADA EN AJUSTES")
        assertTrue(Fase216Core.textoEstado216(sin)
            .startsWith("NO USADA"))
    }

    @Test fun miedoAparte219() {
        val ui = leer(raiz + "pantallas/PantallasPrincipales.kt")
        assertTrue(ui.contains("temporalidad_miedo219"))
        assertFalse(ui.contains(
            "GraficosVelas.temporalidades.reversed()"))
        assertEquals("15S",
            com.dujani.fenxi.graficas.GraficosVelas
                .temporalidades.first())
        assertEquals("1MES",
            com.dujani.fenxi.graficas.GraficosVelas
                .temporalidades.last())
    }

    @Test fun version219() {
        assertEquals(220, VersionActual.CODIGO)
        assertEquals("1.12.3-fase219", VersionActual.NOMBRE)
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }

    @Test fun donacionesDominiosYMonto219() {
        // Enlace de otro dominio nunca sustituye destino.
        assertEquals(null, Carinosa104.urlPayPal(
            "https://ejemplo.com/pago", 100.0, "MXN"))
        assertEquals(null, Carinosa104.destinoBinance(
            "https://ejemplo.com/qr"))
        assertTrue(Carinosa104.urlPayPal(
            "https://www.paypal.me/usuario", 100.0, "MXN")
            ?.endsWith("100.00MXN") == true)
        // Monto cero/negativo no convierte.
        assertEquals(null, Carinosa104.convertir(
            0.0, 17.0, 2.0))
        assertEquals(null, Carinosa104.convertir(
            -5.0, 17.0, 2.0))
        assertTrue((Carinosa104.convertir(
            100.0, 17.0, 2.0) ?: 0.0) > 0)
    }
}
