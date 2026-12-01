import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.Rutina
import sun.jvm.hotspot.runtime.BasicObjectLock.size




@Composable
fun pantallaBienvenida(alElegir: (Rutina)-> Unit){
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp){

            Text(
                "Entrena Sin tocar",
                fontWeight = FontWeight.Bold, fontSize = 36.sp,)
            Text("Entrena en casa sin tocar la pantalla: con la voz y con el cuerpo",
                fontSize = 24.sp,

                ,


            )
        }

    )
}