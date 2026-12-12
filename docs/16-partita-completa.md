# La partita completa

*Iniziato il 12 dicembre 2026.* Il maintainer ha scelto di finire la partita sul PC prima di passare ad Android. Attenzione: **questo documento svela la soluzione del gioco**.

## Perché

Un test gioca a Larry in italiano, dal primo schermo al finale, e controlla il punteggio. Così si trovano tre tipi di errori: dell'interprete, dei comandi italiani e della traduzione, che si rilegge nell'ordine in cui la vede il giocatore.

## Come funziona

- **`LarryPlayer`** scrive i comandi, cammina e risponde alle domande. Se si blocca, lascia la schermata in `tools-extractor/build/partita/bloccato.png`.
- **`LarryRoute.kt`** è il percorso, un pezzo per funzione.
- **`LarryPlayTest`** gioca i pezzi uno dopo l'altro. I messaggi usciti restano in `tools-extractor/build/partita/messaggi.txt`, fuori da git.
- **I numeri a caso sono fissi**: con lo stesso seme la partita va sempre allo stesso modo. Con la variabile d'ambiente `LARRY_SEED` si provano altre partite; tutta la partita passa con i semi da 1 a 7.

I punti vengono dalle logiche: sommando tutti i comandi che aumentano il punteggio si arriva **esattamente a 222**.

## I pezzi

| Pezzo | Cosa si fa | Punti | Totale | Stato |
| --- | --- | --- | --- | --- |
| 1 | Da Lefty's: whisky 1, rosa 1, telecomando 2, password 2, anello 3, giornale 1, televisione 3, magnaccia 8 | 21 | 21 | Fatto |
| 2 | Cioccolatini 2, martello 3, primo taxi 1; al negozio vino 1, rivista 1 e 1, profilattico 4; fuori coltellino 5, telefono 1, Sierra 5, sondaggio 2, risposta 5 | 31 | 52 | Fatto |
| 3 | Di nuovo in camera da Lefty's: 10, 11 e 1 | 22 | 74 | Fatto |
| 4 | Casinò: tessera 1, cabaret 1, mela 3, uomo con l'impermeabile 1; vincere soldi al gioco | 6 | 80 | Fatto |
| 5 | Discoteca: tessera 5, sguardo 1, sedersi 1, parlare 1, ballo 5, rosa 5, cioccolatini 5, anello 5, soldi 7 | 35 | 115 | Fatto |
| 6 | Matrimonio 12; radio 1, vino a domicilio 5, corda tagliata 10, corda presa 3 | 31 | 146 | Fatto |
| 7 | Le pillole dalla scala antincendio | 8 | 154 | Fatto |
| 8 | Attico: pillole 5, ascensore 5, bambola 5, 5 e 8, mela 15, finale 25 | 68 | 222 | Fatto |

L'ordine dei pezzi 3-8 può cambiare un po' giocando. Nel pezzo 4 bisogna vincere: servono 100 dollari in discoteca, 100 per il matrimonio e quelli dei taxi.

**Come vince il test**: al blackjack punta 20 dollari e chiede carta fino a 17. Salva prima di sedersi e riprende se resta senza soldi, come farebbe una persona. Servono da 50 a 560 mani. Il casinò paga fino a 250 dollari, poi manda via Larry.

## Errori trovati

| Pezzo | Errore | Correzione |
| --- | --- | --- |
| 2 | Il tassista dice "Scendi dal mio taxi", ma "scendi" non faceva niente | "scendi" da solo vale `exit` |
| 2 | "scendi dalla scala antincendio" faceva buttare Larry di sotto | "scendi da" vale `exit` |
| 1 | "Un'altra noiosa programma educativo" e altri tre canali della TV | Nomi femminili: "trasmissione educativa" |
| 2 | Virgolette sbagliate in "rispondi al telefono?!" | Corrette nel foglio |
| 3 | "Sali sul letto" e "vai a letto" non si capivano | Valgono `enter bed` |
| 4 | I testi dicono "portacenere", il comando conosceva solo "posacenere" | Valgono tutti e due |
| 4 | "Basta" alla slot machine chiedeva di chiudere il gioco: succede anche nell'originale, con `stop` | "basta" e "smetti" valgono `exit`; per chiudere c'è "abbandona" |
| 4 | "Alzati dal tavolo" al blackjack non si capiva | Vale `leave table` |
| 5 | "Regala", "regalale i cioccolatini", "dalle l'anello" non si capivano | Aggiunto "regala" e le forme con il pronome: "dalle", "mostragli", "parlale", "guardala", "baciala"… |
| 5 | "Dai cento dollari alla ragazza": "cento" era sconosciuto | "cento" e "100" valgono `hundred` |
| 6 | Non si capivano "taglia le corde", "versale il vino", "stappa il vino", "sposati con la ragazza" | Aggiunti |
| 7 | "Torna sulla scala antincendio" e "rientra": senza, Larry restava appeso alla finestra | Valgono `go back` |
| 7 | "Sciogli la corda", che è proprio la parola usata dal gioco, e "legati la corda" | Aggiunti |
| 8 | La guardia scappa "prima che questa roba faccia effetto": in inglese è il contrario | "prima che passi l'effetto" |
| 8 | "Soffia nella bambola" e "dalle le pillole" non si capivano | Aggiunti |

Le correzioni ai testi sono nel pacchetto locale `games/lsl1/lsl1-it-3.zip`.

## Da sapere

- **Cambiando stanza Larry continua a camminare**, come nell'originale: uscendo dal negozio con la freccia giù, senza fermarsi, finisce sotto una macchina.
- Nella camera sopra Lefty's si entra passando **a sinistra della ringhiera**: la zona davanti è la scala. Per scendere si sale prima diritti e poi si va a destra: in diagonale il gioco rimanda indietro.
- **L'uomo delle mele** davanti al casinò arriva una volta su tre: basta entrare e uscire.
- **La partita finisce all'alba**, alle 5 nel gioco; dopo il casinò sono circa le 22:15.
- **In discoteca, finito il ballo, Larry deve spostarsi**: se resta davanti alla ragazza, lei non riesce a tornare al tavolo. È così nelle logiche del gioco.
- **Dopo il matrimonio restano circa 27 dollari**: non bastano per i taxi della consegna del vino, e chi non paga il tassista perde la partita. Il test torna al blackjack prima di salire nella suite.
- **Fawn porta via quasi tutto**: dopo la suite restano al massimo 10 dollari. Il coltellino va preso prima, altrimenti la partita finisce lì.
- **Per le pillole** ci si mette all'estremità della scala antincendio e si lega la corda due volte: alla scala e alla vita. Da legati non si cammina.
- Il telefono squilla dopo il sondaggio, solo se si esce dalla strada e ci si torna.
