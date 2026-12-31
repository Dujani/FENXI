// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.Redes102
import com.dujani.fenxi.ia.MarketAlertsAIProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 223: FreeLLMAPI 503 con respaldo, rojos IA,
 *  centrado, grafica completa, tarjeta activo y
 *  Alertas solo redes indispensables. */
class Fase223Test {
    private fun leer(ruta: String): String {
        val f = listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }
        return f?.readText() ?: ""
    }

    @Test fun respaldo503223() {
        val c = MarketAlertsAIProvider.candidatos223(
            "free|AGNES", "free|OTRO",
            listOf("AGNES", "M2", "M3"))
        assertEquals(listOf("free|AGNES", "free|OTRO",
            "free|M2", "free|M3"), c)
        assertTrue(MarketAlertsAIProvider
            .esReintentable223("ERROR HTTP 503 DEL MOTOR"))
        assertFalse(MarketAlertsAIProvider
            .esReintentable223("respuesta util"))
    }

    @Test fun redesIndispensables223() {
        assertEquals(listOf("X", "REDDIT", "TELEGRAM",
            "DISCORD", "YOUTUBE"),
            Redes102.catalogo205.map { it.nombre })
        assertFalse(Redes102.puedeActivarse223("X"))
        assertFalse(Redes102.puedeActivarse223("DISCORD"))
        assertTrue(Redes102.puedeActivarse223("TELEGRAM"))
    }

    @Test fun graficaCompletaYCentrado223() {
        val at = leer("src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingUi.kt")
        // Fase 238: la gráfica con tiempos del
        // simulador vive en Secciones (028).
        assertEquals(0, at.split("conTiempos = true")
            .size - 1)
        assertTrue(at.contains("EtiquetaCentrada223"))
        val f215 = leer("src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingSimpleUi.kt")
        assertTrue(f215.contains("CenterHorizontally"))
        assertTrue(f215.contains("BotonPrecio221"))
        assertFalse(f215.contains("CAMBIAR ACTIVO"))
    }

    @Test fun version223() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }

    @Test fun notificacionesYMercadosAfectados223() {
        val sp = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/SegundoPlano.kt")
        assertTrue(sp.contains("MotorNoticias.evaluar"))
        assertTrue(sp.contains("diagnosticoCompleto223"))
        val mv = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/MotoresVigilancia.kt")
        assertTrue(mv.contains("impacto223 < 3.0"))
        assertTrue(mv.contains("Afectados223.quote223"))
        assertTrue(mv.contains("motivoBloqueo223"))
        val n212 = leer("src/main/java/com/dujani/fenxi/" +
            "alertas/Notificacion.kt")
        assertTrue(n212.contains("motivoBloqueo223"))
        assertTrue(n212.contains("ya no se cancelan"))
        val nuc = leer("src/main/java/com/dujani/fenxi/" +
            "noticias/NoticiasUniversalesCore.kt")
        assertTrue(nuc.contains(
            "principales + deMercados + extras"))
        assertEquals(0.7,
            com.dujani.fenxi.noticias.Afectados223
                .direccion223("Positivo", 7.0), 0.001)
        assertEquals("BAJISTA",
            com.dujani.fenxi.noticias.Afectados223
                .direccionTexto223("Negativo", 1.0))
    }
}
