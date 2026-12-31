// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media.app.NotificationCompat as MediaNotificationCompat
import com.dujani.fenxi.MainActivity
import com.dujani.fenxi.R
import com.dujani.fenxi.nucleo.Categoria

/**
 * Fase 212: notificacion tipo multimedia como YouTube.
 * La portada renderizada con los datos reales del aviso
 * (Notificaciones111.placa212) cubre todo el fondo de
 * la tarjeta; titulo, subtitulo y acciones reales van
 * encima. Es la via que Android abre para quitar el
 * limite visual de la vista personalizada metida en
 * tarjeta gris (captura de Dujani 8:52). Limite exacto
 * que sigue mandando Android: esquinas redondeadas,
 * margenes externos entre notificaciones, alto de la
 * tarjeta multimedia y su presencia en los controles
 * multimedia del sistema. Fase 214: reproduccion real de silencio a volumen
 * cero con servicio mediaPlayback (en pausa no salia
 * multimedia en el RedMagic); controles reales.
 */
object Notificacion212 {
    const val ACCION_ABRIR =
        "com.dujani.fenxi.NOTIFICACION212_ABRIR"
    const val ACCION_CERRAR =
        "com.dujani.fenxi.NOTIFICACION212_CERRAR"
    const val EXTRA_TITULO212 = "titulo212"
    const val EXTRA_FORMATO212 = "formato212"
    const val EXTRA_CANAL214 = "canal214"

    // Fase 216: diagnostico visible del ultimo intento
    // multimedia. La captura de Dujani del 2026-12-29
    // 11:05 mostro la vista de respaldo 209 (tarjeta
    // personalizada colapsada + imagen grande expandida
    // con cabecera repetida dentro), no la multimedia:
    // el catch de aplicarDatos caia en silencio y no
    // quedaba ningun motivo visible. Ahora cada intento
    // deja resultado y motivo exacto, sin claves ni
    // datos privados, para verlo en el panel de
    // notificaciones de la propia aplicacion.
    private const val PREFS_DIAG216 = "diag_multimedia216"
    fun registrarDiagnostico216(ctx: Context,
        resultado: String, motivo: String = "") {
        try {
            ctx.getSharedPreferences(PREFS_DIAG216,
                Context.MODE_PRIVATE).edit()
                .putString("resultado216", resultado)
                .putString("motivo216", motivo.take(240))
                .putLong("en216", System.currentTimeMillis())
                .apply()
        } catch (_: Exception) { }
    }
    fun diagnostico216(ctx: Context): String {
        val prefs = ctx.getSharedPreferences(
            PREFS_DIAG216, Context.MODE_PRIVATE)
        val resultado = prefs.getString(
            "resultado216", "") ?: ""
        if (resultado.isBlank())
            return "SIN INTENTOS MULTIMEDIA TODAVÍA"
        val motivo = prefs.getString("motivo216", "") ?: ""
        val en = prefs.getLong("en216", 0L)
        val hora = if (en > 0)
            " · " + Notificaciones111.horaCdmx(en) else ""
        return resultado + hora +
            if (motivo.isBlank()) "" else " · " + motivo
    }

    /** Fase 223: motivo exacto si Android va a
     *  descartar el aviso en silencio: permiso
     *  POST_NOTIFICATIONS sin conceder, notificaciones
     *  apagadas para la app o canal bloqueado. Vacio
     *  si puede salir. Antes se llamaba a notify sin
     *  comprobar y el aviso desaparecia sin motivo. */
    fun motivoBloqueo223(ctx: Context,
                         canalId: String): String {
        val manager = ctx.getSystemService(
            NotificationManager::class.java)
            ?: return "SIN SERVICIO DE NOTIFICACIONES " +
                "DEL TELEFONO"
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            ctx.checkSelfPermission(
                android.Manifest.permission
                    .POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager
                    .PERMISSION_GRANTED)
            return "PERMISO DE NOTIFICACIONES SIN " +
                "CONCEDER: ACTIVALO EN AJUSTES DE " +
                "FĒNXĪ Y REPITE"
        if (!manager.areNotificationsEnabled())
            return "NOTIFICACIONES APAGADAS PARA " +
                "FĒNXĪ EN AJUSTES DEL TELEFONO"
        val canal = manager.getNotificationChannel(canalId)
        if (canal != null && canal.importance ==
                NotificationManager.IMPORTANCE_NONE)
            return "CANAL " + canalId.uppercase() +
                " BLOQUEADO EN AJUSTES DEL TELEFONO"
        return ""
    }

