# OverrideSqueeze

Aplicación Android para **comprimir archivos e imágenes sin perder calidad**, priorizando siempre la **velocidad** para que la optimización sea prácticamente imperceptible para el usuario.

El proyecto está construido con Kotlin, Jetpack Compose y una arquitectura limpia por features.

> **Estado del proyecto: finalizado (archivado).**
> OverrideSqueeze llegó al final de su desarrollo y **no seguirá recibiendo actualizaciones, correcciones ni soporte**. El código se conserva como referencia y la versión final está publicada en GitHub Releases.

## Descarga

El APK firmado de la versión final **v1.0.0** está disponible en [GitHub Releases](https://github.com/christopher-two/OverrideSqueeze/releases/tag/v1.0.0).

## Capturas

Capturas tomadas en Waydroid en tamaño móvil (450 × 1000):

| Home | Optimize | Resultado |
| --- | --- | --- |
| <img src="screenshots/home.png" width="220" alt="Home"> | <img src="screenshots/optimize.png" width="220" alt="Optimize"> | <img src="screenshots/result.png" width="220" alt="Resultado"> |
| **Resultado optimizado** | **Detalle de imagen** | **Ajustes** |
| <img src="screenshots/optimize-result.png" width="220" alt="Resultado optimizado"> | <img src="screenshots/result-detail.png" width="220" alt="Detalle de imagen"> | <img src="screenshots/settings.png" width="220" alt="Ajustes"> |

---

## Objetivo

- Reducir el peso de imágenes y archivos manteniendo la calidad visual y la integridad del contenido.
- Ejecutar todo el procesamiento de forma local, en segundo plano y aprovechando los recursos del dispositivo.
- Ofrecer al usuario una vista clara del antes y el después: espacio recuperado, dimensiones, metadatos eliminados y tiempo empleado.
- Mantener el código desacoplado y testeable para poder incorporar nuevos formatos y algoritmos de compresión sin reescribir la app.

---

## Funcionalidades actuales

### Optimización de imágenes
- Selección múltiple de imágenes mediante el selector del sistema (`PickMultipleVisualMedia`).
- Motor basado en `ImageDecoder`, que respeta la orientación EXIF y decodifica sin redimensionar.
- Conservación de la calidad:
  - PNG, WebP y BMP se reencodifican en **WebP sin pérdida** (API 30+) o PNG.
  - JPEG, HEIC y fotos se reencodifican en **WebP con calidad 92** (API 30+) o JPEG 92, sin pérdida perceptible.
  - Si el resultado no reduce el tamaño original, se conserva una copia de los bytes originales sin volver a comprimir.
- Eliminación de metadatos pesados detectados con ExifInterface: EXIF, GPS, detalles de cámara y fecha de captura.
- Procesamiento en paralelo con un número limitado de workers (máximo 4) para acelerar el lote sin agotar la memoria.
- Las copias optimizadas se publican en la galería mediante MediaStore, en `Pictures/OverrideSqueeze`, sin permisos adicionales.
- Los originales no se modifican.
- Persistencia del último lote procesado en JSON (`filesDir/latest_image_optimization.json`).
- Cada lote se registra también como ejecución en Room, por lo que actualiza Home y Result.
- Hoja de resultados con:
  - Carrusel de vistas previas optimizadas.
  - Comparativa de tamaño antes / después y ahorro por imagen.
  - Dimensiones originales y lista de metadatos eliminados.

### Limpieza de archivos
- Motor de limpieza (`FileOptimizationEngine`) que elimina únicamente archivos temporales, de caché y logs antiguos (más de 24 horas), propiedad de la aplicación o de su carpeta de descargas.
- Extensions consideradas: `.tmp`, `.temp`, `.cache`, `.log`.
- Escaneo cancelable y ejecutado en el dispatcher de E/S.
- Registro de cada ejecución en Room (SQLite embebido con `BundledSQLiteDriver`): archivos optimizados, MB recuperados y duración.

### Resumen y resultados
- **Home**: panel con el estado del espacio recuperado, número de ejecuciones, archivos optimizados y accesos rápidos a las acciones principales.
- **Result**: última ejecución registrada (archivos, espacio recuperado, duración, total de ejecuciones) y resumen del último lote de imágenes.
- **Estado vacío** con acceso directo a la pantalla de optimización.

### Ajustes
- **Optimización automática**: preferencia persistida en DataStore que programa o cancela la limpieza periódica con WorkManager.
- **Incluir descargas**: controla si la limpieza de archivos escanea también la carpeta de descargas de la app.
- Manejo de errores de guardado con anuncio accesible (`liveRegion`).

### Integraciones con el sistema
- **Compartir imágenes (una o varias):** `ACTION_SEND` y `ACTION_SEND_MULTIPLE` con `image/*` abren la app en Optimize y procesan automáticamente las imágenes recibidas, mostrando la hoja de resultados.
- **Abrir con:** `ACTION_VIEW` para imágenes permite usar OverrideSqueeze como destino al abrir una imagen desde otra app.
- **Accesos directos del launcher:** mantener pulsado el icono muestra “Optimize images” y “View latest result” mediante `shortcuts.xml`.
- **Compartir resultado:** desde el detalle de Result se puede compartir la copia optimizada con el selector del sistema, concediendo permiso temporal de lectura al URI de MediaStore.
- **Quick Settings Tile:** `OptimizeTileService` ejecuta la limpieza de archivos sin abrir la app y muestra el resultado en el propio tile y en un toast.
- **Optimización automática con WorkManager:** la preferencia `autoOptimize` programa o cancela un `PeriodicWorkRequest` (cada 12 h, con batería no baja) que ejecuta `AutoOptimizeWorker`.
- **Arrastrar y soltar imágenes:** el contenedor raíz de Compose acepta drops de `image/*` y los canaliza por el mismo flujo que las imágenes compartidas.
- **Widget con Glance:** `OverrideSqueezeWidget` muestra el espacio recuperado y abre la app desde el launcher.
- `MainActivity` usa `singleTop` y `onNewIntent` para recibir nuevos compartidos sin recrear la actividad.

### Navegación e interfaz
- **Navigation 3** con pantallas de nivel superior y estado de navegación serializable.
- Navegación adaptativa basada en `WindowSizeClass` y postura del dispositivo (`currentWindowAdaptiveInfoV2()`):
  - **Móvil (compacto, < 600 dp):** `ShortNavigationBar` inferior con destinos e iconos seleccionados.
  - **Tablet (medio, 600–840 dp):** `WideNavigationRail` expansible y colapsable mediante su cabecera.
  - **Plegable o pantalla expandida (≥ 840 dp o con bisagra vertical):** `PermanentNavigationDrawer` con `PermanentDrawerSheet`.
- **Result** usa el layout canónico **list-detail** de Material 3 Adaptive (`NavigableListDetailPaneScaffold`): una sola pane con lista y detalle con botón atrás en compacto, y panes lado a lado en tablet/expandido con selección automática de la primera imagen.
- **Material 3 Expressive** en toda la app: `LargeFlexibleTopAppBar`, `LoadingIndicator`/`ContainedLoadingIndicator`, `ToggleButton`, tarjetas expresivas, `ModalBottomSheet`, chips, tipografía *emphasized*, esquemas de forma ampliados y la librería de formas `MaterialShapes` para badges, decoración y recortes de imagen.
- Jerarquía visual con bloques de color primary/secondary/tertiary, tarjetas de gran radio (`extraLargeIncreased`) y acciones destacadas.
- Tema dinámico generado por MaterialKolor a partir de un color semilla (`#B5ECC5`) con `PaletteStyle.Expressive`, `ColorSpec.SpecVersion.SPEC_2025` y `MotionScheme.expressive()`.
- UI declarativa con patrón **MVI** (Intent / Effect / UiState / ViewModel) en cada feature.
- Soporte de edge-to-edge y contenido accesible con descripciones semánticas.

---

## Arquitectura

El proyecto usa una única app Android organizada por **features** y por capas (presentación, dominio y datos), siguiendo Clean Architecture:

```
app/src/main/java/org/override/squeeze/
├── MainActivity.kt
├── OverrideSqueezeApplication.kt
├── core/
│   ├── navigation/          # Contrato AppNavigator
│   └── ui/                  # Componentes y tema compartido
├── di/                      # Módulos Koin (core, settings, optimize, presentation)
└── feature/
    ├── home/                # Dashboard y accesos rápidos
    ├── navigation/          # SqueezeApp, NavigationState, rutas y renderizado
    ├── optimize/
    │   ├── data/            # Motores de imágenes y archivos, Room, repositorio
    │   ├── domain/          # Modelos, interfaces de repositorio y casos de uso
    │   └── presentation/    # OptimizeViewModel, pantalla y hoja de resultados
    ├── result/              # Resumen del último resultado
    └── settings/            # Preferencias con DataStore
```

### Decisiones técnicas

| Área | Implementación |
|---|---|
| Presentación | Compose + Material 3 Expressive + MVI |
| Navegación | Navigation 3 con back stacks por pestaña |
| Inyección de dependencias | Koin |
| Persistencia | Room 3 + SQLite embebido, DataStore Preferences y JSON para el último lote de imágenes |
| Concurrencia | Coroutines + Flow, procesamiento en `Dispatchers.IO` |
| Serialización | kotlinx.serialization |
| Compilación | Gradle 9.9.4 (Kotlin DSL) + version catalog (`gradle/libs.versions.toml`) |

### Stack y versiones principales

- **Kotlin** 2.5.0 · **AGP** 9.5.3 · **Gradle** 9.9.4
- **Compile SDK** 37.2 · **Target SDK** 37 · **Min SDK** 29
- **Compose BOM** 2026.12.00 · **Material 3** 1.5.0 · **MaterialKolor** 5.0.1
- **Lifecycle** 2.11.1 · **Activity** 1.13.1 · **Navigation 3** 1.2.2
- **Room** 3.0.3 · **SQLite** 2.7.1 · **DataStore** 1.3.0
- **Koin** 4.2.2 · **Kotlinx Serialization** 1.13.0 · **Coroutines** 1.11.0
- **ExifInterface** 1.4.2 · **Material 3 Adaptive** 1.3.0 · **KSP** 2.3.16

---

## Requisitos

- Android Studio con soporte para AGP 9.x.
- JDK 25 (el wrapper configura el toolchain mediante Foojay).
- Android SDK con la plataforma **API 37.2**.
- Conexión a internet la primera vez para descargar Gradle y dependencias.

---

## Compilación y ejecución

```bash
# Compilar el APK de debug
./gradlew assembleDebug

# Ejecutar tests unitarios
./gradlew testDebugUnitTest

# Ejecutar tests instrumentados (requiere dispositivo o emulador)
./gradlew connectedDebugAndroidTest
```

También puedes abrir el proyecto en Android Studio y ejecutar la configuración `app` directamente sobre un dispositivo o emulador.

---

## Tests

- **Unitarios**: ViewModels de Home, Optimize, Result y Settings (incluido el flujo de selección y optimización de imágenes), navegación (`AppNavigatorTest`) y motor de limpieza de archivos (`FileOptimizationEngineTest`).
- **Instrumentados**: pruebas básicas de ejemplo y de accesibilidad.

---

## Líneas futuras (no planificadas)

El desarrollo del proyecto está cerrado. Estas ideas quedan únicamente como referencia para posibles forks:

- Añadir compresión real de archivos (ZIP/Deflate/GZIP) además de la limpieza de temporales.
- Notificaciones con acciones (abrir resultado, compartir, deshacer) tras compartidos en segundo plano.
- Integración con Direct Share / `ChooserAction`.
- Detección de capturas nuevas con `ContentObserver` (requiere permiso de lectura de medios).
- Mostrar progreso detallado por imagen y permitir reintentar elementos fallidos.
- Soportar AVIF/HEIF de forma nativa cuando esté disponible.
- Añadir mediciones de rendimiento y benchmarks de compresión.
