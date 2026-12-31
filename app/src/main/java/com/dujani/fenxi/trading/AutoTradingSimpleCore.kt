// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import kotlin.math.abs
import com.dujani.fenxi.senales.Motor70

/**
 * Fase 215: Auto Trading y simulacion claros.
 * Logica pura y comprobable: tres pasos numerados,
 * estado siempre visible, seis apartados con
 * explicacion de una linea, palabras tecnicas
 * traducidas conservando el termino, simulacion
 * separada en tres modos con fuente declarada y
 * resultado en palabras claras. Sin quitar ninguna
 * funcion: solo se reordena lo que se ve primero y
 * se explica cada palabra donde aparece. Dinero
 * real bloqueado, en papel primero.
 */
object Fase215Core {

    // Punto 4: tres pasos numerados y en orden.
    val pasos215 = listOf(
        "1 · ELIGE EL ACTIVO",
        "2 · REVISA QUÉ DICE LA IA",
        "3 · SIMULA U OPERA EN PAPEL")

    /** Paso encendido segun donde esta Dujani:
     *  Panel sin activo elegido = 1, Panel con
     *  senal = 2, Ejecucion/simulacion = 3. */
    fun pasoActual215(apartado: Int,
                      haySenal: Boolean): Int = when {
        apartado == 2 -> 3
        apartado == 0 && haySenal -> 2
        apartado == 0 -> 1
        else -> 2
    }

    // Punto 6: los seis apartados reales de la fase
    // 213, cada uno con su explicacion de una linea,
    // en el mismo orden que Motor70.
    val explicacionesApartados215 = listOf(
        "TU ACTIVO, LA SEÑAL Y TU POSICIÓN",
        "REGLAS AUTOMÁTICAS QUE PUEDES ACTIVAR O PAUSAR",
        "PREPARAR Y ABRIR OPERACIONES EN PAPEL",
        "CUÁNTO PUEDES PERDER COMO MÁXIMO",
        "CUENTAS CONECTADAS, DINERO REAL BLOQUEADO",
        "TODO LO QUE YA PASÓ Y CUÁNTO GANASTE O PERDISTE")

    // Punto 7: palabras tecnicas traducidas donde
    // aparecen, sin quitar el termino original.
    val glosario215: List<Pair<String, String>> = listOf(
        "PAPER" to "EN PAPEL, SIN DINERO REAL",
        "TICKET" to "RESUMEN DE LA OPERACIÓN ANTES DE ABRIRLA",
        "KILL SWITCH" to "DETENER TODO AHORA",
        "EXPOSICIÓN" to "CUÁNTO DINERO EN PAPEL TIENES METIDO",
        "MARGEN" to "DINERO APARTADO COMO GARANTÍA",
        "APALANCAMIENTO CON NX" to
            "MULTIPLICA GANANCIA Y PÉRDIDA POR N",
        "LIQUIDACIÓN" to
            "PRECIO DONDE LA POSICIÓN SE CIERRA SOLA POR PÉRDIDA",
        "STOP-LOSS / CORTE DE PÉRDIDA" to
            "PRECIO DONDE SALES PARA NO PERDER MÁS",
        "TAKE-PROFIT / OBJETIVO" to
            "PRECIO DONDE COBRAS LA GANANCIA",
        "LONG / COMPRAR A LARGO" to "GANAS SI EL PRECIO SUBE",
        "SHORT / VENDER EN CORTO" to "GANAS SI EL PRECIO BAJA",
        "BACKTEST" to
            "PROBAR CON PRECIOS QUE YA OCURRIERON",
        "SPOT" to "COMPRAR EL ACTIVO SIN APALANCAMIENTO",
        "FUTUROS / PERP." to
            "CONTRATO SOBRE EL PRECIO, CON APALANCAMIENTO",
        "DRAWDOWN" to "PEOR CAÍDA DESDE EL PUNTO MÁS ALTO",
        "WIN RATE" to "PORCENTAJE DE OPERACIONES GANADORAS")

    fun explicacion215(termino: String): String? =
        glosario215.firstOrNull {
            it.first.equals(termino, ignoreCase = true)
        }?.second

    // Punto 8: estado siempre visible.
    fun textoEstrategias215(activas: Int): String =
        if (activas <= 0)
            "NINGUNA ESTRATEGIA ACTIVA · SOLO ESTÁS " +
                "VIENDO LA SEÑAL"
        else "ESTRATEGIAS ACTIVAS: $activas"

    fun textoDetener215(killSwitch: Boolean): String =
        if (killSwitch) "DETENER TODO: ACTIVADO"
        else "DETENER TODO: APAGADO"

    // Punto 5: decision en palabras claras desde la
    // direccion real de la senal, sin inventar.
    fun decision215(direccion: String?): String =
        when (direccion?.uppercase()) {
            "LONG" -> "COMPRAR A LARGO · GANAS SI SUBE"
            "SHORT" -> "VENDER EN CORTO · GANAS SI BAJA"
            "NEUTRAL" -> "ESPERAR CONFIRMACIÓN · NO ENTRAR TODAVÍA"
            else -> "SIN SEÑAL TODAVÍA · PRÓXIMAMENTE"
        }