    /** Fase 223: diagnostico completo y visible de
     *  por que no aparecen las notificaciones:
     *  permiso, canal, vigilancia, bateria, ultimo
     *  ciclo y ultimo intento multimedia. */
    fun diagnosticoCompleto223(ctx: Context): String {
        val manager = ctx.getSystemService(
            NotificationManager::class.java)
        val permiso = if (
            android.os.Build.VERSION.SDK_INT < 33) "NO APLICA"
            else if (ctx.checkSelfPermission(
                android.Manifest.permission
                    .POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager
                    .PERMISSION_GRANTED) "CONCEDIDO"
            else "SIN CONCEDER"
        val activas = manager
            ?.areNotificationsEnabled() == true
        fun importancia(canalId: String): String =
            when (manager?.getNotificationChannel(canalId)
                ?.importance) {
                null -> "SIN CREAR TODAVIA"
                NotificationManager.IMPORTANCE_NONE ->
                    "BLOQUEADO"
                NotificationManager.IMPORTANCE_MIN ->
                    "MINIMA"
                NotificationManager.IMPORTANCE_LOW -> "BAJA"
                NotificationManager.IMPORTANCE_DEFAULT ->
                    "NORMAL"
                NotificationManager.IMPORTANCE_HIGH -> "ALTA"
                else -> "MAXIMA"
            }
        val bateria = SegundoPlano98
            .sinRestriccionBateria(ctx)
        val ultimoCiclo = SegundoPlano98.ultimoCiclo(ctx)
        return "PERMISO: " + permiso +
            " · NOTIFICACIONES: " +
            (if (activas) "ACTIVADAS" else "APAGADAS") +
            " · CANAL ALERTAS: " +
            importancia("alertas124") +
            " · VIGILANCIA: " + when {
                SegundoPlano98.corriendo -> "CORRIENDO"
                SegundoPlano98.deseado(ctx) ->
                    "ENCENDIDA, ARRANCANDO"
                else -> "DETENIDA (ENCIENDELA EN " +
                    "ALERTAS · SEGUNDO PLANO)" } +
            " · BATERIA: " + (if (bateria)
                "SIN RESTRICCION" else
                "RESTRINGIDA, ANDROID PUEDE DORMIRLA") +
            " · ULTIMO CICLO: " + (if (ultimoCiclo > 0)
                Notificaciones111.horaCdmx(ultimoCiclo)
                else "SIN CICLO TODAVIA") +
            " · ULTIMO INTENTO: " + diagnostico216(ctx)
    }

    // Fase 214: ultimo aviso por tipo para que el
    // servicio multimedia reconstruya la misma
    // notificacion como notificacion en primer plano.
    private val ultimos =
        HashMap<Notificaciones111.Formato,
            Triple<Notificaciones111.Datos112,
                String, String>>()

    @Synchronized
    fun ultimosDatos(f: Notificaciones111.Formato) =
        ultimos[f]?.first
    @Synchronized
    fun ultimoTitulo(f: Notificaciones111.Formato) =
        ultimos[f]?.second ?: ""
    @Synchronized
    fun ultimoTexto(f: Notificaciones111.Formato) =
        ultimos[f]?.third ?: ""

    private val sesiones =
        HashMap<Notificaciones111.Formato, MediaSessionCompat>()

    @Synchronized
    fun sesion(ctx: Context,
        formato: Notificaciones111.Formato):
        MediaSessionCompat {
        sesiones[formato]?.let { return it }
        val app = ctx.applicationContext
        val sesion = MediaSessionCompat(app,
            "fenxi212-" + formato.name)
        sesion.setCallback(object :
            MediaSessionCompat.Callback() {
            override fun onPlay() = abrir(app, formato)
            override fun onPause() = cerrar(app, formato)
            override fun onStop() = cerrar(app, formato)
        })
        estadoReproduciendo(sesion)
        sesion.isActive = true
        sesiones[formato] = sesion
        return sesion
    }

    /** Fase 214: reproduciendo de verdad (silencio a
     *  volumen cero del servicio), no en pausa: en
     *  pausa el sistema no daba trato multimedia. */
    fun estadoReproduciendo(sesion: MediaSessionCompat) {
        sesion.setPlaybackState(
            // Fase 218: como la imagen de Dujani pero
            // sin barra de progreso y sin botones de
            // reproducir, pausar, detener ni siguiente:
            // sin acciones de reproduccion y posicion
            // desconocida, el sistema no pinta ni la
            // barra ni los controles. Sigue en
            // reproduccion (silencio volumen cero) para
            // que Android de el trato multimedia.
            PlaybackStateCompat.Builder()
                .setState(PlaybackStateCompat.STATE_PLAYING,
                    PlaybackStateCompat
                        .PLAYBACK_POSITION_UNKNOWN,
                    1f, SystemClock.elapsedRealtime())
                .setActions(0L)
                .build())
    }

    fun marcarReproduciendo(ctx: Context,
        formato: Notificaciones111.Formato) {
        val sesion = sesion(ctx, formato)
        estadoReproduciendo(sesion)
        sesion.isActive = true
    }

    fun abrir(ctx: Context,
        formato: Notificaciones111.Formato) {
        ctx.startActivity(Intent(ctx, MainActivity::class.java)
            .apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_FORMATO212, formato.name)
            })
    }

    @Synchronized
    fun cerrar(ctx: Context,
        formato: Notificaciones111.Formato,
        titulo: String = "") {
        val manager = ctx.getSystemService(
            NotificationManager::class.java) ?: return
        // Cancela la vigente de este tipo y cualquier
        // copia anterior con el mismo titulo (repetidas
        // de la captura 8:52), sin tocar silenciadas ni
        // vigilancia en segundo plano.
        try {
            manager.activeNotifications
                .filter { sbn ->
                    sbn.packageName == ctx.packageName &&
                        (titulo.isBlank() ||
                            sbn.notification.extras
                                .getCharSequence(
                                    android.app.Notification
                                        .EXTRA_TITLE)
                                ?.toString() == titulo)
                }
                .forEach { manager.cancel(it.id) }
        } catch (_: Exception) {
            manager.cancel(Notificaciones111.id212(
                Notificaciones111.Datos112(formato)))
        }
        ultimos.remove(formato)
        try {
            ctx.stopService(Intent(ctx,
                ServicioMultimedia214::class.java))
        } catch (_: Exception) { }
        sesiones.remove(formato)?.apply {
            isActive = false
            release()
        }
    }

    fun aplicar(ctx: Context,
        b: NotificationCompat.Builder,
        d: Notificaciones111.Datos112,
        titulo: String, texto: String):
        NotificationCompat.Builder {
        synchronized(this) {
            ultimos[d.formato] = Triple(d, titulo, texto)
        }
        val construido = aplicarSinServicio(ctx, b, d,
            titulo, texto)
        // Fase 214: servicio en primer plano
        // mediaPlayback con silencio a volumen cero;
        // si el sistema no deja arrancarlo desde
        // segundo plano, la notificacion multimedia
        // ya va construida y se declara en el informe,
        // sin caer en silencio al respaldo 209.
        try {
            val canal = try {
                construido.build().channelId ?: "alertas124"
            } catch (_: Exception) { "alertas124" }
            // Fase 223: el servicio multimedia arranca
            // despues de que el llamador publique con
            // notify. Antes arrancaba antes y el notify
            // posterior sustituia la notificacion del
            // servicio en primer plano por una copia
            // suelta que desaparecia al parar el
            // servicio: el aviso no se veia o se caia.
            android.os.Handler(
                android.os.Looper.getMainLooper())
                .postDelayed({
                    try {
                        ContextCompat
                            .startForegroundService(ctx,
                                Intent(ctx,
                                    ServicioMultimedia214
                                        ::class.java)
                                    .putExtra(
                                        EXTRA_FORMATO212,
                                        d.formato.name)
                                    .putExtra(
                                        EXTRA_CANAL214,
                                        canal))
                    } catch (e: Exception) {
                        registrarDiagnostico216(ctx,
                            "MULTIMEDIA SIN SERVICIO · " +
                                d.formato.cabecera,
                            e.javaClass.simpleName +
                                ": " + (e.message
                                    ?: "sin detalle"))
                    }
                }, 900L)
            registrarDiagnostico216(ctx,
                "MULTIMEDIA · " + d.formato.cabecera +
                    " · PUBLICANDO")
        } catch (e: Exception) {
            // Causa probable en segundo plano: Android
            // no deja arrancar el servicio mediaPlayback
            // desde segundo plano. Ya no se traga en
            // silencio: queda el motivo exacto visible.
            registrarDiagnostico216(ctx,
                "MULTIMEDIA SIN SERVICIO · " +
                    d.formato.cabecera,
                e.javaClass.simpleName + ": " +
                    (e.message ?: "sin detalle"))
        }
        return construido
    }

    fun aplicarSinServicio(ctx: Context,
        b: NotificationCompat.Builder,
        d: Notificaciones111.Datos112,
        titulo: String, texto: String):
        NotificationCompat.Builder {
        // Fase 216: la portada 1920x1080 en crudo son
        // unos 8 MB de bitmap; metida tal cual como
        // icono grande y arte de la sesion, el parcel de
        // la notificacion puede pasar el limite del
        // sistema y el aviso cae o se degrada. Se entrega
        // la misma portada a 1280x720, suficiente para
        // cubrir la tarjeta multimedia.
        val portadaCompleta = Notificaciones111.placa212(d)
        val portada = android.graphics.Bitmap
            .createScaledBitmap(portadaCompleta, 1280, 720,
                true)
        val sesion = sesion(ctx, d.formato)
        val subtitulo = texto.lines()
            .firstOrNull { it.isNotBlank() } ?: titulo
        sesion.setMetadata(MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE,
                titulo)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST,
                subtitulo)
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM,
                "FĒNXĪ · " + d.formato.cabecera)
            .putString(
                MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE,
                titulo)
            .putString(
                MediaMetadataCompat
                    .METADATA_KEY_DISPLAY_SUBTITLE, subtitulo)
            .putBitmap(
                MediaMetadataCompat.METADATA_KEY_ALBUM_ART,
                portada)
            .putBitmap(
                MediaMetadataCompat.METADATA_KEY_ART,
                portada)
            // Fase 218: sin METADATA_KEY_DURATION; con
            // duracion el sistema pintaba la barra de
            // progreso de izquierda a derecha.
            .build())
        estadoReproduciendo(sesion)
        sesion.isActive = true
        fun accion(nombre: String, codigo: Int):
            PendingIntent = PendingIntent.getBroadcast(
                ctx, codigo,
                Intent(ctx, Notificacion212Receiver::class.java)
                    .apply {
                        action = nombre
                        putExtra(EXTRA_TITULO212, titulo)
                        putExtra(EXTRA_FORMATO212, d.formato.name)
                    },
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE)
        val id = Notificaciones111.id212(d)
        if (b.build().contentIntent == null) {
            b.setContentIntent(PendingIntent.getActivity(
                ctx, id + 4,
                Intent(ctx, MainActivity::class.java)
                    .apply {
                        flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(EXTRA_FORMATO212,
                            d.formato.name)
                    },
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE))
        }
        return b
            .setSmallIcon(R.drawable.icono_zorro85)
            .setLargeIcon(portada)
            .setColorized(true)
            .setColor(0xFF17202A.toInt())
            .setContentTitle(titulo)
            .setContentText(subtitulo)
            .setSubText("FĒNXĪ · " + d.formato.cabecera)
            .setOnlyAlertOnce(true)
            // Fase 216: sin grupo. Antes cada aviso iba
            // como hijo de un grupo sin notificacion
            // resumen jamas publicada; el sistema agrupa
            // esos hijos y les quita el trato multimedia,
            // viendose en modo normal como en la captura
            // de Dujani. Categoria transporte, no alarma:
            // los llamadores ponian CATEGORY_ALARM y eso
            // tambien rebaja la plantilla multimedia.
            .setCategory(
                NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(
                NotificationCompat.VISIBILITY_PUBLIC)
            // Fase 218: sin botones ABRIR/CERRAR ni de
            // reproducir encima de la portada, como la
            // imagen de Dujani: tocando se abre la
            // aplicacion (contentIntent del llamador o
            // el de aqui) y deslizando se cierra
            // (deleteIntent).
            .setDeleteIntent(accion(ACCION_CERRAR, id + 2))
            .setStyle(MediaNotificationCompat.MediaStyle()
                .setMediaSession(sesion.sessionToken)
                .setShowCancelButton(false))
    }
    /** Fase 218: reintento multimedia minimo si la
     *  portada completa falla. Sigue siendo el mismo
     *  tipo multimedia, nunca el tipo anterior. */
    fun aplicarMinima218(ctx: Context,
        b: NotificationCompat.Builder,
        d: Notificaciones111.Datos112,
        titulo: String, texto: String):
        NotificationCompat.Builder {
        val sesion = sesion(ctx, d.formato)
        val subtitulo = texto.lines()
            .firstOrNull { it.isNotBlank() } ?: titulo
        sesion.setMetadata(MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE,
                titulo)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST,
                subtitulo)
            .build())
        estadoReproduciendo(sesion)
        sesion.isActive = true
        val id = Notificaciones111.id212(d)
        fun accion(nombre: String, codigo: Int):
            PendingIntent = PendingIntent.getBroadcast(
                ctx, codigo,
                Intent(ctx, Notificacion212Receiver::class.java)
                    .apply {
                        action = nombre
                        putExtra(EXTRA_TITULO212, titulo)
                        putExtra(EXTRA_FORMATO212, d.formato.name)
                    },
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE)
        if (b.build().contentIntent == null) {
            b.setContentIntent(PendingIntent.getActivity(
                ctx, id + 4,
                Intent(ctx, MainActivity::class.java)
                    .apply {
                        flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(EXTRA_FORMATO212,
                            d.formato.name)
                    },
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE))
        }
        return b
            .setSmallIcon(R.drawable.icono_zorro85)
            .setColorized(true)
            .setColor(0xFF17202A.toInt())
            .setContentTitle(titulo)
            .setContentText(subtitulo)
            .setSubText("FĒNXĪ · " + d.formato.cabecera)
            .setOnlyAlertOnce(true)
            .setCategory(
                NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(
                NotificationCompat.VISIBILITY_PUBLIC)
            .setDeleteIntent(accion(ACCION_CERRAR, id + 2))
            .setStyle(MediaNotificationCompat.MediaStyle()
                .setMediaSession(sesion.sessionToken)
                .setShowCancelButton(false))
    }

    /** Fase 218: al abrir la aplicacion actualizada se
     *  cancelan las notificaciones del tipo anterior
     *  que sigan vivas en la cortina (toda la que no
     *  sea multimedia ni de servicio en primer plano)
     *  y se borran los canales viejos ya sin uso, para
     *  que no quede ninguna tarjeta anterior mezclada
     *  con la multimedia nueva. */
    fun limpieza218(ctx: Context) {
        try {
            val manager = ctx.getSystemService(
                NotificationManager::class.java) ?: return
            // Fase 223: ya no se cancelan notificaciones
            // al abrir la app. La limpieza anterior
            // borraba en cada apertura todo aviso que
            // Android no marcara como MediaStyle, y por
            // eso los avisos no aparecian o desaparecian
            // al entrar. Solo se borran los canales
            // viejos ya sin uso.
            @Suppress("UNUSED_EXPRESSION") manager
            listOf("alertas101", "alertas111",
                "alertas112", "alertas114",
                "vigilancia_segundo_plano",
                "fenxi212-SENTIMIENTO",
                "fenxi212-IMPACTO", "fenxi212-NOTICIA",
                "fenxi212-PERSISTENTE")
                .forEach {
                    manager.deleteNotificationChannel(it) }
        } catch (_: Exception) { }
    }
}

