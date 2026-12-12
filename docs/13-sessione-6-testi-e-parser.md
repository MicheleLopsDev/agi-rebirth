# Sessione 6: testi, messaggi, menu e parser

*Scritto il 12 dicembre 2026.* Sesta sessione di sviluppo, fase 5 dell'[Architettura](06-architettura.md#6-piano-a-fasi). L'interprete impara a **parlare con chi gioca**: finestre dei messaggi, riga dei comandi, parser, domande, menu e inventario. Alla fine si supera il quiz sull'età e **si gioca sul PC, in inglese**.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer indica i numeri delle classi che vuole scrivere, oppure dice "fai tutto tu". Il codice arriva dopo la scelta.

## 1. Cosa usa Larry

Conteggi dalle 46 logiche, lette con `--logic`:

| Cosa | Comandi | Quante volte |
| --- | --- | --- |
| Frasi del giocatore | `said` | 2.274 |
| Messaggi in finestra | `print`, `print.v`, `print.at` | 1.463 |
| Testo sulla griglia | `display`, `display.v`, `clear.lines`, `clear.text.rect`, `set.text.attribute`, `text.screen`, `graphics` | 140 |
| Riga dei comandi | `accept.input`, `prevent.input`, `cancel.line`, `echo.line`, `set.cursor.char` | 94 |
| Domande | `get.string`, `get.num` | 31 |
| Menu | `set.menu`, `set.menu.item`, `submit.menu`, `menu.input`, `disable.item` | 37 |
| Inventario | `status`, `show.obj`, `show.obj.v` | 24 |
| Riga di stato | `status.line.on`, `status.line.off` | 13 |
| Altro | `quit`, `restart.game`, `parse`, `shake.screen`, `pause`, `version` | 16 |

Salvataggi (`save.game`, `restore.game`) e suoni (`sound`, 70 volte) restano alle loro fasi.

## 2. Come funziona

- **Lo schermo** è di 40 colonne per 25 righe. La riga 0 è lo stato (punti e suono), le righe da 1 a 21 la stanza, la 23 il comando che si sta scrivendo (lo decide `configure.screen(1, 23, 0)`).
- **Una finestra di messaggio** è un riquadro bianco con il bordo rosso e il testo nero, al centro della stanza. Il testo va a capo da solo entro 30 caratteri, o alla larghezza chiesta da `print.at`. Il gioco si ferma finché non si preme Invio o Esc; con il flag 15 la finestra resta aperta e il gioco continua, con `v21` si chiude da sola dopo un po'.
- **I codici nei testi**: `%v12` è il valore di una variabile (`%v12|2` con due cifre), `%m5` un altro messaggio, `%s1` una stringa, `%w2` la seconda parola scritta dal giocatore, `%g3` un messaggio della logica 0, `%01` il nome di un oggetto (il codice è lo zero). Un messaggio richiamato può avere altri codici dentro.
- **Il parser** pulisce la frase (minuscolo, niente punteggiatura), la divide nelle parole del vocabolario, scarta quelle del gruppo 0 e accende il flag 2. Il vocabolario contiene anche voci di più parole, come "look in": vince la più lunga. Se una parola non esiste, la sua posizione va in `v9` e il gioco risponde che non la capisce.
- **`said`** confronta i gruppi uno per uno: 1 vale per qualsiasi parola, 9999 per tutto il resto della frase. La prima `said` che torna accende il flag 4, e da lì le altre non rispondono più.
- **Il gioco non si ferma mentre si scrive** sulla riga dei comandi, come nell'originale. Si ferma solo con finestre, domande, menu e inventario: per questo nella sessione 5 `cycle()` è diventata `suspend`.

I dettagli esatti (misure della finestra, a capo, ordine delle operazioni nel parser) si prendono da ScummVM (`text.cpp`, `words.cpp`, `menu.cpp`, `inv.cpp`), letti prima di scrivere il codice.

