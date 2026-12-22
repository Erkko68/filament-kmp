package io.github.erkko68.filament.filamat

/**
 * Loads filamat-kmp.wasm, adding `filamat-kmp.js` to the page if it isn't there. Call [MaterialBuilder.init] and build
 * materials only after [onReady] fires. Safe to call again.
 *
 * The compiler runs on a fixed 4 MB wasm stack: a very large shader can overflow it
 * ("memory access out of bounds"), leaving the module unusable until reload. Precompile such
 * materials with matc.
 */
fun MaterialBuilder.Companion.initJs(onReady: () -> Unit) {
    val _ = loadingFilamat.then { onReady(); null }
}
