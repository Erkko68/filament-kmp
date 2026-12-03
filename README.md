# Filament KMP

[![Maven Central](https://img.shields.io/maven-central/v/io.github.erkko68.filament/filament-compose?label=Maven%20Central&color=blue)](https://central.sonatype.com/namespace/io.github.erkko68.filament)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE.md)
[![Filament](https://img.shields.io/badge/Filament-1.81.0-orange)](https://github.com/google/filament)
[![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)

**Filament KMP** brings Google's [Filament](https://github.com/google/filament) physically based renderer to **Android**, **iOS**, **Desktop** and **Web** from one Kotlin API, with an optional **Compose Multiplatform** layer on top.

**▶ [Try the live web demo](https://erkko68.github.io/filament-kmp/)** — every sample scene, in your browser.

<img src="docs/images/platforms-hero.png" alt="The same scene rendering on Android, iOS, Desktop and Web" width="800"/>

```kotlin
FilamentSceneView(
    modifier       = Modifier.fillMaxSize(),
    cameraState    = rememberCameraState(initialEye = Position(0f, 1f, 4f)),
    postProcessing = PostProcessing(bloom = Bloom(strength = 0.2f)),
) {
    Skybox(color = LinearColor(0.1f, 0.12f, 0.15f))
    IndirectLight(irradiance = SphericalHarmonics.NeutralStudio)   // soft ambient, no file to load
    DirectionalLight(direction = Direction(0.3f, -1f, -0.5f), intensity = LightIntensity.LuminousPower(100_000f))
    GltfInstance(asset = rememberGltfAsset { Res.readBytes("files/Duck.glb") })
}
```

- **One API everywhere** — the Kotlin API is written once in `commonMain` over a C API generated from Filament's headers, so it behaves the same on every platform.
- **Filament's own API** — same classes, names and defaults as Filament's C++ API, so Filament's docs apply directly.
- **Compose optional** — `filament`, `gltfio`, `filament-utils` and `filamat` are plain bindings: drive `Engine` / `Renderer` / `SwapChain` on your own surface, or render headless ([guide](docs/guide/engine.md)).

> [!NOTE]
> **Unofficial project.** A community-maintained wrapper, not affiliated with, endorsed by, or supported by Google or the Filament team.

## Platforms

| Platform | Backend |
| :--- | :--- |
| Android (minSdk 24) | OpenGL ES / Vulkan |
| iOS | Metal |
| Desktop / JVM — macOS 11+, Windows 10+, Linux (glibc 2.38+) | Metal / Vulkan / OpenGL, JDK 17+ |
| Web (JS & Wasm) | WebGL 2.0 |

## Quick start

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}
```

```kotlin
// build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            // Compose integration (pulls in the engine), or just "…:filament:0.11.1" without Compose.
            implementation("io.github.erkko68.filament:filament-compose:0.11.1")
        }
    }
}
```

The same coordinates work on every target. Per-platform setup (iOS linking, Web prebuilts, Desktop natives) is in **[Getting Started](docs/guide/getting-started.md)**.

## Modules

| Artifact | Description |
| :--- | :--- |
| `filament` | Core renderer — `Engine`, `Scene`, `View`, `Renderer`, `Camera`, `Texture`, `Material`. |
| `filament-compose` | Compose Multiplatform integration — `FilamentSceneView`, scene DSL, camera state, post-processing. |
| `gltfio` | glTF / GLB loading — `AssetLoader`, `FilamentAsset`, `Animator`. |
| `filamat` | Runtime material compilation — `MaterialBuilder`. |
| `filament-utils` | Camera manipulators, HDR/KTX loaders, math helpers. |

All under `io.github.erkko68.filament`, one shared version. Coordinates and per-target dependencies: **[Modules](docs/guide/modules.md)**.

## Documentation

- **[API Reference](https://erkko68.github.io/filament-kmp/api/)** — generated KDoc for all modules.
- **[Getting Started](docs/guide/getting-started.md)** — per-platform setup, first scene.
- **[Compose Integration](docs/compose/README.md)** — scene DSL, `FilamentSceneView` / `rememberFilamentScene` / `FilamentView`, post-processing.
- **[Using the Engine Without Compose](docs/guide/engine.md)** — own render loop, own surface, headless rendering.
- **[Platform Notes](docs/guide/platform-notes.md)** — backends, per-platform gotchas, web limits.
- **[Versioning & Stability](docs/guide/versioning.md)** — release policy, what may change, how the API is shaped.
- **[Migration guides](docs/migration/)** — upgrading across breaking releases.
- **[All docs](docs/README.md)**, including internals for contributors.

For engine concepts (PBR, lighting, materials), see Filament's own **[Engine](https://google.github.io/filament/Filament.md.html)** and **[Materials](https://google.github.io/filament/Materials.md.html)** docs.

## Samples & showcase

- **[`samples/`](samples/)** — one shared Compose app on all four targets, also [live on the web](https://erkko68.github.io/filament-kmp/).
- **[HexonKMP](https://github.com/Erkko68/HexonKMP)** — a Catan-like strategy board game built with Filament KMP. [Play it on the web](https://hexon.biri.es).

## License

[Apache License 2.0](LICENSE.md). Filament itself is also Apache-2.0 licensed by Google.
