# Sessione 4: l'interprete delle logiche

*Scritto il 12 dicembre 2026.* Quarta sessione di sviluppo, fase 3 dell'[Architettura](06-architettura.md#6-piano-a-fasi). L'interprete impara a eseguire le **logiche**, cioè i programmi del gioco: variabili, flag, condizioni, chiamate tra logiche e cambio di stanza. Ancora senza grafica: le stanze si cambiano, ma si vedono come righe di testo in console. Alla fine la logica 0 di Larry gira e porta il gioco nella prima stanza.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer indica i numeri delle classi che vuole scrivere, oppure dice "fai tutto tu".

## 1. Come è fatta una logica

Una logica è una sequenza di byte: prima il codice, poi i messaggi, che sappiamo già leggere dalla sessione 2.

- I primi 2 byte (little-endian) dicono quanto è lungo il codice; il codice comincia subito dopo.
- **Un comando** è un byte da `00` a circa `AF`, seguito da un numero fisso di argomenti di un byte. Ogni argomento ha un tipo: un numero, una variabile, un flag, un messaggio, un oggetto. `00` è `return`, la fine della logica.
- **`FF` apre una condizione**: seguono i test, poi un altro `FF` e 2 byte con la lunghezza del blocco da saltare se la condizione è falsa.
  - I test sono byte da `01` a `12` (`equaln`, `isset`, `has`, `said`…), ognuno con i suoi argomenti. `said` ha un numero variabile di parole, 2 byte ciascuna.
  - `FD` nega il test che segue; `FC` apre e chiude un gruppo "oppure". I test fuori dai gruppi valgono tutti insieme ("e").
- **`FE` è un salto** di 2 byte con segno: serve per `else` e per `goto`.

Lo **stato** del gioco: 256 variabili da un byte, 256 flag, 24 stringhe, i "controller" (i tasti dei menu) e l'inventario. Alcune variabili e alcuni flag hanno un significato fisso: `v0` la stanza attuale, `v1` la precedente, `v3` il punteggio, `v7` il punteggio massimo, `v9` la parola sconosciuta, `v10` la velocità; `f2` "il giocatore ha scritto qualcosa", `f4` "la frase è stata capita", `f5` "stanza nuova".

Il numero di argomenti e i loro tipi per l'interprete 2.440 si prendono dalla tabella dei comandi di ScummVM (`engines/agi/opcodes.cpp`), letta prima di scrivere il codice, come per le immagini.

## 2. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `GameState` | `:engine-agi`, `logic` | Variabili, flag, stringhe, controller, inventario (stanza di ogni oggetto); le costanti dei numeri fissi (`ROOM`, `PREVIOUS_ROOM`, `NEW_ROOM_FLAG`…) | Facile |
| 2 | `LogicCode` | `:engine-agi`, `logic` | Separa il codice dai messaggi di una risorsa logica | Facile |
| 3 | `CommandTable` | `:engine-agi`, `logic` | Per ogni comando e ogni test: nome, numero e tipo degli argomenti. Dati, non codice | Facile (va copiata con cura) |
| 4 | `LogicDisassembler` | `:engine-agi`, `logic` | Trasforma il codice in righe leggibili: `if (isset(f5)) {`, `new.room(1);`, `print("…")`. Serve a capire il gioco e a controllare la tabella | Media |
| 5 | `ConditionEvaluator` | `:engine-agi`, `logic` | Valuta i test di un `if`, con "non", "e" e "oppure". `said` per ora è sempre falso: il parser arriva nella fase 5 | Media |
| 6 | `LogicInterpreter` | `:engine-agi`, `logic` | Esegue una logica: comandi, `if`, salti, `return`, `call` di altre logiche con la loro pila. Si ferma quando incontra `new.room` | Media |
| 7 | `Commands` | `:engine-agi`, `logic` | I comandi di questa fase: variabili e conti (`assignn`, `addv`, `increment`…), flag, stringhe, inventario (`get`, `drop`, `put`), punteggio, `call`, `new.room`. Gli altri passano all'host | Media |
| 8 | `GameHost` | `:engine-agi`, `logic` | Quello che l'interprete chiede fuori: disegnare una stanza, stampare un messaggio, suonare. È un'interfaccia; per ora la versione da console scrive solo una riga | Facile |
| 9 | `Interpreter` | `:engine-agi`, `logic` | Il ciclo senza grafica: esegue la logica 0; al cambio di stanza azzera quello che va azzerato, imposta `v0`, `v1` e `f5` e ricomincia | Media |
| 10 | `--logic` | `:tools-extractor` | `--logic <cartella> <numero|tutte> [<file>]`: la logica in forma leggibile | Facile |
| 11 | `--run` | `:tools-extractor` | `--run <cartella> <cicli>`: fa girare il gioco senza grafica e scrive cambi di stanza, messaggi e comandi non ancora supportati | Facile |