## 3. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `MessageText` | `:engine-agi`, `text` | Sostituisce i codici `%v`, `%m`, `%s`, `%w`, `%g`, `%0` | Media |
| 2 | `wrapText` | `:engine-agi`, `text` | Manda a capo un testo a una certa larghezza: spazi, a capo già scritti, parole troppo lunghe | Facile |
| 3 | `TextScreen` (aggiornata) | `:engine-agi`, `screen` | Celle scritte e celle vuote: dove è vuota si vede la stanza. Cancella righe e rettangoli; modo testo a schermo pieno | Media |
| 4 | `MessageWindow` | `:engine-agi`, `screen` | Calcola posto e misure della finestra, disegna riquadro e testo, rimette com'era lo schermo quando si chiude | Media |
| 5 | `TextCommands` | `:engine-agi`, `logic` | I comandi di testo della tabella sopra, con l'attesa di Invio, il flag 15 e `v21` | Media (tanti, ma brevi) |
| 6 | `InputLine` | `:engine-agi`, `logic` | La riga dei comandi: scrivere, cancellare, ripetere l'ultimo comando; anche `get.string` e `get.num` | Media |
| 7 | `Parser` | `:engine-agi`, `text` | Dalla frase ai gruppi di parole, con le voci di più parole e quelle sconosciute | Media |
| 8 | `SaidTest` | `:engine-agi`, `logic` | Il confronto di `said` con i valori 1 e 9999, i flag 2 e 4 | Facile |
| 9 | `StatusLine` | `:engine-agi`, `screen` | Punti, punteggio massimo e suono sulla riga 0 | Facile |
| 10 | `GameMenu` | `:engine-agi`, `logic` | Le voci di `set.menu`, quelle spente, la scelta con le frecce; la voce scelta accende il suo controller | Media |
| 11 | `InventoryScreen` | `:engine-agi`, `logic` | L'elenco delle cose che si hanno e l'immagine di un oggetto con la sua descrizione (`show.obj`) | Media |
| 12 | `Interpreter` (aggiornato) | `:engine-agi`, `logic` | Collega tutto; `restart.game`, `pause` e la conferma di `quit` | Media |
| 13 | `RunningGame` (aggiornata) | `:shared-ui` | Mostra lo schermo completo con i testi e manda i caratteri alla riga dei comandi | Facile |
| 14 | `--run` (aggiornato) | `:tools-extractor` | `--scrivi <ciclo:frase;…>` per provare il parser senza finestra; i messaggi con i codici già sostituiti | Facile |

## 4. Scelte

### Che aspetto hanno i messaggi

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Come nell'originale**: dentro lo schermo 320x200, con il carattere 8x8 | È il gioco del 1987; le righe di testo e le tabelle (la slot machine) tornano; uguale su PC e telefono | Sul telefono il testo è piccolo |
| B. Finestre dell'app, con un carattere moderno | Più leggibile sul telefono | Le tabelle e i testi messi in un punto preciso si rompono; due modi di disegnare da mantenere |

**Consigliata: A.** Il testo più grande per il telefono si valuta alla fase 8, quando si prova davvero.

### I suoni che il gioco aspetta

`sound` accende un flag quando la musica finisce, e alcune scene vanno avanti solo allora. Il suono arriva alla fase 6.

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Un suono muto finisce subito** | Le scene non si bloccano e si può giocare tutto | Le scene legate alla musica corrono più del dovuto |
| B. Si aspetta la durata vera, letta dalla risorsa | I tempi sono già giusti | Va letto adesso il formato dei suoni, che è lavoro della fase 6 |

**Consigliata: A**, da sostituire alla fase 6.

## 5. Risorse

Nessuna nuova: il carattere 8x8 e il vocabolario si leggono già. Le schermate dei test vanno in `build/`.

