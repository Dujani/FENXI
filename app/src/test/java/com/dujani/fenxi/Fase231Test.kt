// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Fase216Core
import com.dujani.fenxi.noticias.Fase217NoticiasCore
import com.dujani.fenxi.nucleo.NewsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 231: la IA que responde razonamiento en
 *  ingles en vez del formato pedido ya no queda
 *  como IA NO USADA si su clasificacion o voto son
 *  aprovechables; el razonamiento no se muestra y
 *  si de verdad no hay nada usable el motivo es
 *  exacto en espanol. */
class Fase231Test {
    private fun noticia(n: Int) = NewsItem(
        "Titular $n", "https://ejemplo/$n", "Fuente",
        "ES", "Mercado", 0L, "")

    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version231() {
        assertEquals("1.14.10-fase246",
            VersionActual.NOMBRE)
        assertEquals(247, VersionActual.CODIGO)
    }

    @Test fun razonamientoInglesCaptura231() {
        // Respuesta exacta de la captura de Dujani:
        // la IA razonaba en ingles en vez de clasificar.
        val texto = "WE NEED ANSWER CLASSIFICATION " +
            "FOR EACH NEWS ITEM. LET'S THINK: THE " +
            "USER WANTS SENTIMENT AND IMPACT.\n" +
            "1. Bitcoin - crypto - positive - high " +
            "impact\n" +
            "2) asset: NVDA, sector: technology, " +
            "sentiment: negative, impact: medium\n" +
            "3: neutral, low impact"
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(texto,
                listOf(noticia(1), noticia(2),
                    noticia(3)))
        assertEquals(3, mapa.size)
        assertTrue(mapa["https://ejemplo/1"]!!
            .contains("POSITIVO"))
        assertTrue(mapa["https://ejemplo/1"]!!
            .contains("ALTO"))
        assertTrue(mapa["https://ejemplo/2"]!!
            .contains("NVDA"))
        assertTrue(mapa["https://ejemplo/2"]!!
            .contains("NEGATIVO"))
        assertTrue(mapa["https://ejemplo/2"]!!
            .contains("MEDIO"))
        assertTrue(mapa["https://ejemplo/3"]!!
            .contains("NEUTRO"))
        assertTrue(mapa["https://ejemplo/3"]!!
            .contains("BAJO"))
        assertFalse(mapa.values.any {
            it.contains("WE NEED") })
    }

    @Test fun formatoExactoSigue231() {
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(
                "1|BTC|CRIPTO|POSITIVO|ALTO\n" +
                    "2|MERCADO|MACRO|NEUTRO|BAJO",
                listOf(noticia(1), noticia(2)))
        assertEquals(2, mapa.size)
        assertTrue(mapa["https://ejemplo/1"]!!
            .contains("BTC"))
    }

    @Test fun sinClasificacionMotivoEspanol231() {
        val texto = "WE NEED ANSWER CLASSIFICATION. " +
            "LET'S THINK ABOUT THE USER REQUEST " +
            "BECAUSE THIS IS ONLY REASONING."
        assertTrue(Fase217NoticiasCore
            .leerClasificacion217(texto,
                listOf(noticia(1))).isEmpty())
        val motivo = Fase217NoticiasCore
            .motivoNoUsable231(texto, true)
        assertTrue(motivo.contains("RAZONAMIENTO"))
        assertTrue(motivo.contains("REINTENTO"))
        assertFalse(motivo.contains("WE NEED"))
        assertTrue(Fase217NoticiasCore
            .promptReintento231(listOf(noticia(1)))
            .contains("SOLO"))
    }

    @Test fun votoInglesCadaApartado231() {
        assertEquals(-35, Fase216Core.votoDeTexto216(
            "WE NEED ANSWER. VOTE: -35 BECAUSE THE " +
                "MARKET IS WEAK"))
        assertEquals(50, Fase216Core.votoDeTexto216(
            "DIRECTION: BULLISH"))
        assertEquals(-50, Fase216Core.votoDeTexto216(
            "SENTIMENT: NEGATIVE"))
        assertEquals(20, Fase216Core.votoDeTexto216(
            "VOTO: 20\nDIRECCION: ALCISTA"))
        assertTrue(Fase216Core
            .esRazonamientoIngles231(
                "WE NEED ANSWER CLASSIFICATION. " +
                    "LET'S THINK BECAUSE THE USER " +
                    "WANTS THE ANSWER"))
        assertFalse(Fase216Core
            .esRazonamientoIngles231(
                "El mercado sube porque la evidencia " +
                    "medida es alcista y el riesgo " +
                    "esta declarado"))
        assertTrue(Fase216Core.notaRazonamiento231(-35)
            .contains("se aprovechó su voto"))
    }

    @Test fun cableadoReintento231() {
        val main = fuente("src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt")
        assertTrue(main.contains("promptReintento231"))
        assertTrue(main.contains("motivoNoUsable231"))
        assertFalse(main.contains(
            "\"IA NO USADA EN NOTICIAS: \" +\n" +
                "                            texto"))
        val hibrida = fuente("src/main/java/com/" +
            "dujani/fenxi/ia/IaHibrida.kt")
        assertTrue(hibrida.contains(
            "esRazonamientoIngles231"))
    }
}
