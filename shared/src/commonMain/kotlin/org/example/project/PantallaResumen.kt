package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PantallaResumen(control: ControlEntrenamiento, alVolver: () -> Unit) {
    // «favorito» por voz: entra por el mismo sitio que el botón, con origen VOZ.
    val reconocedor = rememberEscuchaContinua { frase ->
        if (interpretar(frase) == Accion.FAVORITO) control.recibir(Accion.FAVORITO, Origen.VOZ)
    }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("¡Entrenamiento hecho!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        IndicadorVoz(reconocedor.estado)

        // Repeticiones por ejercicio
        Column(
            Modifier.fillMaxWidth().background(GrisClaro, RoundedCornerShape(16.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            control.rutina.ejercicios.forEachIndexed { i, e ->
                val hechas = control.hechas[i]
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(e.nombre, fontSize = 20.sp)
                    Text(
                        "$hechas / ${e.objetivo}", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        color = if (hechas >= e.objetivo) VerdeOscuro else GrisOscuro,
                    )
                }
            }
        }

        Text("Tiempo total: ${formatearTiempo(control.segundos)}", fontSize = 20.sp)

        // Últimas órdenes con su origen
        Text("Últimas órdenes", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        if (control.historial.isEmpty()) Text("Ninguna", fontSize = 16.sp, modifier = Modifier.fillMaxWidth())
        control.historial.take(5).forEach { orden ->
            Text("${orden.origen.texto}: «${orden.accion.palabra}»", fontSize = 16.sp, modifier = Modifier.fillMaxWidth())
        }

        Boton(
            if (control.favorito) "Guardada como favorita" else "Guardar como favorito",
            Modifier.fillMaxWidth(), principal = !control.favorito,
        ) { control.recibir(Accion.FAVORITO, Origen.TOQUE) }
        Boton("Volver al inicio", Modifier.fillMaxWidth(), principal = false) { alVolver() }
    }
}