# Mapa del proyecto

## Figma (1.1–1.3)
### Variables de color
- ¿Cómo sé si un color está enlazado? ¿Cómo sale en Dev Mode?
- En el panel Colores sale el nombre. Si sale un hex (C8E6C9), está puesto a mano. Si sale el nombre (por ejemplo Verde Oscuro) está enlazado. En Dev Mode, los enlazados salen como var(--nombre, #hex).

### Componente con propiedad de texto (Consejo)
- ¿Dónde va el molde? ¿Qué selecciono para enlazar? ¿Dónde está el botón?
- El molde va fuera de la pantalla, y las instancias van dentro de la pantalla. 
- Para enlazarla selecciono la capa texto (en el molde) y en el panel derecho, selecciono el icono de propiedad (icono de rombo)y selecciono la propiedad o + si quiero crearla, luego crear propiedad. 

### Variante vs instancia
- ¿Qué cambia cada una? Ejemplo de cada una. Equivalente en Kotlin. ?
- Una variante es otra versión del mismo componente con distinto aspecto. Una variante se saca del componente principal creando variante. Una instancia es un uso del componente en la pantalla, enlazado al molde: si cambio el molde, cambian todas las instancias. En Kotlin, el componente es la función @Composable Boton(texto, tipo), cada instancia es una llamada a esa función, y la variante es el parámetro tipo.
- ¿Cómo renombro la propiedad? 
La propiedad se puede renombrar en el panel izquierdo. Renombro la capa de cada variante con el formato Tipo=Principal / Tipo=Secundario. O selecciono el conjunto → Propiedades → clic en la propiedad → cambio el nombre.
- Solo borde se refiere al trazo, que define el botón, sin relleno.
- ¿Por qué el texto no se cambia en la variante?
- Porque la propiedad Texto es común a todas las variantes: lo que escribo en el molde es el valor por defecto. El texto concreto se pone en cada instancia. Si intentamos cambiar el texto en la variante, se nos cambiarían en todas las instancias de ese componente. 
### Auto layout
- El fondo va en el marco, no como rectángulo hijo.

## Examen: leer, subrayar, tachar

## Código (lo rellenamos mañana)
### 1.5–1.7 Navegación y pantallas
### 2.1 Confianza (0.6f está en 5 sitios)
### 2.3 Voz: "sigue" → EMPEZAR, el historial enseña accion.palabra
### 2.4 Ejercicios
### 2.5 Pruebas: .\gradlew.bat :shared:jvmTest