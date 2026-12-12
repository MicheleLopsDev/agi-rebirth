# Sessione 9: si gioca sul telefono

*Analisi scritta il 12 dicembre 2026, prima del codice.* È la fase 8 dell'[Architettura](06-architettura.md#6-piano-a-fasi). Il motore, la traduzione e i salvataggi sono già nel codice comune: qui si decide **come si gioca senza tastiera e senza frecce**.

## Il problema

Larry è pensato per un PC del 1987. Sul telefono cambiano cinque cose:

| Cosa serve nel gioco | Sul PC | Sul telefono |
| --- | --- | --- |
| Camminare in 8 direzioni e fermarsi | Frecce | Non ci sono |
| Scrivere frasi, mentre il gioco va avanti | Tastiera | Si scrive più piano, e intanto Larry può finire sotto una macchina |
| Chiudere i messaggi, rispondere a domande e al quiz | Invio, lettere, cifre | Non ci sono tasti |
| Menu, inventario, salvataggi | Esc, Tab, F5, F7 | Non ci sono tasti |
| Slot machine e blackjack | F4, F6, F8 | Non ci sono, e senza questi tasti **la partita non si finisce**: i soldi servono |

I testi sono caratteri di 8 pixel in righe da 40. Su uno schermo largo 1080 pixel lo schermo del gioco si ingrandisce 3 volte in verticale e 5 volte in orizzontale.

## Le scelte

Scelte del maintainer del 12 dicembre 2026: il telefono si tiene **solo in orizzontale**, e si aggiunge una **schermata di aiuto**. Sul resto valgono le opzioni consigliate, in grassetto.

### 1. Come si tiene il telefono

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. In verticale**: gioco in alto, comandi sotto | C'è posto per la croce e per la tastiera, e il gioco si vede sempre, anche mentre si scrive | Lettere piccole, circa un millimetro e mezzo l'una |
| B. In orizzontale: gioco al centro, comandi ai lati | Immagine e lettere molto più grandi | La tastiera del telefono copre metà schermo, proprio dove Larry scrive sempre |
| C. Tutti e due, ruotando il telefono | Ognuno sceglie | Due disposizioni da fare e da provare |

L'assistente consigliava la A. **Scelta del maintainer: B, solo in orizzontale.**

```
┌──────────┬──────────────────────────┬──────────┐
│          │ Punti:80 di 222          │   Aiuto  │
│          │                          │   Menu   │
│ ↖  ↑  ↗  │                          │  Oggetti │
│ ←  ■  →  │     schermo di gioco     │   F…     │
│ ↙  ↓  ↘  │                          │          │
│          │                          │  Scrivi  │
└──────────┴──────────────────────────┴──────────┘
```

Su uno schermo alto 1080 pixel il gioco si ingrandisce 5 volte, e ai lati resta giusto il posto per la croce e i pulsanti.

Il difetto è la tastiera, che copre metà schermo. Si rimedia così: con **Scrivi** il gioco si ferma, si rimpicciolisce nella parte libera sopra la tastiera, e il campo dei comandi sta in mezzo. Con Invio la tastiera si chiude e la risposta si legge a schermo intero.

### 2. Come si cammina

| Opzione | Pro | Contro |
| --- | --- | --- |
| A. Solo la croce con le 8 direzioni | Precisa: serve per la scala, la pista da ballo, la strada | Più lenta per attraversare una stanza |
| B. Solo toccando lo schermo: Larry va verso quel punto | Comoda, come nei giochi venuti dopo | Nei passaggi stretti non basta |
| **C. Tutte e due** | Il tocco per andare, la croce per la precisione | Un po' più di codice |

**Consigliata: C.** Con il tocco Larry va **in linea retta** e si ferma se trova un ostacolo. Non trova da solo la strada: sarebbe un gioco diverso, e più facile.

La croce funziona **tenendo premuto**: alzando il dito Larry si ferma. Nell'originale continua a camminare finché non si ripreme la freccia, ma sul telefono sarebbe un rischio continuo, con il traffico in fondo a ogni strada.

### 3. Come si scrivono i comandi

