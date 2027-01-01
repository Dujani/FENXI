// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.MiedoCodicia
import com.dujani.fenxi.graficas.MiedoCodiciaVivo236
import com.dujani.fenxi.pantallas.Secciones238Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

/** Fase 238: Funciones de señales movidas completas
 *  a Secciones en orden alfabético, sin repetidas,
 *  sin Mercado de la barra inferior, y textos de
 *  miedo/codicia horizontales completos. */
class Fase238Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version238() {
        assertEquals("1.14.8-fase244",
            VersionActual.NOMBRE)
        assertEquals(245, VersionActual.CODIGO)
    }

    @Test fun funcionesSenalesEnSecciones238() {
        val numeros = Secciones238Core.secciones238
            .map { it.numero }
        // Todas las Funciones de señales (menos
        // Secciones 043, que es esta pantalla y ya
        // está en la barra inferior).
        listOf("005", "017", "018", "019", "020",
            "023", "024", "025", "026", "027", "028",
            "029", "030", "031", "032", "042", "044",
            "049", "050").forEach {
            assertTrue("falta $it", it in numeros) }
        // Las que ya estaban en Secciones siguen.
        listOf("006", "013", "041").forEach {
            assertTrue("falta $it", it in numeros) }
    }

    @Test fun sinRepetidasNiBarraInferior238() {
        val lista = Secciones238Core.secciones238
        assertEquals(lista.size,
            lista.map { it.numero }.distinct().size)
        assertEquals(lista.size,
            lista.map { it.titulo }.distinct().size)
        // Mercado, Inicio, Noticias, Secciones y
        // Ajustes ya están en la barra inferior.
        listOf("003", "001", "010", "043", "038")
            .forEach { n ->
                assertFalse(n, lista.any {
                    it.numero == n }) }
        assertFalse(lista.any {
            it.titulo == "MERCADO" })
        // Repetidas complementadas, una sola.
        val oportunidad = lista.single {
            it.numero == "027" }
        assertEquals("OPORTUNIDADES",
            oportunidad.titulo)
        assertTrue(oportunidad.subtitulo
            .contains("INVALIDACIÓN"))
        assertEquals(1, lista.count {
            it.numero == "049" })
        assertEquals(1, lista.count {
            it.numero == "005" })
    }

    @Test fun ordenAlfabetico238() {
        fun clave(t: String) = Normalizer.normalize(
            t, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "").uppercase()
        val titulos = Secciones238Core.secciones238
            .map { clave(it.titulo) }
        assertEquals(titulos.sorted(), titulos)
        assertEquals("ACIERTO", titulos.first()
            .take(7))
    }

    @Test fun miedoCodiciaAjuste238() {
        // Día bajista como la captura: base
        // alternative.me 19 debe bajar hacia el
        // intradía, no quedarse en ajuste +0.
        val variaciones = List(70) { -1.5 } +
            List(30) { 0.5 }
        val serie = (0..20).map { 100.0 - it * 0.08 }
        val ajuste = MiedoCodiciaVivo236.ajuste(
            variaciones, serie)
        assertTrue("ajuste $ajuste", ajuste <= -4)
        val vivo = MiedoCodiciaVivo236.vivo(
            MiedoCodicia(19, "Miedo extremo", 10,
                0L, 0L), variaciones, serie, 1000L)
        assertTrue(vivo.valor in 10..15)
        assertEquals(19, vivo.baseOficial236)
        assertEquals(ajuste, vivo.ajusteVivo236)
        // Sin datos no se inventa ajuste.
        assertEquals(0, MiedoCodiciaVivo236.ajuste(
            emptyList(), emptyList()))
    }

    @Test fun fluidez238() {
        val main = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt")
        assertTrue(main.contains("velasPendientes238"))
        assertTrue(main.contains("delay(1_000L)"))
        val auto = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "trading/AutoTradingUi.kt")
        assertTrue(auto.contains("delay(1_200L)"))
        assertTrue(auto.contains(
            "remember(e.simbolo, serie)"))
    }

    @Test fun simuladorSoloEnSecciones238() {
        val auto = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "trading/AutoTradingUi.kt")
        assertFalse(auto.contains("Simulacion215("))
        assertTrue(auto.contains("nav.ir(\"028\")"))
        val secundarias = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "pantallas/PantallasSecundarias.kt")
        assertTrue(secundarias.contains(
            "Simulacion215(estadoTrading238"))
        assertTrue(secundarias.contains(
            "SIMULADOR · SIN DINERO REAL"))
        assertEquals(1,
            Secciones238Core.secciones238.count {
                it.numero == "028" })
    }

    @Test fun iaNoticiasTodas238() {
        val main = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt")
        // Todas las IA de Ajustes e integrada.
        assertTrue(main.contains(
            "modelosDisponibles(appRef)"))
        assertTrue(main.contains("take(24)"))
        assertTrue(main.contains("proveedores238"))
        assertTrue(main.contains("hayLocal238"))
        assertTrue(main.contains(
            "FREELLMAPI / INTEGRADA"))
    }

    @Test fun cableado238() {
        val secciones = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "pantallas/SeccionesUi.kt")
        assertTrue(secciones.contains(
            "Secciones239Core.secciones239"))
        assertTrue(secciones.contains(
            "BotonSeccion52"))
        assertTrue(secciones.contains(
            "verticalScroll"))
        val principales = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "pantallas/PantallasPrincipales.kt")
        // Funciones de señales ya no en Señales.
        assertFalse(principales.contains(
            "Submenu46(\"005\""))
        // Miedo/codicia horizontal completo.
        assertTrue(principales.contains(
            "\"AYER \${miedo.valorAyer}\""))
        assertTrue(principales.contains(
            "textos horizontales"))
    }
}
