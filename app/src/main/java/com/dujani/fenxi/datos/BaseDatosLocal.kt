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

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val assetId: String, val precio: Double, val variacion24h: Double,
    val serie: String, val fuente: String, val actualizadoEn: Long,
    /** Mini-velas serializadas hora:apertura:maximo:minimo:cierre (0.4.2). */
    val velas: String = ""
) {
    fun aQuote() = Quote(
        assetId, precio, variacion24h,
        serie.split(",").mapNotNull { it.toDoubleOrNull() }, fuente, actualizadoEn,
        velas = velas.split(",").mapNotNull { trozo ->
            val p = trozo.split(":")
            if (p.size != 5) null else {
                val t = p[0].toLongOrNull()
                val a = p[1].toDoubleOrNull(); val mx = p[2].toDoubleOrNull()
                val mn = p[3].toDoubleOrNull(); val c = p[4].toDoubleOrNull()
                if (t == null || a == null || mx == null || mn == null || c == null) {
                    null
                } else Vela(t, a, mx, mn, c)
            }
        }
    )
    companion object {
        fun de(q: Quote) = QuoteEntity(
            q.assetId, q.precio, q.variacion24h,
            q.serie.joinToString(","), q.fuente, q.actualizadoEn,
            q.velas.takeLast(48).joinToString(",") {
                "${it.tiempoEn}:${it.apertura}:${it.maximo}:${it.minimo}:${it.cierre}"
            }
        )
    }
}

@Entity(tableName = "miedo_codicia")
data class MiedoCodiciaEntity(
    @PrimaryKey val id: Int = 1, val valor: Int, val valorAyer: Int?,
    val datoEn: Long, val obtenidoEn: Long
) {
    fun aMiedoCodicia() = MiedoCodicia(
        valor, clasificacionMiedoCodicia(valor), valorAyer, datoEn, obtenidoEn
    )
    companion object {
        fun de(m: MiedoCodicia) = MiedoCodiciaEntity(
            1, m.valor, m.valorAyer, m.datoEn, m.obtenidoEn
        )
    }
}

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey val enlace: String, val titulo: String, val fuente: String,
    val idioma: String, val categoria: String, val publicadoEn: Long, val resumen: String,
    val primaria: Boolean = false, val primeraVistaEn: Long = 0L,
    // Fase 19: caché de traducción (original intacto en titulo/resumen).
    val tituloTraducido: String = "", val resumenTraducido: String = "",
    val idiomaDetectado: String = "",
    val estadoTraduccion: String = "SIN_PROCESAR",
    val motivoTraduccion: String = ""
) {
    fun aNews() = NewsItem(
        titulo, enlace, fuente, idioma, categoria, publicadoEn, resumen,
        primaria, primeraVistaEn, tituloTraducido, resumenTraducido,
        idiomaDetectado, estadoTraduccion, motivoTraduccion
    )
    companion object {
        fun de(n: NewsItem) = NewsEntity(
            n.enlace, n.titulo, n.fuente, n.idioma, n.categoria, n.publicadoEn,
            n.resumen, n.primaria, n.primeraVistaEn, n.tituloTraducido,
            n.resumenTraducido, n.idiomaDetectado, n.estadoTraduccion,
            n.motivoTraduccion
        )
    }
}

@Entity(tableName = "reglas_noticias")
data class ReglaNoticiaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val texto: String, val esActivo: Boolean, val estadoMinimo: Int,
    val activa: Boolean, val enfriamientoMin: Int, val creadaEn: Long,
    val ultimaDisparadaEn: Long?, val ultimoExpedienteId: String?
) {
    fun aRegla() = ReglaNoticia(
        id, texto, esActivo, estadoMinimo, activa, enfriamientoMin,
        creadaEn, ultimaDisparadaEn, ultimoExpedienteId
    )
    companion object {
        fun de(r: ReglaNoticia) = ReglaNoticiaEntity(
            r.id, r.texto, r.esActivo, r.estadoMinimo, r.activa,
            r.enfriamientoMin, r.creadaEn, r.ultimaDisparadaEn, r.ultimoExpedienteId
        )
    }
}

