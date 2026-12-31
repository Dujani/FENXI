// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas


import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 11: distribución reconstruida de cada referencia fase01-fase10.
// Geometría medida sobre el rectángulo de pantalla de cada lámina
// (la maqueta trae marco y fondo exterior que no forman parte de la
// interfaz): margen lateral ~3,4 % del ancho, cabecera ~7 % del alto,
// chip de fase ~3 %, título grande ~9-12 %, tarjetas a todo el ancho
// con separación ~1 % y navegación inferior ~7 %. Los valores viven
// aquí y las pantallas los consumen; detalle en docs/FASE-11.md.
object DistribucionReferencia {
    val margenPantalla = 14.dp
    val separacionBloques = 10.dp
    val radioTarjeta = 16.dp
    val rellenoTarjeta = 14.dp
    val altoBarraFase = 52.dp
    val altoCabecera = 64.dp
    val altoNavegacion = 66.dp
    val tituloGrandeSp = 37.sp
    val tituloTarjetaSp = 15.sp
    val subtituloSp = 13.sp
    val etiquetaSp = 11.sp
}

