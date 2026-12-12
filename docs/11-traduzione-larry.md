# Traduzione di Larry: glossario e scelte

*Scritto il 12 dicembre 2026.* Il maintainer ha chiesto di arrivare alla traduzione mentre il motore va avanti. Con Zork la bozza veniva da Google Translate e l'assistente la rivedeva; per Larry **l'assistente scrive direttamente la traduzione** nella colonna `traduzione` del foglio `lsl1-it.csv`, logica per logica, guardando il contesto. Il maintainer rilegge giocando, quando l'interprete leggerà `strings_it.json` (fase 7). La colonna `bozza` resta vuota: chi vuole può riempirla con Google Fogli per confronto, come scritto nella [sessione 2](08-sessione-2-testi.md#come-si-traduce-larry).

Il foglio e le traduzioni restano fuori da git (`games/` è ignorata): contengono il testo del gioco. Nel repository va solo questo documento.

## 1. Tono

- **Al narratore si dà del tu**, come nell'inglese: "Sei in un vicolo buio".
- Larry è un perdente simpatico e il narratore lo prende in giro: il tono resta ironico e un po' sboccato, come l'originale, senza diventare volgare dove l'inglese non lo è.
- I doppi sensi si rendono con un doppio senso italiano quando c'è; se non c'è, si traduce il senso e si perde la battuta, piuttosto che inventarne una lontana.
- Le parlate (il magnaccia, il tassista, "Meester") si rendono con un italiano parlato e storpiato, senza dialetti precisi.

## 2. Nomi che restano

| Inglese | Italiano | Perché |
| --- | --- | --- |
| Larry Laffer | Larry Laffer | Nome del protagonista |
| Lefty's | Lefty's | Nome del bar, scritto sull'insegna |
| Lost Wages | Lost Wages | Gioco di parole su Las Vegas ("salari perduti"): resta, come nelle altre edizioni |
| Fawn, Faith, Eve, Cherry | Uguali | Nomi delle ragazze |
| Leisure Suit Larry in the Land of the Lounge Lizards | Uguale | Titolo, marchio |
| Sierra On-Line | Uguale | Marchio |

## 3. Glossario

| Inglese | Italiano |
| --- | --- |
| hooker | prostituta |
| pimp | magnaccia |
| bum, wino | barbone, ubriacone |
| bartender | barista |
| casino | casinò |
| disco | discoteca |
| convenience store, quickie mart | minimarket |
| wedding chapel | cappella dei matrimoni |
| penthouse | attico |
| taxi, cab, cabbie | taxi, tassista |
| score | punteggio |
| inventory | inventario |
| leisure suit | completo da sera (l'abito di poliestere anni '70 di Larry) |

### Oggetti dell'inventario

I nomi degli oggetti hanno la maiuscola come nell'originale; il genere servirà per `objects_it.json` nella fase 7.

| Inglese | Italiano | Genere |
| --- | --- | --- |
| Wallet | Portafoglio | m |
| Breath Spray | Spray per l'alito | m |
| Pocket Lint | Pelucchi di tasca | mp |
| Wrist Watch | Orologio da polso | m |
| Apple | Mela | f |
| Diamond Ring | Anello di diamanti | m |
| Glass of Whiskey | Bicchiere di whisky | m |
| Remote Control | Telecomando | m |
| Rose | Rosa | f |
| Prophylactic | Preservativo | m |
| Used Prophylactic | Preservativo usato | m |
| Box of Candy | Scatola di cioccolatini | f |
| Inflatable Doll | Bambola gonfiabile | f |
| Disco Pass | Tessera della discoteca | f |
| Pocket Knife | Coltellino | m |
| Bottle of Wine | Bottiglia di vino | f |
| "Jugs" Magazine | Rivista "Jugs" | f |
| Hammer | Martello | m |
| Bottle of Pills | Flacone di pillole | m |
| Rope | Corda | f |

## 4. Regole tecniche

- **I codici `%v3`, `%m10`, `%w1`, `%s2`, `%g`, `%o` restano identici**, nello stesso ordine quando possibile.
- **Gli a capo** che ci sono nell'inglese si mantengono (il quiz, i menu, le scritte a colonna). Il resto lo manda a capo l'interprete.
- **Le voci dei menu** hanno spazi per allineare i tasti a destra: la traduzione tiene la stessa lunghezza, così le colonne restano dritte ("Help   <F1>" → "Aiuto  <F1>").
- **Il quiz iniziale** controlla l'età con domande sull'America degli anni '80. Per ora si traduce com'è; se adattarlo o saltarlo si decide nella fase 7 ([Architettura](06-architettura.md#7-punti-da-decidere-più-avanti)).
- I testi uguali in più logiche si traducono una volta sola, con lo stesso testo ovunque.

## 5. Come si lavora

1. Uno script esporta, logica per logica, i testi distinti non ancora tradotti con il loro contesto.
2. L'assistente scrive le traduzioni in file `games/lsl1/catalog/traduzione/logica-NNN-MMM.txt`, una riga per testo: indirizzo, spazio, testo. `\n` vuol dire a capo; `\_` vuol dire uno spazio in fondo, che altrimenti si perderebbe (servono ai pezzi di frase che continuano con `%m`).
3. Lo script mette ogni traduzione nella colonna `traduzione` di tutti i testi uguali e controlla che i codici `%` siano gli stessi dell'inglese e che gli spazi finali ci siano ancora.
4. `--import-csv` crea `strings_it.json` e dice quanti testi sono tradotti.

## 6. Scelte fatte traducendo

- **Il commesso del minimarket** parla con la "l" al posto della "r" ("pleselvativo", "Signole"), al posto dell'inglese storpiato dell'originale. Il barbone e il cliente ubriaco del bar strascicano le "s" ("grashie").
- **Le battute del comico** (logica 36) si sono adattate quando il gioco di parole inglese non regge: per esempio "Ovumteen" è diventato "Ovomaltina", e "Fellatio" diventa un nome di persona. Dove non c'era un equivalente si è tradotto il senso.
- **La parola d'ordine** `ken sent me` resta in inglese nel testo che la nomina: è quello che il giocatore deve scrivere. Se la traduzione dei comandi (fase 7) accetterà anche una frase italiana, il testo si aggiornerà.
- **Le cifre in dollari** si scrivono all'italiana: "%v90,00 dollari" al posto di "$%v90.00".
- **Le righe a posto fisso** (la guida dei tasti della logica 55, le tabelle della slot machine e del blackjack, il quiz) restano entro le colonne dello schermo, contate a mano.
- **I nomi dei comandi del debugger** (logiche 51 e 53) restano in inglese: sono nomi tecnici dell'interprete Sierra, non testo per il giocatore. I messaggi del debugger (logiche 52 e 54) sono tradotti.

## 7. Risultato

Il 12 dicembre 2026 la prima stesura è completa: `--import-csv` conta **1.866 testi tradotti su 1.903**; i 37 rimasti sono vuoti o fatti solo di spazi. Nessun codice `%` è diverso dall'inglese. La revisione vera si fa giocando, quando l'interprete leggerà `strings_it.json` e `objects_it.json` (fase 7).

*Aggiornamento, blocco 8a:* si sono aggiunte le 20 descrizioni degli oggetti visti da vicino, che l'estrazione non trovava. I testi tradotti sono **1.886 su 1.923** e il gioco li legge. `objects_it.json` non serve: Larry non mette i nomi degli oggetti dentro le frasi ([Sessione 8](15-sessione-8-italiano-e-salvataggi.md)).
