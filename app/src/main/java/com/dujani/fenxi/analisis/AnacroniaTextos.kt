// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import java.util.Locale
import kotlin.math.abs

/**
 * Fase 204: textos simplificados de ANACRONÍA por
 * orden de Dujani con sus capturas del 2026-12-28.
 * TRADING solo ENTRAR verde o NO ENTRAR rojo;
 * confirmación solo FALTA BAJAR/SUBIR con porcentaje
 * cuando no se entra, y COMPRAR/LARGO EN cantidad o
 * VENDER/CORTO EN cantidad cuando hay dirección;
 * DIRECCIÓN solo la operación, sin texto largo.
 * NEUTRO es el porcentaje de activadas que no
 * llegaron ni a ganadora ni a perdedora (sesiones
 * abiertas), con el mismo denominador de activadas.
 */
object Anacronia204 {

    /** Porcentaje neutro de activadas: ni ganadora ni
     *  perdedora. Sale de las sesiones reales: las
     *  activadas menos ganadoras menos perdedoras,
     *  que es el porcentaje de abiertas ya calculado. */
    fun pctNeutro204(pctObjetivo: Double,
                     pctStop: Double): Double =
        (100.0 - pctObjetivo - pctStop)
            .coerceIn(0.0, 100.0)

    /** Fila TRADING: solo ENTRAR o NO ENTRAR. */
    fun textoTrading204(confirmado: Boolean): String =
        if (confirmado) "ENTRAR" else "NO ENTRAR"

    /** Confirmación sin dirección: solo falta bajar o
     *  subir con su porcentaje, sin NO ENTRAR. */
    fun textoFalta204(faltaPct: Double): String =
        "FALTA " + (if (faltaPct >= 0) "SUBIR "
            else "BAJAR ") +
            "%.1f %%".format(Locale.US, abs(faltaPct))

    /** Confirmación con dirección: operación EN la
     *  cantidad fija, sin CUANDO LA VELA LLEGUE A. */
    fun textoConfirmacion204(alcista: Boolean,
                             precioFormateado: String):
        String =
        (if (alcista) "COMPRAR/LARGO"
            else "VENDER/CORTO") +
            " EN " + precioFormateado

    /** Dirección solo la operación que se va a hacer. */
    fun textoDireccion204(
        direccion: Anacronia203.Direccion203): String =
        when (direccion) {
            Anacronia203.Direccion203.LARGO ->
                "COMPRAR/LARGO"
            Anacronia203.Direccion203.CORTO ->
                "VENDER/CORTO"
            Anacronia203.Direccion203.NO_ENTRAR ->
                "NO ENTRAR"
        }
}
