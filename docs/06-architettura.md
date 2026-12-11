# Architettura

*Scritto l'11 dicembre 2026.* Come è fatto il progetto: moduli, versioni, come si scrive l'interprete, come si verifica, e il piano a fasi. Parte dall'[Analisi del formato e di Larry](05-analisi-formato-e-larry.md) e dalle scelte in [Decisioni](01-decisioni.md).

## 1. Come si scrive l'interprete

Ci sono due strade:

| Strada | Pro | Contro |
| --- | --- | --- |
| **A. Da zero dalle specifiche**, con ScummVM come riferimento per i casi dubbi | Codice nostro, leggibile, pensato per chi inizia; struttura come Z-Machine Rebirth | Più lavoro per trovare i comportamenti strani dell'originale |
| B. Porting del motore AGI di ScummVM, file per file, come in Open Mutant Rebirth | Fedeltà alta da subito; la licenza è compatibile (GPL) | Il motore di ScummVM serve tutte le versioni AGI e le piattaforme dell'epoca: tanto codice che a noi non serve, ed è C++ pensato per il framework di ScummVM |

**Consigliata: A.** AGI è documentato bene e il formato è piccolo (analisi, punto 2). È un interprete come la Z-Machine: si scrive meglio da zero, guardando ScummVM quando le specifiche non bastano. Se si copia una parte di ScummVM, si mette la nota di copyright in cima al file.

### Il modello dell'interprete

AGI gira a **cicli**. A ogni ciclo l'interprete:

1. legge la tastiera e, se il giocatore ha premuto Invio, passa la frase al parser;
2. esegue la **logica 0** e, dentro di lei, le logiche che chiama (quella della stanza, quelle comuni);
3. muove gli oggetti animati (camminata, direzioni, collisioni con lo schermo delle priorità);
4. ridisegna gli oggetti sullo sfondo;
5. aspetta il tempo deciso dalla variabile della velocità (a passi di 1/20 di secondo).

Lo **stato** del gioco è piccolo: 256 variabili da un byte, 256 flag, 24 stringhe, la tabella degli oggetti animati e quella dell'inventario. Per questo i salvataggi sono semplici.

### Lo schermo

- Immagine del gioco: **160x168 punti** larghi il doppio, cioè 320x168 pixel, nei 16 colori EGA.
- Due piani: **colore** e **priorità**. Il piano delle priorità dice cosa sta davanti e dove non si può camminare.
- Testo: griglia di **40x25 caratteri da 8x8 pixel**, con la barra di stato in alto e la riga dei comandi in basso.
- L'interprete disegna in un **framebuffer di Kotlin puro**. L'interfaccia lo mostra con scalatura intera, a pixel nitidi, come in Open Mutant Rebirth.

### Il carattere 8x8

Il carattere originale (`hgc_font`) è di Sierra e non si usa. Ci sono due possibilità:

- un carattere libero in code page 437, per esempio la raccolta *Ultimate Oldschool PC Font Pack* (CC BY-SA 4.0), che ha già à è é ì ò ù;
- un carattere 8x8 disegnato apposta e generato dal progetto (CC0).

Si decide nella fase 2. Il carattere OFL dei menu non c'entra: è quello dell'app.

## 2. Moduli

Gli stessi nomi di Z-Machine Rebirth e Open Mutant Rebirth, con il pacchetto base `io.github.michelelopsdev.agirebirth`.

| Modulo | Tipo | Contenuto | Dipende da |
| --- | --- | --- | --- |
| `:engine-agi` | Kotlin Multiplatform, solo codice comune | Risorse e volumi, messaggi, vocabolario, inventario, immagini PIC, VIEW, logiche, oggetti animati, parser, suono in campioni, salvataggi, controllo SHA-256 | Solo la libreria standard |
| `:content-pack` | Kotlin Multiplatform, solo codice comune | Giochi supportati (`supported-games.json`), pacchetti di traduzione, `input_<lingua>.json`, guida | `:engine-agi`, kotlinx.serialization |
| `:shared-ui` | Kotlin Multiplatform + Compose Multiplatform | Schermata di gioco (Canvas a pixel nitidi), libreria dei giochi, lingua, impostazioni, ciclo a 20 Hz, salvataggio automatico. I caratteri OFL ci sono già | `:engine-agi`, `:content-pack` |
| `:desktop` | Kotlin JVM + Compose Desktop | `main()`, finestra, scelta della cartella, audio con `javax.sound.sampled`, tastiera | `:shared-ui` |
| `:app` | Applicazione Android | `MainActivity`, scelta della cartella con lo Storage Access Framework, audio con `AudioTrack`, tastiera e comandi rapidi | `:shared-ui` |
| `:tools-extractor` | Kotlin JVM, riga di comando | Strumenti per il PC (punto 4) | `:engine-agi`, `:content-pack`, Commons CSV |

Le parti che cambiano tra piattaforme sono poche: scelta della cartella, uscita audio, cartella dei dati. Si passano a `:shared-ui` come parametri, senza `expect`/`actual` dove basta una funzione.

### Pacchetti dentro `:engine-agi`

| Pacchetto | Cosa contiene |
| --- | --- |
| `resources` | Indici, volumi, caricamento delle risorse, impronte |
| `text` | Messaggi delle logiche, vocabolario, inventario, codici `%v` `%m` `%w` `%s` |
| `picture` | Disegno delle PIC sui due piani |
| `view` | VIEW, fotogrammi, oggetti animati, movimento |
| `logic` | Interprete: comandi, condizioni, variabili, flag |
| `parser` | Dalla frase del giocatore ai numeri di gruppo |
| `sound` | Le quattro voci trasformate in campioni |
| `screen` | Framebuffer, testo 8x8, finestre dei messaggi, menu |
| `save` | Salvataggi |

