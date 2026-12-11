import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Punto di ingresso per il PC: contiene solo la finestra, l'interfaccia sta in :shared-ui.
// Il pacchetto portabile con jpackage si aggiunge alla fase delle release, come negli altri progetti.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":shared-ui"))
    implementation(compose.desktop.currentOs)
    testImplementation(libs.kotlin.test)
}

compose.desktop {
    application {
        mainClass = "io.github.michelelopsdev.agirebirth.desktop.MainKt"
    }
}
