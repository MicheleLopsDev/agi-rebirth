# Analisi del formato AGI e della copia di Larry

*11 dicembre 2026.* Cosa contiene la copia di Leisure Suit Larry del maintainer, come sono fatti i file AGI, quanto testo c'è da tradurre e cosa serve per leggerlo. I numeri vengono da uno script di prova in Python, eseguito sui file in `games/lsl1/`. Lo script non fa parte del progetto: il lavoro vero lo farà `tools-extractor` in Kotlin.

## 1. La copia del maintainer

L'archivio è `Leisure_Suit_Larry_In_The_Land_Of_The_Lounge_Lizards.zip` (543.641 byte non compressi, 32 file, tutti datati 24 dicembre 1996), con una cartella sola. I nomi dei file sono in minuscolo.

| SHA-256 dello zip |
| --- |
| `086c0275db00912d6034f6555caba18ef47a9bbcd5e8f2406f40be3ad85874c2` |

### Cosa si usa e cosa si scarta

| File | Cosa è | Per noi |
| --- | --- | --- |
| `logdir`, `picdir`, `viewdir`, `snddir` | Indici delle risorse: dove sta ognuna nei volumi | **Si usano** |
| `vol.0`, `vol.1`, `vol.2` | Volumi con tutte le risorse (logiche, immagini, animazioni, suoni) | **Si usano** |
| `words.tok` | Vocabolario del parser | **Si usa** |
| `object` | Oggetti dell'inventario | **Si usa** |
| `agi`, `agidata.ovl`, `*.ovl`, `hgc_font` | Interprete originale di Sierra e driver video | Si scartano. Da `agidata.ovl` si legge solo la versione |
| `sierra.com`, `lsl1.com`, `larry.bat`, `_lsl1.bat` | Avvio DOS | Si scartano |
| `lsl1.ico` | Icona di Windows aggiunta da chi ha fatto l'archivio | Si scarta |
| `lllllsg.1` … `lllllsg.8` | **Otto salvataggi** di chi ha fatto l'archivio | Si scartano. Possono servire come prova del caricamento dei salvataggi originali, se un giorno lo vorremo |

### Impronte dei file che si usano

| File | Byte | SHA-256 |
| --- | ---: | --- |
| `logdir` | 177 | `2e324c91a16e2f2a417f6c50302ae4cd3178daee0881507d5c49bedd6efd4b65` |
| `picdir` | 138 | `5a37d27e75c7df3f952401957e3ea858c34e8a485bad508234276acb1c7d8dc2` |
| `viewdir` | 573 | `dda43420b4da5eaa47eb7a0eafff37b095a0e8264729d51fd6dcd9585b342687` |
| `snddir` | 102 | `5d0ce0e056ed5391bfaf928943173c8bdf04611132fd415ac25214ed73933e7c` |
| `vol.0` | 66.731 | `f2daa356884bcab37275f0f054b4194edef2dcf79cb1844949458d263f728d03` |
| `vol.1` | 146.558 | `a73d519422473974386debbcf8b2e2cf208130897d38ab702fbf1e3e9eaec3a4` |
| `vol.2` | 237.821 | `95f87b854aece8b769b56d669da5c982709b7f784f5b621e839a07e6854a95dd` |
| `words.tok` | 6.597 | `c915d38790325343154322fa1ad9e529bb548a45f3c09c12e9e8942a1bca0853` |
| `object` | 311 | `772c057edfd5ef994465580e3bb944f790e20661921d894f54b68920fa26647d` |

Come in Open Mutant Rebirth, conviene riconoscere il gioco **dalle impronte dei singoli file** e non dallo zip: lo stesso gioco circola in archivi diversi (GOG, dischetti, raccolte), ma i file dei dati sono gli stessi.

### Versione

- **Interprete: AGI 2.440**, letto in `agidata.ovl` ("Version 2.440"). È la versione 2 di AGI: indici separati e messaggi cifrati, senza la compressione della versione 3.
- **Versione del gioco: da confermare.** ScummVM riconosce i giochi AGI dall'MD5 di `logdir`. Il nostro è `1fe764e66857e7f305a5f03ca3f4971d`: confrontandolo con la tabella di ScummVM sapremo quale release è (probabilmente una delle prime del 1987).

## 2. Il formato AGI in breve

Le fonti sono le *AGI Specifications* della comunità e il motore AGI di ScummVM. Lo script ha letto tutto senza errori, quindi le regole qui sotto valgono per questa copia.

| Parte | Come è fatta |
| --- | --- |
| Indici (`*dir`) | 3 byte per risorsa: i 4 bit alti dicono il volume, gli altri 20 bit la posizione. `FF FF FF` vuol dire che la risorsa non c'è |
| Volumi (`vol.N`) | Ogni risorsa inizia con `12 34`, il numero del volume e la lunghezza su 2 byte (little endian), poi i dati |
| LOGIC | 2 byte con la lunghezza del bytecode, il bytecode e poi i **messaggi**: numero, fine del testo e tabella dei puntatori. Il testo è cifrato con uno XOR con la chiave `Avis Durgan` ripetuta. Ogni messaggio finisce con uno zero |
| PIC | Immagini **vettoriali**: comandi per linee, riempimenti e pennelli, su due schermi (colore e priorità), 160x168 punti |
| VIEW | Animazioni dei personaggi: gruppi di fotogrammi a pixel, compressi a corse (RLE), con il colore trasparente |
| SOUND | Musica e suoni a tre voci più il rumore, come il chip del PCjr e del Tandy |
| `words.tok` | 26 puntatori iniziali, uno per lettera, poi le parole in ordine alfabetico: ognuna riusa l'inizio della precedente. Le lettere sono cifrate con uno XOR con `7F`, l'ultima ha il bit alto acceso. Ogni parola ha un **numero di gruppo**: i sinonimi hanno lo stesso numero |
| `object` | Cifrato con `Avis Durgan`: per ogni oggetto il nome e la stanza dove si trova all'inizio |

