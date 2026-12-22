# The Build

How Gradle turns Filament's headers and static libraries into the published artifacts. For what
each module *is*, see [Repository Structure](repo-structure.md). For the code generator, see
[The Generated C API](c-api.md).

## Layout

One Gradle build with flat subprojects. The build logic lives in an included build,
`build-logic/`, not in `buildSrc`, so editing it doesn't invalidate the main build's task graph.

```mermaid
flowchart LR
    subgraph bl["build-logic/ (included build)"]
        ROOTP["filament-root"]
        KMP["filament-kmp-module"]
        PUB["filament-publish"]
        RT["filament-desktop-runtime"]
        LIB["buildlogic.* — tasks + helpers"]
    end

    ROOTP --> ROOT[": (root)"]
    KMP --> KOT[":kotlin:filament · filamat · gltfio<br/>filament-utils · filament-compose"]
    PUB --> KOT
    PUB --> NATIVE[":jni · :desktop · :android · :web"]
    RT --> RUNTIMES[":desktop:runtime-&lt;os&gt;-&lt;arch&gt; ×5"]
    PUB --> RUNTIMES
    TS[":kotlin:test-support<br/>(plain KMP, unpublished)"]
```

| Plugin | Applied to | Does |
| :--- | :--- | :--- |
| `filament-root` | root | Shared tasks: `prebuilts_<id>`, `downloadIncludes`, `setupEmsdk`, the generator's tasks, iOS `cmakeBuild_<id>` |
| `filament-kmp-module` | each published `:kotlin:*` | Targets (android, jvm, js, wasmJs, iOS on macOS), the `jni` and `pixel` source sets, test wiring, packing the C API into iOS klibs |
| `filament-publish` | everything published | Maven Central coordinates, POM, empty javadoc jar, signing |
| `filament-desktop-runtime` | `:desktop:runtime-*` | A resources-only jar holding one platform's `libfilament-c` + its `.sha256` |

Versions come from `gradle/libs.versions.toml` (dependencies, SDK levels, JVM targets) and
`gradle.properties` (`filaVersion`, `emsdkVersion`, `ndkVersion`, `libVersion`). `build-logic`
reads the same catalog.

## From Filament to a native library

Every platform builds the same C API (`c/`) with CMake, against the same headers and the
generated bindings. Only the toolchain and the CMake targets differ. `registerCApiBuild`
(`buildlogic/filament/FilamentCApiBuild.kt`) wires the inputs. All C API builds share one
`cmakeBuildSlot`, so only one runs at a time and they don't exhaust memory.

```mermaid
flowchart TB
    subgraph root["root tasks"]
        INC["downloadIncludes<br/>→ include/"]
        PRE["prebuilts_&lt;id&gt;<br/>→ prebuilts/&lt;id&gt;/lib"]
        EMSDK["setupEmsdk<br/>→ .emsdk/"]
        BIND["generateBindings<br/>api-manifest.json → build/generated/bindings"]
    end

    REL[("Filament GitHub release<br/>filaVersion")] --> INC
    REL -->|"tarball, most targets"| PRE
    SRC[("Filament source tarball")] -->|"wasm, windows-arm64:<br/>BuildFromSourceTask"| PRE
    EMSDK -.->|"wasm only"| PRE

    INC --> CB
    PRE --> CB
    BIND --> CB
    CSRC["c/ · jni/ · android/src/main/cpp · web/src/wasm"] --> CB

    CB{{"CMakeBuildTask<br/>registerCApiBuild(target)"}}

    CB -->|":cmakeBuild_ios-*"| IOS["libfilament-c.a, … per module"]
    CB -->|":desktop:cmakeBuild"| DESK["libfilament-c.{dylib,so,dll}<br/>host only"]
    CB -->|":android:cmakeBuild_&lt;abi&gt;"| AND["libfilament-c.so ×4 ABIs"]
    CB -->|":web:cmakeBuild"| WEB["filament-kmp.{js,wasm}<br/>filamat-kmp.{js,wasm}"]
```

`FilamentTarget` (`buildlogic/platform/FilamentTarget.kt`) is the one list of native targets. For
each one it records where Filament's libraries come from: an upstream release asset, or a source
build when upstream ships none (`wasm`, `windows-arm64`). Downloads are cached in
`.gradle/filament-prebuilts-cache`.

## From native library to artifact

```mermaid
flowchart LR
    IOS["iOS static libs"] -->|"header-less cinterop<br/>linkFilamentCApi"| KLIB["klib of each :kotlin:* module"]
    DESK["host libfilament-c"] -->|"hostNatives"| RJ["runtime-&lt;host&gt; jar"]
    CI[("-PcArtifactsDir<br/>other hosts' libs")] --> RJO["runtime-&lt;other&gt; jars"]
    RJ --> DJ[":desktop jar<br/>FilamentLoader + per-OS/arch variants"]
    RJO --> DJ
    AND["libfilament-c.so ×4"] -->|"jniLibs"| AAR[":android AAR"]
    WEB["*.wasm + *.js"] -->|":web-runtime"| WR["web-runtime jar"]
    WR -->|"io.github.erkko68.filament plugin"| APP["app resources"]
    WEB -->|"stage*Wasm"| TEST["js / wasmJs test resources"]
```