@Entity(tableName = "reglas")
data class ReglaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String, val tipo: String, val direccion: String,
    val umbral: Double, val activa: Boolean, val enfriamientoMin: Int,
    val creadaEn: Long, val ultimaDisparadaEn: Long?
) {
    fun aRegla() = Regla(
        id, assetId,
        TipoRegla.entries.firstOrNull { it.name == tipo } ?: TipoRegla.PRECIO,
        Direccion.entries.firstOrNull { it.name == direccion } ?: Direccion.ENCIMA,
        umbral, activa, enfriamientoMin, creadaEn, ultimaDisparadaEn
    )
    companion object {
        fun de(r: Regla) = ReglaEntity(
            r.id, r.assetId, r.tipo.name, r.direccion.name, r.umbral,
            r.activa, r.enfriamientoMin, r.creadaEn, r.ultimaDisparadaEn
        )
    }
}

@Entity(tableName = "alertas")
data class AlertaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reglaId: Long, val assetId: String, val descripcion: String,
    val precio: Double, val valorObservado: Double,
    val variacion1h: Double?, val variacion24h: Double,
    val puntuacion: Int, val nivel: String, val desglose: String,
    val fuente: String, val datoEn: Long, val disparadaEn: Long,
    val notificada: Boolean
)

@Entity(tableName = "seguimientos")
data class SeguimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alertaId: Long, val minutosObjetivo: Int, val programadaPara: Long,
    val comprobadaEn: Long?, val precio: Double?,
    val variacionDesdeAlerta: Double?, val estado: String
) {
    fun aSeguimiento() = Seguimiento(
        id, alertaId, minutosObjetivo, programadaPara, comprobadaEn,
        precio, variacionDesdeAlerta, estado
    )
    companion object {
        fun de(s: Seguimiento) = SeguimientoEntity(
            s.id, s.alertaId, s.minutosObjetivo, s.programadaPara,
            s.comprobadaEn, s.precio, s.variacionDesdeAlerta, s.estado
        )
    }
}

@Entity(tableName = "evaluaciones")
data class EvaluacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val evaluadaEn: Long, val origen: String, val detalle: String,
    val reglasEvaluadas: Int, val disparadas: Int
)

@Entity(tableName = "series")
data class SerieEntity(
    @PrimaryKey val assetId: String, val puntos: String,
    val fuente: String, val descargadaEn: Long
) {
    fun aSerie() = SerieActivo(
        assetId,
        puntos.split(",").mapNotNull { trozo ->
            val partes = trozo.split(":")
            if (partes.size != 2) null
            else {
                val dia = partes[0].toLongOrNull(); val cierre = partes[1].toDoubleOrNull()
                if (dia == null || cierre == null) null else PuntoSerie(dia, cierre)
            }
        },
        fuente, descargadaEn
    )
    companion object {
        fun de(s: SerieActivo) = SerieEntity(
            s.assetId,
            s.puntos.joinToString(",") { "${it.diaEn}:${it.cierre}" },
            s.fuente, s.descargadaEn
        )
    }
}

@Entity(tableName = "anomalias_historial")
data class AnomaliaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String, val simbolo: String, val zRendimiento: Double?,
    val variacion24h: Double, val precio: Double, val sinNoticia: Boolean,
    val explicacion: String, val detectadaEn: Long
)

@Entity(tableName = "eventos_macro")
data class EventoMacroEntity(
    @PrimaryKey val id: String, val organismo: String, val titulo: String,
    val detalle: String, val instanteEn: Long, val zonaOrigen: String,
    val impacto: String, val enlace: String, val fuente: String,
    val guardadoEn: Long
) {
    fun aEvento() = EventoMacro(
        id, organismo, titulo, detalle, instanteEn, zonaOrigen,
        ImpactoMacro.entries.firstOrNull { it.name == impacto }
            ?: ImpactoMacro.MEDIO,
        enlace, fuente
    )
    companion object {
        fun de(e: EventoMacro, ahoraMs: Long) = EventoMacroEntity(
            e.id, e.organismo, e.titulo, e.detalle, e.instanteEn,
            e.zonaOrigen, e.impacto.name, e.enlace, e.fuente, ahoraMs
        )
    }
}

