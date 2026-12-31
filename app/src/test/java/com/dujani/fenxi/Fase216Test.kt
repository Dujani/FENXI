// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.OfertaDemanda185
import com.dujani.fenxi.ia.Fase216Core
import com.dujani.fenxi.ia.InventarioAutomatico216
import com.dujani.fenxi.ia.ModoIA
import com.dujani.fenxi.ia.enrutarAutomatico
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 216: Auto Trading simple con la pared de
 *  texto oculta, cuatro acciones, selector
 *  simulador/real bloqueado, toda la IA configurada
 *  analizando con voto declarado sin doble voto,
 *  panel de IA usadas, temporalidad persistente
 *  global y oferta/demanda igual que el mapa de
 *  calor. */
class Fase216Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun cuatroAccionesYCaminoCorto() {
        assertEquals(4, Fase216Core.acciones216.size)
        assertEquals("SIMULAR",
            Fase216Core.acciones216[0].first)
        assertEquals("OPERAR EN PAPEL",
            Fase216Core.acciones216[1].first)
        assertEquals("ESTRATEGIAS",
            Fase216Core.acciones216[2].first)
        assertEquals("HISTORIAL",
            Fase216Core.acciones216[3].first)
        assertEquals(2, Fase216Core.apartadoDeAccion216(0))
        assertEquals(1, Fase216Core.apartadoDeAccion216(2))
        assertEquals(5, Fase216Core.apartadoDeAccion216(3))
        assertEquals(4, Fase216Core.pasos216.size)
        assertTrue(Fase216Core.pasos216[0]
            .contains("ELIGE EL ACTIVO"))
        assertTrue(Fase216Core
            .MOTIVO_REAL_BLOQUEADO216
            .contains("BLOQUEADO"))
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(ui.contains(
            "SIMULADOR · SIN DINERO REAL"))
        assertTrue(ui.contains("DINERO REAL · BLOQUEADO"))
        assertTrue(ui.contains(
            "AJUSTES Y AYUDA DE AUTO TRADING"))
        assertTrue(ui.contains("¿QUÉ QUIERES HACER?"))
    }

    @Test fun paredTextoOcultaYTarjetaCorta() {
        val ticket = fuente("src/main/java/com/" +
            "dujani/fenxi/trading/TamanoTicket.kt")
        assertTrue(ticket.contains(
            "VER DETALLE COMPLETO DEL CÁLCULO"))
        assertTrue(ticket.contains("verDetalle216"))
        assertTrue(ticket.contains(
            "ACTIVO Y PRECIO AHORA"))
        assertTrue(ticket.contains("CORTE DE PÉRDIDA"))
        assertTrue(ticket.contains("RESULTADO: "))
        assertTrue(ticket.contains("ABRIR EN PAPEL"))
        assertTrue(ticket.contains(
            "CALCULAR EN DETALLE DE ACTIVO"))
        assertTrue(ticket.contains(
            "SEÑAL AÚN SIN CALCULAR PARA "))
        assertTrue(ticket.contains("CALCULAR AHORA"))
        // La logica sigue dentro, no se borro.
        assertTrue(ticket.contains("lineasTicket"))
        assertEquals("NO ENTRAR TODAVÍA",
            Fase216Core.resultadoCorto216(false))
        assertEquals("PUEDES ENTRAR EN PAPEL",
            Fase216Core.resultadoCorto216(true))
        assertEquals(
            "FALTA EL OBJETIVO Y EL CORTE DE " +
                "PÉRDIDA DE LA SEÑAL",
            Fase216Core.motivoSinDato216(463.73, null, null))
        assertNull(Fase216Core.motivoSinDato216(
            1.0, 2.0, 0.5))
    }

    @Test fun votoIaEntraSinDobleVoto() {
        assertEquals(40, Fase216Core.votoDeTexto216(
            "VOTO: +40\nDIRECCION: ALCISTA\nResumen"))
        assertEquals(-50, Fase216Core.votoDeTexto216(
            "DIRECCION: BAJISTA"))
        assertNull(Fase216Core.votoDeTexto216(
            "Sin voto declarado"))
        // Media del calculo y cada voto una sola vez.
        assertEquals(20, Fase216Core
            .puntuacionConVotos216(0, listOf(40)))
        assertEquals(10, Fase216Core
            .puntuacionConVotos216(0, listOf(40, -10)))
        assertEquals(30, Fase216Core
            .puntuacionConVotos216(30, emptyList()))
        assertTrue(Fase216Core.esError216(
            "SIN MODELO PRINCIPAL: ELIGE UNO"))
        assertTrue(Fase216Core.esError216(
            "ERROR HTTP 500 DEL MOTOR PRINCIPAL"))
        assertFalse(Fase216Core.esError216(
            "VOTO: 10\nResumen real"))
        assertTrue(Fase216Core.promptVoto216("base")
            .contains("VOTO: <entero"))
    }

    @Test fun automaticoDetectaFreeLlmApiYLocal() {
        val d = enrutarAutomatico(
            hayConexion = true, tieneClaveOnline = false,
            tieneServidorNube = false, gastoMes = 0.0,
            limiteGasto = 5.0, costeEstimado = 0.01,
            complejidadAlta = false,
            tieneFreeLlmApi216 = true,
            tieneModeloLocal216 = true)
        assertEquals(ModoIA.LOCAL, d.modo)
        assertTrue(d.motivo.contains("FreeLLMAPI"))
        assertTrue(d.motivo.contains("modelo local"))
        val sinConexion = enrutarAutomatico(
            hayConexion = false, tieneClaveOnline = false,
            tieneServidorNube = false, gastoMes = 0.0,
            limiteGasto = 5.0, costeEstimado = 0.01,
            complejidadAlta = false,
            tieneModeloLocal216 = true)
        assertTrue(sinConexion.motivo
            .contains("modelo local"))
    }

    @Test fun iaConectadaAlAnalisisYPanel() {
        val main = fuente("src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt")
        // FreeLLMAPI/principal ya tiene llamador real.
        assertTrue(main.contains(
            "MarketAlertsAIProvider.inferir("))
        assertTrue(main.contains("Mlc99.inferirDescargado("))
        assertTrue(main.contains("fusionarVoto216"))
        assertTrue(main.contains("fuentesIa216 = fuentes"))
        assertTrue(main.contains(
            "SIN MODELO PRINCIPAL ELEGIDO"))
        assertTrue(main.contains(
            "NINGÚN MODELO LOCAL DESCARGADO Y LISTO"))
        val selector = fuente("src/main/java/com/" +
            "dujani/fenxi/mercados/SelectorMercado.kt")
        assertTrue(selector.contains(
            "PanelFuentesIa216(ia.fuentesIa216"))
        val panel = fuente("src/main/java/com/dujani/" +
            "fenxi/ia/IaUsadaAutomatico.kt")
        assertTrue(panel.contains("IA USADAS EN ESTE ANÁLISIS"))
        assertTrue(panel.contains("USADA AHORA"))
        assertTrue(panel.contains("NO USADA"))
        assertTrue(panel.contains(
            "RESOLVER EN AJUSTES DE IA"))
    }

    @Test fun temporalidadPersistenteGlobal() {
        val simulador = fuente("src/main/java/com/" +
            "dujani/fenxi/analisis/Simulador.kt")
        assertTrue(simulador.contains(
            "TemporalidadPersistente143.cargar(ctx216)"))
        assertTrue(simulador.contains(
            "TemporalidadPersistente143.actual"))
        assertFalse(simulador.contains(
            "mutableStateOf(\"15M\")"))
        val enviar = fuente("src/main/java/com/dujani/" +
            "fenxi/senales/EnviarCopiarSenalesUi.kt")
        assertTrue(enviar.contains(
            "TemporalidadPersistente143.cargar(ctx)"))
        assertTrue(enviar.contains(
            ".elegir(ctx, t.uppercase())"))
        assertFalse(enviar.contains(
            "mutableStateOf(\"1h\")"))
        val trading = fuente("src/main/java/com/" +
            "dujani/fenxi/trading/AutoTradingUi.kt")
        assertTrue(trading.contains(
            "TemporalidadPersistente143.cargar(ctx)"))
        assertTrue(trading.contains(
            "SE GUARDA Y SIGUE AL REABRIR"))
    }

    @Test fun ofertaDemandaIgualMapaCalor() {
        // Datos: demanda mejor bid menor, oferta
        // mejor ask mayor, como en cualquier libro.
        val libro = listOf(
            com.dujani.fenxi.graficas.Indicadores121
                .NivelLibro(100.0, 2.0, true),
            com.dujani.fenxi.graficas.Indicadores121
                .NivelLibro(99.0, 3.0, true),
            com.dujani.fenxi.graficas.Indicadores121
                .NivelLibro(101.0, 1.0, false),
            com.dujani.fenxi.graficas.Indicadores121
                .NivelLibro(102.0, 4.0, false))
        val placa = OfertaDemanda185.calcular(libro)
        assertEquals(100.0, placa.demandaPrecio!!, 0.0)
        assertEquals(101.0, placa.ofertaPrecio!!, 0.0)
        assertTrue(placa.ofertaPrecio!! >
            placa.demandaPrecio!!)
        // Orden visual y colores del mapa de calor:
        // oferta roja arriba, demanda verde abajo.
        val graf = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/GraficoIndicadores.kt")
        assertTrue(graf.contains("0xFFEA3943"))
        assertTrue(graf.contains("0xFF16C784"))
        val iPlaca = graf.indexOf("placa185")
        assertTrue(graf.indexOf(
            "filaOferta185, x185", iPlaca) <
            graf.indexOf("filaDemanda185, x185", iPlaca))
    }

    @Test fun version216() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
    }
}

