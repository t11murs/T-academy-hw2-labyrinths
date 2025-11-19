plugins {
    kotlin("jvm") version "2.2.0"
    application
    id("com.diffplug.spotless") version "6.25.0"
}

group = "academy"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    implementation("info.picocli:picocli:4.7.0")

    implementation("org.slf4j:slf4j-api:2.0.13")
    implementation("org.slf4j:slf4j-simple:2.0.13")

    implementation("com.fasterxml.jackson.core:jackson-databind:2.16.1")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.16.1")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.16.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("maze.cli.ApplicationKt")
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    archiveBaseName.set("hw-2-labyrinths")
    archiveVersion.set("1.0")

    manifest {
        attributes["Main-Class"] = "maze.cli.ApplicationKt"
    }
}

tasks.build {
    dependsOn(tasks.jar)
}

kotlin {
    jvmToolchain(17)
}

spotless {
    kotlin {
        ktlint("0.50.0")
    }
    kotlinGradle {
        target("*gradle.kts", "buildSrc/**/*.kt")
        ktlint("0.50.0")
    }
}
