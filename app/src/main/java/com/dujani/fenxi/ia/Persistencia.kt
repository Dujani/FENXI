// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import com.dujani.fenxi.alertas.SegundoPlano98
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import com.dujani.fenxi.ajustes.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.datos.Ajustes

/** Fase 216: modelos IA y algoritmos persistentes.
 *  El estado elegido/encendido queda guardado; el
 *  motor FreeLLMAPI interno 3002 vive en servicio
 *  en primer plano con rearranque automatico si el
 *  proceso Node muere; la vigilancia de algoritmos
 *  sigue en segundo plano en todos los apartados;
 *  al abrir la aplicacion y al encender el telefono
 *  se restaura lo que quedo encendido, y una
 *  comprobacion de salud periodica rearranca lo
 *  que Android haya dormido.
 *
 *  Limite honesto de Android: si fuerzas la
 *  detencion de la aplicacion en Ajustes, Android
 *  no deja autoarrancar nada hasta que la abras de
 *  nuevo; ningun modelo puede prometer lo contrario.
 *  Los modelos locales no se cargan todos a la vez
 *  en memoria: quedan disponibles y se carga el
 *  elegido al analizar, porque cargar todos
 *  cerraria la aplicacion por memoria y bateria.
 *  Online y Nube no corren solos en segundo plano
 *  sin tu confirmacion de envio y tu clave: sus
 *  llamadas se hacen al analizar, declaradas. */
object Persistencia216 {
    private const val PREFS = "fenxi216_ia"

