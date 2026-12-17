package org.example.project

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.TimeSource

/** De dónde llega cada orden. */
enum class Origen(val texto: String) { VOZ("Voz"), POSTURA("Postura"), TOQUE("Toque"), GESTO("Gesto"), CARA("Cara"),  }

/** Las acciones del mapa de órdenes, con su palabra. */
enum class Accion(val palabra: String) {
    EMPEZAR("empezar"), PAUSA("pausa"), SIGUIENTE("siguiente"),
    TERMINAR("terminar"), AYUDA("ayuda"), FAVORITO("favorito"), COLOCAR("colocar"), QUITAR("quitar"),
}

/** En qué momento está el entrenamiento. */
enum class Fase { PREPARADO, EN_MARCHA, EN_PAUSA, TERMINADO }

data class Ejercicio(val nombre: String, val objetivo: Int)
data class Rutina(val nombre: String, val ejercicios: List<Ejercicio>)

val SUAVE = Rutina("Suave", listOf(Ejercicio("Sentadillas", 8), Ejercicio("Zancadas", 8), Ejercicio("Sentadillas", 8)))
val INTENSA = Rutina("Intensa", listOf(Ejercicio("Sentadillas", 15), Ejercicio("Zancadas", 16), Ejercicio("Sentadillas", 20)))

/** Una orden recibida, con su origen (se enseña en Resumen). */
data class Orden(val accion: Accion, val origen: Origen)

/** Convierte una frase en una acción. null = «no te he entendido». */
fun interpretar(frase: String): Accion? {
    val palabras = frase.lowercase().split(" ", ",", ".", "!", "¡", "?", "¿").filter { it.isNotBlank() }
    return when {
        "siguiente" in palabras -> Accion.SIGUIENTE
        "empezar" in palabras || "sigue" in palabras -> Accion.EMPEZAR
        "pausa" in palabras || "para" in palabras -> Accion.PAUSA
        "terminar" in palabras -> Accion.TERMINAR
        "ayuda" in palabras -> Accion.AYUDA
        "favorito" in palabras -> Accion.FAVORITO
        "colocar" in palabras -> Accion.COLOCAR
        "quitar" in palabras -> Accion.QUITAR
        else -> null
    }
}

fun accionDeGesto(nombre: String): Accion? = when (nombre) {
    "Thumb_Up" -> Accion.SIGUIENTE
    "Open_Palm" -> Accion.PAUSA

    else -> null
}


/** Todas las órdenes (voz, postura y toque) llegan aquí, a recibir(). */
class ControlEntrenamiento(
    val rutina: Rutina,
    private val reloj: () -> Long = TimeSource.Monotonic.markNow().let { inicio -> { inicio.elapsedNow().inWholeMilliseconds } },
) {
    fun ahora(): Long = reloj()

    var fase by mutableStateOf(Fase.PREPARADO)
        private set
    var indice by mutableIntStateOf(0)
        private set
    var segundos by mutableIntStateOf(0)
    var mostrarAyuda by mutableStateOf(false)
        private set
    var favorito by mutableStateOf(false)
        private set
    var colocarRA by mutableIntStateOf(0)
        private set
    var quitarRA by mutableIntStateOf(0)
        private set

    /** Repeticiones hechas de cada ejercicio de la rutina. */
    val hechas = mutableStateListOf<Int>().apply { repeat(rutina.ejercicios.size) { add(0) } }
    /** Últimas órdenes, la más reciente primero. */
    val historial = mutableStateListOf<Orden>()

    private val ultimaVez = mutableMapOf<Accion, Long>()
    private var contador = ContadorSentadillas()

    val ejercicio: Ejercicio get() = rutina.ejercicios[indice]
    val repeticiones: Int get() = hechas[indice]
    val objetivoCumplido: Boolean get() = repeticiones >= ejercicio.objetivo
    val abajo: Boolean get() = contador.abajo

    /** Requisito 1: la misma acción repetida en menos de 1 s, venga de donde venga, se ignora. */
    fun recibir(accion: Accion, origen: Origen): Boolean {
        val ahora = ahora()
        val antes = ultimaVez[accion]
        if (antes != null && ahora - antes < 1000) return false
        ultimaVez[accion] = ahora
        historial.add(0, Orden(accion, origen))
        when (accion) {
            Accion.EMPEZAR -> if (fase == Fase.PREPARADO || fase == Fase.EN_PAUSA) fase = Fase.EN_MARCHA
            Accion.PAUSA -> if (fase == Fase.EN_MARCHA) fase = Fase.EN_PAUSA
            Accion.SIGUIENTE -> if (fase == Fase.EN_MARCHA || fase == Fase.EN_PAUSA) siguiente()
            Accion.TERMINAR -> fase = Fase.TERMINADO
            Accion.AYUDA -> mostrarAyuda = !mostrarAyuda
            Accion.FAVORITO -> favorito = true
            Accion.COLOCAR -> colocarRA++
            Accion.QUITAR -> quitarRA++
        }
        return true
    }

    /** Brazos en cruz 2 s: al principio o en pausa = empezar; en marcha = pausa. */
    fun accionBrazosEnCruz(): Accion? = when (fase) {
        Fase.PREPARADO, Fase.EN_PAUSA -> Accion.EMPEZAR
        Fase.EN_MARCHA -> Accion.PAUSA
        Fase.TERMINADO -> null
    }

    /** Solo cuenta en marcha y si aún no ha llegado al objetivo. */
    fun nuevoAngulo(grados: Float) {
        if (fase != Fase.EN_MARCHA || objetivoCumplido) return
        val antes = contador.repeticiones
        contador.nuevoAngulo(grados)
        if (contador.repeticiones > antes) hechas[indice] = hechas[indice] + 1
    }

    fun siguiente() {
        if (indice < rutina.ejercicios.lastIndex) {
            indice++
            contador = ContadorSentadillas()   // las zancadas también doblan la rodilla
        } else {
            fase = Fase.TERMINADO
        }
    }
}