| Opzione | Pro | Contro |
| --- | --- | --- |
| A. Solo la tastiera del telefono | La più semplice | Si scrive molto |
| **B. Tastiera, più un pannello "+"** con le parole più usate, come in Z-Machine Rebirth | Un tocco per "guarda" e "parla con"; il maintainer lo conosce già | Un file JSON in più per ogni lingua |
| C. Frasi composte solo con i pulsanti | Niente tastiera | Svela quali parole servono, cioè metà del divertimento |

**Consigliata: B.** Le frasi complete (`guarda`, `siediti`, `alzati`) partono subito. Quelle da completare (`prendi …`, `parla con …`, `apri …`, `dai …`) restano nel campo in attesa del resto. I pulsanti non suggeriscono mai la soluzione.

### 4. Cosa fa il gioco mentre si scrive

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Si ferma** finché la tastiera è aperta | Si scrive con calma e non si muore scrivendo | Più facile dell'originale nei punti a tempo |
| B. Va avanti, come nell'originale | Fedele | Sul telefono si scrive più piano: il taxi riparte, il barbone se ne va, le macchine arrivano |

**Consigliata: A.** Gli altri giochi Sierra, quelli venuti dopo, fanno proprio così. Sul PC non cambia niente.

### 5. La schermata di aiuto

Chiesta dal maintainer. Il pulsante **Aiuto** la apre, e il gioco intanto si ferma. La prima volta si apre da sola. Ha tre parti:

- **Come si gioca sul telefono**: la croce, il tocco, Scrivi, Menu, Oggetti, i tasti F.
- **Come si parla al gioco**: frasi brevi, verbo e cosa, con gli esempi più utili (`guarda`, `guarda il tavolo`, `prendi …`, `parla con …`, `apri …`, `siediti`, `alzati`).
- **Cose utili**: salvare spesso e in posti diversi, perché Larry muore facilmente; attraversare la strada è pericoloso; i soldi finiscono.

Non svela la soluzione. I testi stanno in `help_it.json` e `help_en.json`, come in Z-Machine Rebirth. L'aiuto originale del gioco resta su F1.

### 6. Controlli spostabili e trasparenti

Chiesti dal maintainer dopo il blocco 9a, come in Open Mutant Rebirth. I controlli stanno sopra il gioco, e il pulsante **Tasti** apre una barra; intanto il gioco si ferma.

- **Sposta**: ogni controllo prende un bordo giallo e si trascina dove si vuole. **Blocca** salva le posizioni, **Ripristina** torna a quelle di partenza.
- **Trasparenza**: da 0% a 80%, a passi di 10. Più in là non si vedrebbero più.
- Le scelte restano in `settings.properties`. Le posizioni sono frazioni dello schermo, quindi valgono su ogni telefono.

## Il resto, senza scelte da fare

- **Messaggi**: un tocco sullo schermo vale Invio. Larry non si muove con quel tocco.
- **Domande** (il quiz, il numero di telefono, la puntata): si apre lo stesso campo dei comandi. Per un numero si apre la tastiera con le cifre.
- **Domande con un solo tasto**, come l'assicurazione al blackjack: si rispondono con la tastiera.
- **Menu e Oggetti** sono due pulsanti che mandano Esc e Tab. Dentro il menu e l'inventario si usano la croce e Invio.
- **Tasti F**: un pulsante mostra la riga da F1 a F10. Alla slot machine e al blackjack la riga è già aperta, con F4, F6 e F8.
- **Partita al sicuro**: quando l'app va in secondo piano, il gioco si ferma e salva da solo in un posto a parte. Riaprendo si riparte da lì. I salvataggi del giocatore non si toccano.
- **Cartella del gioco e traduzione**: si scelgono con il selettore di Android, senza chiedere permessi. Il controllo delle impronte è quello del PC.
- **Suono**: `AudioTrack`, con gli stessi campioni già calcolati per il PC.
- **Tastiera esterna**: se c'è, funziona come sul PC.
- **Android 6 e successivi** (API 23), come deciso. Nessuna libreria nuova.

## Classi e risorse

| Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- |
| `:app` | `MainActivity` | Selettori di cartella e file, pausa e ripresa | Media |
| `:app` | `GameFolderReader` | Legge i file della cartella scelta | Facile |
| `:app` | `AndroidSound` | Le casse: `AudioTrack` | Media |
| `:shared-ui` | `PhoneScreen` | La disposizione in orizzontale | Media |
| `:shared-ui` | `DirectionPad` | La croce: premi e cammina, alza e fermati | Facile |
| `:shared-ui` | `TouchOnScreen` | Dal punto toccato al punto del gioco; messaggi e camminata | Media |
| `:shared-ui` | `CommandField` | Il campo, la pausa mentre si scrive, le domande | Media |
| `:shared-ui` | `QuickCommands` e `quick-commands-it.json`, `quick-commands-en.json` | Il pannello "+" | Facile |
| `:shared-ui` | `HelpScreen`, con `help_it.json` e `help_en.json` in `:content-pack` | La schermata di aiuto | Facile |
| `:shared-ui` | `KeyRow` | Menu, Oggetti, tasti F | Facile |
| `:content-pack` | `AutoSave` | La partita salvata da sola | Facile |
| `:engine-agi` | `Interpreter` | Larry va verso un punto, solo se lo guida il giocatore | Media |

I nomi sono una proposta. Il maintainer può scegliere quali scrivere.

## Blocchi

Ogni blocco finisce con una prova sul telefono vero.

| Blocco | Cosa | Si vede |
| --- | --- | --- |
| 9a | Cartella del gioco, schermo in orizzontale, croce, tocco per i messaggi | Larry cammina sul telefono |
| 9b | Campo dei comandi, domande, pausa mentre si scrive, Menu, Oggetti, tasti F e schermata di aiuto | Si gioca dall'inizio alla fine, in inglese |
| 9c | Pannello "+", tocco per camminare, pulsante per saltare il quiz (la traduzione è già nel 9b) | Si gioca comodi, in italiano |
| 9d | Suono e partita al sicuro | Il telefono vale il PC |

## Come si verifica

- Test automatici: dal tocco al punto del gioco, la croce, la pausa, i comandi rapidi (ognuno deve essere capito dal gioco), la partita salvata da sola.
- Il test della partita completa resta la prova dell'interprete.
- **Sul telefono del maintainer**, installando con adb: leggibilità, comodità e suono li può giudicare solo chi gioca.

## Blocco 9a: fatto, da provare sul telefono vero

- **`MainActivity`** apre il selettore delle cartelle, nasconde le barre di sistema e tiene acceso lo schermo. **`GameFolderReader`** legge i file scelti.
- **`PhoneScreen`**: la croce a sinistra, il gioco al centro, i pulsanti a destra. Ai lati restano almeno 120 dp: su 2400x1080 il gioco ci sta ingrandito 5 volte, sul razr del maintainer (2992x1224) 6.
- **`DirectionPad`**: il dito può scorrere da una direzione all'altra senza staccarsi; al centro Larry si ferma.
- **`AgiKey.RELEASED`**, nel motore: il dito che si alza. Ferma Larry anche se intanto si è aperto un messaggio, ma non chiude il messaggio.
- **`GameKeyboard`**: i tasti del PC, spostati da `GameWindow`, così vanno anche con una tastiera collegata al telefono.
- Un tocco sullo schermo chiude i messaggi. Durante una domanda non fa niente, per non mandare una risposta vuota.
- I comandi **Dal titolo** e **Dalla strada**, nella barra che si apre con **Tasti**, servono solo alle prove.

