# Sessione 1: scheletro e importazione del gioco

*Scritto l'11 dicembre 2026.* Prima sessione di sviluppo, fase 0 dell'[Architettura](06-architettura.md#6-piano-a-fasi). Si crea lo scheletro per Android Studio. Poi, sul PC, si sceglie la cartella del gioco: l'app controlla che sia la versione supportata e la copia nella sua cartella dei dati. L'interprete non parte ancora.

Qui sotto ci sono la lista di classi e risorse e il piano in blocchi brevi. **Il maintainer sceglie quelle che vuole scrivere**: per quelle riceve una traccia (cosa fa, ingressi e uscite, casi limite, test) e poi una revisione. Il resto lo scrive l'assistente.

## 1. Cosa deve succedere

1. Sul PC l'utente apre l'app e preme **Scegli la cartella del gioco**.
2. Sceglie la cartella con i file di Larry, quella che contiene `logdir`.
3. L'app legge i file e controlla nomi, dimensioni e impronte SHA-256 con la versione supportata ([Analisi](05-analisi-formato-e-larry.md#impronte-dei-file-che-si-usano)).
4. Se è tutto giusto copia **solo i 9 file dei dati** nella sua cartella dei dati e mostra **Gioco installato**. Altrimenti dice quali file mancano o sono diversi, e non copia nulla. Il controllo è **bloccante**, come negli altri progetti.
5. Alla riapertura l'app trova il gioco già installato, senza ricontrollare.

**Il controllo è sui singoli file, non sull'archivio**, come in Open Mutant Rebirth: lo stesso gioco circola in archivi diversi. I nomi si confrontano senza badare a maiuscole e minuscole, perché la nostra copia li ha in minuscolo e il DOS li scrive in maiuscolo. I file in più (interprete originale, `.ovl`, salvataggi) si ignorano e non si copiano.

Su Android la stessa logica arriverà alla fase 8. Cambierà solo la scelta della cartella (Storage Access Framework).

## 2. Scheletro del progetto

| File | Contenuto |
| --- | --- |
| `settings.gradle.kts` | `rootProject.name = "agi-rebirth"` e i sei moduli |
| `build.gradle.kts` | I plugin dichiarati una volta sola, come negli altri progetti |
| `gradle/libs.versions.toml` | Quello copiato, più kotlinx-coroutines 1.11.0 come in Open Mutant Rebirth |
| `engine-agi`, `content-pack`, `shared-ui` | Moduli Kotlin Multiplatform (Android + JVM) |
| `desktop` | Compose Desktop con `main()` e una finestra |
| `app` | App Android con `MainActivity` e la stessa schermata |
| `tools-extractor` | Kotlin JVM da riga di comando |
| `.run/desktop.run.xml` | Configurazione **desktop** pronta in Android Studio, come in Open Mutant Rebirth |

I file di build si copiano da Open Mutant Rebirth, che ha la stessa struttura e le stesse versioni, cambiando nomi e pacchetto (`io.github.michelelopsdev.agirebirth`).

## 3. Classi

La colonna **Riuso** dice da dove si parte. Molte classi esistono già in Open Mutant Rebirth e cambiano solo nei nomi.

| # | Classe | Modulo | Cosa fa | Riuso | Difficoltà |
| --- | --- | --- | --- | --- | --- |
| 1 | `GameFiles` | `:engine-agi` | I file del gioco in memoria, con i nomi confrontati senza maiuscole: `read`, `has`, `names`, `copy` | Open Mutant, `GameFiles` | Facile |
| 2 | `Sha256` | `:content-pack` | Impronta SHA-256 di un array di byte, in esadecimale minuscolo; `expect`/`actual` di poche righe con `MessageDigest` | Open Mutant, uguale | Facile |
| 3 | `SupportedGame` | `:content-pack` | Un gioco supportato letto da `supported-games.json`: id, titolo, versione dell'interprete, file con dimensione e impronta | Open Mutant, con un elenco di giochi invece di uno solo | Facile |
| 4 | `GameVerifier` | `:content-pack` | Confronta i file letti con i giochi supportati. Risultato: `Recognized(gioco)`, `MissingFiles(nomi)`, `DifferentFiles(nomi)`, `NotAnAgiGame` (manca `logdir`) | Open Mutant, più il caso `NotAnAgiGame` | Media |
| 5 | `GameInstaller` | `:content-pack` | Se la verifica passa, copia solo i file dei dati in `games/<id>/` e scrive `game.properties` con versione e data; dice se il gioco è già installato | Open Mutant | Media |
| 6 | `DataFolder` | `:desktop` | Cartella dei dati: `%APPDATA%\AgiRebirth` su Windows, `~/Library/Application Support/AgiRebirth` su macOS, `~/.local/share/agi-rebirth` su Linux | Open Mutant | Facile |
| 7 | `FolderPicker` | `:desktop` | Finestra di sistema "Scegli cartella" (`JFileChooser` in modalità cartelle) | Open Mutant, uguale | Facile |
| 8 | `GameFolderReader` | `:desktop` | Legge i file di una cartella del PC in un `GameFiles`, ignorando le sottocartelle | Open Mutant, uguale | Facile |
| 9 | `ImportScreen` | `:shared-ui` | Schermata Compose: pulsante e stato (nessun gioco, verifica in corso, installato, errore con l'elenco dei file) | Open Mutant | Media |
| 10 | `App` | `:shared-ui` | Mostra `ImportScreen` se il gioco non è installato, altrimenti una schermata nera di prova con "Gioco installato: Leisure Suit Larry" | Nuova | Facile |
| 11 | `Main` | `:tools-extractor` | `--verify <cartella>` stampa il risultato di `GameVerifier`; `--hashes <cartella>` stampa nomi, dimensioni e impronte nel formato di `supported-games.json` | Open Mutant | Facile |

Niente framework: gli oggetti si creano in `main()` e in `App` e si passano a mano.

## 4. Risorse

| Risorsa | Dove | Contenuto |
| --- | --- | --- |
| `supported-games.json` | `:content-pack`, risorse comuni | Un gioco, `lsl1`: titolo, interprete AGI 2.440, i 9 file (`logdir`, `picdir`, `viewdir`, `snddir`, `object`, `words.tok`, `vol.0`, `vol.1`, `vol.2`) con byte e SHA-256, presi dalla tabella dell'[Analisi](05-analisi-formato-e-larry.md#impronte-dei-file-che-si-usano) |
| Testi della schermata | `:shared-ui` | In italiano, scritti nel codice per ora |
| `local.properties` | radice, fuori da git | `agi.game.dir=games/lsl1/gioco`, per il test con la copia vera |

Il JSON si legge con **kotlinx.serialization** 1.12.0.

## 5. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| `GameFiles` trova `LOGDIR` anche se il file si chiama `logdir` | `:engine-agi` | No |
| `GameFiles.copy` non condivide i byte con l'originale | `:engine-agi` | No |
| L'impronta di "abc" è quella nota dello standard SHA-256 | `:content-pack` | No |
| `supported-games.json` si legge e `lsl1` ha 9 file | `:content-pack` | No |
| `GameVerifier` dice quali file mancano (cartella finta) | `:content-pack` | No |
| `GameVerifier` dice quali file sono diversi (cartella finta) | `:content-pack` | No |
| `GameVerifier` risponde `NotAnAgiGame` se manca `logdir` | `:content-pack` | No |
| `GameVerifier` ignora i file in più (`agi`, `lllllsg.1`) | `:content-pack` | No |
| `GameInstaller` non copia nulla se la verifica fallisce | `:content-pack` | No |
| `GameInstaller` copia solo i 9 file dei dati | `:content-pack` | No |
| La copia del maintainer è riconosciuta | `:tools-extractor` | Sì: percorso da `local.properties`; se manca, il test non fa nulla |

## 6. Casi limite

- Nomi in maiuscolo o in minuscolo: si confrontano senza badarci.
- Cartella con file in più (interprete, `.ovl`, salvataggi, icone): si ignorano e non si copiano.
- Cartella sbagliata, per esempio quella sopra il gioco: "Non trovo `logdir` in questa cartella".
- Cartella di un altro gioco AGI: "Gioco AGI non ancora supportato". Con `--hashes` si possono ricavare le impronte per aggiungerlo.
- Gioco già installato e nuova importazione: si sovrascrive solo dopo una verifica riuscita.

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 1a | Scheletro: Gradle, sei moduli vuoti, finestra di prova sul PC, `:app` che si compila | La finestra si apre da Android Studio con la configurazione **desktop** |
| 1b | Classi 1-5 e `supported-games.json`, con i test | `gradlew test` passa |
| 1c | Classi 6-11: finestra di importazione e `--verify`/`--hashes` | Sul tuo PC: scegli `games/lsl1/gioco` e vedi **Gioco installato** |

## 8. Da scegliere

Il maintainer indica i numeri delle classi che vuole scrivere lui, per esempio "1, 4". Per allenarsi consiglio **1 `GameFiles`** (strutture dati di base) e **4 `GameVerifier`** (logica con risultati diversi e test). Se il maintainer dice "fai tutto tu", le scrive l'assistente.

Scelta del maintainer: **fai tutto tu**.

## 9. Implementazione

### Blocco 1a (fatto)

- `settings.gradle.kts` e `build.gradle.kts` come in Open Mutant Rebirth, con i sei moduli.
- Version catalog: aggiunto kotlinx-coroutines 1.11.0.
- `engine-agi` e `content-pack` per ora senza codice. `shared-ui` ha `App()`, una schermata nera con la scritta "AGI Rebirth", e la classe delle risorse in `io.github.michelelopsdev.agirebirth.ui.resources` per i caratteri OFL.
- `desktop`: finestra di 640x400. Il pacchetto con jpackage arriverà con le release.
- `app`: `MainActivity` con la stessa schermata, senza icona per ora.
- `tools-extractor`: `Main` che stampa solo una riga.
- `.run/desktop.run.xml`: configurazione **desktop** in Android Studio.
- `local.properties` (fuori da git): `sdk.dir` e `agi.game.dir=games/lsl1/gioco`.

Prova dell'assistente: `gradlew :desktop:compileKotlin :app:assembleDebug :tools-extractor:run test` passa con il Java di Android Studio.

### Blocco 1b (fatto)

- `GameFiles` (`:engine-agi`): nomi senza maiuscole, copia indipendente. Rispetto a Open Mutant non ha `onChange`, che serviva ai salvataggi di quel gioco.
- `Sha256`, `ResourceReader`, `FileStorage` (`:content-pack`): `expect`/`actual` per PC e Android, come in Open Mutant.
- `SupportedGame`: `supported-games.json` contiene un **elenco** di giochi (per ora solo `lsl1`, con i 9 file), così aggiungere un gioco AGI vuol dire aggiungere un elemento.
- `GameVerifier`: rispetto alla lista ha un risultato in più, `UnsupportedGame` (c'è `logdir` ma nessun file coincide), oltre a `NotAnAgiGame`. Per dire cosa manca sceglie il gioco con più file uguali.
- `GameInstaller`: copia solo i file dei dati in `games/<id>/` e scrive `game.properties` (id, interprete, data); `installedGames()` e `installedFiles(gioco)`.
- 24 test: 6 per `GameFiles`, 2 per SHA-256, 2 per `supported-games.json`, 8 per `GameVerifier`, 6 per `GameInstaller`.

Il test sulla copia vera di Larry arriva nel blocco 1c, insieme a `GameFolderReader`.

### Blocco 1c (fatto)

- `GameFolderReader` (`readGameFolder`) sta in `:content-pack`, nella parte per il PC, e non in `:desktop`: serve anche a `:tools-extractor`, come in Open Mutant.
- `DataFolder`, `FolderPicker`, `Main` del PC: cartella dei dati `AgiRebirth`, finestra "Scegli cartella" con l'aspetto del sistema.
- `ImportScreen` e `App`: un messaggio per ogni risultato della verifica. Su Android il pulsante non c'è ancora: l'app dice che la scelta della cartella arriva più avanti (fase 8).
- `tools-extractor`: `--verify <cartella>` e `--hashes <cartella>`. `--hashes` elenca solo i file dei dati AGI (indici, `object`, `words.tok`, volumi in ordine di numero), già nel formato di `supported-games.json`.
- Test: `GameFolderReader` (2), `hashesJson` (2), la copia vera di Larry (1). In tutto **29 test**.

Prove dell'assistente sulla copia del maintainer:

| Comando | Risultato |
| --- | --- |
| `--verify games/lsl1/gioco` | Riconosciuto: Leisure Suit Larry in the Land of the Lounge Lizards (AGI 2.440) |
| `--verify games/lsl1` | Non è un gioco AGI: manca logdir |
| `--hashes games/lsl1/gioco` | Le stesse impronte di `supported-games.json` |

Attenzione: nei moduli multipiattaforma (`engine-agi`, `content-pack`) `gradlew test` non lancia i test. Servono `gradlew allTests` oppure `:content-pack:jvmTest`.
