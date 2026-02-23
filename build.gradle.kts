plugins {
    kotlin("jvm") version "1.9.22"
    application
}

group = "com.nebulascope"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
}

application {
    mainClass.set("com.nebulascope.MainKt")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.nebulascope.MainKt"
    }
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
