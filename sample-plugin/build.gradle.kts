import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion

dependencies {
    implementation(projectApi)
    compileOnly(rootProject.libs.command)
}

val pluginName =
    rootProject.name
        .split("-")
        .joinToString("") { it.replaceFirstChar(Char::uppercase) }

val packageName = rootProject.name.replace("-", "")

val paperVersion =
    rootProject.libs.versions.paper
        .get()
        .split(".")
        .take(2)
        .joinToString(".")
        .replace("-R0", "")

val pluginLibraries =
    configurations["implementation"].allDependencies
        .filterNot { it is ProjectDependency }
        .map { dependency ->
            val group = requireNotNull(dependency.group) { "group is null" }

            var name = dependency.name
            var version = dependency.version

            when {
                group == "org.jetbrains.kotlin" && version == null ->
                    version = getKotlinPluginVersion()

                group == "io.github.jeongtaehanim" ->
                    name = name.replace("-api", "-core")
            }

            requireNotNull(version) { "version is null" }
            require(version != "latest.release") { "version is latest.release" }

            "$group:$name:$version"
        }
        .distinct()
        .joinToString("\n  ") { "- '$it'" }

extra.apply {
    set("pluginName", pluginName)
    set("packageName", packageName)
    set("kotlinVersion", libs.versions.kotlin.get())
    set("paperVersion", paperVersion)
    set("pluginLibraries", pluginLibraries)
}

tasks {
    processResources {
        filesMatching("*.yml") {
            expand(project.properties)
            expand(extra.properties)
        }
    }

    val mainOutput = sourceSets.main.get().output

    fun registerJar(
        classifier: String,
        bundleProject: Project? = null,
        bundleTask: TaskProvider<Jar>? = null,
    ): TaskProvider<Jar> =
        register<Jar>("${classifier}Jar") {
            archiveBaseName = rootProject.name
            archiveVersion = ""
            archiveClassifier = classifier

            from(mainOutput)

            bundleProject?.let {
                from(it.sourceSets.main.get().output)
            }

            bundleTask?.let { jarTask ->
                dependsOn(jarTask)
                from(zipTree(jarTask.flatMap { it.archiveFile }))
                exclude("clip-plugin.yml")
                rename("bundle-plugin.yml", "plugin.yml")
            } ?: run {
                exclude("bundle-plugin.yml")
                rename("clip-plugin.yml", "plugin.yml")
            }
        }.also { jarTask ->
            register<Copy>(
                "test${classifier.replaceFirstChar(Char::uppercase)}Jar"
            ) {
                from(jarTask)
                into(rootProject.file(".server/plugins-$classifier"))
            }
        }

    registerJar("dev", projectApi, coreDevJar)
    registerJar("reobf", projectApi, coreReobfJar)
    registerJar("clip")
}