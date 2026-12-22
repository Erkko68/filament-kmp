# Getting Started

This guide walks you through adding Filament KMP to a Kotlin Multiplatform project and rendering your first scene on each supported target.

There are two ways to use the library. The platform setup in step 3 — JDK floor, framework linking, web bundle — applies to both; the entry points shown there are the Compose ones.

- **With Compose Multiplatform** — `filament-compose` owns the surface and the render loop; you declare the scene. This guide takes that route.
- **Without Compose** — depend on `filament` alone and drive `Engine` / `Renderer` / `SwapChain` yourself, against your own window or fully headless. That route is documented in **[Using the Engine Without Compose](engine.md)**.

> [!NOTE]
> Filament KMP requires **Kotlin 2.0+** and, for the Desktop/JVM target, **JDK 17+**. `filament-compose` needs **Compose Multiplatform 1.13+** and, on Android, **AGP 9.1+**.

## 1. Add the Maven Central repository

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google() // required for the Android target
    }
}
```

## 2. Pick the modules you need

Most apps want **`filament-compose`** — it pulls in the core renderer and the Compose DSL:

```kotlin
// shared/build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.erkko68.filament:filament-compose:0.12.0")

            // Optional: glTF / GLB model loading
            implementation("io.github.erkko68.filament:gltfio:0.12.0")

            // Optional: math helpers, HDR/KTX loaders, camera manipulators
            implementation("io.github.erkko68.filament:filament-utils:0.12.0")

            // Optional: runtime material compilation (most apps don't need this)
            implementation("io.github.erkko68.filament:filamat:0.12.0")
        }
    }
}
```

If you're not using Compose and want to drive the engine directly, depend on `filament` instead of `filament-compose` — it has no Compose dependency at all. See **[Using the Engine Without Compose](engine.md)**.

> [!NOTE]
> **You only download the targets you declare.** Kotlin Multiplatform publishes one variant per target, so an Android-only app never fetches the iOS klibs and a JS app never fetches the desktop natives. The single exception is the JVM/Desktop native runtime, which defaults to carrying all four desktop platforms — narrow it to one before packaging an installer. See **[What Gradle actually downloads](modules.md#what-gradle-actually-downloads)**.

See **[Modules](modules.md)** for the full coordinates list, the per-target dependency table, and the dependency graph.

## 3. Configure each target

### Android

No extra configuration. The native runtime (`io.github.erkko68.filament:filament-jni-android`, `libfilament-c.so` for arm64-v8a, armeabi-v7a, x86_64 and x86) is pulled in transitively. The minimum supported `compileSdk` is **37**; `filament-compose` needs **37.1**.

```kotlin
// androidApp/build.gradle.kts
android {
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 24 }
}
```

Entry point:

```kotlin
// androidApp/src/androidMain/kotlin/MainActivity.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
```

Recommended: keep the `Activity`, and with it the engine and every loaded asset, alive across rotation and other configuration changes. Otherwise each one tears the scene down and loads it again.

```xml
<!-- androidApp/src/androidMain/AndroidManifest.xml -->
<activity
    android:name=".MainActivity"
    android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|uiMode|keyboard|keyboardHidden|navigation">
