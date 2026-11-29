package org.example.project

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun Paso1() = ConCamara {
    var postura by remember { mutableStateOf<Postura?>(null) }
    val vistos = postura?.puntos?.values?.count { it.confianza > 0.6f } ?: 0

    Text("Puntos que se ven bien: $vistos de 12")
    CamaraConEsqueleto(postura) { postura = it }
}
