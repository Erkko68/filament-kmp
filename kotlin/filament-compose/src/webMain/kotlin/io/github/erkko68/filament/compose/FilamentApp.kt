package io.github.erkko68.filament.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.ComposeViewport
import androidx.compose.ui.window.ComposeViewportConfiguration
import io.github.erkko68.filament.Filament
import kotlinx.browser.document
import org.w3c.dom.HTMLElement

/**
 * Entry point for Filament-powered Compose web apps.
 *
 * Handles the full lifecycle:
 * 1. Loads filament-kmp.wasm (see [io.github.erkko68.filament.Filament.initJs])
 * 2. Creates a full-viewport root element in the DOM
 * 3. Mounts a [ComposeViewport], set up by [configure], and renders [content]
 *
 * Usage:
 * ```kotlin
 * fun main() = FilamentApp { App() }
 * ```
 *
 * The hosting `index.html` only needs the application script: no `<div id="root">` or
 * `filament-kmp.js` tag is required.
 */
fun FilamentApp(
    configure: ComposeViewportConfiguration.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    Filament.initJs {
        val root = (document.createElement("div") as HTMLElement).apply {
            style.width = "100%"
            style.height = "100%"
            style.position = "relative"
            style.zIndex = "0"
        }
        document.body?.appendChild(root)
        ComposeViewport(root, configure) { content() }
    }
}
