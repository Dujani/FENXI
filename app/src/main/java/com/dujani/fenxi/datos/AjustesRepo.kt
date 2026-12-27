// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.datos

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.zip.GZIPInputStream

private val Context.dataStore by preferencesDataStore(name = "ajustes")

data class Ajustes(
    val activosActivos: Set<String>,
    val intervaloMin: Int,
    /** Puntuación mínima para notificar (0, 25, 45, 65 u 85). */
    val nivelMinimoNotificacion: Int = 45,
    val sonidoAlertas: Boolean = true,
    val vibracionAlertas: Boolean = true,
    val enfriamientoDefectoMin: Int = 60,
    /** Umbral % editable del detector de divergencias (fase 4). */
    val umbralDivergenciaPct: Double = 1.0,
    /** Alerta opcional de ruptura de correlación (fase 4, apagada). */
    val rupturaActiva: Boolean = false,
    val rupturaUmbral: Double = 0.35,
    val rupturaUltimaEn: Long = 0L,
    val rupturaUltimoPar: String = "",
    /** Sondeo del precio en el detalle abierto, segundos (0 = apagado). */
    val sondeoSegundos: Int = 5,
    /** Umbral editable de grandes movimientos, en USD (0.4.2). */
    val umbralBallenasUsd: Double = 250_000.0,
    /** Umbrales en monedas por activo: "btc:10,eth:100" (0.4.2). */
    val umbralMonedas: String = "",
    /** Alerta opcional de ballenas, desactivada por defecto (0.4.2). */
    val alertaBallenas: Boolean = false,
    val alertaBallenasUltimaEn: Long = 0L,
    /** Activos seguidos del mercado completo, codificados (0.4.2). */
    val seguidosExtra: Set<String> = emptySet(),
    /** Umbral Z editable del detector de anomalías (fase 5). */
    val umbralZAnomalia: Double = 2.5,
    /** Alerta opcional de anomalías, desactivada por defecto (fase 5). */
    val alertaAnomalias: Boolean = false,
    val alertaAnomaliasUltimaEn: Long = 0L,
    /** Recordatorio opcional de eventos macro (fase 5). */
    val recordatorioMacro: Boolean = false,
    val recordatorioMacroHoras: Int = 24,
    val macroAvisados: Set<String> = emptySet(),
    /** Fase 6: modo IA elegido (LOCAL/ONLINE/NUBE/AUTOMATICO). */
    val modoIA: String = "AUTOMATICO",
    val proveedorIA: String = "OPENAI",
    val modeloIA: String = "",
    val endpointCompatible: String = "",
    /** Servidor propio Casa/Rentado compatible con OpenAI (fase 6). */
    val endpointNube: String = "",
    val modeloNube: String = "",
    /** Límite de gasto mensual IA en USD (0 = sin límite fijado). */
    val limiteGastoIAUsd: Double = 5.0,
    val gastoIAUsd: Double = 0.0,
    val gastoIAMes: String = "",
    val tokensIAEntradaMes: Int = 0,
    val tokensIASalidaMes: Int = 0,
    val avisoGastoIA: Boolean = true,
    /** Destino exacto consentido para enviar el contexto (fase 6). */
    val consentimientoIA: String = "",
    /** Fase 7: servidor propio Casa/Rentado (URL sin token). */
    val urlServidor: String = "",
    val tipoServidor: String = "CASA",
    val vigilanciaServidorActiva: Boolean = false,
    /** URL exacta consentida para sincronizar reglas/seguimiento. */
    val consentimientoServidor: String = "",
    val ultimaSincronizacionEn: Long = 0L,
    val pushCriticasInmediatas: Boolean = true,
    val pushResumenDiario: Boolean = false,
    val pushResumenHora: Int = 8,
    val pushSilencioNocturno: Boolean = false,
    /** Prioridades push activas: "CRITICA,ALTA,MEDIA". */
    val pushPrioridades: String = "CRITICA,ALTA,MEDIA",
    /** Fase 48/68 TEMAS: fuente, contorno 0-100 y ALTURA DE
     *  CONTORNOS 0-100 (misma clave guardada de antes). */
    val temaFuente: String = "SISTEMA",
    val temaContorno: Int = 60,
    val temaAnchoControles: Int = 50,
    /** Fase 78: color de contornos 24 bits (ARGB), predeterminado naranja. */
    val colorContorno: Int = 0xFFFF7A1A.toInt(),
    /** Fase 54: fuente descargada/subida (nombre y archivo). */
    val fuentePersonalizada: String = "",
    val fuentePersonalizadaArchivo: String = "",
    /** Fase 56: divisa elegida que convierte las cifras. */
    val moneda: String = "USD",
    /** Fase 57: idioma elegido (etiqueta BCP 47, cualquier idioma). */
    val idioma: String = "es-MX",
    /** Fase 62: estilo de fuente NORMAL, BOLD o ITÁLICA. */
    val estiloFuente: String = "NORMAL",
    /** Fase 67: tamano de fuente principal y de descripcion,
     *  barras 0-100 aplicadas a toda la aplicacion. */
    val tamanoFuentePrincipal: Int = 50,
    val tamanoFuenteDescripcion: Int = 50
) {
    fun seguidosExtraDefs(): List<AssetDef> =
        seguidosExtra.mapNotNull { decodificarSeguido(it) }
    fun umbralMonedasDe(assetId: String): Double =
        umbralMonedas.split(",").firstNotNullOfOrNull { trozo ->
            val partes = trozo.split(":")
            if (partes.size == 2 && partes[0] == assetId) {
                partes[1].toDoubleOrNull()
            } else null
        } ?: 0.0
}

