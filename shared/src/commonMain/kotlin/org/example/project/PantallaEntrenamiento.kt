package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.compareTo

@Composable
fun PantallaEntrenamiento(control: ControlEntrenamiento, alTerminar: () -> Unit) {
    val camara = rememberPermiso(Recurso.CAMARA)
    val cruz = remember { PosturaMantenida(2000) }
    val estabilizador = remember { Estabilizador(imagenes = 5) }
    var viendo by remember { mutableStateOf("None") }
    var progreso by remember { mutableFloatStateOf(0f) }
    var hechas by remember { mutableIntStateOf(0) }
    var mostrarHecha by remember { mutableStateOf(false) }
    var postura by remember { mutableStateOf<Postura?>(null) }
    var progresoCruz by remember { mutableFloatStateOf(0f) }
    var confirmarFin by remember { mutableStateOf(false) }
    var ordenEscrita by remember { mutableStateOf("") }
    var noEntendido by remember { mutableStateOf(false) }
    val hablante = rememberHablante()
    var oido by remember { mutableStateOf("") }
    // Requisito 1: la voz entra por el mismo sitio que el resto de órdenes, con origen VOZ.
    val reconocedor = rememberEscuchaContinua { frase ->
        oido = frase
        val accion = interpretar(frase)
        if (accion == null) noEntendido = true
        else {
            noEntendido = false; control.recibir(accion, Origen.VOZ)
        }
    }

    // Al terminar, a Resumen.
    LaunchedEffect(control.fase) { if (control.fase == Fase.TERMINADO) alTerminar() }
    // Cronómetro: solo corre en marcha.
    LaunchedEffect(control.fase) {
        while (control.fase == Fase.EN_MARCHA) {
            delay(1000); control.segundos++
        }
    }
    // Requisito 3: objetivo cumplido -> 3 s -> siguiente. Si se pide pausa, cambia la fase y se cancela.
    LaunchedEffect(control.indice, control.objetivoCumplido, control.fase) {
        if (control.objetivoCumplido && control.fase == Fase.EN_MARCHA) {
            hablante.decir("¡Objetivo conseguido! En tres segundos cambiamos de ejercicio")
            delay(3000)
            control.siguiente()
        }
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IndicadorVoz(reconocedor.estado)
        reconocedor.error?.let { Text(it, color = NaranjaOscuro) }
        if (oido.isNotEmpty()) Text("He oído: «$oido»", fontSize = 16.sp)

        if (camara.estado == EstadoPermiso.CONCEDIDO) {
            // Cámara con esqueleto y Marcador de encuadre (del Tema 6).
            Column(Modifier.width(260.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                CamaraConEsqueleto(postura, alGesto = { g ->
                    val nombre = if (g.confianza > 0.6f) g.nombre else "None"   // paso 1: solo gestos claros
                    viendo = nombre
                    if (estabilizador.confirmar(nombre)) {
                        accionDeGesto(nombre)?.let { accion ->
                            control.recibir(accion, Origen.GESTO)
                            hechas++
                        }
                    }
                    progreso = estabilizador.progreso
                }) { nueva ->
                    postura = nueva
                    // Postura de control: brazos en cruz 2 s.
                    if (cruz.actualizar(brazosEnCruz(nueva), control.ahora())) {
                        control.accionBrazosEnCruz()?.let { control.recibir(it, Origen.POSTURA) }
                    }
                    progresoCruz = cruz.progreso
                    // Requisito 4: solo cuenta si te ve entero.
                    if (encuadre(nueva) == Encuadre.CORRECTO) {
                        anguloRodilla(nueva)?.let { control.nuevoAngulo(it) }
                    }
                }

            }

        } else {
            Text("Sin cámara: usa los botones", fontSize = 18.sp)
        }

        Text("${control.ejercicio.nombre} · objetivo ${control.ejercicio.objetivo}", fontSize = 22.sp)
        Text(
            "${control.repeticiones}", fontSize = 96.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "${control.repeticiones} de ${control.ejercicio.objetivo} ${control.ejercicio.nombre}"
            },
        )
        Text("Tiempo ${formatearTiempo(control.segundos)}", fontSize = 20.sp)

        // Una sola instrucción, la más importante en cada momento.
        Text(
            when {
                control.fase == Fase.PREPARADO -> "Brazos en cruz 2 s o pulsa Empezar"
                control.fase == Fase.EN_PAUSA -> "En pausa. Brazos en cruz 2 s para seguir"
                control.objetivoCumplido -> "¡Objetivo conseguido! En 3 s cambiamos de ejercicio"
                encuadre(postura) != Encuadre.CORRECTO -> "No cuento: colócate para que te vea entero"
                control.abajo -> "Bien, ahora sube"
                else -> "Baja"
            },
            fontSize = 20.sp, fontWeight = FontWeight.Bold,
        )
        Text("Brazos en cruz 2 s", fontSize = 16.sp)
        LinearProgressIndicator(progress = { progresoCruz }, modifier = Modifier.fillMaxWidth())

        val estado = when {
            mostrarHecha -> EstadoAccion.HECHA
            viendo == "None" -> EstadoAccion.INACTIVA
            else -> EstadoAccion.MANTENIENDO
        }

        AccionMantenida(
            estado,
            when (estado) {
                EstadoAccion.HECHA -> "¡Hecho!"
                EstadoAccion.INACTIVA -> "Sin gesto"
                EstadoAccion.MANTENIENDO -> enCastellano(viendo)
            },
            progreso,
        )


        // Alternativa táctil de todas las órdenes.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (control.fase == Fase.EN_MARCHA)
                Boton("Pausa", Modifier.weight(1f)) { control.recibir(Accion.PAUSA, Origen.TOQUE) }
            else
                Boton("Empezar", Modifier.weight(1f)) { control.recibir(Accion.EMPEZAR, Origen.TOQUE) }
            Boton("Siguiente", Modifier.weight(1f)) { control.recibir(Accion.SIGUIENTE, Origen.TOQUE) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Boton("Terminar", Modifier.weight(1f), principal = false) { confirmarFin = true }
            Boton("Ayuda", Modifier.weight(1f), principal = false) { control.recibir(Accion.AYUDA, Origen.TOQUE) }
        }
        if (control.mostrarAyuda) Text(
            "Órdenes de voz: «empezar» o «sigue», «pausa» o «para», «siguiente», «terminar», «ayuda». " +
                    "Postura: brazos en cruz 2 s para empezar o pausar.",
            fontSize = 16.sp,
        )

        // Orden escrita: sustituye a la voz mientras no esté conectada (lo permite el enunciado).
        OutlinedTextField(
            value = ordenEscrita,
            onValueChange = { ordenEscrita = it; noEntendido = false },
            label = { Text("Orden escrita") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Boton("Enviar orden", Modifier.fillMaxWidth(), principal = false) {
            val accion = interpretar(ordenEscrita)
            if (accion == null) noEntendido = true else control.recibir(accion, Origen.VOZ)
            ordenEscrita = ""
        }
        if (noEntendido) Text("No te he entendido. Prueba con «pausa».", color = NaranjaOscuro, fontSize = 18.sp)
    }

// Terminar con el botón pide confirmación.
    if (confirmarFin) AlertDialog(
        onDismissRequest = { confirmarFin = false },
        title = { Text("¿Terminar el entrenamiento?") },
        confirmButton = {
            TextButton(onClick = {
                confirmarFin = false; control.recibir(
                Accion.TERMINAR,
                Origen.TOQUE
            )
            }) { Text("Terminar") }
        },
        dismissButton = { TextButton(onClick = { confirmarFin = false }) { Text("Cancelar") } },
    )
}