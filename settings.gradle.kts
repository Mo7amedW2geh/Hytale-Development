pluginManagement {
    plugins {
        id("com.azuredoom.hytale-tools") version "1.+"
    }
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven {
            name = "AzureDoom Maven"
            url = uri("https://maven.azuredoom.com/mods")
        }
    }
}

rootProject.name = "HytaleDevelopment"

file("Plugins").listFiles()
    ?.filter { pluginDir ->
        pluginDir.isDirectory &&
            (pluginDir.resolve("build.gradle.kts").isFile || pluginDir.resolve("build.gradle").isFile)
    }
    ?.sortedBy { it.name }
    ?.forEach { pluginDir ->
        include(pluginDir.name)
        project(":${pluginDir.name}").projectDir = pluginDir
    }

// Each plugin remains buildable by itself. When included in this workspace, load its
// own metadata so the Hytale plugin sees the same values it gets from its local build.
gradle.beforeProject {
    val pluginPropertiesFile = file("gradle.properties")
    if (this != gradle.rootProject && pluginPropertiesFile.isFile) {
        pluginPropertiesFile.readLines().forEach { line ->
            val propertyLine = line.trim()
            if (propertyLine.isNotEmpty() && !propertyLine.startsWith("#") && !propertyLine.startsWith("!")) {
                val separator = propertyLine.indexOf('=')
                if (separator > 0) {
                    val name = propertyLine.substring(0, separator).trim()
                    val value = propertyLine.substring(separator + 1).trim()
                    when {
                        name.startsWith("org.gradle.") -> Unit
                        name == "group" -> group = value
                        name == "version" -> version = value
                        else -> extensions.extraProperties.set(name, value)
                    }
                }
            }
        }
    }

    if (this != gradle.rootProject) {
        listOf("hytaleHomeOverride", "injectServerJavadocsIntoSources", "generateAssetsBinary")
            .forEach { propertyName ->
                val sharedValue = gradle.rootProject.providers.gradleProperty(propertyName).orNull
                if (!sharedValue.isNullOrBlank()) {
                    extensions.extraProperties.set(propertyName, sharedValue)
                }
            }
    }
}
