# Decisioni

Ogni scelta con data e motivo, le più recenti in cima. Una scelta superata resta, segnata come superata.

## Scelte prese

| Data | Scelta | Motivo |
| --- | --- | --- |
| 2026-12-12 | Si pubblica con l'[icona](20-icona.md) del maintainer, anche se il personaggio ricorda Larry: è un'eccezione alla regola sugli asset di [Licenze e marchi](03-licenze-e-marchi.md#4-licenze-degli-asset) | Scelta del maintainer, che conosce il rischio; se chi ha i diritti lo chiede, si cambia con una versione nuova |
| 2026-12-12 | Prima versione pubblica **0.1.0-test**: APK di debug e zip portabile per Windows, come per Z-Machine Rebirth ([Versioni di prova](22-versioni-di-prova.md)) | Metodo già collaudato; firma per il Play Store solo se servirà |
| 2026-12-12 | Il [quiz iniziale](21-quiz-italiano.md) ha domande italiane al posto di **quelle troppo americane** (85 su 159), con le stesse lettere giuste. Supera "il quiz resta tradotto com'è" della sessione 8 | Scelta del maintainer: tradotte non fanno ridere |
| 2026-12-12 | **Ogni file scaricato dall'app si controlla con SHA-256**, sempre; l'[icona](20-icona.md) è quella disegnata dal maintainer | Scelta del maintainer |
| 2026-12-12 | Le traduzioni **si scaricano da GitHub**, come per Zork (vedi [Le traduzioni da scaricare](19-traduzioni-da-scaricare.md)). Supera "restano in locale" della sessione 8 | Scelta del maintainer, per rispettare chi ha i diritti: se non vuole la traduzione, la si toglie in un punto solo e non viene più distribuita. E chi gioca non copia file |
| 2026-12-12 | Riprendendo una partita **Larry è fermo**, diversamente dall'originale | Sul telefono continuerebbe a camminare da solo, anche in mezzo alla strada |
| 2026-12-12 | L'app si apre sull'**elenco di tutti i 14 giochi AGI**; quelli non ancora supportati si toccano e lo dicono (vedi [L'elenco dei giochi](18-elenco-dei-giochi.md)) | Richiesta del maintainer, per aggiungere gli altri giochi in futuro |
| 2026-12-12 | I controlli sul telefono si **spostano** e si fanno **più o meno trasparenti**, come in Open Mutant Rebirth | Richiesta del maintainer |
| 2026-12-12 | Sul telefono: **solo in orizzontale**, croce a 8 direzioni e tocco per camminare, tastiera con il pannello "+", gioco fermo mentre si scrive, **schermata di aiuto** con i comandi e le cose utili; le classi le scrive l'assistente (vedi [Sessione 9](17-sessione-9-telefono.md)) | Orizzontale e aiuto sono scelte del maintainer, il resto le opzioni consigliate |
| 2026-12-12 | L'indirizzo dei testi è **logica + messaggio** (`53.12`), `object.5` per i nomi degli oggetti e `view.101` per le loro descrizioni | Era l'opzione consigliata; fisso per una release, come l'indirizzo in Zork, e ora lo usa l'interprete |
| 2026-12-12 | Sessione 8: le classi le scrive tutte l'assistente; **dodici posti** per i salvataggi, come nell'originale; il **quiz resta tradotto com'è**, con Alt-X per saltarlo; i **pacchetti di traduzione restano in locale**: se e dove pubblicarli si decide prima della release, perché il testo di Larry è commerciale (vedi [Sessione 8](15-sessione-8-italiano-e-salvataggi.md#4-scelte)) | Scelta del maintainer |
| 2026-12-12 | Sessione 7: le classi le scrive tutte l'assistente; il suono è quello di **PCjr e Tandy**, tre voci più il rumore; la fine di un suono la decide **l'interprete**, che ne conosce la durata (vedi [Sessione 7](14-sessione-7-suono.md#4-scelte)) | Scelta del maintainer |
| 2026-12-12 | Sessione 6: le classi le scrive tutte l'assistente; i messaggi hanno l'aspetto dell'originale, dentro lo schermo 320x200 con il carattere 8x8; fino alla fase 6 un suono muto finisce subito (vedi [Sessione 6](13-sessione-6-testi-e-parser.md#4-scelte)) | Scelta del maintainer |
| 2026-12-12 | Quando una logica aspetta il giocatore, l'interprete si ferma con le funzioni **`suspend`** e non con un thread a parte (proposta dell'assistente, si può ancora cambiare) | Un solo thread, nessun dato condiviso, uguale su PC e Android (vedi [Sessione 5](12-sessione-5-view.md#blocco-5d-fatto-e-provato-dal-maintainer)) |
| 2026-12-12 | Sessione 5: le classi le scrive tutte l'assistente; prima del parser si entra in una **stanza di partenza scelta per le prove** (opzione A), solo da sviluppatore | Scelta del maintainer |
| 2026-12-12 | Larry si traduce **scrivendo direttamente la colonna `traduzione`** (l'assistente, logica per logica, con il contesto), senza la bozza di Google Translate; il maintainer rilegge giocando | Il maintainer ha chiesto di arrivare alla traduzione mentre riposava; la bozza automatica non serve se ogni testo è già scritto guardando il contesto |
| 2026-12-12 | Sessione 4: le classi le scrive tutte l'assistente; i comandi non ancora supportati si **saltano e si annotano** (opzione A) | Scelta del maintainer |
| 2026-12-12 | Licenza di `font8x8` confermata: "License: Public Domain" nel README e nei file, dai caratteri VGA di Marcel Sondaar / IBM, anch'essi di pubblico dominio. Salvato come testo in `content-pack` (`font8x8.txt`), con la nota in `licenses/PD-font8x8.txt` | Verificato nel repository il 12 dicembre 2026; download approvato dal maintainer |
| 2026-12-11 | Carattere 8x8 dei testi del gioco: **`font8x8` di Daniel Hepper**, se la licenza di pubblico dominio è confermata nel repository (vedi [Sessione 3](09-sessione-3-immagini.md#3-il-carattere-8x8-da-scegliere)) | Scelta del maintainer: libero da obblighi e già con le lettere accentate |
| 2026-12-11 | Sessioni 2 e 3: le classi le scrive tutte l'assistente | Scelta del maintainer: "fai tutto tu" |
| 2026-12-11 | **L'interprete si scrive da zero dalle specifiche AGI**, con ScummVM come riferimento per i casi dubbi (vedi [Architettura](06-architettura.md#1-come-si-scrive-linterprete)) | Scelta del maintainer: AGI è piccolo e documentato; codice nostro e leggibile, come in Z-Machine Rebirth |
| 2026-12-11 | **Prima il PC, poi Android**: fasi 1-7 sul PC, Android alla fase 8; `:app` si compila sempre | Scelta del maintainer: grafica e logiche si controllano più comodamente sul PC, come in Open Mutant Rebirth |
| 2026-12-11 | Stessa struttura di cartelle e moduli degli altri progetti (`engine-agi`, `content-pack`, `shared-ui`, `app`, `tools-extractor`, `desktop`, `games`), pacchetto base `io.github.michelelopsdev.agirebirth` | Stesso modo di lavorare: si ritrova tutto dove ci si aspetta |
| 2026-12-11 | Risorse comuni copiate da Z-Machine Rebirth: licenza, `.gitattributes`, wrapper Gradle 9.4.1, version catalog, `gradle.properties`, caratteri OFL con licenze, regole generali | Richiesta del maintainer; versioni già collaudate (Kotlin 2.4.21, Compose Multiplatform 1.11.1, AGP 9.2.1, SDK 36, minSdk 23) |
| 2026-12-11 | Primo gioco: **Leisure Suit Larry in the Land of the Lounge Lizards**, versione AGI originale del 1987 (non il remake SCI del 1991) | Scelta del maintainer: gioco vecchio da convertire, con il parser, quindi il metodo di traduzione di Z-Machine Rebirth vale in pieno |
| 2026-12-11 | Si scrive un interprete AGI da zero, non una patch dei file del gioco | Il file del gioco non si modifica mai; lo stesso interprete servirà poi per altri giochi AGI |
| 2026-12-11 | Licenza GPLv3 | Come ScummVM e i progetti precedenti |
| 2026-12-11 | Nessun file dei giochi nel repository, nei test o nei pacchetti | I giochi sono commerciali (vedi [Licenze e marchi](03-licenze-e-marchi.md)) |

## Scelte aperte

| Domanda | Opzioni | Consigliata |
| --- | --- | --- |
| Quale copia di Larry è la versione supportata? | La copia del maintainer (AGI 2.440), riconosciuta dalle impronte dei singoli file; in più la versione GOG, se ha file diversi | **La copia del maintainer**, dalle impronte dei singoli file come in Open Mutant Rebirth (vedi [Analisi](05-analisi-formato-e-larry.md#1-la-copia-del-maintainer)) |