    const val LIMITE_HONESTO216 =
        "LÍMITE HONESTO: SI FUERZAS LA DETENCIÓN DE " +
            "LA APLICACIÓN EN AJUSTES, ANDROID NO DEJA " +
            "AUTOARRANCAR NADA HASTA QUE LA ABRAS DE " +
            "NUEVO. CON LA EXCEPCIÓN DE BATERÍA " +
            "PERMITIDA, EL MOTOR Y LOS ALGORITMOS " +
            "SIGUEN EN SEGUNDO PLANO Y SE REARRANCAN " +
            "SOLOS SI ANDROID LOS DUERME."

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS,
            Context.MODE_PRIVATE)

    fun motorDeseado(ctx: Context): Boolean =
        prefs(ctx).getBoolean("motorDeseado", true)

    fun algoritmosDeseados(ctx: Context?): Boolean =
        ctx == null || prefs(ctx)
            .getBoolean("algoritmosDeseados", true)

    fun fijarMotorDeseado(ctx: Context, v: Boolean) {
        prefs(ctx).edit().putBoolean("motorDeseado", v)
            .apply()
    }

    fun fijarAlgoritmosDeseados(ctx: Context, v: Boolean) {
        prefs(ctx).edit()
            .putBoolean("algoritmosDeseados", v).apply()
    }

    fun rearranques(ctx: Context): Int =
        prefs(ctx).getInt("rearranques", 0)

    fun registrarRearranque(ctx: Context, causa: String) {
        prefs(ctx).edit()
            .putInt("rearranques", rearranques(ctx) + 1)
            .putLong("ultimoArranque",
                System.currentTimeMillis())
            .putString("ultimaCausa", causa).apply()
    }

    fun ultimoArranque(ctx: Context): Long =
        prefs(ctx).getLong("ultimoArranque", 0L)

    fun ultimaCausa(ctx: Context): String =
        prefs(ctx).getString("ultimaCausa", "") ?: ""

    fun registrarSalud(ctx: Context, detalle: String) {
        prefs(ctx).edit()
            .putLong("ultimaSalud",
                System.currentTimeMillis())
            .putString("saludDetalle", detalle).apply()
    }

    fun ultimaSalud(ctx: Context): Long =
        prefs(ctx).getLong("ultimaSalud", 0L)

    fun saludDetalle(ctx: Context): String =
        prefs(ctx).getString("saludDetalle", "") ?: ""

    /** Restaura al abrir y al encender el telefono
     *  lo que quedo encendido. */
    fun restaurar216(ctx: Context) {
        if (motorDeseado(ctx)) {
            runCatching { MotorInterno.iniciar78(ctx) }
                .onFailure {
                    registrarSalud(ctx,
                        "MOTOR NO ARRANCÓ: " +
                            it.javaClass.simpleName +
                            " · SE REINTENTA EN LA " +
                            "COMPROBACIÓN DE SALUD")
                }
        }
        if (algoritmosDeseados(ctx) &&
            !SegundoPlano98.corriendo) {
            runCatching { SegundoPlano98.arrancar(ctx) }
                .onFailure {
                    registrarSalud(ctx,
                        "VIGILANCIA NO ARRANCÓ: " +
                            it.javaClass.simpleName)
                }
        }
        programarSalud216(ctx)
    }

    fun programarSalud216(ctx: Context) {
        runCatching {
            val trabajo = PeriodicWorkRequestBuilder<
                SaludIa216Worker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(ctx)
                .enqueueUniquePeriodicWork(
                    "fenxi216-salud-ia",
                    ExistingPeriodicWorkPolicy.KEEP,
                    trabajo)
        }
    }

    /** Comprobacion de salud: si el motor deseado no
     *  responde, se rearranca; si la vigilancia de
     *  algoritmos no corre, se rearranca. */
    fun comprobarSalud216(ctx: Context): String {
        val partes = mutableListOf<String>()
        if (motorDeseado(ctx)) {
            if (MotorInterno.responde78()) {
                partes += "MOTOR FREELLMAPI 3002 RESPONDE"
            } else {
                registrarRearranque(ctx,
                    "salud: motor no respondía")
                runCatching { MotorInterno.iniciar78(ctx) }
                    .onSuccess {
                        partes += "MOTOR REARRANCADO " +
                            "POR COMPROBACIÓN DE SALUD" }
                    .onFailure {
                        partes += "MOTOR NO PUDO " +
                            "REARRANCAR: " +
                            it.javaClass.simpleName +
                            " · ANDROID PUEDE EXIGIR " +
                            "ABRIR LA APLICACIÓN" }
            }
        } else partes += "MOTOR APAGADO POR TI"
        if (algoritmosDeseados(ctx)) {
            if (SegundoPlano98.corriendo) {
                partes += "ALGORITMOS VIGILANDO EN " +
                    "SEGUNDO PLANO"
            } else {
                registrarRearranque(ctx,
                    "salud: vigilancia detenida")
                runCatching { SegundoPlano98.arrancar(ctx) }
                    .onSuccess {
                        partes += "VIGILANCIA DE " +
                            "ALGORITMOS REARRANCADA" }
                    .onFailure {
                        partes += "VIGILANCIA NO PUDO " +
                            "REARRANCAR: " +
                            it.javaClass.simpleName }
            }
        } else partes += "ALGORITMOS APAGADOS POR TI"
        val detalle = partes.joinToString(" · ")
        registrarSalud(ctx, detalle)
        return detalle
    }
}

class SaludIa216Worker(ctx: Context,
                       params: WorkerParameters) :
    CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        Persistencia216.comprobarSalud216(applicationContext)
        return Result.success()
    }
}

/** Al encender el telefono o al actualizar la
 *  aplicacion, restaura motor y algoritmos si
 *  quedaron encendidos. */
class ArranqueIa216 : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED ||
            intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED)
            Persistencia216.restaurar216(ctx)
    }
}

/** Panel de estado persistente por modelo y
 *  algoritmos, con limite honesto declarado. */
