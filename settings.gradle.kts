rootProject.name = "HytaleDevelopment"

// Treat each plugin as an included build so IntelliJ imports its Gradle classpath too.
file("Plugins").listFiles()
    ?.filter { pluginDir ->
        pluginDir.isDirectory &&
            (pluginDir.resolve("settings.gradle.kts").isFile || pluginDir.resolve("settings.gradle").isFile)
    }
    ?.forEach { pluginDir -> includeBuild(pluginDir) }
