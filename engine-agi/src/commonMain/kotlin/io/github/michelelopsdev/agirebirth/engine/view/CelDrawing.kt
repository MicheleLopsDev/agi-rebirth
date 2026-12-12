package io.github.michelelopsdev.agirebirth.engine.view

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes

// Le priorità 0, 1 e 2 non dicono chi sta davanti: sono linee di controllo (muri e zone speciali).
private const val LAST_CONTROL_LINE = 2

// Disegna un cel con i piedi in (left, bottom). Un punto si vede se la stanza lì non è più vicina
// dell'oggetto; dove si vede, l'oggetto scrive anche la sua priorità, così copre quelli dietro.
fun drawCel(planes: PicturePlanes, cel: Cel, left: Int, bottom: Int, priority: Int) {
    val top = bottom - cel.height + 1
    for (row in 0 until cel.height) {
        for (column in 0 until cel.width) {
            val x = left + column
            val y = top + row
            if (cel.isTransparent(column, row) || !isInside(x, y)) continue
            val index = y * PicturePlanes.WIDTH + x
            val background = planes.priorityAt(x, y)
            if (background <= LAST_CONTROL_LINE) {
                if (priorityBelow(planes, x, y) <= priority) planes.colors[index] = cel.colorAt(column, row).toByte()
            } else if (background <= priority) {
                planes.colors[index] = cel.colorAt(column, row).toByte()
                planes.priorities[index] = priority.toByte()
            }
        }
    }
}

// Sopra una linea di controllo vale la prima priorità vera che si trova scendendo.
private fun priorityBelow(planes: PicturePlanes, x: Int, y: Int): Int {
    for (row in y + 1 until PicturePlanes.HEIGHT) {
        val priority = planes.priorityAt(x, row)
        if (priority > LAST_CONTROL_LINE) return priority
    }
    return 0
}

private fun isInside(x: Int, y: Int) = x in 0 until PicturePlanes.WIDTH && y in 0 until PicturePlanes.HEIGHT
