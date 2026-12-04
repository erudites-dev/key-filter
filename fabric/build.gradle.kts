plugins {
    id("multiloader-platform")
    id("net.fabricmc.fabric-loom-remap") version("1.19.+")
}

base {
    archivesName = "keyfilter-fabric"
}

val configurationCommonModJava: Configuration = configurations.create("commonJava") {
    isCanBeResolved = true
}
val configurationCommonModResources: Configuration = configurations.create("commonResources") {
    isCanBeResolved = true
}

repositories {
    maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
    configurationCommonModJava(project(path = ":common", configuration = "commonMainJava"))
    configurationCommonModResources(project(path = ":common", configuration = "commonMainResources"))
}

sourceSets.apply {
    main {
        compileClasspath += configurationCommonModJava
        runtimeClasspath += configurationCommonModJava
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${BuildConfig.MINECRAFT_VERSION}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${BuildConfig.FABRIC_LOADER_VERSION}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${BuildConfig.FABRIC_API_VERSION}")

    modCompileOnly("com.terraformersmc:modmenu:${BuildConfig.MODMENU_VERSION}")
}

loom {
    mixin {
        useLegacyMixinAp = false
    }

    runs {
        named("client") {
            client()
        }
    }
}

tasks {
    val modsDir = rootProject.layout.buildDirectory.dir("mods")

    jar {
        from(configurationCommonModJava)
    }

    remapJar {
        destinationDirectory.set(modsDir)
    }

    sourcesJar {
        from(project(":common").sourceSets["main"].allSource)
    }

    remapSourcesJar {
        destinationDirectory.set(modsDir.map { it.dir("sources") })
    }

    processResources {
        from(configurationCommonModResources)
    }
}
