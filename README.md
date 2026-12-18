# Entrena sin tocar

App de entrenamiento en casa que se usa **sin tocar el dispositivo**: cuenta sentadillas y zancadas con la cámara y obedece a la **voz**, a los **gestos de la mano**, a la **postura** y a la **sonrisa**, y coloca una **esterilla virtual en el suelo con realidad aumentada**. Funciona en **Android** y en el **ordenador** (Kotlin Multiplatform + Compose Multiplatform). Todo se puede hacer también **tocando la pantalla**.

Práctica de Diseño de Interfaces · RA2 (CE a, b, c, d, e, f) · 2º DAM

- **Autora:** Ana Alegría Riera Trillo (trabajo individual, acordado con el profesor)
- **Diseño en Figma:** https://www.figma.com/design/eNuAEfuDKtygyrZkbyCOxa/Entrena-sin-tocar?node-id=0-1&m=dev&t=BQscbyEDWHk2UcAQ-1
- **Vídeo de demostración:** [incluido en el ZIP de la entrega](https://drive.google.com/file/d/1559qg0_IkalN_ryGtzJnuhUSAChDS25l/view?usp=sharing)
- **Enlace de Git Hub:** https://github.com/ana-69/EntrenaSinTocar
- **Informe de herramientas:** incluido en el ZIP de la entrega (PDF)

---

## Cómo ejecutarla

### Requisitos
- IntelliJ IDEA (o Android Studio) con el plugin de Kotlin Multiplatform.
- JDK 21.
- Android SDK 36.
- Un móvil Android con **depuración USB** activada (para la versión Android).
- Para la voz en el ordenador: el modelo de español de **Vosk** (ver abajo).
- Para la RA en el móvil: un móvil **compatible con ARCore** con **«Servicios de Google Play para RA»** instalados. La app se instala igualmente en móviles sin RA (la RA está declarada como opcional en el manifiesto).
- Para la RA en el ordenador: imprimir **`marcador_7.png`** (en la raíz del proyecto) de forma que el cuadrado negro mida **15 cm**.

Los modelos de manos y cara se descargan solos la primera vez que se compila (hace falta Internet): en el móvil, `gesture_recognizer.task` en `androidApp/src/main/assets`; en el ordenador, en la carpeta `.di-modelos` del usuario.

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
- En la pantalla de entrenamiento, el interruptor **«Sin cámara: usar el maniquí»** muestra dos deslizadores (rodilla y brazos) que envían posturas igual que la cámara, y botones para simular cada **gesto** de la mano.
- En Resumen, **«Sin cámara: simular»** muestra un deslizador de **sonrisa**.
- En la Zona RA del ordenador, **«Sin cámara: imagen de prueba con el marcador»** genera una imagen con el marcador a la distancia que marca el deslizador (1 a 4 m).
- El campo **«Orden escrita»** permite escribir una orden y se trata igual que si se hubiera dicho en voz alta.

---

## Pantallas

| Pantalla | Qué hace |
|---|---|
| **Bienvenida** | Consejos de uso y elección de rutina. |
| **Inicio** | Tarjetas de permiso de cámara y micrófono, elección de rutina (Suave / Intensa) y acceso a la **Zona RA**. |
| **Zona RA** | Cámara **trasera**: buscar el suelo, colocar la esterilla (tocando, con el botón o diciendo «colocar») y ver a qué distancia está con un consejo («Distancia buena para entrenar», «Demasiado cerca», «Demasiado lejos»). Componente «Instrucción de RA» con una instrucción por fase. |
| **Entrenamiento** | Cámara **frontal** con esqueleto y Marcador de encuadre, contador grande, ejercicio y objetivo, tiempo, Indicador de voz, barra de la postura de pausa, barra de «Acción mantenida» de los gestos, botones y ayuda. |
| **Resumen** | Repeticiones por ejercicio, tiempo total, últimas órdenes con su origen y guardar como favorito con una **sonrisa de 0,8 s**, por voz o con el botón. |

### Rutinas

| Rutina | Ejercicios (repeticiones) |
|---|---|
| Suave | Sentadillas 8 · Zancadas 8 · Sentadillas 8 |
| Intensa | Sentadillas 15 · Zancadas 16 · Sentadillas 20 |

---

## Órdenes admitidas

| Acción | Voz | Gesto | Postura | Cara | Toque |
|---|---|---|---|---|---|
| Empezar / seguir | «empezar», «sigue» | — | Brazos en cruz 2 s (al principio o en pausa) | — | Botón **Empezar** |
| Pausa | «pausa», «para» | ✋ Palma abierta | Brazos en cruz 2 s (en marcha) | — | Botón **Pausa** |
| Siguiente ejercicio | «siguiente» | 👍 Pulgar arriba | — | — | Botón **Siguiente** |
| Terminar | «terminar» | — | — | — | Botón **Terminar** (pide confirmación) |
| Ayuda | «ayuda» | — | — | — | Botón **Ayuda** |
| Favorito (Resumen) | «favorito» | — | — | Sonrisa 0,8 s | Botón **Guardar como favorito** |
| Colocar / quitar (Zona RA) | «colocar», «quitar» | — | — | — | Tocar el suelo o botón **Colocar** / **Quitar esterilla** |

Un gesto solo cuenta si se mantiene unas imágenes seguidas (**Estabilizador**) y, para repetirlo, hay que bajar la mano. Mientras se mantiene, la barra de «Acción mantenida» enseña qué gesto se ve y cuánto falta.

La app escucha **sin parar**: no hace falta pulsar nada para dar una orden. Si oye algo que no es una orden, muestra **«No te he entendido»**.

---

## Cómo cumple los requisitos de integración

1. **Una sola puerta de entrada.** Todas las órdenes (voz, gesto, postura, cara y toque) llegan a `ControlEntrenamiento.recibir(accion, origen)` en `commonMain`. La misma acción repetida en menos de 1 s, venga de donde venga, se ignora (se guarda la hora de la última vez de cada acción). Cada orden aceptada se apunta en el historial con su origen, que se ve en el Resumen.
2. **Mapa de órdenes completo**, según la tabla anterior.
3. **Avance automático.** Al llegar al objetivo, la pantalla dice «¡Objetivo conseguido! En 3 s cambiamos de ejercicio», la app lo dice en voz alta y a los 3 s pasa al siguiente ejercicio. Está hecho con un `LaunchedEffect` que depende de la fase: si el usuario pide pausa durante esos 3 s, el efecto se cancela y no avanza.
4. **Solo cuenta con datos fiables.** Solo se cuenta si el encuadre es correcto (`Encuadre.CORRECTO`) y la fase es «en marcha». Si no, la pantalla lo dice («No cuento: colócate para que te vea entero», «En pausa…»), y el Marcador de encuadre avisa encima de la cámara.
5. **La app no se obedece a sí misma.** La única frase que dice en voz alta es «¡Objetivo conseguido! En tres segundos cambiamos de ejercicio», que no contiene ninguna orden de voz (ni «siguiente», ni «para», ni «sigue»…).
6. **Mismo `commonMain` para Android y ordenador.** Solo cambian los `actual` de cámara, permisos, voz, modelos de manos y cara, y RA (`androidMain` / `jvmMain`).
7. **Una sola cámara a la vez.** Android no deja abrir la cámara frontal dos veces, pero en Entrenamiento hacen falta el cuerpo (postura) y la mano (gestos). Por eso hay **una sola cámara** (`CamaraPosturaYGestos`) que pasa **cada imagen por los dos modelos** y devuelve una pareja (postura, gesto). La Zona RA usa la cámara **trasera** y Entrenamiento la **frontal**: la Zona RA explica el cambio antes de volver («Al volver se apaga la cámara trasera…»), y al salir de una pantalla su cámara se apaga sola.
8. **Conflictos entre modalidades resueltos:**
   - Un 👍 hecho sin querer antes de empezar no cambia de ejercicio: **«siguiente» solo cuenta en marcha o en pausa**.
   - Decir «pausa» y enseñar la palma a la vez cuenta **una sola vez** (filtro de 1 s por acción, venga de donde venga).
   - La sonrisa solo se mira en Resumen, y cuando ya está guardado el favorito **la cámara se cierra** (no hace falta seguir mirando la cara).
   - En la Zona RA, las órdenes «colocar» y «quitar» también pasan por `ControlEntrenamiento`, que solo las cuenta; la escena coloca o quita cuando cambia el número (el truco de `quitar++` del Tema 8). La orden de voz «colocar» coloca la esterilla en el **centro de la imagen**.

### Decisiones de diseño
- **Zancadas:** se cuentan con el mismo detector de ángulo de rodilla que las sentadillas (bajar de 100° y volver a subir de 160°), porque en ambos ejercicios la rodilla hace el mismo recorrido. Al cambiar de ejercicio el contador se reinicia.
- **Voz en el ordenador:** se limita el vocabulario de Vosk a las palabras de las órdenes. Así no confunde, por ejemplo, «ayuda» con «ay». Lo demás llega como «desconocido» y la app responde «No te he entendido».
- **Terminar** pide confirmación solo con el botón (como indica el mapa de órdenes); por voz termina directamente.
-** Limitación detectada en las pruebas: de frente a la cámara, la zancada se dobla "hacia la cámara" y en la imagen 2D la rodilla parece recta, así que cuenta mal. De perfil funciona mejor. Queda como mejora: usar la rodilla que más se doble.
- **Gestos y sonrisa:** filtro de confianza (0,6), Estabilizador de 5 imágenes y sonrisa por **tiempo** (más de 0,8 durante 0,8 s), como en el Tema 7.
- **Distancia en la RA:** se enseña con un decimal y un consejo, no una cifra exacta, porque la medida tiene un error de varios centímetros (± 20 % en el ordenador, con la cámara sin calibrar).

## Limitación detectada: la RA en mi móvil de pruebas

En el **ordenador**, la Zona RA funciona (con el marcador impreso y con la imagen de prueba): coloca la esterilla y mide la distancia. En mi **móvil (Samsung SM-S731B, Android 17)**, la app dice «Compatible y listo», pero ARCore casi nunca llega a encontrar el suelo, y por eso no se puede colocar la esterilla.

**Diagnóstico con el Logcat:** durante las pruebas, ARCore repite continuamente:
- `VisualInertialState is kNotTracking`: no consigue empezar el seguimiento del movimiento.
- `IMU and feature measurements are not synced and have different time`: los tiempos de los sensores de movimiento (IMU) y de la cámara no coinciden.

ARCore necesita combinar la cámara con los sensores de movimiento para saber dónde está el móvil (el «seguimiento» del Tema 8). Si los tiempos de los dos no están sincronizados, no hay seguimiento y, por tanto, tampoco planos donde colocar. No es un fallo del código de la app (no hay excepciones, y el mismo código común funciona en el ordenador), sino una incompatibilidad de ARCore con este modelo y versión de Android. También comprobé que no se debía a la distancia, a la luz o al tipo de suelo (probé dentro y fuera de casa).

Para comprobar qué pasa al tocar, `RA.android.kt` escribe en el Logcat (etiqueta `ZonaRA`) cuántos impactos encuentra cada toque.

**Alternativas:** probar en otro móvil de la lista de dispositivos compatibles con ARCore, o en el emulador de Android con la escena virtual (apartado 8.7 del tema).

## Accesibilidad
- Estados con **color y texto** a la vez: Indicador de voz, Marcador de encuadre, Acción mantenida e Instrucción de RA.
- **Regiones vivas** (`liveRegion = Polite`) en el Indicador de voz, en el contador y en la Instrucción de RA: el lector de pantalla las lee cuando cambian. El contador se lee como «3 de 8 Sentadillas».
- Todos los botones miden **56 dp** o más (componente `Boton`).

## Pruebas
`shared → Tasks → verification → jvmTest` → **39 pruebas, todas pasan**:
- `ControlEntrenamientoTest` (14): filtro de 1 s con un reloj falso, fases, «siguiente» antes de empezar, orígenes, favorito, colocar/quitar, `interpretar()` y `accionDeGesto()`.
- `Tema7Test` (11): Estabilizador.
- `Tema8Test` (12): fases de la RA, consejo de distancia y formato con coma.

---

## Estructura del código (commonMain)

| Archivo | Qué contiene |
|---|---|
| `App.kt` | Navegación entre Bienvenida, Inicio, Zona RA, Entrenamiento y Resumen. |
| `ControlEntrenamiento.kt` | Rutinas, acciones, orígenes, `interpretar()` de frases, `accionDeGesto()` y la clase `ControlEntrenamiento`. |
| `PantallaBienvenida.kt` | Consejos y elección de rutina. |
| `PantallaZonaRA.kt` | Zona RA: esterilla, distancia y órdenes colocar/quitar. |
| `PantallaInicio.kt` | Permisos y elección de rutina. |
| `PantallaEntrenamiento.kt` | Cámara, contador, órdenes, avance automático y voz. |
| `PantallaResumen.kt` | Resultados, historial de órdenes y favorito. |
| `Estilo.kt` | Colores, botón e Indicador de voz con los estilos de Figma. |
| `Escucha.kt` | Escucha continua: pide frases al reconocedor una tras otra. |
| `Voz.kt` | `expect` del reconocedor y de la voz (Tema 5). |
| `ManoYCara.kt`, `Estabilizador.kt`, `AccionMantenida.kt`, `Simulador.kt` | Piezas del Tema 7 (gestos y sonrisa). |
| `RA.kt`, `InstruccionRA.kt` | Piezas del Tema 8 (estado de la RA, componente de Figma, consejo de distancia). |
| `Cuerpo.kt`, `Esqueleto.kt`, `Angulo.kt`, `BrazosEnCruz.kt`, `ContadorSentadillas.kt`, `MarcadorEncuadre.kt`, `Maniqui.kt`, `Permisos.kt`, `TarjetaPermiso.kt` | Piezas reutilizadas del Tema 6. |

---

## Qué ha hecho cada miembro

Trabajo **individual** (modalidad semipresencial, acordado con el profesor): Ana Alegría Riera Trillo ha hecho el diseño en Figma, la integración en KMP, las pruebas en móvil y ordenador, el informe y el vídeo.

En el último momento, y como consecuencia de la convalecencia de Ana Alegría, su hijo, Tomeu Joan Jaume Riera, ha participado en el video de presentación.