class AjustesRepo(private val context: Context) {
    private val claveActivos = stringSetPreferencesKey("activos_activos")
    private val claveIntervalo = intPreferencesKey("intervalo_min")
    private val claveNivelMinimo = intPreferencesKey("nivel_minimo_notificacion")
    private val claveSonido = booleanPreferencesKey("sonido_alertas")
    private val claveVibracion = booleanPreferencesKey("vibracion_alertas")
    private val claveEnfriamiento = intPreferencesKey("enfriamiento_defecto_min")
    private val claveUmbralDivergencia = doublePreferencesKey("umbral_divergencia_pct")
    private val claveRupturaActiva = booleanPreferencesKey("ruptura_activa")
    private val claveRupturaUmbral = doublePreferencesKey("ruptura_umbral")
    private val claveRupturaUltima = longPreferencesKey("ruptura_ultima_en")
    private val claveRupturaPar = stringPreferencesKey("ruptura_ultimo_par")
    private val claveSondeo = intPreferencesKey("sondeo_segundos")
    private val claveUmbralBallenas = doublePreferencesKey("umbral_ballenas_usd")
    private val claveUmbralMonedas = stringPreferencesKey("umbral_monedas")
    private val claveAlertaBallenas = booleanPreferencesKey("alerta_ballenas")
    private val claveAlertaBallenasUltima = longPreferencesKey("alerta_ballenas_ultima")
    private val claveSeguidos = stringSetPreferencesKey("seguidos_extra")
    private val claveUmbralZ = doublePreferencesKey("umbral_z_anomalia")
    private val claveAlertaAnomalias = booleanPreferencesKey("alerta_anomalias")
    private val claveAlertaAnomaliasUltima = longPreferencesKey("alerta_anomalias_ultima")
    private val claveRecordatorioMacro = booleanPreferencesKey("recordatorio_macro")
    private val claveRecordatorioHoras = intPreferencesKey("recordatorio_macro_horas")
    private val claveMacroAvisados = stringSetPreferencesKey("macro_avisados")
    private val claveModoIA = stringPreferencesKey("modo_ia")
    private val claveProveedorIA = stringPreferencesKey("proveedor_ia")
    private val claveModeloIA = stringPreferencesKey("modelo_ia")
    private val claveEndpointCompatible = stringPreferencesKey("endpoint_compatible_ia")
    private val claveEndpointNube = stringPreferencesKey("endpoint_nube_ia")
    private val claveModeloNube = stringPreferencesKey("modelo_nube_ia")
    private val claveLimiteGastoIA = doublePreferencesKey("limite_gasto_ia_usd")
    private val claveGastoIA = doublePreferencesKey("gasto_ia_usd")
    private val claveGastoIAMes = stringPreferencesKey("gasto_ia_mes")
    private val claveTokensIAEntrada = intPreferencesKey("tokens_ia_entrada_mes")
    private val claveTokensIASalida = intPreferencesKey("tokens_ia_salida_mes")
    private val claveAvisoGastoIA = booleanPreferencesKey("aviso_gasto_ia")
    private val claveConsentimientoIA = stringPreferencesKey("consentimiento_ia")
    private val claveUrlServidor = stringPreferencesKey("url_servidor")
    private val claveTipoServidor = stringPreferencesKey("tipo_servidor")
    private val claveVigilanciaServidor = booleanPreferencesKey("vigilancia_servidor")
    private val claveConsentimientoServidor = stringPreferencesKey("consentimiento_servidor")
    private val claveUltimaSincronizacion = longPreferencesKey("ultima_sincronizacion")
    private val clavePushCriticas = booleanPreferencesKey("push_criticas")
    private val clavePushResumen = booleanPreferencesKey("push_resumen_diario")
    private val clavePushResumenHora = intPreferencesKey("push_resumen_hora")
    private val clavePushSilencio = booleanPreferencesKey("push_silencio_nocturno")
    private val clavePushPrioridades = stringPreferencesKey("push_prioridades")
    private val claveTemaFuente = stringPreferencesKey("tema_fuente48")
    private val claveTemaContorno = intPreferencesKey("tema_contorno48")
    private val claveTemaAncho = intPreferencesKey("tema_ancho48")
    private val claveColorContorno78 = intPreferencesKey("color_contorno_78")
    private val claveFuentePers = stringPreferencesKey("fuente_pers54")
    private val claveFuentePersArchivo = stringPreferencesKey("fuente_pers_archivo54")
    private val claveMoneda56 = stringPreferencesKey("moneda56")
    private val claveIdioma57 = stringPreferencesKey("idioma57")
    private val claveEstiloFuente62 =
        stringPreferencesKey("estilo_fuente62")
    private val claveTamanoPrincipal67 =
        intPreferencesKey("tamano_fuente_principal67")
    private val claveTamanoDescripcion67 =
        intPreferencesKey("tamano_fuente_descripcion67")

