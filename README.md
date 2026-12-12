# AGI Rebirth

Interprete open source in Kotlin per le avventure grafiche Sierra in formato **AGI** (*Adventure Game Interpreter*, 1984-1989), per giocarle con i propri file originali su PC e Android, con comandi moderni e traduzioni in più lingue.

*An open source Kotlin interpreter for Sierra AGI adventure games, to play your own copy of the original games on PC and Android, with optional translations. No game files included.*

> **Stato del progetto:** il primo gioco, Leisure Suit Larry 1, si gioca dall'inizio alla fine su Windows e Android, in inglese e in italiano. Le versioni sono ancora di prova.
> A che punto siamo: [Stato del progetto](docs/00-stato.md). La documentazione completa è nella cartella [`docs/`](docs/README.md).

---

## Cos'è

AGI è il motore con cui Sierra On-Line ha creato le sue prime avventure grafiche: i personaggi si muovono sullo schermo e i comandi si scrivono in inglese ("look at bar", "talk to woman"). I giochi non sono programmi a sé: sono **dati e script** (immagini vettoriali, animazioni, suoni, vocabolario e logiche a bytecode) letti da un interprete.

AGI Rebirth riscrive quell'interprete in Kotlin, con l'approccio di ScummVM:

- **nessuna emulazione** del PC o di MS-DOS: si reimplementa l'interprete, non il processore;
- **script, grafica e suoni sono quelli originali**, letti dai file del giocatore e mai modificati;
- **traduzione in più lingue**, a partire dall'italiano, con pacchetti amatoriali separati: i messaggi del gioco e i comandi del giocatore si traducono dentro l'interprete, come in [Z-Machine Rebirth](https://github.com/MicheleLopsDev/zmachine-rebirth);
- **comandi moderni**: tastiera su PC, tastiera e comandi rapidi sul telefono;
- **pixel nitidi** con scalatura intera;
- **salvataggi** a slot e automatici.

Il primo gioco è **Leisure Suit Larry in the Land of the Lounge Lizards** (1987), nella versione AGI originale con il parser. Lo stesso interprete potrà poi far girare gli altri giochi AGI, come King's Quest I-III, Space Quest I-II e Police Quest.

## Cosa NON contiene

Questo progetto **non include nessun file dei giochi**: né logiche, né immagini, né suoni, né l'interprete originale di Sierra. Contiene solo il codice dell'interprete, scritto da zero, gli strumenti e i documenti.

Per giocare devi procurarti il gioco originale e indicare all'app la cartella con i suoi file (`logdir`, `picdir`, `viewdir`, `snddir`, `object`, `words.tok` e i `vol.*`). I programmi DOS (`agi`, `sierra.com`, i file `.ovl`) non servono.

"Sierra", "Leisure Suit Larry", "King's Quest", "Space Quest" e "Police Quest" sono marchi dei rispettivi proprietari. AGI Rebirth è un progetto indipendente, non affiliato né approvato da loro. Dettagli in [Licenze e marchi](docs/03-licenze-e-marchi.md).

> **Esclusione di responsabilità.** AGI Rebirth non distribuisce file dei giochi e non si assume alcuna responsabilità sui file che ti procuri, né sulla loro provenienza, liceità o sicurezza. Il controllo SHA-256 serve solo a garantire che l'interprete e le traduzioni lavorino sulla versione attesa: non è una garanzia legale né un controllo antivirus.

## Dove trovare i giochi originali

Il modo consigliato è comprare la versione commerciale: le avventure AGI di Sierra si trovano su [GOG](https://www.gog.com/) e su [Steam](https://store.steampowered.com/), di solito in raccolte che includono anche le versioni originali per DOS.

## Giochi supportati

| Gioco | Versione | Lingue |
| --- | --- | --- |
| Leisure Suit Larry in the Land of the Lounge Lizards (1987) | interprete AGI 2.440 | Inglese, italiano |

L'app controlla i file con le impronte SHA-256 di [`supported-games.json`](content-pack/src/commonMain/resources/supported-games.json). Gli altri giochi AGI sono nell'elenco, ma non ancora giocabili.

## Come si installa

Le versioni di prova stanno nella pagina [Releases](https://github.com/MicheleLopsDev/agi-rebirth/releases): un APK per Android e uno zip per Windows con Java incluso. Le istruzioni sono in [Versioni di prova](docs/22-versioni-di-prova.md).

La traduzione italiana si scarica dall'app, con **Lingua**: è un lavoro amatoriale in un [repository separato](https://github.com/MicheleLopsDev/agi-rebirth-translations).

## Piattaforme

| Piattaforma | Stato |
| --- | --- |
| Windows a 64 bit | Versione di prova |
| Android 6.0 o successivo | Versione di prova |
| macOS, Linux | Non provati; si può avviare dal sorgente |

## Tecnologie

- **Kotlin Multiplatform**, con l'interprete in un modulo di Kotlin puro
- **Compose Multiplatform** per l'interfaccia (Jetpack Compose su Android, Compose Desktop su PC)
- **Gradle Kotlin DSL** e *version catalog* (`gradle/libs.versions.toml`)
- Progetto pensato per **Android Studio**: si apre, si compila e si esegue da lì
- **Codice semplice e massima compatibilità**: versioni stabili e collaudate, poche dipendenze, meccanismi standard quando bastano

## Struttura

| Modulo | Ruolo |
| --- | --- |
| `:engine-agi` | Interprete in Kotlin puro: risorse e volumi, logiche, immagini, animazioni, suono, parser, salvataggi |
| `:content-pack` | Riconoscimento dei giochi supportati e pacchetti di traduzione |
| `:shared-ui` | Interfaccia Compose comune: schermata di gioco, libreria, impostazioni |
| `:desktop` | App per PC |
| `:app` | App Android |
| `:tools-extractor` | Strumenti per il PC: verifica dei file, estrazione dei testi, foglio di traduzione, pacchetti |

Dettagli in [Architettura](docs/06-architettura.md).

## Aprire il progetto

1. Clona il repository.
2. In Android Studio scegli **File > Open** e seleziona la cartella del progetto.
3. Attendi la sincronizzazione di Gradle (serve JDK 17 o superiore; quello incluso in Android Studio va bene).

Per avviare la versione per PC: `.\gradlew.bat :desktop:run`.

## Documentazione

| Documento | Contenuto |
| --- | --- |
| [Stato del progetto](docs/00-stato.md) | A che punto siamo, prossimi passi, decisioni aperte |
| [Decisioni](docs/01-decisioni.md) | Le scelte già prese e quelle ancora aperte |
| [Stile del codice](docs/02-stile-del-codice.md) | Come scriviamo il codice e i commenti |
| [Licenze e marchi](docs/03-licenze-e-marchi.md) | Cosa è libero, cosa no, e cosa ne consegue |
| [Regole generali e traduzioni](docs/04-regole-generali-e-traduzioni.md) | Il metodo ereditato da Z-Machine Rebirth |
| [Analisi del formato e di Larry](docs/05-analisi-formato-e-larry.md) | File AGI, impronte, quanto testo c'è da tradurre |
| [Architettura](docs/06-architettura.md) | Moduli, versioni, strumenti, verifica, piano a fasi |
| [Versioni di prova](docs/22-versioni-di-prova.md) | Come si installano e come si preparano |

## Contribuire

Il codice vuole essere **un esempio per chi inizia a programmare in Kotlin**: semplice da seguire, con poche astrazioni e pochi commenti, solo dove spiegano un perché o segnalano qualcosa che merita attenzione. Vedi [Stile del codice](docs/02-stile-del-codice.md).

Le proposte sono benvenute tramite *issue*. Prima di proporre codice, leggi [Decisioni](docs/01-decisioni.md).

Il progetto è portato avanti da una sola persona, a costo zero: ogni risorsa (icone, suoni, caratteri) deve essere gratuita e libera.

Le traduzioni in nuove lingue sono il modo più semplice per contribuire: con gli strumenti del progetto si estraggono i testi dal proprio gioco, si traducono in un foglio di calcolo e si crea un pacchetto, senza toccare il codice.

## Licenza

GPLv3, come ScummVM. Vedi [LICENSE](LICENSE) e [Licenze e marchi](docs/03-licenze-e-marchi.md).

## Ringraziamenti

- Sierra On-Line, per aver creato AGI e i suoi giochi, e Al Lowe per Larry.
- La comunità AGI, per le *AGI Specifications* che documentano il formato.
- Gli autori di ScummVM, NAGI e Sarien, che hanno tenuto vivi questi giochi.
