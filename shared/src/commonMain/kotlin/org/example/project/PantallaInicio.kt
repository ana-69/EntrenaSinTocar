package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PantallaInicio(rutina: Rutina, alElegir: (Rutina) -> Unit, alEmpezar: () -> Unit, alZonaRA: () -> Unit) {
    val camara = rememberPermiso(Recurso.CAMARA)
    val micro = rememberPermiso(Recurso.MICROFONO)

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Entrena sin tocar", fontSize = 32.sp, fontWeight = FontWeight.Bold)

        // Tarjetas de permiso: la app funciona igual sin permisos (con los botones).
        if (camara.estado != EstadoPermiso.CONCEDIDO) TarjetaPermiso(
            camara.estado, Recurso.CAMARA.nombre,
            "Para contar tus repeticiones y ver tus posturas. Las imágenes no se guardan.",
            alPedir = camara.pedir, alAbrirAjustes = camara.abrirAjustes,
        )
        if (micro.estado != EstadoPermiso.CONCEDIDO) TarjetaPermiso(
            micro.estado, Recurso.MICROFONO.nombre,
            "Para obedecer tus órdenes de voz. No se graba nada.",
            alPedir = micro.pedir, alAbrirAjustes = micro.abrirAjustes,
        )

        Text("Elige tu rutina", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in listOf(SUAVE, INTENSA)) {
                Boton(r.nombre, Modifier.weight(1f), principal = r == rutina) { alElegir(r) }
            }
        }
        Text(rutina.ejercicios.joinToString(" · ") { "${it.nombre} ${it.objetivo}" }, fontSize = 16.sp)

        Boton("Zona RA: colocar la esterilla", Modifier.fillMaxWidth(), principal = false) { alZonaRA() }

        Boton("Empezar", Modifier.fillMaxWidth()) { alEmpezar() }
    }
}