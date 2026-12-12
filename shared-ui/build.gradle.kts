import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Interfaccia condivisa tra l'app Android e la versione PC.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    android {
        namespace = "io.github.michelelopsdev.agirebirth.ui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        // I caratteri OFL in composeResources arrivano anche nell'app Android.
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":engine-agi"))
            api(project(":content-pack"))
            // api perché App() è una funzione @Composable usata dalle app
            api(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

compose.resources {
    packageOfResClass = "io.github.michelelopsdev.agirebirth.ui.resources"
}
