# Hytale Development

This workspace keeps the reusable plugin starter and all of your plugins together. Each folder under `Plugins/` is an independent Gradle build, and the workspace includes those builds so IntelliJ can resolve their Gradle and Hytale APIs.

## Create a plugin

Run `createPlugin` from the workspace root in IntelliJ’s Gradle tab. The task asks for a plugin name in the running-task console. Use letters and numbers, starting with a letter. You can also pass `-PpluginName=PluginTwo` when running the task from a command line.

The task creates `Plugins/<PluginName>`, fills in the Gradle project name and mod ID, and leaves `Templates/HytalePluginTemplate/` unchanged.

## Set up a plugin

1. Open the generated folder under `Plugins/` in IntelliJ IDEA, or reload the workspace Gradle project to import it.
2. Use Java 25. JetBrains Runtime is recommended for hot reload and debugging.
3. Review `gradle.properties` and update the plugin metadata, including `group`, `manifest_group`, `mod_name`, `mod_id`, `main_class`, `mod_author`, `mod_description`, and `mod_url`.
4. If IntelliJ shows unresolved Gradle symbols, reload the workspace Gradle project so included builds are synced.

## Useful Gradle tasks

Run these from the plugin’s Gradle task list or from its folder with the wrapper:

```text
setupHytaleDev
runServer
runServer -Ddebug=true -Dhotswap=true
hytaleJvmDoctor
build
updatePluginManifest
```

On Windows, use `gradlew.bat`; on macOS or Linux, use `./gradlew`. Each standalone plugin keeps its own wrapper so it can be opened and built independently. The workspace root also has a wrapper for the `createPlugin` task.

The server may prompt you to authorize it on first run. For detailed build and test guidance, see the [HytaleModding plugin guide](https://hytalemodding.dev/en/docs/guides/plugin/build-and-test).

## Hytale Gradle Plugin

The template uses AzureDoom’s `com.azuredoom.hytale-tools` plugin. Plugin repositories and build settings are in each generated plugin’s `settings.gradle.kts`, `build.gradle.kts`, and `gradle.properties`.

The generated `manifest.json` is based on the metadata in `gradle.properties`. After changing manifest values, run `updatePluginManifest`.

For plugin configuration and task details, see the [Hytale Gradle Plugin documentation](https://github.com/AzureDoom/Hytale-Gradle-Plugin).

## Workspace layout

```text
Templates/HytalePluginTemplate/  Reusable starter files
Plugins/IronBuckets/             Existing plugin
Plugins/<PluginName>/            Plugins created by the Gradle task
```
