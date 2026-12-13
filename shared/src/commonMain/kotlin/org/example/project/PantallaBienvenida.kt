package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import entrenasintocar.shared.generated.resources.Res
import entrenasintocar.shared.generated.resources.at_icons_person_body
import entrenasintocar.shared.generated.resources.carbon_voice_activate
import entrenasintocar.shared.generated.resources.game_icons_smartphone
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource


@Composable
fun PantallaBienvenida(alElegir: (Rutina) -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Entrena sin tocar", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Text("Entrena en casa sin tocar la pantalla: con la voz y con el cuerpo",fontSize = 24.sp)

        Consejo(Res.drawable.game_icons_smartphone, "Apoya el móvil o el portátil a 2–3 metros")
        Consejo(Res.drawable.carbon_voice_activate, "Di «ayuda» para ver todas las órdenes")
        Consejo(Res.drawable.at_icons_person_body, "Cruza los brazos para empezar o descansar")

        Spacer(Modifier.weight(1f))
        Boton("Rutina Suave", Modifier.fillMaxWidth()) { alElegir(SUAVE) }
        Boton("Rutina Intensa", Modifier.fillMaxWidth(), principal = false) { alElegir(INTENSA) }

    }
}

@Composable
fun Consejo(icono: DrawableResource, frase: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(VerdeClaro, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 10.dp))  {

        Icon(painterResource(icono), contentDescription = null,
            tint = VerdeOscuro, modifier = Modifier.size(30.dp))
        Text(frase, color = VerdeOscuro, fontSize = 20.sp)
    }
}



