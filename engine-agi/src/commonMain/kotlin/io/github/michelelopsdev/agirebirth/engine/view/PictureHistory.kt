package io.github.michelelopsdev.agirebirth.engine.view

// Come è stata disegnata la stanza: il salvataggio tiene questo elenco e non l'immagine, e riprendendo
// si rifanno gli stessi passi. Ogni passo comincia con il suo tipo.
class PictureHistory {
    var steps: List<List<Int>> = emptyList()
        private set

    // Un disegno nuovo cancella tutto quello che c'era.
    fun drawn(picture: Int) {
        steps = listOf(listOf(DRAW, picture))
    }

    fun overlaid(picture: Int) {
        steps = steps + listOf(listOf(OVERLAY, picture))
    }

    // Gli argomenti di add.to.pic.
    fun added(values: List<Int>) {
        steps = steps + listOf(listOf(ADD) + values)
    }

    companion object {
        const val DRAW = 0
        const val OVERLAY = 1
        const val ADD = 2
    }
}
