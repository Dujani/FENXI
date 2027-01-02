// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.MiedoCodicia
import com.dujani.fenxi.graficas.MiedoCodiciaVivo236
import com.dujani.fenxi.noticias.Expediente
import com.dujani.fenxi.noticias.Fase217NoticiasCore
import com.dujani.fenxi.noticias.NoticiasUniversalesCore
import com.dujani.fenxi.nucleo.NewsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 236: IA en Noticias usada de verdad
 *  (causa raiz: respuesta recortada a 80
 *  caracteres antes del parser), titulares y
 *  resumen en el idioma de Ajustes, icono
 *  oficial de Bitcoin (no la G de Grayscale que
 *  devolvia Parqet) y fluidez sin traba. */
class Fase236Test {
    private fun noticia(n: Int) = NewsItem(
        "Titular $n", "https://ejemplo/$n", "Fuente",
        "ES", "Mercado", 0L, "")

    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version236() {
        assertEquals("1.14.19-fase255",
            VersionActual.NOMBRE)
        assertEquals(256, VersionActual.CODIGO)
    }

    @Test fun respuestaCaptura236() {
        // Respuesta de la captura: razonamiento en
        // ingles y clasificacion despues, en
        // vinetas, tabla y vocabulario amplio.
        val texto = "We need answer classification " +
            "for each news item. Let's think " +
            "carefully about sentiment and impact " +
            "for every headline before answering.\n" +
            "- 1. BTC - crypto - positively - " +
            "high impact\n" +
            "| 2 | NVDA | technology | negative | " +
            "moderate |\n" +
            "3. MERCADO - macro - neutral - low"
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(texto,
                listOf(noticia(1), noticia(2),
                    noticia(3)))
        assertEquals(3, mapa.size)
        assertTrue(mapa["https://ejemplo/1"]!!
            .contains("POSITIVO"))
        assertTrue(mapa["https://ejemplo/2"]!!
            .contains("MEDIO"))
        assertFalse(mapa.values.any {
            it.contains("Let's think") })
    }

    @Test fun listaSinNumerar236() {
        val texto = "BTC positivo alto\n" +
            "NVDA negativo medio"
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(texto,
                listOf(noticia(1), noticia(2)))
        assertEquals(2, mapa.size)
    }

    @Test fun sinRecorte80EnInferencia236() {
        val repos = fuente(
            "src/main/java/com/dujani/fenxi/ia/" +
                "RepositoriosIa.kt")
        assertTrue(repos.contains(
            "extraerTextoCompleto236"))
        assertFalse(repos.contains(
            "extraerTexto58(texto)"))
        val admin = fuente(
            "src/main/java/com/dujani/fenxi/ia/" +
                "AdministradoresIa.kt")
        assertTrue(admin.contains(
            "reasoning_content"))
        assertTrue(admin.contains("<think>"))
    }

    @Test fun cadenaIaNoticias236() {
        val main = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt")
        assertTrue(main.contains(
            "inferirCandidato223"))
        assertTrue(main.contains("analizarOnline"))
        assertTrue(main.contains("analizarNube"))
        assertTrue(main.contains(
            "reintentoTraduccion236"))
        // Fase 238: lote de un segundo.
        assertTrue(main.contains("delay(1_000L)"))
        assertTrue(main.contains("Fluidez236"))
    }

    @Test fun iconoBitcoinOficial236() {
        val iconos = fuente(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "IconosOriginales.kt")
        // Cripto: CoinCap primero; Parqet devolvia
        // la G de Grayscale para BTC (verificado
        // en vivo 2026-12-31) y la cache vieja
        // iconos227 la guardaba.
        assertTrue(iconos.contains(
            "listOf(coincap, fmp, parqet)"))
        assertTrue(iconos.contains("iconos255"))
        assertTrue(iconos.contains(
            "\"BITCOIN\" to \"BTC\""))
    }

    @Test fun resumenExtensoTraducido236() {
        val item = NewsItem(
            "Trump doubles copper tariffs",
            "https://ejemplo/9", "CoinDesk", "EN",
            "Mercado", 0L,
            "The president announced new tariffs " +
                "on copper imports affecting " +
                "markets worldwide today.",
            tituloTraducido =
                "Trump duplica los aranceles " +
                    "al cobre",
            resumenTraducido =
                "El presidente anuncio nuevos " +
                    "aranceles a las importaciones " +
                    "de cobre que afectan a los " +
                    "mercados de todo el mundo hoy.",
            estadoTraduccion = "TRADUCIDO")
        val e = Expediente(
            id = "x", titulo = item.titulo,
            items = listOf(item),
            estado = com.dujani.fenxi.noticias
                .EstadoVerificacion.CONFIRMADA,
            motivoEstado = "prueba",
            activos = emptyList(),
            entidades = emptyList(), tono = "NEUTRO",
            contradicciones = emptyList(),
            republicada = false,
            categorias = listOf("Mercado"),
            primeraVistaEn = 0L,
            ultimaPublicacionEn = 0L,
            transiciones = emptyList())
        val resumen = NoticiasUniversalesCore
            .resumenExtenso(e)
        assertTrue(resumen.contains(
            "Trump duplica los aranceles"))
        assertFalse(resumen.contains(
            "doubles copper tariffs"))
        assertFalse(resumen.contains(
            "announced new tariffs"))
    }

    @Test fun miedoCodiciaVivoCadaMinuto236() {
        // Base oficial alternative.me 19 (captura
        // FENXI) y ayer 10; con mercado en rojo el
        // vivo baja como el de Binance 15 a 14,
        // mismo dato para aguja/numero/etiqueta.
        val base = MiedoCodicia(19, "Miedo extremo",
            10, 0L, 0L)
        val rojo = MiedoCodiciaVivo236.vivo(base,
            listOf(-2.0, -1.0, -3.0, 0.5),
            listOf(100.0, 99.0, 98.0, 97.0), 1234L)
        assertTrue(rojo.valor < 19)
        assertEquals(19, rojo.baseOficial236)
        assertEquals(10, rojo.valorAyer)
        assertEquals(1234L, rojo.datoEn)
        val verde = MiedoCodiciaVivo236.vivo(base,
            listOf(2.0, 1.0, 3.0, 0.5),
            listOf(97.0, 98.0, 99.0, 100.0), 1234L)
        assertTrue(verde.valor > rojo.valor)
        val main = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "MainActivity.kt")
        assertTrue(main.contains("delay(60_000L)"))
        assertTrue(main.contains("MiedoCodiciaVivo236"))
    }

    @Test fun cargaPesadaParser236() {
        // 12 noticias con razonamiento largo: el
        // parser rescata las 12 sin trabarse.
        val noticias = (1..12).map { noticia(it) }
        val texto = buildString {
            append("Reasoning ".repeat(200))
            append("\n")
            for (n in 1..12)
                append("$n|BTC|CRIPTO|POSITIVO|ALTO\n")
        }
        val inicio = System.nanoTime()
        val mapa = Fase217NoticiasCore
            .leerClasificacion217(texto, noticias)
        val ms = (System.nanoTime() - inicio) /
            1_000_000
        assertEquals(12, mapa.size)
        assertTrue("parser lento: $ms ms", ms < 2000)
    }
}
