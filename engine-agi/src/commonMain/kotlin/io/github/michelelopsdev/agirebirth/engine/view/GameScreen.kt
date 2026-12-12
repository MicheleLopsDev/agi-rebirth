package io.github.michelelopsdev.agirebirth.engine.view

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.picture.renderPicture

// La stanza con gli oggetti sopra. L'originale cancella e ridisegna solo gli oggetti che si muovono;
// qui si ricompone tutto ogni volta partendo dalla stanza vuota: è più semplice e si vede uguale.
class GameScreen {
    var objects = List(OBJECT_COUNT) { AnimatedObject(it) }
        private set
    var horizon = DEFAULT_HORIZON

    // Quelli che si muovono e si animano in questo ciclo.
    val activeObjects: List<AnimatedObject> get() = objects.filter { it.animated && it.updating && it.drawn }

    // La stanza senza oggetti: le linee di controllo si leggono da qui.
    var background = PicturePlanes()
        private set

    // Quello che si vede. Cambia solo quando la stanza è stata mostrata con show.pic.
    var visible = PicturePlanes()
        private set
    private var pictureShown = false

    fun drawPicture(picture: ByteArray) {
        background = renderPicture(picture)
        pictureShown = false
    }

    // Disegna sopra la stanza che c'è già, senza cancellarla.
    fun overlayPicture(picture: ByteArray) {
        renderPicture(picture, background)
        pictureShown = false
    }

    fun showPicture() {
        pictureShown = true
        refresh()
    }

    fun refresh() {
        if (pictureShown) visible = compose()
    }

    // Un oggetto visto da vicino, in basso al centro, davanti a tutto. Con refresh sparisce.
    fun showCloseUp(cel: Cel) {
        visible = visible.copy()
        drawCel(visible, cel, (PicturePlanes.WIDTH - cel.width) / 2, PicturePlanes.HEIGHT - 1, ALWAYS_IN_FRONT)
    }

    // Prima gli oggetti fermi (stop.update), poi gli altri; in ogni gruppo da quello più lontano.
    private fun compose(): PicturePlanes {
        val planes = background.copy()
        val shown = objects.filter { it.animated && it.drawn }
        for (item in shown.filter { !it.updating }.sortedBy(::depth) + shown.filter { it.updating }.sortedBy(::depth)) {
            item.cel?.let { drawCel(planes, it, item.x, item.y, item.priority) }
        }
        return planes
    }

    private fun depth(item: AnimatedObject): Int =
        if (item.fixedPriority) PriorityBands.firstRowOf(item.priority) else item.y

    // Incolla un cel nella stanza per sempre. Con priorità 0 decide la riga dei piedi.
    // margin da 0 a 3 disegna intorno ai piedi una linea di controllo; oltre il 3 nessuna.
    // Restituisce l'oggetto incollato: può essere finito un po' più in là, se il posto era occupato.
    fun addToPicture(view: ViewResource, loop: Int, cel: Int, x: Int, y: Int, priority: Int, margin: Int): AnimatedObject {
        val item = AnimatedObject(number = -1)
        item.changeView(view)
        item.changeLoop(loop)
        item.changeCel(cel)
        item.placeAt(x, y)
        item.ignoresHorizon = true
        item.ignoresObjects = priority != 0
        item.fixedPriority = priority != 0
        item.priority = ALWAYS_IN_FRONT
        ObjectPlacement(this).findFreePlace(item)
        item.priority = if (priority == 0) PriorityBands.priorityOf(item.y) else priority
        item.cel?.let { drawCel(background, it, item.x, item.y, item.priority) }
        if (margin <= LAST_MARGIN) drawFootBox(item, margin)
        return item
    }

    // Il riquadro occupa le righe della stessa banda di priorità dei piedi, al massimo quanto è alto il cel.
    private fun drawFootBox(item: AnimatedObject, margin: Int) {
        val band = PriorityBands.priorityOf(item.y)
        var boxHeight = 1
        while (boxHeight < item.height && item.y - boxHeight >= 0 && PriorityBands.priorityOf(item.y - boxHeight) == band) boxHeight++
        val right = item.x + item.width - 1
        val top = item.y - boxHeight + 1
        for (x in item.x..right) {
            setControl(x, item.y, margin)
            setControl(x, top, margin)
        }
        for (y in top..item.y) {
            setControl(item.x, y, margin)
            setControl(right, y, margin)
        }
    }

    private fun setControl(x: Int, y: Int, value: Int) {
        if (x !in 0 until PicturePlanes.WIDTH || y !in 0 until PicturePlanes.HEIGHT) return
        background.priorities[y * PicturePlanes.WIDTH + x] = value.toByte()
    }

    // Il cambio di stanza toglie gli oggetti di mezzo ma non dimentica VIEW e posizioni.
    fun resetForRoom() {
        objects.forEach { it.resetForRoom() }
        horizon = DEFAULT_HORIZON
    }

    // Per ricominciare la partita: gli oggetti tornano come all'avvio.
    fun restart() {
        objects = List(OBJECT_COUNT) { AnimatedObject(it) }
        horizon = DEFAULT_HORIZON
    }

    companion object {
        const val OBJECT_COUNT = 256
        const val EGO = 0
        const val DEFAULT_HORIZON = 36
        const val ALWAYS_IN_FRONT = 15
        private const val LAST_MARGIN = 3
    }
}