@Composable
fun PanelPersistencia216() {
    val ctx = LocalContext.current
    var refresco by remember { mutableIntStateOf(0) }
    var motor by remember {
        mutableStateOf(Persistencia216.motorDeseado(ctx)) }
    var algoritmos by remember {
        mutableStateOf(
            Persistencia216.algoritmosDeseados(ctx)) }
    val bateria = SegundoPlano98.sinRestriccionBateria(ctx)
    PlacaAncha43 { Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Etiqueta43("IA Y ALGORITMOS PERSISTENTES",
            Ambar41, 13)
        Text("MOTOR FREELLMAPI INTERNO 3002: " +
            MotorInterno.estado78 +
            if (motor) " · ENCENDIDO Y GUARDADO"
            else " · APAGADO POR TI",
            color = if (motor) Verde43 else Rojo43,
            fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text("ALGORITMOS EN SEGUNDO PLANO: " +
            if (SegundoPlano98.corriendo)
                "VIGILANDO EN TODOS LOS APARTADOS"
            else if (algoritmos)
                "ENCENDIDOS, ARRANCANDO O DORMIDOS " +
                    "POR ANDROID; SE REARRANCAN SOLOS"
            else "APAGADOS POR TI",
            color = if (SegundoPlano98.corriendo)
                Verde43 else Ambar41,
            fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text("MODELOS LOCALES: DISPONIBLES SIN " +
            "CARGAR TODOS A LA VEZ EN MEMORIA; SE " +
            "CARGA EL ELEGIDO AL ANALIZAR, PORQUE " +
            "CARGAR TODOS CERRARÍA LA APLICACIÓN " +
            "POR MEMORIA Y BATERÍA",
            color = Suave43, fontSize = 12.sp)
        Text("ONLINE Y NUBE: LLAMADAS AL ANALIZAR " +
            "CON TU CLAVE Y TU CONFIRMACIÓN DE " +
            "ENVÍO; NO CORREN SOLAS EN SEGUNDO " +
            "PLANO SIN TU SÍ",
            color = Suave43, fontSize = 12.sp)
        Text("EXCEPCIÓN DE BATERÍA: " +
            if (bateria) "SIN RESTRICCIÓN ✓"
            else "RESTRINGIDA · ANDROID PUEDE " +
                "DORMIR EL MOTOR Y LA VIGILANCIA",
            color = if (bateria) Verde43 else Rojo43,
            fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (!bateria) Chip43(
            "PERMITIR EXCEPCIÓN DE BATERÍA",
            modifier = Modifier.fillMaxWidth()) {
            SegundoPlano98.pedirExcepcionBateria(ctx)
            refresco++ }
        if (Persistencia216.ultimaSalud(ctx) > 0)
            Text("ÚLTIMA COMPROBACIÓN DE SALUD " +
                Fase216Core.hora216(
                    Persistencia216.ultimaSalud(ctx)) +
                " · " + Persistencia216.saludDetalle(ctx) +
                " · REARRANQUES: " +
                Persistencia216.rearranques(ctx),
                color = Suave43, fontSize = 12.sp)
        Row(horizontalArrangement =
            Arrangement.spacedBy(7.dp)) {
            Chip43(if (motor) "APAGAR MOTOR"
                else "ENCENDER MOTOR",
                modifier = Modifier.weight(1f)) {
                motor = !motor
                if (motor) {
                    Persistencia216
                        .fijarMotorDeseado(ctx, true)
                    MotorInterno.iniciar78(ctx)
                } else MotorInterno.detener78(ctx)
                refresco++ }
            Chip43(if (algoritmos) "APAGAR ALGORITMOS"
                else "ENCENDER ALGORITMOS",
                modifier = Modifier.weight(1f)) {
                algoritmos = !algoritmos
                Persistencia216.fijarAlgoritmosDeseados(
                    ctx, algoritmos)
                if (algoritmos)
                    SegundoPlano98.arrancar(ctx)
                else SegundoPlano98.detener(ctx)
                refresco++ }
        }
        Chip43("COMPROBAR SALUD Y REARRANCAR AHORA",
            modifier = Modifier.fillMaxWidth()) {
            Thread {
                Persistencia216.comprobarSalud216(ctx)
            }.start()
            refresco++ }
        Text(Persistencia216.LIMITE_HONESTO216,
            color = Suave43, fontSize = 12.sp)
        @Suppress("UNUSED_EXPRESSION") refresco
    } }
}
