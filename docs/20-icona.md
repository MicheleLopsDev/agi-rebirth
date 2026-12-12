# Icona dell'app

*Scritta il 12 dicembre 2026. L'immagine è del maintainer: un seduttore anni '80 davanti a un televisore, con un floppy in mano.*

## I file

L'originale è `app/icon-source/sierra-agi.jpeg`, 1024×1024, con un margine grigio intorno al quadrato colorato. Gli altri si ricavano da lì: per cambiare icona si sostituisce l'originale e si rigenerano.

| File | Per chi |
| --- | --- |
| `app/src/main/res/mipmap-*/ic_launcher.png` | Android 6 e 7: il quadrato ritagliato, con gli angoli trasparenti |
| `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | Android 8 e successivi: icona adattiva, che ogni launcher taglia nella sua forma |
| `app/src/main/res/mipmap-*/ic_launcher_foreground.png` | Il disegno dell'icona adattiva, 74 dp su 108 |
| `app/src/main/res/drawable/ic_launcher_background.xml` | Lo sfondo: la sfumatura dei bordi, dal blu al rosa |
| `desktop/src/main/resources/icon.png` | La finestra su PC |
| `desktop/icons/icon.ico` | Il programma per Windows |

## Da sistemare prima della release

- **Il robot di Android** (in alto a destra e sul floppy) è di Google, con licenza Creative Commons 3.0 Attribuzione: è citato in **Informazioni**. Sul PC inoltre c'entra poco. L'alternativa è una versione dell'immagine senza robot.
- **Il personaggio** ricorda Larry, mentre [Licenze e marchi](03-licenze-e-marchi.md#4-licenze-degli-asset) dice di non imitare i personaggi dei giochi: deve decidere il maintainer. Non c'è il nome né un marchio, ma se chi ha i diritti chiede di cambiarlo va cambiata l'icona, e quella sta dentro l'app: serve una versione nuova, a differenza delle traduzioni.
- Se l'immagine è fatta con l'IA, va dichiarato dove la pagina lo chiede (per esempio su itch.io).
