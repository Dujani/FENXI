// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.noticias.NoticiasImpacto92
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase186Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun noticiasImpacto22Arriba05Abajo() {
        // Captura de Dujani: 8-K impacto 0.5 arriba y
        // XBRL impacto 2.2 abajo. La lista mezclada
        // ordena de mayor a menor impacto vivo.
        val items = listOf(
            Triple("8k-nvda", 0.5, 100L),
            Triple("xbrl-nvda", 2.2, 90L),
            Triple("titular", 5.0, 80L),
            Triple("congreso", 2.2, 110L))
        val orden = NoticiasImpacto92
            .ordenarPorImpacto186(items,
                { it.second }, { it.third })
            .map { it.first }
        assertEquals(listOf("titular", "congreso",
            "xbrl-nvda", "8k-nvda"), orden)
    }

    @Test fun unaSolaListaMezcladaSinBandasNiBloques() {
        val pant = leer(
            "pantallas/PantallasPrincipales.kt")
        assertTrue(pant.contains("mezcladas186"))
        assertTrue(pant.contains(
            "ordenarPorImpacto186"))
        assertTrue(pant.contains("registrar186"))
        assertFalse(pant.contains("bandas172"))
        assertFalse(pant.contains("bandaOficial172"))
        val sec = leer("noticias/SecCongreso155.kt")
        assertTrue(sec.contains("TarjetaOficial186"))
        assertTrue(sec.contains("tarjetas8k186"))
        assertTrue(sec.contains("tarjetasXbrl186"))
        assertTrue(sec.contains("tarjetasCongreso186"))
    }

    @Test fun letrasHorizontalesAnchoCompleto() {
        // Detalle de familias: nombre y valor/motivo
        // en columna horizontal ancho completo, sin
        // aplastar el nombre a una letra por linea.
        val fam = leer("analisis/Familias157.kt")
        val iDetalle = fam.indexOf("voto.detalle.forEach")
        assertTrue(iDetalle >= 0)
        val bloque = fam.substring(iDetalle,
            iDetalle + 900)
        assertTrue(bloque.contains(
            "Column(Modifier.fillMaxWidth())"))
        assertFalse(bloque.contains("Row("))
        // Evidencias de fuentes externas igual.
        val alg = leer("analisis/Algoritmos31.kt")
        val iEv = alg.indexOf("informe.evidencias.forEach")
        assertTrue(iEv >= 0)
        val bloqueEv = alg.substring(iEv, iEv + 700)
        assertTrue(bloqueEv.contains(
            "Column(Modifier.fillMaxWidth())"))
        assertFalse(bloqueEv.contains("Row("))
    }

    @Test fun version186() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
