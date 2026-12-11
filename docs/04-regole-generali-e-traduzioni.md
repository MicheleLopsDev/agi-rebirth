# Regole generali e metodo delle traduzioni

> Copia del documento 38 di [Z-Machine Rebirth](https://github.com/MicheleLopsDev/zmachine-rebirth), riportata così com'è come base del metodo. I link rimandano ai documenti di quel progetto. Come il metodo si applica ad AGI lo dicono i documenti di questo repository.

**Scritto il 10 dicembre 2026, a progetto concluso.** Il maintainer ha chiesto un documento finale con le regole da riusare in altri progetti e con il modo di gestire le traduzioni, che vuole riprendere così com'è. Ogni punto rimanda al documento dove è nato.

# Parte 1: regole generali

## 1. Metodo di lavoro

1. **Prima l'analisi, poi il codice.** Ogni aspetto nuovo parte da un breve documento in `docs/` con il problema, le opzioni, i pro e i contro e una raccomandazione. Il codice arriva dopo.
2. **Un documento per ogni aspetto**, numerato (`NN-nome.md`), più tre documenti fissi:
   - `00-stato.md`: fatto, in corso, prossimi passi, decisioni aperte. Si aggiorna a ogni passo.
   - `01-decisioni.md`: registro delle scelte con data e motivo, le più recenti in cima. Una scelta superata resta, segnata come superata.
   - `README.md` di `docs/`: l'indice.
3. **Le scelte chiave le fa il maintainer.** Quando ci sono più modi di fare una cosa importante (formato del pacchetto, dove stanno le traduzioni, cosa fare dopo un tocco), l'assistente propone poche opzioni brevi con quella consigliata, e intanto va avanti con quella consigliata, se si può tornare indietro.
4. **Lista di classi e risorse prima di ogni sessione di sviluppo.** Il maintainer sceglie quelle che vuole scrivere lui (riceve una traccia: cosa fa, ingressi e uscite, casi limite, test) e l'assistente fa il resto e la revisione. Se il maintainer dice "fai tutto tu", lo fa l'assistente.
5. **Commit dall'assistente, push e release solo con l'ok scritto del maintainer.** Lo stesso vale per tutto ciò che diventa pubblico (pagine, pacchetti, release).
6. **Prova sul dispositivo vero.** Dopo i test automatici si prova sul telefono del maintainer (installazione via adb) o sul PC. Un passo è "fatto" solo dopo la prova.
7. **Versioni di prova pubblicate presto**: pre-release su GitHub con numero `0.x.y-test`, note brevi e impronta SHA-256 di ogni file.
8. **Memoria del progetto**: a fine sessione si annota dove si è arrivati, così si riprende senza rifare domande.

## 2. Stile del codice

Da [Stile del codice](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/06-stile-del-codice.md): il codice è un esempio per chi inizia.

- Leggibile prima che furbo; poche astrazioni, aggiunte solo al secondo caso reale.
- **Prima la libreria standard, poi un framework collaudato, mai la ruota reinventata.** Il codice a mano solo se il framework è lento.
- **Versioni stabili e collaudate**, non per forza le ultime; tutte in un version catalog (`gradle/libs.versions.toml`) con una riga sul perché.
- Niente dependency injection con framework: gli oggetti si creano e si passano a mano.
- Nomi per esteso; funzioni brevi con nomi che dicono cosa fanno.
- **Pochi commenti**, solo sul perché o su ciò che merita attenzione.
- Test con nomi leggibili, un comportamento per test. I file commerciali non vanno tra le risorse di test: il percorso si legge da `local.properties` e, se manca, il test non fa nulla.

## 3. Scelte tecniche riusabili

| Cosa | Scelta | Dove è nata |
| --- | --- | --- |
| Piattaforme | Kotlin Multiplatform da subito: logica e interfaccia in moduli comuni (Compose Multiplatform), piattaforma solo nel punto di ingresso | [Architettura](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/02-architettura.md), [Versione per PC](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/36-versione-pc.md) |
| Codice di piattaforma | `expect`/`actual` di poche righe con la libreria standard Java (file, zip, SHA-256, download) | [Sessione 1](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/12-sessione-1-importazione.md) |
| Dati e risorse | File JSON separati, uno per tipo di contenuto, letti con **kotlinx.serialization** | [Formato delle risorse](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/13-formato-delle-risorse.md) |
| Impostazioni | **`java.util.Properties`**, non DataStore | [Decisioni](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/01-decisioni.md) |
| Compatibilità Android | minSdk basso (23), targetSdk richiesto dal Play Store; API recenti solo con controlli di versione | [Distribuzione](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/07-distribuzione.md) |
| Integrità dei file | Impronta SHA-256 controllata all'importazione, bloccante | [Avvio e importazione](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/11-avvio-e-importazione.md) |
| Strumenti | Un modulo da riga di comando (`tools-extractor`) per tutto ciò che si fa sul PC: estrazione, fogli, pacchetti, indici, suoni | [Tool di estrazione](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/04-tool-di-estrazione.md) |
| PC | Compose Desktop, zip portabile con Java incluso fatto con `jpackage` (toolchain Temurin 21, perché il Java di Android Studio non ha `jpackage`); dati nella cartella dell'utente | [Versione per PC](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/36-versione-pc.md) |

## 4. Licenze e asset a costo zero

- **Licenza GPLv3**; ogni versione pubblicata ha il suo tag su GitHub con il sorgente corrispondente.
- **Nessun file commerciale nel repository né nei pacchetti**: l'utente importa il suo originale, verificato con SHA-256.
- **Il nome del progetto non contiene marchi altrui**; il marchio compare solo per dire con cosa è compatibile.
- **Budget zero**: asset da archivi open source (caratteri OFL, licenze copiate in `resources/licenses/` e mostrate in **Informazioni**); generati o con l'IA solo se non si trova nulla, e lo si dichiara (per esempio nel campo "AI generation disclosure" di itch.io).
- Suoni e icone semplici si generano dal progetto stesso (`tools-extractor --sounds`, icona ritagliata con uno script dall'originale del maintainer).

## 5. Distribuzione

| Canale | Cosa | Note |
| --- | --- | --- |
| GitHub Releases | APK e zip per PC come pre-release, con SHA-256 nelle note | Sempre, per ogni versione |
| itch.io | Zip portabile per Windows, gratis | Pagina preparata in [Pagina su itch.io](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/37-pagina-itch.md); la crea il maintainer dal suo account |
| Google Play | APK firmato | Account da 25 dollari ancora da decidere |
| F-Droid | Facoltativo | Solo con dipendenze tutte open source |

## 6. Lezioni pratiche

- **Sempre UTF-8** negli script che leggono o scrivono testi tradotti: su Windows un input letto in cp1252 ha codificato due volte gli accenti.
- Su Windows Python scrive i file di testo con CRLF se non si passa `newline=''`: con `.gitattributes` in `eol=lf` conviene aprirli così.
- Avviare l'app da Android Studio può cancellare i dati dell'app sul telefono: per le prove con partite e traduzioni installare con adb.
- Il controllo dello schermo non riconosce un `.exe` non installato: le schermate del PC si fanno con il test di Compose (`runDesktopComposeUiTest` e `captureToImage`).

# Parte 2: le traduzioni

Il metodo vale per ogni gioco e ogni lingua: l'app non contiene il testo del gioco, le traduzioni sono pacchetti amatoriali separati, scaricabili, verificati e rimovibili.

## 7. Principio: tradurre dentro l'interprete, per indirizzo

Il file del gioco non si modifica mai. Ogni testo fisso della Z-Machine ha un **indirizzo**, sempre uguale per una data release: mentre il gioco stampa, l'interprete cerca l'indirizzo nella traduzione e stampa il testo tradotto. Quello che manca resta in inglese: il gioco non si blocca mai ([Traduzione multilingua](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/03-traduzione-multilingua.md), [Il gioco tradotto](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/20-gioco-tradotto.md)).

## 8. I file di una lingua

| File | Contenuto | Dove sta |
| --- | --- | --- |
| `strings_<lingua>.json` | I testi tradotti, per indirizzo | **Solo nel pacchetto di traduzione**, mai nell'app |
| `objects_<lingua>.json` | Genere e numero di ogni oggetto (`m`, `f`, `mp`, `fp`) | Nell'app: non contiene testo del gioco |
| `input_<lingua>.json` | Parole del giocatore → parole del dizionario inglese (`ignore`, `alone`, `words`, chiavi di più parole per nome + aggettivo) | Nell'app |
| `help_<lingua>.json` | La guida "aiuto" | Nell'app |
| `supported-games.json` | Per ogni gioco release, serial, SHA-256 e `directObjectVariable` | Nell'app |

## 9. Creare una traduzione

1. **Estrarre i testi**: `tools-extractor --strings` sul proprio file di gioco dà `strings_en.json`, con il **contesto** di ogni testo (pezzi vicini, oggetto, stanza) ([Estrazione dei testi](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/18-estrazione-testi.md)).
2. **Foglio di traduzione**: `--export-csv` crea un CSV con colonne `indirizzo`, `tipo`, `oggetto`, `inglese`, `contesto`, `bozza`, `traduzione` ([Foglio di traduzione](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/19-foglio-di-traduzione.md)).
3. **Bozza automatica** in Google Fogli, privata nel proprio Drive: `=GOOGLETRANSLATE(D2;"en";"it")`, poi "Incolla speciale → Solo valori". La traduzione automatica non gira mai dentro l'app.
4. **Revisione con il contesto**: prima un **glossario** dei nomi ricorrenti, poi la colonna `traduzione` rivista testo per testo (genere, articoli, frasi spezzate, coerenza). Per giochi interi la fa l'assistente sulla bozza del maintainer; per Zork le scelte fatte sono in [Zork II e Zork III](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/27-zork2-e-zork3.md).
5. **Rileggere il foglio**: `--import-csv` crea `strings_<lingua>.json` e dice quanti testi sono rivisti, solo in bozza o rimasti in inglese.
6. **Oggetti**: genere e numero in `objects_<lingua>.json`. L'interprete cambia l'articolo scritto subito prima del nome (il, lo, l', la, i, gli, le, preposizioni articolate, un, uno, una), tenendo la maiuscola.
7. **Accordo dopo il nome**: il traduttore scrive le quattro desinenze tra graffe, maschile, femminile, maschile plurale, femminile plurale: `" è chius{o|a|i|e}."`, anche per verbi e pronomi (`{è|è|sono|sono}`, `{lo|la|li|le}`). Vale il genere dell'ultimo oggetto scritto nella frase; se non c'è, quello dell'**oggetto del comando**, letto dalla variabile `directObjectVariable` del parser (trovata giocando e guardando quale variabile vale l'oggetto nominato): così "Preso." diventa "Presa." per la lampada ([Accordo e scelta degli oggetti](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/32-accordo-e-scelta-oggetti.md), [Accordo con l'oggetto del comando](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/35-accordo-oggetto-del-comando.md)).
8. **Comandi**: `input_<lingua>.json` traduce il comando in inglese prima che arrivi al gioco (minuscolo, senza accenti, articoli tolti, chiavi più lunghe prima). Le parole sconosciute passano così come sono, quindi l'inglese funziona sempre.
9. **Prova giocando**, in console (`--play` con la traduzione) e sul telefono: si scoprono frasi spezzate, nomi che non si colorano, desinenze sbagliate. Le correzioni tornano nel foglio rivisto, che resta la fonte.

## 10. Il pacchetto

Uno zip per gioco, lingua e versione, per esempio `zork1-it-3.zip` ([Pacchetti di traduzione](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/30-pacchetti-traduzione.md)):

| File | Contenuto |
| --- | --- |
| `pack.json` | Gioco, release, serial, lingua, versione, titolo, autori |
| `strings_<lingua>.json` | I testi tradotti |
| `LEGGIMI.txt` | Traduzione amatoriale e separata, come si installa, come chiederne la rimozione |
| `LICENSE.txt` | Licenza della traduzione e nota sulla fonte del testo (per Zork: sorgente MIT pubblicato da Microsoft nel 2025) |

- Si crea con `tools-extractor --pack <strings> <versione> <autori> <email> <zip>`.
- **Zip normale, senza password**: chiunque può aprirlo e controllarlo.
- L'app lo accetta solo se `pack.json` e i testi dicono lo stesso gioco, release, serial e lingua del gioco installato.
- Il numero di versione cresce a ogni correzione; ogni versione è una release a sé.

## 11. La distribuzione

- **Repository separato** (`zmachine-rebirth-translations`), con lo stesso stile di README e LEGGIMI per tutti i giochi.
- Ogni pacchetto è un **asset di una release** con lo stesso nome (`zork1-it-3`); il file **`index.json`** sul ramo `main` elenca gioco, release, serial, lingua, versione, indirizzo e **SHA-256**. Si aggiorna con `--index`.
- **Dall'app**: sotto ogni gioco installato, **Lingua** legge l'indice, mostra solo i pacchetti per quella versione del gioco, scarica (solo https, massimo 10 MB) e installa solo se l'impronta coincide. È l'unico uso del permesso Internet.
- **A mano**: lo zip (o un `strings_<lingua>.json` fatto da sé) si importa con **Importa una traduzione**, senza estrarlo. Chiunque può farsi la sua traduzione con i tool.
- **Una lingua per gioco**, ricordata in `game.json`. Tornando all'inglese la traduzione resta sul dispositivo e si riprende anche senza rete ("Italiano (già scaricato)").
- **Rimovibile**: per togliere un pacchetto si cancella la release e la sua riga in `index.json`; l'app non lo vede più. Nell'app la traduzione va via con il gioco.
- **Avviso e rimozione su richiesta**: README e LEGGIMI dicono che è un lavoro amatoriale, gratuito, separato, non affiliato, e che basta una email al maintainer per farlo togliere.

## 12. Compatibilità tra app e pacchetti

Le novità del formato si aggiungono in modo che le app vecchie non si rompano, e il README delle traduzioni dice quale app serve:

| Pacchetto | Novità | App necessaria |
| --- | --- | --- |
| v1 | Testi tradotti | 0.1.2-test |
| v2 | Desinenze tra graffe | 0.1.2-test; le app più vecchie mostrerebbero le graffe |
| v3 | Accordo con l'oggetto del comando | 0.1.3-test per l'accordo completo; con le precedenti vale il maschile |

Regola: prima si pubblica l'app che capisce il nuovo formato, poi i pacchetti.

## 13. Per un nuovo gioco o una nuova lingua

1. Aggiungere il gioco a `supported-games.json` (release, serial, SHA-256 di zip e storia).
2. Seguire i passi del punto 9 e trovare `directObjectVariable`.
3. Mettere `objects`, `input` e `help` nell'app; `strings` solo nel pacchetto.
4. `--pack`, `--index`, release nel repository delle traduzioni, push di `index.json` (con l'ok del maintainer).
5. Provare **Lingua** sul telefono vero.
