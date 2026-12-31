// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import com.dujani.fenxi.nucleo.Motor224
import kotlin.math.abs
import com.dujani.fenxi.Texto

/**
 * Fase 203 ANACRONIA con todo, por orden de Dujani del
 * 2026-12-27: la direccion final ya no sale solo de la
 * simulacion de sesiones. Vota un solo voto por grupo o
 * familia (sin doble voto): simulacion de sesiones,
 * indicadores de la grafica (RSI, MACD, ATR, EMA, SMA,
 * Bollinger, VWAP, Williams, drawdown, volumen,
 * variacion, MAX y MIN ya dentro de su voto), los 68
 * algoritmos por familias sin doble voto, noticias de
 * impacto oficial y reciente (Congreso, EDGAR,
 * ganancias, calendario y sentimiento dentro de ese
 * mismo grupo, una noticia no cambia sola la
 * direccion), aprendizaje y memoria de resultados
 * reales, IA local, online o nube disponible, sesiones
 * y temporalidades, miedo y codicia, derivados con
 * funding, libro demanda y oferta del mapa de calor,
 * ballenas y fundamental. Cada grupo con dato real
 * vota; sin dato no vota y declara su motivo exacto.
 * Correlacion no es causalidad y nada es certeza.
 *
 * No solo tendencia: si la tendencia es alcista pero
 * hay venta masiva de giro (flujo masivo en contra),
 * la direccion final gira a VENDER/CORTO con su
 * cantidad fija; si la tendencia es bajista pero hay
 * compra masiva, gira a COMPRAR/LARGO. Si las fuentes
 * estan divididas, NO ENTRAR con el motivo. La
 * ganadora y la perdedora siguen siendo historial de
 * sesiones, nunca certeza.
 */
object Anacronia203 {

    /** Un voto por grupo: puntuacion -100 venta masiva
     *  .. +100 compra masiva, o null con motivo exacto
     *  de por que ese grupo no tiene dato real. El peso
     *  esta topado para que ningun grupo solo, ni una
     *  sola noticia, cambie la direccion. */
    data class Grupo203(val nombre: String,
        val puntuacion: Double?, val peso: Double,
        val detalle: String)

    enum class Direccion203 { LARGO, CORTO, NO_ENTRAR }

    data class Resultado203(
        val direccion: Direccion203,
        val consenso: Double?,
        val giroMasivo: Boolean,
        val gruposAFavor: Int,
        val gruposEnContra: Int,
        val motivo: String,
        val evidencias: List<String>,
        val faltantes: List<String>)

    /** Grupo de flujo masivo: derivados, libro y
     *  ballenas ya promediados en un solo voto de flujo,
     *  para no contar tres veces la misma presion. */
    fun grupoFlujo203(derivados: Double?,
        libro: Double?, ballenas: Double?,
        detalle: String): Grupo203 {
        val conDato = listOfNotNull(derivados, libro,
            ballenas)
        return Grupo203("FLUJO MASIVO · DERIVADOS, " +
            "LIBRO Y BALLENAS",
            if (conDato.isEmpty()) null
            else conDato.average(), 1.5, detalle)
    }

