package org.example.project


import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Escucha sin parar: pide una frase al Reconocedor del Tema 5, se la pasa a [alOir]
 * y vuelve a escuchar. Así el usuario no tiene que tocar nada para dar órdenes.
 * Al salir de la pantalla, LaunchedEffect se cancela y deja de escuchar.
 */
@Composable
fun rememberEscuchaContinua(alOir: (String) -> Unit): Reconocedor {
    val reconocedor = rememberReconocedor()
    val alOirActual by rememberUpdatedState(alOir)   // siempre la versión más nueva de alOir
    LaunchedEffect(reconocedor) {
        while (true) {
            delay(300)   // deja que se libere el micro antes de volver a abrirlo
            // escuchar() avisa con una llamada; suspendCoroutine la convierte en "esperar el resultado".
            val frase = suspendCoroutine<String> { cont ->
                var hecho = false
                reconocedor.escuchar { if (!hecho) { hecho = true; cont.resume(it) } }
            }
            if (frase.isNotBlank()) alOirActual(frase)
        }
    }
    return reconocedor
}