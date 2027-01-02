// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.pantallas.Secciones239Core
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.text.Normalizer

/** Fase 251 corregida: salen 7 entradas de
 *  Secciones con otra puerta visible; Evaluacion
 *  029 se queda como puerta de 030/042; Alertas
 *  006 renombrada NOTIFICACIONES; Radar 002 y
 *  Divergencias 017 se quedan; fuera ACTIVAR
 *  RADAR IA de Oportunidades. */
class Fase251Test {
    private fun fuente(ruta: String) =
        listOf(File(ruta), File("app/$ruta"))
            .first { it.exists() }.readText()

    @Test fun version251() {
        assertEquals("1.14.17-fase253",
            VersionActual.NOMBRE)
        assertEquals(254, VersionActual.CODIGO)
    }

    @Test fun salenSieteQuedanPuertas251() {
        val lista = Secciones239Core.secciones239
        val numeros = lista.map { it.numero }
        listOf("005", "023", "024", "025",
            "030", "042", "058").forEach {
            assertFalse(it, it in numeros) }
        // Puertas que se quedan.
        listOf("002", "006", "007", "017", "029")
            .forEach { assertTrue(it, it in numeros) }
        assertEquals(19, lista.size)
        assertEquals(lista.size,
            numeros.distinct().size)
        val notif = lista.single { it.numero == "006" }
        assertEquals("NOTIFICACIONES", notif.titulo)
        assertTrue(notif.subtitulo
            .contains("NOTIFICACIONES"))
        fun clave(t: String) = Normalizer.normalize(
            t, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "").uppercase()
        val titulos = lista.map { clave(it.titulo) }
        assertEquals(titulos.sorted(), titulos)
    }

    @Test fun rutasAlternasVivas251() {
        val prin = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        val sec = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasSecundarias.kt")
        val diez = fuente("src/main/java/com/dujani/" +
            "fenxi/mercados/DiezMercadosPortafolio.kt")
        // 005 desde Inicio y Detalle de alerta.
        assertTrue(prin.contains("nav.ir(\"005\")"))
        assertTrue(prin.contains("VER SEÑAL"))
        // Cadena IA: EVIDENCIAS en Mercado abre
        // 025, VER ANALISIS abre 023, chips de
        // modo y PREGUNTAR abren 024 y 025.
        assertTrue(diez.contains(
            "Chip43(\"EVIDENCIAS\""))
        assertTrue(diez.contains("nav.ir(\"025\")"))
        assertTrue(sec.contains("VER ANÁLISIS COMPLETO"))
        assertTrue(prin.contains("PREGUNTAR A LA IA"))
        assertTrue(prin.contains("nav.ir(\"024\")"))
        // 029 abre 030 y 042; 030 vuelve a 029;
        // Compartir Exportar informe abre 042.
        assertTrue(sec.contains("nav.ir(\"030\")"))
        assertTrue(sec.contains("VER INFORME COMPLETO"))
        assertTrue(sec.contains("VER HISTORIAL COMPLETO"))
        assertTrue(sec.contains("Exportar informe"))
        // 058 desde apartados que piden API.
        val apis = fuente("src/main/java/com/dujani/" +
            "fenxi/apis/ReverseApi245Ui.kt")
        assertTrue(apis.contains("nav.ir(\"058\")"))
        // Pantallas siguen existiendo.
        listOf("\"005\" ->", "\"023\" ->", "\"024\" ->",
            "\"025\" ->", "\"029\" ->", "\"030\" ->",
            "\"042\" ->", "\"058\" ->").forEach {
            assertTrue(it, sec.contains(it)) }
    }

    @Test fun fueraActivarRadarOportunidades251() {
        val sec = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasSecundarias.kt")
        assertFalse(sec.contains("ACTIVAR RADAR IA"))
        val lista = Secciones239Core.secciones239
        assertEquals("RADAR EN VIVO",
            lista.single { it.numero == "002" }.titulo)
    }
}
