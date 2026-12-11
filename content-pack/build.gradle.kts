import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

// Riconoscimento e installazione dei giochi e, più avanti, pacchetti di traduzione.
// Kotlin puro: niente dipendenze da Android, così gira sul PC e sul telefono.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    android {
        namespace = "io.github.michelelopsdev.agirebirth.content"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":engine-agi"))
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Il test sulla copia vera del gioco legge la cartella da local.properties, che non va su git.
tasks.named<Test>("jvmTest") {
    val localProperties = rootProject.file("local.properties")
    if (localProperties.exists()) {
        val properties = Properties()
        localProperties.inputStream().use { properties.load(it) }
        properties.getProperty("agi.game.dir")?.let { path ->
            systemProperty("agi.game.dir", rootProject.file(path).absolutePath)
        }
    }
}
