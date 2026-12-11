# Sessione 2: risorse, testi e foglio di traduzione

*Scritto l'11 dicembre 2026.* Seconda sessione di sviluppo, fase 1 dell'[Architettura](06-architettura.md#6-piano-a-fasi). L'interprete impara a leggere i volumi, i messaggi delle logiche, il vocabolario e l'inventario. I tool estraggono tutti i testi di Larry in `strings_en.json` e li portano nel foglio di traduzione, come in Z-Machine Rebirth. **Alla fine di questa sessione la traduzione può cominciare**, mentre il resto del motore va avanti.

Come sempre: qui sotto la lista di classi e risorse. Il maintainer ha detto "fai tutto tu" per la sessione 1. Se vuole scrivere qualche classe di questa sessione, indica i numeri.

## 1. Cosa deve succedere

```
gradlew :tools-extractor:run --args="--strings games/lsl1/gioco games/lsl1/catalog/strings_en.json"
gradlew :tools-extractor:run --args="--export-csv games/lsl1/catalog/strings_en.json games/lsl1/catalog/lsl1-it.csv"
gradlew :tools-extractor:run --args="--import-csv games/lsl1/catalog/strings_en.json games/lsl1/catalog/lsl1-it.csv it games/lsl1/catalog/strings_it.json"
gradlew :tools-extractor:run --args="--words games/lsl1/gioco"
```

1. `--strings` legge la cartella del gioco, controlla che sia supportato e scrive tutti i testi: i 1.883 messaggi delle 46 logiche e i nomi dei 20 oggetti dell'inventario.
2. `--export-csv` crea il foglio con **le stesse colonne di Z-Machine Rebirth**, così in Google Fogli si lavora allo stesso modo.
3. `--import-csv` rilegge il foglio tradotto e dice quanti testi sono rivisti, quanti solo in bozza e quanti rimasti in inglese.
4. `--words` stampa il vocabolario per gruppi di sinonimi: serve per scrivere `input_it.json`.

I file finiscono in `games/lsl1/catalog/`, fuori da git perché contengono il testo del gioco.

## 2. Il formato di `strings_<lingua>.json`

Uguale a quello di Z-Machine Rebirth. Cambiano solo l'intestazione e il valore di `address`.

```json
{
    "game": "lsl1",
    "interpreter": "2.440",
    "language": "en",
    "strings": [
        { "address": "0.12", "kind": "message", "text": "…", "context": "logica 0" },
        { "address": "object.5", "kind": "object", "text": "…", "context": "oggetto dell'inventario, all'inizio nella stanza 32" }
    ]
}
```

| `kind` | `address` | Cosa aspettarsi |
| --- | --- | --- |
| `message` | `<logica>.<messaggio>`, per esempio `53.12` | Quasi sempre una frase intera. Può contenere codici e a capo fissi |
| `object` | `object.<numero>` | Nome di un oggetto dell'inventario, con la maiuscola come nell'originale |

L'oggetto 0 (`?`) è un segnaposto del gioco e non si estrae. I messaggi con puntatore vuoto non esistono e non si estraggono.

### Il contesto

Il contesto aiuta chi traduce, perché Google Translate non lo vede:

| Cosa c'è nel testo | Contesto |
| --- | --- |
| Sempre | `logica N`: di solito la logica N è la stanza N, mentre le logiche basse sono comuni a tutto il gioco |
| Codici | Cosa vuol dire ognuno: `%w1 = parola scritta dal giocatore`, `%v18 = numero`, `%m10 = messaggio 10 di questa logica`, `%s3 = testo` |
| A capo fissi | `a capo fissi: 5 righe, la più lunga 26 caratteri`, per rifare l'impaginazione (il quiz) |
| Oggetti | `oggetto dell'inventario, all'inizio nella stanza N` oppure `in tasca a Larry` (stanza 255) |

Nella fase 3, con il disassemblatore, il contesto saprà anche **come** si stampa un messaggio (finestra o posizione fissa sullo schermo), e quindi quanto spazio ha.

## 3. Classi

| # | Classe | Modulo | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `ResourceDirectory` | `:engine-agi`, `resources` | Legge un indice (`logdir`, `picdir`…): per ogni numero, il volume e la posizione; `FF FF FF` vuol dire risorsa assente | Facile |
| 2 | `AgiResources` | `:engine-agi`, `resources` | Dai `GameFiles` dà i byte di una logica, immagine, VIEW o suono per numero. Controlla l'intestazione `12 34`, il volume e la lunghezza; se non tornano lancia `ResourceException` con il nome della risorsa | Media |
| 3 | `AvisDurgan` | `:engine-agi`, `text` | Decifra i byte con lo XOR della chiave `Avis Durgan` ripetuta | Facile |
| 4 | `LogicMessages` | `:engine-agi`, `text` | Dalla logica: lunghezza del bytecode, poi i messaggi numerati da 1. Salta i puntatori vuoti e legge i testi decifrati fino allo zero | Media |
| 5 | `Vocabulary` | `:engine-agi`, `text` | Legge `words.tok`: parole con il loro gruppo, `groupOf(parola)`, `wordsOf(gruppo)`. Le lettere sono in XOR con `7F` e ogni parola riusa l'inizio della precedente | Media |
| 6 | `InventoryObjects` | `:engine-agi`, `text` | Legge `object`, decifrato con `Avis Durgan`: per ogni oggetto il nome e la stanza iniziale (255 = in tasca a Larry) | Facile |
| 7 | `GameStrings` | `:engine-agi`, `text` | Mette insieme messaggi e nomi in un elenco di `GameString` (indirizzo, tipo, testo, contesto), con il contesto del punto 2 | Media |
| 8 | `StringCatalog` | `:content-pack` | Scrive e legge `strings_<lingua>.json` con kotlinx.serialization | Facile |
| 9 | `--strings` | `:tools-extractor` | Verifica la cartella, estrae e scrive il catalogo | Facile |
| 10 | `TranslationSheet` | `:tools-extractor` | `--export-csv` e `--import-csv`, con Apache Commons CSV. Si parte da quello di Z-Machine Rebirth: stesse colonne, stessa regola traduzione → bozza → inglese, spazi iniziali e finali rimessi da soli | Facile (riuso) |
| 11 | `--words` | `:tools-extractor` | Il vocabolario per gruppi, una riga per gruppo: `12: look, examine, check` | Facile |

## 4. Risorse

| Risorsa | Dove | Contenuto |
| --- | --- | --- |
| `games/lsl1/catalog/` | Fuori da git | `strings_en.json`, il foglio CSV, `strings_it.json` |
| `local.properties` | Fuori da git | Già c'è `agi.game.dir`, usato dai test sulla copia vera |

Nessuna risorsa nuova nel repository: i testi del gioco non ci vanno mai.

## 5. Test

| Test | Modulo | File del gioco? |
| --- | --- | --- |
| `ResourceDirectory` legge volume e posizione da tre byte | `:engine-agi` | No, byte scritti nel test |
| `ResourceDirectory` salta le risorse `FF FF FF` | `:engine-agi` | No |
| `AgiResources` legge una risorsa da un volume finto | `:engine-agi` | No |
| `AgiResources` lancia `ResourceException` se manca `12 34` | `:engine-agi` | No |
| `AvisDurgan` decifrato due volte torna uguale | `:engine-agi` | No |
| `LogicMessages` legge due messaggi e salta un puntatore vuoto (logica finta) | `:engine-agi` | No |
| `Vocabulary` ricostruisce le parole che riusano l'inizio della precedente | `:engine-agi` | No |
| `InventoryObjects` legge nome e stanza (file finto) | `:engine-agi` | No |
| Il contesto spiega i codici e conta gli a capo | `:engine-agi` | No |
| `StringCatalog` scrive e rilegge lo stesso catalogo | `:content-pack` | No |
| Il foglio: intestazione, virgolette e a capo, priorità traduzione/bozza/inglese, spazi | `:tools-extractor` | No |
| Larry: tutte le risorse dei quattro indici si leggono (46, 43, 151, 28) | `:tools-extractor` | Sì |
| Larry: 1.883 messaggi, 1.086 parole in 336 gruppi, 20 oggetti | `:tools-extractor` | Sì |

I numeri attesi vengono dall'[Analisi](05-analisi-formato-e-larry.md#3-quanto-ce-da-tradurre). Nei test non si copia il testo del gioco: si controllano solo conteggi e pochi nomi di una parola.

## 6. Casi limite

- Indice più corto di un multiplo di 3: si ignora il pezzo finale.
- Risorsa in un volume che non c'è (`vol.3`): `ResourceException`, non un crash senza spiegazione.
- Logica senza messaggi: elenco vuoto.
- Due messaggi con lo stesso testo: restano due righe, perché hanno indirizzi diversi. Nel foglio si traducono una volta e si copia; un aiuto per farlo si valuta dopo.
- Parole del vocabolario con il gruppo 0 (parole ignorate, come "the") e 9999 (resto della riga): `--words` le segnala.

## 7. Blocchi

| Blocco | Obiettivo | Punto di controllo |
| --- | --- | --- |
| 2a | Classi 1-2: indici e volumi | Il test su Larry legge tutte le risorse |
| 2b | Classi 3-6: messaggi, vocabolario, inventario | I conteggi di Larry tornano |
| 2c | Classi 7-9 e 11: catalogo, `--strings`, `--words` | Hai `strings_en.json` di Larry e la lista dei gruppi |
| 2d | Classe 10: foglio di traduzione | Il CSV si apre in Google Fogli come quello di Zork |

Alla fine di ogni blocco mi fermo, mando un resoconto breve e aspetto il via.

## 8. Da scegliere

Il maintainer indica i numeri delle classi che vuole scrivere lui. Per allenarsi consiglio la **5 `Vocabulary`**: un piccolo formato binario con un trucco (le parole che riusano l'inizio della precedente), facile da provare con i test. Se il maintainer dice "fai tutto tu", le scrive l'assistente.

Scelta del maintainer: **fai tutto tu**.

## 9. Implementazione

### Blocco 2a (fatto)

- `readResourceDirectory` e `ResourceLocation` (`engine-agi`, pacchetto `resources`): 3 byte per risorsa, `FF FF FF` saltato, pezzo finale incompleto ignorato.
- `AgiResources`: `numbers`, `has`, `load` e le scorciatoie `logic`, `picture`, `view`, `sound`. Ogni errore (risorsa assente, volume mancante, `12 34` assente, volume diverso, lunghezza oltre la fine) dà una `ResourceException` che dice quale risorsa e quale volume.
- `ResourceType` tiene il nome del file indice e il nome in italiano della risorsa, usato nei messaggi di errore.
- `Byte.toUnsigned()`: in Kotlin un `Byte` va da -128 a 127, mentre nei formati AGI ogni byte è un numero da 0 a 255.
- Test: 3 per gli indici, 6 per i volumi, 1 su Larry. Il test su Larry legge tutte le risorse: 46 logiche, 43 immagini, 151 VIEW e 28 suoni. In tutto **39 test**.

### Blocco 2b (fatto)

Nel pacchetto `text` di `engine-agi`:

- `decryptAvisDurgan`: lo XOR con la chiave ripetuta.
- `readLogicMessages` e `LogicMessage`: i messaggi numerati da 1, senza i puntatori vuoti. Una logica tagliata o senza messaggi dà un elenco vuoto, non un crash.
- `readVocabulary` e `Vocabulary`: `words`, `groupOf` (senza badare alle maiuscole), `wordsOf`, `groups`, più i gruppi speciali 0, 1 e 9999 come costanti. `words.tok` è l'unico file con i numeri a 2 byte col byte alto per primo.
- `readInventoryObjects` e `InventoryObject`: nome e stanza iniziale. `CARRIED_BY_PLAYER` vale 255, cioè in tasca a Larry.
- `readWord` e `readZeroTerminated` in `TextBytes.kt`; `toUnsigned` in un solo file, `ByteValues.kt`, usato da `resources` e da `text`.

Test: 2 per la decifratura, 3 per i messaggi, 3 per il vocabolario, 2 per l'inventario, 3 su Larry. Su Larry: **1.883 messaggi (1.762 diversi), 1.086 parole in 336 gruppi, 20 oggetti più il segnaposto**, come nell'analisi. In tutto **52 test**.

### Blocco 2c (fatto)

- `extractGameStrings` e `GameString` (`engine-agi`, `text`): prima i messaggi in ordine di logica, poi i 20 nomi degli oggetti (lo 0 si salta). `messageContext` e `objectContext` scrivono il contesto del punto 2. Oltre ai codici previsti spiegano anche `%g` (messaggio della logica 0) e `%o` (nome di un oggetto).
- `StringCatalog`, `buildCatalog`, `catalogToJson`, `parseCatalog` (`content-pack`): JSON leggibile; nelle traduzioni senza contesto il campo non si scrive.
- `--strings <cartella> <file>`: rifiuta una cartella che non è un gioco supportato.
- `--words <cartella>` con `formatVocabulary`: una riga per gruppo, con una nota sui gruppi 0, 1 e 9999. Nel vocabolario ci sono anche parole di più parole, come "look in" o "bottle of".
- Test: 4 per il contesto, 3 per il catalogo, 1 per `--words`, 1 sull'estrazione di Larry. In tutto **61 test**.

Prova sulla copia del maintainer:

| Comando | Risultato |
| --- | --- |
| `--strings games/lsl1/gioco games/lsl1/catalog/strings_en.json` | Scritti 1903 testi: 1883 messaggi e 20 nomi di oggetti |
| `--words games/lsl1/gioco` | 336 righe, una per gruppo; salvate in `games/lsl1/catalog/words.txt` |

Tutti e due i file stanno in `games/`, fuori da git.

### Blocco 2d (fatto)

- `TranslationSheet.kt` (`tools-extractor`): `writeSheet`, `readSheet`, `keepSpaces`, ripresi da Z-Machine Rebirth. Le colonne sono le stesse; nella colonna `oggetto` va il numero dell'oggetto per i nomi dell'inventario.
- `--export-csv` e `--import-csv`, con il BOM di Excel tolto alla lettura.
- Test: 5 per il foglio. In tutto **66 test**.

Prova sulla copia del maintainer: il foglio `games/lsl1/catalog/lsl1-it.csv` ha 1.903 righe. Riletto senza traduzioni, dà uno `strings_it.json` con tutti i testi uguali all'inglese, a capo e virgolette compresi.

## Come si traduce Larry

Lo stesso flusso di Zork ([Foglio di traduzione di Z-Machine Rebirth](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/19-foglio-di-traduzione.md)):

1. Estrai i testi e crea il foglio (comandi del punto 1).
2. In Google Fogli: *File → Importa → Carica* `lsl1-it.csv`, separatore **virgola**, senza *Converti testo in numeri, date e formule*. Il foglio resta privato nel tuo Drive: contiene il testo del gioco.
3. In F2 scrivi `=GOOGLETRANSLATE(D2;"en";"it")` e trascinala in basso. Poi *Copia* e *Incolla speciale → Solo valori* sulla colonna `bozza`.
4. Rivedi e scrivi la versione giusta nella colonna `traduzione`, guardando il `contesto`.
5. *File → Scarica → CSV* e rileggi con `--import-csv`.

Regole in più per AGI:

- **I codici `%v`, `%m`, `%w`, `%s`, `%g`, `%o` non si traducono e non si spostano a caso.** Google Translate a volte ci mette uno spazio in mezzo (`% w1`): va tolto.
- **Gli a capo dentro i messaggi** (il quiz) si rifanno a mano: Google Translate li perde. Il contesto dice quante righe c'erano e quanto era lunga la più lunga.
- **Prima un glossario** con i nomi ricorrenti (Lefty's, il casinò, la discoteca…) e il tono delle battute.
- I nomi degli oggetti hanno la maiuscola come nell'originale ("Wallet" → "Portafoglio").

L'interprete non usa ancora `strings_it.json`: lo farà nella fase 7. Intanto la traduzione può andare avanti.
