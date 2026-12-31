// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.Familias157

/** Fase 232: todos los algoritmos sin excepción y
 *  todas las IA sin excepción, unidos y entrelazados
 *  en todos los apartados y en Automático. El
 *  inventario ya no agrupa «68 algoritmos» en una
 *  sola línea: cada algoritmo del catálogo auditado
 *  (50 + 18 extras = 68 únicos), cada fuente de IA
 *  y cada apartado salen uno por uno con usado o
 *  motivo exacto en español. Sin doble voto: un
 *  nombre repetido cuenta una sola vez y el resto
 *  se declara excluido por duplicado, nunca suma
 *  dos veces. Configurado no es usado: solo consta
 *  usado lo que calculó o respondió de verdad. */
object Entrelazado232 {

    /** Apartados reales de la aplicación y qué
     *  motores los alimentan. Todos los apartados
     *  de análisis usan algoritmos e IA del mismo
     *  cálculo compartido; Manual y Ajustes no
     *  analizan mercado y se declara el motivo. */
    val apartados232: List<Triple<String, Boolean, String>> =
        listOf(
            Triple("INICIO", true,
                "ALGORITMOS E IA DEL ANÁLISIS " +
                    "COMPARTIDO EN SEÑAL Y RADAR"),
            Triple("SEÑALES", true,
                "ALGORITMOS, FAMILIAS E IA VOTAN " +
                    "EN EL CONSENSO"),
            Triple("MERCADO", true,
                "ALGORITMOS E IA POR ACTIVO EN " +
                    "DETALLE Y ANACRONÍA"),
            Triple("BALLENAS", true,
                "ALGORITMOS DE FLUJO E IA EN EL " +
                    "ANÁLISIS DEL ACTIVO"),
            Triple("NOTICIAS", true,
                "CLASIFICACIÓN IA Y ALGORITMOS DE " +
                    "IMPACTO ENTRELazADOS"),
            Triple("ALERTAS", true,
                "ALGORITMOS DE REGLAS E IA DEL " +
                    "ANÁLISIS COMPARTIDO"),
            Triple("AUTO TRADING", true,
                "AUTOMÁTICO USA ALGORITMOS E IA " +
                    "DISPONIBLES SIN EXCEPCIÓN"),
            Triple("SIMULADOR", true,
                "ALGORITMOS E IA CONCORDANTES CON " +
                    "ANACRONÍA, SIN DOBLE VOTO"),
            Triple("EVALUACIÓN Y APRENDIZAJE", true,
                "ALGORITMOS DE APRENDIZAJE E IA " +
                    "MEDIDOS CON CASOS REALES"),
            Triple("MANUAL", false,
                "GUÍA DE USO: NO ANALIZA MERCADO, " +
                    "NO USA ALGORITMOS NI IA"),
            Triple("AJUSTES", false,
                "CONFIGURACIÓN: AQUÍ SE ELIGEN IA " +
                    "Y MODELOS, NO SE ANALIZA"))

    private fun clave232(nombre: String): String =
        nombre.uppercase()
            .replace(Regex("[^A-ZÁÉÍÓÚÑ0-9]"), "")

    /** Una línea por algoritmo del catálogo completo:
     *  los 50 calculados con su puntuación real o su
     *  motivo sin dato, y los 18 extras con el dato
     *  que los alimenta o su motivo exacto. */
    fun lineasAlgoritmos232(
        resultados: List<Algoritmos31.Resultado>,
        extrasConDato: Map<String, String>
    ): List<Recurso216> {
        val porNombre = resultados.associateBy {
            clave232(it.nombre) }
        val vistos = mutableSetOf<String>()
        return Familias157.catalogo().map { entrada ->
            val clave = clave232(entrada.nombre)
            val nombre = "ALGORITMO · " +
                entrada.nombre.uppercase() +
                " (" + entrada.familia + ")"
            if (!vistos.add(clave)) {
                Recurso216(nombre, false,
                    "DUPLICADO DEL CATÁLOGO: CUENTA " +
                        "UNA SOLA VEZ, SIN DOBLE VOTO")
            } else {
                val r = porNombre[clave]
                val extra = extrasConDato[entrada.nombre]
                when {
                    r?.puntuacion != null -> Recurso216(
                        nombre, true,
                        "CALCULADO AHORA · PUNTUACIÓN " +
                            "%+.0f".format(r.puntuacion) +
                            " · VOTA EN SU FAMILIA UNA " +
                            "SOLA VEZ" +
                            if (entrada.repetidoEn
                                    .isNotBlank())
                                " · " + entrada.repetidoEn
                                    .uppercase()
                            else "")
                    extra != null -> Recurso216(
                        nombre, true, extra)
                    r != null -> Recurso216(
                        nombre, false,
                        r.motivoSinDato.uppercase() +
                            " · NO VOTA SIN DATO REAL")
                    else -> Recurso216(
                        nombre, false,
                        "SIN DATO REAL QUE LO ALIMENTE " +
                            "AHORA · NO VOTA NI SE INVENTA")
                }
            }
        }
    }

    /** Una línea por fuente de IA detectada en el
     *  análisis; si aún no hay análisis, cada fuente
     *  conocida sale con su motivo, ninguna se
     *  esconde tras un «IA DISPONIBLE» genérico. */
    fun lineasIa232(
        fuentes: List<EstadoFuente216>
    ): List<Recurso216> {
        if (fuentes.isNotEmpty()) {
            val vistos = mutableSetOf<String>()
            return fuentes.map { f ->
                if (!vistos.add(clave232(f.nombre)))
                    Recurso216("IA · " + f.nombre, false,
                        "MISMA FUENTE YA CONTADA: SIN " +
                            "DOBLE VOTO")
                else Recurso216("IA · " + f.nombre,
                    f.usada, f.motivo)
            }
        }
        return listOf(
            "CÁLCULO DE INDICADORES DE LA APP",
            "FREELLMAPI", "MODELOS IA ELEGIDOS " +
                "DISPONIBLES", "MODELO LOCAL", "MLC",
            "ONLINE", "NUBE").map { nombre ->
            Recurso216("IA · " + nombre, false,
                "AÚN SIN ANÁLISIS DE ESTE ACTIVO · " +
                    "SE DETECTA Y SE USA AL ANALIZAR " +
                    "SEGÚN MODELO, CLAVE, SERVIDOR Y " +
                    "CONFIRMACIÓN; SI NO SE USA, " +
                    "MOTIVO EXACTO EN ESPAÑOL")
        }
    }

    /** Una línea por apartado: todos usan algoritmos
     *  e IA del cálculo compartido o se declara por
     *  qué no analizan. */
    fun lineasApartados232(
        hayAnalisis: Boolean
    ): List<Recurso216> =
        apartados232.map { (nombre, analiza, motivo) ->
            Recurso216("APARTADO · " + nombre,
                analiza && hayAnalisis,
                if (analiza && !hayAnalisis)
                    "USA ALGORITMOS E IA DEL ANÁLISIS " +
                        "COMPARTIDO · AÚN SIN ANÁLISIS " +
                        "DE ESTE ACTIVO"
                else motivo)
        }

    /** Resumen honesto del entrelazado completo. */
    fun resumen232(lineas: List<Recurso216>): String {
        val usados = lineas.count { it.usado }
        return "$usados DE ${lineas.size} RECURSOS " +
            "EN USO · ALGORITMOS E IA " +
            "ENTRELazADOS EN TODOS LOS APARTADOS Y EN " +
            "AUTOMÁTICO · SIN DOBLE VOTO"
    }
}
