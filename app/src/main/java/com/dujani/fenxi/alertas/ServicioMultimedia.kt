// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

/**
 * Fase 214: multimedia real como YouTube.
 * Causa verificada de la fase 212: la sesion se creaba
 * en pausa, sin reproduccion real, sin servicio en
 * primer plano tipo mediaPlayback y sin audio; el
 * sistema de Dujani no le daba trato multimedia y la
 * notificacion caia al respaldo expandido de la fase
 * 209 metido en tarjeta gris (captura 10:06).
 * Correccion: servicio en primer plano mediaPlayback
 * con reproduccion real de silencio generado por la
 * propia aplicacion a volumen cero mientras el aviso
 * este vigente, sesion en STATE_PLAYING y la misma
 * notificacion multimedia como notificacion del
 * servicio. Bateria: el silencio a 8 kHz mono a
 * volumen cero consume poco, pero es continuo
 * mientras el aviso siga vigente; al cerrar el aviso
 * (CERRAR, pausa del sistema o deslizar) el servicio
 * se detiene y deja de consumir. Limite que sigue
 * mandando Android: esquinas, margenes externos, alto
 * de la tarjeta y controles multimedia del sistema.
 */
class ServicioMultimedia214 : Service() {
    private var pista: AudioTrack? = null
    private var hilo: Thread? = null
    @Volatile private var sonando = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?,
        flags: Int, startId: Int): Int {
        val formato = try {
            Notificaciones111.Formato.valueOf(
                intent?.getStringExtra(
                    Notificacion212.EXTRA_FORMATO212) ?: "")
        } catch (_: Exception) {
            Notificaciones111.Formato.NOTICIA
        }
        val canal = intent?.getStringExtra(
            Notificacion212.EXTRA_CANAL214)
            ?.ifBlank { "alertas124" } ?: "alertas124"
        val datos = Notificacion212.ultimosDatos(formato)
        val titulo = Notificacion212.ultimoTitulo(formato)
        val texto = Notificacion212.ultimoTexto(formato)
        if (datos == null || titulo.isBlank()) {
            Notificacion212.registrarDiagnostico216(this,
                "MODO NORMAL · SIN DATOS DEL AVISO",
                "el servicio arranco sin aviso vigente")
            stopSelf(); return START_NOT_STICKY
        }
        val notificacion = try {
            Notificacion212.aplicarSinServicio(this,
                NotificationCompat.Builder(this, canal)
                    .setPriority(
                        NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true),
                datos, titulo, texto).build()
        } catch (e: Exception) {
            Notificacion212.registrarDiagnostico216(this,
                "MODO NORMAL · NO SE PUDO CONSTRUIR",
                e.javaClass.simpleName + ": " +
                    (e.message ?: "sin detalle"))
            stopSelf(); return START_NOT_STICKY
        }
        try {
            if (Build.VERSION.SDK_INT >= 29)
                startForeground(
                    Notificaciones111.id212(datos),
                    notificacion,
                    ServiceInfo
                        .FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            else startForeground(
                Notificaciones111.id212(datos), notificacion)
        } catch (e: Exception) {
            Notificacion212.registrarDiagnostico216(this,
                "MODO NORMAL · PRIMER PLANO RECHAZADO",
                e.javaClass.simpleName + ": " +
                    (e.message ?: "sin detalle"))
            stopSelf(); return START_NOT_STICKY
        }
        Notificacion212.registrarDiagnostico216(this,
            "MULTIMEDIA · " + formato.cabecera +
                " · SERVICIO ACTIVO")
        arrancarSilencio()
        Notificacion212.marcarReproduciendo(this, formato)
        return START_STICKY
    }

    /** Silencio real a volumen cero: reproduccion de
     *  verdad para que Android trate el aviso como
     *  multimedia, sin oirse nada. */
    private fun arrancarSilencio() {
        if (sonando) return
        try {
            val ritmo = 8000
            val min = AudioTrack.getMinBufferSize(ritmo,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT)
            val pista214 = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build())
                .setAudioFormat(AudioFormat.Builder()
                    .setSampleRate(ritmo)
                    .setEncoding(
                        AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(
                        AudioFormat.CHANNEL_OUT_MONO)
                    .build())
                .setBufferSizeInBytes(maxOf(min, 4096))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            pista214.setVolume(0f)
            pista214.play()
            pista = pista214
            sonando = true
            hilo = Thread {
                val ceros = ShortArray(1024)
                while (sonando) {
                    try {
                        pista214.write(ceros, 0, ceros.size)
                    } catch (_: Exception) { break }
                }
            }.apply { isDaemon = true; start() }
        } catch (_: Exception) {
            sonando = false
        }
    }

    override fun onDestroy() {
        sonando = false
        try { pista?.pause(); pista?.flush() }
        catch (_: Exception) { }
        try { pista?.stop() } catch (_: Exception) { }
        try { pista?.release() } catch (_: Exception) { }
        pista = null
        super.onDestroy()
    }
}
