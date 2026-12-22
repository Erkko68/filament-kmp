package io.github.erkko68.filament.gradle;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import javax.inject.Inject;
import org.gradle.api.NamedDomainObjectProvider;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.ModuleVersionIdentifier;
import org.gradle.api.attributes.Category;
import org.gradle.api.attributes.Usage;
import org.gradle.api.file.ArchiveOperations;
import org.gradle.api.file.FileTree;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.Sync;
import org.gradle.api.tasks.TaskProvider;
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension;
import org.jetbrains.kotlin.gradle.targets.js.ir.KotlinJsIrTarget;

/**
 * Serves filament-kmp.{js,wasm} with the app, and filamat-kmp.{js,wasm} when it depends on filamat: unpacks
 * the web-runtime jar of this plugin's version into the resources of every js and wasmJs target, as Compose
 * does with skiko.wasm.
 */
public abstract class FilamentPlugin implements Plugin<Project> {
    @Inject
    protected abstract ArchiveOperations getArchives();

    @Inject
    protected abstract ObjectFactory getObjects();

    @Override
    public void apply(Project project) {
        project.getPlugins().withId("org.jetbrains.kotlin.multiplatform", kgp -> configureWeb(project));
    }

    private void configureWeb(Project project) {
        // Add a dependency to filamentWebRuntime to override the version.
        NamedDomainObjectProvider<?> scope = project.getConfigurations().dependencyScope("filamentWebRuntime", c ->
                c.defaultDependencies(deps -> deps.add(project.getDependencies().create(
                        "io.github.erkko68.filament:web-runtime:" + version()))));
        NamedDomainObjectProvider<? extends Configuration> runtime =
                project.getConfigurations().resolvable("filamentWebRuntimeFiles", c -> {
                    c.extendsFrom((Configuration) scope.get());
                    c.attributes(a -> {
                        a.attribute(Usage.USAGE_ATTRIBUTE, getObjects().named(Usage.class, Usage.JAVA_RUNTIME));
                        a.attribute(Category.CATEGORY_ATTRIBUTE, getObjects().named(Category.class, Category.LIBRARY));
                    });
                });

        // filamat-kmp (~6.4 MB) only ships when a web target's runtime classpath has filamat.
        List<String> classpaths = new ArrayList<>();
        Provider<Boolean> usesFilamat = project.provider(() -> classpaths.stream()
                .map(project.getConfigurations()::findByName)
                .filter(Objects::nonNull)
                .flatMap(c -> c.getIncoming().getResolutionResult().getAllComponents().stream())
                .map(component -> component.getModuleVersion())
                .anyMatch(FilamentPlugin::isFilamat));

        ArchiveOperations archives = getArchives();
        TaskProvider<Sync> unpack = project.getTasks().register("unpackFilamentWebRuntime", Sync.class, t -> {
            t.getInputs().files(runtime);
            t.getInputs().property("filamat", usesFilamat);
            t.from(runtime.flatMap(c -> c.getIncoming().getFiles().getElements()).zip(usesFilamat, (jars, filamat) ->
                    jars.stream().map(jar -> {
                        FileTree files = archives.zipTree(jar.getAsFile());
                        return filamat ? files : files.matching(p -> p.exclude("filamat-kmp.*"));
                    }).toList()));
            t.exclude("META-INF/**");
            t.into(project.getLayout().getBuildDirectory().dir("filament/web-runtime"));
        });

        project.getExtensions().getByType(KotlinMultiplatformExtension.class).getTargets()
                .withType(KotlinJsIrTarget.class)
                .configureEach(target -> target.getCompilations()
                        .matching(c -> c.getName().equals("main"))
                        .configureEach(c -> {
                            classpaths.add(c.getRuntimeDependencyConfigurationName());
                            c.getDefaultSourceSet().getResources().srcDir(unpack);
                        }));
    }

    private static boolean isFilamat(ModuleVersionIdentifier id) {
        return id != null && id.getGroup().equals("io.github.erkko68.filament") && id.getName().equals("filamat");
    }

    private static String version() {
        try (InputStream in = FilamentPlugin.class.getResourceAsStream("/filament-plugin.properties")) {
            Properties properties = new Properties();
            properties.load(in);
            return properties.getProperty("version");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
