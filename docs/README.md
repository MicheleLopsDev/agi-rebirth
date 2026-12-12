# Documentazione di AGI Rebirth

Per sapere a che punto siamo: **[Stato del progetto](00-stato.md)**.

Ogni aspetto del progetto ha il suo documento. Leggere nell'ordine:

1. [Decisioni](01-decisioni.md): scelte prese e scelte aperte.
2. [Stile del codice](02-stile-del-codice.md): codice da esempio per chi inizia con Kotlin, pochi commenti, solo dove servono.
3. [Licenze e marchi](03-licenze-e-marchi.md): cosa è libero, cosa no, e le regole che ne derivano.
4. [Regole generali e metodo delle traduzioni](04-regole-generali-e-traduzioni.md): il documento finale di Z-Machine Rebirth, base del metodo anche qui.
5. [Analisi del formato AGI e della copia di Larry](05-analisi-formato-e-larry.md): file, impronte, versione, quanto testo c'è da tradurre e cosa serve per leggerlo.
6. [Architettura](06-architettura.md): come si scrive l'interprete, moduli, versioni, strumenti, verifica e piano a fasi.
7. [Sessione 1: scheletro e importazione](07-sessione-1-importazione.md): classi, risorse, test e blocchi della prima sessione di sviluppo.
8. [Sessione 2: risorse, testi e foglio di traduzione](08-sessione-2-testi.md): indici, volumi, messaggi, vocabolario, inventario, `--strings`, `--words` e il foglio CSV.
9. [Sessione 3: immagini PIC e carattere 8x8](09-sessione-3-immagini.md): come è fatta una PIC, linee, riempimento, pennello, `--picture`, la finestra con le stanze e il carattere dei testi.
10. [Sessione 4: l'interprete delle logiche](10-sessione-4-logiche.md): com'è fatto il codice di una logica, la tabella dei comandi, condizioni, `call`, cambio di stanza, `--logic` e `--run`.
11. [Traduzione di Larry](11-traduzione-larry.md): tono, nomi, glossario, oggetti con il genere, regole tecniche e scelte fatte; la prima stesura è completa.
12. [Sessione 5: VIEW, oggetti animati e Larry che cammina](12-sessione-5-view.md): com'è fatta una VIEW, priorità, linee di controllo, movimento, ciclo a 20 Hz e la finestra che fa girare il gioco.
13. [Sessione 6: testi, messaggi, menu e parser](13-sessione-6-testi-e-parser.md): finestre dei messaggi, codici nei testi, riga dei comandi, `said`, menu e inventario.
14. [Sessione 7: il suono](14-sessione-7-suono.md): com'è fatto un suono, le tre voci più il rumore, il flag di fine, `--sound` e l'uscita audio del PC.
15. [Sessione 8: l'italiano e i salvataggi](15-sessione-8-italiano-e-salvataggi.md): testi e comandi tradotti dentro l'interprete, salvataggi, quiz, pacchetti di traduzione.
16. [La partita completa](16-partita-completa.md): i 222 punti divisi in otto pezzi, giocati uno alla volta dal test in italiano.
17. [Sessione 9: si gioca sul telefono](17-sessione-9-telefono.md): come si tiene il telefono, come si cammina, come si scrivono i comandi, la schermata di aiuto, classi e blocchi.
18. [L'elenco dei giochi](18-elenco-dei-giochi.md): tutte le avventure AGI, quali si giocano e come se ne aggiunge una.
19. [Le traduzioni da scaricare](19-traduzioni-da-scaricare.md): l'app prende la traduzione da GitHub, in un repository a parte da cui si può togliere.
20. [Icona dell'app](20-icona.md): da dove viene, i file e cosa sistemare prima della release.
21. [Il quiz iniziale in italiano](21-quiz-italiano.md): 85 domande italiane al posto di quelle americane, con le stesse lettere giuste.
22. [Versioni di prova](22-versioni-di-prova.md): APK e zip per PC, come si installano e come si preparano; la schermata Informazioni.

## Flusso di lavoro

- Prima i documenti di analisi, poi il codice.
- Un documento separato per ogni aspetto del progetto, numerato (`NN-nome.md`).
- [Stato del progetto](00-stato.md) aggiornato a ogni passo: fatto, in corso, prossimi passi, decisioni aperte.
- [Decisioni](01-decisioni.md): ogni scelta con data e motivo, le più recenti in cima. Una scelta superata resta, segnata come superata.
- Quando ci sono più modi di fare una cosa importante, l'assistente propone poche opzioni con quella consigliata; la scelta la fa il maintainer.
- Prima di ogni sessione di sviluppo l'assistente presenta la lista di classi e risorse da implementare. Il maintainer sceglie quelle che vuole scrivere: per quelle riceve una traccia (cosa fa, ingressi e uscite, casi limite, casi di test) e poi una revisione. Il resto lo implementa l'assistente.
- Le sessioni si dividono in blocchi brevi: un obiettivo e un punto di controllo per blocco; alla fine l'assistente si ferma, manda un resoconto breve e aspetta il via.
- I commit vengono preparati dall'assistente; push, release e pubblicazioni solo con l'ok scritto del maintainer.
- Un passo è "fatto" solo dopo la prova sul dispositivo vero (telefono o PC del maintainer).
