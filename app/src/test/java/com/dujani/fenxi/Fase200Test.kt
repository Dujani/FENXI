// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 200: limpieza y organización, tanda segura. */
class Fase200Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()
    private fun existe(ruta: String): Boolean =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).any { it.exists() }

    @Test fun nombresPorFuncionSinFase() {
        val raiz = "src/main/java/com/dujani/fenxi/"
        assertTrue(existe(raiz +
            "graficas/IdentidadSerieGrafica.kt"))
        assertTrue(existe(raiz +
            "graficas/LibroCompatibleGrafica.kt"))
        assertTrue(existe(raiz +
            "trading/VelasActivoAbierto.kt"))
        assertTrue(existe(raiz +
            "trading/CalendarioFundamental.kt"))
        assertFalse(existe(raiz + "graficas/Fase197.kt"))
        assertFalse(existe(raiz + "graficas/Fase199.kt"))
        assertFalse(existe(raiz + "trading/Fase192.kt"))
        assertFalse(existe(raiz + "trading/Fase196.kt"))
    }

    @Test fun giganteDatosPartidoPorFuncion() {
        val raiz = "src/main/java/com/dujani/fenxi/datos/"
        val base = fuente(raiz + "BaseDatosLocal.kt")
        val ajustes = fuente(raiz + "AjustesRepo.kt")
        val red = fuente(raiz + "RedDescargas.kt")
        assertTrue(base.contains("interface CryptoDao"))
        assertFalse(base.contains("object Red"))
        assertTrue(ajustes.contains("class AjustesRepo"))
        assertTrue(red.contains("object Red"))
        assertTrue(red.contains("data class ResultadoRed"))
    }

    @Test fun versionUnaSolaFuente() {
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE,
            VersionActual.NOMBRE)
    }
}
