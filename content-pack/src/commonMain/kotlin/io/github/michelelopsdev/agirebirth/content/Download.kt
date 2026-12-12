package io.github.michelelopsdev.agirebirth.content

// Scarica un file, oppure null se qualcosa va storto: niente rete, indirizzo sbagliato, file troppo grande.
// Aspetta finché ha finito: va chiamata fuori dal thread dell'interfaccia.
expect fun downloadFile(url: String): ByteArray?

// I pacchetti pesano meno di un MB: oltre questo limite qualcosa non va.
const val MAX_DOWNLOAD_SIZE = 10 * 1024 * 1024