## 3. Quanto c'è da tradurre

| Cosa | Larry (AGI) | Per confronto: Zork I |
| --- | ---: | ---: |
| Logiche (script) | 46 | — |
| Immagini, animazioni, suoni | 43, 151, 28 | — |
| **Messaggi** | **1.883** (1.762 diversi) | 1.743 testi (1.519 diversi) |
| Parole nei messaggi | circa 17.700 | — |
| Caratteri | circa 99.000 | — |
| Lunghezza dei messaggi | mediana 39 caratteri, massimo 490 | — |
| Vocabolario del parser | 1.086 parole in 336 gruppi | — |
| Oggetti dell'inventario | 20, più il segnaposto 0 | — |

**Larry ha più o meno lo stesso numero di testi di Zork I.** Le logiche con più messaggi sono la 53 (187), la 0 (178), la 36 (113), la 15 (83) e la 22 (72).

### Cose che il traduttore deve sapere

- **Codici dentro i messaggi**: 119 messaggi contengono codici che l'interprete sostituisce mentre stampa. `%vN` è il valore di una variabile, `%mN` un altro messaggio della stessa logica, `%wN` una parola scritta dal giocatore, `%sN` una stringa. Vanno lasciati com'erano, come le desinenze tra graffe di Z-Machine Rebirth.
- **A capo scritti a mano**: 233 messaggi hanno a capo fissi, soprattutto le domande del **quiz iniziale** sugli anni '70, con le risposte incolonnate. In italiano vanno incolonnate di nuovo, e il quiz va un po' adattato perché è pieno di riferimenti americani.
- **Solo ASCII**: nessun messaggio usa caratteri oltre il 126. Il carattere del PC (code page 437) ha però à è é ì ò ù, quindi l'interprete potrà stamparli senza disegnare nulla.
- **Spazio sullo schermo**: le finestre dei messaggi vanno a capo da sole, ma alcuni testi si scrivono in punti fissi dello schermo (barra di stato, menu, quiz). L'italiano è più lungo dell'inglese: va controllato giocando.
- **Battute e doppi sensi** di Al Lowe: serve un glossario dello stile oltre che dei nomi.

## 4. Cosa vuol dire per il metodo di traduzione

Il metodo di Z-Machine Rebirth vale quasi pari pari:

| Z-Machine Rebirth | AGI Rebirth |
| --- | --- |
| Indirizzo del testo | **Numero della logica + numero del messaggio** (per esempio `53.12`): fisso per una data release, come l'indirizzo in Zork |
| `strings_<lingua>.json` nel pacchetto | Uguale |
| `input_<lingua>.json`: parole italiane → parole del dizionario inglese | Uguale: le parole italiane si trasformano in parole di `words.tok`. Basta una parola qualunque del gruppo giusto |
| `objects_<lingua>.json` con genere e numero | Serve meno: i messaggi sono quasi sempre frasi intere. I 20 nomi dell'inventario si traducono come testi |
| Desinenze tra graffe | Probabilmente inutili; da rivalutare dopo aver giocato in italiano |
| Codici di Zork da non toccare | I codici `%v`, `%m`, `%w`, `%s` |

Il testo inglese estratto (`games/lsl1/messaggi_en.json`, creato dallo script) resta in locale nella cartella `games/`, che è esclusa da git.

## 5. Cosa serve per leggere e giocare

In ordine, ed è anche la base del piano a fasi:

1. **Risorse**: indici e volumi, con la verifica delle impronte. È semplice e si prova subito.
2. **Testi e vocabolario**: messaggi decifrati, `words.tok`, `object`. Il primo traguardo per le traduzioni: `--strings` ed `--export-csv` come in Z-Machine Rebirth.
3. **Immagini PIC**: il disegno vettoriale con i riempimenti. Si confronta pixel per pixel con ScummVM.
4. **Logiche**: l'interprete del bytecode (circa 180 comandi e una ventina di condizioni), variabili, flag, cambi di stanza.
5. **VIEW e oggetti animati**: movimento, priorità e collisioni con lo schermo delle priorità.
6. **Parser e finestre di testo**: input, messaggi, menu, inventario.
7. **Suono**: tre voci più il rumore, generati in tempo reale.
8. **Salvataggi**.

## 6. Da verificare

- La release esatta del gioco, dall'MD5 di `logdir` nella tabella di ScummVM.
- Se la versione GOG ha gli stessi file. Se non li ha, si aggiungono le sue impronte.
- Quali messaggi si scrivono in punti fissi dello schermo, e quanto spazio hanno.
- Se il quiz iniziale si può saltare: nell'originale c'è una combinazione di tasti per farlo. Va deciso se offrirla anche in italiano.

## Fonti

- *AGI Specifications*, a cura della comunità AGI (Peter Kelly, Lance Ewing e altri).
- Il motore AGI di ScummVM (GPL), cartella `engines/agi`.
