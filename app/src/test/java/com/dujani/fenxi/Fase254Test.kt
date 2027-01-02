// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.diseno.marcaOficial50
import com.dujani.fenxi.mercados.Mercados54
import com.dujani.fenxi.mercados.MercadosUnificados248
import com.dujani.fenxi.mercados.Nivel248
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 254: GRAM puesto 32 y NOT puesto 437
 *  verificados; DOGS, HMSTR, CATI, STON y tsTON
 *  del ecosistema Telegram/TON anadidos puestos
 *  521 a 525 con icono oficial y precio real. */
class Fase254Test {
    private fun fuente(ruta: String) =
        listOf(File(ruta), File("app/$ruta"))
            .first { it.exists() }.readText()

    @Test fun version254() {
        assertEquals("1.14.18-fase254",
            VersionActual.NOMBRE)
        assertEquals(255, VersionActual.CODIGO)
    }

    @Test fun gram32YNot437SinTonDuplicado254() {
        val cripto = MercadosUnificados248.cripto
        val gram = cripto.first { it.simbolo == "GRAM" }
        assertEquals(32, gram.puesto)
        assertEquals(Nivel248.ALTO, gram.nivel)
        assertEquals("GRAM-USD", gram.claveFuente)
        val not = cripto.first { it.simbolo == "NOT" }
        assertEquals(437, not.puesto)
        assertEquals(Nivel248.BAJO, not.nivel)
        assertEquals("NOT-USD", not.claveFuente)
        // El simbolo viejo TON no aparece duplicado.
        assertTrue(cripto.none {
            it.simbolo.equals("TON", true) })
        assertEquals(32, MercadosUnificados248
            .puestoCripto248("GRAM"))
        assertEquals(437, MercadosUnificados248
            .puestoCripto248("NOT"))
    }

    @Test fun tokensTelegram521a525254() {
        val esperados = listOf(
            Triple("DOGS", 521, "DOGS-USD"),
            Triple("HMSTR", 522, "HMSTR-USD"),
            Triple("CATI", 523, "CATI-USD"),
            Triple("STON", 524, "STON-USD"),
            Triple("tsTON", 525, "TSTON-USD"))
        esperados.forEach { (simbolo, puesto, clave) ->
            val e = MercadosUnificados248.cripto
                .first { it.simbolo == simbolo }
            assertEquals(puesto, e.puesto)
            assertEquals(Nivel248.BAJO, e.nivel)
            assertEquals(clave, e.claveFuente)
            assertEquals(puesto, MercadosUnificados248
                .puestoCripto248(simbolo))
            assertTrue(MercadosUnificados248
                .esListado248(simbolo))
            assertTrue(marcaOficial50(simbolo).oficial)
            // Icono oficial en assets por puesto.
            val icono = listOf(
                File("src/main/assets/iconos248/" +
                    "cripto/$puesto.png"),
                File("app/src/main/assets/iconos248/" +
                    "cripto/$puesto.png"))
                .firstOrNull { it.exists() }
            assertNotNull(simbolo, icono)
            assertTrue(icono!!.length() > 0)
        }
        // Decimales para precios diminutos reales.
        val defs = Mercados54.todos
            .associateBy { it.simbolo }
        assertEquals(8, defs.getValue("DOGS").decimales)
        assertEquals(8, defs.getValue("HMSTR").decimales)
        assertEquals(6, defs.getValue("NOT").decimales)
    }

    @Test fun conteos819Y525254() {
        assertEquals(819,
            MercadosUnificados248.entradas.size)
        assertEquals(819, Mercados54.todos.size)
        assertEquals(525,
            MercadosUnificados248.cripto.size)
        assertEquals(325, MercadosUnificados248.cripto
            .count { it.nivel == Nivel248.BAJO })
        assertEquals((1..525).toList(),
            MercadosUnificados248.cripto
                .map { it.puesto })
        // Ningun otro mercado fuera de lo autorizado.
        assertFalse(MercadosUnificados248
            .esListado248("MAJOR"))
        assertFalse(MercadosUnificados248
            .esListado248("PAWS"))
    }

    @Test fun precioRealIdExactoCoinGecko254() {
        val red = fuente("src/main/java/com/dujani/" +
            "fenxi/datos/RedDescargas.kt")
        // Id exacto, no busqueda por simbolo homonimo.
        listOf("the-open-network", "notcoin", "dogs-2",
            "hamster-kombat", "catizen", "ston-2",
            "tonstakers").forEach {
            assertTrue(it, red.contains(it)) }
        assertTrue(red.contains("idExacto254"))
    }
}