```

Compose still reacts to the new configuration; see [Screen rotation and configuration changes](platform-notes.md#screen-rotation-and-configuration-changes) for what this changes.

### iOS

The native Filament libraries ship in the Kotlin/Native klib, so there's nothing to download manually. Just declare the framework in your `iosMain` source set as usual:

```kotlin
kotlin {
    // Published Apple targets: iosArm64 (device) and iosSimulatorArm64. There is no iosX64.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
}
```

In Xcode, link the produced `Shared.framework` from your app target. Entry point:

```swift
// iosApp/ContentView.swift
import SwiftUI
import shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView().ignoresSafeArea()
    }
}
```

### JVM / Desktop

The Compose Desktop plugin handles the rest. The native runtime (`io.github.erkko68.filament:filament-jni-desktop`
plus a per-platform `filament-jni-runtime-<os>-<arch>` jar) comes in transitively, and any JDK 17+ runs it — no
toolchain or bytecode-target setup beyond what Compose Desktop already needs. Before packaging per-platform
installers, see [what Gradle actually downloads](modules.md#what-gradle-actually-downloads).

Entry point:

```kotlin
// desktopApp/src/jvmMain/kotlin/Main.kt
fun main() {
    singleWindowApplication(title = "My App") {
        App()
    }
}
```

Frames reach Compose through a CPU readback by default; to keep them on the GPU, see the experimental
[GPU-to-GPU frame sharing](platform-notes.md#gpu-to-gpu-frame-sharing-experimental).

### Web / WASM

> [!NOTE]
> The web API matches the other platforms; the remaining limits come from WebGL and single-threaded wasm (see [Platform Notes](platform-notes.md#web--wasm)).

Enable the experimental Compose JS canvas flag:

```properties
# gradle.properties
org.jetbrains.compose.experimental.jscanvas.enabled=true
```

Apply the `io.github.erkko68.filament` plugin to the web app module, on the same version as the library. It serves `filament-kmp.js` + `.wasm` with your app (and `filamat-kmp.*` when you depend on `filamat`), since webpack never sees klib resources:

```kotlin
// webApp/build.gradle.kts
plugins {
    // ...kotlinMultiplatform, composeMultiplatform, composeCompiler
    id("io.github.erkko68.filament") version "0.12.0"
}

kotlin {
    js { browser(); binaries.executable() }
    wasmJs { browser(); binaries.executable() }
}
```

The plugin is on Maven Central: if `pluginManagement.repositories` in `settings.gradle.kts` doesn't list `mavenCentral()`, add it. Coming from downloaded runtime files, delete them from `src/webMain/resources/`: `processResources` fails on the duplicates.

**`index.html`.** Only your app script: the runtime adds its own `<script>` tags. The `FilamentApp` helper (used in the entry point below) loads the wasm, injects the root element, sets up the stacking context (so Compose overlays like buttons layer correctly), and mounts the canvas:

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        html, body { width: 100%; height: 100%; overflow: hidden; background: #000; }
    </style>
</head>
<body>
    <script src="webApp.js"></script>
</body>
</html>
```

Entry point:

```kotlin
// androidApp/src/androidMain/kotlin/MainActivity.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
```

Recommended: keep the `Activity`, and with it the engine and every loaded asset, alive across rotation and other configuration changes. Otherwise each one tears the scene down and loads it again.

```xml
<!-- androidApp/src/androidMain/AndroidManifest.xml -->
<activity
    android:name=".MainActivity"
    android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|uiMode|keyboard|keyboardHidden|navigation">
```

