# Versioning, Stability & API Shape

## Versioning

Releases are plain `X.Y.Z`:

- **`X.Y.0` (minor)** — the normal release channel. New upstream **Filament feature releases** (1.73 → 1.74 → …) land here, along with new bindings and wrapper API additions. A minor may break API as described below; every break is listed in the [changelog](../../CHANGELOG.md), with a guide in [docs/migration](../migration/) when code has to change. When Filament bumps its material version, recompile your `.filamat` files with the matching `matc`.
- **`X.Y.Z` (patch)** — no API surface change: bug fixes in the wrapper, and upstream point releases picked up without binding anything new. Safe to pick up without reading anything.
- **`X.0.0` (major)** — reserved for maturity milestones and very large changes (a stabilized public API, a full architectural rework). Routine upstream tracking never triggers a major bump — expect minor releases to keep flowing for as long as Filament keeps releasing.

All `io.github.erkko68.filament:*` artifacts share one version and must be upgraded together. The project is actively maintained long-term and tracks upstream Filament releases as they are published (see [Upgrading the Filament Version](../internals/upgrading-filament.md) for the process). Larger technical direction — like zero-copy GPU sharing with Compose — lives in the [Roadmap](../../ROADMAP.md).

## What may change

- **The bindings** (`filament`, `gltfio`, `filament-utils`, …) follow Filament's C++ headers, so they change when upstream does: the minor that picks up a feature release carries its renames and removals. Beyond that they change only to match the headers more closely.
- **`filament-compose`** covers the common path (load a model, light it, frame it, tap it, animate it, capture it) and is mostly complete. Its API changes when a real pain point or a badly designed area turns up, from an issue, user feedback or our own use, and each change is kept small and focused.
- **Opt-in APIs** — anything behind an `@Experimental…` annotation (such as `@ExperimentalGpuToGpuFrameSharing`) is still taking shape and may change in any minor release.

## API shape

The public API follows **Filament's C++ API**, the one [Filament's documentation](https://google.github.io/filament/Filament.md.html) and headers describe: the same classes, method names, owners and default values, on every platform. Adapted to Kotlin only where Kotlin has its own shape:

- **Kotlin properties** for getter/setter pairs and zero-argument getters (`view.scene`, `camera.focusDistance`, `engine.backend`, `engine.transformManager`, `engine.isPaused`); calls that take arguments or do work stay methods (`engine.getFeatureFlag(name)`, `engine.setActiveFeatureLevel(level)`).
- **Nullable results** where C++ can fail (`Engine.create()`, `Material.Builder.build()`), `AutoCloseable` on self-destroying types, overloads instead of per-type names (`engine.destroy(view)`, `engine.isValid(material)`).
- **Nothing invented**: no wrappers C++ doesn't have. Conveniences live in the optional **Compose DSL**, which keeps the raw `Engine` reachable through `FilamentEffect`.

How that API is produced, from C++ headers to a generated C API to Kotlin, is in [The Generated C API](../internals/c-api.md).

---

[← Back to docs](../README.md)
