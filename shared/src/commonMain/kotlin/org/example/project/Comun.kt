package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Un ejemplo del tema: título, una frase de qué hace y la pantalla que lo muestra. */
class Ejemplo(val titulo: String, val explicacion: String, val pantalla: @Composable () -> Unit)

/** Menú con un botón por ejemplo. Al pulsarlo se abre el ejemplo con un botón «Volver». */
@Composable
fun MenuEjemplos(tema: String, ejemplos: List<Ejemplo>) {
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            var abierto by remember { mutableStateOf<Ejemplo?>(null) }
            val actual = abierto
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (actual == null) {
                    Text(tema, style = MaterialTheme.typography.headlineMedium)
                    ejemplos.forEach { e ->
                        Button(onClick = { abierto = e }, modifier = Modifier.fillMaxWidth()) { Text(e.titulo) }
                    }
                } else {
                    OutlinedButton(onClick = { abierto = null }) { Text("← Volver") }
                    Text(actual.titulo, style = MaterialTheme.typography.titleLarge)
                    Text(actual.explicacion, style = MaterialTheme.typography.bodyMedium)
                    actual.pantalla()
                }
            }
        }
    }
}
