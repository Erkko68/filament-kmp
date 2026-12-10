import buildlogic.filament.linkFilamentCApi
import buildlogic.platform.IOS_DEPLOYMENT_TARGET
import buildlogic.platform.hostPlatform
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeCompilation
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinSharedNativeCompilation
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import java.awt.GraphicsEnvironment

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("filament-publish")
    id("org.jetbrains.dokka")
}

val libs = the<org.gradle.api.artifacts.VersionCatalogsExtension>().named("libs")

fun catalogJvmTarget(alias: String): JvmTarget =
    JvmTarget.fromTarget(libs.findVersion(alias).get().requiredVersion)

// ── Kotlin multiplatform target declarations ──────────────────────────────────
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
        // Our own binding modules are peers of :kotlin:filament and have to pass raw
        // backend handles between each other; consumers outside this build do not.
        optIn.add("io.github.erkko68.filament.InternalFilamentApi")
    }
    // Common `external fun`s bind to C through @SymbolName on Native (see interop/Interop.kt), which
    // needs this opt-in at every use site, commonMain included (as in skiko; KT-46649). Native
    // compilations only: the marker doesn't exist elsewhere.
    // JsAny/JsFun interop is experimental since Kotlin 2.5; the web source sets are built on it.
    sourceSets.matching { n -> listOf("web", "js", "wasmJs").any { n.name.startsWith(it) } }.configureEach { languageSettings.optIn("kotlin.js.ExperimentalWasmJsInterop") }
    targets.all {
        compilations.all {
            if (this is KotlinNativeCompilation || this is KotlinSharedNativeCompilation)
                compileTaskProvider.configure { compilerOptions.optIn.add("kotlin.native.SymbolNameIsInternal") }
        }
    }

    // AGP 9 KMP android library (com.android.kotlin.multiplatform.library): the
    // android config lives on the `android` target block inside `kotlin {}`.
    // SDK levels single-sourced from gradle/libs.versions.toml.
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
    android {
        val groupStr = project.group.toString()
        val modulePart = project.name.replace("-", ".")
        namespace  = "$groupStr.$modulePart"
        compileSdk {
            version = release(libs.findVersion("android-compileSdk").get().requiredVersion.toInt()) {
                minorApiLevel = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
            }
        }
        minSdk     = libs.findVersion("android-minSdk").get().requiredVersion.toInt()

        // Android must NOT inherit the desktop JVM 17 floor: inline functions
        // (math utils etc.) compiled at 17 can't inline into consumers building
        // at the conventional Android target (issue #1).
        compilerOptions {
            jvmTarget.set(catalogJvmTarget("android-jvmTarget"))
        }

        // Instrumented (on-device) tests inherit from `commonTest` (sourceSetTree
        // "test") so the shared `expect`s (GraphicsReady, surfaceTest) line up
        // with the per-Android `actual`s in `androidDeviceTest`.
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    // Declare all targets.
    // iOS/Apple targets can only be compiled on macOS and declaring them on an
    // unsupported K/N host (e.g. linux-arm64) triggers HostManager.host which
    // throws "Unknown host target".  Guard with the safe hostPlatform() helper.
    if (hostPlatform() == "macos") {
        iosArm64()
        iosSimulatorArm64()
    }

    // Desktop bytecode floor; Android above keeps its own lower target.
    jvm {
        compilerOptions {
            jvmTarget.set(catalogJvmTarget("jvm-target"))
        }
    }

    // One Karma config for every module's web tests (gradle/karma/config.d).
    val karmaConfig = rootProject.file("gradle/karma/config.d")
    js { browser { testTask { useKarma { useChromeHeadless(); useConfigDirectory(karmaConfig) } } } }

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs { browser { testTask { useKarma { useChromeHeadless(); useConfigDirectory(karmaConfig) } } } }

    // ── JS test bootstrapping ────────────────────────────────────────────────
    // Karma needs filament-kmp.js + .wasm (built by :wasm) loaded, and the module instantiated,
    // before any test touches Filament. Stage them with the bootstrap script into every module's
    // web test resources; gradle/karma/config.d/filament-setup.js lists them.
    val stagedWebAssets = layout.buildDirectory.dir("filamentWebAssets")
    val stageFilamentWebAssets = tasks.register<Sync>("stageFilamentWebAssetsForJsTest") {
        dependsOn(":web:stageFilamentWasm")
        from(rootProject.layout.projectDirectory.dir("web/build/filamentWasm"))
        from(rootProject.layout.projectDirectory.file("gradle/karma/filament-karma-bootstrap.js"))
        into(stagedWebAssets)
    }
    sourceSets.named("jsTest") {
        resources.srcDir(stageFilamentWebAssets)
    }
    sourceSets.named("wasmJsTest") {
        resources.srcDir(stageFilamentWebAssets)
    }

    // jniMain: shared by jvm and android, which both reach the C API through JNI.
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("jni") {
                withJvm()
                withCompilations { it.platformType == org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.androidJvm }
            }
            // pixelTest: tests that need a real backend (pixels, async calls). Only jvm and web have a
            // rasterizer in CI; see test-support's assumeRealBackend.
            group("pixel") {
                withJvm()
                group("web")
            }
        }
    }

    sourceSets.named("commonTest").configure {
        dependencies {
            implementation(kotlin("test"))
            implementation(project(":kotlin:test-support"))
        }
    }

    // A binding module's C API static library + Filament archives ride in its klib (no-op elsewhere).
    targets.withType<KotlinNativeTarget>().configureEach { linkFilamentCApi(project, project.name) }
}

