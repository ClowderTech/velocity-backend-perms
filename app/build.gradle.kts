import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission

plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
}

group = "com.clowdertech"
version = property("pluginVersion").toString()

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven {
        name = "velocity-snapshots"
        url = uri("https://nexus.velocitypowered.com/repository/velocity-snapshots/")
    }
    maven {
        name = "mojang-libs"
        url = uri("https://libraries.minecraft.net")
    }
}

dependencies {
    compileOnly("com.velocitypowered:velocity-api:4.3.2-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:4.3.2-SNAPSHOT")
    compileOnly("net.luckperms:api:5.5")
    implementation("org.reflections:reflections:0.10.2")
    implementation("io.arxila.javatuples:javatuples:2.0.1")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.shadowJar {
    archiveBaseName.set("velocity-backend-perms")
    archiveVersion.set("")
    archiveClassifier.set("")
    mergeServiceFiles()
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest { 
        attributes["Main-Class"] = "com.clowdertech.velocitybackendperms.Main"
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("velocity-plugin.json") {
        expand("version" to project.version)
    }
}

tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true

    eachFile {
        permissions {
        val isExec =
            Files.getPosixFilePermissions(file.toPath()).contains(PosixFilePermission.OWNER_EXECUTE)
        unix(if (isExec) "755" else "644")
        }
    }
    dirPermissions { unix("755") }
}

tasks.named("build") { dependsOn("shadowJar") }