## 6. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| Ogni codice `%` si sostituisce, anche dentro un altro messaggio; due messaggi che si richiamano non bloccano il gioco | `:engine-agi` | No |
| L'a capo rispetta larghezza, righe vuote e parole lunghe | `:engine-agi` | No |
| La finestra sta al centro e, chiusa, lo schermo torna com'era | `:engine-agi` | No |
| `print` ferma il ciclo fino a Invio; con il flag 15 no | `:engine-agi` | No |
| Il parser: articoli scartati, voci di più parole, parola sconosciuta in `v9` | `:engine-agi` | No |
| `said` con 1 e 9999; la seconda `said` dopo una riuscita non risponde | `:engine-agi` | No |
| Una voce di menu spenta non si può scegliere | `:engine-agi` | No |
| Larry: tutti i 1.883 messaggi si preparano senza codici rimasti | `:tools-extractor` | Sì |
| Larry: si risponde al quiz e si arriva nella stanza 11 | `:tools-extractor` | Sì |
| Larry: davanti a Lefty's la frase "look" mostra un messaggio | `:tools-extractor` | Sì |
| Schermate: messaggio, menu, inventario | `:desktop` | Sì |

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 6a | Classi 1-5: testi e finestre dei messaggi | Nella finestra del PC si leggono i messaggi; Invio li chiude |
| 6b | Classi 6-8 e 14: riga dei comandi, domande, parser | Superi il quiz sull'età, arrivi sulla strada e scrivi "look" |
| 6c | Classi 9-12: stato, menu, inventario, pausa, ricominciare | Apri i menu con Esc e guardi le tasche di Larry |
| 6d | Prova giocando: i primi luoghi del gioco, con le correzioni che servono | Entri da Lefty's e giochi un pezzo in inglese |

La classe 13 cresce un po' in ogni blocco. Alla fine di ognuno mi fermo, mando un resoconto breve e aspetto il via.

## 8. Da scegliere

1. Le classi che il maintainer vuole scrivere, oppure "fai tutto tu". Per allenarsi consiglio la **2 `wrapText`** (una funzione e pochi test) o la **8 `SaidTest`** (un confronto tra due liste).
2. L'aspetto dei messaggi: A o B.
3. I suoni muti: A o B.

Scelte del maintainer: **fai tutto tu**, messaggi **come nell'originale** (A), un **suono muto finisce subito** (A).

## 9. Implementazione

### Blocco 6a (fatto)

Regole prese da `text.cpp` di ScummVM. Le cose meno ovvie:

- **Una riga con più parole non riempie mai l'ultima colonna**: con la larghezza 30 ci stanno 29 caratteri.
- **Sopra la stanza i colori sono due soli modi**: uno sfondo diverso dal nero vuol dire sempre nero su bianco. I colori veri di `set.text.attribute` valgono solo nel modo testo a schermo pieno.
- **Il flag 15 vale per un messaggio solo**, e `v21` torna a 0 dopo ogni finestra chiusa.
- `%o`, che avevo scritto nella lista, non esiste: il nome di un oggetto è `%0` seguito dal numero, contando da 1.

Fatto:

- `wrapText`, `completeMessage` (la classe `MessageText` della lista: bastava una funzione) e `MessageWindow`.
- `TextScreen` ora è una **griglia di caratteri** e non di punti; i punti li disegna `ScreenPainter`, in ordine: stanza, testo, finestra. Così chiudere una finestra è solo toglierla, e i test e `--run` leggono quello che c'è scritto. Servirà anche per la traduzione.
- `TextCommands`: `print` e le sue varianti, `display`, cancellazioni, colori, `text.screen`, `graphics`, `close.window`, `configure.screen`. `print` ferma il gioco a metà logica fino a Invio o Esc.
- `sound` finisce subito, come scelto.
- La finestra del PC mostra lo schermo completo; `--run` stampa i messaggi con i codici sostituiti e, alla fine, il testo rimasto sullo schermo.
- **184 test**, tutti verdi; l'app Android si compila. Un test prepara tutti i messaggi di Larry: nessun codice resta e tutti stanno nella finestra.

Non c'è ancora la riga dei comandi: il quiz sull'età chiude ancora il gioco, ma ora si legge perché.

### Blocco 6b (fatto)

Regole prese da ScummVM. Le cose meno ovvie:

- **Un test già deciso si legge ma non si prova.** In `if (isset(f2) && said(...))` con `f2` falso, `said` non va chiamato: `said` e `have.key` cambiano lo stato anche solo a chiederli. Prima si provavano sempre tutti.
- **`set.scan.start`** fa ripartire una logica da metà al ciclo dopo: il quiz lo usa per aspettare la lettera senza riscrivere la domanda. Si dimentica a ogni cambio di stanza.
- **`said` risponde una volta sola per frase**: il flag 4 dice alle altre logiche che qualcuno ha già risposto.
- **Alla prima parola sconosciuta il parser si ferma** e mette il suo posto in `v9`; è il gioco a dire "What's a xyzzy?".

