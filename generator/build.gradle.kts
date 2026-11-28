plugins {
    kotlin("jvm") version "2.4.21"
}

group = "com.llamalad7"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.ow2.asm:asm-tree:9.11.1")
    implementation("org.ow2.asm:asm-commons:9.11.1")
    implementation("org.ow2.asm:asm-util:9.11.1")
}

kotlin {
    jvmToolchain(25)
}

tasks.register<JavaExec>("genTests") {
    mainClass = "com.llamalad7.mixintests.gen.GeneratorKt"
    classpath = sourceSets.main.get().runtimeClasspath
    systemProperty("mixintests.gen.output_dir", rootProject.projectDir.absolutePath)
}