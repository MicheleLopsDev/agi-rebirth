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

Le opzioni consigliate sono in grassetto. Sono quattro, e decide il maintainer.

### 1. Come si tiene il telefono

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. In verticale**: gioco in alto, comandi sotto | C'è posto per la croce e per la tastiera, e il gioco si vede sempre, anche mentre si scrive | Lettere piccole, circa un millimetro e mezzo l'una |
| B. In orizzontale: gioco al centro, comandi ai lati | Immagine e lettere molto più grandi | La tastiera del telefono copre metà schermo, proprio dove Larry scrive sempre |
| C. Tutti e due, ruotando il telefono | Ognuno sceglie | Due disposizioni da fare e da provare |

**Consigliata: A** per la prima versione. Dopo la prova sul telefono vero si decide se aggiungere l'orizzontale: il gioco non cambia, solo la disposizione.

```
┌────────────────────┐
│ Punti:80 di 222    │
│                    │
│   schermo di gioco │
│                    │
├────────────────────┤
│ Menu  Oggetti  F…  │
├────────────────────┤
│ [+] scrivi qui… [⏎]│
├────────────────────┤
│      ↖  ↑  ↗       │
│      ←  ■  →       │
│      ↙  ↓  ↘       │
└────────────────────┘
```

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
| `:shared-ui` | `PhoneScreen` | La disposizione in verticale | Media |
| `:shared-ui` | `DirectionPad` | La croce: premi e cammina, alza e fermati | Facile |
| `:shared-ui` | `TouchOnScreen` | Dal punto toccato al punto del gioco; messaggi e camminata | Media |
| `:shared-ui` | `CommandField` | Il campo, la pausa mentre si scrive, le domande | Media |
| `:shared-ui` | `QuickCommands` e `quick-commands-it.json`, `quick-commands-en.json` | Il pannello "+" | Facile |
| `:shared-ui` | `KeyRow` | Menu, Oggetti, tasti F | Facile |
| `:content-pack` | `AutoSave` | La partita salvata da sola | Facile |
| `:engine-agi` | `Interpreter` | Larry va verso un punto, solo se lo guida il giocatore | Media |

I nomi sono una proposta. Il maintainer può scegliere quali scrivere.

## Blocchi

Ogni blocco finisce con una prova sul telefono vero.

| Blocco | Cosa | Si vede |
| --- | --- | --- |
| 9a | Cartella del gioco, schermo in verticale, croce, tocco per i messaggi | Larry cammina sul telefono |
| 9b | Campo dei comandi, domande, pausa mentre si scrive, Menu, Oggetti e tasti F | Si gioca dall'inizio alla fine, in inglese |
| 9c | Traduzione, pannello "+", tocco per camminare | Si gioca comodi, in italiano |
| 9d | Suono e partita al sicuro | Il telefono vale il PC |

## Come si verifica

- Test automatici: dal tocco al punto del gioco, la croce, la pausa, i comandi rapidi (ognuno deve essere capito dal gioco), la partita salvata da sola.
- Il test della partita completa resta la prova dell'interprete.
- **Sul telefono del maintainer**, installando con adb: leggibilità, comodità e suono li può giudicare solo chi gioca.
