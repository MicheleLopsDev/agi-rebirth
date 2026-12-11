# Decisioni

Ogni scelta con data e motivo, le più recenti in cima. Una scelta superata resta, segnata come superata.

## Scelte prese

| Data | Scelta | Motivo |
| --- | --- | --- |
| 2026-12-11 | Stessa struttura di cartelle e moduli degli altri progetti (`engine-agi`, `content-pack`, `shared-ui`, `app`, `tools-extractor`, `desktop`, `games`), pacchetto base `io.github.michelelopsdev.agirebirth` | Stesso modo di lavorare: si ritrova tutto dove ci si aspetta |
| 2026-12-11 | Risorse comuni copiate da Z-Machine Rebirth: licenza, `.gitattributes`, wrapper Gradle 9.4.1, version catalog, `gradle.properties`, caratteri OFL con licenze, regole generali | Richiesta del maintainer; versioni già collaudate (Kotlin 2.4.21, Compose Multiplatform 1.11.1, AGP 9.2.1, SDK 36, minSdk 23) |
| 2026-12-11 | Primo gioco: **Leisure Suit Larry in the Land of the Lounge Lizards**, versione AGI originale del 1987 (non il remake SCI del 1991) | Scelta del maintainer: gioco vecchio da convertire, con il parser, quindi il metodo di traduzione di Z-Machine Rebirth vale in pieno |
| 2026-12-11 | Si scrive un interprete AGI da zero, non una patch dei file del gioco | Il file del gioco non si modifica mai; lo stesso interprete servirà poi per altri giochi AGI |
| 2026-12-11 | Licenza GPLv3 | Come ScummVM e i progetti precedenti |
| 2026-12-11 | Nessun file dei giochi nel repository, nei test o nei pacchetti | I giochi sono commerciali (vedi [Licenze e marchi](03-licenze-e-marchi.md)) |

## Scelte aperte

| Domanda | Opzioni | Consigliata |
| --- | --- | --- |
| Prima il PC o prima Android? | PC prima, come Open Mutant Rebirth; Android prima, come Z-Machine Rebirth | **PC prima**: grafica e LOGIC si controllano più comodamente |
| Quale copia di Larry è la versione supportata? | La copia del maintainer (AGI 2.440), riconosciuta dalle impronte dei singoli file; in più la versione GOG, se ha file diversi | **La copia del maintainer**, dalle impronte dei singoli file come in Open Mutant Rebirth (vedi [Analisi](05-analisi-formato-e-larry.md#1-la-copia-del-maintainer)) |
| Indirizzo dei testi nelle traduzioni | Numero della logica + numero del messaggio (`53.12`); il testo inglese come chiave | **Logica + messaggio**: fisso per una release, come l'indirizzo in Zork |
| Come si scrive l'interprete? | Da zero dalle specifiche, con ScummVM come riferimento; porting del motore AGI di ScummVM | **Da zero** (vedi [Architettura](06-architettura.md#1-come-si-scrive-linterprete)) |
| Come si gioca sul telefono? | Solo tastiera; tastiera con comandi rapidi come in Z-Machine Rebirth; anche tocco sullo schermo per camminare | Da valutare in un documento dedicato |
