package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta de Figma
val VerdeClaro = Color(0xFFC8E6C9)
val VerdeOscuro = Color(0xFF1B5E20)
val AmbarClaro = Color(0xFFFFE0B2)
val NaranjaOscuro = Color(0xFFE65100)
val GrisClaro = Color(0xFFE0E0E0)
val GrisOscuro = Color(0xFF424242)

/** Componente «Botón» de Figma: variante Principal (verde) o Secundario (gris). */
@Composable
fun Boton(texto: String, modifier: Modifier = Modifier, principal: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (principal) VerdeClaro else GrisClaro,
            contentColor = if (principal) VerdeOscuro else GrisOscuro,
        ),
    ) { Text(texto, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
}

/** Componente «Indicador de voz» de Figma: tres variantes con color y texto. */
enum class EstadoVoz(val texto: String, val fondo: Color, val tinta: Color) {
    ESCUCHANDO("Escuchando", VerdeClaro, VerdeOscuro),
    PROCESANDO("Procesando", AmbarClaro, NaranjaOscuro),
    PARADO("Micro parado", GrisClaro, GrisOscuro),
}

@Composable
fun IndicadorVoz(estado: EstadoVoz, modifier: Modifier = Modifier) {
    Text(
        "● ${estado.texto}",
        modifier = modifier
            .background(estado.fondo, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = estado.tinta, fontSize = 18.sp, fontWeight = FontWeight.Bold,
    )
}

/** 84 -> "01:24" */
fun formatearTiempo(segundos: Int): String =
    "${(segundos / 60).toString().padStart(2, '0')}:${(segundos % 60).toString().padStart(2, '0')}"