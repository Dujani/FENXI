// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.IdentidadSerieGrafica
import com.dujani.fenxi.graficas.GraficosVelas
import com.dujani.fenxi.graficas.Sincronia129
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Fase 197: video de Dujani 2026-12-26, BTC
 * $49,290.30 con MAX 24 H $22.08, MIN $20.69,
 * VWAP de 20 a 23 y velas aplastadas abajo.
 * Causa: en Yahoo se probaba el simbolo pelado
 * «BTC», un fondo cotizado NYSE Arca de unos
 * $21.92, y su respuesta ganaba la carrera de
 * fuentes en paralelo.
 */
class Fase197Test {

    private fun def(
        simbolo: String, categoria: Categoria,
        fuente: String, clave: String
    ) = AssetDef(
        simbolo.lowercase(), simbolo, simbolo,
        categoria, fuente, clave)

    private fun velas(vararg cierres: Double) =
        cierres.mapIndexed { i, c ->
            Vela(i * 900_000L, c, c * 1.01,
                c * 0.99, c, 100.0)
        }

    @Test fun simboloPeladoYahooCriptoProhibido() {
        // Bitcoin de Kraken: solo BTC-USD, nunca
        // BTC pelado ni la clave Kraken XXBTZUSD.
        assertEquals(listOf("BTC-USD"),
            IdentidadSerieGrafica.simbolosYahoo197(def(
                "BTC", Categoria.CRIPTO, "Kraken",
                "XXBTZUSD")))
        // Cripto del catalogo de diez mercados:
        // categoria ACCIONES pero clave BTC-USD.
        assertEquals(listOf("BTC-USD"),
            IdentidadSerieGrafica.simbolosYahoo197(def(
                "BTC", Categoria.ACCIONES,
                "Yahoo Finance", "BTC-USD")))
        // Cripto CoinGecko: nunca el id bitcoin
        // ni el simbolo pelado.
        assertEquals(listOf("PEPE-USD"),
            IdentidadSerieGrafica.simbolosYahoo197(def(
                "PEPE", Categoria.CRIPTO,
                "CoinGecko", "pepe")))
        for (s in listOf("ETH", "SOL", "XRP",
            "DOGE", "ADA", "LINK")) {
            val simbolos = IdentidadSerieGrafica.simbolosYahoo197(
                def(s, Categoria.CRIPTO, "Kraken",
                    s + "USD"))
            assertEquals(listOf("$s-USD"), simbolos)
            assertFalse(s in simbolos)
        }
    }

    @Test fun tradicionalSoloClaveOficial() {
        // Indice: solo ^IXIC, nunca NASDAQ pelado.
        assertEquals(listOf("^IXIC"),
            IdentidadSerieGrafica.simbolosYahoo197(def(
                "NASDAQ", Categoria.INDICES,
                "Yahoo Finance", "^IXIC")))
        // Oro: solo GC=F, nunca ORO pelado.
        assertEquals(listOf("GC=F"),
            IdentidadSerieGrafica.simbolosYahoo197(def(
                "ORO", Categoria.METALES,
                "Yahoo Finance", "GC=F")))
        // Accion con clave igual al simbolo: ese
        // si es su simbolo oficial Yahoo.
        assertEquals(listOf("NVDA"),
            IdentidadSerieGrafica.simbolosYahoo197(def(
                "NVDA", Categoria.ACCIONES,
                "Yahoo Finance", "NVDA")))
        // Sin clave no se adivina el pelado.
        assertTrue(IdentidadSerieGrafica.simbolosYahoo197(def(
            "ZZZZ", Categoria.ACCIONES,
            "Yahoo Finance", "")).isEmpty())
    }