/** Caché genérica de la fase 5 (flujos) para pintar al instante. */
@Entity(tableName = "cache_fase5")
data class CacheFase5Entity(
    @PrimaryKey val clave: String, val texto: String, val obtenidoEn: Long
)


/** Memoria histórica fase 8: escenarios, informes, simulaciones e investigaciones. */
@Entity(tableName = "memoria_fase8")
data class MemoriaFase8Entity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,            // ESCENARIO / INFORME / SIMULACION / INVESTIGACION
    val assetId: String,
    val simbolo: String,
    val titulo: String,
    val detalle: String,         // texto completo exportable
    val sesgo: String,           // ALCISTA/NEUTRAL/BAJISTA o ""
    val probabilidad: Int,
    val precio: Double,
    val creadoEn: Long
)

/** Ajuste de aprendizaje medido (fase 9): declarado y reversible. */
@Entity(tableName = "ajustes_aprendizaje")
data class AjusteAprendizajeEntity(
    @PrimaryKey val clave: String,
    val titulo: String,
    val detalle: String,
    val deltaConfianza: Int,
    val n: Int,
    val estado: String,          // APLICADO / DESCARTADO / REVERTIDO
    val decididoEn: Long
)

/** Historial de análisis IA (fase 6), con modo y coste medidos. */
@Entity(tableName = "analisis_ia")
data class AnalisisIAEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val assetId: String, val simbolo: String, val nombre: String,
    val precio: Double, val variacion24h: Double, val sesgo: String,
    val puntuacion: Int, val confianza: Int, val resumen: String,
    /** Evidencias serializadas: titulo|detalle|aFavor|fuente|hora|enlace. */
    val evidencias: String, val riesgos: String, val invalidacion: String,
    val escenarios: String, val modoUsado: String, val proveedor: String,
    val modelo: String, val generadoEn: Long, val costeUsd: Double?,
    val tokensEntrada: Int, val tokensSalida: Int, val textoRemoto: String?
) {
    fun aAnalisis() = AnalisisIA(
        assetId, simbolo, nombre, precio, variacion24h, sesgo, puntuacion,
        confianza, resumen,
        evidencias.lines().filter { it.isNotBlank() }.map { linea ->
            val t = linea.split("\u0001")
            EvidenciaIA(
                t.getOrElse(0) { "" }, t.getOrElse(1) { "" },
                when (t.getOrElse(2) { "" }) {
                    "1" -> true; "0" -> false; else -> null
                },
                t.getOrElse(3) { "" }, t.getOrElse(4) { "0" }.toLongOrNull() ?: 0L,
                t.getOrElse(5) { "" }.ifBlank { null }
            )
        },
        riesgos.lines().filter { it.isNotBlank() },
        invalidacion,
        escenarios.lines().filter { it.isNotBlank() }.map { linea ->
            val t = linea.split("\u0001")
            EscenarioIA(
                t.getOrElse(0) { "" },
                t.getOrElse(1) { "0" }.toIntOrNull() ?: 0,
                t.getOrElse(2) { "" }
            )
        },
        modoUsado, proveedor, modelo, generadoEn, costeUsd,
        tokensEntrada, tokensSalida, textoRemoto
    )
    companion object {
        fun de(a: AnalisisIA) = AnalisisIAEntity(
            assetId = a.assetId, simbolo = a.simbolo, nombre = a.nombre,
            precio = a.precio, variacion24h = a.variacion24h,
            sesgo = a.sesgo, puntuacion = a.puntuacion,
            confianza = a.confianza, resumen = a.resumen,
            evidencias = a.evidencias.joinToString("\n") { e ->
                listOf(
                    e.titulo, e.detalle,
                    when (e.aFavor) { true -> "1"; false -> "0"; null -> "" },
                    e.fuente, e.horaEn.toString(), e.enlace ?: ""
                ).joinToString("\u0001") { it.replace("\n", " ") }
            },
            riesgos = a.riesgos.joinToString("\n") { it.replace("\n", " ") },
            invalidacion = a.invalidacion,
            escenarios = a.escenarios.joinToString("\n") { e ->
                listOf(e.nombre, e.probabilidadPct.toString(), e.descripcion)
                    .joinToString("\u0001") { it.replace("\n", " ") }
            },
            modoUsado = a.modoUsado, proveedor = a.proveedor,
            modelo = a.modelo, generadoEn = a.generadoEn,
            costeUsd = a.costeUsd, tokensEntrada = a.tokensEntrada,
            tokensSalida = a.tokensSalida, textoRemoto = a.textoRemoto
        )
    }
}

