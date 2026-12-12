# Sessione 8: l'italiano e i salvataggi

*Scritto il 12 dicembre 2026.* Ottava sessione di sviluppo, fase 7 dell'[Architettura](06-architettura.md#6-piano-a-fasi). Alla fine **Larry si gioca in italiano sul PC, e la partita si salva e si riprende**.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer indica i numeri delle classi che vuole scrivere, oppure dice "fai tutto tu". Il codice arriva dopo la scelta.

## 1. Cosa usa Larry

| Cosa | Quanto | Cosa vuol dire |
| --- | --- | --- |
| Testi già tradotti | 1.866 su 1.903; i 37 rimasti sono vuoti o di soli spazi | Basta leggerli: la prima stesura c'è ([Traduzione di Larry](11-traduzione-larry.md)) |
| Lettere accentate | 541 testi ne hanno almeno una | Il carattere 8x8 che usiamo ha già à, è, é, ì, ò, ù e le maiuscole: niente da disegnare |
| Test `said` | 2.274, con 308 voci diverse del vocabolario | Sono le parole da coprire in `input_it.json`, con i loro sinonimi italiani |
| Nomi di oggetti dentro le frasi (`%o`) | Uno solo, in un messaggio del debugger | **Non serve accordare gli articoli**: `objects_it.json` e le desinenze tra graffe di Zork qui non si usano |
| `save.game` e `restore.game` | 1 e 3 | F5 e F7, i comandi `save` e `restore`, e il "tasto del capo" che obbliga a ricaricare |
| Flag 12 | 3 logiche | Dice che la partita è appena stata ripresa: la logica 0, le slot machine e il blackjack lo guardano |

## 2. Come funziona

### I testi

Ogni messaggio ha il suo indirizzo, per esempio `15.3`: logica 15, messaggio 3. Quando si carica una logica, i suoi messaggi si sostituiscono con quelli italiani; quelli che mancano restano in inglese. Finestre, menu e inventario non cambiano: ricevono già il testo giusto.

Tre attenzioni:

- **I testi che il gioco confronta.** I numeri di telefono (`22.56`-`22.59`) si confrontano con quello che scrive il giocatore: nella traduzione sono uguali all'inglese, e un test lo controlla.
- **Le frasi scritte dall'interprete** e non dal gioco, sei o sette ("You are carrying:", "Press ENTER to quit…"), vanno tradotte anche loro.
- **Le finestre lunghe.** L'italiano è più lungo dell'inglese: un test controlla che ogni messaggio stia nello schermo. Da una prima stima, su righe di 30 caratteri, ne esce solo uno (`37.2`, la tabella delle slot machine): esce anche in inglese, e il gioco gli dà una finestra più larga.

### I comandi

Il comando italiano diventa inglese **prima** di arrivare al parser, come in Zork: "guarda la porta" → "look door". Minuscole, senza accenti, articoli tolti, chiavi più lunghe prima ("anello di diamanti" prima di "anello"). Le parole sconosciute passano così come sono, quindi **l'inglese continua a funzionare** e il gioco risponde "Cosa vuol dire xyzzy?" con la parola scritta dal giocatore.

### I salvataggi

Lo stato di AGI è piccolo: variabili, flag, stringhe, stanza degli oggetti dell'inventario, oggetti animati, riga dei comandi e menu. La stanza non si salva punto per punto: si salva **l'elenco dei comandi che l'hanno disegnata** (`draw.pic`, `add.to.pic`) e si rifanno, come nell'originale. Riprendere assomiglia a ricominciare: lo stato si sostituisce, la musica si ferma, il flag 12 si accende e la logica 0 riparte.

I salvataggi originali (`lllllsg.1` e seguenti) non si leggono.

