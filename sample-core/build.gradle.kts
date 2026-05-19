dependencies {
    api(projectApi)
}

val mainOutput = sourceSets.main.get().output

tasks {
    jar {
        archiveClassifier = "origin"
    }

    register<Jar>("coreDevJar") {
        from(mainOutput)
    }

    register<Jar>("coreReobfJar") {
        from(mainOutput)
    }
}