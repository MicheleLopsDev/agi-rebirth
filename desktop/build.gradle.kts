import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Punto di ingresso per il PC: contiene solo la finestra, l'interfaccia sta in :shared-ui.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

val appVersion = libs.versions.app.version.get()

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
        jvmArgs("-Dagi.version=$appVersion")
        // jpackage non c'è nel Java di Android Studio: il pacchetto si fa con Temurin 21 (LTS),
        // che Gradle trova sul PC o scarica da solo.
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }.get().metadata.installationPath.asFile.absolutePath

        nativeDistributions {
            packageName = "AGI Rebirth"
            // jpackage vuole solo numeri.
            packageVersion = appVersion.substringBefore('-')
            description = "Interprete per le avventure Sierra AGI"
            vendor = "MicheleLopsDev"
            // Il Java incluso ha solo i moduli che servono; jdk.crypto.ec è per scaricare da GitHub.
            modules("java.desktop", "java.instrument", "jdk.crypto.ec", "jdk.unsupported")
            windows {
                iconFile.set(project.file("icons/icon.ico"))
            }
        }
    }
}

// Lo zip portabile: la cartella del programma con Java dentro, da scompattare e lanciare.
tasks.register<Zip>("packageZip") {
    dependsOn("createDistributable")
    from(layout.buildDirectory.dir("compose/binaries/main/app"))
    from(rootProject.file("LICENSE")) {
        into("AGI Rebirth")
        rename { "LICENSE.txt" }
    }
    archiveFileName.set("agi-rebirth-$appVersion-windows.zip")
    destinationDirectory.set(layout.buildDirectory.dir("dist"))
}
