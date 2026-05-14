# Unidad 11 - Post Contenido 1: Modulo Feature con Arquitectura Reactiva

App Android multi-modulo que implementa una feature de **notas** aislada,
usando **StateFlow** para estado de UI y **SharedFlow** para eventos one-shot.

El objetivo no es la funcionalidad CRUD en si misma sino mostrar como:

- Aislar un feature en su propio modulo (`:feature:notes`) que solo depende
  de contratos (`:core:domain`) y de componentes UI compartidos (`:core:ui`).
- Separar **estado** (reentrante, recuperable tras rotacion) de **eventos**
  (one-shot, no replayables) usando los Flow apropiados.
- Aplicar inversion de dependencias con Hilt: el feature pide
  `NoteRepository` y `:app` decide cual implementacion inyectar.

---

## Estructura multi-modulo

```
NotesApp
├── app                       # punto de entrada + NavHost + impl de repositorio
│   ├── NotesApplication.kt   # @HiltAndroidApp
│   ├── MainActivity.kt       # NavHost(notes -> notes/{id})
│   ├── data/InMemoryNoteRepository.kt
│   └── di/RepositoryModule.kt
│
├── core
│   ├── domain                # JVM puro: contratos del dominio
│   │   ├── model/Note.kt
│   │   └── repository/NoteRepository.kt
│   └── ui                    # Theme + componentes compartidos
│       └── theme/Theme.kt
│
└── feature
    └── notes                 # feature aislado (Android Library + Compose + Hilt)
        ├── NotesUiState.kt   # sealed class: Loading | Success | Error
        ├── NotesEvent.kt     # sealed class: NavigateToDetail | NoteDeleted
        ├── NotesViewModel.kt # @HiltViewModel - expone StateFlow + SharedFlow
        ├── NotesScreen.kt    # Compose - collectAsStateWithLifecycle + LaunchedEffect
        └── components/NotesList.kt
```

### Reglas de dependencia entre modulos

```
:app -----> :feature:notes -----> :core:domain
   \              \---------> :core:ui
    \---> :core:ui
    \---> :core:domain
```

- `:feature:notes` **NO** depende de `:app` ni de otros features (cero acoplamiento horizontal).
- `:core:domain` no depende de Android: es JVM puro para hacerlo trivial de testear.
- La implementacion concreta del repositorio vive en `:app` y se inyecta via Hilt.

---

## Decisiones de diseno (las importantes)

### 1. StateFlow vs SharedFlow

| Aspecto             | `StateFlow` (uiState)                 | `SharedFlow` (events)           |
|---------------------|---------------------------------------|---------------------------------|
| Tiene valor actual  | Si (replay = 1 implicito)             | No (replay = 0 por defecto)     |
| Sobrevive rotacion  | Si - el ViewModel sigue vivo          | El evento ya consumido NO se reemite |
| Caso de uso         | "Lo que debe verse en pantalla AHORA" | "Algo que debe pasar UNA vez"   |
| Ejemplo en este app | `NotesUiState.Success(notes)`         | `NavigateToDetail("abc")`       |

Si la navegacion se modelara como state (`var navigateTo: String?`), al rotar
el dispositivo el Composable releeria el estado y navegaria **otra vez** a la
misma pantalla. SharedFlow evita ese bug por diseno.

### 2. `collectAsStateWithLifecycle` en lugar de `collectAsState`

`collectAsState` colecta siempre, incluso cuando la UI esta en background.
`collectAsStateWithLifecycle` se suscribe solo cuando el ciclo de vida esta
al menos en `STARTED`, ahorrando recursos y reflejando el comportamiento de
una `repeatOnLifecycle` block.

### 3. Sealed class para UiState

Modelar el estado como `Loading | Success | Error` (sealed class) hace que
el `when (uiState)` en el Composable sea **exhaustivo** -- el compilador
falla si olvidamos un caso. Imposible renderizar "Success sin lista" o
"Loading con error".

### 4. Navegacion como lambda inyectada

`NotesScreen` recibe `onNavigateToDetail: (String) -> Unit`. El feature
NO importa `NavController` ni `androidx.navigation.*` en su capa de
presentacion. Eso lo hace:
- Reusable desde otra app que use un sistema de navegacion distinto.
- Previsualizable en `@Preview` sin `NavHost` real.
- Testeable con un fake lambda que registra llamadas.

### 5. Inversion de dependencias con Hilt

```
[feature:notes]            [app/di]                 [core:domain]
NotesViewModel  ---> @Inject NoteRepository ---> interface NoteRepository
                              ^
                              |  @Binds en RepositoryModule
                              |
                       InMemoryNoteRepository (vive en :app)
```

Reemplazar la implementacion (por una con Room, Retrofit, etc.) requiere
cambiar **solo** el modulo Hilt en `:app` -- el feature no se entera.

---

## Como ejecutar

```powershell
# Compilar solo el feature
./gradlew :feature:notes:assembleDebug

# Compilar la app completa
./gradlew :app:assembleDebug

# Correr tests del ViewModel
./gradlew :feature:notes:testDebugUnitTest
```

Despues abrir en Android Studio (Hedgehog 2023.1.1+) y ejecutar `:app`
en un emulador con API 24+.

---

## Checkpoints / Evidencias

### Checkpoint 1 - El modulo `:feature:notes` compila

`./gradlew :feature:notes:assembleDebug` finaliza con `BUILD SUCCESSFUL`.

![Checkpoint 1 - build feature notes](screenshots/checkpoint1-build-feature.png)

### Checkpoint 2 - StateFlow conserva el estado al rotar

Se inicia la app, se crean varias notas, se rota el dispositivo (Ctrl+F11
en el emulador). La lista permanece exactamente igual; **no** vuelve a
mostrarse el `Loading`.

![Checkpoint 2 - estado tras rotacion](screenshots/checkpoint2-rotation.png)

### Checkpoint 3 - Estados Loading / Success / Error

| Estado    | Captura                                              |
|-----------|------------------------------------------------------|
| Loading   | `screenshots/state-loading.png`                      |
| Success   | `screenshots/state-success.png`                      |
| Error     | `screenshots/state-error.png`                        |

![Loading](screenshots/state-loading.png)
![Success](screenshots/state-success.png)
![Error](screenshots/state-error.png)

### Checkpoint 4 - Eventos one-shot no se repiten

Al tocar una nota se navega a detalle **una sola vez** aunque se rote el
dispositivo. Al eliminar, el snackbar "Nota eliminada" aparece una vez y
desaparece -- no reaparece tras rotacion.

![Checkpoint 4 - navegacion one-shot](screenshots/checkpoint4-navigation.png)

---

## Stack tecnico

- Kotlin 1.9.24 + Coroutines 1.8.1
- Gradle 8.x con Version Catalog (`gradle/libs.versions.toml`)
- AGP 8.5.2 / compileSdk 34 / minSdk 24
- Jetpack Compose (BoM 2024.06.00) + Material 3
- Hilt 2.51.1 para DI
- Navigation Compose 2.7.7
- Lifecycle 2.8.2 (incluye `lifecycle-runtime-compose`)
