package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.screen.MenuLabel
import io.github.michelelopsdev.agirebirth.engine.screen.MenuPicture

// I menu del gioco. Li prepara la logica 0 all'avvio e dopo submit.menu non cambiano più.
// Scegliere una voce accende il suo controller, come premere il tasto collegato.
class GameMenu(private val state: GameState, private val keyboard: Keyboard, private val host: GameHost) : CommandGroup {
    private class Item(val text: String, val controller: Int)

    private class Menu(val name: String, val column: Int) {
        val items = mutableListOf<Item>()
        var selected = 0
    }

    private val menus = mutableListOf<Menu>()
    private val disabledControllers = mutableSetOf<Int>()
    private var ready = false
    private var openMenu = 0
    private var requested = false

    // Quello che si vede mentre il menu è aperto; null quando è chiuso.
    var picture: MenuPicture? = null
        private set

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        when (name) {
            "set.menu" -> if (!ready) addMenu(logic.messages[arguments[0]].orEmpty())
            "set.menu.item" -> if (!ready) menus.lastOrNull()?.items?.add(Item(logic.messages[arguments[0]].orEmpty(), arguments[1]))
            "submit.menu" -> {
                menus.removeAll { it.items.isEmpty() }
                ready = true
            }
            "enable.item" -> disabledControllers.remove(arguments[0])
            "disable.item" -> disabledControllers.add(arguments[0])
            "menu.input" -> requested = state.flag(GameState.MENU_ALLOWED_FLAG)
            else -> return false
        }
        return true
    }

    fun enableAll() = disabledControllers.clear()

    // Il menu si apre all'inizio del ciclo dopo menu.input, così la voce scelta vale per tutte le logiche.
    suspend fun openIfRequested() {
        if (!requested) return
        requested = false
        if (!ready || menus.isEmpty()) return
        try {
            choose()?.let { state.controllers[it.controller] = true }
        } finally {
            picture = null
        }
    }

    // null se si chiude il menu con Esc.
    private suspend fun choose(): Item? {
        while (true) {
            val menu = menus[openMenu]
            picture = draw(menu)
            when (keyboard.waitForKey(host)) {
                AgiKey.ESCAPE -> return null
                AgiKey.ENTER -> menu.items[menu.selected].let { if (isEnabled(it)) return it }
                AgiKey.UP -> menu.selected = (menu.selected - 1).mod(menu.items.size)
                AgiKey.DOWN -> menu.selected = (menu.selected + 1).mod(menu.items.size)
                AgiKey.LEFT -> openMenu = (openMenu - 1).mod(menus.size)
                AgiKey.RIGHT -> openMenu = (openMenu + 1).mod(menus.size)
                AgiKey.PAGE_UP -> menu.selected = 0
                AgiKey.PAGE_DOWN -> menu.selected = menu.items.lastIndex
                AgiKey.HOME -> openMenu = 0
                AgiKey.END -> openMenu = menus.lastIndex
                else -> Unit
            }
        }
    }

    private fun isEnabled(item: Item) = item.controller !in disabledControllers

    private fun addMenu(name: String) {
        val column = menus.lastOrNull()?.let { it.column + it.name.length + 1 } ?: 1
        menus.add(Menu(name, column))
    }

    private fun draw(open: Menu): MenuPicture {
        // Nelle traduzioni le voci possono avere lunghezze diverse: si portano tutte alla stessa.
        val width = open.items.maxOf { it.text.trimEnd().length }
        // Un menu vicino al bordo destro si sposta a sinistra quanto basta.
        val column = minOf(open.column, LAST_COLUMN - width)
        return MenuPicture(
            names = menus.map { MenuLabel(it.name, row = 0, it.column, selected = it == open) },
            items = open.items.mapIndexed { index, item ->
                MenuLabel(item.text.trimEnd().padEnd(width), FIRST_ITEM_ROW + index, column, selected = index == open.selected, enabled = isEnabled(item))
            },
        )
    }

    private companion object {
        const val FIRST_ITEM_ROW = 2
        const val LAST_COLUMN = 39
    }
}
