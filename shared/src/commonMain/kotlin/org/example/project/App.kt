package org.example.project

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

enum class Pantalla { BIENVENIDA ,INICIO, ENTRENAMIENTO, RESUMEN, ZONA_RA }

@Composable
fun App() {
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            var pantalla by remember { mutableStateOf(Pantalla.BIENVENIDA) }
            var rutina by remember { mutableStateOf(SUAVE) }
            var control by remember { mutableStateOf(ControlEntrenamiento(SUAVE)) }

            when (pantalla) {
                Pantalla.BIENVENIDA -> PantallaBienvenida(
                    alElegir = { rutina = it ; pantalla = Pantalla.INICIO },
                )

                Pantalla.INICIO -> PantallaInicio(
                    rutina,
                    alElegir = { rutina = it },
                    alEmpezar = { control = ControlEntrenamiento(rutina); pantalla = Pantalla.ENTRENAMIENTO },
                    alZonaRA = { pantalla = Pantalla.ZONA_RA },
                )
                Pantalla.ENTRENAMIENTO -> PantallaEntrenamiento(control, alTerminar = { pantalla = Pantalla.RESUMEN })
                Pantalla.RESUMEN -> PantallaResumen(control, alVolver = { pantalla = Pantalla.INICIO })
                Pantalla.ZONA_RA -> PantallaZonaRA(control, alVolver = { pantalla = Pantalla.INICIO })
            }
        }
    }
}

@Composable
fun ConCamara(contenido: @Composable () -> Unit) =
    ConPermiso(Recurso.CAMARA, "La cámara se usa para verte. Las imágenes se analizan en el propio dispositivo y no se guardan.", contenido)
