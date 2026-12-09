# Compose Playground

An interactive Android creative coding & UI/UX experimentation sandbox built with **Kotlin** and **Jetpack Compose**.

This project explores tactile micro-interactions, custom **AGSL (Android Graphics Shader Language)** runtime shaders, hardware sensor integration, and physics-driven transitions—paired with an inline syntax-highlighted source code viewer for every experiment.

---
## Project Architecture

```text
com.example.composeplayground
├── core/
│   ├── model/          # Data contract binding metadata, code snippets, and preview composables
│   ├── sensor/         # Lifecycle-aware accelerometer shake detector
│   └── transition/     # Origin-based bubble reveal shape & AGSL coarse pixel dissolve modifier
├── home/               # Experiment catalog & tactile card grid
├── code_screen/        # Syntax-highlighted code viewer & experiment source files
├── preview_screen/     # Transition wrapper HUD & interactive experiment canvases
├── navigation/         # Centralized ExperimentRegistry & route state machine
└── MainActivity.kt     # Edge-to-edge activity entry point
```

## Tech Stack & Requirements

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose (Material 3, Canvas, GraphicsLayer)
* **Shaders:** AGSL (`RuntimeShader` & `RenderEffect`)
* **Hardware APIs:** Android `SensorManager` (Accelerometer & Game Rotation Vector), HapticFeedback
* **Minimum SDK:** API 24+ (AGSL shader effects require Android 13 / API 33+; graceful alpha/fade fallbacks are provided for older versions)

## Getting Started

1. Clone the repository:
    ```Bash
    git clone [https://github.com/imkisi/compose-playground.git](https://github.com/imkisi/compose-playground.git)
   ```
2. Open the project in Android Studio (Ladybug or newer recommended).
3. Sync Gradle dependencies and run on a physical Android device (recommended for accelerometer shake and gyroscope tilt experiments) or an Android 13+ Emulator.