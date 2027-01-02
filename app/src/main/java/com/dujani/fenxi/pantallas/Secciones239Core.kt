// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import java.text.Normalizer

/** Fase 239: Radar en vivo (002) y Seguimiento
 *  (009) salen de Funciones de Inicio y se mueven
 *  a Secciones con el mismo formato de botones,
 *  en orden alfabetico con las demas entradas,
 *  sin perder funcionalidad ni informacion.
 *  Secciones pasa de dos a tres columnas con
 *  letra e iconos adaptados a cada contorno. */
object Secciones239Core {
    const val COLUMNAS239 = 3
    const val ALTO_BOTON239 = 118
    const val ICONO239 = 34

    private fun clave239(titulo: String): String =
        Normalizer.normalize(titulo, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "").uppercase()

    val secciones239: List<Seccion238> =
        (Secciones238Core.secciones238 + listOf(
            Seccion238("002", "RADAR EN VIVO",
                "ESCANEO DEL MERCADO EN TIEMPO REAL"),
            Seccion238("009", "SEGUIMIENTO",
                "REACCIÓN MEDIDA TRAS LA ALERTA"),
            // Fase 245: motor local reverse API.
            Seccion238("058", "DESCUBRIR API",
                "MOTOR LOCAL · SITIOS AUTORIZADOS"),
            // Fase 249: Reglas de alerta (007) entra a
            // Secciones con su propio boton; adentro el
            // formulario y, abajo de repetir/silencio,
            // filtros, conteos, lista y nueva alerta.
            Seccion238("007", "REGLAS DE ALERTA",
                "CONFIGURA CUANDO AVISARTE")))
            .distinctBy { it.numero }
            .sortedBy { clave239(it.titulo) }

    fun tamanoTitulo239(titulo: String): Float = when {
        titulo.length > 16 -> 10.5f
        titulo.length > 11 -> 11.5f
        else -> 12.5f
    }

    fun tamanoSubtitulo239(sub: String): Float = when {
        sub.length > 34 -> 8f
        sub.length > 24 -> 8.5f
        else -> 9.5f
    }
}