/** Autodiagnóstico de fuentes (fase 7): medición real guardada. */
@Entity(tableName = "diagnosticos")
data class DiagnosticoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fuente: String, val estado: String, val latenciaMs: Long?,
    val detalle: String, val comprobadoEn: Long
)

/** Alertas traídas del servidor propio (fase 7). */
@Entity(tableName = "alertas_servidor")
data class AlertaServidorEntity(
    @PrimaryKey val id: String, val assetId: String, val simbolo: String,
    val titulo: String, val detalle: String, val nivel: String,
    val puntuacion: Int, val precio: Double?, val creadaEn: Long,
    val confirmada: Boolean
) {
    fun aAlerta() = AlertaServidor(
        id, assetId, simbolo, puntuacion, titulo, detalle, nivel,
        precio, creadaEn, confirmada
    )
    companion object {
        fun de(a: AlertaServidor) = AlertaServidorEntity(
            a.id, a.assetId, a.simbolo, a.titulo, a.detalle, a.nivel,
            a.puntuacion, a.precio, a.creadaEn, a.confirmada
        )
    }
}

@Dao
interface CryptoDao {
    @Query("SELECT * FROM quotes")
    suspend fun quotes(): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarQuotes(q: List<QuoteEntity>)

    @Query("SELECT * FROM news ORDER BY publicadoEn DESC LIMIT 300")
    suspend fun news(): List<NewsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarNews(n: List<NewsEntity>)

    @Query("DELETE FROM news WHERE enlace NOT IN (SELECT enlace FROM news ORDER BY publicadoEn DESC LIMIT 300)")
    suspend fun podarNews()

    // ----- Fase 2: reglas, alertas, seguimiento y evaluaciones -----
    @Query("SELECT * FROM reglas ORDER BY creadaEn DESC")
    suspend fun reglas(): List<ReglaEntity>

