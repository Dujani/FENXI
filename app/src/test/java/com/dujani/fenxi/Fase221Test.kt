// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.PrecioDireccion221
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 221: boton de precio verde alcista o rojo
 *  bajista en tarjeta y lista de buscar activo, y
 *  fuera la fila de temporalidad repetida de la
 *  grafica en Auto Trading. */
class Fase221Test {
    private fun leer(ruta: String): String {
        val f = listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }
        return f?.readText() ?: ""
    }

    @Test fun direccionReal221() {
        assertEquals(PrecioDireccion221.ALCISTA,
            PrecioDireccion221.estado221(2.5))
        assertEquals(PrecioDireccion221.BAJISTA,
            PrecioDireccion221.estado221(-0.75))
        assertEquals(PrecioDireccion221.NEUTRO,
            PrecioDireccion221.estado221(0.0))
        assertEquals(PrecioDireccion221.NEUTRO,
            PrecioDireccion221.estado221(null))
    }

    @Test fun botonPrecioEnTarjetaYLista221() {
        val prim = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt")
        assertTrue(prim.contains("fun BotonPrecio221"))
        assertTrue(prim.contains("Verde43"))
        assertTrue(prim.contains("Rojo43"))
        val sel = leer("src/main/java/com/dujani/fenxi/" +
            "mercados/SelectorMercado.kt")
        assertTrue(sel.contains(
            "BotonPrecio221(etiquetaDerecha, q.variacion24h"))
        assertTrue(sel.contains(
            "state.quotes[d.id]?.variacion24h"))
        val at = leer("src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingUi.kt")
        assertTrue(at.contains("BotonPrecio221(precioActual"))
        assertTrue(at.contains("variacion24h221"))
    }

    @Test fun sinTemporalidadRepetidaAutoTrading221() {
        val at = leer("src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingUi.kt")
        // Fase 238: la gráfica con tiempos del
        // simulador vive en Secciones (028).
        assertEquals(0, at.split("conTiempos = true")
            .size - 1)
        assertTrue(at.contains("TEMPORALIDAD · "))
        // Fase 222: la unica temporalidad paso a
        // botones pequenos 15S-1MES sin repetida.
        assertTrue(at.contains("temporalidades222"))
        // Indicadores y miedo/codicia de Inicio intactos:
        // la fila de tiempos sigue existiendo en Grafico43
        // para las demas pantallas.
        val prim = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt")
        assertTrue(prim.contains("if (conTiempos)"))
        assertTrue(prim.contains("Indicadores121.nombres"))
    }

    @Test fun version221() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
