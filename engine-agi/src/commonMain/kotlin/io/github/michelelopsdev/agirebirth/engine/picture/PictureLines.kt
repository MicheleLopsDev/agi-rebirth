package io.github.michelelopsdev.agirebirth.engine.picture

// Punti e linee sui due piani. Il colore e la priorità correnti si scrivono solo sui piani accesi.
class PictureLines(val planes: PicturePlanes) {
    var color = 0
    var priority = 0
    var colorOn = false
    var priorityOn = false

    fun plot(x: Int, y: Int) {
        if (x !in 0 until PicturePlanes.WIDTH || y !in 0 until PicturePlanes.HEIGHT) return
        val index = y * PicturePlanes.WIDTH + x
        if (colorOn) planes.colors[index] = color.toByte()
        if (priorityOn) planes.priorities[index] = priority.toByte()
    }

    // La linea di Sierra: l'errore dell'asse più corto parte da metà della distanza più lunga.
    // Va copiata così com'è: un punto diverso cambia dove si ferma un riempimento.
    fun line(fromX: Int, fromY: Int, toX: Int, toY: Int) {
        val x1 = fromX.coerceIn(0, PicturePlanes.WIDTH - 1)
        val y1 = fromY.coerceIn(0, PicturePlanes.HEIGHT - 1)
        val x2 = toX.coerceIn(0, PicturePlanes.WIDTH - 1)
        val y2 = toY.coerceIn(0, PicturePlanes.HEIGHT - 1)

        if (x1 == x2) {
            for (y in minOf(y1, y2)..maxOf(y1, y2)) plot(x1, y)
            return
        }
        if (y1 == y2) {
            for (x in minOf(x1, x2)..maxOf(x1, x2)) plot(x, y1)
            return
        }

        val stepX = if (x2 > x1) 1 else -1
        val stepY = if (y2 > y1) 1 else -1
        val deltaX = kotlin.math.abs(x2 - x1)
        val deltaY = kotlin.math.abs(y2 - y1)
        val longest = maxOf(deltaX, deltaY)
        var errorX = if (deltaY > deltaX) deltaY / 2 else 0
        var errorY = if (deltaY > deltaX) 0 else deltaX / 2

        var x = x1
        var y = y1
        plot(x, y)
        repeat(longest) {
            errorY += deltaY
            if (errorY >= longest) {
                errorY -= longest
                y += stepY
            }
            errorX += deltaX
            if (errorX >= longest) {
                errorX -= longest
                x += stepX
            }
            plot(x, y)
        }
    }
}
