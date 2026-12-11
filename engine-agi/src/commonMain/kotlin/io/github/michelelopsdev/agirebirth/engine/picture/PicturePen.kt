package io.github.michelelopsdev.agirebirth.engine.picture

// Il pennello dei comandi F9 e FA, copiato dall'interprete originale.
// La forma è un byte: bit 0-2 la dimensione (0-7), bit 4 quadrato invece di cerchio, bit 5 spruzzo.
class PicturePen(private val lines: PictureLines) {
    var shape = 0
    var sprayStart = 0

    val spray: Boolean get() = shape and 0x20 != 0

    fun paint(x: Int, y: Int) {
        val size = shape and 0x07
        val square = shape and 0x10 != 0

        // Il pennello è centrato sul punto, ma non esce dal piano.
        var penX = (x * 2 - size).coerceAtLeast(0)
        penX = penX.coerceAtMost(PicturePlanes.WIDTH * 2 - 2 * size) / 2
        val penY = (y - size).coerceAtLeast(0).coerceAtMost(PicturePlanes.HEIGHT - 1 - 2 * size)

        val rows = size * 2 + 1
        val width = rows * 2
        var random = (sprayStart or 0x01) and 0xFF
        var circleRow = CIRCLE_START[size]

        for (row in 0 until rows) {
            val circleBits = CIRCLE_ROWS[circleRow++]
            var column = penX
            var counter = 0
            while (counter <= width) {
                if (square || (BIT[counter shr 1] and circleBits) != 0) {
                    if (spray) {
                        val lowBit = random and 1
                        random = random shr 1
                        if (lowBit != 0) random = random xor 0xB8
                    }
                    if (!spray || (random and 0x03) == 0x02) lines.plot(column, penY + row)
                }
                column++
                counter += 4
            }
        }
    }

    private companion object {
        val BIT = intArrayOf(
            0x8000, 0x4000, 0x2000, 0x1000, 0x800, 0x400, 0x200, 0x100,
            0x80, 0x40, 0x20, 0x10, 0x8, 0x4, 0x2, 0x1,
        )

        // Dove comincia, in CIRCLE_ROWS, il cerchio di ogni dimensione.
        val CIRCLE_START = intArrayOf(0, 1, 4, 9, 16, 25, 37, 50)

        // Le righe dei cerchi: un bit acceso per ogni punto del pennello.
        val CIRCLE_ROWS = intArrayOf(
            0x8000,
            0x0000, 0xE000, 0x0000,
            0x7000, 0xF800, 0xF800, 0xF800, 0x7000,
            0x3800, 0x7C00, 0xFE00, 0xFE00, 0xFE00, 0x7C00, 0x3800,
            0x1C00, 0x7F00, 0xFF80, 0xFF80, 0xFF80, 0xFF80, 0xFF80, 0x7F00, 0x1C00,
            0x0E00, 0x3F80, 0x7FC0, 0x7FC0, 0xFFE0, 0xFFE0, 0xFFE0, 0x7FC0, 0x7FC0, 0x3F80, 0x1F00, 0x0E00,
            0x0F80, 0x3FE0, 0x7FF0, 0x7FF0, 0xFFF8, 0xFFF8, 0xFFF8, 0xFFF8, 0xFFF8, 0x7FF0, 0x7FF0, 0x3FE0, 0x0F80,
            0x07C0, 0x1FF0, 0x3FF8, 0x7FFC, 0x7FFC, 0xFFFE, 0xFFFE, 0xFFFE, 0xFFFE, 0xFFFE, 0x7FFC, 0x7FFC, 0x3FF8, 0x1FF0, 0x07C0,
        )
    }
}
