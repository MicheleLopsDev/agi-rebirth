# Sessione 7: il suono

*Scritto il 12 dicembre 2026.* Settima sessione di sviluppo, fase 6 dell'[Architettura](06-architettura.md#6-piano-a-fasi). Alla fine **la musica e i rumori di Larry si sentono sul PC**, e le scene legate alla musica durano il tempo giusto.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer indica i numeri delle classi che vuole scrivere, oppure dice "fai tutto tu". Il codice arriva dopo la scelta.

## 1. Cosa usa Larry

I 28 suoni della copia del maintainer sono stati letti tutti, fino alla fine di ogni voce:

| Suoni | Quanti | Durata | Voci |
| --- | --- | --- | --- |
| Da 1 a 15: rumori (porte, cadute, passi) | 15 | Da 0,1 a 2,5 secondi | Quasi tutti una sola; il numero 1 ne usa tre; 10, 11 e 15 anche il rumore |
| Da 21 a 33: musiche | 13 | Da 3,6 a 58 secondi | Due o tre, tranne la 32 che ne ha una |

Le musiche più lunghe sono la 21 (58 secondi, il tema del gioco e il juke-box), la 30 (52), la 23 (45) e la 24 (34).

Nelle logiche: `sound` e `stop.sound` sono gli unici due comandi da fare. `load.sound` e `discard.sound` non servono, perché le risorse sono già in memoria.

## 2. Come funziona

- **Una risorsa** comincia con quattro posizioni, una per voce: tre voci di note e una di rumore, come il chip del PCjr e del Tandy.
- **Una nota** è di 5 byte: durata in sessantesimi di secondo (2 byte), altezza (2 byte), volume (1 byte). Una voce finisce quando la durata è `FFFF`.
- **L'altezza** è un divisore: la frequenza è 111.860 diviso quel numero. Più è grande, più la nota è bassa; la più bassa possibile è circa 109 Hz.
- **Il volume** va al contrario: 0 è il massimo, 15 il silenzio. Molte note di Larry sono silenzi messi tra una nota e l'altra.
- **Il suono** è un'onda quadra; il rumore viene da un registro che scorre, e per questo è sempre uguale.
- **Un suono alla volta**: se ne comincia uno nuovo, quello di prima si ferma.
- **`sound(21, f52)`** fa partire il suono 21 e accende il flag 52 quando finisce.
- **Con il suono spento** (F2, flag 9) il flag si accende subito, come conferma ScummVM. Lo fa capire anche la logica del bar: quando il flag 9 è spento rimette giù il flag 52 e conta da sola il tempo del juke-box.

Due cose da controllare in ScummVM (`sound.cpp`, `sound_pcjr.cpp`) prima di scrivere il codice: se il volume di una nota cala da solo mentre suona, e quando un cambio di stanza ferma la musica.

## 3. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `SoundResource` e `readSound` | `:engine-agi`, `sound` | Dai byte alle quattro liste di note (durata, divisore, volume) | Facile |
| 2 | `ToneGenerator` | `:engine-agi`, `sound` | L'onda quadra di una voce, a una certa frequenza e volume | Facile |
| 3 | `NoiseGenerator` | `:engine-agi`, `sound` | La quarta voce: il rumore del chip | Media |
| 4 | `SoundMixer` | `:engine-agi`, `sound` | Segue le quattro voci nel tempo, le somma e dà i campioni a 44.100 Hz | Media |
| 5 | `SoundCommands` | `:engine-agi`, `logic` | `sound` e `stop.sound`: un suono alla volta, il flag alla fine, il flag 9 | Media |
| 6 | `GameHost` (aggiornato) | `:engine-agi`, `logic` | Due chiamate in più: suona questi campioni, fermati | Facile |
| 7 | `DesktopSound` | `:desktop` | Manda i campioni alle casse con `javax.sound.sampled`, senza bloccare il gioco | Media |
| 8 | `RunningGame` (aggiornata) | `:shared-ui` | Riceve l'uscita audio come parametro; chiudere la partita ferma il suono | Facile |
| 9 | `--sound` | `:tools-extractor` | Salva un suono, o tutti, in file WAV | Facile |

Su Android il gioco resta muto: `AudioTrack` arriva con la fase 8, come il resto del telefono.

## 4. Scelte

### Che suono ha

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. PCjr e Tandy**: tre voci più il rumore | È la musica completa, tutta quella che c'è nei file | Su un PC IBM normale del 1987 si sentiva meno |
| B. Altoparlante del PC: una voce sola | È quello che sentiva chi aveva un PC normale | Si perdono le altre voci e tutto il rumore |

**Consigliata: A.** La B si può aggiungere dopo come impostazione: basta suonare solo la prima voce.

### Chi decide che un suono è finito

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. L'interprete**, che conosce la durata e conta il tempo | Uguale su PC e Android; i test e `--run` funzionano anche senza audio | Suono e gioco possono scostarsi di qualche centesimo di secondo |
| B. L'uscita audio, che avvisa quando ha finito | Il flag cade esattamente sull'ultima nota | Ogni piattaforma lo fa a modo suo; senza scheda audio il gioco si bloccherebbe |

**Consigliata: A.** Il tempo deve scorrere anche con una finestra di messaggio aperta, perché la musica continua.

