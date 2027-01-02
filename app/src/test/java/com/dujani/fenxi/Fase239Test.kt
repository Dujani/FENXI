// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.Fase217NoticiasCore
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.pantallas.Secciones239Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

/** Fase 239: Radar en vivo y Seguimiento a
 *  Secciones en tres columnas con letra e iconos
 *  adaptados, IA de Noticias aprovechable e
 *  fluidez de Auto Trading. */
class Fase239Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version239() {
        assertEquals("1.14.19-fase255",
            VersionActual.NOMBRE)
        assertEquals(256, VersionActual.CODIGO)
    }

    @Test fun radarSeguimientoEnSecciones239() {
        val lista = Secciones239Core.secciones239
        val numeros = lista.map { it.numero }
        assertTrue("002" in numeros)
        assertTrue("009" in numeros)
        assertEquals("RADAR EN VIVO",
            lista.single { it.numero == "002" }.titulo)
        assertEquals("SEGUIMIENTO",
            lista.single { it.numero == "009" }.titulo)
        assertEquals(lista.size,
            numeros.distinct().size)
        assertFalse(lista.any { it.numero == "003" })
        fun clave(t: String) = Normalizer.normalize(
            t, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "").uppercase()
        val titulos = lista.map { clave(it.titulo) }
        assertEquals(titulos.sorted(), titulos)
        // Fase 251: 26 - 7 entradas con otra
        // puerta = 19; 029 queda de puerta.
        assertEquals(19, lista.size)
    }

    @Test fun tresColumnasLetraIconos239() {
        assertEquals(3, Secciones239Core.COLUMNAS239)
        assertTrue(Secciones239Core.ICONO239 < 58)
        assertTrue(Secciones239Core
            .tamanoTitulo239("VULNERABILIDADES") <
            Secciones239Core.tamanoTitulo239("MANUAL"))
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/SeccionesUi.kt")
        assertTrue(ui.contains("COLUMNAS239"))
        assertTrue(ui.contains("tamanoTitulo239"))
        // Radar/Seguimiento ya no en Inicio.
        assertTrue(ui.contains(
            "it.numero in setOf(\"002\", \"009\")"))
    }

    @Test fun iaNoticiasUna239() {
        val noticia = NewsItem(
            "Bitcoin cae tras hackeo a exchange",
            "https://ejemplo.test/1", "Prueba",
            "ES", "Mercado", 0L, "")
        // Razonamiento en prosa sin numerar: con
        // una sola noticia clasifica igual.
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(
                "The sentiment is negative and the " +
                    "impact looks high for the market.",
                listOf(noticia))
        assertEquals(1, mapa.size)
        assertTrue(mapa.values.single()
            .contains("NEGATIVO"))
        assertTrue(mapa.values.single()
            .contains("ALTO"))
        // Dos palabras del prompt minimo.
        val mapa2 = Fase217NoticiasCore
            .leerClasificacion217("POSITIVO|MEDIO",
                listOf(noticia))
        assertTrue(mapa2.values.single()
            .contains("POSITIVO"))
        assertTrue(Fase217NoticiasCore
            .promptUna239(noticia)
            .contains("SOLO con dos palabras"))
        val main = fuente("src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt")
        assertTrue(main.contains("promptUna239"))
    }

    @Test fun fluidezAutoTrading239() {
        val auto = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(auto.contains("listo239"))
        assertFalse(auto.contains(
            "remember(state.series,"))
        val agentes = fuente("src/main/java/com/" +
            "dujani/fenxi/trading/TradingAgents237.kt")
        assertTrue(agentes.contains(
            "remember(\n        def.id, serie, senal,"))
    }
}
