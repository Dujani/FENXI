// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.fechaMs172
import com.dujani.fenxi.noticias.impactoVivo172
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase172Test {
    @Test fun impactoViejoBaja() {
        val ahora = fechaMs172("2026-12-26")!!
        // Trimestre viejo 9.0 tras meses: ya no 9.0.
        val viejo = impactoVivo172(9.0,
            fechaMs172("2026-04-26"), -8.72, 0.73, ahora)
        assertTrue(viejo < 3.0)
        // Tras >12 h tampoco sigue 9.0.
        val medio = impactoVivo172(9.0,
            ahora - 13 * 3600_000L, null, null, ahora)
        assertTrue(medio < 9.0)
        // Reciente conserva impacto alto.
        val nuevo = impactoVivo172(9.0,
            ahora - 3600_000L, null, null, ahora)
        assertEquals(9.0, nuevo, 0.001)
    }

    @Test fun bloquesOcultosYMezcla() {
        val sec = File("src/main/java/com/dujani/fenxi/" +
            "noticias/SecCongreso.kt").readText()
        assertTrue(sec.contains("bloque Resultados oficiales SEC XBRL"))
        assertTrue(sec.contains("if (false) PlacaAncha43"))
        assertTrue(sec.contains("impacto = impacto172"))
        assertFalse(sec.contains("impacto = 9.0"))
        val pant = File("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt").readText()
        assertTrue(pant.contains("mezcladas186"))
        assertTrue(pant.contains("una sola lista mezclada"))
    }

    @Test fun version172() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
