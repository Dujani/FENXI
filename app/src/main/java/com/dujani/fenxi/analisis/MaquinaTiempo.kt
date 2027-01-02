// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis


import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.MayusculasCore
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.datos.Red
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Cobre41
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.TemporalidadPersistente143
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.diseno.cierres43
import com.dujani.fenxi.graficas.GraficosVelas
import com.dujani.fenxi.graficas.Indicadores121
import com.dujani.fenxi.graficas.LibroCompatibleGrafica
import com.dujani.fenxi.graficas.OHLCVAggregator
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.graficas.VelaOHLCV
import com.dujani.fenxi.ia.SenalIA39
import com.dujani.fenxi.ia.senalIA39
import com.dujani.fenxi.nucleo.ACTIVOS
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.nucleo.Categoria
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.nucleo.formatoPrecio
import com.dujani.fenxi.trading.AlmacenTrading
import com.dujani.fenxi.trading.Lado52
import com.dujani.fenxi.trading.Motor52
import com.dujani.fenxi.trading.PlanSalida152
import com.dujani.fenxi.trading.TamanoTicket150
import com.dujani.fenxi.trading.dinero52
import com.dujani.fenxi.datos.Ajustes
import com.dujani.fenxi.trading.Senal52
import com.dujani.fenxi.trading.TradingAgents237
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector
import com.dujani.fenxi.pantallas.BotonSeccion52
import com.dujani.fenxi.pantallas.IconoIndustrial55
import com.dujani.fenxi.pantallas.Secciones239Core

/**
 * Fase 149: MAQUINA DEL TIEMPO que agarra la entrada, el
 * objetivo y el stop ya implementados para simular esos
 * tres, complementada con la IA y con todos los algoritmos.
 *
 * No inventa otros numeros ni simula solamente el stop:
 * agarra exactamente la entrada, el objetivo y el stop que
 * FENXI ya tiene implementados (senalIA39, los mismos que se
 * muestran en las tarjetas, en las notificaciones y en el
 * simulador) y con esos tres precios reales del plan
 * reconstruye el resto de la sesion miles de veces usando
 * las velas reales del propio activo a la misma hora en sus
 * sesiones anteriores, para decir con porcentajes claros
 * que probabilidad hay de que primero toque el objetivo,
 * que probabilidad hay de que primero toque el stop y que
 * probabilidad hay de que no toque ninguno de los dos y
 * quede abierta al cierre, ademas del historial real de esa
 * misma regla sesion por sesion, cuantas veces disparo,
 * cuantas tocaron objetivo, cuantas tocaron stop y cuantas
 * quedaron abiertas, con el R promedio y un veredicto en
 * palabras claras y honesto. Se muestra en el simulador, en
 * la tarjeta de Senales, en la grafica, en la notificacion
 * y en el apartado de Analisis IA, sincronizado con la
 * temporalidad elegida, y complementandose con la IA
 * disponible en modo local, online, nube o automatico
 * segun lo elegido y disponible en ese momento, los 31
 * algoritmos de mercado, los 50 algoritmos de noticias e
 * internos, los indicadores visibles con su voto interno,
 * el aprendizaje y las noticias relevantes, para explicar
 * si el resto del mercado acompana o contradice ese plan,
 * con evidencias, confianza, riesgos y faltantes, sin que
 * la IA invente la probabilidad, sin contar dos veces la
 * misma evidencia y declarando siempre que es una
 * simulacion construida con velas recientes, nunca una
 * prediccion ni una certeza de compra o venta.
 *
 * Como se reconstruye, sin fingir: las velas reales son las
 * de la temporalidad elegida ya descargadas (las de la
 * grafica; en las demas tarjetas las velas reales de la
 * cotizacion reagrupadas a esa temporalidad cuando la
 * fuente da resolucion suficiente, y si la resolucion real
 * es mas gruesa que la elegida se declara la resolucion
 * real usada, nunca se inventan velas mas finas). Las
 * sesiones anteriores se agrupan por dia real
 * (America/Mexico_City) cuando las marcas de tiempo lo
 * permiten y se toma el resto de cada sesion desde la
 * misma hora del dia que ahora; si el historico real es
 * corto para agrupar por dia se usan las ventanas reales
 * disponibles declarando cuantas sesiones o ventanas reales
 * entraron y cuantas repeticiones se hicieron de verdad.
 * El plan se traslada a cada sesion anterior en proporcion
 * (distancias entrada-objetivo y entrada-stop como
 * fraccion de la entrada), porque el precio de otra sesion
 * no es el de hoy; lo que se conserva exacto es el plan
 * real de hoy y su relacion objetivo/riesgo. La entrada
 * tiene que tocarse primero dentro de la sesion para que
 * la regla dispare; despues manda el primer toque entre
 * objetivo y stop recorriendo vela por vela, y si una misma
 * vela toca los dos, cuenta el stop primero (criterio
 * conservador declarado: dentro de la vela no se sabe el
 * orden real). Las repeticiones son remuestreo con semilla
 * fija repetible de las sesiones o ventanas reales (miles
 * solo porque el calculo va en segundo plano y no congela;
 * el numero real hecho se declara siempre). Sin velas
 * reales suficientes no hay porcentajes: SIN DATO /
 * PROXIMAMENTE en rojo pulsable con el motivo.
 *
 * Atribucion: la idea de simular el plan entrada/objetivo/
 * stop contra sesiones anteriores se inspira en
 * Jakeschincariol/day-trader-skill (licencia MIT, copyright
 * 2026 Jake Schincariol), citado tambien en las licencias
 * de terceros dentro de la aplicacion. El codigo es propio.
 */
object MaquinaTiempo149 {

    /** Repeticiones pedidas; las hechas de verdad se
     *  declaran en el resultado (miles, en segundo plano). */
    const val REPETICIONES149 = 3000
    /** Minimo de sesiones o ventanas reales para dar
     *  porcentajes; debajo se declara SIN DATO. */
    const val MINIMO_SESIONES149 = 8
    /** Minimo de velas reales en cada resto de sesion. */
    const val MINIMO_VELAS_RESTO149 = 4

    enum class Desenlace149 { OBJETIVO, STOP, ABIERTA,
        NO_DISPARO }

    /** Una sesion o ventana real ya evaluada con la regla. */
    data class Sesion149(
        val etiqueta: String,
        val desenlace: Desenlace149,
        /** Resultado en R (riesgo entrada-stop = 1R);
         *  null si la entrada nunca se toco. */
        val r: Double?,
        val velas: Int,
        /** Fase 202: velas desde que la entrada se
         *  toco hasta el desenlace, para la duracion
         *  recomendada real; 0 si nunca disparo. */
        val velasHastaDesenlace: Int = 0
    )

    data class Resultado149(
        val simbolo: String,
        val alcista: Boolean,
        val entrada: Double,
        val objetivo: Double,
        val stop: Double,
        val temporalidad: String,
        /** Resolucion real de las velas usadas, declarada
         *  cuando es mas gruesa que la temporalidad. */
        val resolucionReal: String,
        val porDiaReal: Boolean,
        val sesionesReales: Int,
        val repeticiones: Int,
        val pctObjetivo: Double,
        val pctStop: Double,
        val pctAbierta: Double,
        val pctNoDisparo: Double,
        val historial: List<Sesion149>,
        val disparos: Int,
        val tocaronObjetivo: Int,
        val tocaronStop: Int,
        val quedaronAbiertas: Int,
        val noDispararon: Int,
        val rPromedio: Double?,
        val rPromedioSimulado: Double?,
        val veredicto: String,
        val calculadoEn: Long,
        /** Fase 224 grupo 8: proyeccion ANACRONIA
         *  1/7/30 dias del lote Rust op 8 sobre las
         *  velas reales y la ventaja de sesiones;
         *  null sin rendimientos suficientes. Sin
         *  pintar nuevo: queda en el resultado que
         *  ya consumen tarjeta y notificacion. */
        val proyeccion224: Anacronia202.Proyeccion224? =
            null
    ) {
        /** Linea corta para tarjeta, grafica y notificacion. */
        fun linea149(): String =
            "MÁQUINA DEL TIEMPO $temporalidad · OBJETIVO " +
                pct149(pctObjetivo) + " · STOP " +
                pct149(pctStop) + " · ABIERTA " +
                pct149(pctAbierta) + " · SIN DISPARO " +
                pct149(pctNoDisparo) + " · R PROMEDIO " +
                (rPromedio?.let { "%+.2fR".format(it) }
                    ?: "SIN DATO") + " · " + sesionesReales +
                (if (porDiaReal) " SESIONES REALES"
                 else " VENTANAS REALES") + " · " +
                repeticiones + " REPETICIONES"
    }

    fun pct149(v: Double): String =
        "%.0f %%".format(Locale.US, v)

    /** Plan real ya implementado: los tres precios exactos
     *  de senalIA39, sin recalcular otros numeros. */
    data class Plan149(val alcista: Boolean,
        val entrada: Double, val objetivo: Double,
        val stop: Double,
        /** Precio actual real al que la entrada, el
         *  objetivo y el stop estan referidos hoy; sirve
         *  para trasladar el plan en proporcion a cada
         *  sesion anterior sin inventar precios. */
        val precioReferencia: Double = entrada)

    fun plan149(senal: SenalIA39): Plan149 = Plan149(
        senal.alcista, senal.entrada, senal.objetivo,
        senal.stopLoss, senal.precioActual)

    private fun planValido149(p: Plan149): Boolean =
        p.entrada > 0 && p.objetivo > 0 && p.stop > 0 &&
            if (p.alcista) p.objetivo > p.entrada &&
                p.stop < p.entrada
            else p.objetivo < p.entrada && p.stop > p.entrada