- **iOS:** the libraries ride inside the klib. The common `external fun`s link by `@SymbolName`,
  so the cinterop carries only libraries and linker options, not headers.
- **Desktop:** `:desktop` publishes one variant per OS/arch. Gradle consumers that declare
  `OperatingSystemFamily` + `MachineArchitecture` get one runtime jar; everyone else gets all
  five. A machine builds only its host's library, so the release job collects the other
  platforms' libraries from CI artifacts.
- **Android:** plain CMake tasks feed AGP's `jniLibs`. AGP's `externalNativeBuild` isn't used,
  so configuring the build never needs an SDK.
- **Web:** the wasm files can't ride in a klib (webpack never sees klib resources), so
  `:web-runtime` jars them and the `io.github.erkko68.filament` Gradle plugin (`gradle-plugin/`)
  unpacks that jar into the app's resources, as Compose does with skiko. Tests stage them into
  Karma's resources.

## Code generation

The generator turns headers into committed sources. Only `generateBindings` runs during a normal
build, and it reads the committed manifest, so a normal build never needs clang.

```mermaid
flowchart LR
    H["include/ + c/api-headers.txt"] -->|"generateCApi (clang)"| G["c/&lt;module&gt;/generated<br/>c/api-manifest.json"]
    M["c/&lt;module&gt;/manual"] --> G
    G -->|"generateKotlinExternals"| K["kotlin/*/capi externals"]
    G -->|"generateBindings<br/>(every native build)"| B["JNI forwarders<br/>wasm export tables"]

    classDef committed fill:#e8f5e9,stroke:#2e7d32
    class G,K committed
```

Green = committed. Run `generateCApi` and `generateKotlinExternals` by hand after changing
`api-headers.txt`, a manual header or `filaVersion`. See [The Generated C API](c-api.md).

## Tests

- `FILAMENT_TEST_GPU` decides whether tests that need a real backend run. Gradle sets it per host
  in `filament-kmp-module`, since the forked JVM and the iOS simulator don't inherit the host's
  environment. Override it with `-PfilamentTestGpu=true|false`.
- iOS tests run in a booted simulator (`standalone = false`). `scripts/run-tests.sh` boots it.
- js/wasmJs test tasks check that the reported test count matches the number of `@Test`s in the
  sources. Karma can drop a crashed suite and still exit successfully.

See [Testing strategy](testing/strategy.md).

## CI and release

```mermaid
flowchart TB
    PR["push / PR"] --> CH["changes<br/>path filter → platforms"]
    CH --> JVM["jvm ×5 hosts<br/>build · apiCheck · tests · checkOsFloor · sample"]
    CH --> WR["web-runtime<br/>:web:cmakeBuild"]
    WR -->|"wasm-runtime artifact<br/>FILA_WASM_PREBUILT"| JS["js"]
    WR --> WASM["wasmJs"]
    CH --> IOSJ["ios<br/>simulator tests · sample"]
    CH --> ANDJ["android<br/>emulator tests · sample"]
    JVM & JS & WASM & IOSJ & ANDJ --> GATE["ci-gate<br/>(required check)"]

    TAG["tag push"] --> BN["build-natives ×5<br/>:desktop:cmakeBuild"]
    BN -->|"c-* artifacts"| PUBJ["publish (macOS)<br/>Maven Central · GitHub release · docs"]
```

Each CI job sets up and builds the native library once, then runs build, tests and the sample in
the same job. The samples are a composite build of this repo, so they reuse those outputs. The
`setup-filament-libs` action caches prebuilts per target group. The `wasm` source build takes
about 50 minutes uncached. More in [`.github/workflows/README.md`](../../.github/workflows/README.md).

## Common commands

| Command | Does |
| :--- | :--- |
| `./gradlew prebuilts` | Fetch every downloadable target's libraries + headers |
| `./gradlew :prebuilts_wasm` | Build a source-only target (slow) |
| `./gradlew :desktop:cmakeBuild` | Build the host's `libfilament-c` |
| `./gradlew jvmTest` | Desktop tests (builds the above first) |
| `scripts/run-tests.sh` | Every platform's tests this host can run |
| `./gradlew generateCApi generateKotlinExternals` | Regenerate the C API and Kotlin externals |
| `./gradlew apiDump` | Accept a deliberate public API change |
| `./gradlew dokkaGenerate` | API docs → `build/dokka/html` |

| Property | Effect |
| :--- | :--- |
| `-Pfilament.debug=true` | Build the C API in Debug (Filament stays Release) |
| `-PfilamentTestGpu=true\|false` | Force real-backend tests on/off |
| `-PiosSimulatorDevice="<name>"` | Simulator for iOS tests (default: iPhone 17) |
| `-PcArtifactsDir=<dir>` | Other platforms' desktop libraries, for publishing |
| `FILA_WASM_PREBUILT=<dir>` (env) | Use an already-built wasm runtime instead of running Emscripten |
| `-PcomposeMetrics` | Compose stability reports for `filament-compose` |
