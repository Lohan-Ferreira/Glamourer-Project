# Glamourer

A multi-loader mod for Minecraft 1.21.1 that adds the **Transformation Table** for copying armor and tool appearances and the **Paintress** for recoloring armor and tool textures.

## Project layout

- `common/` — shared Java code and resources used by both loaders
- `fabric/` — Fabric entrypoint, registrations, networking, client hooks, and mixins
- `neoforge/` — NeoForge entrypoint, registrations, networking, client hooks, and mixins

## Build

The build runs on Gradle 9.9.4 with a Java 25+ Gradle JVM (for example JDK 27), while the mod itself compiles with Java 21.

```bash
# Build both loader jars
./gradlew build

# Build only one loader
./gradlew :fabric:build
./gradlew :neoforge:build
```

Outputs:

- Fabric: `fabric/build/libs/glamourer-fabric-1.0.0.jar`
- NeoForge: `neoforge/build/libs/glamourer-neoforge-1.0.0.jar`

Run tasks:

```bash
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```
