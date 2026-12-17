package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Pruebas de ControlEntrenamiento: la puerta única por la que entran todas las órdenes.
 * Se usa un reloj falso ([ms]) para poder probar el filtro de 1 segundo sin esperar de verdad.
 */
class ControlEntrenamientoTest {
    private var ms = 0L
    private fun control() = ControlEntrenamiento(SUAVE, reloj = { ms })

    // ---------- Filtro de 1 segundo (requisito 1) ----------

    @Test
    fun laMismaAccionEnMenosDeUnSegundoSeIgnora() {
        val c = control()
        assertTrue(c.recibir(Accion.AYUDA, Origen.VOZ))
        ms = 500
        assertFalse(c.recibir(Accion.AYUDA, Origen.GESTO))   // otro origen, misma acción: se ignora
    }

    @Test
    fun laMismaAccionDespuesDeUnSegundoCuenta() {
        val c = control()
        c.recibir(Accion.AYUDA, Origen.VOZ)
        ms = 1000
        assertTrue(c.recibir(Accion.AYUDA, Origen.TOQUE))
    }

    @Test
    fun accionesDistintasNoSeBloquean() {
        val c = control()
        assertTrue(c.recibir(Accion.EMPEZAR, Origen.TOQUE))
        assertTrue(c.recibir(Accion.PAUSA, Origen.GESTO))
    }

    @Test
    fun cadaOrdenGuardaSuOrigen() {
        val c = control()
        c.recibir(Accion.EMPEZAR, Origen.POSTURA)
        assertEquals(Orden(Accion.EMPEZAR, Origen.POSTURA), c.historial.first())
    }

    // ---------- Fases ----------

    @Test
    fun empezarPoneEnMarchaYPausaPoneEnPausa() {
        val c = control()
        c.recibir(Accion.EMPEZAR, Origen.VOZ)
        assertEquals(Fase.EN_MARCHA, c.fase)
        c.recibir(Accion.PAUSA, Origen.GESTO)
        assertEquals(Fase.EN_PAUSA, c.fase)
    }

    @Test
    fun pausaAntesDeEmpezarNoHaceNada() {
        val c = control()
        c.recibir(Accion.PAUSA, Origen.GESTO)
        assertEquals(Fase.PREPARADO, c.fase)
    }

    @Test
    fun brazosEnCruzEmpiezanOPausanSegunLaFase() {
        val c = control()
        assertEquals(Accion.EMPEZAR, c.accionBrazosEnCruz())
        c.recibir(Accion.EMPEZAR, Origen.POSTURA)
        assertEquals(Accion.PAUSA, c.accionBrazosEnCruz())
    }

    // ---------- Siguiente ----------

    @Test
    fun siguienteAntesDeEmpezarNoCambiaDeEjercicio() {
        val c = control()
        c.recibir(Accion.SIGUIENTE, Origen.GESTO)
        assertEquals(0, c.indice)
    }

    @Test
    fun siguienteEnMarchaPasaAlSiguienteEjercicio() {
        val c = control()
        c.recibir(Accion.EMPEZAR, Origen.TOQUE)
        c.recibir(Accion.SIGUIENTE, Origen.GESTO)
        assertEquals(1, c.indice)
        assertEquals("Zancadas", c.ejercicio.nombre)
    }

    @Test
    fun siguienteEnElUltimoEjercicioTermina() {
        val c = control()
        c.recibir(Accion.EMPEZAR, Origen.TOQUE)
        repeat(3) { ms += 1000; c.recibir(Accion.SIGUIENTE, Origen.GESTO) }
        assertEquals(Fase.TERMINADO, c.fase)
    }

    // ---------- Favorito, colocar y quitar ----------

    @Test
    fun laSonrisaGuardaElFavorito() {
        val c = control()
        c.recibir(Accion.FAVORITO, Origen.CARA)
        assertTrue(c.favorito)
    }

    @Test
    fun colocarYQuitarCuentanLasOrdenes() {
        val c = control()
        c.recibir(Accion.COLOCAR, Origen.VOZ)
        c.recibir(Accion.QUITAR, Origen.TOQUE)
        assertEquals(1, c.colocarRA)
        assertEquals(1, c.quitarRA)
    }

    // ---------- Traducir voz y gestos a acciones ----------

    @Test
    fun interpretarEntiendeLasPalabrasDelMapa() {
        assertEquals(Accion.PAUSA, interpretar("¡Para!"))
        assertEquals(Accion.EMPEZAR, interpretar("sigue"))
        assertEquals(Accion.COLOCAR, interpretar("colocar"))
        assertEquals(Accion.QUITAR, interpretar("quitar"))
        assertNull(interpretar("hola"))
    }

    @Test
    fun soloPalmaYPulgarSonOrdenes() {
        assertEquals(Accion.PAUSA, accionDeGesto("Open_Palm"))
        assertEquals(Accion.SIGUIENTE, accionDeGesto("Thumb_Up"))
        assertNull(accionDeGesto("Victory"))
        assertNull(accionDeGesto("None"))
    }
}
