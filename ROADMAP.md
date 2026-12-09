# Roadmap

## Stability & long-term maintenance

- **Upstream tracking** — each Filament feature release (1.73 → 1.74 → …) is picked up as a
  minor release following [docs/internals/upgrading-filament.md](docs/internals/upgrading-filament.md);
  upstream point releases and wrapper fixes ship as patches. Minor releases are the ongoing
  channel — see [Versioning & Stability](docs/guide/versioning.md).
- **Consolidating `filament-compose`** — the Compose API is the one most users touch, and it changed
  in most minor releases while its shape settled: value types, the loader signature, the skybox and
  environment as scene content, `CameraState` owning the camera. That shape is in place now. From
  here, new API comes when users ask for it; needs below the common path go through `FilamentEffect`,
  `onCreate` and the bindings rather than new compose surface; and its API changes only for real pain
  points or badly designed areas, in small focused steps ([What may change](docs/guide/versioning.md#what-may-change)).
- **Path to `1.0.0`** — a major bump marks the public API holding still: several minor releases
  with no compose break, and the known issue backlog worked down. It
  is not tied to any upstream Filament version.
- **Known gaps** — per-platform differences are marked with `@PlatformGap` and listed in
  [Platform Notes](docs/guide/platform-notes.md#api-coverage); since every platform calls the same C
  API, the only ones left come from WebGL and single-threaded wasm.

## The generated C API

**Done** in `0.7.0`: every platform calls one `Fila*` C API generated from Filament's public C++
headers, and the Kotlin API follows C++ (names, owners, defaults). Android no longer uses upstream's
Java bindings, web no longer uses embind, and a Filament upgrade is a regenerate plus a reviewed diff.
How it works: [The Generated C API](docs/internals/c-api.md).

What's next for it:

- **Shrink the hand-written remainder.** The few `c/<module>/manual` functions are callbacks that
  take C++ types and arrays C++ fills; each one the generator learns is one less to maintain.
- **Track upstream's header annotations.**
  [google/filament#10410](https://github.com/google/filament/pull/10410) annotates the headers and
  [#10426](https://github.com/google/filament/pull/10426) generates the Android Java from them
  (1.77.2). Where upstream's annotations say what is API, the skip list in `c/api-headers.txt` can
  follow them instead of being maintained by hand.

## Compose Desktop: GPU-to-GPU frame sharing

> **Scope: `filament-compose` on desktop only.** This is about how Filament's frames reach the
> Compose Desktop canvas; the bindings and every other platform work the same either way.

### Where it stands

Compose Desktop has no public API to embed a native surface, so Filament renders offscreen and each
frame becomes a Skia `Image`. By default that goes through a CPU readback (correct everywhere, but
`W×H×4` bytes of GPU→CPU bandwidth per frame). Frames can instead stay on the GPU on every
desktop OS through an experimental opt-in
(`FilamentComposeDesktop.isGpuToGpuFrameSharingEnabled`):

| OS      | Compose draws with | How Filament's frame reaches it |
|---------|--------------------|---------------------------------|
| macOS   | Metal              | Metal engine renders into `MTLTexture`s on skiko's device |
| Windows | Direct3D 12        | Vulkan engine renders into shared D3D12 textures through a custom `VulkanPlatform` swap chain, synced by a shared fence |
| Linux   | OpenGL (GLX)       | OpenGL engine shares skiko's GLX context |

Skia wraps each finished texture on Compose's own `DirectContext` and snapshots it (a GPU-side
copy). Any failure prints a report, asks for an issue and falls back to CPU readback.

### Why it's experimental

Wrapping a foreign texture on skiko's context is public API (`BackendRenderTarget.makeMetal` /
`makeDirect3D` / `makeGL` → `Surface.makeFromBackendRenderTarget`). *Finding* Compose's context is
not: we reach into `SkiaLayer.frameDriverManager.current.producer.renderer` for its `DirectContext`,
draw lock and device (the Metal adapter, the D3D12 `DirectXDevice`, the GLX context). Any skiko update can
reshape those internals; the fallback keeps the app rendering when it does.

**A skiko upgrade alone doesn't remove the reflection.** skiko 0.152 made
`Canvas.recordingContext` public ([JetBrains/skiko#1219](https://github.com/JetBrains/skiko/pull/1219))
and 0.154 adds `Canvas.surface` ([#1313](https://github.com/JetBrains/skiko/pull/1313)), but
Compose Desktop records every draw into a `Picture` that only skiko's internal redrawer replays on
the GPU, so inside Compose both return `null` (probed on Compose `1.13.0-alpha01`). The reflected
names hold from skiko 0.156 (Compose 1.13) through 0.158; they go away once Compose exposes a
window's GPU context publicly.

### Next: skiko's move to Graphite

skiko is moving from Skia's Ganesh backend to **Graphite**, built for device-model APIs (Metal,
Vulkan, Dawn):

- `skiko-graphite` ships Metal and Vulkan contexts, recorders and `BackendTexture`s, and
  `Surface.wrapBackendTexture`, the Graphite way to draw into a foreign texture
  ([#1245](https://github.com/JetBrains/skiko/pull/1245),
  [#1261](https://github.com/JetBrains/skiko/pull/1261)).
- skiko 0.158 split Ganesh into `skiko-ganesh` and the windowing code into `skiko-platform`
  ([#1301](https://github.com/JetBrains/skiko/pull/1301),
  [#1292](https://github.com/JetBrains/skiko/pull/1292)), and the Apple-native Metal redrawers now
  draw through `skiko-gpu`'s `GpuContext` ([#1374](https://github.com/JetBrains/skiko/pull/1374)),
  with Ganesh still the default.
- The AWT renderers Compose Desktop uses are all still Ganesh, with no Graphite switch yet.

Once Compose draws its windows with Graphite, Filament's Metal/Vulkan textures can be handed over as
Graphite `BackendTexture`s, and on Vulkan both sides can share one device on every OS, with no
D3D12 or GLX glue. Our targets are already split per API, so the move is one new target, not a
rewrite. It still needs Compose to expose the window's Graphite context publicly.

### Endgame: both halves on Dawn

Filament has an experimental WebGPU backend that runs natively through **Dawn** (behind a build
flag), and Graphite supports Dawn too. With both sides on one `WGPUDevice`, sharing is a texture
wrap on every OS, and the web path joins the same model.

| Layer    | Today                          | Target                  | Status |
|----------|--------------------------------|-------------------------|--------|
| skiko    | Ganesh (GL / D3D12 / Metal)    | Graphite (Metal / Vulkan / Dawn) | In progress: modules split, Apple-native Metal on `skiko-gpu`; AWT still Ganesh |
| Filament | OpenGL / Vulkan / Metal        | WebGPU / Dawn           | Experimental, behind a build flag |

### Track these

- **skiko: Graphite modules and AWT** — [#1245](https://github.com/JetBrains/skiko/pull/1245), [#1301](https://github.com/JetBrains/skiko/pull/1301), [#1374](https://github.com/JetBrains/skiko/pull/1374), [releases](https://github.com/JetBrains/skiko/releases)
- **JetBrains internship — Graphite backend support in Skiko** — https://internship.jetbrains.com/projects/1686
- **SKIKO-1151 — GPU texture interop for external renderers** (the public API that ends the reflection) — https://youtrack.jetbrains.com/issue/SKIKO-1151
- **SKIKO-549 — Vulkan bindings** — https://youtrack.jetbrains.com/issue/SKIKO-549/Vulkan-bindings
- **skiko #1274 — GLX → EGL on Linux** (breaks the GLX target; guarded) — https://github.com/JetBrains/skiko/pull/1274
- **Filament #2054 — WebGPU support** — https://github.com/google/filament/issues/2054
- **Filament BUILDING** (WebGPU build flag) — https://github.com/google/filament/blob/main/BUILDING.md
- **google/dawn — native WebGPU** — https://github.com/google/dawn