    /**
     * Evalua la regla en un resto de sesion real: el plan
     * se traslada en proporcion sobre el precio de apertura
     * del resto a la misma hora (ese precio hace las veces
     * del precio actual de hoy, y la entrada, el objetivo
     * y el stop quedan a la misma distancia proporcional
     * que hoy). Primero tiene que tocarse la entrada para
     * que la regla dispare; despues manda el primer toque
     * entre objetivo y stop recorriendo vela por vela, y
     * si una misma vela toca los dos, cuenta el stop
     * primero (criterio conservador declarado: dentro de
     * la vela no se sabe el orden real). Si la entrada se
     * toca y no se toca ninguno, queda ABIERTA al cierre
     * con su R real de cierre; si la entrada nunca se
     * toca, NO_DISPARO y no cuenta en los porcentajes de
     * objetivo/stop/abierta, que suman 100 sobre los
     * disparos y se declaran asi.
     */
    fun evaluarSesion149(plan: Plan149,
        resto: List<Vela>): Sesion149 {
        val velas = resto.filter {
            it.apertura > 0 && it.maximo > 0 &&
                it.minimo > 0 && it.cierre > 0 }
            .sortedBy { it.tiempoEn }
        if (velas.isEmpty() || !planValido149(plan) ||
            plan.precioReferencia <= 0)
            return Sesion149("", Desenlace149.NO_DISPARO,
                null, 0)
        val base = velas.first().apertura
        val factor = base / plan.precioReferencia
        val entrada = plan.entrada * factor
        val objetivo = plan.objetivo * factor
        val stop = plan.stop * factor
        val riesgo = abs(entrada - stop)
        if (riesgo <= 0) return Sesion149("",
            Desenlace149.NO_DISPARO, null, velas.size)
        val dir = if (plan.alcista) 1.0 else -1.0
        val rObjetivo = dir * (objetivo - entrada) / riesgo
        var dentro = false
        var indiceEntrada202 = -1
        for ((indice202, v) in velas.withIndex()) {
            val tocaObjetivo = if (plan.alcista)
                v.maximo >= objetivo else v.minimo <= objetivo
            val tocaStop = if (plan.alcista)
                v.minimo <= stop else v.maximo >= stop
            if (!dentro) {
                val tocaEntrada = if (plan.alcista)
                    v.maximo >= entrada
                    else v.minimo <= entrada
                if (!tocaEntrada) continue
                dentro = true
                indiceEntrada202 = indice202
                // Entrada y stop en la misma vela: orden
                // real desconocido, cuenta el stop.
                if (tocaStop) return Sesion149("",
                    Desenlace149.STOP, -1.0, velas.size,
                    indice202 - indiceEntrada202 + 1)
                // Para llegar al objetivo el precio pasa
                // por la entrada: mismo toque legitimo.
                if (tocaObjetivo) return Sesion149("",
                    Desenlace149.OBJETIVO, rObjetivo,
                    velas.size,
                    indice202 - indiceEntrada202 + 1)
                continue
            }
            if (tocaStop) return Sesion149("",
                Desenlace149.STOP, -1.0, velas.size,
                indice202 - indiceEntrada202 + 1)
            if (tocaObjetivo) return Sesion149("",
                Desenlace149.OBJETIVO, rObjetivo, velas.size,
                indice202 - indiceEntrada202 + 1)
        }
        if (!dentro) return Sesion149("",
            Desenlace149.NO_DISPARO, null, velas.size)
        val cierre = velas.last().cierre
        return Sesion149("", Desenlace149.ABIERTA,
            dir * (cierre - entrada) / riesgo, velas.size,
            velas.size - indiceEntrada202)
    }

