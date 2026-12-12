package io.github.michelelopsdev.agirebirth.ui

// Avvisa la partita in corso quando l'app va in secondo piano e quando torna. Non è uno stato di Compose,
// perché in secondo piano Compose è fermo, mentre la partita va salvata subito: Android può chiudere l'app.
class AppVisibility {
    internal var onChange: ((hidden: Boolean) -> Unit)? = null

    fun change(hidden: Boolean) {
        onChange?.invoke(hidden)
    }
}
