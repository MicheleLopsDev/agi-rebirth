# Stato del progetto

**Ultimo aggiornamento:** 11 dicembre 2026
**Fase attuale:** fase 0, avvio del repository. Il motore non è ancora iniziato.

Questo documento dice a che punto è il progetto. Si aggiorna a ogni passo. I dettagli di ogni aspetto stanno nei documenti dedicati, elencati nell'[indice](README.md).

## In breve

Il repository è avviato con README, licenza GPLv3, `.gitignore`, `.gitattributes`, wrapper Gradle, version catalog, caratteri OFL e la cartella `docs/`. Le risorse comuni vengono da Z-Machine Rebirth. Il primo gioco è Leisure Suit Larry 1 nella versione AGI: la copia del maintainer è analizzata in [Analisi del formato AGI e della copia di Larry](05-analisi-formato-e-larry.md).

## Fatto

| Data | Cosa | Documento |
| --- | --- | --- |
| 2026-12-11 | Lista di classi e risorse della sessione 1 (scheletro e importazione), in tre blocchi | [Sessione 1](07-sessione-1-importazione.md) |
| 2026-12-11 | Scelte confermate: interprete da zero, prima il PC | [Decisioni](01-decisioni.md) |
| 2026-12-11 | Repository avviato: README, LICENSE GPLv3, `.gitignore`, `.gitattributes`, `games/LEGGIMI.md` | [README](../README.md) |
| 2026-12-11 | Risorse comuni copiate da Z-Machine Rebirth: wrapper Gradle, version catalog, `gradle.properties`, caratteri OFL con licenze, regole generali | [Decisioni](01-decisioni.md) |
| 2026-12-11 | Architettura: interprete scritto da zero dalle specifiche, moduli e pacchetti, versioni, strumenti, verifica con la partita completa, piano in 10 fasi; prima il PC | [Architettura](06-architettura.md) |
| 2026-12-11 | Analisi del formato AGI e della copia di Larry: file usati e scartati, impronte SHA-256, interprete AGI 2.440, 1.883 messaggi (circa 17.700 parole), vocabolario di 1.086 parole | [Analisi](05-analisi-formato-e-larry.md) |
| 2026-12-11 | Stile del codice e licenze adattati ad AGI | [Stile del codice](02-stile-del-codice.md), [Licenze e marchi](03-licenze-e-marchi.md) |

## In corso

Nulla.

## Prossimi passi

1. **Il maintainer sceglie le classi** della [Sessione 1](07-sessione-1-importazione.md#8-da-scegliere) che vuole scrivere.
2. **Sessione 1**, blocchi 1a-1c, con la prova sul PC.

## Decisioni aperte

Vedi [Decisioni](01-decisioni.md#scelte-aperte): quale copia di Larry supportare, indirizzo dei testi, come si gioca sul telefono.