    @Insert
    suspend fun insertarRegla(r: ReglaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRegla(r: ReglaEntity)

    @Query("DELETE FROM reglas WHERE id = :id")
    suspend fun borrarRegla(id: Long)

    /** Fase 62: eliminar todas las reglas de una vez. */
    @Query("DELETE FROM reglas")
    suspend fun borrarTodasReglas()

    @Query("UPDATE reglas SET ultimaDisparadaEn = :cuando WHERE id = :id")
    suspend fun marcarReglaDisparada(id: Long, cuando: Long)

    @Query("SELECT * FROM alertas ORDER BY disparadaEn DESC LIMIT 200")
    suspend fun alertas(): List<AlertaEntity>

    @Query("SELECT * FROM alertas WHERE id = :id")
    suspend fun alerta(id: Long): AlertaEntity?

    @Insert
    suspend fun insertarAlerta(a: AlertaEntity): Long

    /** Fase 63: eliminar una alerta disparada (p. ej. la de
     *  S&P 500 que quedaba permanente sin boton). Se borra el
     *  grupo visible completo (misma descripcion y puntuacion)
     *  para que no reaparezca su duplicada. */
    @Query("DELETE FROM alertas WHERE descripcion = :descripcion AND puntuacion = :puntuacion")
    suspend fun borrarAlertaDisparada(descripcion: String, puntuacion: Int)

    @Query("SELECT * FROM seguimientos ORDER BY programadaPara ASC")
    suspend fun seguimientos(): List<SeguimientoEntity>

    @Insert
    suspend fun insertarSeguimientos(s: List<SeguimientoEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSeguimiento(s: SeguimientoEntity)

    @Query("SELECT * FROM seguimientos WHERE estado = 'PENDIENTE' AND programadaPara <= :ahora ORDER BY programadaPara ASC")
    suspend fun seguimientosVencidos(ahora: Long): List<SeguimientoEntity>

    @Insert
    suspend fun insertarEvaluacion(e: EvaluacionEntity)

    @Query("SELECT * FROM evaluaciones ORDER BY evaluadaEn DESC LIMIT 30")
    suspend fun evaluaciones(): List<EvaluacionEntity>

    @Query("DELETE FROM evaluaciones WHERE id NOT IN (SELECT id FROM evaluaciones ORDER BY evaluadaEn DESC LIMIT 100)")
    suspend fun podarEvaluaciones()

    // ----- Fase 3: reglas de alertas de noticias -----
    @Query("SELECT * FROM reglas_noticias ORDER BY creadaEn DESC")
    suspend fun reglasNoticias(): List<ReglaNoticiaEntity>

    @Insert
    suspend fun insertarReglaNoticia(r: ReglaNoticiaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarReglaNoticia(r: ReglaNoticiaEntity)

    @Query("DELETE FROM reglas_noticias WHERE id = :id")
    suspend fun borrarReglaNoticia(id: Long)

    // ----- Fase 4: series históricas para correlaciones -----
    @Query("SELECT * FROM series")
    suspend fun series(): List<SerieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSeries(s: List<SerieEntity>)

    // ----- 0.4.2: miedo y codicia guardado para pintar al instante -----
    @Query("SELECT * FROM miedo_codicia WHERE id = 1")
    suspend fun miedoCodicia(): MiedoCodiciaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarMiedoCodicia(m: MiedoCodiciaEntity)

    // ----- Fase 5: anomalías, calendario macro y caché de flujos -----
    @Query("SELECT * FROM anomalias_historial ORDER BY detectadaEn DESC LIMIT 100")
    suspend fun anomaliasHistorial(): List<AnomaliaEntity>

    @Insert
    suspend fun insertarAnomalias(a: List<AnomaliaEntity>)

    @Query("DELETE FROM anomalias_historial WHERE id NOT IN " +
        "(SELECT id FROM anomalias_historial ORDER BY detectadaEn DESC LIMIT 300)")
    suspend fun podarAnomalias()

    @Query("SELECT * FROM eventos_macro ORDER BY instanteEn ASC")
    suspend fun eventosMacro(): List<EventoMacroEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarEventosMacro(e: List<EventoMacroEntity>)

    @Query("SELECT * FROM cache_fase5 WHERE clave = :clave")
    suspend fun cacheFase5(clave: String): CacheFase5Entity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCacheFase5(c: CacheFase5Entity)

    // ----- Fase 6: historial de análisis IA -----
    @Query("SELECT * FROM analisis_ia ORDER BY generadoEn DESC LIMIT 50")
    suspend fun analisisIA(): List<AnalisisIAEntity>

    @Insert
    suspend fun insertarAnalisisIA(a: AnalisisIAEntity): Long

    @Query("DELETE FROM analisis_ia WHERE id NOT IN " +
        "(SELECT id FROM analisis_ia ORDER BY generadoEn DESC LIMIT 100)")
    suspend fun podarAnalisisIA()

    // ----- Fase 7: autodiagnóstico y alertas del servidor -----
    @Insert
    suspend fun insertarDiagnosticos(d: List<DiagnosticoEntity>)

    @Query("DELETE FROM diagnosticos WHERE id NOT IN " +
        "(SELECT id FROM diagnosticos ORDER BY comprobadoEn DESC LIMIT 300)")
    suspend fun podarDiagnosticos()

    @Query("SELECT * FROM diagnosticos ORDER BY comprobadoEn DESC LIMIT 60")
    suspend fun diagnosticos(): List<DiagnosticoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarAlertasServidor(a: List<AlertaServidorEntity>)

    @Query("SELECT * FROM alertas_servidor ORDER BY creadaEn DESC LIMIT 100")
    suspend fun alertasServidor(): List<AlertaServidorEntity>

    // ----- Fase 8: memoria histórica -----
    @Insert
    suspend fun insertarMemoriaFase8(m: MemoriaFase8Entity): Long

    @Query("SELECT * FROM memoria_fase8 ORDER BY creadoEn DESC LIMIT 100")
    suspend fun memoriaFase8(): List<MemoriaFase8Entity>

    @Query("DELETE FROM memoria_fase8 WHERE id NOT IN " +
        "(SELECT id FROM memoria_fase8 ORDER BY creadoEn DESC LIMIT 300)")
    suspend fun podarMemoriaFase8()

    // ----- Fase 9: aprendizaje medido -----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarAjusteAprendizaje(a: AjusteAprendizajeEntity)

    @Query("SELECT * FROM ajustes_aprendizaje ORDER BY decididoEn DESC")
    suspend fun ajustesAprendizaje(): List<AjusteAprendizajeEntity>
}

@Database(
    entities = [
        QuoteEntity::class, NewsEntity::class, ReglaEntity::class,
        AlertaEntity::class, SeguimientoEntity::class, EvaluacionEntity::class,
        ReglaNoticiaEntity::class, SerieEntity::class, MiedoCodiciaEntity::class,
        AnomaliaEntity::class, EventoMacroEntity::class, CacheFase5Entity::class,
        AnalisisIAEntity::class, DiagnosticoEntity::class,
        AlertaServidorEntity::class, MemoriaFase8Entity::class,
        AjusteAprendizajeEntity::class
    ],
    version = 11, exportSchema = false
)
abstract class CryptoDb : RoomDatabase() {
    abstract fun dao(): CryptoDao
    companion object {
        @Volatile private var instancia: CryptoDb? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reglas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`assetId` TEXT NOT NULL, `tipo` TEXT NOT NULL, `direccion` TEXT NOT NULL, " +
                        "`umbral` REAL NOT NULL, `activa` INTEGER NOT NULL, `enfriamientoMin` INTEGER NOT NULL, " +
                        "`creadaEn` INTEGER NOT NULL, `ultimaDisparadaEn` INTEGER)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `alertas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`reglaId` INTEGER NOT NULL, `assetId` TEXT NOT NULL, `descripcion` TEXT NOT NULL, " +
                        "`precio` REAL NOT NULL, `valorObservado` REAL NOT NULL, `variacion1h` REAL, " +
                        "`variacion24h` REAL NOT NULL, `puntuacion` INTEGER NOT NULL, `nivel` TEXT NOT NULL, " +
                        "`desglose` TEXT NOT NULL, `fuente` TEXT NOT NULL, `datoEn` INTEGER NOT NULL, " +
                        "`disparadaEn` INTEGER NOT NULL, `notificada` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `seguimientos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`alertaId` INTEGER NOT NULL, `minutosObjetivo` INTEGER NOT NULL, " +
                        "`programadaPara` INTEGER NOT NULL, `comprobadaEn` INTEGER, `precio` REAL, " +
                        "`variacionDesdeAlerta` REAL, `estado` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `evaluaciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`evaluadaEn` INTEGER NOT NULL, `origen` TEXT NOT NULL, `detalle` TEXT NOT NULL, " +
                        "`reglasEvaluadas` INTEGER NOT NULL, `disparadas` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `news` ADD COLUMN `primaria` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `news` ADD COLUMN `primeraVistaEn` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reglas_noticias` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`texto` TEXT NOT NULL, `esActivo` INTEGER NOT NULL, " +
                        "`estadoMinimo` INTEGER NOT NULL, `activa` INTEGER NOT NULL, " +
                        "`enfriamientoMin` INTEGER NOT NULL, `creadaEn` INTEGER NOT NULL, " +
                        "`ultimaDisparadaEn` INTEGER, `ultimoExpedienteId` TEXT)"
                )
            }
        }

        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `series` (`assetId` TEXT NOT NULL, " +
                        "`puntos` TEXT NOT NULL, `fuente` TEXT NOT NULL, " +
                        "`descargadaEn` INTEGER NOT NULL, PRIMARY KEY(`assetId`))"
                )
            }
        }

        private val MIGRACION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `quotes` ADD COLUMN `velas` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `miedo_codicia` (" +
                        "`id` INTEGER NOT NULL, `valor` INTEGER NOT NULL, " +
                        "`valorAyer` INTEGER, `datoEn` INTEGER NOT NULL, " +
                        "`obtenidoEn` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `anomalias_historial` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`assetId` TEXT NOT NULL, `simbolo` TEXT NOT NULL, " +
                        "`zRendimiento` REAL, `variacion24h` REAL NOT NULL, " +
                        "`precio` REAL NOT NULL, `sinNoticia` INTEGER NOT NULL, " +
                        "`explicacion` TEXT NOT NULL, `detectadaEn` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `eventos_macro` (" +
                        "`id` TEXT NOT NULL, `organismo` TEXT NOT NULL, " +
                        "`titulo` TEXT NOT NULL, `detalle` TEXT NOT NULL, " +
                        "`instanteEn` INTEGER NOT NULL, `zonaOrigen` TEXT NOT NULL, " +
                        "`impacto` TEXT NOT NULL, `enlace` TEXT NOT NULL, " +
                        "`fuente` TEXT NOT NULL, `guardadoEn` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cache_fase5` (" +
                        "`clave` TEXT NOT NULL, `texto` TEXT NOT NULL, " +
                        "`obtenidoEn` INTEGER NOT NULL, PRIMARY KEY(`clave`))"
                )
            }
        }

        private val MIGRACION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `analisis_ia` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`assetId` TEXT NOT NULL, `simbolo` TEXT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, `precio` REAL NOT NULL, " +
                        "`variacion24h` REAL NOT NULL, `sesgo` TEXT NOT NULL, " +
                        "`puntuacion` INTEGER NOT NULL, " +
                        "`confianza` INTEGER NOT NULL, `resumen` TEXT NOT NULL, " +
                        "`evidencias` TEXT NOT NULL, `riesgos` TEXT NOT NULL, " +
                        "`invalidacion` TEXT NOT NULL, " +
                        "`escenarios` TEXT NOT NULL, `modoUsado` TEXT NOT NULL, " +
                        "`proveedor` TEXT NOT NULL, `modelo` TEXT NOT NULL, " +
                        "`generadoEn` INTEGER NOT NULL, `costeUsd` REAL, " +
                        "`tokensEntrada` INTEGER NOT NULL, " +
                        "`tokensSalida` INTEGER NOT NULL, `textoRemoto` TEXT)"
                )
            }
        }

        private val MIGRACION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `diagnosticos` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fuente` TEXT NOT NULL, `estado` TEXT NOT NULL, " +
                        "`latenciaMs` INTEGER, `detalle` TEXT NOT NULL, " +
                        "`comprobadoEn` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `alertas_servidor` (" +
                        "`id` TEXT NOT NULL, `assetId` TEXT NOT NULL, " +
                        "`simbolo` TEXT NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL, `nivel` TEXT NOT NULL, " +
                        "`puntuacion` INTEGER NOT NULL, `precio` REAL, " +
                        "`creadaEn` INTEGER NOT NULL, " +
                        "`confirmada` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `memoria_fase8` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`tipo` TEXT NOT NULL, `assetId` TEXT NOT NULL, " +
                        "`simbolo` TEXT NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL, `sesgo` TEXT NOT NULL, " +
                        "`probabilidad` INTEGER NOT NULL, " +
                        "`precio` REAL NOT NULL, `creadoEn` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRACION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ajustes_aprendizaje` (" +
                        "`clave` TEXT NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL, `deltaConfianza` INTEGER NOT NULL, " +
                        "`n` INTEGER NOT NULL, `estado` TEXT NOT NULL, " +
                        "`decididoEn` INTEGER NOT NULL, PRIMARY KEY(`clave`))"
                )
            }
        }

        private val MIGRACION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Fase 19: caché de traducción junto al original.
                db.execSQL("ALTER TABLE `news` ADD COLUMN `tituloTraducido` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `resumenTraducido` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `idiomaDetectado` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `estadoTraduccion` TEXT NOT NULL DEFAULT 'SIN_PROCESAR'")
                db.execSQL("ALTER TABLE `news` ADD COLUMN `motivoTraduccion` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun get(context: Context): CryptoDb = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(
                context.applicationContext, CryptoDb::class.java, "cryptoalert.db"
            ).addMigrations(
                MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5, MIGRACION_5_6,
                MIGRACION_6_7, MIGRACION_7_8, MIGRACION_8_9, MIGRACION_9_10, MIGRACION_10_11
            ).build().also { instancia = it }
        }
    }
}