    // Fase 235: DIRECCION predominante con SIMULADOR
    // porcentaje y R/B en AMBAS direcciones; antes
    // el tramo SIMULADOR quedaba unido solo a la
    // rama VENDER/CORTO por precedencia del +.
    fun textoDireccion235(predominante: String,
                          confianza: Int,
                          riesgoBeneficio: Double): String =
        "DIRECCIÓN: " + (if (predominante == "LONG")
            "COMPRAR/LARGO" else "VENDER/CORTO") +
            " · SIMULADOR $confianza% · R/B " +
            riesgoBeneficio

    // Punto 9: simulacion separada en tres modos.
    enum class ModoSim215(val titulo: String,
                          val explicacion: String,
                          val fuente: String) {
        UNA_OPERACION(
            "PROBAR UNA OPERACIÓN",
            "ESCRIBES ENTRADA, OBJETIVO Y CORTE DE " +
                "PÉRDIDA Y VES CUÁNTO GANARÍAS O " +
                "PERDERÍAS, SIN ABRIR NADA",
            "SOLO CÁLCULO CON TUS NÚMEROS Y LOS DE " +
                "LA SEÑAL, SIN ABRIR NADA"),
        CON_EL_PASADO(
            "PROBAR CON EL PASADO",
            "LA ESTRATEGIA SE PRUEBA CON PRECIOS QUE " +
                "YA OCURRIERON PARA VER CÓMO LE " +
                "HABRÍA IDO",
            "CON PRECIOS DEL PASADO YA CARGADOS EN " +
                "LA APLICACIÓN"),
        PAPEL_EN_VIVO(
            "OPERAR EN PAPEL EN VIVO",
            "SE ABRE UNA POSICIÓN FALSA CON EL PRECIO " +
                "DE AHORA Y SE MUEVE CON EL MERCADO, " +
                "SIN DINERO REAL",
            "CON EL PRECIO EN VIVO DE AHORA")
    }

    data class ResultadoSim215(
        val gananciaObjetivo: Double,
        val perdidaCorte: Double,
        val pctObjetivo: Double,
        val pctCorte: Double,
        val cantidad: Double,
        val margenApartado: Double,
        val comisionEstimada: Double,
        val liquidacionEstimada: Double?,
        val frase: String)

    /** Punto 12: resultado en palabras claras.
     *  Devuelve null y el motivo exacto en
     *  [motivoSinResultado215] si falta un dato o
     *  los precios no cuadran con la direccion:
     *  nunca se inventa un numero. */
    fun calcularSim215(lado: Lado52, entrada: Double?,
                       objetivo: Double?, corte: Double?,
                       monto: Double,
                       apalancamiento: Int): ResultadoSim215? {
        if (entrada == null || entrada <= 0 ||
            objetivo == null || objetivo <= 0 ||
            corte == null || corte <= 0 ||
            monto <= 0) return null
        val apal = apalancamiento.coerceAtLeast(1)
        val pctObj = (objetivo - entrada) / entrada *
            if (lado == Lado52.LONG) 1.0 else -1.0
        val pctCorte = (corte - entrada) / entrada *
            if (lado == Lado52.LONG) 1.0 else -1.0
        // El objetivo debe quedar del lado de la
        // ganancia y el corte del lado de la perdida.
        if (pctObj <= 0 || pctCorte >= 0) return null
        val ganancia = monto * pctObj * apal
        val perdida = monto * pctCorte * apal
        val liquidacion = if (apal <= 1) null else {
            val margen = 1.0 / apal
            if (lado == Lado52.LONG)
                entrada * (1 - margen * 0.9)
            else entrada * (1 + margen * 0.9)
        }
        return ResultadoSim215(
            gananciaObjetivo = ganancia,
            perdidaCorte = perdida,
            pctObjetivo = pctObj * 100 * apal,
            pctCorte = pctCorte * 100 * apal,
            cantidad = monto * apal / entrada,
            margenApartado = monto,
            comisionEstimada = monto * apal *
                Motor52.COMISION_PAPER,
            liquidacionEstimada = liquidacion,
            frase = "SI LLEGA AL OBJETIVO GANAS " +
                "${dinero52(ganancia)} · SI LLEGA AL " +
                "CORTE PIERDES ${dinero52(abs(perdida))}" +
                " · CON ${apal}X")
    }

    fun motivoSinResultado215(lado: Lado52,
                              entrada: Double?,
                              objetivo: Double?,
                              corte: Double?,
                              monto: Double): String = when {
        entrada == null || entrada <= 0 ->
            "PRÓXIMAMENTE · FALTA EL PRECIO DE ENTRADA REAL"
        objetivo == null || objetivo <= 0 ->
            "PRÓXIMAMENTE · FALTA EL OBJETIVO DE LA SEÑAL"
        corte == null || corte <= 0 ->
            "PRÓXIMAMENTE · FALTA EL CORTE DE PÉRDIDA DE LA SEÑAL"
        monto <= 0 ->
            "PRÓXIMAMENTE · ESCRIBE CUÁNTO DINERO EN PAPEL METER"
        else -> {
            val pctObj = (objetivo - entrada) / entrada *
                if (lado == Lado52.LONG) 1.0 else -1.0
            if (pctObj <= 0)
                "PRÓXIMAMENTE · EL OBJETIVO QUEDA DEL " +
                    "LADO DE LA PÉRDIDA PARA ESTA DIRECCIÓN"
            else "PRÓXIMAMENTE · EL CORTE QUEDA DEL " +
                "LADO DE LA GANANCIA PARA ESTA DIRECCIÓN"
        }
    }

