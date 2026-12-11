# Stile del codice

Il codice di AGI Rebirth deve servire da **esempio per chi inizia a programmare in Kotlin**. Chi lo apre deve riuscire a seguirlo senza conoscere pattern avanzati. Le regole sono le stesse di Z-Machine Rebirth e Open Mutant Rebirth.

## 1. Principi

- **Leggibile prima che furbo**: una soluzione semplice e un po' più lunga è meglio di una compatta e difficile da capire.
- **Poche astrazioni**: niente interfacce, classi base o livelli intermedi che non servono adesso. Si aggiungono solo quando c'è un secondo caso reale.
- **Prima lo standard, poi un framework collaudato, mai la ruota reinventata**: si usano la libreria standard di Kotlin e i meccanismi standard (per esempio `Properties` per le impostazioni) quando bastano. Se non bastano, si preferisce una libreria consolidata e ben documentata (per esempio kotlinx.serialization per il JSON) al codice scritto a mano. Il codice a mano si sceglie solo se la libreria ha prestazioni pessime.
- **Versioni stabili e collaudate**, non per forza le ultime: le stesse di Z-Machine Rebirth, tutte nel version catalog (`gradle/libs.versions.toml`) con una riga sul perché.
- **Nessuna dependency injection con framework**: gli oggetti si creano e si passano a mano.
- **Funzioni brevi con nomi che dicono cosa fanno**: `readLogicResource`, `decryptMessages`, `drawPicture`.
- **Nomi per esteso**: `messageIndex` e non `msgIdx`; le abbreviazioni solo se sono quelle del formato originale (`LOGDIR`, `VOL`).
- **Costrutti Kotlin di base**: `data class`, `when`, funzioni di estensione solo se rendono il codice più chiaro. Coroutine e Flow solo dove servono davvero (per esempio nella UI e nel ciclo di gioco).
- **Il motore non conosce la piattaforma**: `:engine-agi` è Kotlin puro, senza Android, senza Compose, senza file system diretto.

## 2. Commenti

**Pochi commenti, solo dove servono davvero.** Il primo strumento per spiegare il codice sono i nomi chiari. Un commento si scrive solo quando:

- spiega un **perché** che il codice da solo non può dire;
- segnala qualcosa che **merita attenzione**: un caso limite, una stranezza dell'interprete originale, un punto in cui è facile sbagliare;
- rimanda alla fonte quando il comportamento non è intuitivo (per esempio la sezione delle specifiche AGI).

| Da evitare | Da preferire |
| --- | --- |
| Fa lo XOR con la chiave | I messaggi delle LOGIC sono cifrati con la chiave "Avis Durgan" ripetuta |
| Legge il byte all'indirizzo 0 | Nessun commento: il nome `readOpcode` basta |
| Ciclo sugli oggetti animati | L'interprete originale aggiorna gli oggetti in ordine di priorità: cambiarlo altera il disegno |

Se una funzione ha bisogno di un commento lungo per essere capita, conviene prima provare a rinominarla o dividerla.

## 3. Test

- I test sono anch'essi un esempio: nomi leggibili che descrivono il comportamento (`il primo messaggio della logica 0 si legge in chiaro`).
- Un test verifica un solo comportamento.
- I file dei giochi non si mettono tra le risorse di test: i test che li richiedono leggono il percorso da `local.properties` e non fanno nulla se il file manca.

## 4. Revisione

Ogni parte scritta dal maintainer o dall'assistente viene revisionata con queste domande:

1. Un principiante capirebbe cosa fa leggendo nomi e commenti?
2. C'è un'astrazione che si può togliere?
3. I commenti sono pochi, utili e spiegano il perché? Ce n'è qualcuno da togliere?
4. C'è un test per ogni caso limite della traccia?
