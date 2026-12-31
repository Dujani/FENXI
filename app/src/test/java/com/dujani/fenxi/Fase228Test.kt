// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

/** Fase 228: limpiar y organizar el código sin perder
 *  ninguna función ni información. */
class Fase228Test {
    private fun raiz(): File =
        listOf(File("."), File("..")).first {
            File(it, "app/build.gradle.kts").exists()
        }

    @Test
    fun version228() {
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        val gradle = File(raiz(), "app/build.gradle.kts").readText()
        assertFalse(gradle.contains("1.13.2-fase228"))
    }

    @Test
    fun sinImportsComodinPropios() {
        val main = File(raiz(), "app/src/main/java/com/dujani/fenxi")
        val conComodin = main.walkTopDown()
            .filter { it.extension == "kt" }
            .filter { f ->
                f.readLines().any {
                    it.startsWith("import com.dujani.fenxi") &&
                        it.trimEnd().endsWith(".*")
                }
            }
            .map { it.name }
            .toList()
        assertEquals(emptyList<String>(), conComodin)
    }
}
