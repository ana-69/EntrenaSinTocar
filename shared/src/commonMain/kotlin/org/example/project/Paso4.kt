package org.example.project

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.time.TimeSource

@Composable
fun Paso4() = ConCamara {
    val reloj = remember { TimeSource.Monotonic.markNow() }
    val cruz = remember { PosturaMantenida(2000) }
    var postura by remember { mutableStateOf<Postura?>(null) }
    var pausado by remember { mutableStateOf(false) }
    var progreso by remember { mutableFloatStateOf(0f) }

    Text(if (pausado) "⏸ EN PAUSA" else "▶ EN MARCHA", style = MaterialTheme.typography.headlineMedium)
    Text("Pon los brazos en cruz 2 segundos para cambiar")
    LinearProgressIndicator(progress = { progreso })
    CamaraConEsqueleto(postura) { nueva ->
        postura = nueva
        val ahora = reloj.elapsedNow().inWholeMilliseconds
        if (cruz.actualizar(brazosEnCruz(nueva), ahora)) pausado = !pausado
        progreso = cruz.progreso
    }
}
