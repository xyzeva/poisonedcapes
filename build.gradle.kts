plugins {
    id("java")
    id("de.eldoria.plugin-yml.bukkit") version "0.7.1"
    id("com.gradleup.shadow") version "9.0.0-beta12"
}

group = "ac.eva"
version = "1.0"

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven("https://repo.codemc.org/repository/maven-public")

}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.10-R0.1-SNAPSHOT")
    compileOnly("com.github.retrooper:packetevents-spigot:2.9.5")

    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")

    implementation("com.konghq:unirest-java-bom:4.4.5")
    implementation("com.konghq:unirest-java-core:4.4.5")
    implementation("com.konghq:unirest-modules-gson:4.4.5")

    implementation("org.incendo:cloud-core:2.0.0")
    implementation("org.incendo:cloud-annotations:2.0.0")
    implementation("org.incendo:cloud-paper:2.0.0-beta.10")
}

tasks {
    assemble {
        dependsOn(shadowJar)
    }

    shadowJar {
        mergeServiceFiles()
    }
}

bukkit {
    name = "poisonedcapes"
    description = "very silly exploit that allows for custom capes"
    authors = listOf("xyzeva", "Antonio32A")
    main = "ac.eva.poisonedcapes.PoisonedCapesPlugin"
    apiVersion = "1.20"

    depend = listOf("packetevents")
}
