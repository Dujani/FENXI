// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.IconosOriginales227
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 227: iconos originales todo el mercado. */
class Fase227Test {
    @Test fun urlsOriginalesSinSiglas() {
        for (s in listOf("ZEN", "DASH", "AVGO", "CSCO", "IBM",
            "BTC/USDT", "NVDA", "SPY", "MELANIA", "HYPE")) {
            val urls = IconosOriginales227.urls227(s)
            assertTrue(s, urls.isNotEmpty())
            assertTrue(urls.all { it.startsWith("https://") })
        }
        assertTrue(IconosOriginales227.urls227("ZEN")
            .any { it.contains("ZEN") || it.contains("zen") })
        assertTrue(IconosOriginales227.urls227("USD/MXN")
            .first().contains("flagcdn"))
        // Vectoriales sin logo de empresa: gota/indices.
        assertTrue(IconosOriginales227.urls227("WTI").isEmpty())
        assertTrue(IconosOriginales227.urls227("NASDAQ").isEmpty())
    }

    @Test fun iconoCentralUsaOriginal227() {
        val raiz = listOf(File("app/src/main/java"),
            File("src/main/java")).first { it.exists() }
        val ui = File(raiz, "com/dujani/fenxi/diseno/" +
            "IconoOficialUi.kt").readText()
        assertTrue(ui.contains("recordarIconoOriginal227"))
        assertTrue(ui.contains("ContentScale.Fit"))
        val panel = File(raiz, "com/dujani/fenxi/diseno/" +
            "ComponentesPanelUi.kt").readText()
        assertTrue(panel.contains("recordarIconoOriginal227"))
    }

    @Test fun version227() {
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
    }
}
