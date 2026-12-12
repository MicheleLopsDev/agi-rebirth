# Le traduzioni da scaricare

*Scritto il 12 dicembre 2026.* Provando l'app sul telefono il maintainer ha chiesto di fare come per Zork: la traduzione sta sul suo GitHub e l'app la scarica, senza copiare file a mano.

## Perché così

**Per rispettare chi ha i diritti.** Il testo di Larry è commerciale. Se il proprietario non vuole che la traduzione giri, basta che lo dica: si cancella **in un punto solo** e da quel momento non viene più distribuita. L'app non contiene la traduzione, quindi non va rifatta né ritirata. Chi l'aveva già scaricata la conserva sul suo dispositivo: da lì non si può togliere.

Ed è più comodo: chi gioca non copia niente, e una correzione arriva senza una nuova versione dell'app.

## Il metodo

È quello di Z-Machine Rebirth ([Pacchetti di traduzione](https://github.com/MicheleLopsDev/zmachine-rebirth/blob/main/docs/30-pacchetti-traduzione.md)).

1. Le traduzioni stanno in un **repository a parte**: ogni pacchetto è uno zip allegato a una release, per esempio `lsl1-it-3`.
2. Il file **`index.json`** elenca gioco, versione dell'interprete, lingua, versione, indirizzo e impronta SHA-256.
3. Nell'app **Lingua** legge l'indice, mostra solo le lingue per quel gioco, scarica il pacchetto (solo https, al massimo 10 MB) e lo installa **solo se l'impronta coincide**.
4. Resta **Importa una traduzione**, per chi se la fa da sé.

**Per togliere una traduzione** si cancella la release e la sua riga in `index.json`. L'app non la vede più e non cambia.

## Cosa è diverso da Zork

| Cosa | Qui | Perché |
| --- | --- | --- |
| Repository | `agi-rebirth-translations`, non quello di Zork | Se qualcuno chiede una rimozione, i pacchetti di Zork non c'entrano |
| Testo originale | **Commerciale** | Il testo di Zork ha la licenza MIT di Microsoft, quello di Larry no. Il rischio di una richiesta di rimozione è più alto |
| Quando si usa la rete | Solo aprendo **Lingua** | Chi gioca in inglese non si collega mai |
| Aggiornamenti | Toccando **Italiano** si scarica solo se c'è una versione più nuova di quella installata. Chi ha importato i suoi testi li tiene | Senza rete si usa quella che c'è già |

La prima volta sul telefono si apre da sola la scelta della lingua, e poi l'aiuto, già nella lingua scelta.

**Regola fissa del maintainer:** ogni file che l'app scarica passa dal controllo SHA-256, senza modo di saltarlo.

## Cosa c'è nel codice

| File | Cosa fa |
| --- | --- |
| `translation-source.json` | L'indirizzo dell'indice |
| `TranslationIndex.kt` | L'indice e il filtro per gioco |
| `Download.kt` | Lo scaricamento |
| `TranslationStore.installPack` | Il controllo dell'impronta |
| `tools-extractor --index` | Aggiunge un pacchetto all'indice |

Android chiede ora il permesso Internet, usato solo per questo.

## Come si pubblica

```powershell
.\gradlew.bat -q :tools-extractor:run --args="--pack <strings_it.json> <versione> <autori> <email> <lsl1-it-N.zip>"
.\gradlew.bat -q :tools-extractor:run --args="--index <index.json> <lsl1-it-N.zip> https://github.com/MicheleLopsDev/agi-rebirth-translations/releases/download/lsl1-it-N/lsl1-it-N.zip Italiano"
```

Poi si crea la release `lsl1-it-N` con lo zip e si fa il push di `index.json`, con l'ok del maintainer.
