// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.marcaOficial50
import com.dujani.fenxi.mercados.ItemCatalogo
import com.dujani.fenxi.mercados.Mercados54
import com.dujani.fenxi.mercados.MercadosUnificados248
import com.dujani.fenxi.mercados.Nivel248
import com.dujani.fenxi.nucleo.Categoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase248Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version248() {
        assertEquals("1.14.12-fase248", VersionActual.NOMBRE)
        assertEquals(249, VersionActual.CODIGO)
    }

    @Test fun diezMercadosSoloListados248() {
        assertEquals(10, Mercados54.lista.size)
        assertEquals(814, MercadosUnificados248.entradas.size)
        assertEquals(814, Mercados54.todos.size)
        assertEquals(
            listOf("CRIPTO", "ACCIONES", "FOREX",
                "MATERIAS PRIMAS", "INDICES", "BONOS", "ETF",
                "DERIVADOS", "REITS", "MERCADO MONETARIO"),
            Mercados54.lista.map { it.titulo })
    }

    @Test fun cripto520PorPuestoYNivel248() {
        val cripto = MercadosUnificados248.cripto
        assertEquals(520, cripto.size)
        assertEquals((1..520).toList(),
            cripto.map { it.puesto })
        assertEquals(10, cripto.count {
            it.nivel == Nivel248.ULTRA })
        assertEquals(40, cripto.count {
            it.nivel == Nivel248.ALTO })
        assertEquals(150, cripto.count {
            it.nivel == Nivel248.MEDIO })
        assertEquals(320, cripto.count {
            it.nivel == Nivel248.BAJO })
        assertEquals("BTC", cripto.first().simbolo)
        assertEquals("SLVon", cripto.last().simbolo)
        assertEquals(1,
            MercadosUnificados248.puestoCripto248("BTC"))
        assertEquals(520,
            MercadosUnificados248.puestoCripto248("SLVon"))
    }

    @Test fun accionesSinNivelBajo248() {
        val acciones = MercadosUnificados248.acciones
        assertEquals(56, acciones.size)
        assertEquals(10, acciones.count {
            it.nivel == Nivel248.ULTRA })
        assertEquals(20, acciones.count {
            it.nivel == Nivel248.ALTO })
        assertEquals(26, acciones.count {
            it.nivel == Nivel248.MEDIO })
        assertEquals(0, acciones.count {
            it.nivel == Nivel248.BAJO })
        // Small caps / no listadas fuera, sin excepcion.
        assertFalse(MercadosUnificados248
            .esListado248("QCOM"))
        assertFalse(MercadosUnificados248
            .esListado248("PLTR"))
        assertTrue(MercadosUnificados248
            .esListado248("NVDA"))
    }

    @Test fun filtroCatalogoSoloListados248() {
        fun item(simbolo: String, cat: Categoria) =
            ItemCatalogo("x:$simbolo", simbolo, simbolo,
                null, null, null, null, null,
                "Fuente", simbolo, cat)
        val filtrados = MercadosUnificados248
            .filtrarCatalogo248(listOf(
                item("BTC", Categoria.CRIPTO),
                item("NOEXISTE248", Categoria.CRIPTO),
                item("AAPL", Categoria.ACCIONES),
                item("QCOM", Categoria.ACCIONES)))
        assertEquals(listOf("BTC", "AAPL"),
            filtrados.map { it.simbolo })
    }

    @Test fun iconosOficiales248() {
        // Cripto: asset del ZIP por puesto.
        val iconos = fuente(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "IconosOriginales.kt")
        assertTrue(iconos.contains("iconos248/cripto/"))
        assertTrue(iconos.contains("puestoCripto248"))
        // Todos los listados con marca oficial.
        Mercados54.todos.forEach { def ->
            assertTrue(def.simbolo,
                marcaOficial50(def.simbolo).oficial)
        }
        // Assets 1..520 presentes en el repo.
        val dir = listOf(
            File("src/main/assets/iconos248/cripto"),
            File("app/src/main/assets/iconos248/cripto"))
            .first { it.exists() }
        assertEquals(520,
            dir.listFiles { f -> f.name.endsWith(".png") }
                ?.size)
    }

    @Test fun motorOcultoPeroInterno248() {
        val ui = fuente(
            "src/main/java/com/dujani/fenxi/apis/" +
                "MotorReverse247Ui.kt")
        // Oculto de la vista, escaneo interno vivo.
        assertTrue(ui.contains("OCULTOS"))
        assertTrue(ui.contains("resumen247()"))
        assertFalse(ui.contains("PlacaAncha43 {"))
        assertFalse(ui.contains("DESCUBRIR API ·"))
    }

    @Test fun iaNoticiasUsaDisponibles248() {
        val ia = fuente(
            "src/main/java/com/dujani/fenxi/ia/" +
                "RepositoriosIa.kt")
        assertTrue(ia.contains("disponibles248"))
        assertTrue(ia.contains("modelosDisponibles(ctx)"))
        val adm = fuente(
            "src/main/java/com/dujani/fenxi/ia/" +
                "AdministradoresIa.kt")
        assertTrue(adm.contains("elegidosTodos(ctx, repo.id)"))
    }

    @Test fun miedoCalibrado248() {
        val propio = fuente(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "MiedoPropio.kt")
        assertTrue(propio.contains("base248"))
        assertTrue(propio.contains("ajuste242"))
        assertTrue(propio.contains("Liquidaciones"))
        val ui = fuente(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt")
        assertTrue(ui.contains("BASE ALTERNATIVE.ME"))
    }

    @Test fun filtroEnRed248() {
        val red = fuente(
            "src/main/java/com/dujani/fenxi/datos/" +
                "RedDescargas.kt")
        assertTrue(red.split("filtrarCatalogo248").size >= 6)
    }
}