    fun decidir203(grupos: List<Grupo203>,
        tendencia: Double?): Resultado203 {
        val conDato = grupos.filter {
            it.puntuacion != null }
        val faltantes = grupos.filter {
            it.puntuacion == null }
            .map { it.nombre + ": " + it.detalle }
        if (conDato.size < 3) return Resultado203(
            Direccion203.NO_ENTRAR, null, false, 0, 0,
            "NO ENTRAR · SOLO " + conDato.size +
                " GRUPOS CON DATO REAL DE " + grupos.size +
                "; FALTAN FUENTES PARA DECIDIR CON TODO",
            emptyList(), faltantes)
        val pesos = conDato.sumOf { it.peso }
        // Fase 224 grupo 15: consenso en lote Rust
        // (op 15) con respaldo Kotlin; voto =
        // puntuacion/100, confianza 1 y peso del
        // grupo, asi score*100 es la misma media
        // ponderada de antes. Fuera de -100..100 o
        // con pesos no positivos se conserva la
        // formula anterior exacta.
        val consenso224 = if (pesos > 0 &&
            conDato.all { it.peso > 0 &&
                abs(it.puntuacion!!) <= 100.0 }) {
            val datos = DoubleArray(1 + 3 * conDato.size)
            datos[0] = conDato.size.toDouble()
            conDato.forEachIndexed { i, g ->
                datos[1 + 3 * i] = g.puntuacion!! / 100.0
                datos[2 + 3 * i] = 1.0
                datos[3 + 3 * i] = g.peso }
            Motor224.lote(15, datos)
                .takeIf { it.size == 5 }?.get(4)
                ?.times(100.0)
        } else null
        val consenso = (consenso224 ?: (conDato.sumOf {
            it.puntuacion!! * it.peso } / pesos))
            .coerceIn(-100.0, 100.0)
        val aFavor = conDato.count { it.puntuacion!! > 10 }
        val enContra = conDato.count {
            it.puntuacion!! < -10 }
        val evidencias = conDato.map { g ->
            g.nombre + " " +
                "%+.0f".format(g.puntuacion) + " · " +
                g.detalle }
        val flujo = conDato.firstOrNull {
            it.nombre.startsWith("FLUJO MASIVO")
        }?.puntuacion
        // Giro masivo: tendencia clara en un sentido y
        // flujo masivo fuerte en el contrario, con al
        // menos otro grupo acompanando al flujo.
        val giroCorto = tendencia != null &&
            tendencia >= 25 && flujo != null &&
            flujo <= -50 && enContra >= 2
        val giroLargo = tendencia != null &&
            tendencia <= -25 && flujo != null &&
            flujo >= 50 && aFavor >= 2
        val divididas = aFavor >= 2 && enContra >= 2 &&
            abs(consenso) < 25 && !giroCorto && !giroLargo
        return when {
            giroCorto -> Resultado203(
                Direccion203.CORTO, consenso, true,
                aFavor, enContra,
                "GIRO POR VENTA MASIVA: LA TENDENCIA ERA " +
                    "ALCISTA PERO EL FLUJO MASIVO VENDE; " +
                    "DIRECCION FINAL VENDER/CORTO",
                evidencias, faltantes)
            giroLargo -> Resultado203(
                Direccion203.LARGO, consenso, true,
                aFavor, enContra,
                "GIRO POR COMPRA MASIVA: LA TENDENCIA ERA " +
                    "BAJISTA PERO EL FLUJO MASIVO COMPRA; " +
                    "DIRECCION FINAL COMPRAR/LARGO",
                evidencias, faltantes)
            divididas -> Resultado203(
                Direccion203.NO_ENTRAR, consenso, false,
                aFavor, enContra,
                "NO ENTRAR · FUENTES DIVIDIDAS: " + aFavor +
                    " GRUPOS A FAVOR Y " + enContra +
                    " EN CONTRA, CONSENSO " +
                    "%+.0f".format(consenso) +
                    " SIN VENTAJA CLARA",
                evidencias, faltantes)
            consenso >= 18 -> Resultado203(
                Direccion203.LARGO, consenso, false,
                aFavor, enContra,
                "DIRECCION FINAL COMPRAR/LARGO CON TODO: " +
                    aFavor + " GRUPOS A FAVOR, " + enContra +
                    " EN CONTRA, CONSENSO " +
                    "%+.0f".format(consenso),
                evidencias, faltantes)
            consenso <= -18 -> Resultado203(
                Direccion203.CORTO, consenso, false,
                aFavor, enContra,
                "DIRECCION FINAL VENDER/CORTO CON TODO: " +
                    aFavor + " GRUPOS A FAVOR, " + enContra +
                    " EN CONTRA, CONSENSO " +
                    "%+.0f".format(consenso),
                evidencias, faltantes)
            else -> Resultado203(
                Direccion203.NO_ENTRAR, consenso, false,
                aFavor, enContra,
                "NO ENTRAR · CONSENSO " +
                    "%+.0f".format(consenso) +
                    " SIN VENTAJA CLARA CON TODO",
                evidencias, faltantes)
        }
    }

    /** Texto de confirmacion segun la direccion final
     *  con todo; NO ENTRAR no promete cantidad de
     *  entrada, declara el motivo y lo que falta. */
    fun textoConfirmacion203(r: Resultado203,
        precioFormateado: String,
        faltaTexto: String): String = when (r.direccion) {
        Direccion203.LARGO ->
            "COMPRAR/LARGO CUANDO LA VELA LLEGUE A " +
                precioFormateado
        Direccion203.CORTO ->
            "VENDER/CORTO CUANDO LA VELA LLEGUE A " +
                precioFormateado
        Direccion203.NO_ENTRAR ->
            "NO ENTRAR · " + faltaTexto
    }
}
