# Changelog

All notable changes to this project are documented here.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
What a release may break: [Versioning & Stability](docs/guide/versioning.md).

Each entry is one line; click the version link at the bottom for the full diff.

## [Unreleased]

## [0.12.1] — 2026-12-23

### Added
- **`io.github.erkko68.filament` Gradle plugin**: applied to a web app, it serves `filament-kmp.{js,wasm}` (and `filamat-kmp.*` when the app depends on `filamat`) from the new `web-runtime` artifact, so no downloads (delete the old copies from your resources); see [Getting Started → Web](docs/guide/getting-started.md#web--wasm). Apps without the plugin can keep using the files on each GitHub release.
- **`FilamentApp(configure = …)`** (`filament-compose`): forwards `ComposeViewportConfiguration` to `ComposeViewport`, e.g. `isA11YEnabled` or `fontFallbackUrl`. Suggested by [@cloudigits](https://github.com/cloudigits) in [#265](https://github.com/Erkko68/filament-kmp/discussions/265).

### Changed
- **The web runtime adds its own `<script>` tags** (`filament`, `filamat`): `index.html` needs only the app script; existing tags keep working.
- **`filament-compose` no longer depends on `filamat`** (source-breaking): add `io.github.erkko68.filament:filamat` yourself if you use `MaterialBuilder`.

## [0.12.0] — 2026-12-15

Filament 1.82.0.

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 81 → 82. Any `.filamat` you ship must be rebuilt with 1.82.0's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **`Renderer.skipFrame(hint = …)`** (`filament`): `SkipFrameHint` (`IDLE`, `SPURIOUS`, `DISPLAY_STUFFED`, `RECLAIM_MEMORY`) tells Filament why a frame is skipped; the default `IDLE` keeps the old behaviour.

### Changed
- **Filament 1.82.0** upstream; `MATERIAL_VERSION` is now 82, so recompile every `.filamat` with matc 1.82.0. Vulkan materials are about 15% smaller.
- **Desktop Compose skips frames as `DISPLAY_STUFFED`** (`filament-compose`) while readbacks are in flight, keeping transient caches warm.

## [0.11.2] — 2026-12-10

Filament 1.81.2.

### Added
- **`Engine.gc()`** (`filament`): reclaims destroyed entities; call it in loops that only use `renderStandaloneView`.
- **`View.isTighterShadowCasterCullingEnabled`** (`filament`): tighter directional shadow-caster culling, off by default.
- **`TemporalAntiAliasingOptions.JitterPattern.HALTON_23_SCALED`** (`filament`): Halton 2,3 scaled by upscaling².

### Changed
- **Built with Kotlin 2.5.0.**
- **Built-in `StandardMaterial`s recompiled** with 1.81.2's `matc`; `MATERIAL_VERSION` is still 81, so your `.filamat` files keep working.

### Fixed
- **Vulkan crash on 32-bit ARM** (`filament`, Android `armeabi-v7a`): SIGBUS creating descriptor-set layouts, fixed upstream in 1.81.1.
- **`AssetLoader.destroyAsset` frees instance roots' transforms right away** (`gltfio`) instead of waiting for engine GC (upstream #10852).
- **No compiler warnings under Kotlin 2.5** (build): opt-ins scoped to the targets that define them.

## [0.11.1] — 2026-12-03

### Changed
- **Compose Multiplatform 1.13.0** (`filament-compose`): desktop GPU-to-GPU frame sharing follows skiko 0.156's internals; on Android it needs `compileSdk` 37.1 (the other modules stay on 37).
- **Shorter README** (docs): versioning, stability and API shape move to [docs/guide/versioning.md](docs/guide/versioning.md).

## [0.11.0] — 2026-11-23

Filament 1.81.0.

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 80 → 81. Any `.filamat` you ship must be rebuilt with 1.81.0's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **16-bit normalized `Texture.InternalFormat`s** (`filament`): `R16`, `RG16`, `RGB16`, `RGBA16` and their `_SNORM` variants, new in Filament 1.81.0.
- **`MaterialKey` iridescence, anisotropy and diffuse transmission fields** (`gltfio`), for the glTF extensions Filament 1.81.0 now supports.

### Changed
- **Filament 1.81.0** upstream; `MATERIAL_VERSION` is now 81, so recompile every `.filamat` with matc 1.81.0.

## [0.10.1] — 2026-11-22

Desktop natives load on older systems again: 0.7.0–0.10.0 needed macOS 26, and 0.10.0's Linux x64 natives needed glibc 2.43.

### Fixed
- **Desktop loads a `libfilament-c` shipped on `java.library.path` first**, before extracting the JAR's; sandboxed macOS apps load no library written at run time.
- **`rememberRenderTargetTexture` recycles destroyed entities** (`filament-compose`): it never ran Filament's end-of-frame GC, so a scene rebuilding meshes ran the process out of entities.
- **Linux natives load on glibc 2.38 again** (`desktop`): 0.10.0's were built on a runner that made them need glibc 2.43; Linux natives are now built on Ubuntu 24.04.
- **macOS natives load on macOS 11 again** (`desktop`): 0.7.0–0.10.0's needed macOS 26, the build runner's own version; CI now checks every desktop native's minimum OS.
- **No flip at the top or bottom of an orbit** (`filament-compose`): above ~88° the view snapped upside down and stopped turning.

## [0.10.0] — 2026-11-12

Filament 1.80.1, and `filament-compose` screens load with far less UI stall: textures and HDR environments decode off the main thread.

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 79 → 80. Any `.filamat` you ship must be rebuilt with 1.80.1's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **Samples**: a new Particles sample (instancing and a float data texture); the app opens straight into a scene and switches samples from a side menu.
- **`View.motionVectorsOptions`** (`filament`): a motion vectors pass TAA uses to reproject moving objects, cutting ghosting; off by default.
- **`UserVariantFilterBit.MOTION_VECTORS`** (`filament`): filters the new motion vectors variants; `ALL` is now `0x1FF`.
- **`MaterialKey` retroreflection fields** (`gltfio`) and **`MaterialBuilder.isDefaultMaterial`** (`filamat`), new in Filament 1.80.1.
- **`AnimationState.isFinished`** (`filament-compose`): true once a `loop = false` clip has played to its end, to return to another clip.

### Changed
- **Filament 1.80.1** upstream; `MATERIAL_VERSION` is now 80, so recompile every `.filamat` with matc 1.80.1.
- **Loading a screen stalls the UI far less** (`filament-compose`, except on web): a model, material, four textures and an HDR environment landing together went from 122 ms to 24 ms on desktop.
- **`rememberTexture` and `rememberHdrEnvironment` decode off the main thread, in parallel** (`filament-compose`, except on web): a 4K PNG stalls the UI for under 1 ms instead of 170 ms, and on desktop and iOS four 2K textures are ready three times sooner.
- **Upstream Filament is a `filament` submodule** (build): reference only, the build doesn't use it. `upgrade-diff.sh` reads it, reports toolchain pin changes, and drops the private clone, `--summary`, `--output` and the Android Java diff.

### Fixed
- **Upright on OpenGL** (`filament-compose`): `capture()` came back upside down on web and Android, and so did a desktop `FilamentView` on OpenGL.
- **`rememberHdrEnvironment` no longer blocks until the backend has finished the prefilter** (`filament-compose`): the first load stalled the UI for 1.4 s on an Android emulator, now one frame or less.
- **`AnimationState.seek` right after a new `animationIndex` seeks the new clip** (`filament-compose`): it was reset to 0 on the next frame; `isTransitioning` also clears when the index goes null mid-fade.
- **`AnimationTrack.isFinished` works at a negative `speed`** (`filament-compose`): a one-shot playing backwards finishes at its start.
- **A flight camera stops when its view loses keyboard focus** (`filament-compose`): a key held at that moment kept the camera flying.
- **A `CameraState` swapped into a laid-out `FilamentView` gets its aspect and size at once** (`filament-compose`): it rendered stretched, and `worldToScreen` returned null, until the next resize.
- **`FilamentEffect` re-runs when its scene's engine changes** (`filament-compose`), and a `FilamentViewState` passed to two views fails with a clear error instead of going null under the one still on screen.
- **`close()`/`destroy()` is safe to call twice** on every `AutoCloseable` wrapper (`ToneMapper`, `Ktx2Reader`, `IBLPrefilterContext`, `Manipulator`, …); a second call used to free the native object again.
- **Narrowing the desktop runtime to one platform works on ARM64** (`filament-jni-desktop`): the `OperatingSystemFamily` + `MachineArchitecture` attributes were ignored on macOS, Linux and Windows ARM64. Depending on a `filament-jni-runtime-*` jar directly never narrowed anything; those jars no longer pull the loader.

## [0.9.0] — 2026-10-23

The `filament-compose` API now covers the common model-viewer path: camera moves, taps that reach the object they hit, screen-anchored labels, capture, material variants and built-in lighting. It is mostly complete from here on and changes only in small, focused steps; see [What may change](docs/guide/versioning.md#what-may-change). Feedback is still very welcome in the [API feedback discussion](https://github.com/Erkko68/filament-kmp/discussions/204).

Upgrading from 0.8? See the [migration guide](docs/migration/from-0.8.md).

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 78 → 79. Any `.filamat` you ship must be rebuilt with 1.79.0's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **New samples**: Labels (`anchorTo`), Camera Tour (`animateTo` along `CameraPath` routes) and Capture (`capture()` over a shadow-catcher ground); Primitives switches the ambient presets and the sun's shadows, Animation shows `progress`, Duck uses `fitToSize` and Picking uses `onTap`.
- **`onTap` on `GltfInstance`, the primitives and `Group`** (`filament-compose`): a tap on a `FilamentView` reaches the object it hits, with the world point it hit, without mapping entities by hand.
- **`GltfAsset.center` and `radius`** (`filament-compose`): the model's bounds, for `CameraState.fitting` on a model kept at its own size.
- **`GltfAsset.progress`** (`filament-compose`): how much of the asset's GPU upload is done, for a loading indicator; reaches 1 with `isReady`.
- **`rememberShadowCatcherMaterialInstance`** (`filament-compose`): a built-in material that shows only the directional-light shadows falling on it, for a ground under a floating model.
- **`GltfInstance(materialVariant = …)`** (`filament-compose`): draws a `KHR_materials_variants` variant by name, listed in `GltfAsset.materialVariants`.
- **`GltfInstance(fitToSize = …)`** (`filament-compose`): scales a model so its largest side is that many units and centres it on `position`, for models of unknown size.
- **Built-in ambient presets on `SphericalHarmonics`** (`filament-compose`): `NeutralStudio`, `CoolStudio`, `Daylight`, `Sunset`, `Warm`, for `IndirectLight(irradiance = …)` without an environment file; `IndirectLight`'s `reflections` now defaults to null.
- **`CameraState.worldToScreen` and `Modifier.anchorTo`** (`filament-compose`): where a 3D point appears in the view, and Compose UI pinned there (labels, hotspots).
- **`Exposure.Sunny`/`Overcast`/`Indoor` and `LightIntensity.Sun`/`HouseholdBulb`** (`filament-compose`): reference values for matching lights to the camera exposure.
- **`FilamentViewState.capture()`** (`filament-compose`): the view as an `ImageBitmap`, for saving or sharing; a paused view renders until it's in.
- **Camera moves** (`filament-compose`): `CameraState.viewpoint`, `fitting` and `animateTo`, with `Viewpoint`, `CameraTransitions` timings and `CameraPath` routes; a gesture stops a running move.
- **`Manipulator.Builder.raycastCallback`** (`filament-utils`): grab-and-pan raycasts the scene; a miss falls back to the ground plane.
- **`ColorGrading.Builder.exportLut`** (`filament`): a copy of the 3D LUT `build` generates.
- **`RenderableManager.Builder.boneIndicesAndWeights(primitiveIndex, List<FloatArray>)`** (`filament`): any number of bone pairs per vertex.
- **`AssetConfiguration.defaultNodeName`** (`gltfio`): the name anonymous nodes are found by.
- **`TemporalAntiAliasingOptions` motion-adaptive history and depth disocclusion** (`filament`): `motionAdaptiveHistory`, `motionDeltaThreshold`, `minBoxStrength`, `minAlphaStrength`, `skyDepthThreshold`, `motionHoldFrames`, `depthDisocclusion`, `disocclusionDepthThreshold`, `disocclusionHistoryNeighborhood` and `exactLanczosSupport`.
- **`Engine.Config.asynchronousFrameBudget`** (`filament`): nanoseconds of queued asynchronous operations each frame runs under `AMORTIZATION` (default 2 ms).
- **`IndexBuffer.MAX_INDEX_COUNT`** (`filament`): the most indices an `IndexBuffer` holds (2^26 - 1).

### Changed
- **Filament 1.79.0** upstream; `MATERIAL_VERSION` is now 79, so recompile every `.filamat` with matc 1.79.0.
- **`TemporalAntiAliasingOptions.varianceGamma` defaults to 0.7** (`filament`, behavior-breaking), following Filament; it was 1.0, and its range is now [0.6, 1.25].
- **The `filament-compose` API is mostly complete** (release): it changes, in small focused steps, for real pain points or badly designed areas; see [What may change](docs/guide/versioning.md#what-may-change).
- **Scope and controller interfaces are sealed** (`filament-compose`): `FilamentSceneScope`, `EntityScope`, `FilamentEffectScope`, `GltfInstanceScope` and `CameraController` are implemented only by the library.
- **Camera controllers work on `CameraState`** (`filament-compose`, **source-breaking**): bookmarks give way to `Viewpoint`s, and map's extent and flight's start-angle parameters come from the state. See the [migration guide](docs/migration/from-0.8.md).
- **The map controller starts from the `CameraState` pose** (`filament-compose`, behavior-breaking): it no longer puts the camera top-down by itself; set `initialEye` above the target and `initialUp` to -Z.
- **`rememberTexturedMaterialInstance` takes a nullable `Texture`** (`filament-compose`) and returns null until it loads, so it chains off `rememberTexture` without `?.let`.

### Removed
- **`TransformManager.openLocalTransformTransaction` and `commitLocalTransformTransaction`** (`filament`): deprecated no-ops in Filament 1.79.0; delete the calls.

### Fixed
- **Hiding a `Group` turns off its lights** (`filament-compose`), as it already hid its renderables.
- **Camera writes stick under a controller** (`filament-compose`): a gesture carries on from a pose the app set instead of snapping back, and the orbit `target` is its pivot.
- **Orbit zoom stops at the near plane** (`filament-compose`) instead of flying through the target and turning the camera round.
- **Pans follow the pointer at the camera's field of view** (`filament-compose`), and an orthographic map zooms by scaling its extents.
- **Orbit, map and flight camera gestures start past the touch slop** (`filament-compose`): a finger tap no longer nudges the camera or swallows the tap.
- **KDoc examples** (`filament-compose`): `rememberGltfAsset` waits for `isReady` before hiding a spinner, and `rememberAnimationNames` no longer seeds an index from a not-yet-loaded asset.
- **`LensShift` KDoc** (`filament-compose`): a shift of 1 moves the image by a full viewport width/height, as Filament's `Camera::setShift` defines, not half.
- **`filament-compose-jvm` no longer pulls the macOS arm64 Skiko runtime** onto every desktop consumer; apps add `compose.desktop.currentOs` themselves, as Compose Desktop apps already do.
- **Arrays shorter than Filament reads or writes now throw `IllegalArgumentException`** instead of an out-of-bounds native access (matrices, vectors, `out` arrays, counted uploads, mesh builders, custom LUTs).
- **`TargetApi.WEBGPU` no longer ends the JVM on Linux** (`filamat`): the desktop library now links Dawn, whose Tint upstream's Linux filamat calls for WGSL.
- **`MaterialProvider.materials` and `AssetLoader.materials` no longer abort** (`gltfio`): they wrapped the ubershader cache's not-yet-compiled (null) slots; they now list only compiled materials.

## [0.8.0] — 2026-10-14

The skybox and environment were the only parts of the Compose API that needed hoisted state nothing ever wrote back, so they now follow the same rules as everything else. Feedback on the API is very welcome, even a short "this works for me", in the [API feedback discussion](https://github.com/Erkko68/filament-kmp/discussions/204).

Upgrading from 0.7? See the [migration guide](docs/migration/from-0.7.md).

### Added
- **`rememberRenderTargetTexture(shadows = …)`** (`filament-compose`): the off-screen view takes a shadow technique, as `FilamentView` does.
- **`NativeSurface(canvas)` on the JVM** (`filament`): render straight into a `java.awt.Canvas` in an AWT or Swing window on macOS, Linux and Windows, without `filament-compose`.
- **`RenderableManager.setInstanceCount`** (`filament`): change how many instances a renderable draws; 0 skips it in every pass.

### Changed
- **Filament 1.78.0** upstream; `MATERIAL_VERSION` is now 78, so recompile every `.filamat` with matc 1.78.0, and `TransformManager` instances no longer survive a frame.
- **The skybox and environment are scene content** (`filament-compose`): `Skybox`, `IndirectLight` and `Environment` composables replace the `skyboxState`/`indirectLightState` parameters, `SkyboxState`, `IndirectLightState` and `SkyboxSource`.
- **Environment loaders take the engine from the scene** (`filament-compose`): `rememberKTXEnvironment`/`rememberHDREnvironment`, renamed `rememberKtxEnvironment`/`rememberHdrEnvironment`, no longer need a hoisted engine, and intensity moved to `Environment(…, intensity = )`.
- **`GltfInstance` takes one animation input** (`filament-compose`): `animationIndex`/`animationTime` are gone; pass an `AnimationState`, paused plus `seek` to hold a pose, or drive the `Animator` from `onUpdate`.

### Fixed
- **An `AnimationState` shared between `GltfInstance`s plays at normal speed** (`filament-compose`): each instance used to advance the clock, so two played at double speed; they now play in step.
- **`AnimationState.seek` moves the clock** (`filament-compose`): the next frame used to put it back where it was.
- **iOS crash when a `FilamentView`/`FilamentSceneView` leaves the composition** (`filament-compose`): the surface's `UIView` could lay out after its `View` was destroyed and set the viewport on a null handle (`EXC_BAD_ACCESS`); it now stops touching Filament once it is disposed. Reported ([#197](https://github.com/Erkko68/filament-kmp/issues/197)) and fixed ([#198](https://github.com/Erkko68/filament-kmp/pull/198)) by [@mikepenz](https://github.com/mikepenz).
- **Web crash with more than one engine on a page** (`filament`): a second `Engine` — two views with their own engines, or one screen replacing another — rendered on the wrong WebGL context and aborted with "OpenGL program … failed to link or compile".
- **iOS crash when `GltfInstance` logs a warning** (`filament-compose`): a second `GltfInstance` of an asset that can create no more instances crashed the app instead of rendering nothing.

## [0.7.3] — 2026-10-10

### Changed
- **Filament 1.77.3** upstream; no API changes, and `MATERIAL_VERSION` is unchanged, so `.filamat` files keep working.
- **`SwapChain.setFrameRate` and `isFrameRateChangeSupported` are marked `@PlatformGap` off Android**: only Android surfaces can switch the display frame rate.

### Fixed
- **Linux desktop no longer needs `libc++` installed**: `libfilament-c.so` links it statically, so it loads on stock distributions.
- **`Quaternion` `greaterThan` compared `x` against `y`** (`filament-utils`): it now compares component by component.
- **A `GltfInstance` on the asset's own instance gives it back when it leaves** (`filament-compose`): the next `GltfInstance` can take it where `createInstance` is unavailable.

## [0.7.2] — 2026-10-06

### Added
- **`rememberRenderTargetTexture(renderingEnabled = …)`** (`filament-compose`): `false` stops redrawing the texture once the current scene is in it, as on `FilamentView`.

### Fixed
- **Still scenes stop redrawing every frame** (`filament-compose`): `GltfInstance`, lights and `CameraNode` run a frame loop only when they have per-frame work. From [@kdroidFilter](https://github.com/kdroidFilter)'s fork.
- **glTF models without bounds no longer blink while rotating** (`filament-compose`): `GltfInstance` rebuilds the infinite bounding boxes gltfio leaves. From [@kdroidFilter](https://github.com/kdroidFilter)'s fork.
- **Picking the top row of a view no longer aborts the app** (`filament-compose`): `FilamentViewState.pick` was one row off, and now ignores pixels outside the viewport.
- **`rememberGltfAsset` reports resources it can't load** (`filament-compose`): a `.gltf` referencing a missing buffer or image calls `onError` and stays null, instead of entering the scene incomplete.
- **Animating `IndirectLightState.intensity`/`rotation` no longer rebuilds the `IndirectLight` every frame** (`filament-compose`).
- **Android waits for the swap chain to be destroyed before its `Surface` is released** (`filament-compose`), as Filament requires in `surfaceDestroyed`.
- **A view given another engine no longer crashes** (`filament-compose`): its surface is rebuilt on the new engine.
- **Web views render at the display's resolution, not `devicePixelRatio` times it** (`filament-compose`): a HiDPI screen rendered 4× or more the pixels shown, and `pick` coordinates were off by that factor.
- **Positioned lights sit where `position` says, not twice as far** (`filament-compose`, behavior-breaking): `PointLight`/`SpotLight`/`FocusedSpotLight` applied it both to the light and to its transform.
- **Lights in a rotated `Group` turn with it once, not twice** (`filament-compose`, behavior-breaking), and `followGroupRotation = false` now does pin the aim in world space.
- **Reloading or removing an environment no longer draws a frame with destroyed textures** (`filament-compose`): the scene's `IndirectLight` and `Skybox` keep the textures of `rememberKTXEnvironment`/`rememberHDREnvironment` alive until they let go of them.
- **Animating a color `SkyboxState.source` no longer rebuilds the `Skybox` every frame** (`filament-compose`).
- **`FilamentViewState.pick` is answered on a paused view** (`filament-compose`): with `renderingEnabled = false` nothing rendered, so the result never came; the view now renders until it does.
- **Picking stays accurate while a desktop view is being resized** (`filament-compose`): `pick` takes layout pixels, which the debounced surface doesn't match until it catches up.
- **A `FilamentView` handed another scene lets go of the old one** (`filament-compose`): the view kept the first scene alive until it left the composition itself.
- **`GltfInstance`'s `castShadows`/`receiveShadows` go back to the asset's flags when set to null again** (`filament-compose`), instead of keeping the last override.
- **Web views scrolled out of sight no longer grow the engine's canvas to reach them** (`filament-compose`): it spans only what is on screen, and hidden views aren't rendered.
- **Changing a post-processing option no longer re-bakes the view's `ColorGrading`** (`filament-compose`): only a new `colorGrade` does.
- **Content moved out of a `Group` leaves it** (`filament-compose`): a node moved with `movableContentOf` stayed under the old group's transform.
- **`Mesh` and the primitives change `castShadows`/`receiveShadows` in place** (`filament-compose`), instead of rebuilding the entity and running `onCreate` again.
- **A cross-fade cut to `crossFadeDuration = 0` while paused no longer poses the model with NaNs** (`filament-compose`).
- **Overlapping web views each show their own scene** (`filament-compose`): where two overlapped, the one drawn first showed the other's pixels.
- **A paused view shows its scene before it stops** (`filament-compose`): with `renderingEnabled = false` a view that started paused, was resized, or had its surface rebuilt stayed blank or stale. Based on [@kdroidFilter](https://github.com/kdroidFilter)'s fork.

## [0.7.1] — 2026-10-03

### Changed
- **Filament 1.77.2** upstream; `MATERIAL_VERSION` is unchanged, so `.filamat` files keep working.
- **`entities` is now `allEntities`** on `RenderableManager`, `LightManager` and `TransformManager`, following C++'s `getAllEntities()`.

### Added
- **`RenderableManager.setGeometryAt` without `offset`/`count`**: draws the whole buffer.
- **`Fence.WAIT_FOR_EVER`**, C++'s new name for `FENCE_WAIT_FOR_EVER`.
- **Constants and enum values the headers declare**: `SwapChain.CONFIG_*`, `Renderer.FrameInfo.INVALID`/`PENDING`, `VertexAttribute.MORPH_*`, `AttachmentPoint.COLOR0`.

## [0.7.0] — 2026-10-01

> [!WARNING]
> **Source-breaking release.** Follow the **[migration guide](docs/migration/from-0.6.0.md)**; it lists every API change, addition and fix.

### Changed
- **The API is generated from Filament's C++ headers**: every platform calls one `Fila*` C API, and the Kotlin API follows C++'s names, owners and defaults — see [The Generated C API](docs/internals/c-api.md).
- **Web runs on our own wasm runtime**: replace `filament.js`/`.wasm` with `filament-kmp.js`/`.wasm` from the GitHub release — see [Getting Started → Web](docs/guide/getting-started.md#web--wasm).
- **Android no longer uses upstream's AARs**: it runs on the same C API over JNI.
- **Improved CPU readback on Compose Desktop** (the default): each frame reads back through `Renderer` into its own Skia image.

### Added
- **Windows on ARM** desktop runtime (`filament-jni-runtime-windows-arm64`); desktop now needs only JDK 17.
- **Experimental GPU-to-GPU frame sharing on Compose Desktop** (macOS, Windows, Linux): opt in with `FilamentComposeDesktop.isGpuToGpuFrameSharingEnabled`.
- **`renderingEnabled` on `FilamentView` / `FilamentSceneView`**: `false` stops rendering and keeps the last frame.

### Fixed
- **Compose manages the Filament lifecycle correctly**: views work inside a `LazyColumn` and other subcompositions, and teardown no longer aborts the app. Reported by [@kdroidFilter](https://github.com/kdroidFilter) in [#166](https://github.com/Erkko68/filament-kmp/pull/166).
- **Filament panics log their reason** (message and native stack) on desktop and Android before aborting, instead of failing silently.

## [0.6.0] — 2026-09-25

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 76 → 77. Any `.filamat` you ship must be rebuilt with 1.77.1's `matc`; the built-in `StandardMaterial`s ship recompiled.

### Changed
- **Filament 1.77.1** upstream.

### Fixed
- **API docs didn't deploy on release** (0.5.0's never went live); the publish workflow now deploys and archives them.

### Migration from `0.5.0`

Rebuild your `.filamat` files with the 1.77.1 `matc`. No source changes.

## [0.5.0] — 2026-09-15

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 75 → 76. Any `.filamat` you ship must be rebuilt with 1.76.0's `matc`; the built-in `StandardMaterial`s ship recompiled.
>
> **Android needs `compileSdk = 37`** — Filament 1.76.0's AARs require it; `filament-compose` also needs AGP 9.1+. `minSdk` is unchanged.

### Added
- **Filament 1.76.0**: `Engine.Config.enableMultipleDirectionalLights` adds up to four extra (unshadowed) directional lights.
- **Web bindings for everything filament.js 1.76.0 exposes** (`filament`, `gltfio`): `Fence`, skinning/morphing buffers, `Renderer.readPixels`/`copyFrame`, a real `ResourceLoader` and more now reach the engine — see [Platform notes](docs/guide/platform-notes.md).
- **`AutoCloseable` on self-destroying types** (`filament`, `gltfio`, `filament-utils`): `Engine`, `Manipulator`, `ResourceLoader`, `MaterialProvider` and the IBL helpers work with `use { }`.
- **Missing option-struct fields** (`filament`): `ShadowOptions.polygonOffset*`/`penumbra*Scale`/`maxPenumbraRatio`/`maxSearchRadius`, the same pair on `SoftShadowOptions`, `DepthOfFieldOptions.cocAspectRatio`, three `Engine.Config` debug flags and `AmbientOcclusionOptions.Gtao`.
- **`KTX1Loader` options default to `Options()`** (`filament-utils`).
- **`check-common-api.sh` audits struct fields, per owning type** (build).
- **Versioned API docs**: a version dropdown; older releases stay under `/api/older/<version>`.

### Changed
- **Idiomatic-Kotlin API sweep** (`filament`, `filamat`, `gltfio`, `filament-utils`, **source-breaking**): zero-arg getters are properties, accessor names are symmetric, output buffers are `out: T? = null`, gltfio returns `List` — see the migration table.
- **Native handles are no longer public** (**source-breaking**): use the per-platform `@InternalFilamentApi X.nativeObject`.
- **`MaterialKey` is a data class with `alphaMode: AlphaMode`** (`gltfio`, **source-breaking**); `constrainMaterial` is an extension.
- **`Viewport` is a data class and `Box` has value semantics** (`filament`): safe to hold in Compose state.
- **`SwapChain` frame callbacks accept `null`** to clear them (`filament`).
- **`Filamat.shutdown()` replaces `MaterialBuilder.shutdown()`** (`filamat`).
- **`Manipulator.Fov` is `typealias Fov = Camera.Fov`** (`filament-utils`).
- **Compose Multiplatform 1.12.0** (`filament-compose`): consumers resolve Compose 1.12.0 transitively.
- **`enum.entries` replaces `values()`** internally, dropping an array allocation per enum-property read.

### Fixed
- **`SwapChain` frame callbacks**: leaked past `destroySwapChain` (JVM/iOS), froze presentation on Metal, and could not be detached.
- **Exceptions thrown from Filament callbacks killed the process** (JVM/iOS); they now surface as uncaught exceptions.
- **`Engine.config` reported defaults on JVM/iOS**, and web ignored `Engine.Builder.config()` entirely.
- **`Filamat.init()` was a no-op on iOS**, so every material build returned an invalid package.
- **Sampler/subpass entries in `Material.parameters` reported the wrong type** on JVM/iOS.
- **Web**: `Engine.destroy` leaked its canvas and WebGL context; most texture formats fell back to `RGBA8`; `FrameRateOptions` defaults differed from other platforms.
- **Android**: `DepthOfFieldOptions.cocAspectRatio` now reaches the engine, option structs no longer expose the upstream object, and transparent views no longer leak their `Surface` (`filament-compose`).
- **JVM off-heap upload/readback buffers** were only byte-aligned.
- **`View.FogOptions.densityMap` removed** (**source-breaking**): it was never a Filament field and did nothing.

### Migration from `0.4.0`

Rebuild your `.filamat` files, bump Android `compileSdk` to 37 and, with `filament-compose`, AGP to 9.1+. `filament-compose` users need nothing else; direct binding users get mechanical renames:

| Old | New |
|---|---|
| `material.getName()`, `asset.getRoot()`, any zero-arg `getX()`/`isX()` | `material.name`, `asset.root` — properties |
| `engine.setActiveFeatureLevel(l)` / `engine.paused` / `engine.getSteadyClockTimeNano()` | `engine.activeFeatureLevel = l` / `engine.isPaused` / `engine.steadyClockTimeNano` |
| `rm.setCulling(i, b)` / `rm.getFogEnabled(i)` | `rm.setCullingEnabled(i, b)` / `rm.isFogEnabled(i)` |
| `rm.setCastShadows(i, b)` / `rm.setReceiveShadows(i, b)` | `rm.setShadowCaster(i, b)` / `rm.setShadowReceiver(i, b)` |
| `tm.getTransform(i, null)`, `lm.getDirection(i, FloatArray(3))` | `tm.getTransform(i)`, `lm.getDirection(i)` — pass `out = buf` to reuse a buffer |
| `Renderer.MIRROR_FRAME_FLAG_COMMIT` (…`_CLEAR`, …`_SET_PRESENTATION_TIME`) | `Renderer.MirrorFrameFlag.COMMIT` (`CLEAR`, `SET_PRESENTATION_TIME`) |
| `MaterialKey().apply { alphaMode = 1 }` / `provider.needsDummyData(0)` | `MaterialKey(alphaMode = AlphaMode.MASK)` / `provider.needsDummyData(VertexAttribute.POSITION)` |
| `asset.materialVariantNames[i]` as `Array` | a read-only `List` — same indexing, use `.toTypedArray()` where an array is required |
| `MaterialBuilder.shutdown()` | `Filamat.shutdown()` |
| `Manipulator.Fov.VERTICAL` | `Camera.Fov.VERTICAL` (or `Fov.VERTICAL`) |
| `x.nativeHandle` (get/set) | read-only `x.nativeObject`, opt-in `@InternalFilamentApi` |
| `FogOptions.densityMap` | removed — it never did anything |

## [0.4.0] — 2026-08-19

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 74 → 75. Any `.filamat` you ship must be rebuilt with 1.75.0's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **Filament 1.75.0**: engine upgraded. Newly bound: `EntityManager.advanceEpoch()`/`getMaxEntityCount()`, `AssetLoader.gc()`.
- **`LensShift` / `LensScaling`** (`filament-compose`): typed replacements for the raw `Float2` on `CameraState.shift`/`scaling`; both convert to and from `Float2`.
- **`Color.toLinearColor()`** (`filament-compose`): Compose UI `Color` → scene `LinearColor`, applying the sRGB→linear transfer.
- **Transparent views** (`filament-compose`): `FilamentView`/`FilamentSceneView` take `transparent = true` to render over the Compose UI behind them — see [Transparency](docs/compose/integration-strategies.md#transparency) and the new `Transparency (GLB)` sample.
- **WebGL context attributes** (`web`): `EngineCreateOptions` declares `alpha`, `antialias`, `depth`, `majorVersion`, `minorVersion`, forwarded to `getContext("webgl2", …)`; `Engine.create` always requests `alpha: true`.

### Changed
- **Geometry parameters precede the transform on every primitive** (`filament-compose`, **source-breaking** for positional callers): `Cube`/`Sphere`/`Cylinder`/`Plane`/`Mesh` all read material → shape → transform → flags → `onCreate`; `Mesh.boundingBox` joins the geometry, and `GltfInstance` moves `visible` ahead of the shadow flags.
- **`ShadowConfig.bulbRadius` defaults to automatic** (`filament-compose`, behaviour-changing): `-1f` lets Filament derive it per light type (1.0 directional, 0.06 spot, sun angular radius × halo) instead of the hardcoded `0.02f`. PCSS-only as of 1.75.
- **Required parameters lead every Compose signature** (`filament-compose`, **source-breaking** for positional callers): `FilamentSceneView(engine, environment, modifier, …)` and `rememberKTX`/`rememberHDREnvironment(engine, …)`; `modifier` keeps its slot as the first optional.
- **`engine` is required on `rememberKTXEnvironment`/`rememberHDREnvironment`** (`filament-compose`): both run outside `rememberFilamentScene { }`, so the `LocalFilamentEngine` default could only ever throw.
- **Actionable error when no engine is in scope** (`filament-compose`): the failure now throws from the call site naming both fixes, not from inside `compositionLocalOf`.
- **`LocalFilamentScene` is now internal** (`filament-compose`, **source-breaking**): use `FilamentEffect { }`, which hands you engine + scene and disposes what you add.
- **Composition locals split by whether they change** (`filament-compose`): engine/scene moved to `staticCompositionLocalOf`; `LocalParentEntity`/`LocalGroupVisible` stay dynamic.
- **`rememberRenderTargetTexture(postProcessing = …)` is no longer nullable** (`filament-compose`): defaults to `PostProcessing(enabled = false)`, matching `FilamentView`'s type.
- **`FrameInfo` annotated `@Immutable`** (`filament-compose`) for Compose stability tracking.

### Fixed
- **Conditional `DisposableEffect` in `rememberMaterialInstance`** (`filament-compose`): the disposal effect entered and left the composition as the material loaded; the null material short-circuits before it now.
- **Filament objects mutated during composition** (`filament-compose`): `FilamentView` and `rememberRenderTargetTexture` applied view wiring inside `remember { }`; both use a keyed `DisposableEffect` now.
- **Unkeyed `remember` on engine-owned objects** (`filament-compose`): `FilamentEffect`'s scope and the `Group`/`Light` entities are keyed on `engine`, so swapping engines no longer leaves them pointing at a destroyed one.
- **`CameraState` matrix scratch buffers** (`filament-compose`): `viewMatrix`/`projectionMatrix` reuse pre-allocated arrays instead of allocating per read.

### Migration from `0.3.1`

The API changes below break **positional** callers only.

| Old | New |
|---|---|
| `Cube(mat, position, rotation, scale, pivot, size, …)` | `Cube(mat, size, position, rotation, scale, pivot, …)` — shape leads the transform on `Cube`/`Sphere`/`Cylinder`/`Plane` |
| `Mesh(…, indices, position, rotation, scale, pivot, boundingBox, …)` | `Mesh(…, indices, boundingBox, position, rotation, scale, pivot, …)` |
| `GltfInstance(…, castShadows, receiveShadows, visible, …)` | `GltfInstance(…, visible, castShadows, receiveShadows, …)` |
| `ShadowConfig()` gave a 2 cm bulb | `ShadowConfig()` now means *automatic*; pass `bulbRadius = 0.02f` to keep the old look |
| `FilamentSceneView(modifier, …, environment)` / `rememberKTXEnvironment(…, engine = …)` | `FilamentSceneView(engine, environment, modifier, …)` / `rememberKTXEnvironment(engine, …)` |
| `rememberRenderTargetTexture(postProcessing = null)` | `rememberRenderTargetTexture(postProcessing = PostProcessing(enabled = false))` |
| `LocalFilamentScene.current` | now internal — use `FilamentEffect { }` |
| `Float2` on `CameraState.shift`/`scaling` | `LensShift` / `LensScaling` |

## [0.3.1] — 2026-08-14

### Added
- **Filament 1.74.1**: engine upgraded; embedded standard, test and sample `.filamat` recompiled.
- **`Renderer` APIs** (`filament`): bound `materialTime`, `setMaterialTimeEpoch` and `pauseRenderThread` on all 5 platforms.
- **Named axis directions** (`filament-compose`): `Direction.Up`/`Down`/`Left`/`Right`/`Forward`/`Back`/`Zero`, with `Forward` spelling out the −Z convention; `Rotation.lookTowards` defaults `up` to `Direction.Up`.
- **`Rotation.toRotationMatrix()`** (`filament-compose`): the column-major 3×3 that Filament's builders take.
- **Scene value-type test suite** (tests): `TypesTest` covers `Position`/`Direction`/`Scale`/`Rotation`/`Color` — operators, interop, edge cases, and the copy-not-alias property the Compose stability work rests on.

### Changed
- **`Color` renamed to `LinearColor`** (`filament-compose`, source-breaking): it collided with `androidx.compose.ui.graphics.Color`, and the two are *not* interchangeable. `Float3.toColor()` → `toLinearColor()`; construction from a Compose colour moves to `LinearColor.fromComposeColor(…)`. No deprecated alias.
- **`CameraState.viewMatrix`/`projectionMatrix` return `Mat4`** (`filament-compose`, source-breaking): were raw `FloatArray`/`DoubleArray`. The projection narrows from Filament's `double`s — go through the camera directly for full precision.
- **`rotation` takes a `Rotation`, not a `Quaternion`** (`filament-compose`, source-breaking): every transform composable takes the new immutable value type — `Quaternion` is a `data class` with `var` components, so Compose inferred it unstable. Build with `Rotation.axisAngle`/`euler`, compose with `*`, convert losslessly via `Rotation(quat)`/`toQuaternion()`.
- **`Rotation`'s hot operators no longer round-trip through `Quaternion`** (`filament-compose`): `*`, `inverse`, `normalized`, `axisAngle` and `nlerp` do their own float math — one allocation instead of four per call.
- **Compose stability audited end to end** (`filament-compose`): a `compose-stability.conf` marks Filament's opaque handles stable and `@Stable`/`@Immutable` annotate every state holder and value type. Unstable composable arguments dropped 108 → 36. Build with `-PcomposeMetrics` for the reports.
- **`IndirectLightState.rotation` takes a `Rotation`** (`filament-compose`, source-breaking): was a raw `FloatArray` whose identity equality forced a `toList()` copy as the effect key.

### Fixed
- **Compose UI colour interop ignored the sRGB transfer function** (`filament-compose`, behaviour-breaking): the 0.3.0 `Color(composeColor)` constructor copied gamma-encoded channels into linear space — sRGB 0.5 became 0.5 instead of 0.214. `LinearColor.fromComposeColor()` converts properly; drop any pre-darkening workaround.
- **`Rotation.fromTo` was wrong for non-unit inputs** (`filament-compose`): both inputs are normalized now — `fromTo((3,0,0), (0,5,0))` gave 172° for a 90° turn. `lookTowards` had the same flaw in its degenerate-basis check.
- **`Rotation.axisAngle` around a zero-length axis produced a NaN transform** (`filament-compose`): returns `Rotation.Identity` now.
- **`Rotation.inverse()` was only correct for unit-length rotations** (`filament-compose`): scales by 1/‖q‖² now; `Rotation * Direction` likewise no longer scales the vector.
- **`Rotation.nlerp` could take the long way round** (`filament-compose`): it now negates the end rotation across hemispheres, as `slerp` already did.
- **Right-click panning did nothing on desktop and web** ([#98](https://github.com/Erkko68/filament-kmp/issues/98)) (`filament-compose`): `awaitFirstDown` is primary-button-only on skiko, so the gesture never opened. Flight mouse-look was dead on right-drag for the same reason.
- **Vertical panning, orbiting and mouse-look were inverted** (`filament-compose`, behavior-breaking, all platforms): `Manipulator` reads bottom-left viewport coordinates and the gesture modifiers passed Compose's top-left `y` through. Also fixes the pinch-zoom centre and the scroll-wheel anchor. Pass a negative `panSpeedY`/`orbitSpeedY` for the classic inverted axis.
- **Flight camera speed is finally settable** (`filament-compose`, behavior-breaking): `rememberFlightCameraController` gains `initialMoveSpeed` and `speedSteps` (default 20, was 80) plus `adjustSpeed(steps)` — `maxMoveSpeed` alone did nothing until you scrolled. Scrolling up now speeds up.
- **`GltfInstance` boxed every morph weight on every recomposition** (`filament-compose`): the effect keyed on `morphWeights?.toList()`, allocating before the gate could skip anything. Compared with `contentEquals` against a remembered copy now. Adds `GltfInstanceLifecycleTest` and `GltfAssetLoadingTest`.
- **Documented `key()` for dynamic scene contents** (docs): without it, inserting or reordering destroys and rebuilds every entity after the change point — silently. See [Compose Integration](docs/compose/README.md#dynamic-scene-contents-use-key).
- **Morph weights below four targets did nothing on web** (`filament`): `setMorphWeights` bailed out under four weights, so every 1–3 target model was unanimated. Zero-padded now; a non-zero `offset` returns early rather than writing to slot 0. Four instance-side methods are marked `@PlatformGap` — see [Platform notes](docs/guide/platform-notes.md).
- **Unparseable glb bytes threw on `wasmJs` instead of returning null** (`gltfio`): `createAsset`/`createInstancedAsset` were declared non-null following upstream's `filament.d.ts`, but return null on parse failure. Kotlin/JS was unaffected.
- **`getAnimator()` before resource load handed back a broken `Animator`** (`gltfio`, behavior-breaking): gltfio returns `nullptr` until resources load. `jvm`/`native`/`web` throw `IllegalStateException` naming the fix; Android cannot check.
- **Flight start orientation was off by a factor of 57** (`filament-compose`, behavior-breaking): `startPitch`/`startYaw` are documented in degrees but were passed as radians. Drop any manual conversion.

## [0.3.0] — 2026-07-22

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 73 → 74. Any `.filamat` you ship must be rebuilt with 1.74.0's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **Filament 1.74.0**: engine upgraded; no public C++ API changes. The web prebuilt comes from our fork's `feat/webgl-bindings-coverage-1.74` branch pending the upstream PR.
- **Android-API parity sweep** (`filament`): bound every remaining public Filament Android API missing from common — GTAO selection, typed TAA options (`boxType`/`boxClipping`/`jitterPattern` are enums now, source-breaking if you set them), `View.gridSize`/`effectiveGridSize`, `Engine.hasUnrecoverableFailure`, `MaterialInstance.getConstant*`, `ColorGrading.Builder.customLut`, `RenderableManager.getEnabledAttributesAt`. `getConstant*` and `customLut` throw on web (`@PlatformGap`).
- **Transparent built-in material** (`filament-compose`): `StandardMaterial.Transparent` + `rememberTransparentColorMaterialInstance(color, alpha, …)` — pre-multiplied, two-pass, precompiled, works on every target.
- **`visible` on primitives, `GltfInstance` and `Group`** (`filament-compose`): a show/hide toggle that pulls renderables from the scene while keeping entities and state alive; on `Group` it hides the whole subtree.
- **`CameraState.focusDistance`** (`filament-compose`): the depth-of-field focal plane is settable — it was stuck at the native default.
- **Compose UI colour interop** (`filament-compose`): construct a scene `Color` from `androidx.compose.ui.graphics.Color` and back via `toComposeColor()`.
- **Shared `CameraController` interface** (`filament-compose`): orbit/map/flight controllers share `setViewport`/`resetToHome`/`saveBookmark`/`jumpToBookmark`, so generic UI can drive whichever is active.
- **`environment` overloads** (`filament-compose`): `rememberFilamentScene(engine, env) { … }` and `FilamentSceneView(engine, env, …)` take a loaded `Environment` in one argument.
- **`castShadows`/`receiveShadows` on `GltfInstance`** (`filament-compose`): nullable per-instance overrides (`null` keeps what the asset authored), closing the gap with the primitives.
- **Smarter upgrade tooling** (build): `check-common-api.sh` audits classes, nested types and enum constants, reads suppressions from an ignores file and exits non-zero on gaps; `upgrade-diff.sh` gained a HIGHLIGHTS section.

### Known issues
- Upstream regression (stock 1.74.0, all backends): a scene lit **only** by punctual lights panics in `renderView` under VSM/DPCF/PCSS — the requested variant collides with the reserved SSR variant. Use PCF for spot-only scenes.

### Changed
- **JVM surface readback is zero-copy** (`filament-compose`): `readPixels` writes straight into Skia-owned memory, dropping two full-frame CPU copies and an off-heap allocation per frame. The blit uses linear sampling and flips vertically on OpenGL, whose row order is bottom-up unlike Metal's.
- **Scene-state creators name their seeds `initial*`** (`filament-compose`, source-breaking for named args): these parameters seed initial composition only, per the `rememberPagerState` convention — mutate the returned object to change them later. Manipulator tuning params stay reactive and now restore the current pose on rebuild.
- **Material loading chains without unwrapping** (`filament-compose`, source-breaking): `rememberMaterialInstance` accepts `Material?` and returns `MaterialInstance?`, and every primitive accepts a nullable material — no more `?.let` scaffolding.
- **Picking takes Compose coordinates everywhere** (`filament-compose`, behavior-breaking if you flipped Y yourself): `FilamentViewState.pick` converts internally; remove manual `viewport.height - y`. Gesture modifiers also sync `Manipulator.setViewport` automatically.
- **`ColorGrade.toneMapping` is a value type** (`filament-compose`, source-breaking): `toneMapper: ToneMapper` → `toneMapping: ToneMapping` (sealed, structural equality); the native operator is built at apply time.
- **Lights follow group rotation by default** (`filament-compose`, behavior-breaking): `followGroupRotation = true`; pass `false` to pin world-space direction.
- **Assorted API cleanups** (`filament-compose`, source-breaking): `Light` uses `vararg keys` instead of `rebuildKey`; `rememberRenderTarget` → `rememberRenderTargetTexture`; `rememberEmissiveMaterialInstance` gained a default `intensity`; `CameraState` throws when attached to two views instead of racing.
- **Loader `engine` parameter moved last** (`filament-compose`, source-breaking for positional callers): every loader shares `(config…, key, onError, engine, load)`. Pass `engine` by name — positional-first now silently binds elsewhere.
- **All gesture modifiers are plain `Modifier` extensions** (`filament-compose`): `flightGestures` is no longer `@Composable`; its `FocusRequester` moved into the controller.
- **Camera controllers renamed `*CameraState` → `*CameraController`** (`filament-compose`, source-breaking): they *drive* a `CameraState` rather than being siblings of one.
- **`LightIntensity` value type replaces `intensity`/`intensityUnit`/`efficiency`** (`filament-compose`, source-breaking): one value — `LuminousPower(v)`, `Candela(v)` or `Watts(watts, efficiency)` — which also makes the Watts-only `efficiency` unrepresentable with other units.
- **Library warnings route to the platform log** (`filament-compose`): an internal per-platform sink (Logcat / `console.warn` / stderr / `NSLog`) replaces raw `println`.
- **`onCreate` callbacks are scope receivers everywhere** (`filament-compose`, source-breaking): primitives and `Group` take `EntityScope.() -> Unit` (entity + engine in scope), matching `GltfInstance`.
- **Boolean flags renamed to the `*Enabled` convention** (`filament-compose`, source-breaking): `Bloom.threshold` → `thresholdEnabled`, `enablePanning` → `panningEnabled`, `SkyboxSource.Color(rgb)` → `color`.
- **`rememberRenderTargetTexture` takes a full `PostProcessing?`** (`filament-compose`, source-breaking): replaces `postProcessingEnabled: Boolean`, so bloom and colour grading work off-screen. The deprecated `rememberRenderTarget` alias is gone.
- **`AnimationMixer.isPaused` is snapshot state** (`filament-compose`): reading it in composition subscribes.

### Fixed
- **`PostProcessing(renderQuality = null)` restores the native default** (`filament-compose`): it stuck at whatever a prior config set instead of returning to `HIGH`.
- **Flight camera no longer jumps on tuning changes** (`filament-compose`): it carries the current pose across a rebuild like orbit/map, instead of snapping to `startPitch`/`startYaw`.
- **`Mesh` no longer re-uploads geometry on every recomposition** (`filament-compose`): geometry is compared by array content, so identical inline `floatArrayOf(…)` arguments don't rebuild the buffers.
- **JVM surface readback thread-safety** (`filament-compose`): buffer bookkeeping is atomic and Skia images close only on the UI thread — a backend-thread callback could close the image mid-draw.
- **`PostProcessing()` no longer disables FXAA** (`filament-compose`): `antiAliasing = null` set AA to `NONE`; `null` now means "leave the native default".
- **Colour grading no longer re-bakes its LUT every recomposition** (`filament-compose`): `ToneMapper`'s identity equality made every `colorGrade` value unequal, forcing an expensive rebake per frame in animated scenes.
- **`GltfInstance` no longer silently aliases the primary instance** (`filament-compose`): when `createInstance` fails only the first instance falls back; a second renders nothing and warns.
- **Web TAA options no longer drop fields** (`filament`): the setter forwards all nine option fields instead of resetting them to defaults.
- **`downloadPrebuilts` works again on 1.73.0** (build): dropped the dead `macosX64` target — upstream stopped shipping mac x86_64 libs.

### Migration from `0.2.0`
`filament-compose` had an API-consistency sweep; most changes are mechanical renames. `filament`/`gltfio` gained bindings only.

| Old | New |
|---|---|
| `rememberOrbitCameraState`/`rememberMapCameraState`/`rememberFlightCameraState` and `OrbitCameraState`/`MapCameraState`/`FlightCameraState` | `remember*CameraController` and `*CameraController` |
| `intensity = 100_000f` (light) | `intensity = LightIntensity.LuminousPower(100_000f)` (or `.Candela`/`.Watts`) |
| `Bloom.threshold`, `enablePanning` | `Bloom.thresholdEnabled`, `panningEnabled` |
| `SkyboxSource.Color(rgb = …)` | `SkyboxSource.Color(color = …)` |
| `rememberRenderTarget` | `rememberRenderTargetTexture` — takes `postProcessing: PostProcessing? = null` |
| `ColorGrade.toneMapper: ToneMapper` | `ColorGrade.toneMapping: ToneMapping` |
| `onCreate = { entity -> … }` (primitives, `Group`) | `onCreate = { /* entity, engine in scope */ }` |
| `rememberMaterial(engine, key, onError) { … }` (positional `engine`) | pass `engine` by name — its position moved next to the trailing lambda |
| Manual `viewport.height - y` before `FilamentViewState.pick` | remove it — `pick` converts from Compose coords itself |

Also check: state-creator parameters now seed initial composition only; `Modifier.flightGestures` is non-`@Composable`; lights in a rotating `Group` re-aim by default.

## [0.2.0] — 2026-07-16

> [!WARNING]
> **Recompile your materials** — `MATERIAL_VERSION` 72 → 73. Any `.filamat` you ship must be rebuilt with 1.73.0's `matc`; the engine rejects blobs from another version. The built-in `StandardMaterial`s ship recompiled.

### Added
- **Filament 1.73.0**: engine upgraded; the DYN variant became a specialization constant. New APIs: `Renderer.setDesiredPresentationTime`/`setRenderingDeadline`, `SwapChain.isFrameRateChangeSupported`/`setFrameRate`, `View.getVisibleRenderableCount`. The web prebuilt is stock upstream again — our colored-penumbra patch landed in 1.73.0.
- **`@PlatformGap` annotation + binding-coverage table** (all modules): every common API whose platform binding is missing or degraded is annotated and listed in [Platform Notes](docs/guide/platform-notes.md#api-coverage). All current gaps are on web; Android/iOS/JVM expose the full common API.
- **Tier C semantic frame tests** (tests): a `FrameProbe` harness renders a lit scene headless and asserts *relations between image regions* (shadow darker than open floor, removing the sun changes the frame) — rasterizer-invariant property checks, not goldens, aimed at the "wrong pixels, no exception" bug class.
- **Vendored kotlin-math test suite** (tests): upstream's `HalfTest`/`MatrixTest`/`QuaternionTest` now run on every target, guarding the ~5,300-line vendored math library against drift (utils line coverage 2.9% → 28.5%).
- **Exhaustive enum round-trip tests** (tests): every entry of every gettable enum-typed property is set→get round-tripped on every target, turning the silently-misaligned-enum bug class into a test failure.
- **Test materials load on every target** (tests): `.filamat` blobs are base64-embedded into commonTest at build time, so material/renderable tests run on web, iOS and Android instead of silently skipping.

### Changed
- **Dropped the `-beta` suffix** (release): versions are plain `X.Y.Z` — see [Versioning & Stability](docs/guide/versioning.md).
- **Python is no longer a build dependency** (build): the download scripts are pure-JVM Gradle tasks in `build-logic`, and prebuilt downloads are version-aware, so bumping `filaVersion` re-extracts automatically.
- **`buildSrc` became the `build-logic` included build** (build): convention-plugin edits no longer invalidate the whole task graph.
- **Public-API surface is CI-enforced** (build): binary-compatibility-validator guards the JVM ABI of the five published modules; API changes must ship a regenerated `apiDump`.

### Fixed
- **Half-precision arithmetic was wrong in the subnormal range** (`filament-utils`, all platforms): the vendored `Half.kt` had drifted from upstream — multiplication/division and float↔half conversion were off by 2× for subnormals, and `Quaternion.fromEuler` (YZX) was slightly off. Both files re-vendored verbatim.
- **Readback smoke test could pass without verifying anything** (tests): `RendererRenderingTest` only checked pixels *if* the async callback landed; delivery is asserted now (web excluded — `readPixels` is unbound).
- **Soft shadows crashed with built-in materials** (`filament-compose`, all platforms): the precompiled lit materials filtered out `vsm` variants, which Filament selects for *all* soft shadow types — enabling any of them panicked the engine. The VSM variants ship now.

## [0.1.3-beta03] — 2026-07-11

### Fixed
- **Android builds failed to inline math utils** (all modules): the Android target was compiled at JVM 22 alongside the desktop JVM target, so published AARs shipped inline functions (`Float3.times`, `dot`, `cross`, …) as JVM 22 bytecode — Android consumers building at the conventional JVM 11 hit "Cannot inline bytecode built with JVM target 22". Android bytecode is now JVM 11; the JVM 22 floor (Project Panama / FFM) applies only to the Desktop/JVM artifacts. ([#1](https://github.com/Erkko68/filament-kmp/issues/1))

### Added
- **Built-in standard materials** (`filament-compose`): `rememberColorMaterialInstance` (LIT PBR), `rememberUnlitColorMaterialInstance`, `rememberTexturedMaterialInstance`, and `rememberEmissiveMaterialInstance` return a ready `MaterialInstance` for the common cases with **no `.mat` authoring, no `matc`, and no asset shipping** — they ship as precompiled `.filamat` blobs embedded in the library, so they work on every target including Web (where runtime material compilation isn't available). The shared base `Material` per type is built once and reused across a `rememberFilamentScene`; `rememberStandardMaterial(StandardMaterial.…)` exposes it directly. Replaces the per-app material boilerplate the samples used to carry.
- **Reactive material parameters** (`filament-compose`): new `rememberMaterialInstance(material, vararg keys) { configure }` overload creates a `MaterialInstance` and re-applies `configure` whenever a key changes — declarative parameter binding that updates in place (safe to keep referenced by a renderable), no `SideEffect`/`onUpdate` needed. A `MaterialInstance.setParameter(name, Color)` extension keeps colour call sites typed against the `Color` value class.

## [0.1.3-beta02] — 2026-06-25

### Fixed
- **Windows desktop crash on engine creation** (`filament`, JVM): the JVM native library now statically links the MSVC C++ runtime (`/MT`), avoiding an `msvcp140.dll` conflict with the JVM's own runtime that crashed the desktop app at startup on Windows.
- **Dangling `Engine.Config` on JVM/native** (`filament`): the C engine builder passed the address of a stack-local `Engine::Config` that Filament's `Builder` retains until `build()`, leaving a dangling pointer. The config now lives for the builder's full lifetime, so custom `EngineConfig` values are applied reliably.
- **Backend / stereoscopic enum mismatch on JVM/native** (`filament`): the C FFI `Backend` and `StereoscopicType` enum values were misaligned with Filament 1.72 (`OPENGL`/`VULKAN` swapped, missing `WEBGPU`/`NONE`), so requesting a backend could silently select the wrong one. Values now match upstream.

## [0.1.3-beta01] — 2026-06-25

### Added
- **`rememberAnimationState`** (`filament-compose`): hoisted, auto-advancing glTF playback state for `GltfInstance` (`animationState`). It drives the animator every frame and cross-fades smoothly when `animationIndex` changes, exposing `time`/`progress`/`isTransitioning` plus `isPaused`/`seek` — covering the "play idle, blend into walk" case without the `onUpdate` escape hatch.
- **Weighted animation mixer** (`filament-compose`): `AnimationState` now also drives a held, multi-clip **blend tree** — declare tracks with `rememberAnimationTrack` and blend by `weight` (built on chained `applyCrossFade`, so N clips compose with no native changes). `AnimationMixer` is the underlying plain-Kotlin engine for imperative game loops (`rememberAnimationMixer` + `OnFrame`); `AnimationTrack` exposes per-track `weight`/`index`/`speed`/`loop` and read-only `time`/`progress`/`isFinished`; `rememberAnimationNames` resolves clip names to indices. Whole-skeleton blending only (no per-bone masks/additive) — the native `Animator` ceiling.
- **`GltfInstance` morph weights** (`filament-compose`): new `morphWeights` parameter applies vertex morph-target weights to every renderable in the instance that has morph targets.
- **`CameraNode`** (`filament-compose`): a scene composable that drives a `CameraState` from the surrounding `Group`'s world transform every frame, for declarative chase / mounted / first-person cameras (`eyeOffset`/`targetOffset`/`up` in the group's local space).
- **`rememberRenderTarget`** (`filament-compose`): renders a scene off-screen through its own camera into a sampleable `Texture` (mini-maps, monitors, portals, thumbnails) via `Renderer.renderStandaloneView`, ready to bind as a material parameter.
- **`Light` model exposure** (`filament-compose`): `Light` gains `lightChannels` (which of channels 0–7 it affects) and a richer intensity model via `intensityUnit` (`LightUnit.LUMINOUS_POWER`/`CANDELA`/`WATTS`) plus `efficiency`, mapping onto the core `LightManager` candela/watt setters. New parameters default to the previous behaviour.
- **`OnFrame` / `FrameInfo`** (`filament-compose`): the single per-frame primitive (one `withFrameNanos` loop delivering `deltaSeconds`/`elapsedSeconds`, no recomposition). `rememberSceneClock`, `FilamentEffect.onFrame`, `rememberAnimationState`, `CameraNode`, and the flight camera are now all built on it instead of each hand-rolling their own loop.

### Added
- **`ShadowConfig` full option surface** (`filament-compose`): exposes the remaining per-light shadow options — `shadowNearHint`/`shadowFarHint`, `contactShadowSteps`, `lispsm`, `elvsm`, and `transform`. (`polygonOffset*` stays unexposed — package-private in the Android binding; use `constantBias`/`normalBias`.) `lispsm` now defaults `false` on all platforms (matching the Android binding) to reduce DPCF/PCSS/VSM penumbra artifacts — Filament's C++ default is `true`, still settable per-light.

### Fixed
- **Shadows on JVM/native** (`filament`): `LightManager.ShadowOptions()` left several fields uninitialized in the hand-allocated C struct — `polygonOffsetConstant/Slope`, the `transform` quaternion, `cascadeSplitPositions`, and a few wrong defaults (`normalBias`, `shadowNearHint`, `maxShadowDistance`, `shadowBulbRadius`). On native (`nativeHeap.alloc`, not zeroed) these were garbage; on JVM (arena-zeroed) the `transform` was a degenerate zero quaternion and depth bias was 0. The result: directional shadows silently failed to render and soft shadows showed black acne stripes. Android/web were unaffected (they use Filament's own defaulted `ShadowOptions`). All fields now initialize to Filament's documented defaults, including the identity `transform` `{0,0,0,1}`.
- **Primitives now cast shadows** (`filament-compose`): `Cube`/`Sphere`/`Plane`/`Cylinder`/`Mesh` built renderables without calling `castShadows`, which Filament defaults to `false` — so primitives silently never cast shadows. They now expose `castShadows` (default `true`) and `receiveShadows` (default `true`). Set `castShadows = false` on a pure ground/receiver `Plane` to avoid self-shadowing.

### Changed
- **Shadows are now a first-class `FilamentView` parameter** (`filament-compose`, breaking): shadows moved out of `PostProcessing` (they're a render setting, not a post-process effect) and the `shadowingEnabled: Boolean` flag was dropped. Both are replaced by one `shadows: Shadows? = Shadows.Pcf` parameter on `FilamentView`/`FilamentSceneView` — `null` disables shadowing entirely, matching how a light's `shadow = null` works. `Shadows` is now a **sealed** technique (`Shadows.Pcf`/`Pcfd`/`Vsm`/`Dpcf`/`Pcss`), each carrying only the tuning that technique uses, so there are no silently-ignored fields. **Migration:** `PostProcessing(shadows = Shadows(type = View.ShadowType.PCSS))` → `FilamentView(shadows = Shadows.Pcss())`; `shadowingEnabled = false` → `shadows = null`. Per-light `ShadowConfig` is unchanged.
- **`Engine` single-value accessors are now Kotlin properties** (`filament`, breaking): `getBackend()` → `backend`, `getSupportedFeatureLevel()` → `supportedFeatureLevel`, `getConfig()` → `config`, and `isPaused()`/`setPaused()` → `var paused`. This applies the README's stated "Kotlin properties for single-value accessors" rule to `Engine`, matching `View`/`Camera`/`MaterialInstance`. The `getXManager()` family (`getTransformManager()`, `getLightManager()`, `getRenderableManager()`, `getEntityManager()`) and argument-taking/work-performing calls (`getFeatureFlag`, `setActiveFeatureLevel`, …) deliberately stay methods — the boundary is now documented in the README's API-strategy section.
- **Sample**: the `Animation` scene now uses `rememberAnimationState` instead of feeding a manual `rememberSceneClock` into `animationTime`.
- **`Entity` typealias in `filament-compose`**: scene composables now use the `Entity` type instead of raw `Int` for entity parameters (`onCreate: (entity: Entity) -> Unit` on `Group`/`Cube`/`Sphere`/`Plane`/`Cylinder`/`Mesh`, plus internal `LocalParentEntity`). Self-documenting; `Entity` is a typealias for `Int`, so this is source- and binary-compatible.
- **`FilamentEffect`'s `onFrame`** (`filament-compose`, breaking): the callback now receives a `FrameInfo` (delta/elapsed time) instead of a raw `frameTimeNanos: Long`.
- **`Position`/`Direction`/`Scale`/`Color`** (`filament-compose`, breaking): these are now distinct **immutable** data classes instead of `typealias`es for `Float3`. The compiler now rejects passing one where another is expected (they were all interchangeable float-triples), and being immutable they're stable Compose inputs — passing them to scene composables no longer triggers the needless recompositions the mutable `Float3` caused. Construct as before (`Position(x,y,z)`, `Color(r,g,b)`, `Position(0f)`); interop with `Float3` via the new `Position(float3)` constructors, `toFloat3()`, and `Float3.toPosition()/toDirection()/toScale()/toColor()`. Common math (`+`/`-`/`*`) is available in-domain. **Migration:** `Color` is read via `.r/.g/.b` (not `.x/.y/.z`); pass a `Float3` through the new constructors/extensions instead of relying on the alias.
- **JVM build self-bootstraps jextract** (tooling): the new `downloadJextract` Gradle task (output-tracked, cached under `.gradle/jextract/`) runs as a dependency of the FFM binding generation, so a fresh `./gradlew` on the JVM path no longer fails on a missing jextract — no manual setup step, and the redundant CI install steps were dropped.

### Removed
- **`FlightCameraLoop`** (`filament-compose`, breaking): removed. `rememberFlightCameraState` now drives the flight simulation itself every frame via `OnFrame`, so the separate loop composable is no longer needed — delete the `FlightCameraLoop(state)` call.

## [0.1.2-beta06] — 2026-06-22

### Added
- **Filament 1.72.0**: Upgraded the bundled Filament engine to 1.72.0; recompiled `.filamat` materials, refreshed the `View` API surface, JS externals overrides, and the web prebuilt (the carried colored-penumbra divisor patch is reapplied, as the upstream fix landed after the 1.72.0 cut).
- **`rememberKTXEnvironment`** (`filament-compose`): one composable that loads an IBL (and optional skybox) from KTX1 data and returns populated `IndirectLightState`/`SkyboxState` to feed into `rememberFilamentScene` — replacing hand-wiring of `KTX1Loader`, texture lifetimes, and spherical harmonics.
- **`rememberHDREnvironment`** (`filament-compose`): sibling of `rememberKTXEnvironment` that loads from a raw equirectangular `.hdr` instead of pre-baked KTX, prefiltering the skybox + reflections on the GPU at load via `IBLPrefilter` (no `cmgen` step; diffuse is approximated, not baked SH).
- **`Mesh`** (`filament-compose`): public scene composable for custom triangle geometry (`positions`/`normals`/`uvs`/`indices` + material), the escape hatch beyond the built-in primitives. Auto-computes the bounding box when omitted.
- **Samples**: `Environment (KTX)` and `Environment (HDR)` scenes — the same environment loaded both ways (a model lit entirely by IBL, cubemap skybox, live intensity slider).
- **Sample**: `Texture (PNG)` scene — loads a PNG via `TextureLoader` and binds it as a lit material's `albedo` on a UV sphere.

### Changed
- **Samples**: Home menu is now a scrollable list.

### Fixed
- **`KTX1Loader.createTexture` double-free** (native/JVM): the C wrapper deleted the `Ktx1Bundle` after handing it to the ownership-taking `Ktx1Reader::createTexture` overload, which already deletes it asynchronously once the GPU consumes the upload — aborting on the render thread during `purge()`. Surfaced via `rememberKTXEnvironment` (the first real consumer of this path).
- **`HDRLoader.createTexture`** (native/JVM): rewrote the C wrapper over `stb_image`'s `stbi_loadf_from_memory`, handling both 3- and 4-channel `.hdr` data and returning a null `Texture` on decode failure. The previous `ImageDecoder` path produced a malformed equirect that aborted (`PreconditionPanic`) inside the `IBLPrefilter` chain. Surfaced via `rememberHDREnvironment`.
- **`Group` KDoc**: Corrected the stale note that lights are not parentable — a `Light` in a `Group` follows the group's translation; only its `direction` is independent of the transform.
- **`TextureLoader.createTexture`** (native): decode PNG/JPEG via `stb_image` instead of the previous path, fixing texture loads on native targets.
- **`TextureLoader.createTexture`** (web): create PNG/JPEG textures with `GEN_MIPMAPPABLE` usage so mipmaps generate correctly (carried upstream patch).
- **`Mesh` material build** (`filament-compose`): catch native errors thrown while building a material instead of aborting the render thread.
- **HDR on web**: `rememberHDREnvironment` now shows a notice instead of crashing when HDR/`IBLPrefilter` is unsupported on the web backend.

## [0.1.2-beta05] — 2026-06-17

### Added
- **Filament 1.71.6**: Upgraded the bundled Filament engine to 1.71.6; new public API: `ColorGrading.Builder.fastMath`, `MaterialBuilder.coloredPenumbra`, `Engine.Builder.colorGrading`.
- **KDoc**: Comprehensive documentation on all `commonMain` `expect` declarations across `filament`, `filament-utils`, `gltfio`, and `filamat` modules, adapted from C++ headers.
- **Test infrastructure**: `:kotlin:test-support` module with `@IgnoreJs`, `gpuBackendAvailable`, and per-target GPU gating decided at Gradle level; `RenderingTestFixture` (DEFAULT backend) covers what NOOP cannot; CI gating for iOS simulator, JVM/Windows, and web.
- **wasmJs roadmap**: Feasibility study and migration notes for a future `wasmJs` target.

### Fixed
- **Web**: Colored-penumbra divisor clamped to prevent black faces on ANGLE-D3D11; rebuilt WASM shipped.
- **Windows CMake**: Corrected flag syntax in the JVM native build (`fix(windows): correct CMake flag syntax`).
- **JVM/Windows**: `/FI<cstring>` compiler workaround for MSVC `memcpy` error in upstream `algorithm.h` `bit_cast`.

### Changed
- **`Box`**: Moved from platform actuals to a plain `commonMain` class.
- **`Light`**: Setters now gate on value equality to avoid redundant recompositions.

## [0.1.2-beta04] — 2026-06-07

### Added
- **Web entry point**: `FilamentApp { … }` helper (`filament-compose`) that handles the full web lifecycle — WASM module init, full-viewport root element creation, and `ComposeViewport` mount. The hosting `index.html` no longer needs a `<div id="root">`; `fun main() = FilamentApp { App() }` is the whole entry point.

### Fixed
- **Web Rendering**: Added a driver workaround for ANGLE-on-D3D11 instancing shader compilation errors that produced black materials.
- **Web**: Prevented a use-after-destroy crash during web `FilamentView` disposal.

## [0.1.2-beta03] — 2026-05-31

### Fixed
- **JVM Post-Processing Rendering**: Fixed a memory alignment bug in the JVM FFM bindings where `jextract` array setters for options like `Vignette`, `Bloom`, `Fog`, and `AmbientOcclusion` were corrupting memory, causing a red tint on the camera due to `NaN`s in the tone mapper.
- **JVM Hardware Picking**: Corrected `View.pick` memory access for `fragCoords` inside `PickingQueryResult`.
- **JVM Memory Integrity**: Ensured proper memory slicing for inline arrays inside C structs using standard Java `MemorySegment` access instead of generated setters.
- **Web Rendering**: Implemented Web-based Filament rendering via shared `WebViewCompositor` and per-view canvas blitting, fixing the `FilamentSurface.js.kt` rendering.
- **Texture Format**: Removed `STENCIL_INDEX` from `Texture.Format` enum to correctly align with Filament's internal `PixelDataFormat` indexing.

### Changed
- **Testing**: Planned to close binding-coverage gaps with a real-backend fixture.

## [0.1.2-beta02] — 2026-05-30

- **`filament-compose` reshaped around a value-based scene/view split (breaking).** The scene is now a value and `FilamentView` a leaf that renders it — mirroring Filament's own `Scene`/`View` model.
  - **Breaking:** world content is declared in `rememberFilamentScene { … }` (returns a `FilamentScene`); `FilamentView(scene = …)` no longer takes a content lambda. `skyboxState` / `indirectLightState` moved from `FilamentView` to `rememberFilamentScene`.
  - **Added:** `FilamentSceneView` — all-in-one single-view convenience (`rememberFilamentScene` feeding one `FilamentView`).
  - **Added:** multiple `FilamentView`s can share one `FilamentScene` (multi-view) — see the new split-view sample.
  - **Breaking:** post-processing is now value-based — pass `PostProcessing(bloom = Bloom(…), …)` to `FilamentView`, replacing the per-effect composables (`Bloom()`, `Shadows()`, …). `ToneMapping` folded into `ColorGrade`; the old `postProcessingEnabled` flag is now `PostProcessing.enabled`.
  - **Breaking:** scene composables (`Light`, `GltfInstance`, `Group`, primitives) are now `FilamentSceneScope` extensions — they only compile inside a scene declaration.
  - **Breaking:** `FilamentEffect` moved to `FilamentSceneScope`; its scope is reduced to `engine` / `scene` + `onFrame` / `onDispose`.
  - **Breaking:** removed `LocalFilamentView`, `LocalFilamentCamera`, `LocalFilamentRenderer`. Per-view raw access (`View` / `Renderer`, picking) is now via the hoisted `rememberFilamentViewState()`; `Modifier.pickOnTap` takes a `FilamentViewState`.
- **Async loaders no longer crash composition on failure.** `rememberGltfAsset`, `rememberMaterial`, and `rememberTexture` return `null` (instead of throwing) when the `load` lambda throws or the bytes don't parse, and gained an optional `onError: (Throwable) -> Unit`. Coroutine cancellation is preserved.

## [0.1.2-beta01] — 2026-05-30

- **JVM/Desktop bindings migrated from JNI to Project Panama (FFM).** The per-module JNI stack is replaced by a single `:java` module that binds the combined `libfilament-c` shared library via the Foreign Function & Memory API (jextract-generated); see [`java/README.md`](desktop/README.md).
  - **Breaking:** the Desktop/JVM native runtime now requires a **JDK 22+** runtime (the FFM API floor).
  - **Breaking:** the JVM native runtime artifact moved to `io.github.erkko68.filament-ffm:filament-ffm` (pulled in transitively — consumers only need JDK 22+).
- The Kotlin/JS externals (`:js`) are now **generated at build time** by [Karakum](https://github.com/karakum-team/karakum) from Filament's `filament.d.ts`, replacing the hand-maintained `filament.js.kt`. Because the d.ts under-reports the real `jsbindings.cpp` surface, the build first patches it with a curated overlay (`js/patches/filament.patch.d.ts`) and non-additive corrections (`js/patches/filament.dts-overrides.json`). Nothing generated is committed; see [`js/README.md`](web/README.md). The JS externals now target the kotlin-wrappers types.
  - `scripts/gradle/download_filament_prebuilts.py` now also extracts `filament.d.ts` for the `web` target.
  - `scripts/dev/check-js-bindings.sh` audits the overlay/overrides (not a committed externals file) against `jsbindings.cpp`, and a stale `REPO_ROOT` path (broken when the script moved to `scripts/dev/`) is fixed.
- Dokka HTML published as the `-javadoc` artifact (replaces empty placeholder jar).
- KDocs on every `commonMain` `expect` declaration.
- Filament bumped to **1.71.5**.
  - **Breaking:** `Renderer.ClearOptions.clearColor` is now `DoubleArray` (was `FloatArray`), matching the upstream Android API change. JNI `nSetClearOptions` and the C wrapper's `FilaRendererClearOptions::clearColor` follow suit.
  - **Added:** non-indexed (attribute-less / procedural) overloads of `RenderableManager.Builder.geometry(...)` and `RenderableManager.setGeometryAt(...)` (requires `FEATURE_LEVEL_1`+; not bound in Filament.js, so the web actuals throw `UnsupportedOperationException`).
  - **Added:** `VertexBuffer.Builder.bufferCount` now accepts `0` for attribute-less rendering (passthrough — no client-side validation existed).
  - `scripts/download_filament_includes.py` now synthesizes a cross-platform `gltfio/materials/uberarchive.h` from the per-platform release tarballs (the source tarball doesn't ship this auto-generated header).
- `include/` is no longer checked into the repo — it's regenerated on every build by the `downloadIncludes` Gradle task (CMake/cinterop tasks depend on it). Mirrors how `prebuilts/` already worked.

## [0.1.1-rc02] — 2026-05-26

### Added
- Cross-platform test suite (JVM / Android / iOS / JS) with shared fixtures and a bundled `Duck.glb`.
- Karma + WASM bootstrap staged into every KMP module's jsTest via the shared convention plugin.
- Animation sample app; JS bindings for `View` getters/setters and `BufferObject`.
- GitHub Pages deployment workflow.

### Fixed
- `MaterialKey` JNI `globalInit` now binds: missing `hasSpecular*`, `hasVolume`, `hasDispersion`, `specular*UV` fields added to the Java class.
- `UbershaderProvider.getMaterials()` (JVM) filters null slots that the upstream binding wraps in `Material` unconditionally.
- More JS bindings: `View.*Options` defaults aligned with Filament C++, `BloomOptions` defaults match native, dynamic-call sites replaced with typed externals.
- GPU `view.pick` now returns real hits on Web.
- JVM `AssetLoader` / `FilamentInstance` wrapper cleanup.

### Changed
- Python-based coverage tools replaced by `upgrade-diff.sh` for Filament version management.

## [0.1.1-rc01] — 2026-05-23

> Skipped `0.1.0` stable — the `0.1.0-aplha03` typo sorts above any later `0.1.0-*` pre-release.

### Added
- Compose DSL primitives: `Cube`, `Sphere`, `Cylinder`, `Plane` with tangent frames and `onCreate` callback.
- `Group { }` composable parents nested scene composables under a single transform.
- `pivot: Position` on `GltfInstance` and every primitive: `T(pos) * R(rot) * S(scale) * T(-pivot)`.
- `rememberSceneClock()` — per-frame seconds counter for ambient animations.
- Suspend-lambda resource helpers: `rememberMaterial { }`, `rememberTexture(type) { }`, `rememberGltfAsset { }`.
- Post-processing composables: `Dithering`, `RenderQuality`; `Bloom` gains `resolution` / `levels`.
- Group-aware `Light` (light entities carry a transform component).
- `FilaView_getViewport` C wrapper getter.
- Materials guide: [`docs/compose/materials.md`](docs/compose/materials.md).

### Changed
- `Light` setters driven from `SideEffect` — no more entity rebuild on every recomposition.
- Sync byte-array resource overloads are now `internal`; suspend-lambda variants are public.
- Samples app restructured (`Home → Duck / Primitives / Picking / Solar`) with Material3 + safe-area handling.
- `PrimitivesScene` uses a precompiled `lit_color.filamat` instead of runtime `filamat`.
- CI Gradle cache footprint cut ~15 GB → ~2–4 GB via `setup-gradle-cached` composite action.

### Fixed
- GPU `view.pick` callbacks: JVM/Android JNI now passes `Executor { it.run() }` instead of dropping the `Runnable`.
- iOS `view.pick` lifecycle: per-query `StableRef`, self-disposed in the C callback.
- iOS taps reach `pointerInput` (`interactionMode = null` instead of `Cooperative`).
- iOS `View.viewport` returns the real size via `FilaView_getViewport`.
- Android primitives render lit: `SurfaceOrientation` / `RenderableManager` bone APIs use direct native-order NIO buffers.
- Web bloom banding: `renderQuality` setter now reaches the JS view; `dithering` defaults to `TEMPORAL`; `hdrColorBuffer` defaults to `HIGH`.
- `Sphere` normals: triangle winding flipped so normals point outward.
- `Plane` invisible from below: now two-sided by default (opt out with `doubleSided = false`).
- JS unsupported APIs throw `UnsupportedOperationException` with workarounds instead of returning `null` silently.

### Migration from `0.1.0-beta01`
Byte-array overloads → suspend lambdas:
```kotlin
val mat = rememberMaterial { Res.readBytes("files/materials/lit_color.filamat") }
```
Runtime `filamat` still works on every target except Web — see the [materials guide](docs/compose/materials.md).

## [0.1.0-beta01] — 2026-05-21

### Fixed
- Android: `FilamentView` no longer freezes after the first drag — `SwapChain` retained via `Ref`-backed slot.
- Publishing: `:js` external-bindings module is now actually uploaded to Maven Central.

### Changed
- Promoted alpha → beta; dodges Gradle's lexicographic resolution against the misspelled `0.1.0-aplha03` tag.
- POM enriched with `inceptionYear`, `issueManagement`, SSH `developerConnection`.

## [0.1.0-alpha04] — 2026-05-21
- Switched local mutable refs to `androidx.compose.ui.node.Ref<T>`.
- `:js` module wired into the publish pipeline (workflow change actually landed in `0.1.0-beta01`).

## [0.1.0-aplha03] — 2026-05-21 *(typo — do not use)*
Published with a misspelled qualifier. Maven Central artifacts are immutable; resolve to a later version.

## [0.1.0-alpha02] — 2026-05-21

### Fixed
- JVM/Desktop: single combined `libfilament-jni` dylib replaces per-module natives.
- Linux/Windows: cross-platform path handling + static-library linker flags for JNI on Linux.
- Header/prebuilt ABI mismatch: `downloadIncludes` pins headers to the same Filament version as the prebuilts.

## [0.1.0-alpha01] — 2026-05-19
Initial public release. Targets: Android, iOS (arm64/sim-arm64/x64), JVM (macOS/Linux/Windows), legacy Kotlin/JS. Modules: `filament`, `filament-compose`, `filament-utils`, `gltfio`, `filamat`.

[Unreleased]: https://github.com/Erkko68/filament-kmp/compare/0.12.1...HEAD
[0.12.1]: https://github.com/Erkko68/filament-kmp/compare/0.12.0...0.12.1
[0.12.0]: https://github.com/Erkko68/filament-kmp/compare/0.11.2...0.12.0
[0.11.2]: https://github.com/Erkko68/filament-kmp/compare/0.11.1...0.11.2
[0.11.1]: https://github.com/Erkko68/filament-kmp/compare/0.11.0...0.11.1
[0.11.0]: https://github.com/Erkko68/filament-kmp/compare/0.10.1...0.11.0
[0.10.1]: https://github.com/Erkko68/filament-kmp/compare/0.10.0...0.10.1
[0.10.0]: https://github.com/Erkko68/filament-kmp/compare/0.9.0...0.10.0
[0.9.0]: https://github.com/Erkko68/filament-kmp/compare/0.8.0...0.9.0
[0.8.0]: https://github.com/Erkko68/filament-kmp/compare/0.7.3...0.8.0
[0.7.3]: https://github.com/Erkko68/filament-kmp/compare/0.7.2...0.7.3
[0.7.2]: https://github.com/Erkko68/filament-kmp/compare/0.7.1...0.7.2
[0.7.1]: https://github.com/Erkko68/filament-kmp/compare/0.7.0...0.7.1
[0.7.0]: https://github.com/Erkko68/filament-kmp/compare/0.6.0...0.7.0
[0.6.0]: https://github.com/Erkko68/filament-kmp/compare/0.5.0...0.6.0
[0.5.0]: https://github.com/Erkko68/filament-kmp/compare/0.4.0...0.5.0
[0.4.0]: https://github.com/Erkko68/filament-kmp/compare/0.3.1...0.4.0
[0.3.1]: https://github.com/Erkko68/filament-kmp/compare/0.3.0...0.3.1
[0.3.0]: https://github.com/Erkko68/filament-kmp/compare/0.2.0...0.3.0
[0.2.0]: https://github.com/Erkko68/filament-kmp/compare/0.1.3-beta03...0.2.0
[0.1.3-beta03]: https://github.com/Erkko68/filament-kmp/compare/0.1.3-beta02...0.1.3-beta03
[0.1.3-beta02]: https://github.com/Erkko68/filament-kmp/compare/0.1.3-beta01...0.1.3-beta02
[0.1.3-beta01]: https://github.com/Erkko68/filament-kmp/compare/0.1.2-beta06...0.1.3-beta01
[0.1.2-beta06]: https://github.com/Erkko68/filament-kmp/compare/0.1.2-beta05...0.1.2-beta06
[0.1.2-beta05]: https://github.com/Erkko68/filament-kmp/compare/0.1.2-beta04...0.1.2-beta05
[0.1.2-beta04]: https://github.com/Erkko68/filament-kmp/compare/0.1.2-beta03...0.1.2-beta04
[0.1.2-beta03]: https://github.com/Erkko68/filament-kmp/compare/0.1.2-beta02...0.1.2-beta03
[0.1.2-beta02]: https://github.com/Erkko68/filament-kmp/compare/0.1.2-beta01...0.1.2-beta02
[0.1.2-beta01]: https://github.com/Erkko68/filament-kmp/compare/0.1.1-rc02...0.1.2-beta01
[0.1.1-rc02]: https://github.com/Erkko68/filament-kmp/compare/0.1.1-rc01...0.1.1-rc02
[0.1.1-rc01]: https://github.com/Erkko68/filament-kmp/compare/0.1.0-beta01...0.1.1-rc01
[0.1.0-beta01]: https://github.com/Erkko68/filament-kmp/compare/0.1.0-alpha04...0.1.0-beta01
[0.1.0-alpha04]: https://github.com/Erkko68/filament-kmp/compare/0.1.0-alpha02...0.1.0-alpha04
[0.1.0-aplha03]: https://github.com/Erkko68/filament-kmp/releases/tag/0.1.0-aplha03
[0.1.0-alpha02]: https://github.com/Erkko68/filament-kmp/compare/0.1.0-alpha01...0.1.0-alpha02
[0.1.0-alpha01]: https://github.com/Erkko68/filament-kmp/releases/tag/0.1.0-alpha01
