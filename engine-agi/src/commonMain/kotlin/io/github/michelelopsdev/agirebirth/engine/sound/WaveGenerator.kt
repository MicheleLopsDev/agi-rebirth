package io.github.michelelopsdev.agirebirth.engine.sound

// Una voce del chip sonoro: un orologio diviso per un numero fa scattare l'onda. Più grande è il
// divisore, più la nota è bassa. stepsPerSecond dice quante volte al secondo si chiama next.
abstract class WaveGenerator(private val stepsPerSecond: Int) {
    var divisor = 0
    private var elapsed = 0

    // L'onda adesso è in alto o in basso.
    var high = false
        protected set

    protected abstract fun click()

    fun next(): Boolean {
        if (divisor == 0) return high
        // Due scatti per ogni onda: uno in su e uno in giù.
        elapsed += 2 * CLOCK
        while (elapsed >= stepsPerSecond * divisor) {
            elapsed -= stepsPerSecond * divisor
            click()
        }
        return high
    }

    companion object {
        // La frequenza di una nota è questo numero diviso per il suo divisore.
        const val CLOCK = 111_860
    }
}

// Un'onda quadra.
class ToneGenerator(stepsPerSecond: Int) : WaveGenerator(stepsPerSecond) {
    override fun click() {
        high = !high
    }
}

// Il rumore: un registro di bit che scorre e si rimescola. Parte sempre dallo stesso valore, quindi
// lo stesso rumore è sempre uguale.
class NoiseGenerator(stepsPerSecond: Int) : WaveGenerator(stepsPerSecond) {
    private var register = FIRST_VALUE
    private var feedback = WHITE
    private var type = -1

    // Il bit 2 sceglie tra fruscio e ronzio, gli altri due la velocità; la velocità 3 segue la terza voce.
    fun change(newType: Int, thirdVoiceDivisor: Int) {
        val newDivisor = if (newType and 3 == 3) thirdVoiceDivisor * 2 else SLOWEST_DIVISOR shr (2 - (newType and 3))
        if (newType == type && newDivisor == divisor) return
        type = newType
        divisor = newDivisor
        feedback = if (newType and 4 != 0) WHITE else PERIODIC
        register = FIRST_VALUE
        high = register and 1 != 0
    }

    override fun click() {
        if (register and 1 != 0) register = register xor feedback
        register = register shr 1
        high = register and 1 != 0
    }

    private companion object {
        const val FIRST_VALUE = 0x0F35
        const val WHITE = 0x12000
        const val PERIODIC = 0x08000
        const val SLOWEST_DIVISOR = 128
    }
}
