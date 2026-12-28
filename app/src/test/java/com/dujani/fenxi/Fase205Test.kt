// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.alertas.AvisosExternos98
import com.dujani.fenxi.alertas.Canal98
import com.dujani.fenxi.alertas.Redes102
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 205: WhatsApp Messenger no Business, fuera SMS y
 *  llamada, todas las redes en botones y fuera ALERTAS
 *  DEL PLAN COMPLETAS. */
class Fase205Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }.readText()
    private val raiz = "src/main/java/com/dujani/fenxi/"

    @Test fun whatsappMessengerNoBusinessSinSmsNiLlamada() {
        assertEquals(listOf("TELEGRAM", "CORREO", "WHATSAPP"),
            Canal98.entries.map { it.name })
        assertEquals("WhatsApp Messenger", Canal98.WHATSAPP.titulo)
        assertFalse(Canal98.WHATSAPP.pago)
        assertTrue(Canal98.WHATSAPP.motivo.contains(
            "sin fingir automático"))
        assertNull(AvisosExternos98.motivoNoEnvia(
            Canal98.WHATSAPP, "+521234567890", "", ""))
        assertNotNull(AvisosExternos98.motivoNoEnvia(
            Canal98.WHATSAPP, "123", "", ""))
        val enlace = AvisosExternos98.enlaceWhatsApp205(
            "+52 123 456 7890", "FĒNXĪ alerta BTC")
        assertTrue(enlace.startsWith(
            "https://wa.me/521234567890?text="))
        assertFalse(enlace.contains(" "))
        val avisos = fuente(raiz + "alertas/AvisosExternos98.kt")
        assertFalse(avisos.contains("SMS NORMAL"))
        assertFalse(avisos.contains("COBRA POR AVISO · SIN " +
            "CONTRATAR\"\n                        else"))
        assertTrue(avisos.contains("com.whatsapp"))
        assertTrue(avisos.contains("MENSAJE PREPARADO"))
    }

    @Test fun todasLasRedesEnCatalogoConMotivoHonesto() {
        assertEquals(listOf("X", "REDDIT", "TELEGRAM", "DISCORD",
            "YOUTUBE", "FACEBOOK", "INSTAGRAM", "THREADS",
            "TIKTOK", "LINKEDIN", "TWITCH", "KICK", "MASTODON",
            "BLUESKY", "PINTEREST", "SNAPCHAT"),
            Redes102.catalogo205.map { it.nombre })
        // Operativas sin clave: sin motivo PRÓXIMAMENTE.
        for (n in listOf("REDDIT", "TELEGRAM", "YOUTUBE",
                "MASTODON"))
            assertEquals("", Redes102.catalogo205
                .first { it.nombre == n }.motivo)
        // Sin acceso real: motivo exacto, no se finge.
        for (n in listOf("X", "DISCORD", "FACEBOOK", "INSTAGRAM",
                "THREADS", "TIKTOK", "LINKEDIN", "TWITCH",
                "KICK", "BLUESKY", "PINTEREST", "SNAPCHAT"))
            assertTrue(Redes102.catalogo205
                .first { it.nombre == n }.motivo.isNotEmpty())
        val (avisosX, estadoX) = Redes102.buscarRed205("X")
        assertTrue(avisosX.isEmpty())
        assertTrue(estadoX.contains("PRÓXIMAMENTE"))
        val rss = Redes102.parseRss(
            "<rss><channel><item><title>Bitcoin exchange " +
            "hack: withdrawals paused</title></item>" +
            "</channel></rss>", "MASTODON")
        assertEquals(1, rss.size)
        assertEquals("HAKEO O SEGURIDAD", rss[0].tipo)
        val redes = fuente(raiz + "alertas/Redes102.kt")
        assertTrue(redes.contains("CONFIGURAR"))
        assertTrue(redes.contains("Interruptor43(activa)"))
        assertTrue(redes.contains("BUSCAR AHORA EN REDES ACTIVAS"))
        assertTrue(redes.contains("NO VERIFICADA"))
    }

    @Test fun alertasDelPlanCompletasEliminadas() {
        val pantallas = fuente(raiz +
            "pantallas/PantallasPrincipales.kt")
        assertFalse(pantallas.contains("PanelAlertasPlan154(state)"))
        for (ruta in listOf("MainActivity.kt",
                "alertas/MotoresVigilancia.kt",
                "alertas/SegundoPlano98.kt"))
            assertFalse(fuente(raiz + ruta).contains("ciclo154"))
        // Resto de Alertas intacto.
        assertTrue(pantallas.contains("PanelAvisosExternos98()"))
        assertTrue(pantallas.contains("PanelSegundoPlano98()"))
        assertTrue(pantallas.contains("PanelRedes102()"))
    }

    @Test fun version205() {
        val gradle = fuente("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertEquals(208, VersionActual.CODIGO)
        assertEquals("1.11.1-fase207", VersionActual.NOMBRE)
    }
}
