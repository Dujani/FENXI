// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.mercados.MercadosUnificados248
import com.dujani.fenxi.radar.Anomalias252Core
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 252: solo Anomalias, botoncitos 30 % mas
 *  anchos, 200 visibles rotando cada 5 segundos por
 *  todos los mercados listados (814) envolviendo al
 *  final, y fuera los grados 0, 90 y 270. */
class Fase252Test {
    private fun fuente(ruta: String) =
        listOf(File(ruta), File("app/$ruta"))
            .first { it.exists() }.readText()

    @Test fun version252() {
        assertEquals("1.14.17-fase253",
            VersionActual.NOMBRE)
        assertEquals(254, VersionActual.CODIGO)
    }

    @Test fun ancho30PorCiento252() {
        assertEquals(200,
            Anomalias252Core.BOTONES_VISIBLES252)
        assertEquals(5_000L,
            Anomalias252Core.ROTACION_MS252)
        assertEquals(1.3f,
            Anomalias252Core.FACTOR_ANCHO252, 0.001f)
        assertEquals(41.6f,
            Anomalias252Core.ANCHO_DP252, 0.01f)
    }

    @Test fun cicloCompleto814SinHueco252() {
        val pool = Anomalias252Core.pool252()
        assertEquals(814, pool.size)
        assertEquals(
            MercadosUnificados248.entradas.size,
            pool.size)
        assertEquals(10,
            MercadosUnificados248.mercados.size)
        val desplazamientos =
            Anomalias252Core.desplazamientosCiclo252(
                pool.size)
        assertEquals(listOf(0, 200, 400, 600, 800),
            desplazamientos)
        val vistos = mutableSetOf<String>()
        desplazamientos.forEach { d ->
            val ventana =
                Anomalias252Core.ventana252(pool, d)
            // Siempre 200, tambien al envolver.
            assertEquals(200, ventana.size)
            assertEquals(200,
                ventana.map { it.id }.distinct().size)
            vistos += ventana.map { it.id }
        }
        // Todos los listados pasan por el panel.
        assertEquals(pool.map { it.id }.toSet(), vistos)
        // La ventana de 800 envuelve al principio.
        val ultima = Anomalias252Core.ventana252(pool, 800)
        assertEquals(pool[800].id, ultima.first().id)
        assertEquals(pool[13].id, ultima[27].id)
        assertEquals(pool[185].id, ultima.last().id)
    }

    @Test fun soloAnomaliasYGradosFuera252() {
        val prin = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        // Solo la llamada de Anomalias (P020) activa
        // el modo 252; Radar y Contagio no.
        assertEquals(1, prin.split("anomalias252 = true")
            .size - 1)
        assertTrue(prin.contains(
            "alTocarActivo252 = { def -> " +
                "nav.abrirActivo(def) }"))
        // Aviso sin anomalias conservado.
        assertTrue(prin.contains(
            "SIN ANOMALÍAS SOBRE EL UMBRAL Z"))
        val prim = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertTrue(prim.contains("anomalias252"))
        assertTrue(prim.contains(
            "Anomalias252Core.ANCHO_DP252.dp"))
        assertTrue(prim.contains(
            "Anomalias252Core.ROTACION_MS252"))
        // En Anomalias la lista de grados dibujada
        // ya no trae 0, 90 ni 270.
        val bloque = prim.substringAfter(
            "Fase 252: en Anomalias fuera")
            .substringBefore(".forEach { (txt, p) ->")
        val parteAnomalias = bloque
            .substringBefore("else listOf")
        assertFalse(parteAnomalias.contains("\"0°\""))
        assertFalse(parteAnomalias.contains("\"90°\""))
        assertFalse(parteAnomalias.contains("\"270°\""))
    }
}
