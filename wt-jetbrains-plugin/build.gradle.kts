import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm") version "2.3.21"
    id("org.jetbrains.intellij.platform") version "2.15.0"
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

kotlin {
    // IntelliJ 2025.3 bundles JBR 21, so the plugin must ship JVM 21 bytecode.
    // Since IntelliJ Platform Gradle Plugin 2.15 the Kotlin jvmTarget follows the
    // toolchain, so the toolchain itself must be 21 (an explicit jvmTarget is ignored).
    // Bump to 25 when targeting 2026.1+ (JBR 25).
    jvmToolchain(21)
    compilerOptions {
        // kotlin.stdlib.default.dependency=false, so at runtime the plugin uses the
        // Kotlin stdlib bundled with the IDE (2.2.20 in 2025.3). Cap the API version
        // so a newer compiler can't emit references to stdlib classes the IDE lacks.
        // Raise together with pluginSinceBuild.
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea(providers.gradleProperty("platformVersion"))

        bundledPlugin("Git4Idea")
        bundledPlugin("org.jetbrains.plugins.terminal")

        testFramework(TestFrameworkType.Platform)
    }

    testImplementation("junit:junit:4.13.2")
}

intellijPlatform {
    pluginConfiguration {
        name = providers.gradleProperty("pluginName")
        version = providers.gradleProperty("pluginVersion")

        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
            untilBuild = providers.gradleProperty("pluginUntilBuild")
        }
    }

    pluginVerification {
        ides {
            recommended()
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks {
    runIde {
        jvmArgs("-Xmx2g")
        systemProperty("idea.is.internal", "true")
    }

    test {
        systemProperty("idea.home.path", layout.buildDirectory.dir("idea-sandbox").get().asFile.absolutePath)
    }
}
