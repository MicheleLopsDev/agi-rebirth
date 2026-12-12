# Stato del progetto

**Ultimo aggiornamento:** 12 dicembre 2026
**Fase attuale:** fase 9, l'ultima. Larry 1 si gioca per intero su PC e Android; la versione 0.1.0-test è pronta, da pubblicare.

Questo documento dice a che punto è il progetto. Si aggiorna a ogni passo. I dettagli di ogni aspetto stanno nei documenti dedicati, elencati nell'[indice](README.md).

## In breve

Il repository è avviato con README, licenza GPLv3, `.gitignore`, `.gitattributes`, wrapper Gradle, version catalog, caratteri OFL e la cartella `docs/`. Le risorse comuni vengono da Z-Machine Rebirth. Il primo gioco è Leisure Suit Larry 1 nella versione AGI: la copia del maintainer è analizzata in [Analisi del formato AGI e della copia di Larry](05-analisi-formato-e-larry.md).

## Fatto

| Data | Cosa | Documento |
| --- | --- | --- |
| 2026-12-12 | Schermata Informazioni con licenze e crediti, APK e zip per Windows con Java incluso, versione 0.1.0-test; 326 test, provati sul razr e sul PC | [Versioni di prova](22-versioni-di-prova.md) |
| 2026-12-12 | Il maintainer ha provato il gioco sul suo razr: funziona. Conclusa la fase 8 | [Sessione 9](17-sessione-9-telefono.md) |
| 2026-12-12 | Quiz iniziale: 85 domande italiane su 159; pacchetto `lsl1-it-4` pubblicato, e il razr del maintainer si è aggiornato da solo dalla versione 3; 323 test | [Quiz](21-quiz-italiano.md) |
| 2026-12-12 | Icona su Android e PC; proposta per il quiz in italiano | [Icona](20-icona.md), [Quiz](21-quiz-italiano.md) |
| 2026-12-12 | L'app scarica la traduzione da GitHub, controllando l'impronta; repository [`agi-rebirth-translations`](https://github.com/MicheleLopsDev/agi-rebirth-translations) pubblicato con `lsl1-it-3`; 320 test. Provato sul razr del maintainer: scaricata da GitHub, il gioco è in italiano | [Le traduzioni da scaricare](19-traduzioni-da-scaricare.md) |
| 2026-12-12 | Blocco 9d: suono sul telefono, partita che si salva da sola, Larry fermo quando si riprende; 314 test, provato sull'emulatore | [Sessione 9](17-sessione-9-telefono.md#blocco-9d-fatto-da-provare-sul-telefono-vero) |
| 2026-12-12 | Blocco 9c: si tocca un punto e Larry ci va, parole pronte con "+ Parole", pulsante per saltare il quiz; 311 test, provato sull'emulatore | [Sessione 9](17-sessione-9-telefono.md#blocco-9c-fatto-da-provare-sul-telefono-vero) |
| 2026-12-12 | Blocco 9b: sul telefono si scrivono i comandi, si risponde alle domande e al quiz, ci sono i tasti F, la traduzione e la schermata di aiuto; 302 test, provato sull'emulatore | [Sessione 9](17-sessione-9-telefono.md#blocco-9b-fatto-da-provare-sul-telefono-vero) |
| 2026-12-12 | L'app si apre sull'elenco dei 14 giochi AGI; si gioca solo Larry, gli altri dicono "gioco ancora non supportato" | [L'elenco dei giochi](18-elenco-dei-giochi.md) |
| 2026-12-12 | Blocco 9a: sul telefono si sceglie la cartella del gioco e Larry cammina con la croce; i controlli si spostano e si fanno trasparenti; provato sull'emulatore | [Sessione 9](17-sessione-9-telefono.md#blocco-9a-fatto-da-provare-sul-telefono-vero) |
| 2026-12-12 | Analisi della fase Android: come si gioca sul telefono: solo in orizzontale, con una schermata di aiuto | [Sessione 9](17-sessione-9-telefono.md) |
| 2026-12-12 | **Partita completa finita: 222 punti su 222 in italiano**, dal bar al finale; pacchetto locale versione 3 | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Partita completa, pezzo 7: le pillole, 154 punti; chiuso il pezzo 6 con altre frasi dei comandi | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Partita completa, pezzo 6 giocato: matrimonio, suite, vino a domicilio e corda, 146 punti | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Partita completa, pezzo 5: la discoteca, 115 punti; aggiunti "regala", le forme con il pronome e "cento" | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Partita completa, pezzo 4: il casinò, 80 punti; slot machine, blackjack e cabaret provati; corretti "basta", "portacenere" e "alzati dal tavolo" | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Partita completa, pezzo 3: di nuovo nella camera sopra Lefty's, 74 punti; numeri a caso fissi nei test; capito "sali sul letto" | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Partita completa, pezzi 1 e 2: il test arriva a 52 punti su 222, in italiano, fino al telefono del negozio; corretti "scendi" e cinque testi | [Partita completa](16-partita-completa.md) |
| 2026-12-12 | Il maintainer ha provato la sessione 8 sul PC: funziona. Concluse la sessione 8 e la fase 7 | [Sessione 8](15-sessione-8-italiano-e-salvataggi.md) |
| 2026-12-12 | Sessione 8, blocco 8d: pacchetto di traduzione (`--pack`), "Lingua" nella finestra, cambio di lingua senza perdere la partita; 279 test | [Sessione 8](15-sessione-8-italiano-e-salvataggi.md#blocco-8d-fatto) |
| 2026-12-12 | Sessione 8, blocco 8c: i salvataggi in dodici posti, con descrizione; si riprende anche dopo aver chiuso la finestra; 270 test | [Sessione 8](15-sessione-8-italiano-e-salvataggi.md#blocco-8c-fatto) |
| 2026-12-12 | Sessione 8, blocco 8b: i comandi in italiano (982 voci); la partita di prova si gioca in italiano; 255 test | [Sessione 8](15-sessione-8-italiano-e-salvataggi.md#blocco-8b-fatto) |
| 2026-12-12 | Sessione 8, blocco 8a: il gioco parla italiano (messaggi, menu, inventario, descrizioni); 246 test | [Sessione 8](15-sessione-8-italiano-e-salvataggi.md#blocco-8a-fatto) |
| 2026-12-12 | Lista di classi e risorse della sessione 8 (italiano e salvataggi), in quattro blocchi | [Sessione 8](15-sessione-8-italiano-e-salvataggi.md) |
| 2026-12-12 | Il maintainer ha provato il gioco sul PC con le casse accese: si sente bene. Concluse le sessioni 6 e 7 (fasi 5 e 6) | [Sessione 7](14-sessione-7-suono.md) |
| 2026-12-12 | Sessione 7, blocco 7b: il suono dentro il gioco sul PC, F2 lo spegne, i flag di fine arrivano al momento giusto; 238 test | [Sessione 7](14-sessione-7-suono.md#blocco-7b-fatto) |
| 2026-12-12 | Sessione 7, blocco 7a: lettura dei suoni, tre voci più il rumore, `--sound`; i 28 suoni di Larry in WAV, da ascoltare; 230 test | [Sessione 7](14-sessione-7-suono.md#blocco-7a-fatto) |
| 2026-12-12 | Lista di classi e risorse della sessione 7 (suono), in due blocchi | [Sessione 7](14-sessione-7-suono.md) |
| 2026-12-12 | Sessione 6, blocco 6d: partita giocata da un test, dalla strada di Lefty's alle scale del retro (20 punti); le 28 stanze dalla 11 alla 45 girano senza errori; lo schermo trema; 221 test. Manca la prova del maintainer | [Sessione 6](13-sessione-6-testi-e-parser.md#blocco-6d-fatto) |
| 2026-12-12 | Sessione 6, blocco 6c: riga dei punti, menu, inventario, oggetti da vicino, pausa, ricominciare e conferma di uscita; 216 test | [Sessione 6](13-sessione-6-testi-e-parser.md#blocco-6c-fatto) |
| 2026-12-12 | Sessione 6, blocco 6b: riga dei comandi, domande, parser e `said`, `--scrivi` in `--run`; si supera il quiz sull'età e il gioco risponde ai comandi; 201 test | [Sessione 6](13-sessione-6-testi-e-parser.md#blocco-6b-fatto) |
| 2026-12-12 | Sessione 6, blocco 6a: testi e finestre dei messaggi come nell'originale, codici `%`, aiuto a schermo intero; 184 test | [Sessione 6](13-sessione-6-testi-e-parser.md#blocco-6a-fatto) |
| 2026-12-12 | Scelte della sessione 6: fai tutto tu, messaggi come nell'originale, suoni muti che finiscono subito | [Decisioni](01-decisioni.md) |
| 2026-12-12 | Lista di classi e risorse della sessione 6 (testi, messaggi, menu e parser), in quattro blocchi | [Sessione 6](13-sessione-6-testi-e-parser.md) |
| 2026-12-12 | Sessione 5, blocco 5d: il gioco gira nella finestra del PC, Larry si muove con frecce e tastierino; attesa di un tasto con `suspend`; 166 test. Provato dal maintainer sul PC. **Sessione 5 conclusa** | [Sessione 5](12-sessione-5-view.md#blocco-5d-fatto-e-provato-dal-maintainer) |
| 2026-12-12 | Sessione 5, blocco 5c: animazione, movimento, orologio, tasti e ciclo completo, `--tasti` in `--run`; il titolo si anima e Larry cammina dalla strada al vicolo; 163 test | [Sessione 5](12-sessione-5-view.md#blocco-5c-fatto) |
| 2026-12-12 | Sessione 5, blocco 5b: oggetti animati, schermo con le priorità, comandi sugli oggetti, `--run` salva lo schermo e accetta `--stanza`; Larry si vede davanti a Lefty's; 138 test | [Sessione 5](12-sessione-5-view.md#blocco-5b-fatto) |
| 2026-12-12 | Sessione 5, blocco 5a: lettura delle VIEW con lo specchio, bande di priorità, `--view`; le 151 VIEW di Larry in PNG; 119 test | [Sessione 5](12-sessione-5-view.md#blocco-5a-fatto) |
| 2026-12-12 | Scelte della sessione 5: fai tutto tu, stanza di partenza per le prove | [Decisioni](01-decisioni.md) |
| 2026-12-12 | Lista di classi e risorse della sessione 5 (VIEW, oggetti animati, Larry che cammina), in quattro blocchi | [Sessione 5](12-sessione-5-view.md) |
| 2026-12-12 | **Traduzione di Larry, prima stesura completa**: 1.866 testi su 1.903 (i restanti sono vuoti), glossario, oggetti con il genere, nessun codice `%` sbagliato; `strings_it.json` creato con `--import-csv` (fuori da git) | [Traduzione di Larry](11-traduzione-larry.md) |
| 2026-12-12 | Sessione 4, blocco 4c: `GameHost`, ciclo del gioco, cambio di stanza, `--run`; la logica 0 di Larry entra nella stanza 1 e disegna l'immagine 1; 111 test. **Sessione 4 conclusa** | [Sessione 4](10-sessione-4-logiche.md#blocco-4c-fatto) |
| 2026-12-12 | Sessione 4, blocco 4b: condizioni, comandi su variabili, flag, stringhe e inventario, `call` e `new.room`; i comandi non supportati si saltano e si contano; 108 test | [Sessione 4](10-sessione-4-logiche.md#blocco-4b-fatto) |
| 2026-12-12 | Sessione 4, blocco 4a: stato del gioco, codice delle logiche, tabella dei comandi (da ScummVM), disassembler e `--logic`; le 46 logiche di Larry leggibili in `games/lsl1/logic`; 98 test | [Sessione 4](10-sessione-4-logiche.md#blocco-4a-fatto) |
| 2026-12-12 | Scelte della sessione 4: fai tutto tu, comandi mancanti saltati e annotati | [Decisioni](01-decisioni.md) |
| 2026-12-12 | Lista di classi e risorse della sessione 4 (interprete delle logiche), in tre blocchi | [Sessione 4](10-sessione-4-logiche.md) |
| 2026-12-12 | Sessione 3, blocco 3d: carattere `font8x8` (pubblico dominio) e scrittura del testo sulla griglia 40x25; una riga con gli accenti sotto le stanze; 89 test. **Sessione 3 conclusa** | [Sessione 3](09-sessione-3-immagini.md#blocco-3d-fatto) |
| 2026-12-12 | Sessione 3, blocco 3c: le stanze nella finestra del PC (`PixelImage`, `PictureViewer`), frecce e P; schermata dal test di Compose; 84 test | [Sessione 3](09-sessione-3-immagini.md#blocco-3c-fatto) |
| 2026-12-11 | Sessione 3, blocco 3b: riempimento e pennello copiati dal disegno di ScummVM; corrette la linea e `F9` del 3a; le 43 stanze di Larry complete in PNG; 83 test | [Sessione 3](09-sessione-3-immagini.md#blocco-3b-fatto) |
| 2026-12-11 | Sessione 3, blocco 3a: palette EGA, piani, linee di Sierra, lettura dei comandi PIC, `--picture`; i contorni delle 43 stanze di Larry in PNG; 76 test | [Sessione 3](09-sessione-3-immagini.md#blocco-3a-fatto) |
| 2026-12-11 | Scelte della sessione 3: fai tutto tu, carattere `font8x8` | [Decisioni](01-decisioni.md) |
| 2026-12-11 | Lista di classi e risorse della sessione 3 (immagini PIC e carattere 8x8), in quattro blocchi | [Sessione 3](09-sessione-3-immagini.md) |
| 2026-12-11 | Sessione 2, blocco 2d: foglio di traduzione (`--export-csv`, `--import-csv`) con le colonne di Z-Machine Rebirth; il foglio di Larry ha 1.903 righe e torna identico; 66 test. **Sessione 2 conclusa: la traduzione può cominciare** | [Sessione 2](08-sessione-2-testi.md#come-si-traduce-larry) |
| 2026-12-11 | Sessione 2, blocco 2c: `GameStrings` con il contesto, `StringCatalog`, `--strings` e `--words`; `strings_en.json` di Larry con 1.903 testi; 61 test | [Sessione 2](08-sessione-2-testi.md#blocco-2c-fatto) |
| 2026-12-11 | Sessione 2, blocco 2b: messaggi delle logiche, vocabolario, inventario; i conteggi di Larry tornano (1.883 messaggi, 1.086 parole in 336 gruppi, 20 oggetti); 52 test | [Sessione 2](08-sessione-2-testi.md#blocco-2b-fatto) |
| 2026-12-11 | Sessione 2, blocco 2a: indici e volumi (`ResourceDirectory`, `AgiResources`); tutte le 268 risorse di Larry si leggono; 39 test | [Sessione 2](08-sessione-2-testi.md#blocco-2a-fatto) |
| 2026-12-11 | Lista di classi e risorse della sessione 2 (risorse, testi, foglio di traduzione), in quattro blocchi | [Sessione 2](08-sessione-2-testi.md) |
| 2026-12-11 | Sessione 1, blocco 1c: finestra di importazione sul PC, `--verify` e `--hashes`, la copia di Larry riconosciuta; 29 test; provato dal maintainer | [Sessione 1](07-sessione-1-importazione.md#blocco-1c-fatto) |
| 2026-12-11 | Sessione 1, blocco 1b: `GameFiles`, `Sha256`, `SupportedGame`, `GameVerifier`, `GameInstaller`, `supported-games.json` con Larry; 24 test | [Sessione 1](07-sessione-1-importazione.md#blocco-1b-fatto) |
| 2026-12-11 | Sessione 1, blocco 1a: scheletro Gradle con i sei moduli, finestra di prova sul PC, configurazione **desktop**, app Android che si compila; provato dal maintainer in Android Studio | [Sessione 1](07-sessione-1-importazione.md#9-implementazione) |
| 2026-12-11 | Lista di classi e risorse della sessione 1 (scheletro e importazione), in tre blocchi | [Sessione 1](07-sessione-1-importazione.md) |
| 2026-12-11 | Scelte confermate: interprete da zero, prima il PC | [Decisioni](01-decisioni.md) |
| 2026-12-11 | Repository avviato: README, LICENSE GPLv3, `.gitignore`, `.gitattributes`, `games/LEGGIMI.md` | [README](../README.md) |
| 2026-12-11 | Risorse comuni copiate da Z-Machine Rebirth: wrapper Gradle, version catalog, `gradle.properties`, caratteri OFL con licenze, regole generali | [Decisioni](01-decisioni.md) |
| 2026-12-11 | Architettura: interprete scritto da zero dalle specifiche, moduli e pacchetti, versioni, strumenti, verifica con la partita completa, piano in 10 fasi; prima il PC | [Architettura](06-architettura.md) |
| 2026-12-11 | Analisi del formato AGI e della copia di Larry: file usati e scartati, impronte SHA-256, interprete AGI 2.440, 1.883 messaggi (circa 17.700 parole), vocabolario di 1.086 parole | [Analisi](05-analisi-formato-e-larry.md) |
| 2026-12-11 | Stile del codice e licenze adattati ad AGI | [Stile del codice](02-stile-del-codice.md), [Licenze e marchi](03-licenze-e-marchi.md) |

## In corso

Le fasi da 0 a 8 sono concluse: si gioca sul PC, in inglese e in italiano, e il test finisce la partita con tutti i punti ([Partita completa](16-partita-completa.md)).

## Prossimi passi

1. **Il maintainer, se vuole, rilegge la traduzione** nel foglio `games/lsl1/catalog/lsl1-it.csv` (colonna `traduzione`); le correzioni tornano nel foglio, che resta la fonte.
2. **Pubblicare la 0.1.0-test** su GitHub, con l'ok del maintainer ([Versioni di prova](22-versioni-di-prova.md)).
3. **Decidere sull'icona**: il personaggio ricorda Larry, e le [regole sugli asset](03-licenze-e-marchi.md#4-licenze-degli-asset) lo sconsigliano ([Icona](20-icona.md)).
4. **Più avanti**: itch.io, altri giochi AGI.

## Decisioni aperte

Vedi [Decisioni](01-decisioni.md#scelte-aperte): quale copia di Larry supportare.
