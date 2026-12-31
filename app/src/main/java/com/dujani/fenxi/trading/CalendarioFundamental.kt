// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.analisis.EventoMacro
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.nucleo.ProviderStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.dujani.fenxi.datos.Ajustes

/**
 * Fase 196: Fundamental y Calendario arreglado.
 *
 * Causa del "calendario economico SIN DATO cargado
 * todavia" de la captura de Dujani: las fuentes
 * oficiales sin clave ya existian (Reserva Federal,
 * Banco Central Europeo y BEA, verificadas en vivo
 * el 2026-12-26 respondiendo 200 sin clave), pero
 * cargarCalendario() solo se disparaba al entrar a
 * la seccion Calendario o a las pantallas 022/047,
 * nunca al abrir Noticias, donde vive la placa
 * FUNDAMENTAL Y CALENDARIO; por eso los eventos
 * llegaban vacios. Ademas el texto viejo de la
 * fase 183 ya traia "Ganancias por empresa:
 * PROXIMAMENTE" y la fase 188 le pegaba detras su
 * propio texto de ganancias, duplicado con el
 * "CARGANDO fuentes..." eterno de la captura.
 *
 * Ahora: al abrir Noticias (pantalla 010) se carga
 * el calendario oficial sin clave; la placa muestra
 * los proximos eventos reales con fecha y hora, o
 * el motivo exacto de cada fuente si ninguna
 * responde, nunca "sin dato cargado todavia".
 * Ganancias por empresa queda en un solo texto, el
 * de la fase 188: dato real Nasdaq sin clave si
 * responde (verificado el 2026-12-26: no respondio
 * en casi un minuto), o Alpha Vantage con la clave
 * gratuita guardada en Ajustes, APIs, o
 * PROXIMAMENTE rojo pulsable con el motivo exacto
 * y donde guardar la clave. El sentimiento por
 * titulares, conteo declarado, se conserva.
 */
object CalendarioFundamental {

    private val FUENTES_CALENDARIO = listOf(
        "Reserva Federal", "Banco Central Europeo", "BEA")

    fun fechaHora196(instanteEn: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
            .format(Date(instanteEn))

    fun textoCalendario196(
        eventos: List<EventoMacro>, ahora: Long,
        cargando: Boolean,
        estados: List<ProviderStatus>): String {
        val proximos = eventos
            .filter { it.instanteEn >= ahora }
            .sortedBy { it.instanteEn }.take(3)
        if (proximos.isNotEmpty()) {
            return "Calendario economico oficial sin " +
                "clave (Reserva Federal, BCE y BEA): " +
                proximos.joinToString("; ") {
                    "${it.organismo}: ${it.titulo} " +
                        "el ${fechaHora196(it.instanteEn)}" +
                        " hora de tu telefono" } + "."
        }
        if (cargando) {
            return "Calendario economico: CARGANDO " +
                "fuentes oficiales sin clave (Reserva " +
                "Federal, Banco Central Europeo y " +
                "BEA)..."
        }
        val motivos = estados.filter {
            it.nombre in FUENTES_CALENDARIO && !it.ok
        }.joinToString("; ") {
            "${it.nombre}: ${it.detalle}" }
        return if (motivos.isNotEmpty())
            "Calendario economico: ninguna fuente " +
                "oficial sin clave respondio ahora. " +
                "Motivo exacto: $motivos."
        else
            "Calendario economico: todavia no se " +
                "consultaron las fuentes oficiales " +
                "sin clave (Reserva Federal, Banco " +
                "Central Europeo y BEA); se cargan " +
                "al abrir Noticias."
    }

    fun textoFundamental196(
        eventos: List<EventoMacro>,
        noticias: List<NewsItem>, ahora: Long,
        cargando: Boolean,
        estados: List<ProviderStatus>): String {
        val alcistas = noticias.count { n ->
            listOf("sube", "alza", "record", "gana")
                .any { it in n.titulo.lowercase() } }
        val bajistas = noticias.count { n ->
            listOf("cae", "baja", "perdida", "riesgo")
                .any { it in n.titulo.lowercase() } }
        return textoCalendario196(
            eventos, ahora, cargando, estados) +
            " Sentimiento por titulares cargados " +
            "(conteo declarado, no certeza): " +
            "$alcistas alcistas y $bajistas bajistas " +
            "de ${noticias.size} noticias."
    }
}
