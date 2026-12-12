# Sessione 3: immagini PIC e carattere 8x8

*Scritto l'11 dicembre 2026.* Terza sessione di sviluppo, fase 2 dell'[Architettura](06-architettura.md#6-piano-a-fasi). L'interprete impara a disegnare le stanze: le 43 immagini PIC di Larry, sul piano dei colori e su quello delle priorità. Le immagini si vedono in un PNG con `--picture` e nella finestra del PC, scorrendole con le frecce. Alla fine si sceglie e si prepara il carattere 8x8 per i testi del gioco.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer indica i numeri delle classi che vuole scrivere, oppure dice "fai tutto tu".

## 1. Come è fatta un'immagine PIC

Una PIC non è un'immagine a pixel: è una **lista di comandi di disegno**. Ogni comando è un byte da `F0` a `FA`, seguito dai suoi numeri; `FF` chiude l'immagine.

| Byte | Comando | Numeri dopo |
| --- | --- | --- |
| `F0` | Colore del piano dei colori, disegno acceso | 1: il colore (0-15) |
| `F1` | Disegno sul piano dei colori spento | — |
| `F2` | Colore del piano delle priorità, disegno acceso | 1: la priorità (0-15) |
| `F3` | Disegno sul piano delle priorità spento | — |
| `F4` | Linee "a scalino", prima in verticale | x, y, poi y, x, y… alternati |
| `F5` | Linee "a scalino", prima in orizzontale | x, y, poi x, y, x… alternati |
| `F6` | Linee assolute | coppie x, y |
| `F7` | Linee relative | un punto, poi spostamenti brevi in un byte |
| `F8` | Riempimento | coppie x, y da cui riempire |
| `F9` | Forma del pennello | 1: dimensione, forma (cerchio o quadrato) e se è "a spruzzo" |
| `FA` | Punti con il pennello | coppie x, y (e un numero per lo spruzzo) |

- I due piani sono di **160x168 punti**. All'inizio il piano dei colori è tutto bianco (15) e quello delle priorità tutto rosso (4).
- Il **riempimento** si allarga solo sui punti ancora "vuoti": bianchi sul piano dei colori, rossi su quello delle priorità. È la parte con più casi strani.
- Le **linee** usano l'algoritmo di Sierra, con il suo arrotondamento: un pixel diverso cambia un riempimento, quindi va copiato con cura.
- Lo **spruzzo** usa tabelle fisse e un generatore pseudo-casuale semplice, sempre uguale: lo stesso disegno dà sempre gli stessi pixel.

I dettagli sono nelle *AGI Specifications*. Il disegno di ScummVM (`engines/agi/picture.cpp`) è il riferimento per i casi dubbi.

## 2. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `EgaPalette` | `:engine-agi`, `screen` | I 16 colori EGA come numeri ARGB, per PNG e finestra | Facile |
| 2 | `PicturePlanes` | `:engine-agi`, `picture` | I due piani di 160x168 byte, con `colorAt`, `priorityAt` e i valori iniziali | Facile |
| 3 | `PictureLines` | `:engine-agi`, `picture` | Punto e linea con l'arrotondamento di Sierra, linee a scalino | Media |
| 4 | `PictureFill` | `:engine-agi`, `picture` | Il riempimento sui due piani, con le regole dei punti vuoti. Con una coda, non ricorsivo, così non finisce lo stack | Media |
| 5 | `PicturePen` | `:engine-agi`, `picture` | Pennello: cerchio o quadrato, da 0 a 7, pieno o a spruzzo con la tabella fissa | Media |
| 6 | `PictureRenderer` | `:engine-agi`, `picture` | Legge i comandi `F0`-`FF` e chiama linee, riempimento e pennello. Un comando sconosciuto si salta fino al prossimo `F0`-`FF`, come fa l'originale | Media |
| 7 | `--picture` | `:tools-extractor` | `--picture <cartella> <numero> <png>`: piano dei colori e piano delle priorità affiancati, punti larghi il doppio (320x168 ciascuno), con `javax.imageio` | Facile |
| 8 | `PixelImage` | `:shared-ui` | Mostra un'immagine a pixel con scalatura intera e pixel nitidi. Si parte da quello di Open Mutant Rebirth | Facile (riuso) |
| 9 | `PictureViewer` | `:shared-ui` | Schermata di prova a gioco installato: frecce per cambiare immagine, `P` per il piano delle priorità, il numero in alto | Facile |
| 10 | `Font8x8` | `:engine-agi`, `screen` | Il carattere 8x8 dei testi del gioco, letto da una risorsa, con à è é ì ò ù | Facile |
| 11 | `TextDrawing` | `:engine-agi`, `screen` | Scrive un testo nel framebuffer, su una griglia di 40x25 caratteri, con colore del testo e dello sfondo | Facile |

Niente framework: `PictureRenderer` riceve i byte della PIC e i due piani, e li riempie.

## 3. Il carattere 8x8: da scegliere

Il carattere originale di Sierra (`hgc_font`) non si usa. Tre possibilità:

| Opzione | Licenza | Pro | Contro |
| --- | --- | --- | --- |
| **A. `font8x8` di Daniel Hepper** | Pubblico dominio (da verificare nel repository) | Ha ASCII e le lettere accentate latine; nessun obbligo | Un po' diverso dal carattere del PC dell'epoca |
| B. *Ultimate Oldschool PC Font Pack* (VileR) | CC BY-SA 4.0 | È il carattere del PC IBM, identico all'originale | Crediti obbligatori e il carattere resta CC BY-SA |
| C. Disegnato apposta e generato dal progetto | CC0 | Tutto nostro | Più lavoro, e va disegnato bene |

**Consigliata: A**, se la licenza è confermata: libera da obblighi e già completa di accenti. In ogni caso il carattere si salva come risorsa JSON o binaria in `:engine-agi`, con la sua licenza in `resources/licenses/`.

## 4. Risorse

| Risorsa | Dove | Contenuto |
| --- | --- | --- |
| Tabelle del pennello | Nel codice di `PicturePen` | Le tabelle fisse dello spruzzo e delle forme dei pennelli: dati del formato, non del gioco |
| `font8x8.json` (o `.bin`) | `:engine-agi`, risorse | Il carattere scelto al punto 3, con la licenza |
| `games/lsl1/pictures/` | Fuori da git | I PNG creati con `--picture` |

## 5. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| I piani iniziano bianco e rosso | `:engine-agi` | No |
| Una linea orizzontale, una verticale e una diagonale accendono i punti attesi | `:engine-agi` | No |
| Le linee a scalino `F4` e `F5` | `:engine-agi` | No |
| Il riempimento si ferma ai bordi disegnati e non esce dal piano | `:engine-agi` | No |
| Il riempimento non tocca un piano spento | `:engine-agi` | No |
| Il pennello quadrato e quello a cerchio di dimensione 1 | `:engine-agi` | No |
| Un comando sconosciuto si salta | `:engine-agi` | No |
| `TextDrawing` scrive una lettera nella cella giusta | `:engine-agi` | No |
| Larry: tutte le 43 immagini si disegnano senza errori | `:tools-extractor` | Sì |
| Larry: l'impronta dei pixel di tre immagini resta uguale (test di non regressione) | `:tools-extractor` | Sì |

Il test di non regressione non dice se l'immagine è giusta: dice solo che non cambia per sbaglio. Che sia giusta lo controlla il maintainer a occhio, confrontandola con ScummVM (punto 6).

## 6. Come si controlla che un'immagine sia giusta

Prima scelta: **a occhio**, con `--picture` e la finestra, confrontando con il gioco in ScummVM. Le differenze di un pixel si vedono quasi sempre perché un riempimento "esce" o non arriva.

Se servirà più precisione: schermate di ScummVM salvate in `games/lsl1/riferimento/`, confrontate pixel per pixel solo nella zona dell'immagine. È più lavoro, perché nelle schermate ci sono anche i personaggi e la barra di stato: si valuta solo se il controllo a occhio non basta.

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 3a | Classi 1-3 e 6 senza riempimento e pennello, più `--picture` | I contorni delle stanze in PNG |
| 3b | Classi 4-5: riempimento e pennello | Le 43 immagini complete in PNG; le guardi e dici se sembrano giuste |
| 3c | Classi 8-9: le immagini nella finestra del PC | Scorri le stanze con le frecce |
| 3d | Classi 10-11: il carattere 8x8 scelto al punto 3 | Una riga di testo con gli accenti nella finestra |

Alla fine di ogni blocco mi fermo, mando un resoconto breve e aspetto il via.

## 8. Da scegliere

1. Le classi che il maintainer vuole scrivere, oppure "fai tutto tu". Per allenarsi consiglio la **4 `PictureFill`**: un algoritmo classico (riempimento con una coda), facile da provare con i test.
2. Il carattere 8x8: A, B o C (punto 3). Serve solo per il blocco 3d.

Scelte del maintainer: **fai tutto tu**, carattere **A** (`font8x8`).

## 9. Implementazione

### Blocco 3a (fatto)

- `EgaPalette` (`screen`): i 16 colori EGA in ARGB.
- `PicturePlanes` (`picture`): i due piani di 160x168, bianco e rosso all'inizio.
- `PictureLines`: punto e linea di Sierra. Le linee verticali e orizzontali sono a parte; le altre usano i due errori che partono da metà della distanza più lunga. Le coordinate fuori dal piano si fermano al bordo.
- `renderPicture`: legge i comandi `F0`-`F7` e `FF`. `F8`, `F9` e `FA` per ora leggono solo i loro numeri e non disegnano: arrivano nel blocco 3b. Un byte sconosciuto si salta.
- `--picture <cartella> <numero|tutte> <png o cartella>`: piano dei colori e piano delle priorità affiancati, 640x168.
- Test: 9 per il disegno, 1 su Larry. In tutto **76 test**.

Prova sulla copia del maintainer: `--picture games/lsl1/gioco tutte games/lsl1/pictures` salva le 43 immagini. I contorni si riconoscono: il titolo "Land of the Lounge Lizards" (immagine 1), la facciata dell'hotel con il palo della luce (immagine 11). Senza riempimento alcune immagini sono quasi vuote: la 7, per esempio, è solo un riempimento nero.

### Blocco 3b (fatto)

Riempimento e pennello sono copiati da `engines/agi/picture.cpp` di ScummVM (GPLv3 come noi), letto prima di scrivere il codice.

- `PictureFill.kt`: `fill`, riempimento a righe con una pila di punti. Un punto è vuoto se è bianco sul piano dei colori o rosso su quello delle priorità; con tutti e due i piani accesi conta solo quello dei colori, come nell'originale.
- `PicturePen`: forma del pennello (dimensione, quadrato o cerchio, spruzzo), le tabelle dei cerchi e il generatore dello spruzzo (`xor 0xB8`). Con lo spruzzo, prima di ogni punto c'è il numero che fa partire il generatore.
- Due correzioni al blocco 3a, trovate confrontando con ScummVM:
  - nella linea, la metà della distanza va all'errore dell'asse più corto, non a quello più lungo;
  - `F9` legge sempre il byte dopo, anche se è da `F0` in su.
- Il test su Larry torna severo: nessuna delle 43 immagini resta vuota.
- Test: 7 nuovi per riempimento e pennello. In tutto **83 test**.

Prova sulla copia del maintainer: le 43 immagini in `games/lsl1/pictures` sono complete e a colori. Il titolo (1), la piramide della Sierra (3) e la facciata dell'hotel (11) sembrano giuste. Il controllo a occhio di tutte le stanze lo fa il maintainer.

### Blocco 3c (fatto)

- `PixelImage` (`:shared-ui`): `imageBitmapOf` con `expect`/`actual` per PC e Android e il disegno a scala intera senza filtri, ripresi da Open Mutant Rebirth.
- `PictureViewer`: a gioco installato l'app mostra le stanze, ogni punto largo il doppio (320x168). Frecce sinistra e destra per cambiare immagine, `P` per il piano delle priorità; in alto il numero dell'immagine. È una schermata di prova: lascerà il posto all'interprete nella fase 3.
- La finestra del PC passa a 680x440, così l'immagine entra al doppio anche con la barra del titolo e la riga in alto.
- `PictureWindowTest` (`:desktop`): con il test di Compose va alla stanza 11, preme `P` e salva le due schermate in `build/`. Senza `agi.game.dir` non fa nulla.
- In tutto **84 test**.

### Blocco 3d (fatto)

- Licenza verificata: il README e i file di `font8x8` dicono "License: Public Domain"; i disegni vengono dai caratteri VGA di Marcel Sondaar / IBM, anch'essi di pubblico dominio. Con l'ok del maintainer ho scaricato `font8x8_basic.h` e `font8x8_ext_latin.h` e li ho convertiti senza cambiare i disegni.
- `font8x8.txt` (`content-pack`, risorse): 191 caratteri, da U+0020 a U+007E e da U+00A0 a U+00FF, una riga per carattere (codice e 8 byte). La nota di licenza è in `shared-ui/.../licenses/PD-font8x8.txt` e in [Licenze e marchi](03-licenze-e-marchi.md).
- `Font8x8` e `parseFont8x8` (`:engine-agi`, `screen`): le lettere che mancano si disegnano come "?".
- `TextScreen` (in `TextDrawing.kt`): lo schermo 320x200 in colori EGA, `write` su una griglia di 40x25 con colore del testo e dello sfondo. Il testo oltre la riga si tronca.
- `loadGameFont` (`content-pack`) legge il carattere dalle risorse.
- La finestra delle stanze mostra sotto l'immagine la riga "Larry è qui: à è é ì ò ù, perché no?".
- Test: 4 per il testo, 1 per il carattere del gioco. In tutto **89 test**.

**Sessione 3 conclusa.** La schermata della finestra, dal test di Compose, è `build/screenshot-sessione-3d-colori.png`.
