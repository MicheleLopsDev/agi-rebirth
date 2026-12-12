# Sessione 5: VIEW, oggetti animati e Larry che cammina

*Scritto il 12 dicembre 2026.* Quinta sessione di sviluppo, fase 4 dell'[Architettura](06-architettura.md#6-piano-a-fasi). L'interprete impara a disegnare i **personaggi e gli oggetti che si muovono**: le risorse VIEW, gli oggetti animati sopra la stanza, il movimento, il ciclo a 20 battiti al secondo e la tastiera. Alla fine l'animazione del titolo di Larry si vede nella finestra del PC e Larry cammina con le frecce.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer indica i numeri delle classi che vuole scrivere, oppure dice "fai tutto tu".

## 1. Come è fatta una VIEW

Una VIEW è un personaggio o un oggetto, con tutte le sue pose.

- **Intestazione**: 2 byte che non servono, il numero di **loop**, 2 byte con la posizione della descrizione (solo per gli oggetti dell'inventario), poi la posizione di ogni loop.
- **Un loop** è una sequenza di pose, di solito una direzione: Larry ha un loop per camminare a destra, uno a sinistra, uno verso lo schermo e uno verso il fondo. Comincia con il numero di **cel**, seguito dalla posizione di ogni cel.
- **Un cel** è un'immagine: larghezza, altezza, un byte con il colore trasparente (4 bit bassi) e un'indicazione di specchio (4 bit alti), poi le righe compresse. Ogni byte è un colore (4 bit alti) ripetuto un certo numero di volte (4 bit bassi); `00` chiude la riga.
- **Lo specchio**: per risparmiare spazio un loop può usare i cel di un altro loop girati da sinistra a destra. Il bit alto dice che il cel è condiviso, i 3 bit successivi dicono a quale loop appartiene davvero: negli altri loop si disegna specchiato.
- I pixel di AGI sono larghi il doppio: un cel largo 20 occupa 40 pixel dello schermo, come le stanze.

Larry ha **151 VIEW**, 274 loop e 1.121 cel, il più grande di 82x106; 254 cel sono condivisi con lo specchio. Il conto viene da uno script di prova sulla copia del maintainer: il formato qui sopra torna per tutte.

## 2. Come si muove un oggetto animato

Il gioco ha fino a 16 **oggetti animati** (`o0` è Larry, l'"ego"). Ognuno ha una posizione (x, y del piede sinistro), una VIEW, un loop, un cel, una priorità e il modo in cui si muove.

- **La priorità** dice chi sta davanti a chi. Se non è fissata con `set.priority`, dipende da y: sopra la riga 48 vale 4, poi cresce di 1 ogni 12 righe fino a 14 (le priorità 15 si danno solo con `set.priority`). Un pixel dell'oggetto si disegna solo dove la priorità della stanza in quel punto non è più alta: così Larry passa dietro il bancone.
- **Le linee di controllo** sono disegnate nel piano delle priorità con i colori da 0 a 3: 0 è un muro, 1 è un muro solo per chi non ignora i blocchi, 2 accende il flag `f3` quando Larry ci passa sopra, 3 è l'acqua.
- **Il movimento**: ogni `step.time` cicli l'oggetto si sposta di `step.size` pixel nella sua direzione (1-8, in senso orario dall'alto; 0 fermo). Larry prende la direzione dalle frecce (`v6`); gli altri possono andare verso un punto (`move.obj`, accende un flag all'arrivo), vagare (`wander`) o seguire Larry (`follow.ego`).
- **I bordi**: quando Larry tocca l'orizzonte o un bordo dello schermo, il numero del bordo va in `v2` (1 alto, 2 destra, 3 basso, 4 sinistra); per gli altri oggetti in `v4` e `v5`. La logica della stanza decide se cambiare stanza.
- **L'animazione**: ogni `cycle.time` cicli il cel avanza. Si può fermare, andare all'indietro o fermarsi all'ultimo cel accendendo un flag (`end.of.loop`, usato per le porte). Se il loop non è fissato, cambia da solo con la direzione.
- **Il ciclo del gioco**: ogni ciclo aspetta `v10` ventesimi di secondo, legge i tasti, esegue la logica 0, muove e anima gli oggetti e ridisegna.

I numeri esatti (tabella delle priorità, scelta del loop dalla direzione, ordine delle operazioni nel ciclo) si prendono da ScummVM (`engines/agi/view.cpp`, `motion.cpp`, `checks.cpp`, `cycle.cpp`), letti prima di scrivere il codice, come per le immagini e i comandi.

## 3. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `ViewResource` | `:engine-agi`, `view` | Legge una VIEW: loop, cel, righe compresse, specchio. Un cel diventa un rettangolo di colori con il trasparente | Media |
| 2 | `--view` | `:tools-extractor` | `--view <cartella> <numero\|tutte> <png o cartella>`: tutti i cel di una VIEW in una griglia, un loop per riga | Facile |
| 3 | `PriorityBands` | `:engine-agi`, `view` | La priorità che corrisponde a una riga y, e la riga più alta di una priorità | Facile |
| 4 | `AnimatedObject` | `:engine-agi`, `view` | I dati di un oggetto animato: posizione, VIEW, loop, cel, priorità, passo, direzione, modo di muoversi e di animarsi, le opzioni (`ignore.blocks`, `fix.loop`…) | Facile (molti campi) |
| 5 | `GameScreen` | `:engine-agi`, `view` | La stanza con gli oggetti sopra: copia i piani della PIC, disegna i cel in ordine di y rispettando le priorità, `add.to.pic` che incolla un cel nella stanza per sempre | Media |
| 6 | `ObjectCommands` | `:engine-agi`, `logic` | I comandi sugli oggetti e sulla stanza: `animate.obj`, `draw`, `erase`, `position`, `set.view`, `set.loop`, `set.cel`, `set.priority`, `load.pic`, `draw.pic`, `show.pic`, `add.to.pic`, `stop.update`… e i test `posn`, `obj.in.box`, `center.posn`, `right.posn` | Media (tanti, ma brevi) |
| 7 | `Animation` | `:engine-agi`, `view` | L'avanzare dei cel: normale, all'indietro, fino all'ultimo con il flag; il loop scelto dalla direzione | Media |
| 8 | `Motion` | `:engine-agi`, `view` | Il passo di ogni oggetto: direzione di Larry dalle frecce, `move.obj`, `wander`, `follow.ego`; muri, linee di controllo, orizzonte, bordi in `v2`, `v4`, `v5` | Difficile |
| 9 | `Interpreter` (aggiornato) | `:engine-agi`, `logic` | Il ciclo completo: tasti, logica 0, movimento, animazione, disegno. Al cambio di stanza ferma gli oggetti come l'originale | Media |
| 10 | `GameWindow` | `:shared-ui` | La finestra che fa girare il gioco a 20 battiti al secondo: lo schermo a scala intera, frecce e tastierino numerico per Larry. Il visore delle stanze resta, con un tasto | Media |
| 11 | `--run` (aggiornato) | `:tools-extractor` | `--run <cartella> <cicli> [<png>] [--tasti <ciclo:tasto,…>]`: salva lo schermo finale e può premere tasti finti, per provare senza finestra | Facile |

## 4. Prima del parser: come arrivare alla strada

Il gioco parte con l'animazione del titolo (stanza 1), poi il quiz sull'età, che chiede di scrivere le risposte. Il parser arriva solo nella fase 5, quindi senza aiuto Larry non arriva mai sulla strada (stanza 11).

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Stanza di partenza per le prove** | Un'opzione da sviluppatore (`--stanza 11` in `--run`, un campo nella finestra) entra direttamente in una stanza; la sessione si chiude con Larry che cammina davvero sulla strada | Le variabili che il quiz avrebbe impostato restano a 0; si toglie o si nasconde quando c'è il parser |
| B. Fermarsi al titolo | Nessuna scorciatoia | Il punto di controllo finale è solo l'animazione del titolo: Larry non cammina |

**Consigliata: A.** È solo per le prove: il gioco normale parte sempre dalla logica 0.

## 5. Risorse

| Risorsa | Dove | Contenuto |
| --- | --- | --- |
| `games/lsl1/views/` | Fuori da git | Le 151 VIEW di Larry in PNG, create con `--view`: sono disegni del gioco |
| Schermate dei test | `desktop/build/` | La finestra con il titolo e con la strada, dal test di Compose |

Nessuna risorsa nuova nel repository.

## 6. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| Un cel fatto a mano si decomprime nei colori giusti, con il trasparente | `:engine-agi` | No |
| Un cel condiviso si disegna specchiato nell'altro loop | `:engine-agi` | No |
| Le bande di priorità: riga 0 → 4, riga 48 → 5, riga 167 → 14 (da confermare con ScummVM) | `:engine-agi` | No |
| Un oggetto dietro una zona di priorità più alta resta nascosto | `:engine-agi` | No |
| Un oggetto si ferma davanti a un muro (colore 0) e passa se ignora i blocchi dove serve | `:engine-agi` | No |
| Larry che tocca il bordo destro mette 2 in `v2` | `:engine-agi` | No |
| `end.of.loop` accende il flag all'ultimo cel | `:engine-agi` | No |
| `move.obj` arriva al punto e accende il flag | `:engine-agi` | No |
| Larry: tutte le 151 VIEW si leggono (1.121 cel) | `:tools-extractor` | Sì |
| Larry: dopo qualche ciclo nella stanza 1 ci sono oggetti animati disegnati | `:tools-extractor` | Sì |
| Larry: nella stanza 11, con la freccia a destra per 20 cicli, x di Larry cresce | `:tools-extractor` | Sì |
| Schermata della finestra con il titolo | `:desktop` | Sì |

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 5a | Classi 1-3: VIEW, `--view`, priorità | Le 151 VIEW di Larry in PNG; ne guardi qualcuna |
| 5b | Classi 4-6: oggetti, schermo, comandi | `--run` salva la stanza 1 con gli oggetti fermi al loro posto |
| 5c | Classi 7-9 e 11: animazione, movimento, ciclo | `--run` salva il titolo animato a cicli diversi; con la stanza di partenza Larry si sposta |
| 5d | Classe 10: la finestra | Fai partire la finestra, guardi il titolo e porti Larry sulla strada con le frecce |

Alla fine di ogni blocco mi fermo, mando un resoconto breve e aspetto il via.

## 8. Da scegliere

1. Le classi che il maintainer vuole scrivere, oppure "fai tutto tu". Per allenarsi consiglio la **3 `PriorityBands`** (un conto e due test) o la **1 `ViewResource`** (lettura di byte compressi, simile a quella delle immagini).
2. Come arrivare alla strada prima del parser: A o B (punto 4).

Scelte del maintainer: **fai tutto tu**, **stanza di partenza per le prove** (A).

## 9. Implementazione

### Blocco 5a (fatto)

Prima del codice ho letto `view.cpp` e la tabella delle priorità di ScummVM (in `graphics.cpp`). Quello che hanno confermato o corretto:

- Le posizioni dei loop sono contate dall'inizio della risorsa; quelle dei cel **dall'inizio del loop**.
- Ogni riga di un cel finisce con un byte `00`, anche quando è già piena; i punti che restano sono trasparenti.
- **Lo specchio si decide quando si legge la VIEW**: un cel con il bit alto acceso, letto in un loop diverso da quello scritto nei bit 4-6, si salva già girato, compresi i punti trasparenti in fondo alla riga. Chi disegna non deve sapere nulla dello specchio.
- La tabella delle priorità ha 14 bande da 12 righe; le prime quattro valgono tutte 4. Quindi la riga 167 vale **14**, non 15.

Fatto:

- `ViewResource`, `ViewLoop`, `Cel` e `readView` (`engine/view`): una VIEW rovinata dà un errore con il suo numero, non un crash.
- `PriorityBands`: `priorityOf(riga)` e `firstRowOf(priorità)`.
- `--view <cartella> <numero|tutte> <png o cartella>`: un loop per riga, punti larghi il doppio, sfondo blu-grigio dove il cel è trasparente.
- Test: 7 con VIEW fatte a mano (righe, trasparenza, specchio, descrizione, errori, bande) e `LarryViewsTest`: 151 VIEW, 274 loop, 1.121 cel. I cel con il bit dello specchio sono 254, ma ognuno compare dritto nel suo loop e girato nell'altro, quindi quelli girati sono 127.
- **119 test**, tutti verdi. Le 151 VIEW di Larry sono in `games/lsl1/views/` (fuori da git): la VIEW 0 è Larry che cammina nelle quattro direzioni, con il loop verso sinistra specchiato da quello verso destra.

### Blocco 5b (fatto)

Prima del codice ho fatto leggere `op_cmd.cpp`, `op_test.cpp`, `sprite.cpp`, `checks.cpp`, `motion.cpp` e `cycle.cpp` di ScummVM. Servono anche al blocco 5c. Le cose meno ovvie:

- **Un oggetto non può stare dappertutto**: `draw` e `reposition` lo spostano nel posto libero più vicino, girando a spirale (1 a sinistra, 1 in basso, 2 a destra, 2 in alto…). L'originale cerca per sempre; qui, se non c'è posto, l'oggetto resta dov'era.
- **Sopra una linea di controllo** (priorità 0, 1, 2) non si sa chi sta davanti: si scende nella stessa colonna fino alla prima priorità vera.
- **`add.to.pic`** incolla il cel nella stanza e, con un margine da 0 a 3, disegna intorno ai piedi un riquadro di quella linea di controllo: è il modo in cui un mobile diventa un muro.
- **`animate.obj`** azzera le opzioni, compresa la priorità fissata, ma tiene VIEW e posizione.
- **Chi esce da un bordo** entra nella stanza nuova da quello opposto; `v16` prende il numero della VIEW di Larry.

Fatto:

- `AnimatedObject`: VIEW, loop e cel, posizione, priorità e opzioni. I campi del movimento arrivano nel 5c.
- `GameScreen`: la stanza vuota (`background`) e quello che si vede (`visible`). L'originale cancella e ridisegna solo ciò che si muove; qui si ricompone tutto a ogni ciclo, che è più semplice. La stanza nuova compare solo con `show.pic`.
- `drawCel` e `ObjectPlacement`, due pezzi in più rispetto alla lista: il disegno di un cel e le regole su dove un oggetto può stare.
- `ObjectCommands`: i comandi sulla stanza e sugli oggetti, e i test `posn`, `obj.in.box`, `center.posn`, `right.posn`.
- `--run <cartella> <cicli> [<png>] [--stanza <numero>]`: salva lo schermo finale. **La stanza di partenza è anticipata dal 5c**: nel titolo gli oggetti entrano solo quando passa il tempo, e l'orologio del gioco (`v11`) non c'è ancora, quindi con la sola stanza 1 non si poteva controllare il disegno degli oggetti.
- **138 test**, tutti verdi; l'app Android si compila.

Controllo a occhio: la stanza 1 mostra il titolo con le scritte incollate da `add.to.pic`; la stanza 11 mostra Larry davanti alla porta di Lefty's.

**Da aggiungere al 5c**: l'orologio del gioco (`v11` secondi, `v12` minuti, `v13` ore, `v14` giorni), che non era nella lista. Senza, l'animazione del titolo non parte.

### Blocco 5c (fatto)

Regole prese da `checks.cpp`, `motion.cpp`, `cycle.cpp`, `view.cpp` e `keyboard.cpp` di ScummVM. L'ordine di un ciclo:

1. passa il tempo di un ciclo (`v10` ventesimi di secondo; con 0 un quarantesimo) e l'orologio avanza;
2. si legge **un** tasto;
3. si scelgono le direzioni: Larry da `v6`, gli altri dal loro modo di muoversi;
4. gira la logica 0; se cambia stanza, riparte subito nello stesso ciclo;
5. si cambiano loop e cel, poi ogni oggetto fa il suo passo;
6. si ridisegna e si dimenticano tasto e comando del giocatore.

Le cose meno ovvie:

- **Arrivare vicino basta**: `move.obj` si ferma quando il punto è a meno di un passo, non esattamente sopra.
- **Premere di nuovo la stessa freccia ferma Larry**, come nell'originale: non serve tenerla premuta.
- **`end.of.loop` salta il primo cambio di cel**, così la posa di partenza si vede.
- **Chi segue Larry e resta bloccato** va a caso per un po', poi riprova.

Fatto:

- `Animation`, `Motion`, `GameClock` e `Keyboard`, tutte in `engine/logic` e non in `view` come diceva la lista, perché leggono e scrivono variabili e flag.
- `Interpreter`: il ciclo completo, `pressKey` e `cycleMilliseconds`, cioè ogni quanto la finestra deve chiamare `cycle()`. L'orologio avanza con i cicli e non con l'ora del PC: le prove danno sempre gli stessi tempi.
- I comandi su movimento, animazione, `block`, controllo di Larry e `set.key`.
- `--run … [--tasti <ciclo:tasto,…>]`, per esempio `--tasti 6:giu,12:destra`. Nomi: `su`, `destra`, `giu`, `sinistra`, `fermo`, `invio`, `esc`, `tab`, `spazio`, da `f1` a `f10`, oppure un carattere.
- **163 test**, tutti verdi; l'app Android si compila.

Controllo a occhio: il titolo si anima (passano la nuotatrice e Larry, poi i nomi degli autori); sulla strada Larry cammina e, uscendo di lato, arriva nel vicolo (stanza 9), dove può comparire il rapinatore. Premendo invio nel titolo si passa al quiz sull'età, che per ora chiude il gioco perché non si può ancora scrivere la risposta.

**Da risolvere nel 5d**: alcune logiche aspettano un tasto girando su `have.key` (la schermata di aiuto di F1, la calcolatrice). Nell'interprete di adesso quel giro non finisce mai e la finestra resterebbe bloccata: `have.key` deve poter aspettare il tasto senza fermare la finestra.

### Blocco 5d (fatto, da provare dal maintainer)

**Come si aspetta un tasto.** Alcune logiche girano a vuoto finché non arriva un tasto, e più avanti anche i messaggi e le domande fermeranno una logica a metà.

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Funzioni `suspend`** | Un solo thread, niente dati condivisi; chiudendo la finestra il gioco si ferma da solo; va bene su PC e Android | `cycle()` si può chiamare solo da una coroutine, anche nei test |
| B. Il gioco su un thread suo | Nessuna parola in più nel codice | Tasti e schermo condivisi tra due thread, da proteggere; il thread va fermato a mano |

Scelta: **A**. Le coroutine erano già previste nel version catalog per il ciclo della finestra.

`have.key` ha due usi: quasi sempre è una domanda fatta una volta per ciclo ("è arrivato un tasto?"), qualche volta è un giro di attesa. L'interprete li distingue così: la prima domanda senza tasto riceve subito "no"; dalla seconda in poi, nello stesso ciclo, si lascia passare un attimo e si prende il primo tasto che arriva. Nelle 46 logiche di Larry non ci sono altri giri che dipendono da chi gioca.

Fatto:

- `GameWindow` e `RunningGame` in `shared-ui`: il gioco parte dal titolo, alla velocità di `v10`. Lo schermo è già quello intero, 320x200, con le righe del testo ancora vuote.
- In alto, i comandi per le prove: **Dal titolo**, **Dalla strada** (stanza 11), **Stanze**. Nel visore delle stanze **Invio** entra nella stanza che si sta guardando, se ne esiste la logica.
- `AgiKeys`: frecce, tastierino numerico con e senza Bloc Num (anche le diagonali), tasti funzione, Alt e una lettera. Un tasto tenuto premuto vale una volta sola: se no, con la ripetizione automatica, Larry partirebbe e si fermerebbe di continuo.
- `newGame` in `GameLoader`: prepara una partita dai file, per la finestra e per `--run`.
- `--tasti` accetta anche `alt-x` e simili.
- La finestra è un po' più alta (490), altrimenti lo schermo del gioco non ci starebbe al doppio.
- **166 test**, tutti verdi; l'app Android si compila. Il test della finestra fa partire il gioco, aspetta l'animazione del titolo, va sulla strada con un clic e porta Larry nel vicolo con le frecce.

**Cosa non c'è ancora**: testi, messaggi, menu, riga dei comandi e suoni. Premendo un tasto nel titolo si passa al quiz sull'età, che chiude subito il gioco: si riparte con **Dalla strada**. Se Larry muore non si vede il messaggio, e si riparte allo stesso modo.
