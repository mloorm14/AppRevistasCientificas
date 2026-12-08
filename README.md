# Revistas Científicas UTEQ

Aplicación Android en Kotlin para consultar las revistas científicas publicadas por la Universidad Técnica Estatal de Quevedo (UTEQ), navegar por sus ediciones y artículos, leer versiones HTML dentro de la app, abrir archivos PDF y generar resúmenes en español con Gemini y lectura en voz alta.

## Funcionalidades

- **Catálogo de revistas**: consulta el servicio web oficial de la UTEQ (`journals.php`) y muestra portada, sigla, nombre y descripción de cada revista.
- **Ediciones por revista**: lista los volúmenes y números publicados (`issues.php?j_id=...`) con portada, volumen/número, año, fecha de publicación y DOI (con título alternativo automático cuando una edición no incluye título).
- **Artículos por edición**: muestra sección, título, autores, fecha de publicación y DOI (`pubs.php?i_id=...`).
- **Lectura PDF y HTML**:
  - **PDF**: abre el enlace seguro (`https://revistas.uteq.edu.ec`) en el navegador o visor externo del dispositivo.
  - **HTML**: abre el artículo dentro de la aplicación mediante `HtmlActivity` (`WebView` con JavaScript deshabilitado, zoom táctil e indicador de carga).
- **Resumen con IA y lectura en voz alta**:
  - Genera resúmenes en español en cuatro puntos usando Gemini (`gemini-3.8-flash`) a partir del título y resumen oficial del artículo.
  - Permite reproducir y detener la lectura en voz alta con `TextToSpeech` en español.
  - Permite configurar, actualizar o eliminar una API key propia de Google AI Studio (manteniendo una pulsación larga sobre **Resumen IA** o al iniciar el resumen); si se elige guardarla, se cifra localmente con AES-GCM usando una clave del Android Keystore.

## Capturas de pantalla

| Revistas científicas | Ediciones de la revista | Artículos de la edición |
| :---: | :---: | :---: |
| ![Lista de revistas](img/revistas.png) | ![Lista de ediciones](img/ediciones.png) | ![Lista de artículos](img/articulos.png) |

| Lectura HTML integrada | Configuración de Resumen IA |
| :---: | :---: |
| ![Lectura HTML](img/articulo_html.png) | ![Configuración de Resumen IA](img/resumen_ia.png) |

## Pruebas y verificación

- Compilación `debug` y `release` con R8 (`./gradlew app:assembleRelease`).
- Pruebas unitarias (`./gradlew app:testDebugUnitTest`): construcción de prompts y mapeo de errores HTTP de Gemini.
- Pruebas instrumentadas en emulador (`./gradlew app:connectedDebugAndroidTest`): validación de enlaces HTTPS de UTEQ, normalización de modelos JSON, cifrado/descifrado con `ApiKeyStore` en Android Keystore y lanzamiento de pantallas (`MainActivity`, `HtmlActivity`).