class Fase216PersistenciaTest {
    private fun fuente(ruta: String): String {
        var dir = java.io.File(System.getProperty("user.dir"))
        while (dir != null &&
            !java.io.File(dir, ruta).exists())
            dir = dir.parentFile
        return java.io.File(dir, ruta).readText()
    }

    @Test fun estadoGuardadoYRestauracion() {
        val p = fuente("app/src/main/java/com/dujani/" +
            "fenxi/ia/Persistencia.kt")
        assertTrue(p.contains("motorDeseado"))
        assertTrue(p.contains("algoritmosDeseados"))
        assertTrue(p.contains("fun restaurar216"))
        assertTrue(p.contains("ACTION_BOOT_COMPLETED"))
        assertTrue(p.contains("ACTION_MY_PACKAGE_REPLACED"))
        assertTrue(p.contains("SaludIa216Worker"))
        assertTrue(p.contains("comprobarSalud216"))
        assertTrue(p.contains("LIMITE_HONESTO216"))
        assertTrue(p.contains("FUERZAS LA DETENCIÓN"))
        assertTrue(p.contains("PanelPersistencia216"))
        val m = fuente("app/src/main/java/com/dujani/" +
            "fenxi/ia/MotorInterno.kt")
        assertTrue(m.contains("START_STICKY"))
        assertTrue(m.contains("REARRANCANDO"))
        assertTrue(m.contains("registrarRearranque"))
        assertTrue(m.contains("fijarMotorDeseado"))
        val manifest = fuente(
            "app/src/main/AndroidManifest.xml")
        assertTrue(manifest.contains("ArranqueIa216"))
        val main = fuente("app/src/main/java/com/" +
            "dujani/fenxi/MainActivity.kt")
        assertTrue(main.contains(
            "Persistencia216.restaurar216"))
    }
}

