import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// L'interprete in Kotlin puro: niente Android, niente Compose, così gira sul telefono e sul PC.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    android {
        namespace = "io.github.michelelopsdev.agirebirth.engine"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            // Le logiche possono aspettare un tasto (suspend): i test le fanno girare con runBlocking.
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
