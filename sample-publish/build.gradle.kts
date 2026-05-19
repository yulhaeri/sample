plugins {
    alias(libs.plugins.publish)
    signing
}

val projectName = rootProject.name
val githubUser = "yulhaeri"
val developerName = "yulhaeri"
val developerEmail = "yulhaeri@gmail.com"

val projectDisplayName = "Minecraft Plugin Library Sample"
val projectDescription = ""
val projectLicenseName = "GNU General Public License version 3"
val projectLicenseUrl = "https://opensource.org/licenses/GPL-3.0"

val githubBaseUrl = "https://github.com/$githubUser"
val projectUrl = "$githubBaseUrl/$projectName"

val scmConnection = "scm:git:git://github.com/$githubUser/$projectName.git"
val scmDeveloperConnection = "scm:git:ssh://github.com:$githubUser/$projectName.git"

publishing {
    repositories {
        mavenLocal()

        maven {
            name = "server"
            url = rootProject.uri(".server/libraries")
        }
    }

    publications {
        fun MavenPublication.setup(
            target: Project,
            extraArtifact: Any? = null,
        ) {
            artifactId = target.name

            from(target.components["java"])
            artifact(target.tasks.named("sourcesJar"))
            artifact(target.tasks.named("dokkaJar"))

            extraArtifact?.let(::artifact)
        }

        create<MavenPublication>("api") {
            setup(projectApi)
        }

        create<MavenPublication>("core") {
            setup(projectCore, coreReobfJar)
        }
    }
}

mavenPublishing {
    pom {
        name = projectDisplayName
        description = projectDescription
        url = projectUrl

        licenses {
            license {
                name = projectLicenseName
                url = projectLicenseUrl
            }
        }

        developers {
            developer {
                id = githubUser
                name = developerName
                email = developerEmail
                url = githubBaseUrl
                roles = listOf("developer")
                timezone = "Asia/Seoul"
            }
        }

        scm {
            connection = scmConnection
            developerConnection = scmDeveloperConnection
            url = projectUrl
        }
    }

    publishToMavenCentral()
}

signing {
    isRequired = true

    useInMemoryPgpKeys(
        providers.gradleProperty("signingKey").orNull,
        providers.gradleProperty("signingPassword").orNull,
    )

    sign(publishing.publications)
}

projectPlugin.tasks.named("clipJar") {
    dependsOn(
        tasks.named("publishApiPublicationToServerRepository"),
        tasks.named("publishCorePublicationToServerRepository"),
    )
}