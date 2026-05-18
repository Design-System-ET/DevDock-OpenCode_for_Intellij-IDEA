plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.5.0"
}

group = "com.design_system"
version = "1.0"

repositories {

    mavenCentral()

    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {

    intellijPlatform {

        intellijIdeaCommunity("2025.1")

        bundledPlugin("org.jetbrains.plugins.terminal")
    }
}

java {

    toolchain {

        languageVersion.set(JavaLanguageVersion.of(21))
    }
}