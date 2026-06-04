plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.16.0"
}

group = "com.design_system"
version = "2.1.0"

repositories {

    mavenCentral()

    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {

    intellijPlatform {

        intellijIdea("2026.1.2")

        bundledPlugin("org.jetbrains.plugins.terminal")
    }
}

java {

    toolchain {

        languageVersion.set(JavaLanguageVersion.of(25))
    }
}