package io.github.erkko68.filament.filamat

import io.github.erkko68.filament.wasm.FilamentModule
import io.github.erkko68.filament.wasm.instantiateRuntime
import kotlin.js.Promise

// filamat-kmp.wasm: the runtime material compiler, a separate module from filament-kmp.wasm (it
// shares no pointers with the engine). Loaded like it, from `filamat-kmp.js` next to the page.

private var instance: FilamentModule? = null

/** The loaded filamat-kmp.wasm instance; valid once [MaterialBuilder.initJs] has called back. */
internal val filamatWasm: FilamentModule
    get() = instance ?: (published() ?: error("filamat-kmp.wasm is not loaded: wait for MaterialBuilder.initJs")).also { instance = it }

internal val loadingFilamat: Promise<FilamentModule> by lazy {
    published()?.let { m -> Promise { resolve, _ -> resolve(m) } }
        ?: instantiateRuntime("filamat-kmp.js", "createFilamatModule").then { m -> publish(m); m }
}

private fun published(): FilamentModule? = js("globalThis.filamatKmp || null")
private fun publish(module: FilamentModule): Unit = js("globalThis.filamatKmp = module")
