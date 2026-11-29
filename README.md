# Entrena sin tocar

App de entrenamiento en casa que se usa **sin tocar el dispositivo**: cuenta sentadillas y zancadas con la cámara y obedece a la **voz** y a la **postura**, en **Android** y en el **ordenador** (Kotlin Multiplatform + Compose Multiplatform). Todo se puede hacer también **tocando la pantalla**.

Práctica de Diseño de Interfaces · RA2 (CE a, b, c, d) · 2º DAM

- **Autora:** Ana Alegría Riera Trillo (trabajo individual, acordado con el profesor)
- **Diseño en Figma:** # Entrena sin tocar

App de entrenamiento en casa que se usa **sin tocar el dispositivo**: cuenta sentadillas y zancadas con la cámara y obedece a la **voz** y a la **postura**, en **Android** y en el **ordenador** (Kotlin Multiplatform + Compose Multiplatform). Todo se puede hacer también **tocando la pantalla**.

Práctica de Diseño de Interfaces · RA2 (CE a, b, c, d) · 2º DAM

- **Autora:** Ana Alegría Riera Trillo (trabajo individual, acordado con el profesor)
- **Diseño en Figma:** https://www.figma.com/design/eNuAEfuDKtygyrZkbyCOxa/Entrena-sin-tocar?node-id=0-1&t=5qEM0jOGpBbifqmC-1
- **Vídeo de demostración:** incluido en el ZIP de la entrega

---

## Cómo ejecutarla

### Requisitos
- IntelliJ IDEA (o Android Studio) con el plugin de Kotlin Multiplatform.
- JDK 21.
- Android SDK 36.
- Un móvil Android con **depuración USB** activada (para la versión Android).
- Para la voz en el ordenador: el modelo de español de **Vosk** (ver abajo).

### Modelo de voz para el ordenador (Vosk)
El reconocedor de escritorio funciona sin Internet con Vosk. Hay que descargar el modelo pequeño de español y dejarlo en esta ruta exacta:

<carpeta de usuario>/.vosk/vosk-model-small-es-0.42/


Descarga: https://alphacephei.com/vosk/models/vosk-model-small-es-0.42.zip
(dentro de esa carpeta tienen que verse directamente `am`, `conf`, `graph`…).

### Ordenador
Ejecutar la configuración **desktopApp** (o `./gradlew :desktopApp:run`).

### Android
Conectar el móvil por USB y ejecutar la configuración **androidApp**. La primera vez la app pide permiso de **cámara** y **micrófono** desde la pantalla de Inicio.

### Sin cámara o sin micrófono
- En la pantalla de entrenamiento, el interruptor **«Sin cámara: usar el maniquí»** muestra dos deslizadores (rodilla y brazos) que envían posturas igual que la cámara.
- El campo **«Orden escrita»** permite escribir una orden y se trata igual que si se hubiera dicho en voz alta.

---

## Pantallas

| Pantalla | Qué hace |
|---|---|
| **Inicio** | Tarjetas de permiso de cámara y micrófono, y elección de rutina (Suave / Intensa). |
| **Entrenamiento** | Cámara con esqueleto y Marcador de encuadre, contador grande, ejercicio y objetivo, tiempo, Indicador de voz, barra de la postura de pausa, botones y ayuda. |
| **Resumen** | Repeticiones por ejercicio, tiempo total, últimas órdenes con su origen y guardar como favorito (por voz o con botón). |

### Rutinas

| Rutina | Ejercicios (repeticiones) |
|---|---|
| Suave | Sentadillas 8 · Zancadas 8 · Sentadillas 8 |
| Intensa | Sentadillas 15 · Zancadas 16 · Sentadillas 20 |

---

## Órdenes admitidas

| Acción | Voz | Postura | Toque |
|---|---|---|---|
| Empezar / seguir | «empezar», «sigue» | Brazos en cruz 2 s (al principio o en pausa) | Botón **Empezar** |
| Pausa | «pausa», «para» | Brazos en cruz 2 s (en marcha) | Botón **Pausa** |
| Siguiente ejercicio | «siguiente» | — | Botón **Siguiente** |
| Terminar | «terminar» | — | Botón **Terminar** (pide confirmación) |
| Ayuda | «ayuda» | — | Botón **Ayuda** |
| Favorito (Resumen) | «favorito» | — | Botón **Guardar como favorito** |