## 3. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `Translation` | `:engine-agi`, `text` | I testi per indirizzo e i comandi tradotti; chi non ha una voce resta in inglese | Facile |
| 2 | `CommandTranslator` | `:engine-agi`, `text` | Dalla frase italiana a quella inglese: accenti, articoli, chiavi lunghe prima | Media |
| 3 | `newGame`, `InputCommands` e i testi dell'interprete (aggiornati) | `:engine-agi` | Usano la traduzione dove si leggono i messaggi e i comandi | Facile |
| 4 | `InputWords` e `loadTranslation` | `:content-pack` | Leggono `input_it.json` e `strings_it.json`, e controllano che siano per questo gioco (riuso da Zork) | Facile |
| 5 | `SavedGame` | `:engine-agi`, `save` | Tutto quello che serve per riprendere, e come si prende dalla partita e ci si rimette | Media |
| 6 | `PictureHistory` | `:engine-agi`, `view` | L'elenco dei comandi che hanno disegnato la stanza, per rifarla | Facile |
| 7 | `SaveCommands` e la schermata dei posti | `:engine-agi`, `logic` | `save.game` e `restore.game`: scelta del posto, descrizione, conferma | Media |
| 8 | `SaveStore` | `:content-pack` | Scrive e rilegge i salvataggi in JSON, nella cartella dei dati (riuso da Zork) | Facile |
| 9 | `TranslationPackage` | `:content-pack` | Legge un pacchetto zip e lo accetta solo se è per questo gioco (riuso da Zork) | Facile |
| 10 | `--pack` | `:tools-extractor` | Crea il pacchetto `lsl1-it-1.zip` (riuso da Zork) | Facile |
| 11 | `App` e `GameWindow` (aggiornate) | `:shared-ui`, `:desktop` | "Lingua": inglese, italiano, importa una traduzione | Media |

## 4. Scelte

### Come si salva

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Dodici posti con una descrizione**, dentro lo schermo del gioco | Come nell'originale; in Larry si muore spesso, e servono più salvataggi | Una schermata in più da fare |
| B. Un posto solo, come in Zork | Più rapido da scrivere | Un salvataggio fatto nel momento sbagliato rovina la partita |

**Consigliata: A.**

### Il quiz sull'età in italiano

Le domande sono sull'America degli anni '80: difficili per chiunque oggi, tradotte o no.

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Tradotto com'è**, e chi vuole lo salta con Alt-X, il tasto già previsto dal gioco (provato: dalla prima domanda si arriva subito sulla strada; l'età si scrive comunque) | Resta l'originale; niente codice in più | Bisogna sapere che Alt-X esiste: lo si scrive nell'aiuto dell'app |
| B. Riscritto con domande italiane degli anni '80 | Divertente da giocare | Non è più una traduzione; testi da inventare e risposte da far combaciare |

**Consigliata: A.** La B si può fare dopo: è solo un'altra versione dei testi.

### Fin dove arrivano i pacchetti adesso

C'è una differenza importante da Zork. Il testo di Zork è stato pubblicato con licenza MIT; **quello di Larry è ancora commerciale**. Una traduzione deriva da quel testo, e pubblicarla senza il permesso di chi ne ha i diritti è un rischio, anche se è gratuita e con l'avviso di rimozione. Il documento sulle [licenze](03-licenze-e-marchi.md) prevede pacchetti amatoriali, ma la decisione di pubblicare davvero merita un momento suo.

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Pacchetto solo in locale**: si crea con `--pack` e si importa a mano. Se e dove pubblicarlo si decide prima della release (fase 9) | Si gioca subito in italiano; nessun testo del gioco diventa pubblico; sessione più corta | Per ora niente "scarica la traduzione" nell'app |
| B. Anche repository delle traduzioni, indice e download dall'app, come per Zork | Tutto pronto per chi scaricherà l'app | La pubblicazione va decisa adesso; un blocco in più |

**Consigliata: A.** Le classi per indice e download esistono già in Z-Machine Rebirth: aggiungerle dopo costa poco.

## 5. Risorse

| File | Dove | Contenuto |
| --- | --- | --- |
| `strings_it.json` | `games/lsl1/catalog`, fuori da git; poi nel pacchetto | Già fatto |
| `input_it.json` | Nell'app, `content-pack` | **Da scrivere**: parole italiane per le 308 voci usate da `said`, con i sinonimi. Lo scrive l'assistente; il maintainer lo corregge giocando |
| `lsl1-it-1.zip` | `games/lsl1`, fuori da git | Il pacchetto di prova |