    val flujo: Flow<Ajustes> = context.dataStore.data.map { p ->
        Ajustes(
            activosActivos = p[claveActivos] ?: ACTIVOS.map { it.id }.toSet(),
            intervaloMin = p[claveIntervalo] ?: 15,
            nivelMinimoNotificacion = p[claveNivelMinimo] ?: 45,
            sonidoAlertas = p[claveSonido] ?: true,
            vibracionAlertas = p[claveVibracion] ?: true,
            enfriamientoDefectoMin = p[claveEnfriamiento] ?: 60,
            umbralDivergenciaPct = p[claveUmbralDivergencia] ?: 1.0,
            rupturaActiva = p[claveRupturaActiva] ?: false,
            rupturaUmbral = p[claveRupturaUmbral] ?: 0.35,
            rupturaUltimaEn = p[claveRupturaUltima] ?: 0L,
            rupturaUltimoPar = p[claveRupturaPar] ?: "",
            sondeoSegundos = p[claveSondeo] ?: 5,
            umbralBallenasUsd = p[claveUmbralBallenas] ?: 250_000.0,
            umbralMonedas = p[claveUmbralMonedas] ?: "",
            alertaBallenas = p[claveAlertaBallenas] ?: false,
            alertaBallenasUltimaEn = p[claveAlertaBallenasUltima] ?: 0L,
            seguidosExtra = p[claveSeguidos] ?: emptySet(),
            umbralZAnomalia = p[claveUmbralZ] ?: 2.5,
            alertaAnomalias = p[claveAlertaAnomalias] ?: false,
            alertaAnomaliasUltimaEn = p[claveAlertaAnomaliasUltima] ?: 0L,
            recordatorioMacro = p[claveRecordatorioMacro] ?: false,
            recordatorioMacroHoras = p[claveRecordatorioHoras] ?: 24,
            macroAvisados = p[claveMacroAvisados] ?: emptySet(),
            modoIA = p[claveModoIA] ?: "AUTOMATICO",
            proveedorIA = p[claveProveedorIA] ?: "OPENAI",
            modeloIA = p[claveModeloIA] ?: "",
            endpointCompatible = p[claveEndpointCompatible] ?: "",
            endpointNube = p[claveEndpointNube] ?: "",
            modeloNube = p[claveModeloNube] ?: "",
            limiteGastoIAUsd = p[claveLimiteGastoIA] ?: 5.0,
            gastoIAUsd = p[claveGastoIA] ?: 0.0,
            gastoIAMes = p[claveGastoIAMes] ?: "",
            tokensIAEntradaMes = p[claveTokensIAEntrada] ?: 0,
            tokensIASalidaMes = p[claveTokensIASalida] ?: 0,
            avisoGastoIA = p[claveAvisoGastoIA] ?: true,
            consentimientoIA = p[claveConsentimientoIA] ?: "",
            urlServidor = p[claveUrlServidor] ?: "",
            tipoServidor = p[claveTipoServidor] ?: "CASA",
            vigilanciaServidorActiva = p[claveVigilanciaServidor] ?: false,
            consentimientoServidor = p[claveConsentimientoServidor] ?: "",
            ultimaSincronizacionEn = p[claveUltimaSincronizacion] ?: 0L,
            pushCriticasInmediatas = p[clavePushCriticas] ?: true,
            pushResumenDiario = p[clavePushResumen] ?: false,
            pushResumenHora = p[clavePushResumenHora] ?: 8,
            pushSilencioNocturno = p[clavePushSilencio] ?: false,
            pushPrioridades = p[clavePushPrioridades] ?: "CRITICA,ALTA,MEDIA",
            temaFuente = p[claveTemaFuente] ?: "SISTEMA",
            temaContorno = p[claveTemaContorno] ?: 60,
            temaAnchoControles = p[claveTemaAncho] ?: 50,
            colorContorno = p[claveColorContorno78] ?: 0xFFFF7A1A.toInt(),
            fuentePersonalizada = p[claveFuentePers] ?: "",
            fuentePersonalizadaArchivo = p[claveFuentePersArchivo] ?: "",
            moneda = p[claveMoneda56] ?: "USD",
            idioma = p[claveIdioma57] ?: "es-MX",
            estiloFuente = InstalacionFreellmapiCore.estiloFuenteValido62(
                p[claveEstiloFuente62] ?: "NORMAL"),
            tamanoFuentePrincipal =
                (p[claveTamanoPrincipal67] ?: 50).coerceIn(0, 100),
            tamanoFuenteDescripcion =
                (p[claveTamanoDescripcion67] ?: 50).coerceIn(0, 100)
        )
    }

