package io.github.michelelopsdev.agirebirth.engine.logic

// Una domanda a cui si risponde scrivendo. Ogni domanda è un oggetto nuovo, anche con lo stesso testo:
// così chi la mostra si accorge che è un'altra.
class Question(val text: String, val digitsOnly: Boolean = false, val proposed: String = "")

// Cosa fa il gioco con quello che si scrive adesso.
enum class Writing {
    // Una frase, e Invio.
    COMMAND,

    // La risposta a una domanda, e Invio.
    ANSWER,

    // Un tasto solo, senza Invio: il quiz, "premi un tasto".
    SINGLE_KEY,

    // Niente: prima bisogna chiudere un messaggio, un menu o l'elenco degli oggetti.
    NOTHING,
}
