package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Zona RA: colocar la esterilla virtual en el suelo y comprobar que el móvil está a buena distancia.
 * Usa la cámara TRASERA; Entrenamiento usa la FRONTAL. Nunca hay dos cámaras abiertas a la vez:
 * al salir de esta pantalla la trasera se apaga sola.
 */
@Composable
fun PantallaZonaRA(control: ControlEntrenamiento, alVolver: () -> Unit) {
    var estado by remember { mutableStateOf(EstadoRA()) }

    // Las órdenes «colocar» y «quitar» llegan a ControlEntrenamiento como todas las demás.
    // Se guarda el valor al entrar para que una orden de una visita anterior no coloque nada solo.
    val colocarInicial = remember { control.colocarRA }
    val quitarInicial = remember { control.quitarRA }

    // Voz: «colocar», «quitar» y «ayuda».
    val reconocedor = rememberEscuchaContinua { frase ->
        val accion = interpretar(frase)
        if (accion == Accion.COLOCAR || accion == Accion.QUITAR || accion == Accion.AYUDA)
            control.recibir(accion, Origen.VOZ)
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Zona RA", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        IndicadorVoz(reconocedor.estado)
        Text(compatibilidadRA(), fontSize = 16.sp)

        // Componente «Instrucción de RA»: siempre dice qué hacer ahora.
        val fase = faseRA(estado)
        val d = estado.distanciaM
        InstruccionRA(
            fase,
            if (fase == FaseRA.COLOCADO && d != null) "${metrosConComa(d)} m · ${consejo(d)}"
            else textoInstruccion(fase, estado),
        )

        ConCamara {
            EscenaRA(
                Modifier.fillMaxWidth().height(440.dp),
                permitirColocar = true,
                quitar = control.quitarRA - quitarInicial,
                colocar = control.colocarRA - colocarInicial,
            ) { estado = it }
        }

        // Alternativa táctil de las órdenes de voz.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Boton("Colocar", Modifier.weight(1f)) { control.recibir(Accion.COLOCAR, Origen.TOQUE) }
            Boton("Quitar esterilla", Modifier.weight(1f), principal = false) { control.recibir(Accion.QUITAR, Origen.TOQUE) }
        }
        Boton("Ayuda", Modifier.fillMaxWidth(), principal = false) { control.recibir(Accion.AYUDA, Origen.TOQUE) }
        if (control.mostrarAyuda) Text(
            "Órdenes de voz: «colocar» pone la esterilla en el centro de la imagen, «quitar» la quita. " +
                "También puedes tocar el suelo o usar los botones.",
            fontSize = 16.sp,
        )

        // Transición entre cámaras: se explica antes de que pase.
        Text(
            "Al volver se apaga la cámara trasera. Para entrenar se usa la frontal: " +
                "apoya el móvil en el suelo, en un extremo de la esterilla, con la pantalla mirando hacia ti.",
            fontSize = 16.sp,
        )
        Boton("Volver al inicio", Modifier.fillMaxWidth()) { alVolver() }
    }
}