/** Acciones reales ABRIR/CERRAR de la fase 212. */
class Notificacion212Receiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val formato = try {
            Notificaciones111.Formato.valueOf(
                intent.getStringExtra(
                    Notificacion212.EXTRA_FORMATO212) ?: "")
        } catch (_: Exception) {
            Notificaciones111.Formato.NOTICIA
        }
        when (intent.action) {
            Notificacion212.ACCION_ABRIR ->
                Notificacion212.abrir(ctx, formato)
            Notificacion212.ACCION_CERRAR ->
                Notificacion212.cerrar(ctx, formato,
                    intent.getStringExtra(
                        Notificacion212.EXTRA_TITULO212) ?: "")
        }
    }
}

/** Solo captura CI: ejemplo con los datos de la imagen
 *  concepto aprobada, nunca en uso real. */
object Notificacion212Ejemplo {
    fun publicar(ctx: Context) {
        val manager = ctx.getSystemService(
            NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            android.app.NotificationChannel(
                "alertas124", "Alertas FĒNXĪ",
                NotificationManager.IMPORTANCE_HIGH))
        val datos = Notificaciones111.Datos112(
            formato = Notificaciones111.Formato.SENTIMIENTO,
            hora = "20:09 CDMX",
            titular = "FUERTES Y DÉBILES DEL MERCADO " +
                "CON DATOS REALES DE ESTE CICLO.",
            tonoLinea = "FUERTES Y DÉBILES DEL MERCADO " +
                "CON DATOS REALES DE ESTE CICLO.",
            mercados = listOf(
                Notificaciones111.Mercado112("NASDAQ",
                    "NASDAQ COMPOSITE", "+3.98 %", true,
                    "$ 25,198.3408 USD",
                    "$ 25,767.6696 USD",
                    "$ 24,752.1102 USD"),
                Notificaciones111.Mercado112("USD",
                    "ÍNDICE DÓLAR (DXY)", "+2.24 %", true,
                    "$ 106.4939 USD", "$ 107.2808 USD",
                    "$ 105.8771 USD"),
                Notificaciones111.Mercado112("NVDA",
                    "NVIDIA", "-5.74 %", false,
                    "$ 140.0094 USD", "$ 130.2804 USD",
                    "$ 147.6348 USD")))
        val titulo = "ANÁLISIS IA · SENTIMIENTO"
        val texto = "FUERTES NASDAQ,USD · DÉBILES NVDA"
        val n = Notificaciones111.aplicarDatos(ctx,
            NotificationCompat.Builder(ctx, "alertas124")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true),
            datos, titulo, texto).build()
        try {
            manager.notify(Notificaciones111.id212(datos), n)
        } catch (_: SecurityException) { }
    }
}
