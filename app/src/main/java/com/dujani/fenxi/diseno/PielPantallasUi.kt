// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno


import androidx.compose.runtime.compositionLocalOf

// Fase 45: piel exacta por pantalla. La pantalla activa manda su
// numero y cada placa, boton y fondo usa los assets recortados de
// ESA imagen subida por Dujani, no los de la 001.
val LocalPiel45 = compositionLocalOf { PielPantallasCore.pieles.first() }

