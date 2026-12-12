package io.github.michelelopsdev.agirebirth.engine.view

// Come avanzano i cel: in avanti, all'indietro, oppure una volta sola fino all'ultimo o al primo.
enum class CycleKind { FORWARD, BACKWARD, TO_LAST, TO_FIRST }

// Chi decide la direzione: nessuno (o le frecce, per Larry), il caso, Larry da seguire o un punto da raggiungere.
enum class MotionKind { NORMAL, WANDER, FOLLOW_EGO, MOVE_TO }

// Un personaggio o una cosa sopra la stanza; il numero 0 è Larry. La posizione è quella dei piedi:
// x è il bordo sinistro del cel, y la sua riga più bassa.
class AnimatedObject(val number: Int) {
    var view: ViewResource? = null
        private set
    var loopNumber = 0
        private set
    var celNumber = 0
        private set

    var x = 0
    var y = 0

    // La posizione del passo prima: serve a capire se due oggetti si sono incrociati.
    var previousX = 0
    var previousY = 0

    var priority = 0
    var fixedPriority = false

    // animated: il gioco lo sta usando; drawn: si vede; updating: si muove e si anima.
    var animated = false
    var drawn = false
    var updating = false
    var cycling = false
    var fixedLoop = false

    var ignoresHorizon = false
    var ignoresObjects = false
    var ignoresBlocks = false
    var onWater = false
    var onLand = false

    // Il passo: ogni stepTime cicli l'oggetto si sposta di stepSize punti nella sua direzione.
    var direction = 0
    var stepSize = 1
    var stepTime = 1
    var stepCountdown = 1
    var didNotMove = false
    var justPlaced = false

    var motionKind = MotionKind.NORMAL
    var motionEndFlag = 0
    var targetX = 0
    var targetY = 0
    var stepSizeBeforeMove = 1
    var followDistance = 0
    var detourLeft = 0
    var wanderLeft = 0

    // L'animazione: ogni cycleTime cicli cambia il cel. keepCelOnce salta un cambio.
    var cycleKind = CycleKind.FORWARD
    var cycleTime = 1
    var cycleCountdown = 1
    var cycleEndFlag = 0
    var keepCelOnce = false

    val loops: List<ViewLoop> get() = view?.loops.orEmpty()
    val cels: List<Cel> get() = loops.getOrNull(loopNumber)?.cels.orEmpty()
    val cel: Cel? get() = cels.getOrNull(celNumber)
    val width: Int get() = cel?.width ?: 0
    val height: Int get() = cel?.height ?: 0

    // Cambiando VIEW o loop si tiene il numero di prima, se esiste ancora; se no si torna a 0.
    fun changeView(newView: ViewResource) {
        view = newView
        changeLoop(if (loopNumber < loops.size) loopNumber else 0)
    }

    // Un numero troppo alto vale come l'ultimo, come nell'originale.
    fun changeLoop(number: Int) {
        loopNumber = number.coerceIn(0, maxOf(0, loops.size - 1))
        changeCel(if (celNumber < cels.size) celNumber else 0)
    }

    fun changeCel(number: Int) {
        celNumber = number.coerceIn(0, maxOf(0, cels.size - 1))
    }

    fun placeAt(newX: Int, newY: Int) {
        x = newX
        y = newY
        previousX = newX
        previousY = newY
    }

    // animate.obj ricomincia da capo con le opzioni, ma tiene VIEW e posizione.
    fun startAnimating() {
        if (animated) return
        animated = true
        updating = true
        cycling = true
        drawn = false
        fixedLoop = false
        fixedPriority = false
        ignoresHorizon = false
        ignoresObjects = false
        ignoresBlocks = false
        onWater = false
        onLand = false
        direction = 0
        motionKind = MotionKind.NORMAL
        cycleKind = CycleKind.FORWARD
        didNotMove = false
        justPlaced = false
        keepCelOnce = false
    }

    fun resetForRoom() {
        animated = false
        drawn = false
        updating = true
        stepSize = 1
        stepTime = 1
        stepCountdown = 1
        cycleTime = 1
        cycleCountdown = 1
    }
}
