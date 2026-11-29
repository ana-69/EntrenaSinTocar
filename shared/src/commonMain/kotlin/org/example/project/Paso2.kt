package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun Paso2() = ConCamara {
    var postura by remember { mutableStateOf<Postura?>(null) }
    val grados = postura?.let { anguloRodilla(it) }

    Text(
        if (grados == null) "Aléjate: necesito verte la pierna izquierda entera" else "Rodilla: ${grados.toInt()}°",
        style = MaterialTheme.typography.headlineMedium,
    )
    CamaraConEsqueleto(postura) { postura = it }
}
