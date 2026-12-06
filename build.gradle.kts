plugins {
    id("com.azuredoom.hytale-workspace") version "1.+"
}

val pluginProjects = subprojects.map { it.path }
val workspaceHost = findProject(":IronBuckets")?.path ?: pluginProjects.firstOrNull()

hytaleWorkspace {
    modProjects = pluginProjects
    hostProject = workspaceHost
    generatedSourcesRepoDirectory = layout.buildDirectory.dir("generated-sources-shared").get().asFile
}

tasks.register("setupHytaleDev") {
    group = "hytale"
    description = "Prepares shared Hytale development files using the workspace host plugin."
    if (workspaceHost != null) {
        dependsOn("$workspaceHost:setupHytaleDev")
    } else {
        doLast { throw GradleException("Create a plugin under Plugins before setting up Hytale development.") }
    }
}

tasks.register("runServer") {
    group = "hytale"
    description = "Runs one Hytale server with every workspace plugin loaded."
    dependsOn("runAllMods")
}

tasks.register("createPlugin") {
    group = "hytale development"
    description = "Creates a new plugin from Templates/HytalePluginTemplate."

    doLast {
        val configuredName = project.providers.gradleProperty("pluginName").orNull?.trim()
        val pluginName = configuredName?.takeIf { it.isNotEmpty() } ?: run {
            logger.lifecycle("Enter a name for the new plugin:")
            System.`in`.bufferedReader().readLine()?.trim().orEmpty()
        }
        require(pluginName.isNotEmpty()) { "A plugin name is required." }
        require(pluginName.matches(Regex("[A-Za-z][A-Za-z0-9]*"))) {
            "Plugin name must start with a letter and contain only letters and numbers."
        }

        val templateDir = layout.projectDirectory.dir("Templates/HytalePluginTemplate").asFile
        val destination = layout.projectDirectory.dir("Plugins/$pluginName").asFile
        require(!destination.exists()) {
            "Plugin folder already exists: ${destination.absolutePath}"
        }
        require(templateDir.isDirectory) {
            "Plugin template directory not found: ${templateDir.absolutePath}"
        }

        project.copy {
            from(templateDir)
            into(destination)
            rename { fileName ->
                when (fileName) {
                    "build.gradle.kts.template" -> "build.gradle.kts"
                    "settings.gradle.kts.template" -> "settings.gradle.kts"
                    "gradle.properties.template" -> "gradle.properties"
                    else -> fileName
                }
            }
        }

        val settingsFile = destination.resolve("settings.gradle.kts")
        val settingsText = settingsFile.readText()
        require(Regex("(?m)^rootProject\\.name = .*").containsMatchIn(settingsText)) {
            "Template settings.gradle.kts is missing rootProject.name."
        }
        settingsFile.writeText(
            settingsText.replace(
                Regex("(?m)^rootProject\\.name = .*$"),
                "rootProject.name = \"$pluginName\""
            )
        )

        val propertiesFile = destination.resolve("gradle.properties")
        propertiesFile.writeText(
            propertiesFile.readText()
                .replace("mod_name = Replace Me", "mod_name = $pluginName")
                .replace("mod_id = ExamplePlugin", "mod_id = $pluginName")
        )

        logger.lifecycle("Created plugin at ${destination.absolutePath}")
    }
}