## 3. I comandi che non ci sono ancora

In questa fase molti comandi (grafica, oggetti animati, suono, menu) non fanno ancora nulla. Due possibilità:

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Saltarli e annotarli** | Il gioco gira il più a lungo possibile; `--run` alla fine elenca i comandi saltati e quante volte | Un comando saltato può cambiare il percorso del gioco |
| B. Fermarsi al primo | Nessun comportamento sbagliato nascosto | Ci si ferma subito, alla prima immagine da disegnare |

**Consigliata: A.** Il numero di argomenti di ogni comando è nella tabella, quindi saltarlo non rompe la lettura del codice. Un byte che non è nella tabella invece ferma tutto, con un messaggio che dice logica e posizione.

## 4. Risorse

| Risorsa | Dove | Contenuto |
| --- | --- | --- |
| Tabella dei comandi | Nel codice di `CommandTable` | Nomi e argomenti dei comandi AGI 2.440: dati del formato, non del gioco |
| `games/lsl1/logic/` | Fuori da git | Le logiche di Larry in forma leggibile, create con `--logic`: contengono il testo del gioco |

## 5. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| `LogicCode` separa codice e messaggi | `:engine-agi` | No |
| Il disassembler legge comandi, `if`, `else`, "non" e "oppure" | `:engine-agi` | No |
| I test numerici, `isset`, `has` e i gruppi "oppure" | `:engine-agi` | No |
| `if` falso salta il blocco; `else` salta l'altro | `:engine-agi` | No |
| `call` esegue un'altra logica e torna | `:engine-agi` | No |
| Le variabili girano a 8 bit (`255 + 1 = 0`) come nell'originale | `:engine-agi` | No |
| `new.room` imposta `v0`, `v1`, `f5` e riparte dalla logica 0 | `:engine-agi` | No |
| Larry: tutte le 46 logiche si disassemblano senza byte sconosciuti | `:tools-extractor` | Sì |
| Larry: dopo qualche ciclo `v0` non è più 0 (il gioco è entrato in una stanza) | `:tools-extractor` | Sì |

Il disassembler è anche il **controllo della tabella**: se un comando avesse il numero di argomenti sbagliato, il codice dopo diventerebbe illeggibile e il test su tutte le 46 logiche fallirebbe.

## 6. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 4a | Classi 1-4 e 10: stato, codice, tabella, disassembler, `--logic` | Le 46 logiche di Larry in forma leggibile; ne guardi una |
| 4b | Classi 5-7: condizioni, interprete, comandi | I test con logiche fatte a mano |
| 4c | Classi 8-9 e 11: host, ciclo, cambio di stanza, `--run` | `--run` mostra Larry che passa dalla logica 0 alla prima stanza |

Alla fine di ogni blocco mi fermo, mando un resoconto breve e aspetto il via.

## 7. Da scegliere

1. Le classi che il maintainer vuole scrivere, oppure "fai tutto tu". Per allenarsi consiglio la **5 `ConditionEvaluator`**: logica booleana pura ("non", "e", "oppure"), facile da provare con i test.
2. I comandi non ancora fatti: A o B (punto 3).

Scelte del maintainer: **fai tutto tu**, comandi non ancora supportati **saltati e annotati** (A).

## 8. Implementazione

### Blocco 4a (fatto)

