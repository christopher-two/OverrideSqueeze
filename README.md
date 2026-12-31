# OverrideSqueeze

Aplicación Android para **comprimir archivos e imágenes sin perder calidad**, priorizando siempre la **velocidad** para que la optimización sea prácticamente imperceptible para el usuario.

El proyecto está construido con Kotlin, Jetpack Compose y una arquitectura limpia por features, pensada para crecer desde este primer flujo funcional hasta un motor de compresión completo.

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
- Recompresión a JPEG con calidad alta (86) como primera implementación del motor de imágenes.
- Eliminación de metadatos pesados: EXIF, GPS, detalles de cámara y fecha de captura.
- Conservación de dimensiones originales.
- Los archivos originales no se modifican: se generan nuevas copias optimizadas.
- Persistencia del último lote procesado en JSON (`filesDir/latest_image_optimization.json`).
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
- **Optimización automática**: preferencia persistida en DataStore (pendiente de conexión con un programador de tareas).
- **Incluir descargas**: controla si la limpieza de archivos escanea también la carpeta de descargas de la app.
- Manejo de errores de guardado con anuncio accesible (`liveRegion`).

### Navegación e interfaz
- **Navigation 3** con pantallas de nivel superior y estado de navegación serializable.
- Navegación adaptativa: `NavigationBar` en móvil y `NavigationRail` a partir de 600 dp de ancho.
- **Material 3 Expressive** con tema dinámico generado por MaterialKolor a partir de un color semilla (`#B5ECC5`), tipografía y esquema de movimiento expresivo.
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
- **KSP** 2.3.16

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

- **Unitarios**: ViewModels de Home, Optimize, Result y Settings, navegación (`AppNavigatorTest`) y motor de limpieza de archivos (`FileOptimizationEngineTest`).
- **Instrumentados**: pruebas básicas de ejemplo y de accesibilidad.

---

## Próximos pasos (roadmap)

- Conectar el motor de imágenes y su repositorio en Koin y completar el flujo de selección de imágenes en la pantalla de optimización.
- Sustituir la recompresión JPEG con pérdida por estrategias de **compresión sin pérdida o sin pérdida perceptible** (optimización de PNG/WebP/AVIF, decodificación y codificación nativas, reutilización de buffers).
- Procesar imágenes y archivos en **paralelo** con un pool limitado al número de núcleos para maximizar velocidad sin saturar memoria.
- Implementar la **optimización automática** programada usando la preferencia ya persistida.
- Permitir elegir carpeta de destino, guardar en galería/almacenamiento y compartir los resultados.
- Ampliar la limpieza a más tipos de archivos y mostrar progreso detallado por elemento.
- Añadir mediciones de rendimiento y benchmarks de compresión.