    private fun diaCdmx149(ms: Long): String {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("America/Mexico_City"))
        c.timeInMillis = ms
        return "%04d-%02d-%02d".format(Locale.US,
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH))
    }

    private fun minutoDelDia149(ms: Long): Int {
        val c = Calendar.getInstance(
            TimeZone.getTimeZone("America/Mexico_City"))
        c.timeInMillis = ms
        return c.get(Calendar.HOUR_OF_DAY) * 60 +
            c.get(Calendar.MINUTE)
    }

    /**
     * Restos de sesion reales: por dia real desde la misma
     * hora de ahora cuando hay dias suficientes; si no,
     * ventanas reales del mismo largo que el resto de hoy
     * (o de 24 velas si el resto de hoy no se conoce),
     * declarando que son ventanas y no dias. Nunca se
     * mezclan los dos criterios en un mismo resultado.
     */
    fun restosReales149(velas: List<Vela>,
        ahoraMs: Long): Pair<List<Pair<String, List<Vela>>>,
        Boolean> {
        val limpias = velas.filter {
            it.tiempoEn > 0 && it.apertura > 0 &&
                it.maximo > 0 && it.minimo > 0 &&
                it.cierre > 0 }
            .sortedBy { it.tiempoEn }
            .distinctBy { it.tiempoEn }
        if (limpias.size < MINIMO_VELAS_RESTO149)
            return emptyList<Pair<String, List<Vela>>>() to
                false
        val hoy = diaCdmx149(ahoraMs)
        val minutoAhora = minutoDelDia149(ahoraMs)
        val porDia = limpias.groupBy { diaCdmx149(it.tiempoEn) }
            .toSortedMap()
        val sesionesDia = porDia.entries
            .filter { it.key < hoy }
            .mapNotNull { (dia, vs) ->
                val resto = vs.filter {
                    minutoDelDia149(it.tiempoEn) >=
                        minutoAhora }
                if (resto.size >= MINIMO_VELAS_RESTO149)
                    dia to resto else null
            }
        if (sesionesDia.size >= MINIMO_SESIONES149)
            return sesionesDia to true
        // Ventanas reales: largo del resto de hoy si ya hay
        // velas de hoy; si no, el largo mediano de un dia
        // real disponible; minimo el minimo de velas.
        val restoHoy = porDia[hoy]?.count {
            minutoDelDia149(it.tiempoEn) >= minutoAhora }
            ?: 0
        val largoDia = porDia.values.map { it.size }
            .sorted().let {
                if (it.isEmpty()) 0 else it[it.size / 2] }
        // Resto de sesion esperado a esta hora: la parte
        // del dia que aun falta por la fraccion de velas
        // de un dia real completo.
        val restoEsperado = if (largoDia > 0)
            (largoDia * (1440 - minutoAhora) / 1440)
            else 0
        val largo = when {
            restoHoy >= MINIMO_VELAS_RESTO149 &&
                restoHoy >= restoEsperado -> restoHoy
            restoEsperado >= MINIMO_VELAS_RESTO149 ->
                restoEsperado
            largoDia >= MINIMO_VELAS_RESTO149 -> largoDia
            else -> 24
        }.coerceAtLeast(MINIMO_VELAS_RESTO149)
        // Ventanas sin solapar del historico real, sin la
        // ventana en curso (la ultima, incompleta).
        val ventanas = limpias.chunked(largo)
            .filter { it.size == largo }
            .dropLast(1)
            .mapIndexed { i, vs ->
                "VENTANA " + (i + 1) + " · " +
                    diaCdmx149(vs.first().tiempoEn) to vs }
        return ventanas to false
    }

    /** Veredicto honesto en palabras claras. */
    fun veredicto149(pctObjetivo: Double, pctStop: Double,
        pctAbierta: Double, rPromedio: Double?,
        sesiones: Int): String {
        val ventaja = pctObjetivo - pctStop
        val base = when {
            sesiones < 15 ->
                "MUESTRA CORTA: SOLO $sesiones SESIONES O " +
                    "VENTANAS REALES, EL PORCENTAJE SE MUEVE " +
                    "MUCHO CON CADA SESION NUEVA"
            abs(ventaja) < 8 ->
                "CASI UN VOLADO: OBJETIVO Y STOP SALEN " +
                    "PAREJOS EN LAS SESIONES REALES"
            ventaja >= 25 ->
                "EL OBJETIVO SE TOCA PRIMERO MUCHO MAS " +
                    "SEGUIDO QUE EL STOP EN LAS SESIONES " +
                    "REALES"
            ventaja > 0 ->
                "EL OBJETIVO SE TOCA PRIMERO ALGO MAS " +
                    "SEGUIDO QUE EL STOP EN LAS SESIONES " +
                    "REALES"
            ventaja <= -25 ->
                "EL STOP SE TOCA PRIMERO MUCHO MAS SEGUIDO " +
                    "QUE EL OBJETIVO EN LAS SESIONES REALES: " +
                    "ESTE PLAN, TAL CUAL, SALIO MAL PARADO"
            else ->
                "EL STOP SE TOCA PRIMERO ALGO MAS SEGUIDO " +
                    "QUE EL OBJETIVO EN LAS SESIONES REALES"
        }
        val r = when {
            rPromedio == null -> ""
            rPromedio > 0.15 ->
                " Y EL R PROMEDIO HISTORICO ES POSITIVO"
            rPromedio < -0.15 ->
                " Y EL R PROMEDIO HISTORICO ES NEGATIVO"
            else -> " Y EL R PROMEDIO HISTORICO QUEDA " +
                "CERCA DE CERO"
        }
        val abierta = if (pctAbierta >= 40)
            ". OJO: EN MUCHAS SESIONES NO TOCA NINGUNO Y " +
                "QUEDA ABIERTA AL CIERRE" else ""
        return base + r + abierta +
            ". SIMULACION CON VELAS RECIENTES, NO " +
            "PREDICCION NI CERTEZA DE COMPRA O VENTA"
    }

    /**
     * Calculo completo. Null honesto si no hay plan valido
     * o no hay sesiones/ventanas reales suficientes; el
     * motivo lo declara quien pinta con motivoSinDato149.
     * Semilla fija repetible: misma entrada, mismo
     * resultado, para poder comprobarlo.
     */
    fun calcular149(simbolo: String, plan: Plan149,
        velas: List<Vela>, temporalidad: String,
        resolucionReal: String = temporalidad,
        ahoraMs: Long = System.currentTimeMillis(),
        repeticiones: Int = REPETICIONES149):
        Resultado149? {
        if (!planValido149(plan)) return null
        val (restos, porDia) = restosReales149(velas, ahoraMs)
        if (restos.size < MINIMO_SESIONES149) return null
        val historial = restos.map { (etiqueta, resto) ->
            evaluarSesion149(plan, resto)
                .copy(etiqueta = etiqueta) }
        val disparos = historial.count {
            it.desenlace != Desenlace149.NO_DISPARO }
        if (disparos == 0) return null
        // Miles de repeticiones remuestreando las sesiones
        // reales con semilla fija; cada repeticion es una
        // sesion real elegida al azar, no una vela inventada.
        val semilla = (simbolo + "|" + temporalidad + "|" +
            (plan.entrada * 10000).roundToInt() + "|" +
            (plan.objetivo * 10000).roundToInt() + "|" +
            (plan.stop * 10000).roundToInt() + "|" +
            historial.size).hashCode().toLong()
        val azar = Random(semilla)
        var obj = 0; var stp = 0; var abi = 0; var noD = 0
        var sumaR = 0.0; var conR = 0
        repeat(repeticiones.coerceAtLeast(1)) {
            val s = historial[azar.nextInt(historial.size)]
            when (s.desenlace) {
                Desenlace149.OBJETIVO -> obj++
                Desenlace149.STOP -> stp++
                Desenlace149.ABIERTA -> abi++
                Desenlace149.NO_DISPARO -> noD++
            }
            s.r?.let { sumaR += it; conR++ }
        }
        val total = repeticiones.coerceAtLeast(1).toDouble()
        // Objetivo + stop + abierta suman 100 sobre las
        // repeticiones donde la entrada se toco; el no
        // disparo se declara aparte con su porcentaje
        // sobre todas las repeticiones.
        val disparadas = (obj + stp + abi).toDouble()
        if (disparadas == 0.0) return null
        val pctO = obj / disparadas * 100
        val pctS = stp / disparadas * 100
        val pctA = abi / disparadas * 100
        val pctN = noD / total * 100
        val rHist = historial.mapNotNull { it.r }
            .takeIf { it.isNotEmpty() }?.average()
        // Fase 224 grupo 8: proyeccion ANACRONIA con
        // los rendimientos reales de las velas
        // usadas, escalados a dia por la resolucion
        // real (mediana entre marcas de tiempo) y
        // el impacto de la ventaja objetivo-stop
        // con el signo del plan.
        val velasOrdenadas224 = velas.filter {
            it.cierre > 0 }.sortedBy { it.tiempoEn }
        val rendimientos224 = velasOrdenadas224
            .zipWithNext { a, b ->
                (b.cierre - a.cierre) / a.cierre }
        val deltas224 = velasOrdenadas224
            .zipWithNext { a, b -> b.tiempoEn - a.tiempoEn }
            .filter { it > 0 }.sorted()
        val velasPorDia224 = if (deltas224.isEmpty())
            1.0 else 86_400_000.0 /
                deltas224[deltas224.size / 2].toDouble()
        val proyeccion224 = Anacronia202.proyeccion224(
            precio = plan.precioReferencia,
            rendimientosPorVela = rendimientos224,
            velasPorDia = velasPorDia224,
            impacto = ((pctO - pctS) / 100.0) *
                if (plan.alcista) 1.0 else -1.0)
        return Resultado149(
            simbolo = simbolo, alcista = plan.alcista,
            entrada = plan.entrada, objetivo = plan.objetivo,
            stop = plan.stop, temporalidad = temporalidad,
            resolucionReal = resolucionReal,
            porDiaReal = porDia,
            sesionesReales = historial.size,
            repeticiones = repeticiones.coerceAtLeast(1),
            pctObjetivo = pctO, pctStop = pctS,
            pctAbierta = pctA, pctNoDisparo = pctN,
            historial = historial, disparos = disparos,
            tocaronObjetivo = historial.count {
                it.desenlace == Desenlace149.OBJETIVO },
            tocaronStop = historial.count {
                it.desenlace == Desenlace149.STOP },
            quedaronAbiertas = historial.count {
                it.desenlace == Desenlace149.ABIERTA },
            noDispararon = historial.count {
                it.desenlace == Desenlace149.NO_DISPARO },
            rPromedio = rHist,
            rPromedioSimulado = if (conR > 0)
                sumaR / conR else null,
            veredicto = veredicto149(pctO, pctS, pctA,
                rHist, historial.size),
            calculadoEn = ahoraMs,
            proyeccion224 = proyeccion224)
    }

    /** Motivo honesto cuando no hay resultado. */
    fun motivoSinDato149(plan: Plan149?,
        velas: List<Vela>, ahoraMs: Long =
            System.currentTimeMillis()): String = when {
        plan == null ->
            "PRÓXIMAMENTE · SIN SEÑAL DEL SIMULADOR DE " +
                "AUTO TRADING TODAVIA (SIN PRECIO REAL O " +
                "SIN SERIE SUFICIENTE, LA MISMA QUE DICE " +
                "SIN SERIE SUFICIENTE PARA SEÑAL) Y SIN " +
                "PLAN ELEGIBLE GUARDADO: NO HAY ENTRADA, " +
                "OBJETIVO NI STOP QUE SIMULAR"
        !planValido149(plan) ->
            "PRÓXIMAMENTE · EL PLAN ACTUAL NO TIENE " +
                "OBJETIVO Y STOP A LADOS OPUESTOS DE LA " +
                "ENTRADA, NO SE SIMULA UN PLAN ROTO"
        velas.size < MINIMO_VELAS_RESTO149 ->
            "PRÓXIMAMENTE · SIN VELAS REALES SUFICIENTES " +
                "DE ESTE ACTIVO TODAVIA (" + velas.size +
                " VELAS); NO SE INVENTAN PORCENTAJES"
        else -> {
            val (restos, _) = restosReales149(velas, ahoraMs)
            // Fase 164: con velas suficientes no es un
            // PRÓXIMAMENTE genérico: se declara el dato
            // exacto que falta traer, histórico de
            // sesiones anteriores a la misma hora.
            "FALTA TRAER HISTÓRICO: " + restos.size +
                " DE " + MINIMO_SESIONES149 +
                " SESIONES O VENTANAS REALES A LA MISMA " +
                "HORA CON " + velas.size + " VELAS " +
                "CARGADAS; AL TRAERLO SE CALCULA CON LA " +
                "MUESTRA DECLARADA, SIN INVENTAR"
        }
    }

    // Ultimo resultado calculado por simbolo, para la
    // notificacion: usa el ultimo ya calculado o declara
    // sin dato, sin bloquear el envio ni recalcular ahi.
    private val ultimo149 =
        ConcurrentHashMap<String, Resultado149>()

    fun guardarUltimo149(r: Resultado149) {
        ultimo149[r.simbolo.uppercase()] = r
    }

    /** Fase 173: ultimo resultado real guardado por
     *  simbolo para aprendizaje y memoria; null
     *  honesto si aun no se calculo con velas reales. */
    fun ultimoResultado173(simbolo: String):
        Resultado149? = ultimo149[simbolo.uppercase()]

    // Fase 207: ultima decision con todo por simbolo,
    // misma fuente unica para el resumen de Auto
    // Trading y el Detalle de Activo.
    private val ultimaDecision207 =
        ConcurrentHashMap<String,
            Anacronia203.Resultado203>()

    fun guardarDecision207(simbolo: String,
        r: Anacronia203.Resultado203) {
        ultimaDecision207[simbolo.uppercase()] = r
    }

    fun ultimaDecision207(simbolo: String):
        Anacronia203.Resultado203? =
        ultimaDecision207[simbolo.uppercase()]

    fun ultimoTexto149(simbolo: String): String =
        ultimo149[simbolo.uppercase()]?.linea149()
            ?: ("MÁQUINA DEL TIEMPO · PRÓXIMAMENTE · SIN " +
                "RESULTADO CALCULADO TODAVIA PARA " +
                simbolo.uppercase() +
                "; ABRE SENALES O ANALISIS IA PARA " +
                "CALCULARLO CON VELAS REALES")

    /**
     * Complemento con IA y todos los algoritmos sin contar
     * dos veces la misma evidencia: reusa el consenso por
     * grupos de Complemento128 (indicadores visibles con
     * voto interno, 31 algoritmos de mercado, algoritmos
     * internos y de noticias hasta 50, noticias relevantes,
     * IA disponible, aprendizaje y miedo/codicia, ya sin
     * duplicar VWAP/Ichimoku/Bollinger) y lo contrasta con
     * la direccion del plan. La IA no inventa la
     * probabilidad: la probabilidad sale solo de las
     * sesiones reales; esto solo explica si el resto del
     * mercado acompana o contradice el plan.
     */
    data class Complemento149(
        val acompana: Boolean?,
        val texto: String,
        val evidencias: List<String>,
        val riesgos: List<String>,
        val faltantes: List<String>,
        val confianza: Double?
    )

    fun complementar149(plan: Plan149,
        complemento: Complemento128.Resultado?,
        modoIAElegido: String,
        iaDetalle: String): Complemento149 {
        val dir = if (plan.alcista) 1 else -1
        val evidencias = mutableListOf<String>()
        val riesgos = mutableListOf<String>()
        val faltantes = mutableListOf<String>()
        var aFavor = 0; var enContra = 0
        complemento?.grupos?.forEach { g ->
            val p = g.puntuacion
            if (p == null) {
                faltantes += g.nombre + ": " + g.detalle
            } else {
                val favor = (p > 10 && dir > 0) ||
                    (p < -10 && dir < 0)
                val contra = (p < -10 && dir > 0) ||
                    (p > 10 && dir < 0)
                when {
                    favor -> { aFavor++; evidencias +=
                        g.nombre + " " + g.conDato + "/" +
                            g.total + " CON DATO REAL: " +
                            "%+.0f".format(p) +
                            " ACOMPANA EL PLAN" }
                    contra -> { enContra++; riesgos +=
                        g.nombre + " " + g.conDato + "/" +
                            g.total + " CON DATO REAL: " +
                            "%+.0f".format(p) +
                            " CONTRADICE EL PLAN" }
                    else -> evidencias += g.nombre + " " +
                        g.conDato + "/" + g.total +
                        " CON DATO REAL: " +
                        "%+.0f".format(p) +
                        " NEUTRO FRENTE AL PLAN"
                }
            }
        }
        if (complemento == null) faltantes +=
            "COMPLEMENTO CONJUNTO: FALTA EL CONSENSO " +
                "DE INDICADORES, ALGORITMOS, NOTICIAS " +
                "E IA DE ESTE ACTIVO TODAVIA"
        if ((complemento?.duplicadosQuitados ?: 0) > 0)
            evidencias += complemento!!.duplicadosQuitados
                .toString() + " ALGORITMO(S) EQUIVALENTE(S) " +
                "A INDICADORES NO VOTARON DOS VECES"
        val modo = modoIAElegido.uppercase()
            .replace("Á", "A").ifBlank { "AUTOMATICO" }
        evidencias += "IA EN MODO " + modo + ": " +
            iaDetalle.ifBlank {
                "SIN ANALISIS IA RECIENTE DE ESTE ACTIVO; " +
                    "LA PROBABILIDAD NO LA INVENTA LA IA, " +
                    "SALE SOLO DE LAS SESIONES REALES" }
        val consenso = complemento?.consenso
        val acompana = when {
            consenso == null -> null
            abs(consenso) < 18 -> null
            (consenso > 0) == plan.alcista -> true
            else -> false
        }
        val texto = when (acompana) {
            true -> "EL RESTO DEL MERCADO ACOMPANA ESTE " +
                "PLAN: CONSENSO CONJUNTO " +
                "%+.0f".format(consenso ?: 0.0) +
                " EN LA MISMA DIRECCION (" + aFavor +
                " GRUPOS A FAVOR, " + enContra +
                " EN CONTRA)"
            false -> "EL RESTO DEL MERCADO CONTRADICE " +
                "ESTE PLAN: CONSENSO CONJUNTO " +
                "%+.0f".format(consenso ?: 0.0) +
                " EN DIRECCION CONTRARIA (" + aFavor +
                " GRUPOS A FAVOR, " + enContra +
                " EN CONTRA); LA SIMULACION DE SESIONES " +
                "NO CAMBIA POR ESO, PERO EL RIESGO SUBE"
            null -> if (consenso == null)
                "PRÓXIMAMENTE · SIN CONSENSO CONJUNTO CON " +
                    "DATOS REALES TODAVIA PARA DECIR SI EL " +
                    "MERCADO ACOMPANA O CONTRADICE EL PLAN"
            else "EL RESTO DEL MERCADO ESTA PAREJO " +
                "FRENTE A ESTE PLAN: CONSENSO CONJUNTO " +
                "%+.0f".format(consenso) + " SIN VENTAJA " +
                "CLARA (" + aFavor + " GRUPOS A FAVOR, " +
                enContra + " EN CONTRA)"
        }
        return Complemento149(acompana, texto, evidencias,
            riesgos, faltantes, complemento?.confianza)
    }
}