    suspend fun guardar(a: Ajustes) {
        context.dataStore.edit { p ->
            p[claveActivos] = a.activosActivos
            p[claveIntervalo] = a.intervaloMin
            p[claveNivelMinimo] = a.nivelMinimoNotificacion
            p[claveSonido] = a.sonidoAlertas
            p[claveVibracion] = a.vibracionAlertas
            p[claveEnfriamiento] = a.enfriamientoDefectoMin
            p[claveUmbralDivergencia] = a.umbralDivergenciaPct
            p[claveRupturaActiva] = a.rupturaActiva
            p[claveRupturaUmbral] = a.rupturaUmbral
            p[claveRupturaUltima] = a.rupturaUltimaEn
            p[claveRupturaPar] = a.rupturaUltimoPar
            p[claveSondeo] = a.sondeoSegundos
            p[claveUmbralBallenas] = a.umbralBallenasUsd
            p[claveUmbralMonedas] = a.umbralMonedas
            p[claveAlertaBallenas] = a.alertaBallenas
            p[claveAlertaBallenasUltima] = a.alertaBallenasUltimaEn
            p[claveSeguidos] = a.seguidosExtra
            p[claveUmbralZ] = a.umbralZAnomalia
            p[claveAlertaAnomalias] = a.alertaAnomalias
            p[claveAlertaAnomaliasUltima] = a.alertaAnomaliasUltimaEn
            p[claveRecordatorioMacro] = a.recordatorioMacro
            p[claveRecordatorioHoras] = a.recordatorioMacroHoras
            p[claveMacroAvisados] = a.macroAvisados
            p[claveModoIA] = a.modoIA
            p[claveProveedorIA] = a.proveedorIA
            p[claveModeloIA] = a.modeloIA
            p[claveEndpointCompatible] = a.endpointCompatible
            p[claveEndpointNube] = a.endpointNube
            p[claveModeloNube] = a.modeloNube
            p[claveLimiteGastoIA] = a.limiteGastoIAUsd
            p[claveGastoIA] = a.gastoIAUsd
            p[claveGastoIAMes] = a.gastoIAMes
            p[claveTokensIAEntrada] = a.tokensIAEntradaMes
            p[claveTokensIASalida] = a.tokensIASalidaMes
            p[claveAvisoGastoIA] = a.avisoGastoIA
            p[claveConsentimientoIA] = a.consentimientoIA
            p[claveUrlServidor] = a.urlServidor
            p[claveTipoServidor] = a.tipoServidor
            p[claveVigilanciaServidor] = a.vigilanciaServidorActiva
            p[claveConsentimientoServidor] = a.consentimientoServidor
            p[claveUltimaSincronizacion] = a.ultimaSincronizacionEn
            p[clavePushCriticas] = a.pushCriticasInmediatas
            p[clavePushResumen] = a.pushResumenDiario
            p[clavePushResumenHora] = a.pushResumenHora
            p[clavePushSilencio] = a.pushSilencioNocturno
            p[clavePushPrioridades] = a.pushPrioridades
            p[claveTemaFuente] = a.temaFuente
            p[claveTemaContorno] = a.temaContorno.coerceIn(0, 100)
            p[claveTemaAncho] = a.temaAnchoControles.coerceIn(0, 100)
            p[claveColorContorno78] = a.colorContorno
            p[claveFuentePers] = a.fuentePersonalizada
            p[claveFuentePersArchivo] = a.fuentePersonalizadaArchivo
            p[claveMoneda56] = a.moneda.uppercase()
            p[claveIdioma57] = a.idioma
            p[claveEstiloFuente62] =
                InstalacionFreellmapiCore.estiloFuenteValido62(a.estiloFuente)
            p[claveTamanoPrincipal67] =
                a.tamanoFuentePrincipal.coerceIn(0, 100)
            p[claveTamanoDescripcion67] =
                a.tamanoFuenteDescripcion.coerceIn(0, 100)
        }
    }

    suspend fun leer(): Ajustes = flujo.first()
}