La app escucha **sin parar**: no hace falta pulsar nada para dar una orden. Si oye algo que no es una orden, muestra **«No te he entendido»**.

---

## Cómo cumple los requisitos de integración

1. **Una sola puerta de entrada.** Todas las órdenes (voz, postura y toque) llegan a `ControlEntrenamiento.recibir(accion, origen)` en `commonMain`. La misma acción repetida en menos de 1 s, venga de donde venga, se ignora (se guarda la hora de la última vez de cada acción). Cada orden aceptada se apunta en el historial con su origen, que se ve en el Resumen.
2. **Mapa de órdenes completo**, según la tabla anterior.
3. **Avance automático.** Al llegar al objetivo, la pantalla dice «¡Objetivo conseguido! En 3 s cambiamos de ejercicio», la app lo dice en voz alta y a los 3 s pasa al siguiente ejercicio. Está hecho con un `LaunchedEffect` que depende de la fase: si el usuario pide pausa durante esos 3 s, el efecto se cancela y no avanza.
4. **Solo cuenta con datos fiables.** Solo se cuenta si el encuadre es correcto (`Encuadre.CORRECTO`) y la fase es «en marcha». Si no, la pantalla lo dice («No cuento: colócate para que te vea entero», «En pausa…»), y el Marcador de encuadre avisa encima de la cámara.
5. **La app no se obedece a sí misma.** La única frase que dice en voz alta es «¡Objetivo conseguido! En tres segundos cambiamos de ejercicio», que no contiene ninguna orden de voz (ni «siguiente», ni «para», ni «sigue»…).
6. **Mismo `commonMain` para Android y ordenador.** Solo cambian los `actual` de cámara, permisos y voz (`androidMain` / `jvmMain`).

### Decisiones de diseño
- **Zancadas:** se cuentan con el mismo detector de ángulo de rodilla que las sentadillas (bajar de 100° y volver a subir de 160°), porque en ambos ejercicios la rodilla hace el mismo recorrido. Al cambiar de ejercicio el contador se reinicia.
- **Voz en el ordenador:** se limita el vocabulario de Vosk a las palabras de las órdenes. Así no confunde, por ejemplo, «ayuda» con «ay». Lo demás llega como «desconocido» y la app responde «No te he entendido».
- **Terminar** pide confirmación solo con el botón (como indica el mapa de órdenes); por voz termina directamente.
-** Limitación detectada en las pruebas: de frente a la cámara, la zancada se dobla "hacia la cámara" y en la imagen 2D la rodilla parece recta, así que cuenta mal. De perfil funciona mejor. Queda como mejora: usar la rodilla que más se doble.
---

## Estructura del código (commonMain)

| Archivo | Qué contiene |
|---|---|
| `App.kt` | Navegación entre Inicio, Entrenamiento y Resumen. |
| `ControlEntrenamiento.kt` | Rutinas, acciones, orígenes, `interpretar()` de frases y la clase `ControlEntrenamiento`. |
| `PantallaInicio.kt` | Permisos y elección de rutina. |
| `PantallaEntrenamiento.kt` | Cámara, contador, órdenes, avance automático y voz. |
| `PantallaResumen.kt` | Resultados, historial de órdenes y favorito. |
| `Estilo.kt` | Colores, botón e Indicador de voz con los estilos de Figma. |
| `Escucha.kt` | Escucha continua: pide frases al reconocedor una tras otra. |
| `Voz.kt` | `expect` del reconocedor y de la voz (Tema 5). |
| `Cuerpo.kt`, `Esqueleto.kt`, `Angulo.kt`, `BrazosEnCruz.kt`, `ContadorSentadillas.kt`, `MarcadorEncuadre.kt`, `Maniqui.kt`, `Permisos.kt`, `TarjetaPermiso.kt` | Piezas reutilizadas del Tema 6. |

---

## Qué ha hecho cada miembro

Trabajo **individual** (modalidad semipresencial, acordado con el profesor): Ana Alegría Riera Trillo ha hecho el diseño en Figma, la integración en KMP, las pruebas en móvil y ordenador, el informe y el vídeo.

## Uso de IA

He usado un asistente de IA (Claude) como apoyo durante la integración: para resolver errores de configuración de Gradle, y para que me explicara y me ayudara a escribir las partes nuevas (ControlEntrenamiento y la escucha continua). He revisado, probado y entendido todo el código que se entrega.
- **Vídeo de demostración:** incluido en el ZIP de la entrega
---