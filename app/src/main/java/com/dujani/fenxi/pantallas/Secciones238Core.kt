// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import java.text.Normalizer

/** Fase 238: todo el apartado «Funciones de señales»
 *  se mueve completamente a Secciones, con el mismo
 *  diseño de botones de Secciones y en orden
 *  alfabético. Repetidas verificadas una a una:
 *  - Auto Trading (049) estaba en Secciones y en
 *    Funciones de señales con la misma funcionalidad:
 *    queda una sola.
 *  - Oportunidad/Oportunidades (027) era la misma
 *    pantalla con subtítulo más corto en Secciones:
 *    queda una sola complementada con evidencias e
 *    invalidación.
 *  - Señales (005) y Señal destacada IA (005) son la
 *    misma pantalla: queda una sola complementada.
 *  - Secciones (043) dentro de Funciones de señales
 *    apuntaba a esta misma pantalla y ya está en la
 *    barra inferior: fuera, sin perder función.
 *  - Mercado (003) sale de Secciones porque ya está
 *    en medio de la barra inferior; Inicio, Noticias,
 *    Secciones y Ajustes tampoco se repiten dentro. */
data class Seccion238(
    val numero: String, val titulo: String,
    val subtitulo: String, val proximamente: Boolean = false
)

object Secciones238Core {
    /** Números ya presentes en la barra inferior:
     *  Inicio, Noticias, Mercado, Secciones, Ajustes. */
    val enBarraInferior238 = setOf("001", "010", "003", "043", "038")

    private fun claveAlfabetica238(titulo: String): String =
        Normalizer.normalize(titulo, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "").uppercase()

    val secciones238: List<Seccion238> = run {
        val deSecciones = apartadosSecciones98
            .filter { it.first !in enBarraInferior238 }
            .filter { it.first != "005" }
            .map { Seccion238(it.first, it.second, it.third) }
        val senales = ApartadosCore.apartados
            .first { it.numero == "005" }.funciones
            .filter { it.numero !in enBarraInferior238 }
            .map { f ->
                when (f.numero) {
                    "005" -> Seccion238(f.numero,
                        "SEÑAL DESTACADA IA",
                        "OPORTUNIDADES IA · ENTRADA, OBJETIVO Y STOP LOSS CALCULADOS")
                    "027" -> Seccion238(f.numero,
                        "OPORTUNIDADES",
                        "HIPÓTESIS CON EVIDENCIAS E INVALIDACIÓN")
                    "049" -> Seccion238(f.numero,
                        "AUTO TRADING",
                        "PAPER PRIMERO · REAL BLOQUEADO")
                    else -> Seccion238(f.numero,
                        f.nombre.uppercase(),
                        f.detalle.uppercase(), f.proximamente)
                }
            }
        // Señales primero: su versión complementada
        // manda en las repetidas 027 y 049.
        (senales + deSecciones)
            .distinctBy { it.numero }
            .sortedBy { claveAlfabetica238(it.titulo) }
    }
}
