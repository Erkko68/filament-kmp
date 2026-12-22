// io.github.erkko68.filament: what an app applies so the library works without manual setup.
// Java, not Kotlin: a Kotlin plugin would need a stdlib no newer than the consumer's Gradle embeds.
plugins {
    `java-gradle-plugin`
    id("filament-publish")
}

dependencies {
    compileOnly(libs.kotlin.gradlePlugin)
}

java {
    val release = JavaVersion.toVersion(libs.versions.jvm.target.get())
    sourceCompatibility = release
    targetCompatibility = release
}

gradlePlugin {
    plugins.create("filament") {
        id = "io.github.erkko68.filament"
        implementationClass = "io.github.erkko68.filament.gradle.FilamentPlugin"
    }
}

// The plugin asks for the runtime of its own version.
tasks.processResources {
    val version = project.version.toString()
    inputs.property("version", version)
    filesMatching("filament-plugin.properties") { expand("version" to version) }
}
