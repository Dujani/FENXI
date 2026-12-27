// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.Familias157
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase173Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun iaDisponibleRealOMotivoExacto() {
        val alg = leer("analisis/Algoritmos31.kt")
        assertTrue(alg.contains("iaPuntuacion173"))
        assertTrue(alg.contains("IA LOCAL DE LA APP"))
        assertTrue(alg.contains("SIN COTIZACION REAL DE"))
        assertTrue(alg.contains("grupo.detalle.uppercase()"))
        // Cabecera oculta, informacion dentro.
        assertFalse(alg.contains(
            "Etiqueta43(\"IA UNIVERSAL"))
        assertFalse(alg.contains("CON DATO REAL · MODELOS"))
    }

    @Test fun aprendizajeMemoriaVerdadYAnacroniaFuera() {
        val alg = leer("analisis/Algoritmos31.kt")
        assertTrue(alg.contains("memoria173"))
        assertTrue(alg.contains("casosDesdeAlertas"))
        assertTrue(alg.contains("ultimoResultado173"))
        assertTrue(alg.contains(
            "quitada ANACRONIA de abajo de"))
        assertFalse(alg.contains(
            "PanelMaquinaTiempo149(state, def,\n" +
                "            complemento = complemento128"))
        // Memoria real vota 5/5 con valores pasados.
        val resultados = Algoritmos31.nombres.map {
            Algoritmos31.Resultado(it, 10.0) }
        val memoria = listOf(
            Triple("Pesos", 20.0, "motivo"),
            Triple("Casos", 30.0, "motivo"),
            Triple("Maquina", -10.0, "motivo"),
            Triple("Historial", 5.0, "motivo"),
            Triple("Temporalidad", 15.0, "motivo"))
        val votos = Familias157.votar(resultados,
            emptyMap(), emptyList(), 40.0, null, null,
            memoria173 = memoria)
        val familia = votos.first {
            it.familia == "APRENDIZAJE Y MEMORIA" }
        assertEquals(5, familia.conDato)
        assertEquals(5, familia.total)
        assertNotNull(familia.puntuacion)
    }

    @Test fun indicadoresYBotonesFueraDeContorno() {
        val ind = leer("analisis/IndicadoresVwap.kt")
        // Fase 177: indicadores dentro de su propio contorno.
        assertTrue(ind.contains("dentro de su propio contorno"))
        assertTrue(ind.contains("incluirAlgoritmos173"))
        assertTrue(ind.contains(
            "RSI · ÍNDICE DE FUERZA RELATIVA"))
        assertTrue(ind.contains(
            "VWAP · PRECIO MEDIO PONDERADO POR VOLUMEN"))
        val pant = leer("pantallas/PantallasPrincipales.kt")
        val iInd = pant.indexOf(
            "PanelIndicadores56(state, def, serie,\n" +
                "            incluirAlgoritmos173 = false)")
        // Fase 184: ya no hay botones grandes debajo
        // de los indicadores; la fila MAX/MIN/VOLUMEN/
        // VARIACION va bajo los puntos de la grafica.
        assertTrue(iInd >= 0)
        assertFalse(pant.contains("PanelBotones180"))
        assertTrue(pant.contains(
            "filaBajoPuntos184 = { FilaDatos184Ui(state, def) }"))
    }

    @Test fun version173() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
