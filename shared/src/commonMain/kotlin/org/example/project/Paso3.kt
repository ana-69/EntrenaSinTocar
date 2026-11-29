package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun Paso3() = ConCamara {
    val contador = remember { ContadorSentadillas() }
    var postura by remember { mutableStateOf<Postura?>(null) }
    var repeticiones by remember { mutableIntStateOf(0) }

    Text("Sentadillas: $repeticiones", style = MaterialTheme.typography.displaySmall)
    Text(if (contador.abajo) "⬇ Abajo: ahora sube" else "⬆ Arriba: baja")
    CamaraConEsqueleto(postura) { nueva ->
        postura = nueva
        anguloRodilla(nueva)?.let { contador.nuevoAngulo(it) }
        repeticiones = contador.repeticiones
    }
}
