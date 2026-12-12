# Versioni di prova

*Scritto il 12 dicembre 2026. Ultima fase: Informazioni, APK e versione per PC, con le stesse scelte di [Z-Machine Rebirth](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/21-release.md).*

## Cosa si pubblica

Una *pre-release* nella pagina [Releases](https://github.com/MicheleLopsDev/agi-rebirth/releases), con il tag `v<versione>` sul sorgente corrispondente (lo chiede la GPL) e l'impronta SHA-256 di ogni file nelle note.

| File | Per chi |
| --- | --- |
| `agi-rebirth-<versione>.apk` | Android 6.0 o successivo. È l'APK di debug: va bene per provare, non per il Play Store |
| `agi-rebirth-<versione>-windows.zip` | Windows a 64 bit. Java è incluso |

Nessuno dei due contiene il gioco o la traduzione.

## Come si installa

**Telefono:** si apre l'APK e si consente l'installazione da origini sconosciute. Alla prima apertura si sceglie la cartella con i file del gioco, poi la lingua.

**PC:** si scompatta lo zip in una cartella qualunque e si lancia `AGI Rebirth.exe`. Il programma non è firmato: se Windows mostra "Windows ha protetto il PC", si sceglie **Ulteriori informazioni** e poi **Esegui comunque**. Partite e traduzioni stanno in `%APPDATA%\AgiRebirth`.

## La schermata Informazioni

Si apre dall'elenco dei giochi. Mostra versione, licenza GPLv3 con il testo completo, indirizzo del sorgente, nota sui marchi e crediti. I crediti stanno in `content-pack/src/commonMain/resources/credits.json`, i testi delle licenze in `resources/licenses/`. Chi aggiunge una libreria o un asset aggiunge lì una voce.

## Come si prepara

La versione sta in un punto solo, `gradle/libs.versions.toml` (`app-version` e `app-versionCode`).

```powershell
.\gradlew.bat test :app:assembleDebug :desktop:packageZip
```

L'APK esce in `app/build/outputs/apk/debug/`, lo zip in `desktop/build/dist/`. Lo zip si fa con Java 21 di Temurin, perché quello di Android Studio non ha `jpackage`.

## Versioni

| Versione | Data | Contenuto |
| --- | --- | --- |
| 0.1.0-test | 12 dicembre 2026 | Larry 1 completo, su Android e Windows; traduzione italiana da scaricare, con il quiz italiano |