/**
 * Velas reales de la cotizacion reagrupadas a la
 * temporalidad elegida cuando la resolucion real lo
 * permite; si las velas reales son mas gruesas que la
 * temporalidad se usan tal cual y se declara su
 * resolucion real estimada, nunca se inventan velas
 * mas finas. Devuelve velas y resolucion declarada.
 */
fun velasParaMaquina149(q: Quote?,
    temporalidad: String): Pair<List<Vela>, String> =
    velasParaMaquina149(q?.velas ?: emptyList(),
        temporalidad)

fun velasParaMaquina149(velasBase: List<Vela>,
    temporalidad: String): Pair<List<Vela>, String> {
    val base = velasBase.filter {
        it.tiempoEn > 0 && it.cierre > 0 }
        .sortedBy { it.tiempoEn }
    if (base.size < 2) return base to temporalidad
    val duracion = GraficosVelas.duracionMs(temporalidad)
    val pasoReal = base.zipWithNext { a, b ->
        b.tiempoEn - a.tiempoEn }.filter { it > 0 }
        .sorted().let {
            if (it.isEmpty()) duracion else it[it.size / 2] }
    if (pasoReal <= duracion) {
        val reagrupadas = OHLCVAggregator.desdeVelas(
            base.map { VelaOHLCV(it.tiempoEn, it.apertura,
                it.maximo, it.minimo, it.cierre,
                if (it.volumen > 0) it.volumen else null) },
            temporalidad).map { it.aVela() }
        return reagrupadas to temporalidad
    }
    val resolucion = when {
        pasoReal >= 86_400_000L -> "1D"
        pasoReal >= 14_400_000L -> "4H"
        pasoReal >= 3_600_000L -> "1H"
        pasoReal >= 1_800_000L -> "30M"
        pasoReal >= 900_000L -> "15M"
        pasoReal >= 300_000L -> "5M"
        pasoReal >= 30_000L -> "30S"
        else -> "15S"
    }
    return base to resolucion
}

/**
 * Panel industrial de la maquina del tiempo. Calcula en
 * segundo plano con cache por activo + temporalidad +
 * plan (calculoSegundoPlano92, Dispatchers.Default), asi
 * no congela Senales, la grafica ni el simulador y se
 * recalcula al cambiar la temporalidad elegida o el plan.
 * [completo] muestra historial sesion por sesion y el
 * complemento; la version compacta es para la tarjeta de
 * Senales y la grafica. Sin dato: PROXIMAMENTE rojo
 * pulsable con el motivo, sin porcentajes inventados.
 */
