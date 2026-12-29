// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 216 correccion 2026-12-29: notificacion que
 *  seguia en modo normal (captura 11:05 de Dujani) y
 *  botones de apartados de Auto Trading iguales a
 *  USAR STOP/OBJETIVO IA, sin descripcion, titulo
 *  centrado, ancho uniforme menor. */
class Fase216MultimediaBotonesTest {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun multimediaSinGrupoNiAlarmaConDiagnostico() {
        val n212 = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/Notificacion212.kt")
        // Sin grupo hijo sin resumen: el sistema agrupa
        // esos hijos y les quita el trato multimedia.
        assertFalse(n212.contains("setGroup("))
        assertTrue(n212.contains("CATEGORY_TRANSPORT"))
        // Portada entregada a 1280x720, no 1920x1080
        // en crudo dentro del parcel.
        assertTrue(n212.contains("1280, 720"))
        // Diagnostico visible del ultimo intento.
        assertTrue(n212.contains("registrarDiagnostico216"))
        assertTrue(n212.contains("diagnostico216"))
        assertTrue(n212.contains("MULTIMEDIA SIN SERVICIO"))
        val n111 = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/Notificaciones111.kt")
        assertFalse(n111.contains("setGroup("))
        // La caida a respaldo deja motivo, no silencio.
        assertTrue(n111.contains("MULTIMEDIA REINTENTADA")) // fase 218: sin modo normal
        // Porcentajes a dos decimales tambien con datos
        // armados directo, no solo desde texto.
        assertTrue(n111.contains(
            "titular = limpiarPorcentajes212(d0.titular)"))
        // Sin cabecera repetida dentro de la portada.
        assertFalse(n111.contains(
            "textoAjustado(c, p, \"FĒNXĪ · ahora\", 116f"))
        val servicio = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/ServicioMultimedia214.kt")
        assertTrue(servicio.contains("SERVICIO ACTIVO"))
        assertTrue(servicio.contains(
            "PRIMER PLANO RECHAZADO"))
        val panel = fuente("src/main/java/com/dujani/" +
            "fenxi/alertas/SegundoPlano98.kt")
        assertTrue(panel.contains(
            "ÚLTIMA NOTIFICACIÓN MULTIMEDIA"))
    }

    @Test fun botonesApartadosComoLosDeArriba() {
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/Fase215Ui.kt")
        val menu = ui.substringAfter(
            "fun MenuApartados215")
            .substringBefore("/** Punto 16")
        // Mismo Chip43 que Botones52 (USAR STOP/OBJETIVO
        // IA, SEMI: PREPARAR ORDEN, AUTO PAPER: EVALUAR).
        assertTrue(menu.contains("Chip43("))
        assertFalse(menu.contains("Placa43("))
        // Sin descripciones: solo titulo principal.
        assertFalse(menu.contains(
            "explicacionesApartados215"))
        // Ancho uniforme menor: margen lateral parejo y
        // dos columnas con el mismo peso.
        assertTrue(menu.contains(
            "padding(horizontal = 18.dp)"))
        assertTrue(menu.contains("Modifier.weight(1f)"))
        // Elegido marcado con el estado del propio chip.
        assertTrue(menu.contains(
            "elegido = seleccionado == idx"))
    }
}
