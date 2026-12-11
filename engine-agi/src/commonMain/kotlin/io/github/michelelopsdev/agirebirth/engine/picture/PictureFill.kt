package io.github.michelelopsdev.agirebirth.engine.picture

// Il riempimento: colora la zona "vuota" che contiene il punto, riga per riga.
// Usa una pila di punti da cui ripartire invece della ricorsione, così non finisce lo stack.
fun fill(lines: PictureLines, startX: Int, startY: Int) {
    if (!lines.colorOn && !lines.priorityOn) return
    val pending = ArrayDeque<Pair<Int, Int>>()
    pending.addLast(startX to startY)
    while (pending.isNotEmpty()) {
        val (x, y) = pending.removeLast()
        if (!canFill(lines, x, y)) continue

        var left = x
        while (canFill(lines, left - 1, y)) left--

        var newSpanAbove = true
        var newSpanBelow = true
        var column = left
        while (canFill(lines, column, y)) {
            lines.plot(column, y)
            if (canFill(lines, column, y - 1)) {
                if (newSpanAbove) pending.addLast(column to y - 1)
                newSpanAbove = false
            } else {
                newSpanAbove = true
            }
            if (canFill(lines, column, y + 1)) {
                if (newSpanBelow) pending.addLast(column to y + 1)
                newSpanBelow = false
            } else {
                newSpanBelow = true
            }
            column++
        }
    }
}

// Un punto si può riempire se è ancora vuoto: bianco sul piano dei colori o rosso su quello delle
// priorità. Con tutti e due i piani accesi conta solo il piano dei colori, come nell'originale.
// Riempire di bianco (o di rosso) non fa nulla: il punto resterebbe vuoto e il riempimento non finirebbe.
private fun canFill(lines: PictureLines, x: Int, y: Int): Boolean {
    if (x !in 0 until PicturePlanes.WIDTH || y !in 0 until PicturePlanes.HEIGHT) return false
    val planes = lines.planes
    if (!lines.priorityOn && lines.colorOn && lines.color != PicturePlanes.EMPTY_COLOR) {
        return planes.colorAt(x, y) == PicturePlanes.EMPTY_COLOR
    }
    if (lines.priorityOn && !lines.colorOn && lines.priority != PicturePlanes.EMPTY_PRIORITY) {
        return planes.priorityAt(x, y) == PicturePlanes.EMPTY_PRIORITY
    }
    return lines.colorOn && planes.colorAt(x, y) == PicturePlanes.EMPTY_COLOR &&
        lines.color != PicturePlanes.EMPTY_COLOR
}
