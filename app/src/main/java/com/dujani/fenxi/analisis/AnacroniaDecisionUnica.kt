// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import kotlin.math.abs
import com.dujani.fenxi.trading.Motor52

/**
 * Fase 225: una sola decisión de ANACRONÍA sin
 * repetidos ni contradicciones, por orden de Dujani
 * del 2026-12-30 con sus capturas de SOL 4H. Antes
 * la DECISIÓN decía COMPRAR A LARGO (señal del
 * simulador), CON TODO decía VENDER/CORTO con
 * consenso -7 (2 grupos a favor y 6 en contra),
 * había dos CONFIRMACIÓN, dos DIRECCIÓN y dos
 * filas de tocó/no tocó, y TRADING decía NO ENTRAR
 * mientras la confirmación de abajo decía
 * COMPRAR/LARGO en la entrada.
 *
 * Desde ahora hay una sola decisión principal,
 * concordante con el simulador de Auto Trading sin
 * modificarlo: mismo activo, temporalidad, datos,
 * entrada, stop, objetivo, dirección de la señal,
 * confianza, consenso, grupos, papel, R/B, a favor,
 * en contra e invalidación salen de las mismas
 * fuentes de la fase 224. La compra o la venta solo
 * se presenta como activa cuando el consenso con
 * todo, la señal del simulador y la confirmación
 * de precio coinciden en la misma dirección. Si el
 * consenso está dividido, si simulador y consenso
 * no coinciden o si TRADING es NO ENTRAR por
 * esperar confirmación, la decisión principal es
 * NO ENTRAR y la dirección predominante se declara
 * como predominante, nunca como operación activa.
 * Un voto por grupo sin doble voto: el consenso y
 * los grupos son los de Anacronia203, sin contar
 * nada dos veces aquí.
 */
object Anacronia225 {

    data class Unica225(
        val principal: String,
        val activa: Anacronia203.Direccion203?,
        val predominante: Anacronia203.Direccion203?,
        val conTodo: String,
        val confirmacion: String,
        val direccion: String,
        val trading: String) {
        val esNoEntrar: Boolean get() = activa == null
    }

    private fun textoDir225(
        d: Anacronia203.Direccion203?): String =
        when (d) {
            Anacronia203.Direccion203.LARGO ->
                "COMPRAR/LARGO"
            Anacronia203.Direccion203.CORTO ->
                "VENDER/CORTO"
            else -> "NO ENTRAR"
        }

