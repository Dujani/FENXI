// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Botones180
import com.dujani.fenxi.graficas.Vela
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase180Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun altoAnchoCuarentaPorCientoMenos() {
        assertEquals(0.6f, Botones180.factor180, 0.001f)
        assertEquals(33.6f, Botones180.alturaBase180, 0.01f)
        assertEquals(6.6f,
            Botones180.rellenoVertical180, 0.01f)
        val pant = leer("pantallas/PantallasPrincipales.kt")
        // Fase 184: botones grandes quitados; queda la
        // fila sin tipo botones bajo los puntos, con
        // el mismo calculo real de esta fase.
        assertFalse(pant.contains("PanelBotones180"))
        assertTrue(pant.contains("FilaDatos184Ui(state, def)"))
        assertTrue(pant.contains("Botones180.calcular180"))
        val prim = leer("diseno/PrimitivasPantallasUi.kt")
        assertTrue(prim.contains("compacto180: Boolean"))
        assertTrue(prim.contains("56f * factor180"))
    }

    @Test fun datoRealDeVelas24h() {
        val base = 1_700_000_000_000L
        // 96 velas de 15 minutos = 24 horas reales.
        val velas = (0 until 96).map { i ->
            val cierre = 100.0 + i * 0.1
            Vela(base + i * 900_000L, cierre - 0.05,
                cierre + 0.5, cierre - 0.5, cierre,
                if (i >= 92) 400.0 else 100.0)
        }
        val r = Botones180.calcular180(velas)!!
        assertEquals(110.0, r.maximo24h!!, 0.01)
        assertEquals(99.5, r.minimo24h!!, 0.01)
        assertNotNull(r.variacion1h)
        assertTrue(r.variacion1h!! > 0)
        // Ultima hora 1600 contra media previa 400.
        assertEquals(4.0, r.volumenRatio!!, 0.01)
        assertNull(r.motivoVolumen)
    }

    @Test fun motivoExactoSinVolumenYSinVelas() {
        val base = 1_700_000_000_000L
        val sinVol = (0 until 96).map { i ->
            Vela(base + i * 900_000L, 10.0, 11.0, 9.0,
                10.0, 0.0)
        }
        val r = Botones180.calcular180(sinVol)!!
        assertNull(r.volumenRatio)
        assertEquals("FUENTE SIN VOLUMEN", r.motivoVolumen)
        assertNull(Botones180.calcular180(emptyList()))
        val pant = leer("pantallas/PantallasPrincipales.kt")
        assertTrue(pant.contains("FUENTE NO RESPONDIÓ"))
        assertTrue(pant.contains("CARGANDO…"))
        // Fase 197: misma descarga 15M con el
        // precio real como referencia de escala.
        assertTrue(pant.contains(
            "Red.velasTemporalidad(def, \"15M\", 240,"))
        assertTrue(pant.contains(
            "precioReferencia = q?.precio"))
    }

    @Test fun version180() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
