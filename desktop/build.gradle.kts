import java.util.Properties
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
    // Le schermate della finestra si fanno con il test di Compose, come in Open Mutant Rebirth.
    testImplementation(compose.desktop.uiTestJUnit4)
}

// Come in :tools-extractor, la cartella del gioco si legge da local.properties: senza, il test non fa nulla.
tasks.test {
    val localProperties = rootProject.file("local.properties")
    if (localProperties.exists()) {
        val properties = Properties()
        localProperties.inputStream().use { properties.load(it) }
        for (name in listOf("agi.game.dir", "agi.translation")) {
            properties.getProperty(name)?.let { path -> systemProperty(name, rootProject.file(path).absolutePath) }
        }
    }
    systemProperty("agi.build.dir", rootProject.layout.buildDirectory.get().asFile.absolutePath)
}

compose.desktop {
    application {
        mainClass = "io.github.michelelopsdev.agirebirth.desktop.MainKt"
        // Per provare la traduzione con :desktop:run prima che ci siano i pacchetti (blocco 8d).
        val localProperties = rootProject.file("local.properties")
        if (localProperties.exists()) {
            val properties = Properties()
            localProperties.inputStream().use { properties.load(it) }
            properties.getProperty("agi.translation")?.let { jvmArgs("-Dagi.translation=${rootProject.file(it).absolutePath}") }
        }
    }
}