Fatto:

- `parseSentence` (il `Parser` della lista), `SaidTest`, `InputLine`, `InputCommands` con `accept.input`, `prevent.input`, `cancel.line`, `echo.line`, `set.cursor.char`, `get.string`, `get.num` e `parse`.
- `CommandGroup`: l'interfaccia comune dei gruppi di comandi, aggiunta ora che sono tre.
- Mentre si scrive un comando si leggono tutti i tasti arrivati nel ciclo, così chi scrive veloce non aspetta il gioco.
- Durante una domanda le cifre del tastierino sono cifre; nel resto del gioco restano direzioni.
- La stanza di partenza per le prove ora **passa dal titolo**: è lì che il gioco prepara la partita.
- `--run` accetta `--scrivi "20:look;40:open door"`.
- **201 test**, tutti verdi; l'app Android si compila. Un test risponde al quiz e arriva sulla strada; un altro scrive "look" davanti a Lefty's.

### Blocco 6c (fatto)

Regole prese da ScummVM. Le cose meno ovvie:

- **Il menu si apre al ciclo dopo `menu.input`**, prima delle logiche: così la voce scelta, che accende il suo controller, vale per tutte.
- **La riga dei punti si riscrive solo quando cambia qualcosa**: il gioco ci scrive sopra l'orologio.
- **`restart.game` riporta tutto all'avvio, tranne i menu e i tasti di `set.key`**: con il flag 6 acceso la logica di Larry non li prepara di nuovo, e salta titolo e quiz.
- **Anche le descrizioni degli oggetti hanno i codici `%`**: il portafoglio dice quanti soldi ci sono. Trovato guardando la schermata.

Fatto:

- `StatusLine`, `GameMenu` (con `MenuPicture`, disegnato da `ScreenPainter`) e `InventoryScreen`, con `status` e `show.obj`. `StatusLine` sta in `logic` e non in `screen`, perché è un gruppo di comandi come gli altri.
- `pause`, `restart.game` e `quit` con la loro domanda. `version` dice la nostra versione e non quella di Sierra.
- `Keyboard.waitForKey`: l'attesa di un tasto, usata da menu, inventario e domande.
- **216 test**, tutti verdi; l'app Android si compila. Un test ricomincia la partita dal menu e poi scrive "look".

Restano fuori: **Save** e **Restore** si scelgono ma non fanno nulla fino alla fase dei salvataggi; `shake.screen` (lo schermo che trema) si guarda nel 6d.

### Blocco 6d (fatto)

Il primo pezzo del gioco, giocato da un test come farebbe una persona: scrive i comandi e cammina con le frecce.

| Luogo | Cosa si fa |
| --- | --- |
| Strada | Si apre la porta di Lefty's |
| Bar | Ci si siede, si ordina whiskey e birra, si aspetta che passi la sbornia |
| Corridoio | Si prende la rosa, si dà il whiskey all'ubriaco in cambio del telecomando |
| Bagno | Si legge la password sul muro e si prende l'anello |
| Retro | Si bussa, si dice la password, si cambia canale finché la strada è libera e si salgono le scale |

I punti alla fine sono **20**, gli stessi che si contano leggendo le logiche. Il percorso è stato ripetuto 40 volte, perché nel gioco c'è il caso: è sempre arrivato in fondo.

Fatto:

- `LarryPlayer` (nei test): scrive, aspetta, trova la strada tra muri e persone e, con `photo`, salva la scena in `tools-extractor/build/partita`.
- `LarryPlayTest`: la partita qui sopra, e le 28 stanze dalla 11 alla 45 fatte girare per 400 cicli l'una senza errori.
- `ScreenShake`: lo schermo che trema (`shake.screen`), per esempio dopo una birra.
- **221 test**, tutti verdi; l'app Android si compila.

Nella partita non è servita **nessuna correzione** al motore. I comandi saltati sono solo `set.game.id` e `trace.info`, che non servono a chi gioca. Il resto del gioco, dalla camera di sopra in poi, non è ancora stato giocato fino in fondo: si sa solo che le stanze si aprono e girano.