## 3. Versioni

Le stesse di Z-Machine Rebirth e Open Mutant Rebirth, già nel version catalog copiato.

| Componente | Versione | Note |
| --- | --- | --- |
| Kotlin | 2.4.21 | Come negli altri progetti |
| Compose Multiplatform | 1.11.1 | La 1.12 richiede compileSdk 37 |
| Android Gradle Plugin | 9.2.1 | Richiede Gradle 9.4.1 e JDK 17 |
| Gradle | 9.4.1 | Wrapper già copiato |
| kotlinx-coroutines | 1.11.0 | Solo in `:shared-ui`, per il ciclo di gioco; da aggiungere al catalog come in Open Mutant Rebirth |
| kotlinx-serialization | 1.12.0 | File JSON di giochi e traduzioni |
| Apache Commons CSV | 1.14.1 | Solo in `:tools-extractor`, per il foglio di traduzione |
| compileSdk / targetSdk / minSdk | 36 / 36 / 23 | Come negli altri progetti |
| JDK | 21 (toolchain Temurin) | Serve `jpackage` per lo zip del PC |

### Prima il PC, poi Android

Come in Open Mutant Rebirth: le fasi da 1 a 7 si provano sul PC (`:desktop:run`), Android arriva alla fase 8. Il modulo `:app` resta nel progetto e si compila sempre. È la scelta consigliata e ancora aperta in [Decisioni](01-decisioni.md#scelte-aperte): si può invertire senza buttare nulla.

## 4. Strumenti per il PC

`tools-extractor` riprende i comandi di Z-Machine Rebirth e aggiunge quelli per la grafica:

| Comando | Cosa fa | Fase |
| --- | --- | --- |
| `--verify <cartella>`, `--hashes <cartella>` | Riconosce il gioco dalle impronte; stampa le impronte di una copia nuova | 0 |
| `--strings`, `--export-csv`, `--import-csv` | Testi, foglio di traduzione e rilettura, come in Z-Machine Rebirth | 1 |
| `--words` | Il vocabolario per gruppi: serve per scrivere `input_it.json` | 1 |
| `--logic <numero>` | Il bytecode di una logica in forma leggibile, con i messaggi accanto | 3 |
| `--picture <numero> <png>` | Disegna una PIC in un PNG, piano dei colori e piano delle priorità | 2 |
| `--pack`, `--index` | Pacchetti di traduzione e indice, come in Z-Machine Rebirth | 7 |

## 5. Come si verifica

- **Test unitari** per ogni formato: indici, decifratura, vocabolario, fotogrammi delle VIEW, parser.
- **Immagini**: le PIC disegnate da `--picture` si confrontano pixel per pixel con le schermate di ScummVM, salvate in locale perché contengono la grafica del gioco.
- **Logiche**: il disassemblatore `--logic` si controlla a mano con le specifiche. L'interprete si prova con brevi sequenze di comandi su stanze note.
- **Partita completa**: un test fa giocare tutta la partita con una lista di comandi e controlla stanza e punteggio a ogni passo, fino al massimo di 222 punti. È la prova che l'interprete è giusto. La lista dei comandi resta in locale.
- I test che usano i file del gioco leggono il percorso da `local.properties`. Se manca, non fanno nulla.

## 6. Piano a fasi

| Fase | Cosa | Si vede |
| --- | --- | --- |
| 0 | Scheletro per Android Studio, moduli vuoti, importazione della cartella del gioco con le impronte; `--verify`, `--hashes` | I test passano; la finestra dice "gioco riconosciuto" |
| 1 | Risorse, messaggi, vocabolario, inventario; `--strings`, `--export-csv`, `--words` | **La traduzione può cominciare già qui**, in parallelo al motore |
| 2 | Immagini PIC e carattere 8x8; `--picture` | Le stanze di Larry nella finestra del PC |
| 3 | Interprete delle logiche senza grafica; `--logic` | La logica 0 gira e cambia stanza |
| 4 | VIEW, oggetti animati, ciclo a 20 Hz, tastiera | Larry cammina nella prima stanza |
| 5 | Parser, finestre dei messaggi, menu, inventario, quiz iniziale | **Si gioca sul PC, in inglese** |
| 6 | Suono | La musica si sente |
| 7 | Salvataggi, traduzione dentro l'interprete (`strings_it`, `input_it`), pacchetti | **Si gioca in italiano** |
| 8 | Android: cartella del gioco, tastiera, comandi rapidi | Si gioca sul telefono |
| 9 | Rifiniture e release | Versioni di prova su GitHub, PC e Android |

Le sessioni si dividono in blocchi brevi. Prima di ogni fase c'è la lista di classi e risorse, e il maintainer sceglie quelle che vuole scrivere.

## 7. Punti da decidere più avanti

- **Carattere 8x8**: libero già fatto o generato dal progetto (fase 2).
- **Come si gioca sul telefono**: tastiera, comandi rapidi come in Z-Machine Rebirth, tocco sullo schermo per far camminare Larry. Documento dedicato prima della fase 8.
- **Quiz iniziale in italiano**: tradurlo, adattarlo o offrire il modo di saltarlo (fase 7).
- **Altri giochi AGI**: dopo Larry, con lo stesso interprete; ogni gioco nuovo richiede solo le sue impronte e la sua traduzione.

## Fonti

- *AGI Specifications*, a cura della comunità AGI.
- Il motore AGI di ScummVM, cartella `engines/agi`.
- [Architettura di Open Mutant Rebirth](https://github.com/MicheleLopsDev/open-mutant-rebirth/blob/main/docs/08-architettura.md) e [di Z-Machine Rebirth](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/02-architettura.md).
