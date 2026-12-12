package io.github.michelelopsdev.agirebirth.engine.screen

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes

// Disegna lo schermo intero, 320x200 colori EGA: sotto la stanza, poi il testo, la finestra e il menu.
class ScreenPainter(private val font: Font8x8) {

    // moved serve quando lo schermo trema: tutto si vede più in basso e più a destra.
    fun paint(
        room: PicturePlanes,
        roomRow: Int,
        text: TextScreen,
        window: MessageWindow?,
        menu: MenuPicture? = null,
        moved: Boolean = false,
    ): ByteArray {
        val colors = ByteArray(WIDTH * HEIGHT)
        paintRoom(colors, room, roomRow * Font8x8.SIZE)
        paintText(colors, text)
        if (window != null) paintWindow(colors, window, roomRow)
        if (menu != null) paintMenu(colors, menu)
        return if (moved) move(colors) else colors
    }

    // Quello che resta scoperto è nero.
    private fun move(colors: ByteArray): ByteArray {
        val result = ByteArray(colors.size)
        for (y in MOVE_DOWN until HEIGHT) {
            val from = (y - MOVE_DOWN) * WIDTH
            colors.copyInto(result, y * WIDTH + MOVE_RIGHT, from, from + WIDTH - MOVE_RIGHT)
        }
        return result
    }

    // Ogni punto della stanza è largo il doppio.
    private fun paintRoom(colors: ByteArray, room: PicturePlanes, top: Int) {
        for (y in 0 until minOf(PicturePlanes.HEIGHT, HEIGHT - top)) {
            for (x in 0 until WIDTH) colors[(y + top) * WIDTH + x] = room.colorAt(x / 2, y).toByte()
        }
    }

    private fun paintText(colors: ByteArray, text: TextScreen) {
        for (row in 0 until TextScreen.ROWS) {
            for (column in 0 until TextScreen.COLUMNS) {
                text.cellAt(column, row)?.let { paintCell(colors, it, column, row) }
            }
        }
    }

    // Riquadro bianco con una cornice rossa vicino al bordo e il testo nero.
    private fun paintWindow(colors: ByteArray, window: MessageWindow, roomRow: Int) {
        val firstRow = window.row + roomRow
        val left = window.column * Font8x8.SIZE - SIDE_MARGIN
        val top = firstRow * Font8x8.SIZE - TOP_MARGIN
        val right = left + window.width * Font8x8.SIZE + 2 * SIDE_MARGIN
        val bottom = top + window.lines.size * Font8x8.SIZE + 2 * TOP_MARGIN
        fill(colors, left, top, right, bottom, WHITE)
        fill(colors, left + 2, top + 1, right - 2, bottom - 1, RED)
        fill(colors, left + 4, top + 2, right - 4, bottom - 2, WHITE)
        for ((index, line) in window.lines.withIndex()) {
            for ((offset, letter) in line.withIndex()) {
                paintCell(colors, TextCell(letter, BLACK, WHITE), window.column + offset, firstRow + index)
            }
        }
    }

    // Riga in alto e riquadro bianchi; il riquadro ha una linea nera vicino al bordo.
    private fun paintMenu(colors: ByteArray, menu: MenuPicture) {
        fill(colors, 0, 0, WIDTH, Font8x8.SIZE, WHITE)
        val left = menu.boxColumn * Font8x8.SIZE
        val top = menu.boxRow * Font8x8.SIZE
        val right = left + menu.boxWidth * Font8x8.SIZE
        val bottom = top + menu.boxHeight * Font8x8.SIZE
        fill(colors, left, top, right, bottom, WHITE)
        fill(colors, left + 2, top + 2, right - 2, bottom - 2, BLACK)
        fill(colors, left + 3, top + 3, right - 3, bottom - 3, WHITE)
        for (label in menu.names + menu.items) {
            val ink = if (label.selected) WHITE else BLACK
            val paper = if (label.selected) BLACK else WHITE
            for ((offset, letter) in label.text.withIndex()) {
                paintCell(colors, TextCell(letter, ink, paper), label.column + offset, label.row, dotted = !label.enabled)
            }
        }
    }

    // dotted disegna solo un punto sì e uno no, come una scacchiera.
    private fun paintCell(colors: ByteArray, cell: TextCell, column: Int, row: Int, dotted: Boolean = false) {
        if (column !in 0 until TextScreen.COLUMNS || row !in 0 until TextScreen.ROWS) return
        for (y in 0 until Font8x8.SIZE) {
            for (x in 0 until Font8x8.SIZE) {
                val lit = cell.letter != ' ' && font.isLit(cell.letter, x, y) && (!dotted || (x + y) % 2 == 0)
                val color = if (lit) cell.foreground else cell.background
                colors[(row * Font8x8.SIZE + y) * WIDTH + column * Font8x8.SIZE + x] = color.toByte()
            }
        }
    }

    private fun fill(colors: ByteArray, left: Int, top: Int, right: Int, bottom: Int, color: Int) {
        for (y in maxOf(0, top) until minOf(HEIGHT, bottom)) {
            for (x in maxOf(0, left) until minOf(WIDTH, right)) colors[y * WIDTH + x] = color.toByte()
        }
    }

    companion object {
        const val WIDTH = 320
        const val HEIGHT = 200
        private const val SIDE_MARGIN = 10
        private const val TOP_MARGIN = 5
        private const val MOVE_DOWN = 4
        private const val MOVE_RIGHT = 8
        private const val BLACK = 0
        private const val RED = 4
        private const val WHITE = 15
    }
}
