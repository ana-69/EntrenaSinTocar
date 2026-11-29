package org.example.project

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlin.time.TimeSource

@Composable
fun Paso5() = ConCamara {
    val reloj = remember { TimeSource.Monotonic.markNow() }
    val contador = remember { ContadorSentadillas() }      // paso 3
    val cruz = remember { PosturaMantenida(2000) }         // paso 4
    var postura by remember { mutableStateOf<Postura?>(null) }
    var repeticiones by remember { mutableIntStateOf(0) }
    var pausado by remember { mutableStateOf(false) }
    var progreso by remember { mutableFloatStateOf(0f) }

    Text("Sentadillas: $repeticiones", style = MaterialTheme.typography.displaySmall)
    // Una sola instrucción, la más importante en cada momento.
    Text(
        when {
            pausado -> "⏸ En pausa. Brazos en cruz 2 s para seguir"
            encuadre(postura) != Encuadre.CORRECTO -> "No cuento: colócate para que te vea entero"
            contador.abajo -> "⬇ Bien, ahora sube"
            else -> "⬆ Baja"
        },
        style = MaterialTheme.typography.titleMedium,
    )
    LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth())

    CamaraConEsqueleto(postura) { nueva ->
        postura = nueva
        // 1) La postura de pausa, aunque esté en pausa: es la que la quita.
        val ahora = reloj.elapsedNow().inWholeMilliseconds
        if (cruz.actualizar(brazosEnCruz(nueva), ahora)) pausado = !pausado
        progreso = cruz.progreso
        // 2) Solo cuenta en marcha y viéndote entero (paso 1, marcador de encuadre).
        if (!pausado && encuadre(nueva) == Encuadre.CORRECTO) {
            anguloRodilla(nueva)?.let { contador.nuevoAngulo(it) }
        }
        repeticiones = contador.repeticiones
    }
}
