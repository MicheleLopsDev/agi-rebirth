# Licenze e marchi

*Aggiornato all'11 dicembre 2026. Questo documento non è una consulenza legale.*

> Il progetto non distribuisce file dei giochi e non si assume alcuna responsabilità sui file che gli utenti si procurano. Il controllo con SHA-256 è solo tecnico.

## 1. Il progetto

AGI Rebirth è distribuito sotto **GPLv3**, come ScummVM e come i progetti precedenti del maintainer. Chi modifica e ridistribuisce il progetto deve rilasciare anche il proprio codice sotto la stessa licenza.

## 2. Cosa NON è libero

A differenza di Zork, i giochi AGI **non hanno un sorgente rilasciato con licenza libera**.

- I **giochi** (Leisure Suit Larry, King's Quest, Space Quest, Police Quest…) sono commerciali e restano dei rispettivi proprietari, anche quando si trovano scaricabili gratis.
- I **marchi** ("Sierra", "Leisure Suit Larry", "King's Quest"…) non sono liberi.
- L'**interprete originale** di Sierra (`agi`, `sierra.com`) non si usa e non si distribuisce: AGI Rebirth è scritto da zero a partire dalle specifiche pubbliche del formato.

## 3. Conseguenze per il progetto

| Regola | Perché |
| --- | --- |
| Nessun file dei giochi nel repository, nei test o nell'app | Sono commerciali |
| Nessun download automatico né link diretto ai file; ammessi i link ai negozi (GOG, Steam) | La responsabilità del file resta a chi lo scarica |
| Il testo inglese estratto dal gioco resta in locale | È testo del gioco commerciale |
| Le traduzioni sono pacchetti amatoriali separati dall'app, con rimozione su richiesta via email | Non c'è un sorgente libero da cui partire, come per Zork: la traduzione è un lavoro amatoriale, gratuito e non affiliato |
| Nessun marchio nel nome o nel logo del progetto | "AGI" è il nome tecnico del formato (*Adventure Game Interpreter*), usato anche da ScummVM, NAGI e Sarien |
| Si può scrivere "compatibile con Leisure Suit Larry in the Land of the Lounge Lizards (AGI)" in modo descrittivo | Uso nominativo del nome, senza suggerire affiliazione |
| Ogni asset grafico o audio ha crediti e licenza | Tracciabilità delle fonti libere |

## 4. Licenze degli asset

Le stesse regole di Z-Machine Rebirth: prima archivi open source, l'IA solo se non si trova nulla, e lo si dichiara.

| Licenza dell'asset | Si può usare? | Condizioni |
| --- | --- | --- |
| Pubblico dominio, CC0 | Sì, scelta preferita | Nessuna; i crediti si mettono comunque |
| CC BY | Sì | Crediti obbligatori (autore, fonte, licenza) |
| CC BY-SA | Sì, con attenzione | Crediti, e le modifiche all'asset restano CC BY-SA |
| OFL (font) | Sì | Il font resta OFL |
| CC BY-NC, CC BY-ND | No | Limiti su uso o modifiche: creano problemi con store e GPL |
| Licenza non indicata | No | Senza licenza scritta non si può usare |

Non si generano immagini che imitano grafiche, personaggi o copertine dei giochi originali.

### Caratteri inclusi

Copiati da Z-Machine Rebirth, per i menu e i testi dell'app (il gioco usa il suo carattere a 8x8 pixel).

| Carattere | Licenza | Nome riservato | Fonte |
| --- | --- | --- | --- |
| JetBrains Mono | OFL 1.1 | Nessuno | https://github.com/JetBrains/JetBrainsMono |
| IBM Plex Mono | OFL 1.1 | "Plex" | https://github.com/IBM/plex |
| Literata | OFL 1.1 | Nessuno | https://github.com/googlefonts/literata |
| Atkinson Hyperlegible Next | OFL 1.1 | Nessuno | https://github.com/googlefonts/atkinson-hyperlegible-next |
| OpenDyslexic | OFL 1.1 | "OpenDyslexic" | https://github.com/antijingoist/opendyslexic |
| font8x8 (testi del gioco) | Pubblico dominio | Nessuno | https://github.com/dhepper/font8x8 |

I file non sono modificati. Il testo di ogni licenza sta in `shared-ui/src/commonMain/resources/licenses/` e sarà mostrato nella schermata **Informazioni**.

## 5. Riferimenti tecnici

| Fonte | Licenza | Uso nel progetto |
| --- | --- | --- |
| Specifiche AGI della comunità (*AGI Specifications*) | Documentazione pubblica | Riferimento principale del formato |
| ScummVM (motore AGI) | GPLv3 o successiva | Riferimento e confronto; compatibile con la GPLv3 del progetto |
| NAGI, Sarien | Da verificare | Solo come riferimento |

Nessun codice viene copiato senza la nota di copyright richiesta dalla sua licenza.
