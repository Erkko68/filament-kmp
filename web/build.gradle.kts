import buildlogic.apigen.bindings.GenerateBindingsTask
import buildlogic.filament.registerCApiBuild
import buildlogic.platform.FilamentTarget
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
    id("filament-publish")
}

// Web runtime: filament-kmp.{js,wasm} and filamat-kmp.{js,wasm} (c/ + CMakeLists.txt here, Emscripten), which
// export the Fila* C API, and the Kotlin side (webMain) that loads them and moves data across the boundary.
// The wasm files aren't packed in the klib (webpack never sees klib resources): :web-runtime jars them for the
// io.github.erkko68.filament Gradle plugin, which unpacks them into apps.

val cmakeBuild = registerCApiBuild("cmakeBuild", FilamentTarget.WASM) {
    targets.addAll("filament-web", "filamat-web")
    dependsOn(":setupEmsdk")
}

// FILA_WASM_PREBUILT=<dir> uses an already built runtime (CI's js/wasm jobs take the web-runtime job's)
// instead of running Emscripten.
val runtime: FileCollection = providers.environmentVariable("FILA_WASM_PREBUILT").orNull
    ?.let { files(it) }
    ?: files(cmakeBuild.flatMap { it.outputDir })

val stageFilamentWasm = tasks.register<Sync>("stageFilamentWasm") {
    from(runtime) { include("filament-kmp.js", "filament-kmp.wasm") }
    into(layout.buildDirectory.dir("filamentWasm"))
}

// filamat-kmp.{js,wasm}: the optional runtime material compiler, shipped by :kotlin:filamat.
tasks.register<Sync>("stageFilamatWasm") {
    from(runtime) { include("filamat-kmp.js", "filamat-kmp.wasm") }
    into(layout.buildDirectory.dir("filamatWasm"))
}

kotlin {
    // The Karma config of the :kotlin:* modules; nothing here needs its bootstrap, so none is staged.
    val karmaConfig = rootProject.file("gradle/karma/config.d")
    js { browser { testTask { useKarma { useChromeHeadless(); useConfigDirectory(karmaConfig) } } } }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser { testTask { useKarma { useChromeHeadless(); useConfigDirectory(karmaConfig) } } } }

    applyDefaultHierarchyTemplate()
    // JsAny/JsFun interop is experimental since Kotlin 2.5; the web source sets are built on it.
    sourceSets.matching { n -> listOf("web", "js", "wasmJs").any { n.name.startsWith(it) } }.configureEach { languageSettings.optIn("kotlin.js.ExperimentalWasmJsInterop") }

    sourceSets {
        webMain.dependencies {
            api(libs.kotlinx.browser)
        }
        webTest {
            // The export parity test's arities, generated from c/api-manifest.json.
            kotlin.srcDir(rootProject.tasks.named<GenerateBindingsTask>("generateBindings").flatMap { it.outputDir.dir("webTest") })
            resources.srcDir(stageFilamentWasm)
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}