## 6. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| Un testo tradotto si vede, uno che manca resta in inglese | `:engine-agi` | No |
| "Guarda la porta", "prendi l'anello di diamanti", parole sconosciute, inglese che passa | `:engine-agi` | No |
| Salvare e riprendere rimette tutto com'era: variabili, oggetti in movimento, stanza | `:engine-agi` | No |
| Un salvataggio rovinato o di un altro gioco si rifiuta con un messaggio | `:content-pack` | No |
| Un pacchetto per un altro gioco si rifiuta | `:content-pack` | No |
| Larry: ogni voce usata da `said` si raggiunge con almeno una parola italiana | `:tools-extractor` | Sì |
| Larry: i messaggi tradotti stanno nello schermo e i testi confrontati sono uguali all'inglese | `:tools-extractor` | Sì |
| Larry: la partita di prova, da Lefty's alle scale del retro, **giocata in italiano** | `:tools-extractor` | Sì |
| Larry: salvare al bar, riprendere e finire la partita di prova | `:tools-extractor` | Sì |

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 8a | Classi 1, 3 e metà della 4: i testi italiani nel gioco | Il gioco parla italiano; i comandi sono ancora in inglese |
| 8b | Classe 2, il resto della 4 e `input_it.json` | Scrivi "guarda" e "apri la porta", e Larry capisce |
| 8c | Classi 5-8: i salvataggi | F5 salva, chiudi la finestra, F7 riprende |
| 8d | Classi 9-11: il pacchetto e la scelta della lingua | Importi `lsl1-it-1.zip` e passi da inglese a italiano |

Nei blocchi 8a-8c l'italiano si legge direttamente da `games/lsl1/catalog`, solo per le prove. Alla fine di ogni blocco mi fermo, mando un resoconto breve e aspetto il via.

## 8. Da scegliere

1. Le classi che il maintainer vuole scrivere, oppure "fai tutto tu". Per allenarsi consiglio la **2 `CommandTranslator`**: solo testo che entra e testo che esce, e si prova subito con frasi vere.
2. Come si salva: A o B.
3. Il quiz: A o B.
4. I pacchetti: A o B.

Scelte del maintainer: **fai tutto tu**; **dodici posti** per i salvataggi (A); **quiz tradotto com'è**, con Alt-X per saltarlo (A); **pacchetti solo in locale** fino alla decisione prima della release (A).

## 9. Implementazione

### Blocco 8a (fatto)

- **`Translation`** (`:engine-agi`): i testi per indirizzo. Si traduce **mentre si leggono le risorse**, in `newGame`: finestre, menu e inventario non sanno in che lingua sono.
- **Le descrizioni degli oggetti visti da vicino** mancavano dall'estrazione: stanno dentro le VIEW e non tra i messaggi. Sono 20, con indirizzo `view.101`-`view.120`. `--strings` ora le estrae, e sono tradotte nel foglio.
- **`interpreter_it.json`** (`:content-pack`): le frasi scritte dall'interprete, cercate per testo inglese. Non sono testo del gioco, quindi stanno nell'app.
- **`translationFor`** rifiuta la traduzione di un altro gioco o di un'altra versione.
- **I menu** portano tutte le voci alla stessa larghezza: in italiano sono lunghe in modo diverso.
- `--run … --traduzione <strings_xx.json>` fa girare il gioco tradotto senza finestra.
- **Per le prove** `local.properties` ha una riga in più, `agi.translation=games/lsl1/catalog/strings_it.json`: con quella `:desktop:run` parte in italiano. Sparisce con il blocco 8d.

Corretti guardando lo schermo: il fondo dell'aiuto usciva di tre lettere, "Velocità" perdeva l'ultima nella barra dei menu ("Speciale" è diventato "Opzioni"), "Arriva il capo" era attaccato al suo tasto (ora "Tasto capo").

Il foglio ha **1.886 testi tradotti su 1.923**; i 37 rimasti sono vuoti o di soli spazi. **246 test**, tutti verdi; l'app Android si compila.

### Blocco 8b (fatto)

- **`CommandTranslator`** (`:engine-agi`): traduce la frase in inglese prima del parser. "Prendi l'anello di diamanti" diventa "take ring". Toglie maiuscole, accenti e articoli, riporta le forme del verbo all'imperativo ("aprire" e "apro" valgono "apri") e cerca prima le voci più lunghe. Quello che non conosce passa com'è.
- **`translations/lsl1/input_it.json`** (`:content-pack`): 982 voci e 355 forme. Il file è per gioco e non solo per lingua, perché ogni gioco AGI ha il suo vocabolario. Contiene parole sciolte, non frasi del gioco, quindi sta nell'app.
- **Le parole ripetute dal gioco** restano quelle scritte dal giocatore, quando la voce inglese è la stessa del vocabolario.
- **L'inglese funziona sempre**: un test prova tutte le voci di `words.tok` e controlla che non cambino gruppo. Per questo "water" da sola resta l'acqua e "disco" la discoteca; "usa il water" e "siediti sul water" hanno una voce propria.
- **Ogni parola usata da `said`** si raggiunge con almeno una parola italiana, e un centinaio di frasi naturali trova una risposta prevista.
- **La partita di prova in italiano** va dalla strada alle scale del retro e dà gli stessi 20 punti.