**Aggiunta: controlli spostabili e trasparenti** ([punto 6](#6-controlli-spostabili-e-trasparenti)):

- **`TouchControls`** disegna i controlli sopra il gioco, la barra di **Tasti** e il trascinamento. Ci sono già anche **Menu** e **Oggetti**.
- **`TouchLayout`**: dove stanno se nessuno li sposta. **`TouchSettings`**: trasparenza e posizioni, salvate in `settings.properties`.
- **`RunningGame.paused`**: il gioco sta fermo mentre si sistemano i controlli. Servirà anche per scrivere.

**293 test**, tutti verdi. Provato sull'emulatore con Android 16: cartella sbagliata e cartella giusta, camminata, messaggi, uscita e ritorno nell'app, controlli spostati che restano al loro posto dopo il riavvio.

Per provarlo: copiare la cartella del gioco sul telefono, per esempio in `Documenti/larry`. Android non permette di scegliere la cartella `Download` intera, ma una cartella dentro sì.

## Blocco 9b: fatto, da provare sul telefono vero

- **Scrivi** apre il campo dei comandi con la tastiera del telefono. Il gioco si ferma e si rimpicciolisce accanto al campo, così si vede anche con la tastiera aperta.
- Quando il gioco fa una **domanda** (l'età, il telefono, la puntata, il nome di un salvataggio) il campo si apre da solo. Se servono solo cifre compare il tastierino dei numeri.
- **Aiuto** apre la schermata con i comandi e le cose utili, nella lingua in cui si gioca. La prima volta si apre da sola. C'è anche sul PC, con le righe del PC. I testi sono in `help_it.json` e `help_en.json`.
- **Tasti** ha anche i tasti da **F1 a F10** e la **lingua**: la traduzione si importa già dal telefono, scegliendo lo zip. Era prevista per il 9c.
- I tasti che servono in un posto preciso **compaiono da soli**: a, b, c, d per il quiz, F4, F6 e F8 alla slot machine e al blackjack, y e n per l'assicurazione. Sono in `room-keys.json`, così ogni gioco avrà i suoi.

Il motore dice ora cosa succede scrivendo (`Writing`: un comando, una risposta, un tasto solo, niente) e qual è la domanda (`Question`).

302 test. Provato sull'emulatore con Android 16: quiz, domanda sull'età, comando in inglese e in italiano, traduzione importata dallo zip, salvataggio con F5. I pulsanti del casinò li controlla solo un test.

Da sapere: F7 carica solo dopo il quiz sull'età, come nell'originale. **Dalla strada** salta il quiz e quindi F7 lì non fa niente. Dal 9c c'è il pulsante **Salta il quiz**.

## Blocco 9c: fatto, da provare sul telefono vero

- **Si tocca un punto e Larry ci va**, in linea retta: prima in diagonale, poi dritto. Si ferma se trova un ostacolo, se si usa la croce o se il gioco lo ferma. Toccando l'orlo della stanza esce. Con un messaggio o un menu aperto il tocco vale ancora Invio.
- **+ Parole**, accanto al campo dei comandi, mostra le parole più usate. "guarda", "siediti" e "alzati" partono subito; quelle con i puntini, come "apri …", aspettano il resto. Sono in `quick-commands-it.json` e `quick-commands-en.json`, uguali per tutti i giochi. Un test controlla che Larry le conosca.
- **Salta il quiz** compare sul titolo e porta davanti a Lefty's. Nell'originale era la combinazione nascosta Alt-X. Dopo funziona anche F7.

Non c'è più `TouchOnScreen`: bastano una funzione in `TouchLayout` e una in `Motion`.

311 test. Provato sull'emulatore: salto del quiz, camminata al tocco, "apri …" con la tastiera, F7 che carica, F5 sopra un salvataggio che c'era già.

## Blocco 9d: fatto, da provare sul telefono vero

- **Suono**: `AndroidSound` manda alle casse gli stessi campioni del PC, con `AudioTrack`. Se il gioco va in pausa (un pannello, l'elenco dei giochi, un'altra app) il suono si ferma a metà e poi riprende. Ora è così anche sul PC.
- **Partita al sicuro**: la partita si salva da sola ogni 5 secondi di gioco e quando l'app va in secondo piano. Sta in `saves/<gioco>/auto.json`, a parte dai dodici posti. Nell'elenco dei giochi compare **Riprendi la partita**.
- Si salva solo quando il gioco aspetta un comando. Il titolo, il quiz e un messaggio aperto non si salvano: si riparte da qualche secondo prima.
- Chi riprende una partita, anche con F7, trova **Larry fermo**. L'originale lo farebbe continuare a camminare, e sul telefono finirebbe in strada da solo.
- Sul PC la partita non si salva da sola: lì non c'è niente che chiuda il programma senza chiederlo.

Il salvataggio automatico è uno solo e riprende il punto esatto: se Larry sta per morire, muore anche dopo. Per tornare indietro servono i salvataggi con F5.

314 test. Provato sull'emulatore: il suono parte, va in pausa e riprende (letto dallo stato dell'audio di Android, perché l'emulatore è muto); l'app chiusa da Android riprende la partita. **Come si sente** lo può dire solo il maintainer.