    /** Que limite de riesgo decidio: se declara con
     *  los numeros reales del administrador. */
    fun limiteQueDecidio215(perdidaCorte: Double,
                            maxPerdidaAceptada: Double,
                            capital: Double,
                            riesgoOperacionPct: Double): String {
        val limiteAdmin = capital * riesgoOperacionPct / 100.0
        val perdida = abs(perdidaCorte)
        return when {
            maxPerdidaAceptada > 0 &&
                perdida > maxPerdidaAceptada ->
                "OJO: LA PÉRDIDA DEL CORTE SUPERA LO " +
                    "MÁXIMO QUE ACEPTASTE PERDER"
            perdida > limiteAdmin ->
                "OJO: LA PÉRDIDA DEL CORTE SUPERA EL " +
                    "LÍMITE DEL ADMINISTRADOR DE RIESGO"
            else -> "LA PÉRDIDA DEL CORTE CABE EN TU " +
                "MÁXIMO ACEPTADO Y EN EL ADMINISTRADOR " +
                "DE RIESGO"
        }
    }

    // Punto 14: simulaciones guardadas para
    // comparar, separadas del historial de
    // posiciones en papel ya abiertas.
    data class SimulacionGuardada215(
        val id: Long, val fecha: Long, val simbolo: String,
        val modo: String, val lado: String,
        val entrada: Double, val objetivo: Double,
        val corte: Double, val monto: Double,
        val apalancamiento: Int, val ganancia: Double,
        val perdida: Double, val fuente: String)

    fun serializar215(s: SimulacionGuardada215): String =
        listOf(s.id, s.fecha, s.simbolo, s.modo, s.lado,
            s.entrada, s.objetivo, s.corte, s.monto,
            s.apalancamiento, s.ganancia, s.perdida,
            s.fuente.replace("|", "/"))
            .joinToString("|")

    fun deserializar215(linea: String):
            SimulacionGuardada215? {
        val p = linea.split("|")
        if (p.size < 13) return null
        return try {
            SimulacionGuardada215(
                p[0].toLong(), p[1].toLong(), p[2], p[3],
                p[4], p[5].toDouble(), p[6].toDouble(),
                p[7].toDouble(), p[8].toDouble(),
                p[9].toInt(), p[10].toDouble(),
                p[11].toDouble(), p[12])
        } catch (_: Exception) { null }
    }

    // Punto 16: ayuda dentro de la aplicacion, con
    // ejemplo marcado como ejemplo.
    fun ayuda215(apartado: Int): String = when (apartado) {
        0 -> "AQUÍ ELIGES EL ACTIVO, VES QUÉ DICE LA " +
            "IA Y TU POSICIÓN EN PAPEL. EJEMPLO: SI LA " +
            "DECISIÓN DICE COMPRAR A LARGO, GANAS SI " +
            "EL PRECIO SUBE. NADA ES DINERO REAL."
        1 -> "CADA ESTRATEGIA ES UNA REGLA AUTOMÁTICA. " +
            "TOCA INACTIVA PARA ACTIVARLA SOLO EN " +
            "PAPEL. EJEMPLO: UNA ESTRATEGIA ACTIVA " +
            "PUEDE PREPARAR OPERACIONES EN PAPEL, " +
            "NUNCA CON DINERO REAL."
        2 -> "AQUÍ SIMULAS Y ABRES OPERACIONES EN " +
            "PAPEL. EJEMPLO: METES 100 EN PAPEL, SI " +
            "LLEGA AL OBJETIVO GANAS Y SI LLEGA AL " +
            "CORTE PIERDES, SIN DINERO REAL."
        3 -> "AQUÍ PONES CUÁNTO PUEDES PERDER COMO " +
            "MÁXIMO. EJEMPLO: CON RIESGO 1 % Y " +
            "CAPITAL 10.000, UNA OPERACIÓN NO " +
            "DEBERÍA PERDER MÁS DE 100."
        4 -> "AQUÍ SE CONECTAN CUENTAS DE EXCHANGES. " +
            "EL DINERO REAL SIGUE BLOQUEADO: SIN " +
            "SERVIDOR Y SIN TUS CLAVES VALIDADAS NO " +
            "SE ENVÍA NINGUNA ORDEN REAL."
        else -> "AQUÍ ESTÁ TODO LO QUE YA PASÓ: " +
            "ÓRDENES, RESULTADOS Y ACTIVIDAD EN " +
            "PAPEL, CON CUÁNTO GANASTE O PERDISTE."
    }
}