Limiti: la parola d'ordine resta "Ken sent me", come la scrive il muro del bagno (va bene anche "mi manda Ken"). Coprire le parole non vuol dire coprire ogni frase: quelle strane si scoprono giocando e si aggiungono al file.

**255 test**, tutti verdi; l'app Android si compila.

### Blocco 8c (fatto)

- **`SavedGame`** (`:engine-agi`, `save`): variabili, flag, stringhe, stanze degli oggetti, oggetti animati e poche impostazioni. Solo numeri e testi, così il motore resta senza librerie. I menu non si salvano: li prepara il gioco all'avvio.
- **`SavedObject.kt`**: un oggetto animato ha più di 30 proprietà. Stanno in **una lista sola**, usata sia per salvare sia per riprendere: non si può dimenticarne una da una parte. Gli oggetti mai usati non si salvano.
- **`PictureHistory`**: i comandi che hanno disegnato la stanza. Per `add.to.pic` tiene il posto in cui l'oggetto è finito davvero, perché il gioco può spostarlo se è occupato.
- **`GameSaver`** (in più rispetto alla lista): prende la partita e la rimette a posto. Dopo, la logica 0 riparte nello stesso ciclo con il flag 12 acceso.
- **`SaveCommands`**: la finestra con i dodici posti, la descrizione (fino a 30 lettere; vuota diventa "Punti:20") e la conferma, **solo quando si sostituisce una partita**. L'originale la chiede sempre. Riprendendo, i posti vuoti si saltano.
- **`SaveStore`** (`:content-pack`): un file JSON per posto, in `<cartella dei dati>/saves/lsl1/1.json`. Un file rovinato o di un'altra versione si vede come "???" e non si carica; sopra ci si può salvare.
- **La musica** non riprende: per il gioco è come se fosse finita, altrimenti chi aspetta la fine si bloccherebbe.

**Dal titolo F7 non funziona subito**: è il gioco che lo attiva solo dopo il quiz. Chi torna preme **Alt-X e poi F7**, senza rispondere alle domande. Vale anche partendo con "Dalla strada".

La prova più importante: la partita italiana si salva al bar, si riprende in un'altra partita che sta in un'altra stanza, e si finisce con gli stessi 20 punti. **270 test**, tutti verdi; l'app Android si compila.

### Blocco 8d (fatto)

- **`TranslationPackage.kt`** (`:content-pack`): legge lo zip (`pack.json` e `strings_it.json`) oppure un file dei testi fatto da sé. Se gioco, versione e lingua non combaciano lo rifiuta.
- **`TranslationStore`** (in più rispetto alla lista): la traduzione installata sta in `<cartella dei dati>/translations/lsl1/`. Una lingua per gioco; tornando all'inglese resta lì per dopo. Se il file si rovina si gioca in inglese.
- **`--pack <strings> <versione> <autori> <email> <zip>`**: crea il pacchetto, con LEGGIMI e licenza. I testi di contesto, che contengono pezzi di inglese, non ci vanno. La **licenza non è MIT** come per Zork: dice che il testo originale è commerciale e che la traduzione è amatoriale e gratuita.
- **"Lingua"** nella riga in alto: inglese, italiano, **Importa una traduzione**. La scelta si ricorda alla prossima apertura.
- **Cambiando lingua la partita continua dallo stesso punto**: si prende lo stato come per un salvataggio e lo si rimette in un interprete con gli altri testi. Se c'è un messaggio aperto, il cambio aspetta che lo si chiuda.

`agi.translation` in `local.properties` ora serve solo ai test: `:desktop:run` legge le traduzioni importate.

Il pacchetto di prova è `games/lsl1/lsl1-it-1.zip`, fuori da git. Nel LEGGIMI il contatto è "indirizzo-da-decidere": va messo quello vero prima di un'eventuale pubblicazione (fase 9).

**279 test**, tutti verdi; l'app Android si compila. Su Android il file della traduzione si potrà scegliere dalla fase 8, come la cartella del gioco.