## 5. Risorse

Nessuna nuova. I WAV di `--sound` vengono dalla copia del gioco: vanno in `games/lsl1/sounds`, che resta fuori da git.

## 6. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| Una risorsa inventata si legge nelle sue note; una troncata dà un errore chiaro | `:engine-agi` | No |
| Una nota a 440 Hz ha circa 440 onde al secondo; il volume 15 è silenzio | `:engine-agi` | No |
| Il rumore è sempre uguale a sé stesso | `:engine-agi` | No |
| Quattro voci al massimo volume non superano il limite dei campioni | `:engine-agi` | No |
| Il flag si accende alla fine, anche con un messaggio aperto; subito se il suono è spento | `:engine-agi` | No |
| Un suono nuovo ferma quello di prima | `:engine-agi` | No |
| Larry: i 28 suoni si leggono e il 21 dura circa 58 secondi | `:tools-extractor` | Sì |
| Larry: la partita di prova arriva ancora alle scale del retro | `:tools-extractor` | Sì |

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 7a | Classi 1-4 e 9: leggere i suoni e trasformarli in campioni | Ascolti i WAV di Larry con il tuo lettore |
| 7b | Classi 5-8: il suono dentro il gioco | Il tema parte nella finestra del PC, F2 lo spegne |

Due blocchi bastano. Alla fine di ognuno mi fermo, mando un resoconto breve e aspetto il via. Le casse le senti solo tu: per il suono la tua prova conta più dei miei test.

## 8. Da scegliere

1. Le classi che il maintainer vuole scrivere, oppure "fai tutto tu". Per allenarsi consiglio la **1 `SoundResource`** (leggere byte, pochi casi) o la **2 `ToneGenerator`** (poche righe, e il risultato si ascolta).
2. Che suono ha: A o B.
3. Chi decide che un suono è finito: A o B.

Scelte del maintainer: **fai tutto tu**, suono **PCjr e Tandy** (A), la fine la decide **l'interprete** (A).

## 9. Implementazione

### Blocco 7a (fatto)

Regole prese da `sound_pcjr.cpp` di ScummVM. Le cose meno ovvie:

- **Il volume di una nota non cala da solo**: lo fanno gli interpreti dalla versione 2.900 in su, e Larry usa la 2.440.
- **Le note più forti si abbassano di due gradi**: ScummVM lo fa con tutti i volumi sotto l'8, e qui è uguale.
- **Il rumore** è un registro di 17 bit che parte sempre dallo stesso valore: per questo lo stesso rumore è sempre identico.
- **Le note alte fischiano** se si guarda l'onda una volta sola per campione. Qui si fa la media di 4 passi: è una scelta nostra, ScummVM non lo fa.

Fatto:

- `readSound`, `WaveGenerator` con `ToneGenerator` e `NoiseGenerator` nello stesso file, e `SoundMixer`.
- `SoundMixer` dà i campioni **un pezzo alla volta**: nel gioco una musica di un minuto deve partire subito, senza prepararla tutta prima.
- `--sound <cartella> <numero|tutti> <wav o cartella>`: i 28 suoni di Larry sono in `games/lsl1/sounds`, fuori da git.
- **230 test**, tutti verdi; l'app Android si compila. Durate, altezza delle note e volume sono controllati dai test; **come suonano lo può dire solo chi li ascolta**.

Per il blocco 7b, da ScummVM: un suono nuovo, `stop.sound`, `quit` e `restart.game` fermano quello che sta suonando **e accendono il suo flag**; `sound` spegne il proprio flag quando parte. Lo stesso fa il cambio di stanza (`newRoom` in `cycle.cpp`); messaggi, menu e tasche invece non fermano nulla.

### Blocco 7b (fatto)

- **`SoundCommands`**: `sound` e `stop.sound`, il conto del tempo e il flag di fine. Spegnere il suono con F2 ferma subito quello che sta suonando. Il finto "finisce subito" della sessione 6 non c'è più.
- **Il tempo passa anche mentre il gioco aspetta un tasto**: `Interpreter` avvolge il `GameHost` (`timedHost`) e conta le attese in un posto solo, così vale per messaggi, menu, tasche e scosse.
- **`SoundOutput`** (nuova, in `:engine-agi`): le casse di una piattaforma, con `play` e `stop`. `App` e `RunningGame` la ricevono come parametro; senza, il gioco è muto. Android la farà alla fase 8.
- **`DesktopSound`**: un thread per suono e un decimo di secondo di anticipo. Se non c'è una scheda audio il gioco va avanti muto.
- **`RunningGame` recupera i ritardi**: ogni attesa si sveglia un po' tardi, e in un minuto di musica la differenza si sentirebbe. Misurato: il tema dura 58,4 secondi e il gioco lo fa ripartire dopo 58,6.

Una piccola differenza da ScummVM: lì `restart.game` ferma la musica prima ancora di chiedere conferma, qui solo se si ricomincia davvero.

Il tema si sente **due volte**: nel titolo e la prima volta che si arriva sulla strada. Lo vuole il gioco (logica 11).

**238 test**, tutti verdi; l'app Android si compila. Con la scheda audio vera un suono parte, finisce e si ferma a comando. **Provato dal maintainer il 12 dicembre 2026: si sente bene.** La sessione 7 è conclusa.
