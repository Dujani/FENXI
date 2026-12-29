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
import androidx.media.app.NotificationCompat as MediaNotificationCompat
import com.dujani.fenxi.MainActivity
import com.dujani.fenxi.R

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
 * multimedia del sistema. Sin fingir reproduccion de
 * audio: la sesion es del aviso, en pausa, y sus
 * controles abren o cierran el aviso de verdad.
 */
object Notificacion212 {
    const val ACCION_ABRIR =
        "com.dujani.fenxi.NOTIFICACION212_ABRIR"
    const val ACCION_CERRAR =
        "com.dujani.fenxi.NOTIFICACION212_CERRAR"
    const val EXTRA_TITULO212 = "titulo212"
    const val EXTRA_FORMATO212 = "formato212"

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
        sesion.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setState(PlaybackStateCompat.STATE_PAUSED,
                    0L, 0f, SystemClock.elapsedRealtime())
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or
                    PlaybackStateCompat.ACTION_PAUSE or
                    PlaybackStateCompat.ACTION_STOP)
                .build())
        sesion.isActive = true
        sesiones[formato] = sesion
        return sesion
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
        val portada = Notificaciones111.placa212(d)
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
            .build())
        sesion.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setState(PlaybackStateCompat.STATE_PAUSED,
                    0L, 0f, SystemClock.elapsedRealtime())
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or
                    PlaybackStateCompat.ACTION_PAUSE or
                    PlaybackStateCompat.ACTION_STOP)
                .build())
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
        return b
            .setSmallIcon(R.drawable.icono_zorro85)
            .setLargeIcon(portada)
            .setColorized(true)
            .setColor(0xFF17202A.toInt())
            .setContentTitle(titulo)
            .setContentText(subtitulo)
            .setSubText("FĒNXĪ · " + d.formato.cabecera)
            .setOnlyAlertOnce(true)
            .setGroup("fenxi212-" + d.formato.name)
            .setGroupSummary(false)
            .setDeleteIntent(accion(ACCION_CERRAR, id + 2))
            .addAction(android.R.drawable.ic_menu_view,
                "ABRIR", accion(ACCION_ABRIR, id))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                "CERRAR", accion(ACCION_CERRAR, id + 1))
            .setStyle(MediaNotificationCompat.MediaStyle()
                .setMediaSession(sesion.sessionToken)
                .setShowActionsInCompactView(0, 1)
                .setShowCancelButton(true)
                .setCancelButtonIntent(
                    accion(ACCION_CERRAR, id + 3)))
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