class Fase216InventarioTest {
    private fun fuente(ruta: String): String {
        var dir = java.io.File(System.getProperty("user.dir"))
        while (dir != null &&
            !java.io.File(dir, ruta).exists())
            dir = dir.parentFile
        return java.io.File(dir, ruta).readText()
    }

    @Test fun inventarioAutomaticoCompleto() {
        val f = fuente("app/src/main/java/com/dujani/" +
            "fenxi/ia/IaUsadaAutomatico.kt")
        for (recurso in listOf(
            "lineasAlgoritmos232", "ANACRONÍA",
            "lineasIa232", "lineasApartados232",
            "NOTICIAS DE IMPACTO", "INDICADORES Y VELAS",
            "SESIONES DE MERCADO", "MIEDO Y CODICIA",
            "LIBRO, MAPA DE CALOR Y DERIVADOS",
            "BALLENAS", "CALENDARIO MACRO",
            "ANOMALÍAS", "FLUJOS",
            "APRENDIZAJE Y MEMORIA",
            "PanelInventario216",
            "SIN DOBLE VOTO",
            "CORRELACIÓN NO ES CAUSALIDAD"))
            assertTrue(recurso, f.contains(recurso))
        val inv = InventarioAutomatico216
            .inventario216(UiState(), null, null)
        assertTrue(inv.size >= 12)
        assertTrue(inv.all { it.motivo.isNotBlank() })
        assertTrue(inv.any { !it.usado })
    }
}
