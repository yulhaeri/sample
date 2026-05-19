plugins {
    idea
    alias(libs.plugins.kotlin)
    alias(libs.plugins.dokka) apply false
    alias(libs.plugins.serialization) apply false
    alias(libs.plugins.publish) apply false
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

allprojects {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

subprojects {
    val kotlinPluginId = rootProject.libs.plugins.kotlin.get().pluginId
    val serializationPluginId = rootProject.libs.plugins.serialization.get().pluginId

    apply(plugin = kotlinPluginId)
    apply(plugin = serializationPluginId)

    repositories {
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    dependencies {
        compileOnly(rootProject.libs.paper)

        implementation(kotlin("stdlib"))
        implementation(kotlin("reflect"))

        implementation(rootProject.libs.serializationJson)
        implementation(rootProject.libs.serializationProtobuf)
    }
}

configure(listOf(projectApi, projectCore)) {
    val dokkaPluginId = rootProject.libs.plugins.dokka.get().pluginId

    apply(plugin = dokkaPluginId)

    tasks {
        register<Jar>("sourcesJar") {
            archiveClassifier = "sources"
            from(sourceSets.main.get().allSource)
        }

        register<Jar>("dokkaJar") {
            archiveClassifier = "javadoc"
            dependsOn("dokkaHtml")
            from(layout.buildDirectory.dir("dokka/html"))
        }
    }
}

tasks {
    register<DefaultTask>("setupModules") {
        doLast {
            val defaultPrefix = "sample"
            val projectPrefix = rootProject.name

            if (defaultPrefix != projectPrefix) {
                fun rename(suffix: String) {
                    val from = "$defaultPrefix-$suffix"
                    val to = "$projectPrefix-$suffix"
                    file(from).takeIf { it.exists() }?.renameTo(file(to))
                }

                rename("api")
                rename("core")
                rename("dongle")
                rename("plugin")
                rename("publish")
            }
        }
    }
}

idea {
    module {
        excludeDirs.add(file(".server"))
        excludeDirs.addAll(allprojects.map { it.layout.buildDirectory.get().asFile })
        excludeDirs.addAll(allprojects.map { it.file(".gradle") })
    }
}