    @Test fun serieDelFondoRechazadaPorEscala() {
        // El fallo del video: velas del fondo
        // BTC de Yahoo (20 a 23) frente al precio
        // real de Bitcoin $49,290.30.
        val fondo = velas(20.69, 21.40, 21.92,
            22.08, 21.95)
        assertFalse(IdentidadSerieGrafica.escalaCompatible197(
            fondo, 49_290.30))
        // La serie real de Bitcoin si pasa y su
        // MAX/MIN quedan en su escala.
        val bitcoin = velas(48_900.0, 49_100.0,
            49_290.30, 49_050.0)
        assertTrue(IdentidadSerieGrafica.escalaCompatible197(
            bitcoin, 49_290.30))
        assertTrue(bitcoin.maxOf { it.maximo } >
            49_000.0)
        assertTrue(bitcoin.minOf { it.minimo } >
            48_000.0)
        // Sin referencia no se rechaza por
        // escala; con menos de dos velas, no es
        // serie valida de grafica.
        assertTrue(IdentidadSerieGrafica.escalaCompatible197(
            bitcoin, null))
        assertFalse(IdentidadSerieGrafica.escalaCompatible197(
            velas(49_290.30), 49_290.30))
        assertFalse(IdentidadSerieGrafica.mismaEscala197(
            49_290.30, 21.92))
        assertTrue(IdentidadSerieGrafica.mismaEscala197(
            49_290.30, 48_900.0))
    }

    @Test fun precioVivoNoEstiraSerieAjena() {
        // Inyectar $49,290 en la serie del fondo
        // era lo que estiraba la escala y
        // aplastaba las velas; ya no se inyecta.
        val fondo = velas(20.69, 21.92, 22.08)
        val ahora = 3 * 900_000L + 1_000L
        assertEquals(fondo,
            GraficosVelas.actualizarEnCurso(
                fondo, 49_290.30, ahora, "15M"))
        // En la serie correcta el precio vivo si
        // mueve la vela activa.
        val bitcoin = velas(48_900.0, 49_100.0)
        val movida = GraficosVelas.actualizarEnCurso(
            bitcoin, 49_290.30, ahora, "15M")
        assertEquals(49_290.30,
            movida.last().cierre, 0.001)
    }

    @Test fun fusionNoConservaVelaEnvenenada() {
        val fondo = velas(20.69, 21.92, 22.08)
        val bitcoin = velas(48_900.0, 49_100.0,
            49_290.30)
        // Al llegar la descarga correcta manda
        // entera, sin mezclar la serie del fondo.
        assertEquals(bitcoin,
            Sincronia129.fusionarVelas(
                fondo, bitcoin))
        // Misma escala: la fusion de siempre.
        val fusion = Sincronia129.fusionarVelas(
            bitcoin, velas(49_000.0, 49_200.0,
                49_250.0))
        assertTrue(fusion.all {
            it.cierre > 48_000.0 })
    }

    @Test fun todasLasTemporalidadesConIdentidad() {
        // Las doce temporalidades existentes
        // descargan con la misma identidad
        // activo + temporalidad + escala, y el
        // estado de la grafica va con esa clave
        // para no encimar textos ni mezclar la
        // temporalidad anterior al cambiar.
        assertEquals(
            listOf("15S", "30S", "1M", "5M",
                "15M", "30M", "1H", "4H", "12H",
                "1D", "1S", "1MES"),
            GraficosVelas.temporalidades)
        fun leer(ruta: String) = File(
            "src/main/java/com/dujani/fenxi/$ruta")
            .readText()
        val datos = leer("datos/RedDescargas.kt")
        assertTrue(datos.contains("velas197:"))
        assertTrue(datos.contains(
            "escalaCompatible197"))
        assertTrue(datos.contains(
            "simbolosYahoo119(def)"))
        assertFalse(datos.contains(
            "simbolosYahoo119(def.simbolo"))
        val prim = leer(
            "diseno/PrimitivasPantallasUi.kt")
        assertTrue(prim.contains(
            "remember(def?.id, tiempo)"))
        assertTrue(prim.contains(
            "precioReferencia = precioActual"))
        val principales = leer(
            "pantallas/PantallasPrincipales.kt")
        assertTrue(principales.contains(
            "precioReferencia = q?.precio"))
    }

    @Test fun version197() {
        val gradle = File("build.gradle.kts")
            .readText()
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE))
    }
}
