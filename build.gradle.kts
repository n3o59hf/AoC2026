plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "lv.n3o.aoc2026"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass = "lv.n3o.aoc2026.MainKt"
}