// ── Real-backend (GPU) test gating, decided once here on the host ─────────────
// Whether a real Filament backend can be created is a property of the host, which
// only Gradle sees reliably — the forked JVM and the iOS simulator don't inherit
// the host env. So decide it here and inject FILAMENT_TEST_GPU; TestEnv just reads
// it, no per-platform GPU guessing at runtime. Override anything with the
// -PfilamentTestGpu property or the FILAMENT_TEST_GPU env var.
// The default differs by target because the same runner behaves differently:
val forcedGpu: String? = providers.gradleProperty("filamentTestGpu").orNull
    ?: System.getenv("FILAMENT_TEST_GPU")
val osName = System.getProperty("os.name").orEmpty().lowercase()

// JVM host backend — CI-independent: macOS Actions runners are Apple-silicon with a
// real GPU, so Metal runs on CI too. Windows DEFAULT=Vulkan aborts uncatchably with
// no usable driver; headless Linux has no display (CI Linux opts in via lavapipe).
val jvmGpu: String = forcedGpu ?: when {
    osName.contains("mac") -> "true"
    osName.contains("win") -> "false"
    else -> (!GraphicsEnvironment.isHeadless()).toString()
}

// iOS simulator only reaches the GPU from a locally-booted sim; on a CI runner the
// sim's Metal driver aborts on real draw. Conservative default off under CI — flip
// with -PfilamentTestGpu=true to test whether a given runner's sim can render.
val simGpu: String = forcedGpu ?: (System.getenv("CI") == null).toString()

tasks.withType<Test>().configureEach {
    environment("FILAMENT_TEST_GPU", jvmGpu)
    inputs.property("filamentTestGpu", jvmGpu) // a flipped flag must re-run, not reuse the last results
    // Full exception output for failed tests — the default summary truncates the message,
    // hiding causes like a native "undefined symbol".
    testLogging {
        events("failed")
        exceptionFormat = TestExceptionFormat.FULL
        showCauses = true
        showStackTraces = true
    }
}

// ── androidx.test runner deps for on-device instrumented tests ────────────────
// The device-test source set (wired to the `test` tree above) needs an
// instrumentation runner on the device; commonTest sources flow into it, so every
// module that applies this plugin gets the deps.
kotlin.sourceSets.named("androidDeviceTest").configure {
    dependencies {
        implementation(libs.findLibrary("androidx-test-runner").get())
        implementation(libs.findLibrary("androidx-test-ext-junit").get())
    }
}

// ── iOS deployment target ─────────────────────────────────────────────────────
// The test executables link the C API, built for the same minimum.
kotlin.targets.withType<KotlinNativeTarget>().configureEach {
    if (konanTarget.family == org.jetbrains.kotlin.konan.target.Family.IOS) {
        binaries.all {
            freeCompilerArgs += "-Xoverride-konan-properties=apple.sdk.min.version=$IOS_DEPLOYMENT_TARGET"
        }
    }
}

// ── iOS simulator test device ─────────────────────────────────────────────────
// Kotlin/Native runs simulator tests in `--standalone` mode by default, which has
// no graphics context — Filament's Metal driver then can't obtain a device and
// aborts. Run inside a booted simulator instead (like Android needs an emulator).
// The device must be booted beforehand; scripts/run-tests.sh handles that.
// Override the device with -PiosSimulatorDevice="<name>".
tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach {
    standalone.set(false)
    device.set(providers.gradleProperty("iosSimulatorDevice").orElse("iPhone 17"))
    // The simulated test process does NOT inherit the host environment, so forward
    // the already-decided flag (SIMCTL_CHILD_ is the prefix simctl spawn unwraps).
    environment("SIMCTL_CHILD_FILAMENT_TEST_GPU", simGpu)
}

// ── Browser test-count assertion ──────────────────────────────────────────────
// Karma retries a crashed page (browserDisconnectTolerance = 2 in
// gradle/karma/config.d) and the reporter keeps only the last attempt, so js/wasmJs
// browser tasks can drop whole suites and still exit SUCCESS. Ignored tests are
// still written to the XML as skipped, so the suite total must equal the @Test
// count in the sources that feed these targets.
tasks.withType<org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest>().configureEach {
    val testSources = listOf("commonTest", "pixelTest", "webTest")
        .map { layout.projectDirectory.dir("src/$it") }
    val resultsDir = layout.buildDirectory.dir("test-results/$name")
    doLast {
        // A --tests filter deliberately runs a subset; only a full run is comparable.
        if (filter.includePatterns.isNotEmpty() ||
            (filter as org.gradle.api.internal.tasks.testing.filter.DefaultTestFilter)
                .commandLineIncludePatterns.isNotEmpty()
        ) return@doLast
        val expected = testSources.filter { it.asFile.isDirectory }.sumOf { dir ->
            dir.asFileTree.matching { include("**/*.kt") }
                .sumOf { f -> f.readLines().count { it.trimStart().startsWith("@Test") } }
        }
        val actual = resultsDir.get().asFileTree.matching { include("TEST-*.xml") }
            .sumOf { f ->
                Regex("""<testsuite[^>]*\stests="(\d+)"""").find(f.readText())
                    ?.groupValues?.get(1)?.toInt() ?: 0
            }
        check(actual >= expected) {
            "$path reported $actual of $expected tests — Karma dropped suites. " +
                "Re-run; if it persists the browser is crashing mid-suite."
        }
    }
}