Compose still reacts to the new configuration; see [Screen rotation and configuration changes](platform-notes.md#screen-rotation-and-configuration-changes) for what this changes.

### iOS

The native Filament libraries ship in the Kotlin/Native klib, so there's nothing to download manually. Just declare the framework in your `iosMain` source set as usual:

```kotlin
kotlin {
    // Published Apple targets: iosArm64 (device) and iosSimulatorArm64. There is no iosX64.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
}
```

In Xcode, link the produced `Shared.framework` from your app target. Entry point:

```swift
// iosApp/ContentView.swift
import SwiftUI
import shared

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView().ignoresSafeArea()
    }
}
```

### JVM / Desktop

The Compose Desktop plugin handles the rest. The native runtime (`io.github.erkko68.filament:filament-jni-desktop`
plus a per-platform `filament-jni-runtime-<os>-<arch>` jar) comes in transitively, and any JDK 17+ runs it — no
toolchain or bytecode-target setup beyond what Compose Desktop already needs. Before packaging per-platform
installers, see [what Gradle actually downloads](modules.md#what-gradle-actually-downloads).

Entry point:

```kotlin
// desktopApp/src/jvmMain/kotlin/Main.kt
fun main() {
    singleWindowApplication(title = "My App") {
        App()
    }
}
```

Frames reach Compose through a CPU readback by default; to keep them on the GPU, see the experimental
[GPU-to-GPU frame sharing](platform-notes.md#gpu-to-gpu-frame-sharing-experimental).

### Web / WASM

> [!NOTE]
> The web API matches the other platforms; the remaining limits come from WebGL and single-threaded wasm (see [Platform Notes](platform-notes.md#web--wasm)).

Enable the experimental Compose JS canvas flag:

```properties
# gradle.properties
org.jetbrains.compose.experimental.jscanvas.enabled=true
```

```kotlin
// webApp/build.gradle.kts
kotlin {
    js { browser(); binaries.executable() }
    wasmJs { browser(); binaries.executable() }
}
```

**Runtime files.** Download `filament-kmp.js` and `filament-kmp.wasm` from the [GitHub release](https://github.com/Erkko68/filament-kmp/releases) matching your filament-kmp version into `src/webMain/resources/`. Add `filamat-kmp.js` + `filamat-kmp.wasm` too if you compile materials at runtime with `MaterialBuilder`. They aren't pulled in by Gradle, because webpack never sees klib resources.

```bash
V=<filament-kmp version>
for f in filament-kmp.js filament-kmp.wasm; do
  curl -fLo src/webMain/resources/$f https://github.com/Erkko68/filament-kmp/releases/download/$V/$f
done
```

**`index.html`.** Load `filament-kmp.js` before your app script. The `FilamentApp` helper (used in the entry point below) loads the wasm, injects the root element, sets up the stacking context (so Compose overlays like buttons layer correctly), and mounts the canvas:

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        html, body { width: 100%; height: 100%; overflow: hidden; background: #000; }
    </style>
</head>
<body>
    <script src="filament-kmp.js"></script>
    <!-- <script src="filamat-kmp.js"></script>  only for MaterialBuilder -->
    <script src="webApp.js"></script>
</body>
</html>
```

Entry point:

```kotlin
// webApp/src/webMain/kotlin/Main.kt
import io.github.erkko68.filament.compose.FilamentApp

fun main() = FilamentApp { App() }
```

If you use `MaterialBuilder`, load the compiler before using it: `MaterialBuilder.initJs { MaterialBuilder.init() }`.

## 4. Your first scene

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.erkko68.filament.compose.FilamentSceneView
import io.github.erkko68.filament.compose.scene.*

@Composable
fun App() {
    val cameraState = rememberCameraState(
        initialEye        = Position(0f, 1f, 4f),
        initialTarget     = Position(0f, 0.5f, 0f),
        initialProjection = Projection.Perspective(fovDegrees = 45.0),
    )

    MaterialTheme {
        // The content lambda declares the world; the viewport is configured by value.
        FilamentSceneView(
            modifier       = Modifier.fillMaxSize(),
            cameraState    = cameraState,
            postProcessing = PostProcessing(
                bloom        = Bloom(strength = 0.2f),
                antiAliasing = AntiAliasing(fxaaEnabled = true),
            ),
        ) {
            Skybox(color = LinearColor(0.1f, 0.12f, 0.15f))
            IndirectLight(irradiance = SphericalHarmonics.NeutralStudio)   // soft ambient, no file to load
            DirectionalLight(
                direction = Direction(0.3f, -1f, -0.5f),
                intensity = LightIntensity.LuminousPower(100_000f),   // lux
            )

            GltfInstance(
                asset    = rememberGltfAsset { Res.readBytes("files/Duck.glb") },
                position = Position(0f, 0f, 0f),
                scale    = Scale(1f),
            )
        }
    }
}
```

That's the complete shared code for all four targets. The platform-specific entry points shown in step 3 wire it up for each target.

## Next steps

- **[Compose Integration](../compose/README.md)** — Full component reference: cameras, lights, materials, post-processing.
- **[Modules](modules.md)** — Pick the right artifact for your use case.
- **[Platform Notes](platform-notes.md)** — Backends, performance, known issues.
- **[Filament Engine docs](https://google.github.io/filament/Filament.md.html)** — PBR theory, lighting model, render pipeline.
- **[Filament Materials docs](https://google.github.io/filament/Materials.md.html)** — Authoring materials with `matc` or `MaterialBuilder`.