- `GameState` (`logic`): 256 variabili a 8 bit, 256 flag, 24 stringhe, i controller, la stanza di ogni oggetto dell'inventario e le costanti dei numeri fissi.
- `LogicCode` e `readLogicCode`: il codice senza i 2 byte della lunghezza e i messaggi per numero.
- `CommandTable`: 183 comandi e 20 test dell'interprete AGI 2.x. Il numero di argomenti è preso dalla tabella di ScummVM (`engines/agi/opcodes.cpp`) e controllato voce per voce; i tipi (variabile, flag, numero, messaggio, oggetto) li abbiamo messi noi, perché in ScummVM sono solo indicativi. Per la 2.440 ScummVM non cambia nessuna voce, tranne che sull'Apple IIgs.
- `disassembleLogic`: due passate, la prima legge le istruzioni, la seconda le scrive con `if`, `else`, "non" (`!`), "oppure" (`||`) e le graffe. Un salto in avanti alla fine di un blocco è un `else`; gli altri salti diventano `goto` con un'etichetta. Le parole di `said` e gli oggetti dell'inventario si scrivono per nome. Un byte che non è nella tabella ferma tutto e dice logica e posizione.
- `--logic <cartella> <numero|tutte> [<file o cartella>]`.
- Test: 6 per il disassembler, 2 per stato e tabella, 1 su Larry. In tutto **98 test**.

Prova sulla copia del maintainer: `--logic games/lsl1/gioco tutte games/lsl1/logic` scrive le 46 logiche senza byte sconosciuti, quindi la tabella torna. La logica 0 crea i menu ("Sierra", "File", "Action"…), controlla i comandi di sistema (`said("restore", "game")`…) e porta alle stanze con `new.room`. I file restano fuori da git perché contengono il testo del gioco.

### Blocco 4b (fatto)

Il maintainer ha chiesto di andare avanti il più possibile senza fermarsi a ogni blocco, per arrivare alla traduzione.

- `CodeReader`: legge il codice byte per byte e ricorda la posizione.
- `ConditionEvaluator`: i test numerici, i flag, `has`, `obj.in.room`, `controller`, `have.key`, `compare.strings` (senza maiuscole, spazi e punteggiatura, come l'originale). `said` per ora è sempre falso; i test sugli oggetti animati passano a una funzione che per ora risponde "no". Si leggono sempre tutti i test, così il lettore arriva alla fine della condizione.
- `Commands`: conti a 8 bit (`increment` e `decrement` si fermano a 255 e a 0, come nell'originale), indirizzi indiretti, `random`, flag, `set.string`, inventario. I comandi che caricano o scaricano risorse non fanno nulla: è tutto in memoria. Dividere per zero lascia la variabile com'è.
- `LogicInterpreter`: esegue una logica, `if`, salti, `return`, `call` e `call.v` con la loro profondità (al massimo 64), e si ferma a `new.room` e `quit` anche dentro una logica chiamata. I comandi non ancora supportati si saltano e si contano in `skipped`.
- Test: 10 con logiche scritte a mano. In tutto **108 test**.

### Blocco 4c (fatto)

- `GameHost`: riceve i comandi che `Commands` non conosce (disegnare, scrivere, suonare) e il cambio di stanza. Quelli che nessuno fa si saltano e si contano.
- `Interpreter`: all'avvio i valori dell'originale (PC, scheda EGA, suono acceso, 41 caratteri per i comandi, flag 5 acceso). A ogni ciclo esegue la logica 0; al cambio di stanza la stanza di prima va in `v1`, la nuova in `v0`, si azzerano i bordi e la parola sconosciuta e si accende il flag 5. Dopo un ciclo normale si spengono i flag 2, 4 e 5 e si azzerano il tasto e la parola sconosciuta.
- `--run <cartella> <cicli>` (`ConsoleRun.kt`): racconta cambi di stanza, immagini disegnate e messaggi, poi elenca i comandi saltati.
- Test: 2 per il ciclo, 1 su Larry. In tutto **111 test**.

Prova sulla copia del maintainer, `--run games/lsl1/gioco 200`:

```
Ciclo 1: stanza 0 -> 1
Ciclo 2: immagine 1
Dopo 200 cicli: stanza 1
Comandi saltati perché non ancora supportati:
  get.posn: 399
  stop.cycling: 200
  ...
```

La logica 0 crea i menu e porta il gioco nella stanza 1, il titolo. Lì il gioco aspetta la fine delle animazioni e un tasto, che arrivano con le fasi 4 e 5. L'elenco dei comandi saltati è già la lista di lavoro della fase 4: `get.posn`, `stop.cycling`, `current.view`, `animate.obj`, `set.view`…

**Sessione 4 conclusa.**
