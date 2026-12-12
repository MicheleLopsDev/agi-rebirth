# L'elenco dei giochi

*Scritto il 12 dicembre 2026, su richiesta del maintainer:* preparare il posto per tutte le altre avventure AGI. Si possono toccare, ma dicono "gioco ancora non supportato".

## Come funziona

L'app si apre sull'elenco, sul PC e sul telefono. Prima vengono i giochi che si possono giocare, poi gli altri in ordine di uscita.

| Sotto il titolo | Toccandolo |
| --- | --- |
| Scegli la cartella del gioco | Si sceglie la cartella; se i file sono giusti il gioco parte |
| Gioca | Il gioco parte |
| Riprendi la partita | Si torna alla partita in pausa |
| Non ancora supportato | Il messaggio "*titolo*: gioco ancora non supportato." |

Dal gioco si torna all'elenco con **Giochi**: sul PC è in alto, sul telefono nella barra di **Tasti**. La partita resta in pausa sotto l'elenco.

## I giochi

Sono i 14 giochi usciti con l'interprete AGI tra il 1984 e il 1989:

King's Quest (1984), King's Quest II (1985), The Black Cauldron, Donald Duck's Playground, King's Quest III e Space Quest (1986), Leisure Suit Larry, Mixed-Up Mother Goose, Police Quest e Space Quest II (1987), Gold Rush!, King's Quest IV e Manhunter: New York (1988), Manhunter 2: San Francisco (1989).

L'elenco è in `agi-games.json`, con titoli e anni e nient'altro: nessuna immagine e nessun logo. I titoli sono marchi dei loro proprietari e servono solo a dire di che gioco si parla. Andrà scritto anche nella schermata Informazioni.

I tanti giochi AGI fatti dagli appassionati non ci sono.

## Per aggiungere un gioco

1. Scrivere in `supported-games.json` la sua versione e le impronte dei file (`tools-extractor --hashes`), con lo stesso `id` di `agi-games.json`. Da lì in poi l'elenco lo fa giocare.
2. Provarlo: ogni gioco può usare comandi che Larry non usa.
3. La traduzione è un lavoro a parte, con il metodo di [Regole generali](04-regole-generali-e-traduzioni.md).

Una cosa da sapere: gli ultimi giochi, come Gold Rush! e i due Manhunter, usano la **versione 3 di AGI**, che tiene i file in un altro modo e li comprime. Larry usa la 2, e l'interprete per ora legge solo quella. King's Quest, Space Quest e Police Quest sono quindi i più facili da aggiungere per primi.

## Fonte

- [Adventure Game Interpreter](https://en.wikipedia.org/wiki/Adventure_Game_Interpreter), Wikipedia: elenco e anni.
