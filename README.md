# Revistas Científicas UTEQ

Aplicación Android en Kotlin para consultar revistas científicas publicadas por la UTEQ.

## Avance actual

- Lista revistas desde el servicio web de revistas UTEQ.
- Navega de una revista a sus ediciones y de una edición a sus artículos.
- Muestra portadas, metadatos, autores y DOI cuando están disponibles.
- Ofrece accesos etiquetados a PDF y HTML.
- Incluye resumen en español con Gemini y lectura en voz alta.
- Permite ingresar una API key propia de Google AI Studio. Si se elige guardarla, queda cifrada localmente con una clave del Android Keystore.

## Pendiente para terminar

- Ejecutar y revisar las pantallas en un emulador que funcione correctamente. La compilación de `app:assembleDebug` terminó correctamente, pero la inspección de la interfaz del emulador se atascó.
- Probar la navegación revista → edición → artículo y los enlaces PDF/HTML.
- Probar el resumen con una API key válida y la lectura en voz alta.
- Tomar capturas reales de la app en ejecución y guardarlas en `img/`.
- Añadir esas capturas aquí, por ejemplo: `![Lista de revistas](img/revistas.png)`.
- Revisar el resultado final de acuerdo con la diapositiva de la actividad.

## Capturas

Pendientes: añadir capturas reales después de validar la aplicación en un emulador funcional.
