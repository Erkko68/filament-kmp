// The wasm runtimes as a resources-only jar: the io.github.erkko68.filament Gradle plugin unpacks it into an
// app's web resources, the way Compose ships skiko.wasm.
plugins {
    `java-library`
    id("filament-publish")
}

tasks.jar {
    dependsOn(":web:stageFilamentWasm", ":web:stageFilamatWasm")
    from(rootProject.layout.projectDirectory.dir("web/build/filamentWasm"))
    from(rootProject.layout.projectDirectory.dir("web/build/filamatWasm"))
}