    /**
     * Única decisión. [direccionSimulador] es la de
     * Motor52.senal (LONG, SHORT o NEUTRAL, la misma
     * del simulador); [confirmado] es que el precio
     * ya llegó a la entrada en esa dirección;
     * [faltaPct] es lo que falta hasta la entrada
     * con signo (positivo falta subir); la confianza
     * y el R/B son los de la señal del simulador y
     * se declaran como suyos, sin atribuirlos a la
     * dirección predominante cuando no se entra.
     */
    fun decidir225(
        decision: Anacronia203.Resultado203,
        direccionSimulador: String?,
        confirmado: Boolean,
        entradaFormateada: String,
        faltaPct: Double?,
        confianzaSimulador: Int?,
        riesgoBeneficio: Double?): Unica225 {
        val sim = when (direccionSimulador
            ?.uppercase()) {
            "LONG" -> Anacronia203.Direccion203.LARGO
            "SHORT" -> Anacronia203.Direccion203.CORTO
            else -> null }
        val consensoDir = when (decision.direccion) {
            Anacronia203.Direccion203.NO_ENTRAR -> null
            else -> decision.direccion }
        val predominante = Anacronia207
            .predominante207(decision)
        val dividido = consensoDir == null
        val discordante = sim != null &&
            consensoDir != null && sim != consensoDir
        val candidata = consensoDir ?: sim
        val activa = if (!dividido && !discordante &&
            confirmado && candidata != null &&
            (sim == null || sim == candidata))
            candidata else null
        val motivoNoEntrar = when {
            discordante ->
                "SIMULADOR Y CONSENSO NO COINCIDEN"
            dividido && decision.consenso != null ->
                "CONSENSO DIVIDIDO SIN VENTAJA CLARA"
            dividido ->
                "SIN DATO SUFICIENTE CON TODO"
            direccionSimulador?.uppercase() ==
                "NEUTRAL" -> "ESPERAR CONFIRMACIÓN"
            sim == null && consensoDir == null ->
                "SIN SEÑAL TODAVÍA"
            else -> "ESPERAR CONFIRMACIÓN" }
        val principal = when (activa) {
            Anacronia203.Direccion203.LARGO ->
                "COMPRAR A LARGO · GANAS SI SUBE"
            Anacronia203.Direccion203.CORTO ->
                "VENDER EN CORTO · GANAS SI BAJA"
            else -> "NO ENTRAR · " + motivoNoEntrar }
        val consensoTexto = "CONSENSO " +
            (decision.consenso?.let {
                "%+.0f".format(it) } ?: "SIN DATO") +
            " · " + decision.gruposAFavor +
            " GRUPOS A FAVOR · " +
            decision.gruposEnContra + " EN CONTRA"
        val conTodo = if (activa != null)
            "ANACRONÍA: " + textoDir225(activa) +
                " · " + consensoTexto
        else "ANACRONÍA: NO ENTRAR" +
            (predominante?.let {
                " · PREDOMINANTE " + textoDir225(it) }
                ?: "") + " · " + consensoTexto
        val enEntrada = faltaPct != null &&
            abs(faltaPct) < 0.05
        val confirmacion = when {
            activa != null ->
                Anacronia204.textoConfirmacion204(
                    activa ==
                        Anacronia203.Direccion203.LARGO,
                    entradaFormateada) +
                    " · EL PRECIO YA ESTÁ EN LA ENTRADA"
            enEntrada ->
                "EL PRECIO YA ESTÁ EN LA ENTRADA " +
                    entradaFormateada + " · NO ENTRAR"
            faltaPct != null ->
                Anacronia204.textoFalta204(faltaPct) +
                    " HASTA LA ENTRADA " +
                    entradaFormateada + " · NO ENTRAR"
            else -> "SIN PRECIO O SIN SEÑAL " +
                "TODAVÍA · PRÓXIMAMENTE · NO ENTRAR" }
        val confianzaTexto = if (
            confianzaSimulador != null)
            " · CONFIANZA INFORMATIVA DEL " +
                "SIMULADOR " + confianzaSimulador +
                " %" +
                (riesgoBeneficio?.let {
                    " · R/B " + it } ?: "")
        else ""
        val direccion = when {
            activa != null -> textoDir225(activa) +
                confianzaTexto
            predominante != null ->
                "PREDOMINANTE " +
                    textoDir225(predominante) +
                    " · NO ENTRAR" + confianzaTexto
            else -> "NEUTRAL · NO ENTRAR" +
                confianzaTexto }
        return Unica225(
            principal = principal,
            activa = activa,
            predominante = predominante,
            conTodo = conTodo,
            confirmacion = confirmacion,
            direccion = direccion,
            trading = Anacronia204.textoTrading204(
                activa != null))
    }

    /** Una sola fila de historial de entrada: tocó X
     *  de Y sesiones y, en la misma fila, cuántas no
     *  tocaron, sin repetir las sesiones. */
    fun textoToco225(tocaron: Int, sesiones: Int,
        noTocaron: Int): String =
        tocaron.toString() + " DE " + sesiones +
            " SESIONES · " + noTocaron + " NO TOCÓ"

    /** Aclaración del historial ganadora, neutro y
     *  perdedora: son sesiones activadas pasadas,
     *  no la probabilidad de esta operación. */
    const val HISTORIAL225 =
        "HISTORIAL DE SESIONES ACTIVADAS, NO ES " +
            "LA PROBABILIDAD DE ESTA OPERACIÓN"
}