@Composable
fun PanelMaquinaTiempo149(state: UiState, def: AssetDef,
    velas: List<Vela>? = null,
    resolucionReal: String? = null,
    complemento: Complemento128.Resultado? = null,
    completo: Boolean = true,
    compacto: Boolean = false,
    velasCrudas: List<Vela>? = null) {
    val temporalidad = TemporalidadPersistente143.actual
    val q = state.quotes[def.id]
    // Fase 149: historico real largo de esta
    // temporalidad en segundo plano, con cache de 5
    // minutos por activo y temporalidad, para tener
    // sesiones anteriores completas a la misma hora sin
    // descargar en cada recomposicion ni congelar.
    var historico149 by remember(def.id, temporalidad) {
        mutableStateOf<List<Vela>>(emptyList()) }
    LaunchedEffect(def.id, temporalidad) {
        // Fase 197: clave nueva, sin reutilizar
        // historico guardado de otro instrumento.
        val claveHist = "197|" + def.id + "|" +
            temporalidad
        val guardado = CacheHistorico149.mapa[claveHist]
        if (guardado != null &&
            System.currentTimeMillis() - guardado.first <
                5 * 60_000L) {
            historico149 = guardado.second
        } else {
            val traidas = withContext(Dispatchers.IO) {
                runCatching {
                    Red.velasMaquina149(def, temporalidad)
                }.getOrDefault(emptyList()) }
            if (traidas.isNotEmpty()) {
                CacheHistorico149.mapa[claveHist] =
                    System.currentTimeMillis() to traidas
                historico149 = traidas
            }
        }
    }
    val senal = senalIA39(def, q)
    // Fase 224 agregado (capturas XRP 4H de Dujani):
    // causa de que ANACRONIA no concordara con el
    // simulador de Auto Trading: aqui el plan salia
    // del plan guardado 152 o de senalIA39, cuya
    // entrada es precio mas/menos riesgo por
    // volatilidad (XRP $0.7276), mientras el simulador
    // usa Motor52.senal con entrada igual al precio
    // real (XRP $0.74, stop $0.76, objetivo $0.71) y
    // Dujani confirmo que el simulador es el correcto.
    // Desde ahora ANACRONIA debajo de las graficas de
    // Noticias, Mercado y Secciones usa exactamente
    // la misma fuente del simulador, sin tocarlo:
    // mismo activo (def), mismo precio actual (la
    // cotizacion del activo o, si falta, la del mismo
    // simbolo en ACTIVOS, como precios() en Auto
    // Trading), misma serie cierres43 y la misma
    // funcion Motor52.senal. La temporalidad sigue
    // siendo la persistente unica compartida para las
    // velas y sesiones; Motor52.senal no recibe
    // temporalidad tampoco en el simulador.
    val precioSim224 = q?.precio ?: ACTIVOS
        .firstOrNull { it.simbolo == def.simbolo }
        ?.let { state.quotes[it.id]?.precio }
    val senalSim224 = precioSim224?.let {
        Motor52.senal(def.simbolo,
            cierres43(state, def.id), it) }
    // Fase 152: el plan de salida elegible guardado
    // sigue existiendo para el ticket y las alertas;
    // en ANACRONIA solo manda si el simulador todavia
    // no tiene senal (sin precio o serie corta), y se
    // declara abajo con difiereDeSenal152. Con senal
    // del simulador, entrada, stop, objetivo y
    // direccion son los suyos, sin otro plan encima.
    val ctx152 = androidx.compose.ui.platform
        .LocalContext.current
    val planGuardado152 = remember(def.id) {
        PlanSalida152.elegido152(ctx152, def.id) }
    val plan = senalSim224?.let {
        MaquinaTiempo149.Plan149(
            alcista = it.direccion != "SHORT",
            entrada = it.entrada,
            objetivo = it.takeProfit,
            stop = it.stopLoss,
            precioReferencia = it.precio) }
        ?: planGuardado152?.let {
            PlanSalida152.plan149De152(it,
                q?.precio ?: it.entrada) }
    val (velasBase149, resolucionBase149) = when {
        velas != null -> velas to
            (resolucionReal ?: temporalidad)
        velasCrudas != null ->
            velasParaMaquina149(velasCrudas, temporalidad)
        else -> velasParaMaquina149(q, temporalidad)
    }
    // El historico largo real manda cuando trae mas
    // sesiones que las velas ya descargadas.
    val (velasUsadas, resolucion) =
        if (historico149.size > velasBase149.size)
            historico149 to temporalidad
        else velasBase149 to resolucionBase149
    var motivoAbierto by remember(def.id, temporalidad) {
        mutableStateOf(false) }
    val clave = "mt149|" + def.id + "|" + temporalidad +
        "|" + resolucion + "|" + velasUsadas.size + "|" +
        (velasUsadas.lastOrNull()?.tiempoEn ?: 0L) + "|" +
        (velasUsadas.lastOrNull()?.cierre?.times(1000)
            ?.toLong() ?: 0L) + "|" +
        (plan?.entrada?.times(10000)?.toLong() ?: 0L) +
        "|" + (plan?.objetivo?.times(10000)?.toLong()
            ?: 0L) + "|" +
        (plan?.stop?.times(10000)?.toLong() ?: 0L)
    val resultado = calculoSegundoPlano92(clave,
        null as MaquinaTiempo149.Resultado149?) {
        plan?.let {
            MaquinaTiempo149.calcular149(def.simbolo, it,
                velasUsadas, temporalidad, resolucion)
        }?.also { MaquinaTiempo149.guardarUltimo149(it) }
    }
    // Fase 159 ANACRONIA tal cual la imagen aprobada:
    // debajo de la tarjeta de senal (Entrar, Cobrar
    // ganancia y Cortar perdida una sola vez arriba),
    // sin tarjeta Maquina del Tiempo separada
    // repitiendo precios y sin apartado como sales.
    var detalle159 by remember(def.id, temporalidad) {
        mutableStateOf(false) }
    // Fase 165: sin contorno exterior ANACRONÍA, título
    // y botones directos; altura de botones adaptada a
    // la letra y fuente sin placas grandes ni cortada.
    Column(Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        // Fase 177: ANACRONIA justamente en medio, no a
        // la izquierda ni a la derecha; temporalidad y
        // activo aparte a la derecha sin moverla.
        Box(Modifier.fillMaxWidth()) {
            Text("ANACRONÍA", color = Ambar41,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
            Text(temporalidad + " · " + def.simbolo,
                color = Suave43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(
                    Alignment.CenterEnd))
        }
        val r = resultado
        if (plan == null || r == null) {
            Chip43("PRÓXIMAMENTE · SIN DATO SUFICIENTE",
                color = Rojo43,
                modifier = Modifier.fillMaxWidth()) {
                motivoAbierto = !motivoAbierto }
            if (motivoAbierto) Text(
                MaquinaTiempo149.motivoSinDato149(plan,
                    velasUsadas),
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            else Text("TOCA PARA VER EL MOTIVO · " +
                "TEMPORALIDAD " + temporalidad + " · " +
                velasUsadas.size + " VELAS REALES",
                color = Suave43, fontSize = 12.sp)
            return@Column
        }
        // (cierre columna fase 165 al final)
        val ganancia = abs(plan.objetivo - plan.entrada)
        val perdida = abs(plan.entrada - plan.stop)
        // Fase 202: en criptomonedas no hay contrato;
        // el monto va con el apalancamiento elegido en
        // Ajustes y el tamano real ya implementado
        // (TamanoTicket150: capital, riesgo, tope,
        // orden maxima, efectivo tras colchon y margen
        // por apalancamiento), en la moneda elegida, y
        // recalcula al cambiar el ajuste. Acciones por
        // cada accion y el resto por cada contrato.
        val estadoTrading202 = remember(def.id) {
            AlmacenTrading.cargar(ctx152) }
        val montos202 = if (
            def.categoria == Categoria.CRIPTO) {
            val datos202 = TamanoTicket150.Datos150(
                simbolo = def.simbolo,
                lado = if (plan.alcista) Lado52.LONG
                    else Lado52.SHORT,
                precioReal = q?.precio,
                entrada = plan.entrada, stop = plan.stop,
                objetivo = plan.objetivo,
                fraccionable = TamanoTicket150
                    .fraccionable150(def),
                categoriaTexto = def.categoria.etiqueta
                    .uppercase(),
                fuentePlan = "ANACRONIA FASE 202")
            val ticket202 = TamanoTicket150.calcular150(
                datos202,
                TamanoTicket150.limitesDesde150(
                    estadoTrading202))
            Anacronia202.montosCripto202(
                ticket202.cantidad, ticket202.montoUsd,
                Motor52.apalEfectivo(estadoTrading202),
                plan.entrada, plan.objetivo, plan.stop)
        } else null
        val unidad = when (def.categoria) {
            Categoria.ACCIONES -> "POR CADA ACCIÓN"
            Categoria.CRIPTO -> montos202?.let {
                Anacronia202.textoApal202(
                    it.apalancamiento) }
                ?: "SIN TAMAÑO CON TUS AJUSTES"
            else -> "POR CADA CONTRATO" }
        val ganas202 = montos202?.ganas ?: ganancia
        val pierdes202 = montos202?.pierdes ?: perdida
        // Fase 175: ANACRONIA con el diseno de la
        // imagen izquierda: cada renglon es un boton
        // con su contorno (arriesgas ganas/pierdes,
        // historial toco/no toco, analisis
        // ganadora/perdedora, operacion recomendada,
        // cerrar operacion, confirmacion de entrada y
        // NO ENTRAR/COMPRAR/VENDER), altura y ancho
        // uniformes conforme a la letra de 13 sp, sin
        // botones altos ni anchos de mas y sin cortar
        // el texto: misma anchura completa y misma
        // altura minima para todos, y solo crece si
        // el texto envuelve a otra linea. Tocar sigue
        // abriendo el detalle.
        // Fase 250: ANACRONIA en botones de tres
        // columnas como Secciones. fila159 ya no pinta
        // placas anchas: recoge cada apartado separado,
        // sin unificar ninguno, y la rejilla de abajo
        // los pinta con BotonSeccion52 e
        // IconoIndustrial55, mismo alto, ancho, relieve
        // y contorno que Secciones. Tocar un boton
        // despliega su texto completo tal cual.
        data class Apartado250(val nombre: String,
            val valor: String, val color: Color)
        val apartados250 = mutableListOf<Apartado250>()
        var seleccionado250 by remember(def.id,
            temporalidad) { mutableStateOf(-1) }
        fun fila159(nombre: String, valor: String,
                    color: Color,
                    unaLinea177: Boolean = false) {
            apartados250 += Apartado250(nombre, valor,
                color)
        }
        fun iconoApartado250(nombre: String):
                ImageVector =
            when (Anacronia250Core.icono250(nombre)) {
                "decision" -> Icons.Filled.Gavel
                "confirmacion" -> Icons.Filled.FactCheck
                "posicion" ->
                    Icons.Filled.AccountBalanceWallet
                "direccion" -> Icons.Filled.AltRoute
                "objetivo" -> Icons.Filled.TrackChanges
                "favor" -> Icons.Filled.ThumbUp
                "contra" -> Icons.Filled.ThumbDown
                "invalidacion" -> Icons.Filled.Warning
                "ganas" -> Icons.Filled.TrendingUp
                "pierdes" -> Icons.Filled.TrendingDown
                "toco" -> Icons.Filled.TrackChanges
                "neutro" -> Icons.Filled.SwapHoriz
                "noToco" -> Icons.Filled.TrendingDown
                "operacion" -> Icons.Filled.Schedule
                "cerrar" -> Icons.Filled.AccessTime
                "tamano" -> Icons.Filled.Tune
                else -> Icons.Filled.Psychology
            }
        // Fase 202: solo GANAS y PIERDES, sin la
        // palabra ARRIESGAS, por orden de Dujani.
        // Fase 203: ANACRONIA con todo. El complemento
        // conjunto (indicadores, 68 algoritmos por
        // familias sin doble voto, noticias, IA,
        // aprendizaje y miedo/codicia) se calcula aqui
        // arriba, no solo al abrir el detalle, porque la
        // direccion final sale de todos los grupos.
        val ia203 = state.iaAnalisis?.takeIf {
            it.assetId == def.id &&
                System.currentTimeMillis() -
                    it.generadoEn < 2L * 3600_000 }
        val complemento203 = complemento ?:
            calculoSegundoPlano92(
                "comp203|" + def.id + "|" + temporalidad +
                    "|" + velasUsadas.size + "|" +
                    (velasUsadas.lastOrNull()?.tiempoEn
                        ?: 0L),
                null as Complemento128.Resultado?) {
                val serie203 = velasUsadas.map { it.cierre }
                    .filter { it > 0 }
                val noticias203 = state.expedientes
                    .filter { e -> def.id in e.activos ||
                        e.titulo.contains(def.simbolo, true) }
                val impacto203 = if (noticias203.isEmpty())
                    null else noticias203.map { e ->
                        when (e.tono) {
                            "Positivo" -> 100.0
                            "Negativo" -> -100.0
                            else -> 0.0 } }.average()
                val senal203 = senalIA39(def, q)
                val algoritmos203 = Algoritmos31.calcular(
                    serie203, velasUsadas,
                    state.miedoCodicia?.valor,
                    impactoNoticias = impacto203)
                Complemento128.calcular(
                    indicadores = com.dujani.fenxi.graficas
                        .Indicadores121.voto(
                            velasUsadas.map {
                                com.dujani.fenxi.graficas
                                    .VelaOHLCV(it.tiempoEn,
                                        it.apertura,
                                        it.maximo, it.minimo,
                                        it.cierre,
                                        if (it.volumen > 0)
                                            it.volumen
                                        else null) })
                        .componentes,
                    algoritmos = algoritmos203,
                    noticiasImpacto = impacto203,
                    noticiasDetalle = if (
                        noticias203.isEmpty())
                        "SIN NOTICIAS RELEVANTES DE " +
                            def.simbolo + " (CONGRESO, " +
                            "EDGAR, GANANCIAS, CALENDARIO " +
                            "Y SENTIMIENTO SIN DATO DEL " +
                            "ACTIVO TODAVIA)"
                        else noticias203.size.toString() +
                            " NOTICIA(S) DEL ACTIVO · " +
                            "IMPACTO OFICIAL Y RECIENTE, " +
                            "CONGRESO, EDGAR, GANANCIAS, " +
                            "CALENDARIO Y SENTIMIENTO EN " +
                            "UN SOLO VOTO",
                    iaPuntuacion = ia203?.puntuacion
                        ?.toDouble() ?: senal203?.let {
                            (if (it.alcista) 1.0 else -1.0) *
                                it.fuerza },
                    iaDetalle = ia203?.let {
                        it.proveedor + " · " + it.modelo +
                            " · " + it.sesgo }
                        ?: senal203?.let {
                            "IA LOCAL DE LA APP · SESGO " +
                                if (it.alcista) "ALCISTA"
                                else "BAJISTA" }
                        ?: ("SIN COTIZACION REAL DE " +
                            def.simbolo + " TODAVIA"),
                    aprendizaje = listOf(
                        AprendizajeAvanzado91
                            .transformerProfundo(serie203),
                        AprendizajeAvanzado91
                            .refuerzoProfundo(serie203),
                        AprendizajeAvanzado91
                            .autosupervisado(serie203),
                        AprendizajeAvanzado91
                            .federadoLocal(algoritmos203
                                .mapNotNull {
                                    it.puntuacion })),
                    miedoCodicia = state.miedoCodicia?.valor)
            }
        // Grupos extra reales: sesiones simuladas,
        // flujo masivo (derivados funding, libro
        // demanda/oferta y ballenas en un solo voto) y
        // calendario proximo como riesgo declarado.
        val sesiones203 = if (r.disparos > 0)
            ((r.pctObjetivo - r.pctStop) *
                if (plan.alcista) 1 else -1)
                .coerceIn(-100.0, 100.0) else null
        val prof203 = state.flujos?.profundidad
            ?.takeIf { it.par.contains(def.simbolo, true) }
        val libro203 = prof203?.let {
            val compras = it.compras1Pct + it.compras2Pct
            val ventas = it.ventas1Pct + it.ventas2Pct
            if (compras + ventas > 0)
                (compras - ventas) / (compras + ventas) *
                    100 else null }
        val derivados203 = state.flujos?.interesAbierto
            ?.firstOrNull {
                it.simbolo.contains(def.simbolo, true) }
            ?.fundingRate?.let {
                (-it * 100000).coerceIn(-100.0, 100.0) }
        val ballenas203 = state.movimientosBallenas
            .filter { it.assetId == def.id }
        val ballenasVoto203 = if (ballenas203.isEmpty())
            null else {
            val compra = ballenas203.filter {
                it.tipo.name == "COMPRA_GRANDE" ||
                    it.tipo.name == "DESDE_EXCHANGE" }
                .sumOf { it.valorUsd ?: it.cantidad }
            val venta = ballenas203.filter {
                it.tipo.name == "VENTA_GRANDE" ||
                    it.tipo.name == "HACIA_EXCHANGE" }
                .sumOf { it.valorUsd ?: it.cantidad }
            if (compra + venta > 0)
                (compra - venta) / (compra + venta) * 100
            else null }
        val grupos203 = mutableListOf<Anacronia203
            .Grupo203>()
        complemento203?.grupos?.forEach { g ->
            grupos203 += Anacronia203.Grupo203(
                g.nombre, g.puntuacion, g.peso,
                g.conDato.toString() + "/" + g.total +
                    " CON DATO · " + g.detalle) }
        if (complemento203 == null) grupos203 +=
            Anacronia203.Grupo203(
                "COMPLEMENTO CONJUNTO", null, 1.0,
                "CALCULANDO CON DATOS REALES TODAVIA")
        grupos203 += Anacronia203.Grupo203(
            "SIMULACION DE SESIONES", sesiones203, 1.2,
            r.sesionesReales.toString() + " SESIONES · " +
                r.disparos + " ACTIVADAS · GANADORA Y " +
                "PERDEDORA SON HISTORIAL, NO CERTEZA")
        grupos203 += Anacronia203.grupoFlujo203(
            derivados203, libro203, ballenasVoto203,
            listOfNotNull(
                derivados203?.let {
                    "DERIVADOS FUNDING CON DATO" },
                libro203?.let {
                    "LIBRO DEMANDA/OFERTA CON DATO" },
                ballenasVoto203?.let {
                    ballenas203.size.toString() +
                        " MOVIMIENTO(S) DE BALLENAS" })
                .joinToString(" · ").ifBlank {
                    "SIN DERIVADOS, LIBRO NI BALLENAS " +
                        "DE " + def.simbolo +
                        " CARGADOS TODAVIA" })
        // Fase 223 agregado: ANACRONIA con TODOS los
        // recursos disponibles sin excepcion: precios y
        // montos reales (precio, variacion, entrada,
        // objetivo, corte, ganas/pierdes) y aprendizaje
        // y memoria medidos, cada uno un solo voto de
        // grupo sin doble voto; sin dato, motivo exacto.
        val precio223 = q?.precio
        val montosVoto223 = if (precio223 != null &&
                precio223 > 0) {
            val var223 = (q?.variacion24h ?: 0.0)
                .coerceIn(-10.0, 10.0) * 6
            val rr223 = if (pierdes202 > 0)
                ((ganas202 / pierdes202) - 1.0)
                    .coerceIn(-1.0, 1.0) * 25 else 0.0
            val dir223 = if (plan.alcista) 1.0 else -1.0
            (var223 + rr223 * dir223).coerceIn(-100.0, 100.0)
        } else null
        grupos203 += Anacronia203.Grupo203(
            "PRECIOS Y MONTOS", montosVoto223, 1.0,
            if (precio223 != null)
                "PRECIO REAL " + precio223 +
                    " · VARIACION 24H " +
                    (q?.variacion24h ?: 0.0) +
                    " % · GANAS/PIERDES DEL PLAN " +
                    "CON MONTOS REALES"
            else "SIN PRECIO REAL DE " + def.simbolo +
                " TODAVIA")
        val memoria223 = state.ajustesAprendizaje.size +
            state.memoriaFase8.size + state.evaluaciones.size
        val sesgos223 = state.memoriaFase8
            .filter { it.assetId == def.id }
            .mapNotNull { m ->
                when (m.sesgo.uppercase()) {
                    "ALCISTA" -> m.probabilidad.toDouble()
                    "BAJISTA" -> -m.probabilidad.toDouble()
                    else -> null } }
        val delta223 = state.ajustesAprendizaje
            .filter { it.estado == "APLICADO" }
            .map { it.deltaConfianza.toDouble() }
        val aprendizajeVoto223 = (sesgos223 + delta223)
            .takeIf { it.isNotEmpty() }?.average()
            ?.coerceIn(-100.0, 100.0)
        grupos203 += Anacronia203.Grupo203(
            "APRENDIZAJE Y MEMORIA MEDIDOS",
            aprendizajeVoto223, 0.9,
            memoria223.toString() +
                " REGISTROS · " + sesgos223.size +
                " SESGOS GUARDADOS DEL ACTIVO · " +
                delta223.size + " AJUSTES APLICADOS" +
                if (aprendizajeVoto223 == null)
                    " · SIN CASOS CERRADOS TODAVIA" else "")
        // IA con todas sus fuentes declaradas en el
        // detalle del grupo IA del complemento.
        val iaFuentes223 = ia203?.fuentesIa216
            ?.count { it.usada } ?: 0
        if (ia203 != null) grupos203 +=
            Anacronia203.Grupo203(
                "IA · TODAS LAS FUENTES USADAS",
                ia203.puntuacion.toDouble(), 1.1,
                iaFuentes223.toString() +
                    " FUENTE(S) IA USADAS DE VERDAD EN " +
                    "ESTE ANALISIS · UN SOLO VOTO")
        // Fase 237: TradingAgents entra en
        // ANACRONIA como UN SOLO voto de grupo
        // (analistas, debate alcista/bajista y
        // juez ya resumidos), sin doble voto; si
        // el debate queda dividido vota 0 y la
        // decision NO ENTRAR manda.
        val tradingAgents237 = TradingAgents237
            .desdeEstado237(state, def,
                velasUsadas.map { it.cierre },
                senalSim224)
        grupos203 += Anacronia203.Grupo203(
            "TRADINGAGENTS · DEBATE CON JUEZ",
            tradingAgents237.votoAnacronia, 1.0,
            tradingAgents237.decision)
        val tendencia203 = complemento203?.grupos
            ?.firstOrNull {
                it.nombre.startsWith("31 ALGORITMOS") }
            ?.puntuacion ?: complemento203?.consenso
        val decision203 = Anacronia203.decidir203(
            grupos203, tendencia203)
        MaquinaTiempo149.guardarDecision207(
            def.simbolo, decision203)
        val alcista203 = when (decision203.direccion) {
            Anacronia203.Direccion203.LARGO -> true
            Anacronia203.Direccion203.CORTO -> false
            Anacronia203.Direccion203.NO_ENTRAR ->
                plan.alcista }
        // Fase 225: una sola decision principal
        // concordante con el simulador, sin tocarlo.
        // La compra o la venta solo es activa si el
        // consenso con todo, la senal del simulador
        // y el precio en la entrada coinciden; si
        // el consenso esta dividido o hay que
        // esperar confirmacion, la decision es
        // NO ENTRAR y la predominante se declara
        // como predominante, sin contradecirla.
        val ultimaVela225 = velasUsadas.lastOrNull()
        val precio225 = precioSim224 ?: q?.precio
        val falta225 = if (precio225 != null &&
                precio225 > 0)
            (plan.entrada - precio225) / precio225 *
                100 else null
        val confirmado225 = ultimaVela225 != null &&
            ((alcista203 &&
                ultimaVela225.cierre >= plan.entrada) ||
             (!alcista203 &&
                ultimaVela225.cierre <= plan.entrada))
        val unica225 = Anacronia225.decidir225(
            decision203, senalSim224?.direccion,
            confirmado225,
            formatoPrecio(plan.entrada, 2), falta225,
            senalSim224?.confianza,
            senalSim224?.riesgoBeneficio)
        val colorUnica225 = when (unica225.activa) {
            Anacronia203.Direccion203.LARGO -> Verde43
            Anacronia203.Direccion203.CORTO -> Rojo43
            else -> Rojo43 }
        // Fase 224 agregado: apartados de la tercera
        // imagen de Dujani (la tarjeta de decision del
        // simulador de Auto Trading) complementando
        // ANACRONIA con el mismo diseno de botones
        // fila159 y la misma informacion exacta del
        // simulador, sin quitar ningun renglon de
        // abajo: decision, con todo con consenso y
        // grupos de la misma decision203 que Auto
        // Trading lee de ultimaDecision207,
        // confirmacion con la misma formula, posicion
        // en papel del mismo almacen, direccion,
        // confianza y R/B, entrada, stop y objetivo
        // con el mismo formato dinero52 de dos
        // decimales, a favor, en contra e invalidacion
        // de la misma Senal52.
        // Fase 225: una sola DECISION, un solo
        // CON TODO, una sola CONFIRMACION DE
        // ENTRADA y una sola DIRECCION con la
        // confianza y el R/B del simulador. Fuera
        // la segunda confirmacion y la segunda
        // direccion de abajo que repetian y
        // contradecian el NO ENTRAR.
        // Fase 242: TradingAgents NO va como
        // contorno/boton aparte; todo su contenido
        // complementa las funciones que ya estan
        // en ANACRONIA (decision, confirmacion,
        // posicion, direccion, objetivo, a favor,
        // en contra, invalidacion, ganas, pierdes,
        // toco, neutro, no toco, operacion
        // recomendada y cerrar), y solo si una
        // funcion no existe se crea una fila con
        // el mismo diseno fila159: blanco a la
        // izquierda y color que corresponda a la
        // derecha. Un solo voto, sin doble voto.
        val ta242 = tradingAgents237
        fun analista242(nombre: String): String =
            ta242.analistas.firstOrNull {
                it.nombre == nombre }?.let { a ->
                a.nombre + ": " +
                    (a.puntuacion?.let {
                        "%+.0f".format(it) }
                        ?: "SIN DATO") + " · " +
                    a.detalle } ?: ""
        fila159("DECISIÓN:", unica225.principal +
            " · TRADINGAGENTS JUEZ: " +
            ta242.decision +
            " · UN SOLO VOTO EN ANACRONIA, SIN " +
            "DOBLE VOTO · SIN ORDENES REALES",
            colorUnica225)
        // Fase 234: fuera el boton CON TODO por
        // orden de Dujani; queda DIRECCION.
        fila159("CONFIRMACIÓN DE ENTRADA:",
            unica225.confirmacion + " · " +
                ta242.riesgoNeutral,
            colorUnica225)
        val posicionSim224 = estadoTrading202
            .posiciones.firstOrNull {
                it.simbolo == def.simbolo }
        fila159("TU POSICIÓN EN PAPEL:",
            (if (posicionSim224 == null)
                "NINGUNA ABIERTA EN " + def.simbolo
            else posicionSim224.simbolo + " " +
                posicionSim224.lado.name +
                " · GANANCIA/PÉRDIDA " +
                (precioSim224?.let {
                    dinero52(posicionSim224.pnl(it)) }
                    ?: "SIN PRECIO")) +
                " · " + ta242.gestor,
            Crema42)
        fila159("DIRECCIÓN:", unica225.direccion +
            " · INVESTIGADOR ALCISTA: FUERZA " +
            "%+.0f".format(ta242.fuerzaAlcista) +
            " · INVESTIGADOR BAJISTA: FUERZA " +
            "%+.0f".format(-ta242.fuerzaBajista) +
            " CON LA EVIDENCIA DE LOS ANALISTAS",
            when (unica225.activa ?:
                    unica225.predominante) {
                Anacronia203.Direccion203.LARGO ->
                    Verde43
                else -> Rojo43 })
        // Fase 242: fuera el contorno suelto
        // TRADINGAGENTS · FIRMA DE ANALISIS; su
        // contenido va repartido en las filas de
        // ANACRONIA de arriba y de abajo.
        if (senalSim224 == null) {
            fila159("OBJETIVO:",
                "SIN SERIE SUFICIENTE PARA SEÑAL" +
                    " · " + ta242.trader,
                Rojo43)
            // Sin senal no hay filas A FAVOR/EN
            // CONTRA/INVALIDACION: los analistas
            // van en filas nuevas con el mismo
            // diseno fila159, blanco a la izquierda
            // y color que corresponda a la derecha.
            ta242.analistas.forEach { a ->
                fila159(a.nombre + ":",
                    (a.puntuacion?.let {
                        "%+.0f".format(it) }
                        ?: "SIN DATO") + " · " +
                        a.detalle,
                    when {
                        a.puntuacion == null -> Rojo43
                        a.puntuacion > 10 -> Verde43
                        a.puntuacion < -10 -> Rojo43
                        else -> Suave43 }) }
            fila159("INVALIDACIÓN:",
                ta242.riesgoAgresivo, Rojo43)
        } else {
            // Fase 233: OBJETIVO a la izquierda y
            // monto azul a la derecha, sin ENTRADA,
            // STOP ni USD en esta fila.
            fila159("OBJETIVO:",
                dinero52(senalSim224.takeProfit)
                    .replace(" USD", "") +
                    " · " + ta242.trader,
                androidx.compose.ui.graphics.Color(
                    0xFF3FA9F5))
            if (senalSim224.favorables.isEmpty())
                fila159("A FAVOR:",
                    analista242("ANALISTA TECNICO"),
                    Verde43)
            senalSim224.favorables
                .forEachIndexed { i242, it ->
                fila159("A FAVOR:", it.uppercase() +
                    if (i242 == 0) " · " +
                        analista242(
                            "ANALISTA TECNICO")
                    else "",
                    Verde43) }
            if (senalSim224.contrarias.isEmpty())
                fila159("EN CONTRA:",
                    analista242(
                        "ANALISTA FUNDAMENTAL") +
                        " · " + analista242(
                            "ANALISTA DE SENTIMIENTO"),
                    Rojo43)
            senalSim224.contrarias
                .forEachIndexed { i242, it ->
                fila159("EN CONTRA:",
                    (if (it.contains("confianza " +
                            "informativa", true))
                        "SIMULADOR " +
                            senalSim224.confianza +
                            "% · R/B " +
                            "%.1f".format(
                                java.util.Locale.US,
                                senalSim224
                                    .riesgoBeneficio)
                    else it.uppercase()) +
                    if (i242 == 0) " · " +
                        analista242(
                            "ANALISTA FUNDAMENTAL") +
                        " · " + analista242(
                            "ANALISTA DE SENTIMIENTO")
                    else "",
                    Rojo43) }
            fila159("INVALIDACIÓN:",
                "STOP LOSS O EL DATO CADUCA · " +
                    ta242.riesgoAgresivo,
                Suave43)
        }
        fila159("GANAS",
            formatoPrecio(ganas202,
                MayusculasCore.decimales63(ganas202)) +
                " " + unidad + " · " +
                ta242.riesgoConservador, Verde43)
        fila159("PIERDES",
            formatoPrecio(pierdes202,
                MayusculasCore.decimales63(pierdes202)) +
                " " + unidad +
                " · TRADINGAGENTS RIESGO " +
                "AGRESIVO: 2 % CON STOP " +
                "OBLIGATORIO", Rojo43)
        // Fase 234: fuera el boton TOCO EL PRECIO
        // PARA ENTRAR por orden de Dujani; quedan
        // TOCO EL OBJETIVO, NEUTRO y NO TOCO.
        // Fase 199: sin la palabra ANALISIS y con el
        // denominador de sesiones activadas declarado;
        // ganadora es cobro ganancia y perdedora corto
        // perdida, no suman 100 por las abiertas.
        fila159("TOCÓ EL OBJETIVO",
            com.dujani.fenxi.graficas.LibroCompatibleGrafica
                .pctConDenominador(r.pctObjetivo,
                    r.disparos) +
                " · INVESTIGADOR ALCISTA " +
                "TRADINGAGENTS FUERZA " +
                "%+.0f".format(ta242.fuerzaAlcista),
            Verde43)
        // Fase 207: NEUTRO con su porcentaje en
        // amarillo por ser el apartado neutro entre
        // GANADORA verde y PERDEDORA roja; la palabra
        // NEUTRO queda blanca y el calculo intacto.
        fila159("NEUTRO",
            com.dujani.fenxi.graficas.LibroCompatibleGrafica
                .pctConDenominador(
                    Anacronia204.pctNeutro204(
                        r.pctObjetivo, r.pctStop),
                    r.disparos) + " · " +
                analista242("ANALISTA DE NOTICIAS"),
            Ambar41)
        fila159("NO TOCÓ OBJETIVO",
            com.dujani.fenxi.graficas.LibroCompatibleGrafica
                .pctConDenominador(r.pctStop,
                    r.disparos) +
                " · INVESTIGADOR BAJISTA " +
                "TRADINGAGENTS FUERZA " +
                "%+.0f".format(-ta242.fuerzaBajista),
                Rojo43)
        // Fase 225: aclarado en la misma vista que
        // ganadora, neutro y perdedora son el
        // historial de sesiones activadas, no la
        // probabilidad de esta operacion.
        // Fase 202: operacion recomendada con cantidad
        // y unidad completas segun la duracion real
        // mediana de las sesiones simuladas que llegaron
        // a objetivo o stop; sin esa duracion, motivo
        // exacto en vez de solo HORAS.
        val duracion202 = Anacronia202
            .duracionRecomendadaMs202(r.historial,
                GraficosVelas.duracionMs(resolucion))
        fila159("OPERACIÓN RECOMENDADA:",
            (duracion202?.let {
                Anacronia202.textoDuracion202(it) }
                ?: "PRÓXIMAMENTE · SIN SESIÓN QUE " +
                    "LLEGARA A OBJETIVO O STOP") +
                " · " + ta242.trader,
            Ambar41)
        val cerrar159 = System.currentTimeMillis() +
            (duracion202 ?: 0L)
        // Fase 189: fecha y hora con AM o PM y sin
        // las palabras TU HORA.
        val fecha159 = java.text.SimpleDateFormat(
            "EEEE dd 'DE' MMMM hh:mm a",
            Locale("es", "MX")).format(
            java.util.Date(cerrar159)).uppercase()
            .replace("A. M.", "AM")
            .replace("P. M.", "PM")
        fila159("CERRAR OPERACIÓN:",
            (if (duracion202 != null) fecha159
            else "SIN DURACIÓN REAL TODAVÍA") +
                " · " + ta242.gestor +
                " · UN SOLO VOTO TRADINGAGENTS " +
                "EN ANACRONIA, SIN DOBLE VOTO",
            Ambar41)
        // Fase 250: tamano con tus ajustes como boton
        // de cierre de la rejilla, sin perder margen,
        // posicion, apalancamiento ni cantidad.
        if (montos202 != null) fila159(
            "TAMAÑO CON TUS AJUSTES",
            "MARGEN " +
                formatoPrecio(montos202.margen, 2) +
                " · POSICIÓN " +
                formatoPrecio(montos202.monto, 2) +
                " " + Anacronia202.textoApal202(
                    montos202.apalancamiento) +
                " · CANTIDAD " +
                TamanoTicket150.cantidadTexto150(
                    montos202.cantidad, true) +
                " " + def.simbolo +
                " · AL CAMBIAR EL APALANCAMIENTO EN " +
                "AJUSTES, GANAS Y PIERDES RECALCULAN",
            Crema42)
        // Fase 250: rejilla de tres columnas mismo
        // formato de Secciones: mismo alto y ancho,
        // icono industrial arriba centrado, titulo en
        // mayusculas centrado y dato principal centrado
        // en su color, texto horizontal sin cortar.
        apartados250.chunked(
            Anacronia250Core.COLUMNAS250)
            .forEachIndexed { fila250, fila ->
            Row(Modifier.height(
                    Secciones239Core.ALTO_BOTON239.dp)
                    .fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)) {
                fila.forEachIndexed { col250, ap250 ->
                    val indice250 = fila250 *
                        Anacronia250Core.COLUMNAS250 +
                        col250
                    val titulo250 = Anacronia250Core
                        .titulo250(ap250.nombre)
                    val principal250 = Anacronia250Core
                        .principal250(ap250.valor)
                    BotonSeccion52(Modifier.weight(1f)
                        .fillMaxHeight(),
                        alTocar = {
                            if (seleccionado250 ==
                                    indice250) {
                                seleccionado250 = -1
                                detalle159 = false
                            } else {
                                seleccionado250 = indice250
                                detalle159 = true
                            } }) {
                        Column(Modifier.fillMaxSize(),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.Center) {
                            IconoIndustrial55(
                                iconoApartado250(
                                    ap250.nombre),
                                Secciones239Core
                                    .ICONO239)
                            Spacer(Modifier.height(5.dp))
                            Text(titulo250,
                                color = Crema42,
                                fontSize = Secciones239Core
                                    .tamanoTitulo239(
                                        titulo250).sp,
                                lineHeight =
                                    (Secciones239Core
                                        .tamanoTitulo239(
                                            titulo250) +
                                        2f).sp,
                                fontWeight =
                                    FontWeight.ExtraBold,
                                maxLines = 3,
                                textAlign = TextAlign.Center)
                            Text(principal250,
                                color = ap250.color,
                                fontSize = Secciones239Core
                                    .tamanoSubtitulo239(
                                        principal250).sp,
                                lineHeight =
                                    (Secciones239Core
                                        .tamanoSubtitulo239(
                                            principal250) +
                                        1.5f).sp,
                                fontWeight =
                                    FontWeight.ExtraBold,
                                maxLines = 4,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
                repeat(Anacronia250Core.COLUMNAS250 -
                    fila.size) {
                    Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(5.dp))
        }
        // Fase 250: texto completo del apartado
        // tocado, tal cual, sin resumir ni quitar
        // evidencias; tocar el mismo boton lo cierra.
        apartados250.getOrNull(seleccionado250)
            ?.let { ap250 ->
            Placa43(Modifier.fillMaxWidth(),
                alTocar = {
                    seleccionado250 = -1
                    detalle159 = false }) {
                Column {
                    Text(Anacronia250Core.titulo250(
                            ap250.nombre),
                        color = Crema42, fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(ap250.valor, color = ap250.color,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text("TOCA PARA CERRAR EL DETALLE",
                        color = Suave43, fontSize = 11.sp)
                }
            }
        }
        if (planGuardado152 != null &&
                senalSim224 == null) Text(
            PlanSalida152.difiereDeSenal152(
                planGuardado152, senal),
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        else if (planGuardado152 != null) Text(
            "TIENES UN PLAN ELEGIBLE GUARDADO PARA " +
                def.simbolo + "; ANACRONÍA USA LA " +
                "MISMA SEÑAL DEL SIMULADOR DE AUTO " +
                "TRADING Y TU PLAN SIGUE GUARDADO " +
                "PARA EL TICKET Y LAS ALERTAS",
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        if (detalle159) {
            if (duracion202 != null) Text(
                "DURACIÓN RECOMENDADA: MEDIANA REAL DE " +
                    "LAS SESIONES QUE LLEGARON A " +
                    "OBJETIVO O STOP EN " + temporalidad,
                color = Crema42, fontSize = 12.sp)
            Text("DE LAS ACTIVADAS: COBRÓ GANANCIA " +
                r.tocaronObjetivo + " · CORTÓ PÉRDIDA " +
                r.tocaronStop + " · QUEDÓ ABIERTA " +
                r.quedaronAbiertas + " · NO LLEGÓ A " +
                "NINGUNO " +
                MaquinaTiempo149.pct149(r.pctAbierta) +
                " · VENTAJA PROMEDIO POR UNIDAD " +
                formatoPrecio(ganancia,
                    MayusculasCore.decimales63(ganancia)) +
                " CONTRA DESVENTAJA PROMEDIO " +
                formatoPrecio(perdida,
                    MayusculasCore.decimales63(perdida)) +
                " · CONCLUSIÓN: " + r.veredicto,
                color = Crema42, fontSize = 12.sp)
            r.historial.takeLast(14).forEach { sesion ->
                Row(verticalAlignment =
                    Alignment.CenterVertically) {
                    Text(sesion.etiqueta, color = Suave43,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    Text(when (sesion.desenlace) {
                        MaquinaTiempo149.Desenlace149
                            .OBJETIVO -> "COBRÓ GANANCIA"
                        MaquinaTiempo149.Desenlace149
                            .STOP -> "CORTÓ PÉRDIDA"
                        MaquinaTiempo149.Desenlace149
                            .ABIERTA -> "QUEDÓ ABIERTA"
                        else -> "NO TOCÓ ENTRAR" },
                        color = Crema42, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold)
                } }
            val ia = state.iaAnalisis?.takeIf {
                it.assetId == def.id &&
                    System.currentTimeMillis() -
                        it.generadoEn < 2L * 3600_000 }
            // Fase 199: el complemento conjunto se
            // calcula aqui con consenso, IA y sesiones
            // reales si no viene dado; antes nadie lo
            // pasaba y siempre decia sin calculo.
            val complemento199 = complemento203
            val comp = MaquinaTiempo149.complementar149(
                plan, complemento199, state.ajustes.modoIA,
                ia?.let { it.proveedor + " · " + it.modelo +
                    " · " + it.sesgo } ?: "")
            Text(comp.texto, color = Crema42,
                fontSize = 12.sp)
            // Fase 203: direccion final con todo, un
            // voto por grupo, giro masivo y faltantes
            // con motivo exacto; correlacion no es
            // causalidad y nada es certeza.
            Text("ANACRONIA CON TODO · " +
                decision203.motivo, color = Ambar41,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            decision203.evidencias.forEach {
                Text("GRUPO · $it", color = Suave43,
                    fontSize = 12.sp) }
            decision203.faltantes.forEach {
                Text("FALTA · $it", color = Rojo43,
                    fontSize = 12.sp) }
            comp.evidencias.forEach {
                Text("EVIDENCIA · $it", color = Suave43,
                    fontSize = 12.sp) }
            comp.faltantes.forEach {
                Text("FALTA · $it", color = Rojo43,
                    fontSize = 12.sp) }
            Text("SIMULACIÓN CON SESIONES REALES " +
                "ANTERIORES, NUNCA CERTEZA DE COMPRA O " +
                "VENTA. TOCA CUALQUIER RENGLÓN PARA " +
                "CERRAR EL DETALLE.",
                color = Suave43, fontSize = 12.sp)
        }
    }
}


/** Cache del historico largo real de la fase 149 por
 *  activo y temporalidad, 5 minutos. */
object CacheHistorico149 {
    val mapa = ConcurrentHashMap<String,
        Pair<Long, List<Vela>>>()
}
